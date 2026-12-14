package com.jax3.barelyfunctionalcontraptions.gametest;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.compat.McTest;
import com.jax3.barelyfunctionalcontraptions.compat.Vanilla;
import com.google.gson.JsonParser;
import com.jax3.barelyfunctionalcontraptions.blockentity.RedstoneMode;
import com.jax3.barelyfunctionalcontraptions.blockentity.MachineStatus;
import com.jax3.barelyfunctionalcontraptions.blockentity.MechanicalSeparatorBlockEntity;
import com.jax3.barelyfunctionalcontraptions.blockentity.SeparatorInventory;
import com.jax3.barelyfunctionalcontraptions.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.entity.SheepInfusion;
import com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents;
import com.jax3.barelyfunctionalcontraptions.item.ResourceWoolItem;
import com.jax3.barelyfunctionalcontraptions.recipe.SeparationLookup;
import com.jax3.barelyfunctionalcontraptions.registry.ModBlocks;
import com.jax3.barelyfunctionalcontraptions.registry.ModItems;
import com.jax3.barelyfunctionalcontraptions.resource.SheepResource;
import com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry;
import com.jax3.barelyfunctionalcontraptions.resource.Separation;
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
import com.jax3.barelyfunctionalcontraptions.resource.SheepAppearance.Feature;

import static com.jax3.barelyfunctionalcontraptions.gametest.ModGameTests.*;

/** GameTests: Grass Seeder, Fleece Trawler and Herd Counter. Registered in {@link ModGameTests}. */
final class FarmMachineGameTests {
    private FarmMachineGameTests() {}

