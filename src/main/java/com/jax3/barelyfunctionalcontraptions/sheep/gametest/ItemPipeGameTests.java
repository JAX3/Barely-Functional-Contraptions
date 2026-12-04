package com.jax3.barelyfunctionalcontraptions.sheep.gametest;

import com.jax3.barelyfunctionalcontraptions.compat.McTest;
import com.jax3.barelyfunctionalcontraptions.compat.Vanilla;
import com.google.gson.JsonParser;
import com.jax3.barelyfunctionalcontraptions.sheep.ResourcefulSheep;
import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.RedstoneMode;
import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.MachineStatus;
import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.MechanicalSeparatorBlockEntity;
import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.SeparatorInventory;
import com.jax3.barelyfunctionalcontraptions.sheep.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepInfusion;
import com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepInfusionEvents;
import com.jax3.barelyfunctionalcontraptions.sheep.items.ResourceWoolItem;
import com.jax3.barelyfunctionalcontraptions.sheep.recipe.SeparationLookup;
import com.jax3.barelyfunctionalcontraptions.sheep.registry.ModBlocks;
import com.jax3.barelyfunctionalcontraptions.sheep.registry.ModItems;
import com.jax3.barelyfunctionalcontraptions.sheep.resource.SheepResource;
import com.jax3.barelyfunctionalcontraptions.sheep.resource.SheepResourceRegistry;
import com.jax3.barelyfunctionalcontraptions.sheep.resource.Separation;
import com.mojang.serialization.JsonOps;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.IShearable;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import com.jax3.barelyfunctionalcontraptions.sheep.resource.SheepAppearance.Feature;

import static com.jax3.barelyfunctionalcontraptions.sheep.gametest.ModGameTests.*;

/** GameTests: Item Pipes and the wrench on pipe sides. Registered in {@link ModGameTests}. */
final class ItemPipeGameTests {
    private ItemPipeGameTests() {}

    /** Item pipes join item pipes, plug into inventories, and ignore Fluid Pipes, Energy Cables and stone. */
    static void itemPipeConnects(GameTestHelper h) {
        var CABLE = com.jax3.barelyfunctionalcontraptions.sheep.blocks.CableConnection.CABLE;
        var MACHINE = com.jax3.barelyfunctionalcontraptions.sheep.blocks.CableConnection.MACHINE;
        var NONE = com.jax3.barelyfunctionalcontraptions.sheep.blocks.CableConnection.NONE;
        chest(h, new BlockPos(1, 1, 2));
        h.setBlock(new BlockPos(2, 2, 2), Blocks.STONE);
        cable(h, new BlockPos(2, 1, 1));
        var fluid = ModBlocks.FLUID_PIPE.get();
        h.setBlock(new BlockPos(2, 1, 3), fluid.withConnections(fluid.defaultBlockState(), h.getLevel(), h.absolutePos(new BlockPos(2, 1, 3))));
        var a = itemPipe(h, new BlockPos(2, 1, 2));
        var b = itemPipe(h, new BlockPos(3, 1, 2));
        h.assertTrue(side(h, new BlockPos(2, 1, 2), Direction.WEST) == MACHINE, "plugs into the chest");
        h.assertTrue(side(h, new BlockPos(2, 1, 2), Direction.EAST) == CABLE, "joins the next item pipe");
        h.assertTrue(side(h, new BlockPos(2, 1, 2), Direction.UP) == NONE, "ignores stone");
        h.assertTrue(side(h, new BlockPos(2, 1, 2), Direction.NORTH) == NONE && side(h, new BlockPos(2, 1, 2), Direction.SOUTH) == NONE,
                "doesn't join an Energy Cable or a Fluid Pipe");
        h.assertTrue(a.network() == b.network() && a.network().size() == 2 && a.network().endpoints().size() == 1,
                "one network of 2 pipes with the chest plugged in");
        shearsAt(h, new BlockPos(4, 1, 2), Direction.EAST);
        h.assertTrue(side(h, new BlockPos(3, 1, 2), Direction.EAST) == MACHINE && a.network().endpoints().size() == 2,
                "plugs into Automatic Shears placed later");
        h.succeed();
    }

