package com.jax3.barelyfunctionalcontraptions.sheep.gametest;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.compat.McTest;
import com.jax3.barelyfunctionalcontraptions.compat.Vanilla;
import com.google.gson.JsonParser;
import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.RedstoneMode;
import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.MachineStatus;
import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.MechanicalSeparatorBlockEntity;
import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.SeparatorInventory;
import com.jax3.barelyfunctionalcontraptions.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepInfusion;
import com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepInfusionEvents;
import com.jax3.barelyfunctionalcontraptions.sheep.items.ResourceWoolItem;
import com.jax3.barelyfunctionalcontraptions.sheep.recipe.SeparationLookup;
import com.jax3.barelyfunctionalcontraptions.registry.ModBlocks;
import com.jax3.barelyfunctionalcontraptions.registry.ModItems;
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

/** GameTests: Zero Point Modules, Hume Field Generator, Glow Panel, Sheep Treadmill, Thermal Reaction Chamber and Static Generator. Registered in {@link ModGameTests}. */
final class GeneratorGameTests {
    private GeneratorGameTests() {}

    /**
     * The Sheep Treadmill is two blocks long: placed facing the way the player
     * looks, it fills the block in front, won't place when that's taken, and breaking either half removes both.
     */
    static void sheepTreadmill(GameTestHelper h) {
        var block = ModBlocks.SHEEP_TREADMILL.get();
        var part = com.jax3.barelyfunctionalcontraptions.sheep.blocks.SheepTreadmillBlock.PART;
        var facing = com.jax3.barelyfunctionalcontraptions.sheep.blocks.SheepTreadmillBlock.FACING;
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(6, 0, 6))) h.setBlock(p, Blocks.STONE);
        java.util.function.BiConsumer<Player, BlockPos> use = (player, rel) -> {
            BlockPos floor = h.absolutePos(rel);
            player.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND,
                    new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(floor), net.minecraft.core.Direction.UP, floor, false)));
        };
        Player player = playerHolding(h, new ItemStack(ModItems.SHEEP_TREADMILL.get()));
        Direction looking = player.getDirection();
        use.accept(player, new BlockPos(3, 0, 3));
        BlockPos back = new BlockPos(3, 1, 3), front = back.relative(looking);
        h.assertTrue(h.getBlockState(back).is(block) && h.getBlockState(back).getValue(part) == 0 && h.getBlockState(back).getValue(facing) == looking,
                "the back is where it was placed, facing " + looking + ", was " + h.getBlockState(back));
        h.assertTrue(h.getBlockState(front).is(block) && h.getBlockState(front).getValue(part) == 1, "the front is the next block that way, was " + h.getBlockState(front));
        // Blocked: something in the way in front.
        BlockPos back2 = new BlockPos(1, 1, 1);
        h.setBlock(back2.relative(looking), Blocks.STONE);
        Player other = playerHolding(h, new ItemStack(ModItems.SHEEP_TREADMILL.get()));
        use.accept(other, new BlockPos(1, 0, 1));
        h.assertFalse(h.getBlockState(back2).is(block), "it won't place when the block in front is taken");
        h.getLevel().destroyBlock(h.absolutePos(front), true);
        h.runAfterDelay(2, () -> {
            h.assertTrue(h.getBlockState(back).isAir(), "breaking the front removes the back too, was " + h.getBlockState(back));
            // One treadmill item for the pair: only the back's loot table drops it.
            int dropped = h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(h.absolutePos(back)).inflate(3),
                    e -> e.getItem().is(ModItems.SHEEP_TREADMILL.get())).stream().mapToInt(e -> e.getItem().getCount()).sum();
            h.assertTrue(dropped == 1, "breaking it drops one treadmill, got " + dropped);
            h.succeed();
        });
    }

    /**
     * The Hume Field Generator takes a 2x2 area three blocks high: placing it
     * fills the eleven blocks east, south and above it, it won't place where one is taken, and breaking any removes all.
     */
    static void humeField(GameTestHelper h) {
        var block = ModBlocks.HUME_FIELD_GENERATOR.get();
        var part = com.jax3.barelyfunctionalcontraptions.sheep.blocks.HumeFieldGeneratorBlock.PART;
        // A solid floor to click on (the empty structure's floor would be replaced instead).
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(6, 0, 3))) h.setBlock(p, Blocks.STONE);
        Player player = playerHolding(h, new ItemStack(ModItems.HUME_FIELD_GENERATOR.get()));
        BlockPos floor = h.absolutePos(new BlockPos(1, 0, 1));
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(floor), net.minecraft.core.Direction.UP, floor, false);
        player.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        var layer = com.jax3.barelyfunctionalcontraptions.sheep.blocks.HumeFieldGeneratorBlock.LAYER;
        for (int p = 0; p < 4; p++) {
            for (int l = 0; l < 3; l++) {
                BlockPos at = new BlockPos(1 + (p & 1), 1 + l, 1 + (p >> 1));
                h.assertTrue(h.getBlockState(at).is(block) && h.getBlockState(at).getValue(part) == p && h.getBlockState(at).getValue(layer) == l,
                        "corner " + p + " layer " + l + " at " + at + ", was " + h.getBlockState(at));
            }
        }
        // Blocked: a stone where a corner would go.
        h.setBlock(new BlockPos(5, 3, 2), Blocks.STONE); // in its top layer
        Player other = playerHolding(h, new ItemStack(ModItems.HUME_FIELD_GENERATOR.get()));
        BlockPos floor2 = h.absolutePos(new BlockPos(4, 0, 1));
        other.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(other, InteractionHand.MAIN_HAND,
                new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(floor2), net.minecraft.core.Direction.UP, floor2, false)));
        h.assertFalse(h.getBlockState(new BlockPos(4, 1, 1)).is(block), "it won't place where a corner is taken");
        // Breaking the middle of the south-east column takes the rest with it.
        h.getLevel().destroyBlock(h.absolutePos(new BlockPos(2, 2, 2)), false);
        h.runAfterDelay(2, () -> {
            for (int p = 0; p < 4; p++) {
                for (int l = 0; l < 3; l++) {
                    BlockPos at = new BlockPos(1 + (p & 1), 1 + l, 1 + (p >> 1));
                    h.assertTrue(h.getBlockState(at).isAir(), "corner " + p + " layer " + l + " is gone too, was " + h.getBlockState(at));
                }
            }
            h.succeed();
        });
    }

    /**
     * Its field pulses every {@code pulseInterval} ticks on its own (counting down in its window), just sparks and a hum.
     * The generator is in the creative tab, out of the work-in-progress builds.
     */
    static void humeFieldPulse(GameTestHelper h) {
        int interval = ModConfigs.getInt(ModConfigs.SERVER.humeFieldPulseInterval);
        var be = humeFieldAt(h, new BlockPos(1, 1, 1));
        be.pulse(h.getLevel(), h.absolutePos(new BlockPos(1, 1, 1)));
        h.assertTrue(be.pulses() == 1, "it counted the pulse");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.registry.ContraptionsCreativeTab.SECTIONS.getFirst().items().get().stream()
                .anyMatch(stack -> stack.is(ModItems.HUME_FIELD_GENERATOR.get())), "it's in the creative tab's Power section");
        // On its own, it pulses every interval, counting down in between.
        h.runAfterDelay(5, () -> h.assertTrue(be.untilPulse() > 0 && be.untilPulse() <= interval, "counting down to a pulse: " + be.untilPulse()));
        h.runAfterDelay(interval + 5, () -> {
            h.assertTrue(be.pulses() == 2, "it pulsed again on its own in " + interval + " ticks, pulsed " + be.pulses());
            h.succeed();
        });
    }

    /**
     * A Machine Status Panel links a Hume Field Generator from any of its twelve blocks (its core holds it: clicking the
     * core next unlinks it). One with a cube against it reads Delivering, working, with its average FE/t; one alone
     * reads Nothing connected, a problem the panel's comparator counts.
     */
    static void humeFieldOnPanel(GameTestHelper h) {
        var level = h.getLevel();
        var fed = humeFieldAt(h, new BlockPos(1, 1, 1));
        cube(h, new BlockPos(0, 2, 1));
        var lone = humeFieldAt(h, new BlockPos(5, 1, 1));
        BlockPos at = h.absolutePos(new BlockPos(3, 1, 5));
        level.setBlockAndUpdate(at, ModBlocks.STATUS_PANEL.get().defaultBlockState());
        var panel = (com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StatusPanelBlockEntity) level.getBlockEntity(at);
        var LINKED = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StatusPanelBlockEntity.LinkResult.LINKED;
        var UNLINKED = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StatusPanelBlockEntity.LinkResult.UNLINKED;
        h.assertTrue(panel.toggleLink(level, h.absolutePos(new BlockPos(2, 3, 2))) == LINKED, "a top corner of the fed one links it");
        h.assertTrue(panel.toggleLink(level, h.absolutePos(new BlockPos(6, 2, 1))) == LINKED, "the middle of the lone one links it");
        h.assertTrue(panel.links().equals(List.of(fed.getBlockPos(), lone.getBlockPos())), "both by their cores: " + panel.links());
        h.runAfterDelay(30, () -> {
            panel.refresh(level, at, level.getBlockState(at));
            var rows = panel.rows();
            h.assertTrue(rows.size() == 2 && rows.get(0).name().equals(ModBlocks.HUME_FIELD_GENERATOR.get().getDescriptionId()), "it shows the Hume Field Generator: " + rows);
            var delivering = rows.get(0).report();
            h.assertTrue(delivering.status().equals("delivering") && delivering.level() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.MachineReports.Level.RUNNING,
                    "the fed one is working: " + delivering);
            h.assertTrue(delivering.number().equals(fed.average() + " FE/t"), "with its average: " + delivering.number() + " vs " + fed.average());
            var alone = rows.get(1).report();
            h.assertTrue(alone.status().equals("nothing_connected") && alone.level() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.MachineReports.Level.PROBLEM,
                    "the lone one is a problem: " + alone);
            h.assertTrue(panel.comparatorSignal() == 1, "which the comparator counts: " + panel.comparatorSignal());
            h.assertTrue(panel.toggleLink(level, fed.getBlockPos()) == UNLINKED && panel.links().equals(List.of(lone.getBlockPos())), "its core is the same machine: unlinked");
            h.succeed();
        });
    }

    /** Builds the whole 2x2x3 Hume Field Generator with its bottom north-west corner at {@code origin}. */
    /**
     * Sculk sheep near a Hume Field Generator tune its field: untuned it rolls 0-800 FE/t, and each Sculk sheep raises
     * the low end by 150 and the high end by 100 (four: 600-1,200), and its rolls stay inside the tuned range. A plain
     * sheep doesn't count. Its window shows how many.
     */
    static void humeFieldSculk(GameTestHelper h) {
        var be = humeFieldAt(h, new BlockPos(1, 1, 1));
        for (int z = 1; z <= 3; z++) sheepAt(h, new BlockPos(4, 1, z), BarelyFunctionalContraptions.id("warden"));
        sheepAt(h, new BlockPos(4, 1, 4), null);
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.HumeFieldGeneratorBlockEntity.steadyMin(0) == 0 && com.jax3.barelyfunctionalcontraptions.sheep.blockentity.HumeFieldGeneratorBlockEntity.steadyMax(0) == 800, "untuned it rolls 0-800");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.HumeFieldGeneratorBlockEntity.steadyMin(4) == 600 && com.jax3.barelyfunctionalcontraptions.sheep.blockentity.HumeFieldGeneratorBlockEntity.steadyMax(4) == 1200, "four Sculk sheep tune it to 600-1,200");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.HumeFieldGeneratorBlockEntity.steadyMin(6) == 600 && com.jax3.barelyfunctionalcontraptions.sheep.blockentity.HumeFieldGeneratorBlockEntity.steadyMax(6) == 1200, "a fifth and sixth sheep add nothing (four count)");
        int lo = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.HumeFieldGeneratorBlockEntity.steadyMin(3);
        int hi = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.HumeFieldGeneratorBlockEntity.steadyMax(3);
        h.assertTrue(lo == 450 && hi == 1100, "three tune it to 450-1,100, got " + lo + "-" + hi);
        int perRoll = ModConfigs.getInt(ModConfigs.SERVER.humeFieldTicksPerRoll);
        h.onEachTick(() -> {
            if (h.getTick() <= perRoll + 2) return; // its first roll after the sheep arrived
            h.assertTrue(be.sculk() == 3, "three Sculk sheep count, the plain one doesn't: " + be.sculk());
            h.assertTrue(be.generated() >= lo && be.generated() <= hi, "it made " + be.generated() + ", outside the tuned " + lo + "-" + hi);
        });
        h.runAfterDelay(perRoll * 4, () -> {
            var player = h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
            var menu = (com.jax3.barelyfunctionalcontraptions.sheep.menu.HumeFieldGeneratorMenu) be.createMenu(0, player.getInventory(), player);
            h.assertTrue(menu.getSculk() == 3 && menu.getRangeMin() == lo && menu.getRangeMax() == hi, "its window shows the tuned range");
            h.succeed();
        });
    }

    /**
     * Every {@code ticksPerRoll} ticks the Hume Field Generator rolls a random amount in its configured range, makes that
     * much each tick until the next roll, and pushes it into what touches it: a Hume Energy Cube against it gets exactly
     * what it delivered. It has no buffer: nothing can be taken from it, and on its own what it makes is lost.
     */
    static void humeFieldPower(GameTestHelper h) {
        int min = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.HumeFieldGeneratorBlockEntity.steadyMin(0), max = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.HumeFieldGeneratorBlockEntity.steadyMax(0); // no Sculk sheep: untuned
        var fed = humeFieldAt(h, new BlockPos(1, 1, 1));
        var target = cube(h, new BlockPos(0, 2, 1)); // against its west side, in its middle layer
        var alone = humeFieldAt(h, new BlockPos(5, 1, 1));
        var level = h.getLevel();
        for (int p = 0; p < 4; p++) {
            for (int l = 0; l < 3; l++) {
                for (Direction side : Direction.values()) {
                    h.assertTrue(level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK, h.absolutePos(new BlockPos(5 + (p & 1), 1 + l, 1 + (p >> 1))), side) == null,
                            "it has no buffer to offer on any face");
                }
            }
        }
        int perRoll = ModConfigs.getInt(ModConfigs.SERVER.humeFieldTicksPerRoll);
        // Each tick's amount, to see it hold steady between rolls.
        List<Integer> seen = new java.util.ArrayList<>();
        h.onEachTick(() -> {
            if (fed.generated() == 0) return; // not ticked yet
            h.assertTrue(fed.generated() >= min && fed.generated() <= max, "it made " + fed.generated() + " FE, outside " + min + "-" + max);
            h.assertTrue(alone.generated() >= min && alone.generated() <= max, "the lone one made " + alone.generated() + " FE");
            h.assertTrue(alone.delivered() == 0, "with nothing touching it, none goes anywhere (it's lost)");
            seen.add(fed.generated());
        });
        h.runAfterDelay(perRoll * 3 + 10, () -> {
            // Runs of the same amount: each a whole roll long, but the first (cut by when the test started looking).
            List<Integer> runs = new java.util.ArrayList<>();
            for (int i = 0; i < seen.size(); i++) {
                if (i == 0 || !seen.get(i).equals(seen.get(i - 1))) runs.add(1);
                else runs.set(runs.size() - 1, runs.getLast() + 1);
            }
            h.assertTrue(runs.size() >= 3, "it rolled a new amount at least three times in " + seen.size() + " ticks: " + runs);
            // A run can be two rolls or more if a roll happens to land on the same amount as the one before it.
            for (int r = 1; r < runs.size() - 1; r++) h.assertTrue(runs.get(r) % perRoll == 0, "each roll holds for " + perRoll + " ticks: " + runs);
            h.assertTrue(fed.totalDelivered() > 0 && target.group().amount() == fed.totalDelivered(),
                    "the cube got exactly what it delivered: " + target.group().amount() + " vs " + fed.totalDelivered());
            h.assertTrue(alone.totalDelivered() == 0, "the lone one delivered nothing");
            // A comparator against any of its blocks reads this roll against the most a tuned field makes.
            int most = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.HumeFieldGeneratorBlockEntity.rangeMax();
            int expected = fed.generated() <= 0 ? 0 : Math.min(15, (fed.generated() * 15 + most - 1) / most);
            for (BlockPos part : List.of(new BlockPos(1, 1, 1), new BlockPos(2, 3, 2), new BlockPos(1, 2, 2))) {
                int signal = level.getBlockState(h.absolutePos(part)).getAnalogOutputSignal(level, h.absolutePos(part), Direction.NORTH);
                h.assertTrue(signal == expected, "a comparator at " + part + " reads " + expected + " for " + fed.generated() + " FE/t, got " + signal);
            }
            h.succeed();
        });
    }

    /**
     * Its recipe (Blue Steel Blocks, Tinted Glass, two Hume Energy Cubes, a Nether Star and a Functional Machine Block)
     * makes one, and not without the star. Its window shows what the block entity knows: the output, what was taken,
     * the range, the status and a trace of the last ticks, lost red where nothing took it. Broken from any block, it
     * drops one generator.
     */
    static void humeFieldWindowRecipeDrop(GameTestHelper h) {
        ItemStack steel = new ItemStack(ModItems.BLUE_STEEL_BLOCK.get()), glass = new ItemStack(Items.TINTED_GLASS);
        ItemStack cubeItem = new ItemStack(ModItems.HUME_ENERGY_CUBE.get()), star = new ItemStack(Items.NETHER_STAR);
        ItemStack machine = new ItemStack(ModItems.FUNCTIONAL_MACHINE_BLOCK.get());
        ItemStack made = craft(h, 3, 3, List.of(steel, glass, steel, cubeItem, star, cubeItem, steel, machine, steel));
        h.assertTrue(made.is(ModItems.HUME_FIELD_GENERATOR.get()), "the recipe makes a Hume Field Generator, got " + made);
        h.assertTrue(craft(h, 3, 3, List.of(steel, glass, steel, cubeItem, ItemStack.EMPTY, cubeItem, steel, machine, steel)).isEmpty(), "not without the Nether Star");

        var fed = humeFieldAt(h, new BlockPos(1, 1, 1));
        cube(h, new BlockPos(0, 2, 1));
        var lone = humeFieldAt(h, new BlockPos(5, 1, 1));
        var player = McTest.mockServerPlayer(h, GameType.SURVIVAL);
        var menu = (com.jax3.barelyfunctionalcontraptions.sheep.menu.HumeFieldGeneratorMenu) fed.createMenu(0, player.getInventory(), player);
        var loneMenu = (com.jax3.barelyfunctionalcontraptions.sheep.menu.HumeFieldGeneratorMenu) lone.createMenu(1, player.getInventory(), player);
        // Every roll the fed one makes, in order, watched as it happens: a roll resets its countdown, so the countdown
        // going up (or set on the first look, if it has already rolled) is a new roll. A roll can be 0, or so small its
        // bar rounds to nothing, so the trace is checked against these rather than by counting bars.
        List<Integer> rolls = new java.util.ArrayList<>();
        int[] lastUntil = {-1};
        Runnable watch = () -> {
            int until = fed.untilRoll();
            if (lastUntil[0] < 0 ? until > 0 : until > lastUntil[0]) rolls.add(fed.generated());
            lastUntil[0] = until;
        };
        h.onEachTick(watch);
        h.runAfterDelay(40, () -> {
            watch.run(); // in case this runs before the watcher this tick (a repeat look changes nothing)
            h.assertTrue(menu.getGenerated() == fed.generated() && menu.getDelivered() == fed.delivered(), "the window shows this tick's output and what was taken");
            h.assertTrue(menu.getRangeMin() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.HumeFieldGeneratorBlockEntity.steadyMin(0) && menu.getRangeMax() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.HumeFieldGeneratorBlockEntity.steadyMax(0), "and its range (untuned, no Sculk sheep)");
            h.assertTrue(menu.getAverage() >= menu.getRangeMin() && menu.getAverage() <= menu.getRangeMax(), "an average within its range: " + menu.getAverage());
            h.assertTrue(menu.getStatus() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.HumeFieldGeneratorBlockEntity.Status.DELIVERING
                    || (fed.generated() == 0 && menu.getStatus() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.HumeFieldGeneratorBlockEntity.Status.IDLE),
                    "a cube takes everything: " + menu.getStatus()); // (an untuned field can roll 0 now and then)
            h.assertTrue(menu.getReceivers() == 1, "one block takes its power: " + menu.getReceivers());
            // 40 ticks is two or three rolls: they fill the trace's last slots, oldest first, and the rest are empty.
            h.assertTrue(rolls.size() >= 2 && rolls.size() <= 3, "two or three rolls in 40 ticks: " + rolls);
            int top = Math.max(1, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.HumeFieldGeneratorBlockEntity.rangeMax());
            int first = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.HumeFieldGeneratorBlockEntity.HISTORY - rolls.size();
            for (int i = 0; i < com.jax3.barelyfunctionalcontraptions.sheep.blockentity.HumeFieldGeneratorBlockEntity.HISTORY; i++) {
                int roll = i < first ? 0 : rolls.get(i - first);
                h.assertTrue(roll >= menu.getRangeMin() && roll <= menu.getRangeMax(), "roll " + roll + " within its range");
                float want = Math.min(255, (int) Math.round(255.0 * roll / top)) / 255F;
                h.assertTrue(Math.abs(menu.sampleHeight(i) - want) < 1e-4F, "trace slot " + i + " shows " + (i < first ? "nothing" : "roll " + roll)
                        + ": " + menu.sampleHeight(i) + ", rolls " + rolls);
                if (menu.sampleHeight(i) > 0F) h.assertTrue(menu.sampleTaken(i) > 0.99F, "all of it taken in slot " + i);
                h.assertTrue(loneMenu.sampleTaken(i) == 0F, "the lone one's trace is all lost, slot " + i);
            }
            h.assertTrue((loneMenu.getStatus() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.HumeFieldGeneratorBlockEntity.Status.NOTHING_CONNECTED
                            || (lone.generated() == 0 && loneMenu.getStatus() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.HumeFieldGeneratorBlockEntity.Status.IDLE))
                    && loneMenu.getLost() == loneMenu.getGenerated(), "on its own it loses everything: " + loneMenu.getStatus());
            // Broken from a top corner: one generator drops, not twelve.
            BlockPos origin = h.absolutePos(new BlockPos(1, 1, 1));
            h.getLevel().destroyBlock(h.absolutePos(new BlockPos(2, 3, 2)), true, player);
            h.runAfterDelay(3, () -> {
                var area = new net.minecraft.world.phys.AABB(origin).inflate(6);
                int dropped = h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, area,
                        i -> i.getItem().is(ModItems.HUME_FIELD_GENERATOR.get())).stream().mapToInt(i -> i.getItem().getCount()).sum();
                h.assertTrue(dropped == 1, "one Hume Field Generator drops, got " + dropped);
                h.assertTrue(h.getLevel().getBlockState(origin).isAir(), "and the whole machine is gone");
                h.succeed();
            });
        });
    }

    /** It counts grown sheep with their fleece on next to a comb in its pen, at their resource's charge, and no others. */
    static void staticCountsSheep(GameTestHelper h) {
        var be = buildStaticGenerator(h);
        BlockPos at = be.getBlockPos(), comb = at.east(2);
        var level = h.getLevel();
        be.scan(level, at);
        h.assertTrue(be.state() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StaticGeneratorBlockEntity.State.NEEDS_COMBS
                || be.combs().isEmpty(), "no combs yet");
        level.setBlockAndUpdate(comb, ModBlocks.COPPER_COMB.get().defaultBlockState());
        echoSheep(h, comb.south(), "iron");            // next to the comb: 100
        echoSheep(h, comb.north(), "copper");          // next to the comb: 150
        echoSheep(h, comb.west(), "iron").setSheared(true); // no fleece
        echoSheep(h, at.west(2).north(2), "iron");     // in the pen but nowhere near a comb
        be.scan(level, at);
        h.assertTrue(be.combs().size() == 1 && be.herd() == 2, "one comb and two sheep at it, got " + be.combs().size() + " and " + be.herd());
        h.assertTrue(be.generating() == 250, "Copper 150 and plain 100 make 250, got " + be.generating());
        h.succeed();
    }

    /** Comb stages give 100/75/50/25%, waxed 85% of that; an axe scrapes and Honeycomb waxes; worked combs wear, waxed ones don't. */
    static void staticCombs(GameTestHelper h) {
        var comb = ModBlocks.COPPER_COMB.get().defaultBlockState();
        var age = com.jax3.barelyfunctionalcontraptions.sheep.blocks.CopperCombBlock.AGE;
        var waxed = com.jax3.barelyfunctionalcontraptions.sheep.blocks.CopperCombBlock.WAXED;
        double[] expected = {1.0, 0.75, 0.5, 0.25};
        for (int a = 0; a < 4; a++) {
            h.assertTrue(Math.abs(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StaticGeneratorBlockEntity.efficiency(comb.setValue(age, a)) - expected[a]) < 1e-9,
                    "stage " + a + " gives " + expected[a]);
        }
        h.assertTrue(Math.abs(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StaticGeneratorBlockEntity.efficiency(comb.setValue(waxed, true)) - 0.85) < 1e-9, "waxed fresh gives 85%");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.CopperCombBlock.aged(comb.setValue(age, 1)).getValue(age) == 2, "it ages a stage");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.CopperCombBlock.aged(comb.setValue(waxed, true)).getValue(age) == 0, "but not when waxed");
        // Honeycomb waxes it; an axe takes the wax off, then scrapes a stage back.
        var be = buildStaticGenerator(h);
        BlockPos at = be.getBlockPos().east(2);
        var level = h.getLevel();
        level.setBlockAndUpdate(at, comb.setValue(age, 2));
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        java.util.function.Consumer<ItemStack> use = stack -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            level.getBlockState(at).useItemOn(stack, level, player, InteractionHand.MAIN_HAND,
                    new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(at), Direction.UP, at, false));
        };
        use.accept(new ItemStack(Items.HONEYCOMB));
        h.assertTrue(level.getBlockState(at).getValue(waxed) && level.getBlockState(at).getValue(age) == 2, "Honeycomb waxes it");
        use.accept(new ItemStack(Items.IRON_AXE));
        h.assertTrue(!level.getBlockState(at).getValue(waxed) && level.getBlockState(at).getValue(age) == 2, "an axe takes the wax off first");
        use.accept(new ItemStack(Items.IRON_AXE));
        h.assertTrue(level.getBlockState(at).getValue(age) == 1, "then scrapes a stage back");
        // Worked by a sheep, it wears; a waxed comb beside it, also worked, doesn't.
        BlockPos other = be.getBlockPos().west(2);
        level.setBlockAndUpdate(other, comb.setValue(waxed, true));
        echoSheep(h, at.south(), "iron");
        echoSheep(h, other.south(), "iron");
        h.runAfterDelay(25, () -> {
            h.assertTrue(be.wear(at) > 0 && be.wear(other) == 0, "the bare comb wears and the waxed one doesn't, got " + be.wear(at) + " and " + be.wear(other));
            h.succeed();
        });
    }

    /** The panel's quirk: a fully dusty panel makes half; a Brush cleans it (and wears a little). */
    static void glowPanelDust(GameTestHelper h) {
        BlockPos pos = new BlockPos(1, 1, 1);
        h.setBlock(pos, ModBlocks.GLOW_PANEL.get());
        h.setBlock(pos.above(3), Blocks.STONE);
        sheepAt(h, pos.above(), BarelyFunctionalContraptions.id("glow_ink"));
        var panel = h.getBlockEntity(pos, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.GlowPanelBlockEntity.class);
        int rate = com.jax3.barelyfunctionalcontraptions.config.ModConfigs.getInt(com.jax3.barelyfunctionalcontraptions.config.ModConfigs.SERVER.glowPanelLightRate);
        panel.setDust(100);
        h.runAfterDelay(25, () -> {
            int dusty = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.GlowPanelBlockEntity.afterDust(rate, 100);
            h.assertTrue(panel.generating() == dusty && dusty < rate, "a dusty panel makes " + dusty + " of " + rate + ", got " + panel.generating());
            Player player = h.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.BRUSH));
            h.useBlock(pos, player);
            h.assertTrue(panel.dust() == 0, "a Brush cleans it");
            h.assertTrue(player.getMainHandItem().getDamageValue() == 1, "and wears a little");
        });
        h.runAfterDelay(30, () -> {
            h.assertTrue(panel.generating() == rate, "clean, it makes the full " + rate + " again, got " + panel.generating());
            h.succeed();
        });
    }

    /** Its dome arcs the charge into its buffer, which goes out of its base into a Hume Energy Cube beside it. */
    static void staticArcs(GameTestHelper h) {
        var be = buildStaticGenerator(h);
        BlockPos at = be.getBlockPos();
        var level = h.getLevel();
        level.setBlockAndUpdate(at.east(2), ModBlocks.COPPER_COMB.get().defaultBlockState());
        echoSheep(h, at.east(2).south(), "copper");
        level.setBlockAndUpdate(at.west(), ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState());
        h.succeedWhen(() -> {
            var cube = level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK, at.west(), Direction.EAST);
            h.assertTrue(be.generating() == 150, "a Copper sheep makes 150 FE/t, got " + be.generating());
            h.assertTrue(cube != null && cube.getAmountAsLong() > 0, "the cube beside its base fills");
        });
    }

    /** Overcharged, it knocks anything in its pen back. Sheep are left alone. */
    static void staticShocks(GameTestHelper h) {
        var be = buildStaticGenerator(h);
        BlockPos at = be.getBlockPos();
        var level = h.getLevel();
        be.fillBuffer();
        be.setCharge(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StaticGeneratorBlockEntity.domeCapacity());
        // An armor stand: it doesn't wander, and gets pushed like anything else.
        var bare = Vanilla.ARMOR_STAND.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        bare.snapTo(at.getX() + 1.5, at.getY(), at.getZ() + 0.5, 0, 0);
        level.addFreshEntity(bare);
        Sheep sheep = echoSheep(h, at.south(2), "iron");
        double sheepStart = sheep.getZ();
        double bareStart = bare.getX();
        h.runAfterDelay(14, () -> {
            h.assertTrue(be.state() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StaticGeneratorBlockEntity.State.OVERCHARGED
                    || be.charge() < com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StaticGeneratorBlockEntity.domeCapacity(), "it's overcharged and shocking");
            h.assertTrue(bare.getX() - bareStart > 1.0, "the bare stand is knocked away from the dome, moved " + (bare.getX() - bareStart));
            h.assertTrue(Math.abs(sheep.getZ() - sheepStart) < 0.1, "and the sheep is left alone");
            h.succeed();
        });
    }

    /** A treadmill with food calls a grown sheep standing a few blocks away over to its belt, where it starts walking. */
    static void sheepTreadmillAttracts(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(6, 0, 6))) h.setBlock(p, Blocks.STONE);
        var be = treadmill(h, new BlockPos(1, 1, 2), false, 4);
        Sheep sheep = h.spawn(Vanilla.SHEEP, new BlockPos(5, 1, 5));
        h.succeedWhen(() -> h.assertTrue(be.state() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.SheepTreadmillBlockEntity.State.WALKING,
                "the sheep came over and is walking it, state " + be.state() + ", sheep at " + h.relativePos(sheep.blockPosition())));
    }

    /**
     * The Sheep Treadmill: a sheep on the belt with wheat walks it for 20 FE/t, held in the middle of the belt; a sheared
     * one runs lighter for 25; with no wheat it's hungry and makes nothing; a worn-out sheep stops to rest; and wheat is
     * eaten as it walks.
     */
    static void sheepTreadmillPower(GameTestHelper h) {
        BlockPos plainPos = new BlockPos(1, 1, 2), shornPos = new BlockPos(3, 1, 2), hungryPos = new BlockPos(5, 1, 2), tiredPos = new BlockPos(1, 1, 5);
        var plain = treadmill(h, plainPos, true, 1);
        var shorn = treadmill(h, shornPos, true, 1);
        var hungry = treadmill(h, hungryPos, true, 0);
        var tired = treadmill(h, tiredPos, true, 1);
        var empty = treadmill(h, new BlockPos(5, 1, 5), false, 1);
        sheepOn(h, shornPos).setSheared(true);
        // This one has nearly walked its limit.
        Sheep weary = sheepOn(h, tiredPos);
        weary.setData(com.jax3.barelyfunctionalcontraptions.registry.ModAttachments.TREADMILL_WALKER,
                new com.jax3.barelyfunctionalcontraptions.sheep.entity.TreadmillWalker(
                        com.jax3.barelyfunctionalcontraptions.sheep.blockentity.SheepTreadmillBlockEntity.walkLimit(weary) - 5, 0));
        h.runAfterDelay(20, () -> {
            h.assertTrue(plain.state() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.SheepTreadmillBlockEntity.State.WALKING
                    && plain.generating() == 20, "a sheep walks it for 20 FE/t, was " + plain.state() + " " + plain.generating());
            h.assertTrue(plain.getEnergyHandler().getAmountAsInt() >= 19 * 20, "and it stores what it makes, " + plain.getEnergyHandler().getAmountAsInt());
            h.assertTrue(plain.food().isEmpty(), "the sheep ate the wheat to walk");
            h.assertTrue(h.getBlockState(plainPos).getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.SheepTreadmillBlock.RUNNING), "the belt runs");
            var lane = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.SheepTreadmillBlockEntity.lane(h.absolutePos(plainPos), Direction.NORTH);
            h.assertTrue(sheepOn(h, plainPos).position().distanceTo(lane) < 0.01, "the sheep is held in the middle of the belt");
            h.assertTrue(shorn.generating() == 25, "a sheared sheep runs lighter: 25 FE/t, got " + shorn.generating());
            h.assertTrue(hungry.state() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.SheepTreadmillBlockEntity.State.HUNGRY
                    && hungry.getEnergyHandler().getAmountAsInt() == 0, "without wheat it's hungry and makes nothing, was " + hungry.state());
            h.assertTrue(tired.state() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.SheepTreadmillBlockEntity.State.RESTING
                    && weary.getData(com.jax3.barelyfunctionalcontraptions.registry.ModAttachments.TREADMILL_WALKER).resting(h.getLevel().getGameTime()),
                    "a worn-out sheep stops to rest, was " + tired.state());
            h.assertTrue(h.getLevel().getServer().getAdvancements().get(BarelyFunctionalContraptions.id(
                    com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.SHEEP_TREADMILL)) != null, "its advancement, Running Ewe Ragged, is loaded");
            h.assertTrue(empty.state() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.SheepTreadmillBlockEntity.State.NO_SHEEP
                    && empty.food().getCount() == 1, "with no sheep nothing happens and no wheat is eaten");
            h.succeed();
        });
    }

    /**
     * Two balanced pairs make the falloff's power for two pairs and use water; a Blaze Rod and Blue Ice burning
     * together double it; the power can be taken out of any face and water can't.
     */
    static void thermalPower(GameTestHelper h) {
        var type = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ThermalReactionChamberBlockEntity.class;
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ThermalReactionChamberBlockEntity.powerFrom(1) == 2500, "one pair makes 2,500 FE/t");
        int two = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ThermalReactionChamberBlockEntity.powerFrom(2);
        int six = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ThermalReactionChamberBlockEntity.powerFrom(6);
        h.assertTrue(two > 2500 && two < 5000 && six >= 9000 && six <= 11000, "more pairs add less each: two " + two + ", six " + six);
        var be = chamber(h, 2, 2, 16);
        h.runAfterDelay(30, () -> {
            h.assertTrue(be.state() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ThermalReactionChamberBlockEntity.State.REACTING, "two pairs react, state " + be.state());
            h.assertTrue(be.pairs() == 2 && be.balance() == 0, "it counts two balanced pairs, got " + be.pairs() + " / " + be.balance());
            h.assertTrue(be.generating() == two, "two pairs make " + two + " FE/t, got " + be.generating());
            h.assertTrue(be.getTank().getAmount() < 16_000, "it uses water");
            h.assertTrue(be.getEnergyHandler().getAmountAsInt() > 0, "and stores power");
            h.assertTrue(h.getBlockState(TRC).getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.ThermalReactionChamberBlock.ACTIVE), "its vents glow");
            var energy = h.getLevel().getCapability(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK, h.absolutePos(TRC), Direction.UP);
            var fluid = h.getLevel().getCapability(net.neoforged.neoforge.capabilities.Capabilities.Fluid.BLOCK, h.absolutePos(TRC), Direction.SOUTH);
            try (var tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) {
                h.assertTrue(energy.extract(1000, tx) == 1000, "power comes out");
                h.assertTrue(energy.insert(1000, tx) == 0, "and none goes in");
                h.assertTrue(fluid.extract(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ThermalReactionChamberBlockEntity.WATER, 1000, tx) == 0, "water doesn't come out");
            }
            be.setItem(0, new ItemStack(Items.BLAZE_ROD));
            be.setItem(1, new ItemStack(Items.BLUE_ICE));
            h.assertTrue(!be.canPlaceItem(0, new ItemStack(Items.BLUE_ICE)) && !be.canPlaceItem(1, new ItemStack(Items.BLAZE_ROD)), "each boost has its own slot");
        });
        h.runAfterDelay(40, () -> {
            h.assertTrue(be.getItem(0).isEmpty() && be.getItem(1).isEmpty(), "both boosts are lit");
            h.assertTrue(be.balance() == 0, "burning together they keep the balance");
            h.assertTrue(be.generating() == two * 2, "and double the power: " + be.generating());
            h.succeed();
        });
    }

    /** One pair with a bucket of water reacts until it runs dry, then stops and scalds a sheep standing in front. */
    static void thermalDry(GameTestHelper h) {
        var be = chamber(h, 1, 1, 1);
        Sheep bystander = sheepAt(h, new BlockPos(3, 1, 2), null);
        float health = bystander.getHealth();
        h.runAfterDelay(60, () -> {
            h.assertTrue(be.state() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ThermalReactionChamberBlockEntity.State.NO_WATER, "it stops without water, state " + be.state());
            h.assertTrue(be.generating() == 0, "and makes nothing");
            h.assertTrue(bystander.getHealth() < health, "its steam scalds whatever is in front of it");
            h.succeed();
        });
    }

    /**
     * A Snow sheep whose fleece is spent doesn't count, so the chamber waits for a partner for its Blaze sheep; infusing
     * it again renews the fleece and it reacts.
     */
    static void thermalFatigue(GameTestHelper h) {
        var be = chamber(h, 1, 0, 16);
        Sheep snow = sheepAt(h, new BlockPos(2, 1, 3), BarelyFunctionalContraptions.id("snow"));
        snow.setData(com.jax3.barelyfunctionalcontraptions.registry.ModAttachments.THERMAL_FATIGUE,
                new com.jax3.barelyfunctionalcontraptions.sheep.entity.ThermalFatigue(ModConfigs.getInt(ModConfigs.SERVER.thermalFatigueTicks)));
        h.runAfterDelay(25, () -> {
            h.assertTrue(be.state() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ThermalReactionChamberBlockEntity.State.NEEDS_HERDS,
                    "a spent sheep doesn't count, state " + be.state());
            h.assertTrue(be.spent() == 1, "it notices the spent sheep");
            h.assertTrue(be.instability() == 0, "and a lone Blaze sheep can't overheat it");
            var resource = SheepResourceRegistry.server().byId(BarelyFunctionalContraptions.id("snow")).orElseThrow();
            h.assertTrue(SheepInfusionEvents.checkSheep(snow, resource, false) == null, "a spent sheep can be infused again");
            SheepInfusionEvents.infuseFromAltar(h.getLevel(), snow, resource);
            h.assertTrue(!com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ThermalReactionChamberBlockEntity.isSpent(snow), "which renews its fleece");
        });
        h.runAfterDelay(50, () -> {
            h.assertTrue(be.state() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ThermalReactionChamberBlockEntity.State.REACTING, "then it reacts, state " + be.state());
            h.assertTrue(snow.getData(com.jax3.barelyfunctionalcontraptions.registry.ModAttachments.THERMAL_FATIGUE).ticks() > 0, "and the fleece wears again");
            h.succeed();
        });
    }

    /**
     * Two Blaze sheep against one Snow sheep, and a Sheep Attractor on the chamber: it calls the Snow sheep standing just outside its cold pen in,
     * evening the herds.
     */
    static void thermalAttracts(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(6, 0, 6))) h.setBlock(p, Blocks.STONE);
        var be = chamber(h, 2, 1, 16);
        fitAttractor(h, TRC, Direction.UP);
        Sheep stray = sheepAt(h, new BlockPos(1, 1, 0), BarelyFunctionalContraptions.id("snow"));
        stray.setNoAi(false);
        stray.goalSelector.removeAllGoals(goal -> true); // only the chamber moves it
        h.succeedWhen(() -> {
            h.assertTrue(be.coldCount() == 2 && be.hotCount() == 2, "the stray Snow sheep joins its pen, got " + be.hotCount() + " / " + be.coldCount());
            h.assertTrue(be.balance() == 0 || be.state() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ThermalReactionChamberBlockEntity.State.NO_WATER,
                    "and the herds are even, balance " + be.balance());
        });
    }

    /**
     * With its buffer full and nothing taking its power, a chamber makes nothing and uses no water, but still follows
     * its herds: two Blaze sheep against one Snow sheep move the needle and fill the danger bar.
     */
    static void thermalFull(GameTestHelper h) {
        var be = chamber(h, 2, 1, 16);
        be.fillBuffer();
        int water = be.getTank().getAmount();
        h.runAfterDelay(60, () -> {
            h.assertTrue(be.state() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ThermalReactionChamberBlockEntity.State.FULL, "its buffer is full, state " + be.state());
            h.assertTrue(be.generating() == 0 && be.getTank().getAmount() == water, "so it makes nothing and uses no water");
            h.assertTrue(be.balance() == 1, "but the needle follows the herds: one step hot, got " + be.balance());
            h.assertTrue(be.instability() > 0 && be.comparatorSignal() > 0, "and the danger still builds, " + be.instability());
            h.succeed();
        });
    }

    /** Two Blaze sheep against one Snow sheep run it hot: power drops, a comparator reads the danger, and it melts down. */
    static void thermalMeltdown(GameTestHelper h) {
        var be = chamber(h, 2, 1, 16);
        keepWatered(h);
        Sheep blaze = h.getLevel().getEntitiesOfClass(Sheep.class, new net.minecraft.world.phys.AABB(h.absolutePos(new BlockPos(4, 1, 1))).inflate(0.5)).getFirst();
        h.runAfterDelay(100, () -> {
            h.assertTrue(be.state() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ThermalReactionChamberBlockEntity.State.RUNNING_HOT, "it runs hot, state " + be.state());
            h.assertTrue(be.balance() == 1, "one step hot, got " + be.balance());
            h.assertTrue(be.generating() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ThermalReactionChamberBlockEntity.power(1, false, 1)
                    && be.generating() < 2500, "and loses a quarter of its power: " + be.generating());
            h.assertTrue(be.comparatorSignal() > 0, "a comparator reads the danger");
        });
        h.succeedWhen(() -> {
            h.assertBlockNotPresent(ModBlocks.THERMAL_REACTION_CHAMBER.get(), TRC);
            h.assertTrue(blaze.isSheared(), "the hot side's sheep are singed bare");
        });
    }

    /** One Blaze sheep against two Snow sheep run it cold until it freezes solid; mining the ice away thaws it. */
    static void thermalFreeze(GameTestHelper h) {
        var be = chamber(h, 1, 2, 16);
        keepWatered(h);
        boolean[] thawed = {false};
        h.onEachTick(() -> {
            if (be.frozen() && !thawed[0]) {
                h.assertTrue(h.getBlockState(TRC.above()).is(Blocks.PACKED_ICE), "it encases itself in Packed Ice");
                h.assertTrue(h.getBlockState(TRC).getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.ThermalReactionChamberBlock.FROZEN), "and frosts over");
                h.assertTrue(be.generating() == 0, "frozen, it makes nothing");
                thawed[0] = true;
                for (Direction dir : Direction.values()) {
                    if (h.getBlockState(TRC.relative(dir)).is(Blocks.PACKED_ICE)) h.setBlock(TRC.relative(dir), Blocks.AIR);
                }
            }
        });
        h.succeedWhen(() -> {
            h.assertTrue(thawed[0], "it froze");
            h.assertTrue(!be.frozen(), "with the ice gone it thaws");
        });
    }

    /**
     * Zero Point Energy Modules: a floor module (up) and a ceiling module (down) in one column link across open space
     * or glass; while their beam holds a Dragon sheep they make energyPerBlock FE/t per block of gap, split between
     * them, which they push into neighbours, and with none they make nothing.
     * A solid block in the way, two modules facing the same way, or modules with no gap don't link.
     */
    static void zeroPointModules(GameTestHelper h) {
        var linkedProp = com.jax3.barelyfunctionalcontraptions.sheep.blocks.ZeroPointEnergyModuleBlock.LINKED;
        int perBlock = ModConfigs.getInt(ModConfigs.SERVER.zpeEnergyPerBlock);
        BlockPos floor = new BlockPos(1, 1, 1), ceiling = new BlockPos(1, 4, 1);
        h.setBlock(floor, zpe(Direction.UP));
        h.setBlock(ceiling, zpe(Direction.DOWN));
        var low = zpeAt(h, floor);
        var high = zpeAt(h, ceiling);
        h.assertTrue(low.getLinkDistance() == 3 && high.getLinkDistance() == 3, "pair 3 apart links, got " + low.getLinkDistance() + "/" + high.getLinkDistance());
        h.assertTrue(low.getPairOutput() == 0 && !low.isHolding(), "with no Dragon sheep the pair makes nothing, got " + low.getPairOutput());
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ZeroPointEnergyModuleBlockEntity.pairOutput(3) == 2 * perBlock, "a 2-block gap with a Dragon sheep makes " + 2 * perBlock + " FE/t");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ZeroPointEnergyModuleBlockEntity.pairOutput(3, 0) == 0, "and nothing without one");
        h.assertTrue(low.getGenerating() + high.getGenerating() == low.getPairOutput(), "the two halves add up to the pair's output");
        h.assertTrue(low.getLink() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ZeroPointLink.LINKED, "linked reason");
        // Output limit: maxOutput, raised to the pair's whole output when that is bigger.
        int maxOutput = ModConfigs.getInt(ModConfigs.SERVER.zpeMaxOutput);
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ZeroPointEnergyModuleBlockEntity.outputLimit(0) == maxOutput,
                "an unlinked module gives out up to maxOutput");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ZeroPointEnergyModuleBlockEntity.outputLimit(maxOutput + 12_345) == maxOutput + 12_345,
                "a pair making more than maxOutput can give all of it out of one module");
        h.assertTrue(low.getOutputLimit() >= low.getPairOutput(), "the limit always covers the pair's output");

        // The GUI menu receives the module's numbers.
        var player = h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var menu = (com.jax3.barelyfunctionalcontraptions.sheep.menu.ZeroPointModuleMenu) low.createMenu(0, player.getInventory(), player);
        h.assertTrue(menu.getLink() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ZeroPointLink.LINKED && menu.getLinkDistance() == 3 && menu.facing() == Direction.UP, "menu shows the link");
        h.assertTrue(menu.getGenerating() == low.getGenerating() && menu.getPairOutput() == low.getPairOutput(), "menu shows generation");
        h.assertTrue(menu.getCapacity() == 2 * ModConfigs.getInt(ModConfigs.SERVER.zpeCapacity), "menu shows the pair's pooled buffer");
        var highMenu = (com.jax3.barelyfunctionalcontraptions.sheep.menu.ZeroPointModuleMenu) high.createMenu(1, player.getInventory(), player);
        h.assertTrue(highMenu.facing() == Direction.DOWN && highMenu.towards().equals("below"), "ceiling module's menu knows it points down");
        h.assertBlockProperty(floor, linkedProp, true);
        h.assertBlockProperty(ceiling, linkedProp, true);

        // Glass doesn't block the beam; stone does.
        h.setBlock(floor.above(2), Blocks.GLASS);
        h.assertTrue(zpeAt(h, floor).getLinkDistance() == 3, "glass in the gap keeps the link");
        // Stained glass colours the beam like a beacon's: the first sets the colour, a different one mixes in.
        int red = net.minecraft.world.item.DyeColor.RED.getTextureDiffuseColor();
        int yellow = net.minecraft.world.item.DyeColor.YELLOW.getTextureDiffuseColor();
        h.setBlock(floor.above(1), Vanilla.stainedGlass(DyeColor.RED));
        h.setBlock(floor.above(2), Vanilla.stainedGlassPane(DyeColor.YELLOW));
        int[] mixed = zpeAt(h, floor).getBeamSections();
        int[] expected = {0, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ZeroPointEnergyModuleBlockEntity.BEAM_COLOR, 1, red, 2, net.minecraft.util.ARGB.average(red, yellow)};
        h.assertTrue(java.util.Arrays.equals(mixed, expected), "red then yellow glass: " + java.util.Arrays.toString(mixed));
        h.assertTrue(zpeAt(h, floor).getBeamColor() == net.minecraft.util.ARGB.average(red, yellow), "the whole beam is drawn in the mixed colour");
        h.setBlock(floor.above(2), Vanilla.stainedGlassPane(DyeColor.RED));
        int[] same = zpeAt(h, floor).getBeamSections();
        h.assertTrue(java.util.Arrays.equals(same, new int[] {0, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ZeroPointEnergyModuleBlockEntity.BEAM_COLOR, 1, red}), "the same colour twice is one section: " + java.util.Arrays.toString(same));
        h.assertTrue(zpeAt(h, ceiling).getBeamSections().length == 0, "only the floor module keeps the colours");
        h.setBlock(floor.above(1), Blocks.AIR);
        h.assertTrue(java.util.Arrays.equals(zpeAt(h, floor).getBeamSections(), new int[] {0, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ZeroPointEnergyModuleBlockEntity.BEAM_COLOR, 2, red}), "a lone pane higher up starts there");
        h.assertTrue(zpeAt(h, floor).getBeamColor() == red, "a lone pane high up still colours the whole beam");
        h.setBlock(floor.above(2), Blocks.AIR);
        h.assertTrue(java.util.Arrays.equals(zpeAt(h, floor).getBeamSections(), new int[] {0, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ZeroPointEnergyModuleBlockEntity.BEAM_COLOR}), "no glass: all blue");
        h.assertTrue(zpeAt(h, floor).getBeamColor() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ZeroPointEnergyModuleBlockEntity.BEAM_COLOR, "no glass: blue beam");
        h.setBlock(floor.above(2), Blocks.STONE);
        h.assertTrue(zpeAt(h, floor).getLinkDistance() == 0 && zpeAt(h, ceiling).getLinkDistance() == 0, "stone in the gap breaks the link");
        h.assertTrue(zpeAt(h, floor).getLink() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ZeroPointLink.BLOCKED, "the floor module reports the beam is blocked");
        var blocked = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ZeroPointEnergyModuleBlockEntity.scan(h.getLevel(), h.absolutePos(floor), Direction.UP);
        h.assertTrue(blocked.stoppedAt() == 2, "the block is 2 above, got " + blocked.stoppedAt());
        h.assertBlockProperty(floor, linkedProp, false);
        h.assertTrue(zpeAt(h, floor).getGenerating() == 0, "unlinked modules make nothing");
        h.setBlock(floor.above(2), Blocks.AIR);

        // Both pointing up: no link.
        BlockPos sameA = new BlockPos(5, 1, 1), sameB = new BlockPos(5, 4, 1);
        h.setBlock(sameA, zpe(Direction.UP));
        h.setBlock(sameB, zpe(Direction.UP));
        h.assertTrue(zpeAt(h, sameA).getLinkDistance() == 0, "modules must face each other");
        h.assertTrue(zpeAt(h, sameA).getLink() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ZeroPointLink.WRONG_FACING, "reported as facing the wrong way");
        h.assertTrue(zpeAt(h, sameB).getLink() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ZeroPointLink.NO_MODULE, "nothing above the top one");
        // Touching (no gap): no link.
        BlockPos touchA = new BlockPos(5, 1, 5), touchB = new BlockPos(5, 2, 5);
        h.setBlock(touchA, zpe(Direction.UP));
        h.setBlock(touchB, zpe(Direction.DOWN));
        h.assertTrue(zpeAt(h, touchA).getLinkDistance() == 0, "modules need open space between them");
        h.assertTrue(zpeAt(h, touchA).getLink() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ZeroPointLink.TOO_CLOSE, "reported as too close");

        // A second pair with nothing attached, to check the pool: either module reaches both buffers.
        BlockPos poolLow = new BlockPos(3, 1, 5), poolHigh = new BlockPos(3, 4, 5);
        h.setBlock(poolLow, zpe(Direction.UP));
        h.setBlock(poolHigh, zpe(Direction.DOWN));
        var pLow = zpeAt(h, poolLow);
        var pHigh = zpeAt(h, poolHigh);
        // Dragon sheep in both beams, so both pairs make power.
        sheepAt(h, floor.above(), BarelyFunctionalContraptions.id("dragon"));
        sheepAt(h, poolLow.above(), BarelyFunctionalContraptions.id("dragon"));

        // A Hume Energy Cube touching only the floor module gets the pair's whole output, drawing the ceiling
        // module's half through the pool, so the ceiling module's buffer never builds up.
        BlockPos cubePos = new BlockPos(1, 1, 2);
        h.setBlock(cubePos, ModBlocks.HUME_ENERGY_CUBE.get());
        h.succeedWhen(() -> {
            var cube = h.getBlockEntity(cubePos, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EnergyCubeBlockEntity.class);
            int stored = cube.storage().getAmountAsInt();
            h.assertTrue(low.getPairOutput() == 2 * perBlock && pLow.getPairOutput() == 2 * perBlock, "both beams hold their Dragon sheep");
            h.assertTrue(stored >= 20 * low.getPairOutput(), "cube should receive the pair's full output, has " + stored);
            h.assertTrue(high.getEnergyStored() <= 2 * high.getGenerating(),
                    "the ceiling module's half is drawn through the floor module, still holds " + high.getEnergyStored());

            // The unattached pair: the ceiling module's capability holds and gives out both buffers.
            int own = pHigh.getEnergyStored(), other = pLow.getEnergyStored();
            h.assertTrue(own > 0 && other > 0, "both buffers of the idle pair charge");
            EnergyHandler pool = h.getLevel().getCapability(Capabilities.Energy.BLOCK, h.absolutePos(poolHigh), Direction.NORTH);
            h.assertTrue(pool != null && pool.getAmountAsLong() == own + other, "the ceiling module shows the whole pool");
            try (Transaction tx = Transaction.openRoot()) {
                int taken = pool.extract(Integer.MAX_VALUE, tx);
                h.assertTrue(taken == Math.min(own + other, pHigh.getOutputLimit()),
                        "all of the pool can be taken from one module, took " + taken + " of " + (own + other));
            } // not committed
            // The module only gives energy; nothing can be pushed into it.
            EnergyHandler handler = h.getLevel().getCapability(Capabilities.Energy.BLOCK, h.absolutePos(floor), Direction.NORTH);
            h.assertTrue(handler != null, "module exposes FE");
            try (Transaction tx = Transaction.openRoot()) {
                h.assertTrue(handler.insert(1000, tx) == 0, "modules don't accept FE");
            }
        });
    }

    /**
     * The beam hurts and ignites living things in it, with its own damage type, and leaves things beside it alone.
     * An iron golem (lots of health, no AI) stands on the floor module in the beam; a pig stands two blocks away.
     */
    /**
     * Two modules on facing walls link across the room just like a floor and ceiling pair: the east-pointing one leads
     * (keeps the odd FE and colours the beam), stained glass in the gap tints it, and the beam burns a pig standing in
     * it. A module placed against any face points away from that face.
     */
    static void zeroPointSideways(GameTestHelper h) {
        int perBlock = ModConfigs.getInt(ModConfigs.SERVER.zpeEnergyPerBlock);
        var block = ModBlocks.ZERO_POINT_ENERGY_MODULE.get();
        var facingProp = com.jax3.barelyfunctionalcontraptions.sheep.blocks.ZeroPointEnergyModuleBlock.FACING;
        // Placement: clicking each face of a block makes the module point out of that face.
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        for (Direction face : Direction.values()) {
            var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(h.absolutePos(new BlockPos(2, 5, 5))),
                    face, h.absolutePos(new BlockPos(2, 5, 5)), false);
            var context = new net.minecraft.world.item.context.BlockPlaceContext(h.getLevel(), player, InteractionHand.MAIN_HAND,
                    new ItemStack(block), hit);
            var placed = block.getStateForPlacement(context);
            h.assertTrue(placed != null && placed.getValue(facingProp) == face, "placed against the " + face + " face it points " + face);
        }

        BlockPos west = new BlockPos(0, 2, 2), east = new BlockPos(5, 2, 2);
        h.setBlock(west, zpe(Direction.EAST));
        h.setBlock(east, zpe(Direction.WEST));
        h.setBlock(new BlockPos(2, 2, 2), Vanilla.stainedGlass(DyeColor.RED));
        h.setBlock(new BlockPos(3, 1, 2), Blocks.STONE);
        var lead = zpeAt(h, west);
        var other = zpeAt(h, east);
        h.assertTrue(lead.getLinkDistance() == 5 && other.getLinkDistance() == 5, "a sideways pair 5 apart links, got "
                + lead.getLinkDistance() + "/" + other.getLinkDistance());
        h.assertTrue(lead.getPairOutput() == 0, "a sideways pair with no Dragon sheep makes nothing");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ZeroPointEnergyModuleBlockEntity.pairOutput(lead.getLinkDistance()) == 4 * perBlock,
                "a 4-block gap with a Dragon sheep makes " + 4 * perBlock + " FE/t");
        h.assertTrue(lead.getGenerating() >= other.getGenerating(), "the east-pointing module leads");
        h.assertTrue(lead.getBeamColor() == net.minecraft.world.item.DyeColor.RED.getTextureDiffuseColor(), "red glass in the gap tints the beam");
        var player2 = h.makeMockPlayer(GameType.SURVIVAL);
        var menu = (com.jax3.barelyfunctionalcontraptions.sheep.menu.ZeroPointModuleMenu) lead.createMenu(0, player2.getInventory(), player2);
        h.assertTrue(menu.facing() == Direction.EAST && menu.towards().equals("ahead"), "the GUI says the partner is ahead");
        // Facing the same way never links, sideways too.
        h.setBlock(east, zpe(Direction.EAST));
        h.assertTrue(zpeAt(h, west).getLink() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ZeroPointLink.WRONG_FACING,
                "a partner pointing the same way is reported");
        h.setBlock(east, zpe(Direction.WEST));
        zpeAt(h, west);
        zpeAt(h, east);
        var pig = h.spawnWithNoFreeWill(Vanilla.PIG, new BlockPos(3, 2, 2));
        float health = pig.getHealth();
        h.succeedWhen(() -> {
            h.assertTrue(pig.getHealth() < health || !pig.isAlive(), "the sideways beam hurts the pig standing in it");
            h.assertTrue(pig.isOnFire() || !pig.isAlive(), "and sets it on fire");
        });
    }

    /**
     * The beam catches a Dragon sheep that touches it and shuttles it from one module to the other and back, floating:
     * while it holds one the pair makes energyPerBlock FE/t per block of gap, split between the modules, and the beam
     * doesn't burn it. It holds one sheep: a second Dragon sheep is left alone. A plain sheep isn't caught. Breaking a
     * module lets the sheep go, with gravity and its own AI back as they were.
     */
    static void zeroPointDragons(GameTestHelper h) {
        int perBlock = ModConfigs.getInt(ModConfigs.SERVER.zpeEnergyPerBlock);
        BlockPos west = new BlockPos(0, 2, 2), east = new BlockPos(5, 2, 2);
        h.setBlock(west, zpe(Direction.EAST));
        h.setBlock(east, zpe(Direction.WEST));
        for (int x = 1; x <= 4; x++) h.setBlock(new BlockPos(x, 1, 2), Blocks.STONE);
        // The beam runs along y 2.5: a sheep standing on the stone at y 2 is in it.
        Sheep dragon = sheepAt(h, new BlockPos(2, 2, 2), BarelyFunctionalContraptions.id("dragon"));
        dragon.setNoAi(false);
        Sheep second = sheepAt(h, new BlockPos(4, 2, 2), BarelyFunctionalContraptions.id("dragon"));
        // A second pair with only a plain sheep in its beam: it isn't caught and the pair makes nothing.
        BlockPos plainFloor = new BlockPos(1, 1, 5), plainCeiling = new BlockPos(1, 4, 5);
        h.setBlock(plainFloor, zpe(Direction.UP));
        h.setBlock(plainCeiling, zpe(Direction.DOWN));
        sheepAt(h, new BlockPos(1, 2, 5), null);
        double[] seen = {Double.MAX_VALUE, -Double.MAX_VALUE};
        boolean[] released = {false};
        h.onEachTick(() -> {
            if (released[0]) return;
            seen[0] = Math.min(seen[0], dragon.getX());
            seen[1] = Math.max(seen[1], dragon.getX());
        });
        h.runAfterDelay(10, () -> {
            var lead = zpeAt(h, west);
            var other = zpeAt(h, east);
            h.assertTrue(lead.heldSheep() == dragon || lead.heldSheep() == second, "the beam caught a Dragon sheep");
            h.assertTrue(lead.isHolding() && other.isHolding(), "both modules know the beam holds one");
            h.assertTrue(lead.getPairOutput() == 4 * perBlock, "a 4-block gap with a Dragon sheep makes " + 4 * perBlock + ", got " + lead.getPairOutput());
            h.assertTrue(lead.getGenerating() + other.getGenerating() == lead.getPairOutput(), "the two halves add up");
            var plain = zpeAt(h, plainFloor);
            zpeAt(h, plainCeiling);
            h.assertTrue(!plain.isHolding() && plain.getPairOutput() == 0, "a plain sheep isn't caught");
            int signal = h.getBlockState(west).getAnalogOutputSignal(h.getLevel(), h.absolutePos(west), Direction.NORTH);
            h.assertTrue(signal == 4 && other.comparatorSignal() == 4, "a comparator reads the 4-block gap while it holds a Dragon sheep, got " + signal);
            h.assertTrue(h.getBlockState(plainFloor).getAnalogOutputSignal(h.getLevel(), h.absolutePos(plainFloor), Direction.NORTH) == 0, "and 0 for the pair making nothing");
            var player = h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
            var menu = (com.jax3.barelyfunctionalcontraptions.sheep.menu.ZeroPointModuleMenu) lead.createMenu(0, player.getInventory(), player);
            h.assertTrue(menu.getDragons() == 1, "its window shows the Dragon sheep");
        });
        h.runAfterDelay(120, () -> {
            var lead = zpeAt(h, west);
            Sheep held = lead.heldSheep();
            h.assertTrue(held != null, "still holding a sheep");
            Sheep free = held == dragon ? second : dragon;
            h.assertTrue(held.isNoGravity() && held.isNoAi(), "the held sheep floats, its own AI stopped");
            h.assertTrue(!free.getPersistentData().contains(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ZeroPointEnergyModuleBlockEntity.HELD_TAG), "the beam holds only one");
            for (Sheep s : List.of(dragon, second))
                h.assertTrue(s.isAlive() && s.getHealth() == s.getMaxHealth() && !s.isOnFire(), "the beam doesn't burn a Dragon sheep");
            if (held == dragon) {
                double west0 = h.absoluteVec(net.minecraft.world.phys.Vec3.atCenterOf(west)).x, east0 = h.absoluteVec(net.minecraft.world.phys.Vec3.atCenterOf(east)).x;
                h.assertTrue(seen[0] < west0 + 1.6 && seen[1] > east0 - 1.6, "it went from end to end: x " + seen[0] + " to " + seen[1]
                        + " between modules at " + west0 + " and " + east0);
            }
            released[0] = true;
            h.getLevel().destroyBlock(h.absolutePos(east), false);
            h.assertTrue(!held.isNoGravity() && held.isNoAi() == (held == second), "breaking a module lets it go, AI as it was");
            h.assertTrue(!held.getPersistentData().contains(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ZeroPointEnergyModuleBlockEntity.HELD_TAG), "and clears its tag");
            h.assertTrue(zpeAt(h, west).getPairOutput() == 0 && zpeAt(h, west).heldSheep() == null, "the lone module holds nothing");
            h.succeed();
        });
    }

    static void zeroPointBeamBurns(GameTestHelper h) {
        BlockPos floor = new BlockPos(3, 1, 3), ceiling = new BlockPos(3, 4, 3);
        h.setBlock(floor, zpe(Direction.UP));
        h.setBlock(ceiling, zpe(Direction.DOWN));
        zpeAt(h, floor);
        zpeAt(h, ceiling);
        var golem = h.spawnWithNoFreeWill(Vanilla.IRON_GOLEM, new BlockPos(3, 2, 3));
        var pig = h.spawnWithNoFreeWill(Vanilla.PIG, new BlockPos(5, 1, 3));
        var beamKey = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ZeroPointEnergyModuleBlockEntity.BEAM_DAMAGE;

        // A second beam with a cow in it: the cow burns to death.
        BlockPos cowFloor = new BlockPos(1, 1, 1), cowCeiling = new BlockPos(1, 4, 1);
        h.setBlock(cowFloor, zpe(Direction.UP));
        h.setBlock(cowCeiling, zpe(Direction.DOWN));
        zpeAt(h, cowFloor);
        zpeAt(h, cowCeiling);
        var cow = h.spawnWithNoFreeWill(Vanilla.COW, new BlockPos(1, 2, 1));

        h.succeedWhen(() -> {
            h.assertFalse(cow.isAlive(), "the cow in the beam dies");
            h.assertTrue(golem.getHealth() < golem.getMaxHealth(), "the golem in the beam is hurt, health " + golem.getHealth());
            h.assertTrue(golem.getLastDamageSource() != null && golem.getLastDamageSource().is(beamKey),
                    "hurt by the beam's own damage type, got " + golem.getLastDamageSource());
            h.assertTrue(golem.getRemainingFireTicks() > 0, "the golem is set on fire");
            h.assertTrue(pig.getHealth() == pig.getMaxHealth() && pig.getRemainingFireTicks() <= 0, "the pig beside the beam is untouched");
        });
    }

    static void glowPanel(GameTestHelper h) {
        // A Glow Ink sheep standing on it, with a roof over them (no sky, so only the sheep counts): the full light rate.
        BlockPos lit = new BlockPos(1, 1, 1);
        h.setBlock(lit, ModBlocks.GLOW_PANEL.get());
        h.setBlock(lit.above(3), Blocks.STONE);
        sheepAt(h, lit.above(), BarelyFunctionalContraptions.id("glow_ink"));
        var cube = cube(h, lit.east());
        // A plain sheep on a roofed panel: no light at all.
        BlockPos plain = new BlockPos(1, 1, 5);
        h.setBlock(plain, ModBlocks.GLOW_PANEL.get());
        h.setBlock(plain.above(3), Blocks.STONE);
        sheepAt(h, plain.above(), null);
        // Covered by stone: no light at all.
        BlockPos dark = new BlockPos(4, 1, 1);
        h.setBlock(dark, ModBlocks.GLOW_PANEL.get());
        h.setBlock(dark.above(), Blocks.STONE);
        h.runAfterDelay(25, () -> {
            var panel = h.getBlockEntity(lit, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.GlowPanelBlockEntity.class);
            int rate = com.jax3.barelyfunctionalcontraptions.config.ModConfigs.getInt(com.jax3.barelyfunctionalcontraptions.config.ModConfigs.SERVER.glowPanelLightRate);
            h.assertTrue(panel.sheepLit() && panel.generating() == rate, "a Glow Ink sheep gives the full " + rate + " FE/t, got " + panel.generating());
            var plainPanel = h.getBlockEntity(plain, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.GlowPanelBlockEntity.class);
            // (The Glow Ink sheep's own light reaches it a little, four blocks off.)
            h.assertTrue(!plainPanel.sheepLit() && plainPanel.generating() < rate, "a plain sheep doesn't count, got " + plainPanel.generating());
            h.assertTrue(panel.source() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.GlowPanelBlockEntity.Source.GLOW, "from glow light, got " + panel.source());
            var GLOW = com.jax3.barelyfunctionalcontraptions.sheep.blocks.GlowPanelBlock.GLOW;
            h.assertTrue(h.getBlockState(lit).getValue(GLOW) == 2, "a sheep's 40 of the best 60 FE/t lights the cells half way, got " + h.getBlockState(lit).getValue(GLOW));
            h.assertTrue(h.getBlockState(dark).getValue(GLOW) == 0, "a covered panel stays dark");
            java.util.function.IntUnaryOperator glowFor = com.jax3.barelyfunctionalcontraptions.sheep.blocks.GlowPanelBlock::glowFor;
            h.assertTrue(glowFor.applyAsInt(60) == 3 && glowFor.applyAsInt(40) == 2 && glowFor.applyAsInt(20) == 1
                    && glowFor.applyAsInt(1) == 1 && glowFor.applyAsInt(0) == 0, "full sun is brightest, dusk dim, nothing dark");
            h.assertTrue(h.getBlockState(lit).getLightEmission(h.getLevel(), h.absolutePos(lit)) == 2, "and it gives off light to match");
            int litSignal = h.getBlockState(lit).getAnalogOutputSignal(h.getLevel(), h.absolutePos(lit), Direction.NORTH);
            h.assertTrue(litSignal == 10 && panel.comparatorSignal() == 10, "a comparator reads its 40 of the best 60 FE/t as 10, got " + litSignal);
            h.assertTrue(h.getBlockState(dark).getAnalogOutputSignal(h.getLevel(), h.absolutePos(dark), Direction.NORTH) == 0, "and a covered panel as 0");
            h.assertTrue(cube.getEnergyHandler().getAmountAsLong() > 0, "it charges the cube beside it");
            var covered = h.getBlockEntity(dark, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.GlowPanelBlockEntity.class);
            h.assertTrue(covered.generating() == 0 && covered.getEnergyHandler().getAmountAsInt() == 0, "a covered panel makes nothing");
            h.assertTrue(cubeInsert(cubeFace(h, dark, net.minecraft.core.Direction.UP), 100) == 0, "nothing can be put into a panel");
            h.succeed();
        });
    }
}