    /**
     * Its window's map works for any area: at 9x9 (radius 4) a cell a block, dirt in the corners where it is; at 17x17
     * (radius 8) 15x15 cells shared between blocks, each showing dirt if any of its blocks is dirt.
     */
    static void seederBigMap(GameTestHelper h) {
        var radius = ModConfigs.SERVER.seederRadius;
        int old = radius.get();
        try {
            for (int[] test : new int[][]{{4}, {8}}) {
                int r = test[0], size = r * 2 + 1;
                radius.set(r);
                for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(size - 1, 0, size - 1))) h.setBlock(p, Blocks.GRASS_BLOCK);
                for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 1, 0), new BlockPos(size - 1, 2, size - 1))) h.setBlock(p, Blocks.AIR);
                BlockPos at = h.absolutePos(new BlockPos(r, 1, r));
                h.getLevel().setBlockAndUpdate(at, ModBlocks.GRASS_SEEDER.get().defaultBlockState());
                var be = (com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity) h.getLevel().getBlockEntity(at);
                h.getLevel().setBlockAndUpdate(at.offset(-r, -1, -r), Blocks.DIRT.defaultBlockState());
                h.getLevel().setBlockAndUpdate(at.offset(r, -1, r), Blocks.DIRT.defaultBlockState());
                h.getLevel().setBlockAndUpdate(at.offset(3, -1, 0), Blocks.DIRT.defaultBlockState());
                be.work(h.getLevel(), at);
                h.assertTrue(be.reach() == r, "reach " + r + ", got " + be.reach());
                int cells = com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity.mapCells(size);
                h.assertTrue(cells == Math.min(size, 15), size + " across: " + cells + " cells");
                int[] map = be.mapForTests();
                java.util.function.BiFunction<Integer, Integer, Integer> cell = (dx, dz) -> com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity.tile(map,
                        com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity.mapCell(dz + r, size) * cells
                                + com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity.mapCell(dx + r, size));
                int dirt = com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity.TILE_DIRT;
                int grass = com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity.TILE_GRASS;
                h.assertTrue(cell.apply(-r, -r) == dirt, size + "x" + size + ": the north-west corner shows dirt, got " + cell.apply(-r, -r));
                h.assertTrue(cell.apply(r, r) == dirt, size + "x" + size + ": the south-east corner shows dirt, got " + cell.apply(r, r));
                h.assertTrue(cell.apply(3, 0) == dirt, size + "x" + size + ": the dirt east of it shows, got " + cell.apply(3, 0));
                h.assertTrue(cell.apply(-r, 0) == grass, size + "x" + size + ": grass shows as grass, got " + cell.apply(-r, 0));
                h.getLevel().setBlockAndUpdate(at, Blocks.AIR.defaultBlockState());
            }
        } finally {
            radius.set(old);
        }
        h.succeed();
    }

    /** With no fuel it leaves eaten dirt bare; a Bone Meal regrasses it, a block every turn, eight blocks to the Bone Meal. */
    static void seederBoneMeal(GameTestHelper h) {
        var be = buildSeeder(h, new int[]{1, 0}, new int[]{-2, 2}, new int[]{0, -1});
        BlockPos at = be.getBlockPos();
        var level = h.getLevel();
        be.work(level, at);
        h.assertTrue(be.status() == com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity.Status.NO_FUEL && be.dirt() == 3,
                "no fuel: the dirt stays, got " + be.status() + " with " + be.dirt() + " dirt");
        h.assertTrue(be.insertBoneMeal(new ItemStack(Items.BONE_MEAL, 1)) == 1, "it takes Bone Meal");
        for (int i = 0; i < 3; i++) be.work(level, at);
        for (int[] d : new int[][]{{1, 0}, {-2, 2}, {0, -1}}) {
            h.assertTrue(level.getBlockState(at.offset(d[0], -1, d[1])).is(Blocks.GRASS_BLOCK), "the dirt at " + d[0] + "," + d[1] + " is grass again");
        }
        h.assertTrue(be.boneMeal().isEmpty() && be.boneCharges() == 5, "one Bone Meal opened, 5 of its 8 blocks left, got " + be.boneMeal() + " and " + be.boneCharges());
        h.assertTrue(be.tended() == 3 && be.status() == com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity.Status.TENDING,
                "three blocks tended, got " + be.tended());
        h.succeed();
    }

    /** With power and water it uses them (800 FE and 10 mB a block) and keeps its Bone Meal. */
    static void seederPower(GameTestHelper h) {
        var be = buildSeeder(h, new int[]{2, 2});
        BlockPos at = be.getBlockPos();
        be.insertBoneMeal(new ItemStack(Items.BONE_MEAL, 4));
        be.fillEnergy();
        be.getTank().fill(1000);
        int energy = be.getEnergyHandler().getAmountAsInt();
        be.work(h.getLevel(), at);
        h.assertTrue(h.getLevel().getBlockState(at.offset(2, -1, 2)).is(Blocks.GRASS_BLOCK), "the dirt is grass again");
        h.assertTrue(energy - be.getEnergyHandler().getAmountAsInt() == 800 && be.getTank().getAmount() == 990,
                "800 FE and 10 mB used, got " + (energy - be.getEnergyHandler().getAmountAsInt()) + " FE and " + be.getTank().getAmount() + " mB left");
        h.assertTrue(be.boneMeal().getCount() == 4 && be.boneCharges() == 0, "its Bone Meal kept, got " + be.boneMeal());
        h.succeed();
    }

    /** Once it's all grass it grows short grass on 40% of it (10 of 24), then rests without using fuel. */
    static void seederShortGrass(GameTestHelper h) {
        var be = buildSeeder(h);
        BlockPos at = be.getBlockPos();
        be.setTrim(true); // so it doesn't start overgrowing once it's green
        be.insertBoneMeal(new ItemStack(Items.BONE_MEAL, 8));
        for (int i = 0; i < 14; i++) be.work(h.getLevel(), at);
        int planted = 0;
        for (BlockPos p : com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity.ground(at)) {
            if (h.getLevel().getBlockState(p.above()).is(Blocks.SHORT_GRASS)) planted++;
        }
        h.assertTrue(planted == 10 && be.tended() == 10, "short grass on 10 of 24, got " + planted + " (" + be.tended() + " tended)");
        h.assertTrue(be.status() == com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity.Status.ALL_GREEN, "then it rests, got " + be.status());
        h.assertTrue(be.boneMeal().getCount() == 6 && be.boneCharges() == 6, "10 blocks of Bone Meal used, got " + be.boneMeal().getCount() + " + " + be.boneCharges());
        h.succeed();
    }

    /**
     * A sheared sheep in its area grazes (eating the grass under it to dirt) and regrows its wool much sooner than on its
     * own; one with its fleece on is left alone.
     */
    static void seederGrazing(GameTestHelper h) {
        var be = buildSeeder(h);
        BlockPos at = be.getBlockPos();
        var level = h.getLevel();
        be.insertBoneMeal(new ItemStack(Items.BONE_MEAL, 64));
        Sheep sheared = Vanilla.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        sheared.snapTo(at.getX() + 2.5, at.getY(), at.getZ() + 0.5, 0, 0);
        sheared.setNoAi(true); // so only the seeder makes it graze
        sheared.setSheared(true);
        level.addFreshEntity(sheared);
        Sheep fleeced = Vanilla.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        fleeced.snapTo(at.getX() - 1.5, at.getY(), at.getZ() + 0.5, 0, 0);
        fleeced.setNoAi(true);
        level.addFreshEntity(fleeced);
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity.grazeChance() > 0.1,
                "a sheared sheep grazes about 1 in 9 turns, got " + com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity.grazeChance());
        // 200 turns: the chance it never grazes is about 4 in 100 billion.
        for (int i = 0; i < 200 && sheared.isSheared(); i++) be.work(level, at);
        h.assertTrue(!sheared.isSheared(), "the sheared sheep grazed and regrew its wool");
        h.assertTrue(!fleeced.isSheared() && level.getBlockState(fleeced.blockPosition().below()).is(Blocks.GRASS_BLOCK), "the fleeced sheep was left alone");
        h.succeed();
    }

    /**
     * Left green with nothing to do and Trim off, its short grass shoots up into tall grass; with Trim on, it cuts it all
     * back to short grass and stays green.
     */
    static void seederOvergrowth(GameTestHelper h) {
        var be = buildSeeder(h);
        BlockPos at = be.getBlockPos();
        var level = h.getLevel();
        be.insertBoneMeal(new ItemStack(Items.BONE_MEAL, 64));
        boolean overgrown = false;
        for (int i = 0; i < 300; i++) {
            be.work(level, at);
            overgrown |= be.status() == com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity.Status.OVERGROWN;
        }
        h.assertTrue(overgrown && be.tallGrass() > 10, "it overgrew, got " + be.tallGrass() + " tall grass");
        int tall = 0;
        for (BlockPos p : com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity.ground(at)) {
            if (level.getBlockState(p.above()).is(Blocks.TALL_GRASS) && level.getBlockState(p.above(2)).is(Blocks.TALL_GRASS)) tall++;
        }
        h.assertTrue(tall == be.tallGrass(), "the tall grass is in the world, both halves: " + tall);
        be.setTrim(true);
        for (int i = 0; i < 60; i++) be.work(level, at);
        h.assertTrue(be.tallGrass() == 0 && be.status() == com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity.Status.ALL_GREEN,
                "trimmed back, got " + be.tallGrass() + " tall grass and " + be.status());
        for (BlockPos p : com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity.ground(at)) {
            h.assertTrue(!level.getBlockState(p.above(2)).is(Blocks.TALL_GRASS), "no tall grass left at " + p);
        }
        h.succeed();
    }

    /**
     * It counts the sheep in front of its screen, not the one behind it: every sheep, ready and sheared ones, lambs,
     * ones low on infusion, and how many of each resource; a filter narrows each mode to one resource.
     */
    static void herdCounterCounts(GameTestHelper h) {
        var be = buildHerdCounter(h);
        BlockPos at = be.getBlockPos();
        var level = h.getLevel();
        echoSheep(h, at.offset(-1, 0, 2), "iron");
        echoSheep(h, at.offset(1, 0, 2), "iron");
        echoSheep(h, at.offset(0, 0, 3), "iron").setSheared(true);
        plainSheep(h, at.offset(-2, 0, 3)).setAge(-24000);
        Sheep gold = echoSheep(h, at.offset(2, 0, 3), "gold");
        SheepInfusionEvents.setInfusion(gold, new SheepInfusion(Optional.of(BarelyFunctionalContraptions.id("gold")), 1, 0)); // one shearing left
        plainSheep(h, at.offset(0, 0, -2)); // behind its screen: not in its pen
        var state = level.getBlockState(at);
        be.count(level, at, state);
        h.assertTrue(be.total() == 5 && be.lambs() == 1 && be.sheared() == 1 && be.ready() == 3 && be.lowInfusion() == 1,
                "5 sheep: 1 lamb, 1 sheared, 3 ready, 1 low on infusion; got " + be.total() + ", " + be.lambs() + ", " + be.sheared() + ", " + be.ready() + ", " + be.lowInfusion());
        h.assertTrue(be.byResource().getOrDefault(BarelyFunctionalContraptions.id("iron").toString(), 0) == 3
                        && be.byResource().keySet().iterator().next().equals(BarelyFunctionalContraptions.id("iron").toString()),
                "3 iron sheep, the most, got " + be.byResource());
        h.assertTrue(be.value() == 5 && be.comparatorSignal() == 5, "Count: 5, signal 5, got " + be.value() + " / " + be.comparatorSignal());
        be.setFilter(ResourceWoolItem.create(BarelyFunctionalContraptions.id("iron"), 1));
        be.count(level, at, state);
        h.assertTrue(be.value() == 3, "Count, iron only: 3, got " + be.value());
        be.setMode(com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity.Mode.READY);
        be.count(level, at, state);
        h.assertTrue(be.value() == 2, "Ready, iron only: 2, got " + be.value());
        be.setMode(com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity.Mode.SHEARED);
        be.count(level, at, state);
        h.assertTrue(be.value() == 1, "Sheared, iron only: 1, got " + be.value());
        be.setFilter(ItemStack.EMPTY);
        be.setMode(com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity.Mode.LAMBS);
        be.count(level, at, state);
        h.assertTrue(be.value() == 1, "Lambs: 1, got " + be.value());
        be.setFilter(new ItemStack(Items.SHEEP_SPAWN_EGG));
        be.count(level, at, state);
        h.assertTrue(be.value() == 1, "Lambs, plain only (a sheep's egg): 1, got " + be.value());
        be.setFilter(ItemStack.EMPTY);
        be.setMode(com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity.Mode.LOW_INFUSION);
        be.count(level, at, state);
        h.assertTrue(be.value() == 1 && be.comparatorSignal() == 1, "Low on infusion: 1, got " + be.value());
        h.succeed();
    }

    /**
     * A sheep dashing past is now and then counted twice (and otherwise once); with Steady on, the count is averaged, and
     * settles back to exactly 1 once the sheep stops.
     */
    static void herdCounterSteady(GameTestHelper h) {
        var be = buildHerdCounter(h);
        BlockPos at = be.getBlockPos();
        var level = h.getLevel();
        var state = level.getBlockState(at);
        Sheep sheep = plainSheep(h, at.offset(0, 0, 2));
        int min = Integer.MAX_VALUE, max = 0;
        for (int i = 0; i < 60; i++) {
            sheep.setDeltaMovement(0.5, 0, 0);
            be.count(level, at, state);
            min = Math.min(min, be.value());
            max = Math.max(max, be.value());
        }
        h.assertTrue(min == 1 && max == 2, "a dashing sheep is counted once, and now and then twice: got " + min + " to " + max);
        sheep.setDeltaMovement(0, 0, 0);
        be.count(level, at, state);
        h.assertTrue(be.value() == 1 && !be.doubled(), "standing still, once: got " + be.value());
        be.setSteady(true);
        for (int i = 0; i < 5; i++) {
            sheep.setDeltaMovement(0.5, 0, 0);
            be.count(level, at, state);
        }
        h.assertTrue(be.value() >= 1 && be.value() <= 2, "steady while it dashes: between 1 and 2, got " + be.value());
        for (int i = 0; i < 5; i++) {
            sheep.setDeltaMovement(0, 0, 0);
            be.count(level, at, state);
        }
        h.assertTrue(be.value() == 1, "steady once it stops: 1, got " + be.value());
        h.succeed();
    }

    /** Full mode reads 0 until it counts its target, then 15. */
    static void herdCounterFull(GameTestHelper h) {
        var be = buildHerdCounter(h);
        BlockPos at = be.getBlockPos();
        var level = h.getLevel();
        be.setMode(com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity.Mode.FULL);
        be.setTarget(3);
        plainSheep(h, at.offset(-1, 0, 2));
        plainSheep(h, at.offset(1, 0, 2));
        be.count(level, at, level.getBlockState(at));
        h.assertTrue(be.value() == 2 && be.comparatorSignal() == 0, "2 of 3: signal 0, got " + be.comparatorSignal());
        plainSheep(h, at.offset(0, 0, 4));
        be.count(level, at, level.getBlockState(at));
        h.assertTrue(be.value() == 3 && be.comparatorSignal() == 15, "3 of 3: signal 15, got " + be.comparatorSignal());
        h.assertTrue(level.getBlockState(at).getAnalogOutputSignal(level, at, Direction.NORTH) == 15, "the comparator reads it");
        h.succeed();
    }

    /** No water: No water. Water but no Tide sheep (a plain one doesn't count): No sheep. A Tide sheep swimming: Hauling. */
    static void trawlerNeeds(GameTestHelper h) {
        var be = trawler(h, false);
        var NO_WATER = com.jax3.barelyfunctionalcontraptions.blockentity.FleeceTrawlerBlockEntity.Status.NO_WATER;
        be.look(h.getLevel());
        h.assertTrue(be.status() == NO_WATER, "a dry pit: " + be.status());
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(3, 2, 2), new BlockPos(5, 3, 4))) h.setBlock(p, Blocks.WATER);
        sheepAt(h, new BlockPos(3, 2, 3), null);
        be.look(h.getLevel());
        h.assertTrue(be.pool() == 18 && be.status() == com.jax3.barelyfunctionalcontraptions.blockentity.FleeceTrawlerBlockEntity.Status.NO_SHEEP,
                "18 water and a plain sheep: " + be.pool() + " " + be.status());
        sheepAt(h, new BlockPos(5, 2, 3), BarelyFunctionalContraptions.id("tide"));
        h.runAfterDelay(5, () -> { // (once it's ticked, the game knows it's in the water)
            be.look(h.getLevel());
            h.assertTrue(be.sheepCount() == 1 && be.status() == com.jax3.barelyfunctionalcontraptions.blockentity.FleeceTrawlerBlockEntity.Status.HAULING,
                    "a Tide sheep swimming: " + be.sheepCount() + " " + be.status());
            var report = com.jax3.barelyfunctionalcontraptions.blockentity.MachineReports.report(be);
            h.assertTrue(report != null && report.status().equals("hauling"), "the status panel: " + report);
            h.succeed();
        });
    }

    /** A plain haul brings up fishing loot; with Iron Wool on its lure, Raw Iron, the wool lasting 8 resource hauls. */
    static void trawlerLures(GameTestHelper h) {
        var be = trawler(h, true);
        sheepAt(h, new BlockPos(4, 2, 3), BarelyFunctionalContraptions.id("tide"));
        be.look(h.getLevel());
        var random = net.minecraft.util.RandomSource.create(7);
        be.haul(h.getLevel(), random, false, false, false);
        int caught = 0;
        for (int i = 1; i < be.getContainerSize(); i++) caught += be.getItem(i).getCount();
        h.assertTrue(caught > 0, "a haul of fishing loot");
        for (int i = 1; i < be.getContainerSize(); i++) be.setItem(i, ItemStack.EMPTY);
        ItemStack wool = ResourceWoolItem.create(IRON, 2);
        h.assertTrue(be.addLure(wool) == 2 && wool.isEmpty(), "two Iron Wool go in as lures");
        h.assertFalse(be.canPlaceItem(com.jax3.barelyfunctionalcontraptions.blockentity.FleeceTrawlerBlockEntity.LURE, new ItemStack(com.jax3.barelyfunctionalcontraptions.compat.Vanilla.wool(net.minecraft.world.item.DyeColor.WHITE))), "plain wool isn't a lure");
        for (int i = 0; i < 8; i++) be.haul(h.getLevel(), random, false, false, true);
        int iron = 0;
        for (int i = 1; i < be.getContainerSize(); i++) if (be.getItem(i).is(Items.RAW_IRON)) iron += be.getItem(i).getCount();
        h.assertTrue(iron >= 8 && iron <= 16, "8 lured hauls of Raw Iron: " + iron);
        h.assertTrue(be.getItem(com.jax3.barelyfunctionalcontraptions.blockentity.FleeceTrawlerBlockEntity.LURE).getCount() == 1, "one wool used up for 8 hauls");
        be.haul(h.getLevel(), random, false, false, true);
        h.assertTrue(be.getItem(com.jax3.barelyfunctionalcontraptions.blockentity.FleeceTrawlerBlockEntity.LURE).isEmpty(), "the ninth starts on the second wool");
        h.succeed();
    }

    /**
     * Range and Yield in the trawler: a Range card widens its pool a block each side and reaches a block further out,
     * and water past the 7x7 hauls faster; a Yield card brings up one more of each catch (8 lured hauls: 16 to 24 iron).
     */
    static void trawlerRangeAndYield(GameTestHelper h) {
        var be = trawler(h, true);
        var plain = be.poolBox();
        be.upgrades().setItem(0, new ItemStack(ModItems.RANGE_UPGRADE.get()));
        var wide = be.poolBox();
        h.assertTrue(wide.getXsize() * wide.getZsize() == (plain.getXsize() + 2) * (plain.getZsize() + 1)
                        || wide.getXsize() * wide.getZsize() == (plain.getXsize() + 1) * (plain.getZsize() + 2),
                "a Range card: 7x7 -> 9x8, got " + plain + " -> " + wide);
        h.assertTrue(wide.getYsize() == plain.getYsize(), "no deeper");
        int full = com.jax3.barelyfunctionalcontraptions.blockentity.FleeceTrawlerBlockEntity.FULL_POOL;
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.blockentity.FleeceTrawlerBlockEntity.poolFactor(full) == 1F
                && com.jax3.barelyfunctionalcontraptions.blockentity.FleeceTrawlerBlockEntity.poolFactor(9 * 8 * 4) > 1.2F, "water past the 7x7 hauls faster");
        be.upgrades().setItem(0, new ItemStack(ModItems.YIELD_UPGRADE.get()));
        sheepAt(h, new BlockPos(4, 2, 3), BarelyFunctionalContraptions.id("tide"));
        be.look(h.getLevel());
        be.addLure(ResourceWoolItem.create(IRON, 2));
        var random = net.minecraft.util.RandomSource.create(7);
        for (int i = 0; i < 8; i++) be.haul(h.getLevel(), random, false, false, true);
        int iron = 0;
        for (int i = 1; i < be.getContainerSize(); i++) if (be.getItem(i).is(Items.RAW_IRON)) iron += be.getItem(i).getCount();
        h.assertTrue(iron >= 16 && iron <= 24, "a Yield card: one more Raw Iron a haul, 8 hauls: " + iron);
        h.succeed();
    }

    /** A tangled net stops it; shears cut it free (and give back string). */
    static void trawlerTangles(GameTestHelper h) {
        var be = trawler(h, true);
        sheepAt(h, new BlockPos(4, 2, 3), BarelyFunctionalContraptions.id("tide"));
        be.haul(h.getLevel(), net.minecraft.util.RandomSource.create(1), true, false, false);
        h.assertTrue(be.tangled() && be.status() == com.jax3.barelyfunctionalcontraptions.blockentity.FleeceTrawlerBlockEntity.Status.TANGLED, "tangled: " + be.status());
        var player = h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        ItemStack shears = new ItemStack(Items.SHEARS);
        player.setItemInHand(InteractionHand.MAIN_HAND, shears);
        BlockPos at = h.absolutePos(new BlockPos(4, 3, 1));
        h.getLevel().getBlockState(at).useItemOn(shears, h.getLevel(), player, InteractionHand.MAIN_HAND,
                new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(at), Direction.UP, at, false));
        h.assertTrue(!be.tangled() && player.getInventory().countItem(Items.STRING) > 0, "cut free, with some string");
        h.assertTrue(shears.getDamageValue() == 1, "the shears wear");
        h.succeed();
    }

    /** With four Tide sheep in its pool it hauls by itself before long. */
    static void trawlerRuns(GameTestHelper h) {
        var be = trawler(h, true);
        for (int i = 0; i < 4; i++) sheepAt(h, new BlockPos(3 + (i % 2) * 2, 2, 2 + (i / 2) * 2), BarelyFunctionalContraptions.id("tide"));
        h.succeedWhen(() -> h.assertTrue(be.hauls() > 0 || be.tangled(), "a haul: " + be.status() + " " + be.progressPercent() + "%"));
    }
}