    /**
     * Automatic Shears full of Iron Wool -> pipes -> a powered Mechanical Separator's side, and its bottom output ->
     * pipes -> a chest: the separator gets the wool and the chest ends up with Raw Iron.
     */
    static void itemPipeChain(GameTestHelper h) {
        var shears = shearsAt(h, new BlockPos(0, 1, 2), Direction.WEST);
        shears.setItem(0, ResourceWoolItem.create(IRON, 4));
        MechanicalSeparatorBlockEntity separator = separator(h, new BlockPos(2, 2, 2));
        insertEnergy(separator.getEnergy(), 200_000);
        var chest = chest(h, new BlockPos(4, 1, 2));
        for (BlockPos pos : List.of(new BlockPos(1, 1, 2), new BlockPos(1, 2, 2), new BlockPos(2, 1, 2), new BlockPos(3, 1, 2))) itemPipe(h, pos);
        h.succeedWhen(() -> {
            h.assertTrue(shears.isEmpty(), "the pipes emptied the shears");
            h.assertTrue(countIn(chest, Items.RAW_IRON) >= 2, "Raw Iron from the separator reached the chest, has " + countIn(chest, Items.RAW_IRON));
        });
    }

    /** A hopper pushes into a pipe that carries the items on to a chest; the pipes never drain that chest into another. */
    static void itemPipePushAndChests(GameTestHelper h) {
        h.setBlock(new BlockPos(1, 2, 2), Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.DOWN));
        HopperBlockEntity hopper = h.getBlockEntity(new BlockPos(1, 2, 2), HopperBlockEntity.class);
        hopper.setItem(0, new ItemStack(Items.COBBLESTONE, 5));
        var first = chest(h, new BlockPos(3, 1, 2));
        first.setItem(0, new ItemStack(Items.DIAMOND, 10));
        var second = chest(h, new BlockPos(3, 1, 4));
        itemPipe(h, new BlockPos(1, 1, 2));
        itemPipe(h, new BlockPos(2, 1, 2));
        itemPipe(h, new BlockPos(2, 1, 3));
        itemPipe(h, new BlockPos(2, 1, 4));
        h.succeedWhen(() -> {
            h.assertTrue(countIn(first, Items.COBBLESTONE) + countIn(second, Items.COBBLESTONE) == 5, "the hopper's 5 cobblestone reached the chests");
            h.assertTrue(countIn(first, Items.DIAMOND) == 10 && countIn(second, Items.DIAMOND) == 0, "the pipes don't move diamonds between chests");
        });
    }

    /** A Pull side empties a chest (which a normal side never does), and its filter lets only iron through. */
    static void itemPipePullFilter(GameTestHelper h) {
        var source = chest(h, new BlockPos(1, 1, 2));
        source.setItem(0, new ItemStack(Items.IRON_INGOT, 10));
        source.setItem(1, new ItemStack(Items.GOLD_INGOT, 10));
        itemPipe(h, new BlockPos(2, 1, 2));
        itemPipe(h, new BlockPos(3, 1, 2));
        var target = chest(h, new BlockPos(4, 1, 2));
        setPipeSide(h, new BlockPos(2, 1, 2), Direction.WEST, side(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.PipeSide.Mode.PULL, Identifier.withDefaultNamespace("iron_ingot")));
        h.assertTrue(h.getBlockState(new BlockPos(2, 1, 2)).getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.ConduitBlock.SIDES.get(Direction.WEST))
                == com.jax3.barelyfunctionalcontraptions.sheep.blocks.CableConnection.PULL, "the pulling side shows a pull plug");
        h.succeedWhen(() -> {
            h.assertTrue(countIn(target, Items.IRON_INGOT) == 10, "all 10 iron pulled out of the chest, got " + countIn(target, Items.IRON_INGOT));
            h.assertTrue(countIn(source, Items.GOLD_INGOT) == 10 && countIn(target, Items.GOLD_INGOT) == 0, "the gold stays: the filter only lets iron through");
            // The setting is saved with the pipe.
            var saved = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, h.getLevel().registryAccess());
            h.getBlockEntity(new BlockPos(2, 1, 2), BlockEntity.class).saveWithoutMetadata(saved);
            String tag = saved.buildResult().toString();
            h.assertTrue(tag.contains("pull") && tag.contains("minecraft:iron_ingot"), "the side's mode and filter are saved: " + tag);
        });
    }

    /**
     * A Mechanical Separator full of outputs, its bales waiting, with an Item Pipe on its top (an input side) running
     * over to a Crate Controller: the network takes the outputs from the top into the controller's crates (raw iron to
     * the crate holding it, string to the empty one), and leaves the bales in the separator's input.
     */
    static void separatorTopToController(GameTestHelper h) {
        BlockPos sepPos = new BlockPos(1, 1, 2);
        MechanicalSeparatorBlockEntity sep = separator(h, sepPos);
        sep.getInventory().setStack(SeparatorInventory.INPUT, com.jax3.barelyfunctionalcontraptions.sheep.items.WoolBaleItem.create(IRON, 8));
        sep.getInventory().setStack(SeparatorInventory.PRIMARY, new ItemStack(Items.RAW_IRON, 40));
        sep.getInventory().setStack(SeparatorInventory.SECONDARY, new ItemStack(Items.STRING, 20));
        var iron = crate(h, new BlockPos(5, 1, 2));
        iron.setContents(contents(Items.RAW_IRON, 10, false));
        var empty = crate(h, new BlockPos(4, 1, 3));
        var c = controller(h, new BlockPos(4, 1, 2));
        c.refresh(h.getLevel());
        // Up from the separator's top, across, and down into the controller's west face.
        for (BlockPos p : List.of(new BlockPos(1, 2, 2), new BlockPos(2, 2, 2), new BlockPos(3, 2, 2), new BlockPos(3, 1, 2))) itemPipe(h, p);
        h.assertTrue(c.crateCount() == 2, "two crates in the store, got " + c.crateCount());
        h.succeedWhen(() -> {
            h.assertTrue(sep.getInventory().getStack(SeparatorInventory.PRIMARY).isEmpty() && sep.getInventory().getStack(SeparatorInventory.SECONDARY).isEmpty(),
                    "the separator is emptied through its top, has " + sep.getInventory().getStack(SeparatorInventory.PRIMARY) + " / " + sep.getInventory().getStack(SeparatorInventory.SECONDARY));
            h.assertTrue(iron.count() == 50 && iron.item().is(Items.RAW_IRON), "raw iron joins the iron crate, has " + iron.count());
            h.assertTrue(empty.item().is(Items.STRING) && empty.count() == 20, "string goes to the empty crate, has " + empty.count() + " " + empty.item());
            h.assertTrue(sep.getInventory().getStack(SeparatorInventory.INPUT).getCount() == 8, "the bales stay in its input");
        });
    }

    /**
     * Wool from Automatic Shears skips a chest whose side only lets diamonds in, a Push side is never pulled from, and
     * an Off side has no connection at all.
     */
    static void itemPipeSideModes(GameTestHelper h) {
        var shears = shearsAt(h, new BlockPos(1, 1, 2), Direction.WEST);
        shears.setItem(0, new ItemStack(Vanilla.wool(DyeColor.WHITE), 8));
        itemPipe(h, new BlockPos(2, 1, 2));
        itemPipe(h, new BlockPos(3, 1, 2));
        var diamondsOnly = chest(h, new BlockPos(3, 1, 1));
        var anything = chest(h, new BlockPos(4, 1, 2));
        setPipeSide(h, new BlockPos(3, 1, 2), Direction.NORTH, side(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.PipeSide.Mode.NORMAL, Identifier.withDefaultNamespace("diamond")));
        // Clicks map to sides: the end of an arm, or the face of the core.
        BlockPos at = h.absolutePos(new BlockPos(2, 1, 2));
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.ConduitBlock.clickedSide(at,
                new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(at).add(-0.45, 0, 0), Direction.WEST, at, false)) == Direction.WEST, "a click on the west plug picks west");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.ConduitBlock.clickedSide(at,
                new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(at).add(0, 0.1875, 0), Direction.UP, at, false)) == Direction.UP, "a click on the top of the core picks up");
        h.runAfterDelay(20, () -> {
            h.assertTrue(countIn(anything, Vanilla.wool(DyeColor.WHITE)) == 8 && countIn(diamondsOnly, Vanilla.wool(DyeColor.WHITE)) == 0,
                    "all the wool went to the unfiltered chest: " + countIn(anything, Vanilla.wool(DyeColor.WHITE)) + " / " + countIn(diamondsOnly, Vanilla.wool(DyeColor.WHITE)));
            // Push: the pipe stops taking wool out of the shears.
            setPipeSide(h, new BlockPos(2, 1, 2), Direction.WEST, side(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.PipeSide.Mode.PUSH));
            shears.setItem(0, new ItemStack(Vanilla.wool(DyeColor.WHITE), 8));
            h.runAfterDelay(20, () -> {
                h.assertTrue(countIn(shears, Vanilla.wool(DyeColor.WHITE)) == 8, "a Push side is never pulled from");
                // Off: no plug and no connection.
                setPipeSide(h, new BlockPos(4, 1, 2).west(), Direction.EAST, side(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.PipeSide.Mode.DISABLED));
                h.assertTrue(h.getBlockState(new BlockPos(3, 1, 2)).getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.ConduitBlock.SIDES.get(Direction.EAST))
                        == com.jax3.barelyfunctionalcontraptions.sheep.blocks.CableConnection.NONE, "an Off side has no plug");
                h.assertTrue(h.getLevel().getCapability(net.neoforged.neoforge.capabilities.Capabilities.Item.BLOCK, h.absolutePos(new BlockPos(3, 1, 2)), Direction.EAST) == null,
                        "and offers no connection to the chest");
                h.succeed();
            });
        });
    }

    /** The Barely Functional Wrench sets pipe sides; an empty hand or a held item no longer does. */
    static void wrenchConfiguresPipes(GameTestHelper h) {
        chest(h, new BlockPos(1, 1, 2));
        var pipe = itemPipe(h, new BlockPos(2, 1, 2));
        BlockPos at = h.absolutePos(new BlockPos(2, 1, 2));
        var westPlug = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(at).add(-0.45, 0, 0), Direction.WEST, at, false);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(com.jax3.barelyfunctionalcontraptions.mycelial.registry.ModItems.WRENCH.get()));
        java.util.function.Supplier<net.minecraft.world.InteractionResult> wrench = () -> com.jax3.barelyfunctionalcontraptions.sheep.blocks.ConduitBlock.useWrench(
                h.getLevel(), at, player, InteractionHand.MAIN_HAND, westPlug);
        var PULL = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.PipeSide.Mode.PULL;
        var PUSH = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.PipeSide.Mode.PUSH;
        // Wrench: cycle the mode, and the plug follows.
        h.assertTrue(wrench.get().consumesAction() && pipe.side(Direction.WEST).mode() == PULL, "one wrench click: Pull, got " + pipe.side(Direction.WEST).mode());
        h.assertTrue(h.getBlockState(new BlockPos(2, 1, 2)).getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.ConduitBlock.SIDES.get(Direction.WEST))
                == com.jax3.barelyfunctionalcontraptions.sheep.blocks.CableConnection.PULL, "the plug turns orange");
        wrench.get();
        h.assertTrue(pipe.side(Direction.WEST).mode() == PUSH, "a second click: Push");
        // Wrench with an item in the other hand: toggles it in the filter.
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.IRON_INGOT));
        wrench.get();
        h.assertTrue(pipe.side(Direction.WEST).filter().equals(List.of(Identifier.withDefaultNamespace("iron_ingot"))) && pipe.side(Direction.WEST).mode() == PUSH,
                "the off-hand iron is added to the filter, mode kept: " + pipe.side(Direction.WEST));
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.GOLD_INGOT));
        wrench.get();
        h.assertTrue(pipe.side(Direction.WEST).filter().size() == 2, "gold added too");
        wrench.get();
        h.assertTrue(pipe.side(Direction.WEST).filter().size() == 1, "clicking with gold again removes it");
        // The filter grid (sneak + wrench opens it): drive the menu as the screen would.
        var menu = new com.jax3.barelyfunctionalcontraptions.sheep.menu.PipeFilterMenu(1, player.getInventory(), pipe, Direction.WEST);
        h.assertTrue(menu.getSlot(0).getItem().is(Items.IRON_INGOT) && menu.mode() == PUSH, "the grid shows the filter and the mode");
        menu.setCarried(new ItemStack(Items.DIAMOND, 5));
        menu.clicked(0, 0, net.minecraft.world.inventory.ContainerInput.PICKUP, player);
        h.assertTrue(pipe.side(Direction.WEST).filter().equals(List.of(Identifier.withDefaultNamespace("diamond"))) && menu.getSlot(0).getItem().is(Items.DIAMOND),
                "clicking a slot with diamonds puts diamond there: " + pipe.side(Direction.WEST));
        h.assertTrue(menu.getCarried().getCount() == 5, "the carried diamonds aren't used up");
        menu.clicked(4, 0, net.minecraft.world.inventory.ContainerInput.PICKUP, player);
        h.assertTrue(pipe.side(Direction.WEST).filter().size() == 1, "the same item twice is only listed once");
        menu.setCarried(ItemStack.EMPTY);
        player.getInventory().setItem(9, new ItemStack(Items.EMERALD, 3));
        int emeraldSlot = menu.slots.indexOf(menu.slots.stream().filter(sl -> sl.container == player.getInventory() && sl.getContainerSlot() == 9).findFirst().orElseThrow());
        menu.quickMoveStack(player, emeraldSlot);
        h.assertTrue(pipe.side(Direction.WEST).filter().size() == 2 && menu.getSlot(1).getItem().is(Items.EMERALD)
                && player.getInventory().getItem(9).getCount() == 3, "shift-clicking emeralds adds them and keeps them in the inventory");
        menu.clicked(0, 0, net.minecraft.world.inventory.ContainerInput.PICKUP, player);
        h.assertTrue(pipe.side(Direction.WEST).filter().equals(List.of(Identifier.withDefaultNamespace("emerald"))), "clicking with nothing carried removes the entry");
        menu.clickMenuButton(player, com.jax3.barelyfunctionalcontraptions.sheep.menu.PipeFilterMenu.BUTTON_MODE);
        h.assertTrue(pipe.side(Direction.WEST).mode() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.PipeSide.Mode.DISABLED && menu.mode() == pipe.side(Direction.WEST).mode(),
                "the mode button cycles Push to Off");
        h.assertTrue(h.getBlockState(new BlockPos(2, 1, 2)).getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.ConduitBlock.SIDES.get(Direction.WEST))
                == com.jax3.barelyfunctionalcontraptions.sheep.blocks.CableConnection.NONE, "and the plug follows");
        menu.clickMenuButton(player, com.jax3.barelyfunctionalcontraptions.sheep.menu.PipeFilterMenu.BUTTON_CLEAR);
        h.assertTrue(pipe.side(Direction.WEST).filter().isEmpty(), "Clear empties the filter");
        menu.clickMenuButton(player, com.jax3.barelyfunctionalcontraptions.sheep.menu.PipeFilterMenu.BUTTON_MODE);
        menu.clickMenuButton(player, com.jax3.barelyfunctionalcontraptions.sheep.menu.PipeFilterMenu.BUTTON_MODE);
        menu.clickMenuButton(player, com.jax3.barelyfunctionalcontraptions.sheep.menu.PipeFilterMenu.BUTTON_MODE);
        h.assertTrue(pipe.side(Direction.WEST).mode() == PUSH, "round to Push again");
        // Without the wrench nothing changes: an empty hand, or an item, on the plug.
        Player bare = h.makeMockPlayer(GameType.SURVIVAL);
        h.getBlockState(new BlockPos(2, 1, 2)).useWithoutItem(h.getLevel(), bare, westPlug);
        bare.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND));
        h.getBlockState(new BlockPos(2, 1, 2)).useItemOn(new ItemStack(Items.DIAMOND), h.getLevel(), bare, InteractionHand.MAIN_HAND, westPlug);
        h.assertTrue(pipe.side(Direction.WEST).mode() == PUSH && pipe.side(Direction.WEST).filter().isEmpty(), "hands and items no longer configure pipes");
        // Through the wrench item itself, as a real right-click does (it runs before the block is used).
        player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        player.getMainHandItem().onItemUseFirst(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND, westPlug));
        h.assertTrue(pipe.side(Direction.WEST).mode() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.PipeSide.Mode.DISABLED,
                "right-clicking with the wrench item cycles Push to Off, got " + pipe.side(Direction.WEST).mode());
        // A click on a side with nothing to plug into (the top of the pipe's middle) uses the nearest plugged side.
        var top = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(at).add(0, 0.19, 0), Direction.UP, at, false);
        player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        var beforeTop = pipe.side(Direction.WEST).mode();
        com.jax3.barelyfunctionalcontraptions.sheep.blocks.ConduitBlock.useWrench(h.getLevel(), at, player, InteractionHand.MAIN_HAND, top);
        h.assertTrue(pipe.side(Direction.UP).isDefault() && pipe.side(Direction.WEST).mode() == beforeTop.next(), "a click on the middle changes the plugged west side");
        h.succeed();
    }

    /** With transferRate = 1 an item network never moves more than one item a tick. */
    static void itemPipeRate(GameTestHelper h) {
        int old = ModConfigs.SERVER.itemPipeTransferRate.get();
        ModConfigs.SERVER.itemPipeTransferRate.set(1);
        var shears = shearsAt(h, new BlockPos(1, 1, 2), Direction.WEST);
        shears.setItem(0, new ItemStack(Vanilla.wool(DyeColor.WHITE), 64));
        var chest = chest(h, new BlockPos(3, 1, 2));
        itemPipe(h, new BlockPos(2, 1, 2));
        int[] start = new int[1];
        h.runAfterDelay(2, () -> start[0] = countIn(chest, Vanilla.wool(DyeColor.WHITE)));
        h.runAfterDelay(12, () -> {
            try {
                int moved = countIn(chest, Vanilla.wool(DyeColor.WHITE)) - start[0];
                h.assertTrue(moved > 0 && moved <= 10, "10 ticks at 1 item a tick, moved " + moved);
            } finally {
                ModConfigs.SERVER.itemPipeTransferRate.set(old);
            }
            h.succeed();
        });
    }
}
