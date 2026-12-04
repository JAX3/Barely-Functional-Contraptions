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

/** GameTests: Machine Status Panel. Registered in {@link ModGameTests}. */
final class StatusPanelGameTests {
    private StatusPanelGameTests() {}

    /**
     * A Machine Status Panel shows each machine linked to it with its status and key number, counts the ones with a
     * problem on its comparator, reads a broken one as Missing, unlinks on a second click, refuses a block that isn't a
     * machine, and holds 4.
     */
    static void statusPanel(GameTestHelper h) {
        var level = h.getLevel();
        BlockPos base = h.absolutePos(new BlockPos(1, 1, 1));
        for (BlockPos p : BlockPos.betweenClosed(base.offset(0, -1, 0), base.offset(5, -1, 5))) level.setBlockAndUpdate(p, Blocks.DIRT.defaultBlockState());
        BlockPos panelPos = base.offset(0, 1, 0);
        level.setBlockAndUpdate(panelPos, ModBlocks.STATUS_PANEL.get().defaultBlockState());
        var panel = (com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StatusPanelBlockEntity) level.getBlockEntity(panelPos);
        BlockPos furnace = base.offset(2, 0, 0), seeder = base.offset(4, 0, 3), cube = base.offset(2, 0, 3), stone = base.offset(0, 0, 4);
        level.setBlockAndUpdate(furnace, ModBlocks.WOOL_PACKER.get().defaultBlockState());
        level.setBlockAndUpdate(seeder, ModBlocks.GRASS_SEEDER.get().defaultBlockState());
        level.setBlockAndUpdate(cube, ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState());
        level.setBlockAndUpdate(stone, Blocks.STONE.defaultBlockState());
        ((com.jax3.barelyfunctionalcontraptions.sheep.blockentity.GrassSeederBlockEntity) level.getBlockEntity(seeder)).work(level, seeder); // bare dirt, no fuel
        var LINKED = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StatusPanelBlockEntity.LinkResult.LINKED;
        h.assertTrue(panel.toggleLink(level, furnace) == LINKED && panel.toggleLink(level, seeder) == LINKED && panel.toggleLink(level, cube) == LINKED,
                "three machines linked");
        h.assertTrue(panel.toggleLink(level, stone) == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StatusPanelBlockEntity.LinkResult.NOT_A_MACHINE,
                "stone isn't a machine");
        var rows = panel.rows();
        h.assertTrue(rows.size() == 3, "three rows, got " + rows.size());
        h.assertTrue(rows.get(0).name().equals(ModBlocks.WOOL_PACKER.get().getDescriptionId()) && rows.get(0).report().status().equals("idle"),
                "the packer, idle: got " + rows.get(0));
        h.assertTrue(rows.get(1).report().status().equals("no_fuel")
                        && rows.get(1).report().level() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.MachineReports.Level.PROBLEM,
                "the seeder, out of fuel (a problem): got " + rows.get(1).report());
        h.assertTrue(rows.get(2).report().number().equals("0%"), "the cube, 0% stored: got " + rows.get(2).report());
        h.assertTrue(panel.comparatorSignal() == 1, "one problem on its comparator, got " + panel.comparatorSignal());
        level.setBlockAndUpdate(furnace, Blocks.AIR.defaultBlockState());
        panel.refresh(level, panelPos, level.getBlockState(panelPos));
        h.assertTrue(panel.rows().get(0).report().status().equals("missing") && panel.comparatorSignal() == 2, "the broken furnace reads Missing: two problems");
        h.assertTrue(panel.toggleLink(level, furnace) == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StatusPanelBlockEntity.LinkResult.UNLINKED
                && panel.rows().size() == 2, "a second click unlinks it");
        BlockPos[] more = {base.offset(5, 0, 0), base.offset(5, 0, 1), base.offset(5, 0, 2)};
        for (BlockPos m : more) level.setBlockAndUpdate(m, ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState());
        panel.toggleLink(level, more[0]);
        panel.toggleLink(level, more[1]);
        h.assertTrue(panel.toggleLink(level, more[2]) == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StatusPanelBlockEntity.LinkResult.FULL,
                "a panel holds 4");
        h.succeed();
    }

