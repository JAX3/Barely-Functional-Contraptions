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

/** GameTests: Wool-Lined Crates and the Crate Controller. Registered in {@link ModGameTests}. */
final class CrateGameTests {
    private CrateGameTests() {}

    /** 2,048 cobblestone and no dirt; it hands back a stack at a time; locked, it keeps cobblestone when emptied. */
    static void crateStores(GameTestHelper h) {
        var be = crate(h, new BlockPos(1, 1, 1));
        h.assertTrue(be.capacity() == 32 * 64, "32 stacks of 64: " + be.capacity());
        ItemStack cobble = new ItemStack(Items.COBBLESTONE, 64);
        h.assertTrue(be.add(cobble) == 64 && cobble.isEmpty() && be.count() == 64, "it takes a stack of cobblestone");
        h.assertFalse(be.accepts(new ItemStack(Items.DIRT)), "then only cobblestone");
        h.assertTrue(be.room(new ItemStack(Items.COBBLESTONE)) == 2048 - 64, "room for the rest");
        ItemStack out = be.take(100);
        h.assertTrue(out.is(Items.COBBLESTONE) && out.getCount() == 64 && be.count() == 0, "a take is a stack at most: " + out);
        h.assertTrue(be.item().isEmpty() && be.accepts(new ItemStack(Items.DIRT)), "empty and unlocked, it takes anything");
        be.add(new ItemStack(Items.COBBLESTONE, 3));
        be.setLocked(true);
        be.take(3);
        h.assertTrue(be.item().is(Items.COBBLESTONE) && be.locked() && !be.accepts(new ItemStack(Items.DIRT)),
                "locked, it keeps cobblestone when empty");
        be.setLocked(false);
        h.assertTrue(be.item().isEmpty(), "unlocked when empty: it forgets it");
        // Unstackables: 32 of them.
        h.assertTrue(be.room(new ItemStack(Items.IRON_SWORD)) == 32, "32 swords: " + be.room(new ItemStack(Items.IRON_SWORD)));
        // A player's double-click puts in every matching item they carry.
        var player = h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        player.getInventory().setItem(3, new ItemStack(Items.COBBLESTONE, 40));
        player.getInventory().setItem(7, new ItemStack(Items.COBBLESTONE, 20));
        player.getInventory().setItem(8, new ItemStack(Items.DIRT, 5));
        ItemStack held = new ItemStack(Items.COBBLESTONE, 10);
        be.store(h.getLevel(), player, held);
        h.assertTrue(be.count() == 10 && player.getInventory().getItem(3).getCount() == 40, "one click: what's in hand");
        be.store(h.getLevel(), player, ItemStack.EMPTY);
        h.assertTrue(be.count() == 70 && player.getInventory().getItem(3).isEmpty() && player.getInventory().getItem(8).getCount() == 5,
                "a second click straight after: all the cobblestone, not the dirt: " + be.count());
        h.succeed();
    }

    /**
     * A new crate's lining matches its item (not dyed); a sneak-click with lime wool dyes it lime and uses the wool; again
     * with lime it goes back to matching its item and keeps the wool.
     */
    static void crateLining(GameTestHelper h) {
        BlockPos at = new BlockPos(1, 1, 1);
        crate(h, at);
        var DYED = com.jax3.barelyfunctionalcontraptions.sheep.blocks.CrateBlock.DYED;
        var LINING = com.jax3.barelyfunctionalcontraptions.sheep.blocks.CrateBlock.LINING;
        h.assertFalse(h.getBlockState(at).getValue(DYED), "a new crate's lining follows its item");
        var player = h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        player.setShiftKeyDown(true);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(com.jax3.barelyfunctionalcontraptions.compat.Vanilla.wool(net.minecraft.world.item.DyeColor.LIME), 2));
        var use = (java.util.function.Supplier<net.minecraft.world.InteractionResult>) () -> com.jax3.barelyfunctionalcontraptions.sheep.blocks.CrateBlock.use(
                h.getLevel(), h.absolutePos(at), h.getBlockState(at), player, InteractionHand.MAIN_HAND, Direction.EAST);
        h.assertTrue(use.get().consumesAction(), "the sneak-click takes");
        h.assertTrue(h.getBlockState(at).getValue(DYED) && h.getBlockState(at).getValue(LINING) == net.minecraft.world.item.DyeColor.LIME
                && player.getMainHandItem().getCount() == 1, "dyed lime, one wool used: " + h.getBlockState(at));
        use.get();
        h.assertTrue(!h.getBlockState(at).getValue(DYED) && player.getMainHandItem().getCount() == 1,
                "lime again: back to matching its item, wool kept: " + h.getBlockState(at));
        h.succeed();
    }

    /** Each Wool Bale adds 32 stacks, up to 4; a crate with something in it can't go in another. */
    static void crateBales(GameTestHelper h) {
        var be = crate(h, new BlockPos(1, 1, 1));
        for (int i = 0; i < 4; i++) h.assertTrue(be.addBale(), "bale " + (i + 1) + " packs in");
        h.assertFalse(be.addBale(), "but not a fifth");
        h.assertTrue(be.stacks() == 160 && be.capacity() == 160 * 64, "160 stacks: " + be.stacks());
        ItemStack full = new ItemStack(ModItems.CRATE.get());
        full.set(com.jax3.barelyfunctionalcontraptions.sheep.registry.ModDataComponents.CRATE_CONTENTS.get(),
                new com.jax3.barelyfunctionalcontraptions.sheep.blockentity.CrateContents(new ItemStack(Items.DIRT), 5, false, 0));
        h.assertFalse(be.accepts(full), "a crate of dirt can't go in a crate");
        h.assertTrue(be.accepts(new ItemStack(ModItems.CRATE.get())), "an empty one can");
        h.assertFalse(be.accepts(new ItemStack(Items.SHULKER_BOX)), "nor can a shulker box");
        h.succeed();
    }

    /** A hopper above fills it, the item capability fills and empties it, and a comparator reads how full it is. */
    static void crateAutomation(GameTestHelper h) {
        BlockPos at = new BlockPos(1, 1, 1);
        var be = crate(h, at);
        h.setBlock(at.above(), Blocks.HOPPER.defaultBlockState().setValue(net.minecraft.world.level.block.HopperBlock.FACING, Direction.DOWN));
        var hopper = h.getBlockEntity(at.above(), net.minecraft.world.level.block.entity.HopperBlockEntity.class);
        hopper.setItem(0, new ItemStack(Items.OAK_LOG, 5));
        var handler = h.getLevel().getCapability(net.neoforged.neoforge.capabilities.Capabilities.Item.BLOCK, h.absolutePos(at), Direction.EAST);
        h.assertTrue(handler != null, "pipes reach it from the side");
        h.succeedWhen(() -> {
            h.assertTrue(be.count() == 5 && be.item().is(Items.OAK_LOG), "the hopper empties into it: " + be.count());
            try (var tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) {
                int in = handler.insert(0, net.neoforged.neoforge.transfer.item.ItemResource.of(Items.OAK_LOG), 1000, tx);
                h.assertTrue(in == 1000, "a pipe puts in 1000: " + in);
                h.assertTrue(handler.insert(0, net.neoforged.neoforge.transfer.item.ItemResource.of(Items.DIRT), 1, tx) == 0, "but no dirt");
                tx.commit();
            }
            h.assertTrue(be.count() == 1005, "committed: " + be.count());
            try (var tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) {
                handler.extract(0, net.neoforged.neoforge.transfer.item.ItemResource.of(Items.OAK_LOG), 500, tx);
                // not committed: nothing moves
            }
            h.assertTrue(be.count() == 1005, "an aborted take leaves it: " + be.count());
            int signal = h.getLevel().getBlockState(h.absolutePos(at)).getAnalogOutputSignal(h.getLevel(), h.absolutePos(at), Direction.NORTH);
            h.assertTrue(signal == 1 + 14 * 1005 / 2048, "the comparator reads how full: " + signal);
        });
    }

    /** Crates touching it, and touching those, join its store and get a brass tag; one across a gap doesn't. */
    static void controllerJoins(GameTestHelper h) {
        var c = controller(h, new BlockPos(1, 1, 1));
        crate(h, new BlockPos(2, 1, 1));
        crate(h, new BlockPos(3, 1, 1));
        h.setBlock(new BlockPos(3, 2, 1), ModBlocks.CRATE.get());
        crate(h, new BlockPos(5, 1, 1));
        c.refresh(h.getLevel());
        h.assertTrue(c.crateCount() == 3, "three touching crates join: " + c.crateCount());
        var TAGGED = com.jax3.barelyfunctionalcontraptions.sheep.blocks.CrateBlock.TAGGED;
        h.assertTrue(h.getBlockState(new BlockPos(2, 1, 1)).getValue(TAGGED) && h.getBlockState(new BlockPos(3, 2, 1)).getValue(TAGGED), "with brass tags");
        h.assertFalse(h.getBlockState(new BlockPos(5, 1, 1)).getValue(TAGGED), "the one across the gap stays out");
        h.assertTrue(c.empties() == 3 && c.capacity() == 3 * 2048, "three empty crates of 2,048: " + c.capacity());
        h.succeed();
    }

    /** The controller's window lists the crates in its store with what they hold, and clicking one locks it. */
    static void controllerWindow(GameTestHelper h) {
        var c = controller(h, new BlockPos(1, 1, 1));
        var cobble = crate(h, new BlockPos(2, 1, 1));
        crate(h, new BlockPos(3, 1, 1));
        cobble.add(new ItemStack(Items.COBBLESTONE, 40));
        c.refresh(h.getLevel());
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        var menu = new com.jax3.barelyfunctionalcontraptions.sheep.menu.CrateControllerMenu(1, player.getInventory(), c);
        var view = menu.refreshView();
        h.assertTrue(view.crates().size() == 2, "both crates listed: " + view.crates().size());
        int index = -1;
        for (int i = 0; i < view.crates().size(); i++) {
            if (view.crates().get(i).item().is(Items.COBBLESTONE)) index = i;
        }
        h.assertTrue(index >= 0 && view.crates().get(index).count() == 40, "the cobblestone crate shows 40");
        h.assertFalse(cobble.locked(), "not locked yet");
        h.assertTrue(menu.clickMenuButton(player, index), "clicking it works");
        h.assertTrue(cobble.locked(), "clicking a crate locks it");
        h.assertTrue(menu.refreshView().crates().get(index).has(com.jax3.barelyfunctionalcontraptions.sheep.network.CrateControllerSyncPayload.LOCKED),
                "and the window shows it locked");
        h.succeed();
    }

    /** Cobblestone goes to the cobblestone crate, iron to an empty one (not the one locked to dirt), dirt to the dirt one. */
    static void controllerRoutes(GameTestHelper h) {
        var c = controller(h, new BlockPos(1, 1, 1));
        var cobble = crate(h, new BlockPos(2, 1, 1));
        var dirt = crate(h, new BlockPos(3, 1, 1));
        var empty = crate(h, new BlockPos(4, 1, 1));
        cobble.setContents(contents(Items.COBBLESTONE, 100, false));
        dirt.setContents(contents(Items.DIRT, 0, true));
        c.refresh(h.getLevel());
        var handler = h.getLevel().getCapability(net.neoforged.neoforge.capabilities.Capabilities.Item.BLOCK, h.absolutePos(new BlockPos(1, 1, 1)), Direction.UP);
        h.assertTrue(handler != null && handler.size() == 3, "pipes see a slot for each crate");
        try (var tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) {
            h.assertTrue(handler.insert(net.neoforged.neoforge.transfer.item.ItemResource.of(Items.COBBLESTONE), 50, tx) == 50, "50 cobblestone in");
            h.assertTrue(handler.insert(net.neoforged.neoforge.transfer.item.ItemResource.of(Items.IRON_INGOT), 10, tx) == 10, "10 iron in");
            h.assertTrue(handler.insert(net.neoforged.neoforge.transfer.item.ItemResource.of(Items.DIRT), 5, tx) == 5, "5 dirt in");
            tx.commit();
        }
        h.assertTrue(cobble.count() == 150, "the cobblestone went to its crate: " + cobble.count());
        h.assertTrue(empty.item().is(Items.IRON_INGOT) && empty.count() == 10, "the iron to the empty crate: " + empty.contents());
        h.assertTrue(dirt.item().is(Items.DIRT) && dirt.count() == 5, "the dirt to the crate locked to it: " + dirt.contents());
        try (var tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) {
            h.assertTrue(handler.extract(net.neoforged.neoforge.transfer.item.ItemResource.of(Items.COBBLESTONE), 64, tx) == 64, "a pipe takes 64 cobblestone");
            tx.commit();
        }
        h.assertTrue(cobble.count() == 86, "out of its crate: " + cobble.count());
        h.succeed();
    }

    /** The wrench links a crate across the room, and the crate touching it comes too; unlinked, they go. */
    static void controllerLinks(GameTestHelper h) {
        var c = controller(h, new BlockPos(1, 1, 1));
        crate(h, new BlockPos(5, 1, 4));
        crate(h, new BlockPos(6, 1, 4));
        h.setBlock(new BlockPos(3, 1, 3), Blocks.STONE);
        var LINKED = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.CrateControllerBlockEntity.LinkResult.LINKED;
        h.assertTrue(c.toggleLink(h.getLevel(), h.absolutePos(new BlockPos(3, 1, 3)))
                == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.CrateControllerBlockEntity.LinkResult.NOT_A_CRATE, "stone isn't a crate");
        h.assertTrue(c.toggleLink(h.getLevel(), h.absolutePos(new BlockPos(5, 1, 4))) == LINKED && c.crateCount() == 2,
                "the far crate and its neighbour join: " + c.crateCount());
        h.assertTrue(c.toggleLink(h.getLevel(), h.absolutePos(new BlockPos(6, 1, 4)))
                == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.CrateControllerBlockEntity.LinkResult.ALREADY_IN, "its neighbour's in already");
        h.assertTrue(c.toggleLink(h.getLevel(), h.absolutePos(new BlockPos(5, 1, 4)))
                == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.CrateControllerBlockEntity.LinkResult.UNLINKED && c.crateCount() == 0, "unlinked, both go");
        h.succeed();
    }

    /** Two controllers either side of one crate: the first has it, the second leaves it (and says so). */
    static void controllerTaken(GameTestHelper h) {
        var a = controller(h, new BlockPos(1, 1, 1));
        crate(h, new BlockPos(2, 1, 1));
        var b = controller(h, new BlockPos(3, 1, 1));
        a.refresh(h.getLevel());
        b.refresh(h.getLevel());
        h.assertTrue(a.crateCount() == 1 && b.crateCount() == 0 && b.taken() == 1, "the crate stays with the first: " + a.crateCount() + " / " + b.crateCount());
        h.assertTrue(b.toggleLink(h.getLevel(), h.absolutePos(new BlockPos(2, 1, 1)))
                == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.CrateControllerBlockEntity.LinkResult.TAKEN, "and the wrench can't take it");
        h.succeed();
    }

    /** Its only crate full: cobblestone has nowhere to go, the crate strains, and the panel and comparator say so. */
    static void controllerFull(GameTestHelper h) {
        var c = controller(h, new BlockPos(1, 1, 1));
        var full = crate(h, new BlockPos(2, 1, 1));
        full.setContents(contents(Items.COBBLESTONE, 2048, false));
        c.refresh(h.getLevel());
        var handler = c.getItemHandler();
        try (var tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) {
            h.assertTrue(handler.insert(net.neoforged.neoforge.transfer.item.ItemResource.of(Items.COBBLESTONE), 1, tx) == 0, "nothing fits");
        }
        h.assertTrue(full.straining(), "so the full crate strains");
        var report = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.MachineReports.report(c);
        h.assertTrue(report != null && report.status().equals("could_burst") && report.number().equals("100%"), "the status panel: " + report);
        int signal = h.getLevel().getBlockState(h.absolutePos(new BlockPos(1, 1, 1))).getAnalogOutputSignal(h.getLevel(), h.absolutePos(new BlockPos(1, 1, 1)), Direction.NORTH);
        h.assertTrue(signal == 15, "the comparator reads it full: " + signal);
        h.succeed();
    }

    /** A hopper on the controller fills the crates in its store. */
    static void controllerHopper(GameTestHelper h) {
        var c = controller(h, new BlockPos(1, 1, 1));
        var crate = crate(h, new BlockPos(2, 1, 1));
        c.refresh(h.getLevel());
        h.setBlock(new BlockPos(1, 2, 1), Blocks.HOPPER.defaultBlockState().setValue(net.minecraft.world.level.block.HopperBlock.FACING, Direction.DOWN));
        h.getBlockEntity(new BlockPos(1, 2, 1), net.minecraft.world.level.block.entity.HopperBlockEntity.class).setItem(0, new ItemStack(Items.WHEAT, 4));
        h.succeedWhen(() -> h.assertTrue(crate.item().is(Items.WHEAT) && crate.count() == 4, "the wheat goes into the crate: " + crate.contents()));
    }

    /** With its controller gone, a crate loses its tag within a few seconds and can join another store. */
    static void controllerGone(GameTestHelper h) {
        var c = controller(h, new BlockPos(1, 1, 1));
        crate(h, new BlockPos(2, 1, 1));
        c.refresh(h.getLevel());
        var TAGGED = com.jax3.barelyfunctionalcontraptions.sheep.blocks.CrateBlock.TAGGED;
        h.assertTrue(h.getBlockState(new BlockPos(2, 1, 1)).getValue(TAGGED), "tagged");
        h.setBlock(new BlockPos(1, 1, 1), Blocks.AIR);
        h.succeedWhen(() -> h.assertFalse(h.getBlockState(new BlockPos(2, 1, 1)).getValue(TAGGED), "its tag comes off"));
    }

    /** A hopper pushing at a full crate strains it (each second of that is a burst roll), and leaves the hopper full. */
    static void crateHopperStrains(GameTestHelper h) {
        BlockPos at = new BlockPos(1, 1, 1);
        var be = crate(h, at);
        be.setContents(new com.jax3.barelyfunctionalcontraptions.sheep.blockentity.CrateContents(new ItemStack(Items.REDSTONE), 2048, false, 0));
        h.setBlock(at.above(), Blocks.HOPPER.defaultBlockState().setValue(net.minecraft.world.level.block.HopperBlock.FACING, Direction.DOWN));
        var hopper = h.getBlockEntity(at.above(), net.minecraft.world.level.block.entity.HopperBlockEntity.class);
        hopper.setItem(0, new ItemStack(Items.REDSTONE, 5));
        h.succeedWhen(() -> {
            h.assertTrue(be.straining() || be.count() < 2048, "the hopper strains it (or it burst): " + be.count());
            h.assertTrue(hopper.getItem(0).getCount() == 5 || be.count() < 2048, "and nothing goes in while it's full");
        });
    }

    /** Past 90% its lid bulges; a full crate pushed over and over bursts, scattering 8 and losing its lock; a strapped one never does. */
    static void crateBursts(GameTestHelper h) {
        var BULGING = com.jax3.barelyfunctionalcontraptions.sheep.blocks.CrateBlock.BULGING;
        var be = crate(h, new BlockPos(1, 1, 1));
        var strapped = crate(h, new BlockPos(4, 1, 1));
        h.setBlock(new BlockPos(4, 1, 1), h.getBlockState(new BlockPos(4, 1, 1)).setValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.CrateBlock.STRAPPED, true));
        strapped = h.getBlockEntity(new BlockPos(4, 1, 1), com.jax3.barelyfunctionalcontraptions.sheep.blockentity.CrateBlockEntity.class);
        be.add(new ItemStack(Items.COBBLESTONE, 64));
        h.assertFalse(h.getBlockState(new BlockPos(1, 1, 1)).getValue(BULGING), "a stack in: flat lid");
        be.setContents(new com.jax3.barelyfunctionalcontraptions.sheep.blockentity.CrateContents(new ItemStack(Items.COBBLESTONE), 1900, true, 0));
        h.assertTrue(h.getBlockState(new BlockPos(1, 1, 1)).getValue(BULGING), "over 90%: it bulges");
        be.setContents(new com.jax3.barelyfunctionalcontraptions.sheep.blockentity.CrateContents(new ItemStack(Items.COBBLESTONE), 2048, true, 0));
        strapped.setContents(new com.jax3.barelyfunctionalcontraptions.sheep.blockentity.CrateContents(new ItemStack(Items.COBBLESTONE), 2048, true, 0));
        var player = h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        // 2% a push: 600 pushes all but certainly burst it (1 in 180,000 that it holds).
        for (int i = 0; i < 600 && be.isFull(); i++) {
            be.store(h.getLevel(), player, new ItemStack(Items.COBBLESTONE));
            strapped.store(h.getLevel(), player, new ItemStack(Items.COBBLESTONE));
        }
        h.assertTrue(be.count() == 2040 && !be.locked(), "it burst: 8 out and its lock broken, holds " + be.count());
        var spilled = h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(h.absolutePos(new BlockPos(1, 1, 1))).inflate(3));
        h.assertTrue(spilled.stream().mapToInt(e -> e.getItem().getCount()).sum() == 8, "8 cobblestone scattered: " + spilled.size());
        h.assertTrue(strapped.isFull() && strapped.locked(), "the strapped one held");
        h.succeed();
    }

    /** Broken, it drops itself with its items, lock and bales, its lining and its strap; placed again, it has them all back. */
    static void crateKeeps(GameTestHelper h) {
        BlockPos at = new BlockPos(1, 1, 1);
        var be = crate(h, at);
        BlockPos abs = h.absolutePos(at);
        h.getLevel().setBlockAndUpdate(abs, h.getLevel().getBlockState(abs).setValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.CrateBlock.LINING,
                net.minecraft.world.item.DyeColor.LIME).setValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.CrateBlock.DYED, true)
                .setValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.CrateBlock.STRAPPED, true));
        be = h.getBlockEntity(at, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.CrateBlockEntity.class);
        be.setContents(new com.jax3.barelyfunctionalcontraptions.sheep.blockentity.CrateContents(new ItemStack(Items.REDSTONE), 1500, true, 2));
        var drops = net.minecraft.world.level.block.Block.getDrops(h.getLevel().getBlockState(abs), h.getLevel(), abs, be);
        h.assertTrue(drops.size() == 1 && drops.get(0).is(ModItems.CRATE.get()), "it drops itself: " + drops);
        ItemStack dropped = drops.get(0);
        var contents = dropped.get(com.jax3.barelyfunctionalcontraptions.sheep.registry.ModDataComponents.CRATE_CONTENTS.get());
        h.assertTrue(contents != null && contents.count() == 1500 && contents.item().is(Items.REDSTONE) && contents.locked() && contents.bales() == 2,
                "with its 1,500 redstone, lock and bales: " + contents);
        var blockState = dropped.get(net.minecraft.core.component.DataComponents.BLOCK_STATE);
        h.assertTrue(blockState != null && "lime".equals(blockState.properties().get("lining")) && "true".equals(blockState.properties().get("dyed"))
                        && "true".equals(blockState.properties().get("strapped")),
                "and its lime lining and strap: " + blockState);
        // Placed again by a player.
        h.setBlock(at, Blocks.AIR);
        var player = h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, dropped);
        BlockPos below = abs.below();
        dropped.useOn(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND,
                new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(below).add(0, 0.5, 0), Direction.UP, below, false)));
        var state = h.getLevel().getBlockState(abs);
        h.assertTrue(state.is(ModBlocks.CRATE.get()) && state.getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.CrateBlock.LINING)
                == net.minecraft.world.item.DyeColor.LIME && state.getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.CrateBlock.DYED)
                && state.getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.CrateBlock.STRAPPED)
                && state.getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.CrateBlock.BULGING) == false, "placed lime and strapped: " + state);
        var again = h.getBlockEntity(at, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.CrateBlockEntity.class);
        h.assertTrue(again.count() == 1500 && again.locked() && again.bales() == 2, "and full again: " + again.contents());
        var report = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.MachineReports.report(again);
        h.assertTrue(report != null && report.status().equals("stored") && report.number().equals("1500"), "a status panel shows it: " + report);
        h.succeed();
    }
}