    /**
     * Nine panels facing the same way in a 3x3 join into one screen: its top-left panel (as you look at it) holds the
     * links (taking over any another panel had) and shows 36; the comparator reads the same on every panel. Broken, the
     * top-left panel's links go to its neighbour and the rest stop joining (not a rectangle); four across don't join.
     */
    static void statusPanelJoin(GameTestHelper h) {
        var level = h.getLevel();
        BlockPos base = h.absolutePos(new BlockPos(1, 1, 1));
        var panelState = ModBlocks.STATUS_PANEL.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.StatusPanelBlock.FACING, Direction.SOUTH);
        for (int x = 0; x < 3; x++) for (int y = 0; y < 3; y++) level.setBlockAndUpdate(base.offset(x, y, 0), panelState);
        // Facing south, you look north at it: its left is west, so its top-left panel is the west end of the top row.
        BlockPos topLeft = base.offset(0, 2, 0), middle = base.offset(1, 1, 0);
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.StatusPanelBlock.master(level, middle).equals(topLeft), "the top-left panel holds the screen");
        var mid = level.getBlockState(middle);
        h.assertTrue(mid.getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.StatusPanelBlock.JOINED_UP)
                && mid.getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.StatusPanelBlock.JOINED_DOWN)
                && mid.getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.StatusPanelBlock.JOINED_LEFT)
                && mid.getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.StatusPanelBlock.JOINED_RIGHT), "the middle panel joins on every side");
        var master = (com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StatusPanelBlockEntity) level.getBlockEntity(topLeft);
        var other = (com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StatusPanelBlockEntity) level.getBlockEntity(middle);
        h.assertTrue(master.capacity() == 36 && other.capacity() == 36, "a 3x3 screen shows 36, got " + master.capacity());
        java.util.List<BlockPos> cubes = new java.util.ArrayList<>();
        for (int i = 0; i < 6; i++) {
            BlockPos c = base.offset(i, -1, 3);
            level.setBlockAndUpdate(c, ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState());
            cubes.add(c);
        }
        for (int i = 0; i < 5; i++) master.toggleLink(level, cubes.get(i));
        other.adopt(java.util.List.of(cubes.get(5))); // a link another panel had before it joined
        master.refresh(level, topLeft, level.getBlockState(topLeft));
        h.assertTrue(master.links().size() == 6 && other.links().isEmpty() && master.rows().size() == 6, "the top-left panel takes every link: got " + master.links().size());
        other.refresh(level, middle, mid);
        h.assertTrue(other.rows().isEmpty(), "the other panels draw nothing of their own");
        h.assertTrue(level.getBlockState(middle).getAnalogOutputSignal(level, middle, Direction.NORTH) == master.comparatorSignal(), "every panel reads the screen's signal");
        // Break the top-left panel: its links go next door, and what's left (an L) stops joining.
        level.setBlockAndUpdate(topLeft, Blocks.AIR.defaultBlockState());
        var neighbour = (com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StatusPanelBlockEntity) level.getBlockEntity(base.offset(1, 2, 0));
        h.assertTrue(neighbour.links().size() == 6, "its links went to its neighbour: got " + neighbour.links().size());
        h.assertTrue(!level.getBlockState(middle).getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.StatusPanelBlock.JOINED_UP),
                "eight panels in an L don't join");
        // Four across don't join either.
        level.setBlockAndUpdate(topLeft, panelState);
        h.assertTrue(level.getBlockState(middle).getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.StatusPanelBlock.JOINED_UP), "3x3 again: joined");
        for (int y = 0; y < 3; y++) level.setBlockAndUpdate(base.offset(3, y, 0), panelState);
        h.assertTrue(!level.getBlockState(middle).getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.StatusPanelBlock.JOINED_UP),
                "4 across is too wide: they stay separate");
        h.succeed();
    }

    /**
     * Its window's settings: moving a machine changes its order, a name shows instead of the block's (and an empty one
     * goes back), an alert switched off takes that machine's problem off the comparator, Problems first puts problems
     * at the top, and Working counts working machines instead. The names, order and settings survive a save and load.
     */
    static void statusPanelWindow(GameTestHelper h) {
        var level = h.getLevel();
        BlockPos base = h.absolutePos(new BlockPos(1, 1, 1));
        for (BlockPos p : BlockPos.betweenClosed(base.offset(0, -1, 0), base.offset(5, -1, 5))) level.setBlockAndUpdate(p, Blocks.DIRT.defaultBlockState());
        BlockPos panelPos = base.offset(0, 1, 0);
        level.setBlockAndUpdate(panelPos, ModBlocks.STATUS_PANEL.get().defaultBlockState());
        var panel = (com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StatusPanelBlockEntity) level.getBlockEntity(panelPos);
        BlockPos cube = base.offset(2, 0, 0), seeder = base.offset(4, 0, 3), furnace = base.offset(2, 0, 3);
        level.setBlockAndUpdate(cube, ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState());
        level.setBlockAndUpdate(seeder, ModBlocks.GRASS_SEEDER.get().defaultBlockState());
        level.setBlockAndUpdate(furnace, ModBlocks.WOOL_PACKER.get().defaultBlockState());
        level.setBlockAndUpdate(furnace.north(), ModBlocks.CREATIVE_GENERATOR.get().defaultBlockState());
        ((com.jax3.barelyfunctionalcontraptions.sheep.blockentity.WoolPackerBlockEntity) level.getBlockEntity(furnace)).setItem(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.WoolPackerBlockEntity.INPUT, ResourceWoolItem.create(IRON, 64));
        ((com.jax3.barelyfunctionalcontraptions.sheep.blockentity.GrassSeederBlockEntity) level.getBlockEntity(seeder)).work(level, seeder); // no fuel: a problem
        panel.toggleLink(level, cube);
        panel.toggleLink(level, seeder);
        panel.toggleLink(level, furnace);
        h.runAfterDelay(20, () -> {
            panel.refresh(level, panelPos, level.getBlockState(panelPos));
            h.assertTrue(panel.comparatorSignal() == 1, "one problem, got " + panel.comparatorSignal());
            panel.move(level, 2, -1);
            h.assertTrue(panel.links().get(1).equals(furnace) && panel.links().get(2).equals(seeder), "the packer moved up: " + panel.links());
            panel.rename(level, 0, "  Main bank  ");
            h.assertTrue(panel.rows().get(0).custom().equals("Main bank") && panel.rows().get(0).displayName().getString().equals("Main bank"), "renamed");
            panel.toggleAlert(level, 2);
            h.assertTrue(!panel.rows().get(2).alert() && panel.comparatorSignal() == 0, "the seeder's alert off: its problem doesn't count");
            panel.toggleAlert(level, 2);
            panel.cycleSort(level); // problems first
            h.assertTrue(panel.rows().get(0).pos().equals(seeder) && panel.rows().get(0).link() == 2, "problems first: the seeder on top, still link 2");
            panel.toggleSignal(level); // working
            h.assertTrue(panel.comparatorSignal() == 1, "Working: the furnace, got " + panel.comparatorSignal());
            // Saved and loaded again.
            var saved = panel.saveWithFullMetadata(level.registryAccess());
            var copy = (com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StatusPanelBlockEntity)
                    net.minecraft.world.level.block.entity.BlockEntity.loadStatic(panelPos, level.getBlockState(panelPos), saved, level.registryAccess());
            h.assertTrue(copy != null && copy.links().equals(panel.links()) && copy.sort() == panel.sort() && copy.signal() == panel.signal(), "saved and loaded");
            panel.rename(level, 0, "");
            h.assertTrue(panel.rows().stream().noneMatch(r -> r.link() == 0 && !r.custom().isEmpty()), "an empty name: its own name again");
            h.succeed();
        });
    }

    /**
     * A Static Generator links from its dome as well as its base (both are one machine: the second click unlinks it), and
     * an Echo Chamber from any of its blocks.
     */
    static void statusPanelBigMachines(GameTestHelper h) {
        var level = h.getLevel();
        BlockPos base = h.absolutePos(new BlockPos(1, 1, 1));
        level.setBlockAndUpdate(base, ModBlocks.STATUS_PANEL.get().defaultBlockState());
        var panel = (com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StatusPanelBlockEntity) level.getBlockEntity(base);
        BlockPos generator = base.offset(3, 0, 0);
        var gen = ModBlocks.STATIC_GENERATOR.get().defaultBlockState();
        level.setBlockAndUpdate(generator, gen);
        level.setBlockAndUpdate(generator.above(), gen.setValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.StaticGeneratorBlock.HALF,
                net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER));
        var LINKED = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StatusPanelBlockEntity.LinkResult.LINKED;
        var UNLINKED = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StatusPanelBlockEntity.LinkResult.UNLINKED;
        h.assertTrue(panel.toggleLink(level, generator.above()) == LINKED && panel.links().equals(java.util.List.of(generator)),
                "the dome links the generator (its base): got " + panel.links());
        h.assertTrue(panel.rows().get(0).name().equals(ModBlocks.STATIC_GENERATOR.get().getDescriptionId()), "it shows the Static Generator");
        h.assertTrue(panel.toggleLink(level, generator) == UNLINKED && panel.links().isEmpty(), "the base is the same machine: unlinked");
        // And with the wrench, the way a player does it: the panel, the dome, the panel again.
        var player = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        player.setPos(net.minecraft.world.phys.Vec3.atCenterOf(base.south(2)));
        ItemStack wrench = new ItemStack(com.jax3.barelyfunctionalcontraptions.mycelial.registry.ModItems.WRENCH.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, wrench);
        for (BlockPos click : new BlockPos[]{base, generator.above(), base}) {
            var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(click), Direction.NORTH, click, false);
            player.gameMode.useItemOn(player, level, wrench, InteractionHand.MAIN_HAND, hit);
        }
        h.assertTrue(panel.links().equals(java.util.List.of(generator)), "a wrench click on the dome links it: got " + panel.links());
        panel.toggleLink(level, generator);
        BlockPos front = base.offset(5, 0, 0);
        com.jax3.barelyfunctionalcontraptions.sheep.blocks.EchoChamberBlock.fill(level, front, ModBlocks.ECHO_CHAMBER.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.EchoChamberBlock.FACING, Direction.SOUTH));
        BlockPos corner = front.offset(1, 2, 0);
        h.assertTrue(level.getBlockState(corner).is(ModBlocks.ECHO_CHAMBER.get()), "the chamber's top corner");
        h.assertTrue(panel.toggleLink(level, corner) == LINKED && panel.rows().get(0).name().equals(ModBlocks.ECHO_CHAMBER.get().getDescriptionId()),
                "a corner of the Echo Chamber links it: got " + panel.links());
        h.succeed();
    }
}
