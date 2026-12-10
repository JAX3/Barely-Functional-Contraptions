package com.jax3.barelyfunctionalcontraptions.gametest;

import static com.jax3.barelyfunctionalcontraptions.gametest.ModGameTests.craft;
import static com.jax3.barelyfunctionalcontraptions.gametest.ModGameTests.sheepAt;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.block.TidalBasinBlock;
import com.jax3.barelyfunctionalcontraptions.blockentity.MachineReports;
import com.jax3.barelyfunctionalcontraptions.blockentity.TidalBasinBlockEntity;
import com.jax3.barelyfunctionalcontraptions.blockentity.TidalBasinBlockEntity.Status;
import com.jax3.barelyfunctionalcontraptions.item.WoolBaleItem;
import com.jax3.barelyfunctionalcontraptions.registry.ModBlocks;
import com.jax3.barelyfunctionalcontraptions.registry.ModItems;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;

/** GameTests: the Tidal Basin. Registered in {@link ModGameTests}. */
final class TidalBasinGameTests {
    private TidalBasinGameTests() {}

    static final long DAWN = 0, NOON = 6000, DUSK = 12000, MIDNIGHT = 18000;
    static final int FULL_MOON = 0, QUARTER = 2, NEW_MOON = 4;
    static final BlockPos BASIN = new BlockPos(4, 3, 1);

    /**
     * A basin at (4, 3, 1) facing south, set in stone, over a 3x3, 2-deep pit in front of it (water if {@code water}):
     * 18 sources, the least it works with. Its time and moon fixed (noon, a quarter moon) until a test changes them.
     */
    static TidalBasinBlockEntity basin(GameTestHelper h, boolean water) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 1, 0), new BlockPos(8, 3, 9))) h.setBlock(p, Blocks.STONE);
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(3, 2, 2), new BlockPos(5, 3, 4))) h.setBlock(p, water ? Blocks.WATER : Blocks.AIR);
        h.setBlock(BASIN, ModBlocks.TIDAL_BASIN.get().defaultBlockState().setValue(TidalBasinBlock.FACING, Direction.SOUTH));
        var be = h.getBlockEntity(BASIN, TidalBasinBlockEntity.class);
        be.setTimeOverride(NOON);
        be.setMoonOverride(QUARTER);
        return be;
    }

    /** The tide's two highs and lows, the moon's swell, the pool's share, and the numbers they make. */
    static void maths(GameTestHelper h) {
        h.assertTrue(TidalBasinBlockEntity.tide(DAWN) < -0.99F && TidalBasinBlockEntity.tide(DUSK) < -0.99F, "low at dawn and dusk");
        h.assertTrue(TidalBasinBlockEntity.tide(NOON) > 0.99F && TidalBasinBlockEntity.tide(MIDNIGHT) > 0.99F, "high at noon and midnight");
        h.assertTrue(Math.abs(TidalBasinBlockEntity.tide(3000)) < 0.01F, "halfway at mid-morning");
        h.assertTrue(TidalBasinBlockEntity.rising(3000) && !TidalBasinBlockEntity.rising(9000)
                && TidalBasinBlockEntity.rising(15000) && !TidalBasinBlockEntity.rising(21000), "in to noon, out to dusk, in to midnight, out to dawn");
        h.assertTrue(TidalBasinBlockEntity.moonFactor(FULL_MOON) == 1.5 && Math.abs(TidalBasinBlockEntity.moonFactor(QUARTER) - 1) < 1e-9
                && Math.abs(TidalBasinBlockEntity.moonFactor(NEW_MOON) - 0.5) < 1e-9, "x1.5 at full moon, x1 at the quarters, x0.5 at new moon");
        h.assertTrue(TidalBasinBlockEntity.poolFactor(17) == 0 && TidalBasinBlockEntity.poolFactor(TidalBasinBlockEntity.FULL_POOL) == 1
                && TidalBasinBlockEntity.poolFactor(400) == 1, "nothing under 18, all of it from a full 7x7x4");
        int full = TidalBasinBlockEntity.FULL_POOL;
        h.assertTrue(TidalBasinBlockEntity.power(4, full, 1, QUARTER) == 4000, "4 sheep, full pool, high tide: " + TidalBasinBlockEntity.power(4, full, 1, QUARTER));
        h.assertTrue(TidalBasinBlockEntity.power(4, full, -1, QUARTER) == 1000, "low tide: " + TidalBasinBlockEntity.power(4, full, -1, QUARTER));
        h.assertTrue(TidalBasinBlockEntity.power(4, full, 0, QUARTER) == 2500, "on average: " + TidalBasinBlockEntity.power(4, full, 0, QUARTER));
        h.assertTrue(TidalBasinBlockEntity.power(4, full, 1, FULL_MOON) == 4750 && TidalBasinBlockEntity.power(4, full, -1, FULL_MOON) == 250,
                "full moon: 250 to 4,750");
        h.assertTrue(TidalBasinBlockEntity.power(4, full, 1, NEW_MOON) == 3250 && TidalBasinBlockEntity.power(4, full, -1, NEW_MOON) == 1750,
                "new moon: 1,750 to 3,250");
        h.assertTrue(TidalBasinBlockEntity.power(6, full, 0, QUARTER) == 2500, "only 4 sheep count");
        h.assertTrue(TidalBasinBlockEntity.power(4, 17, 1, QUARTER) == 0, "too little water: nothing");
        h.assertTrue(TidalBasinBlockEntity.mostPower() == 4750, "the most: " + TidalBasinBlockEntity.mostPower());
        h.succeed();
    }

    /** A dry pit: No water. Water but only a plain sheep: No sheep. A Tide sheep swimming: Flowing, making its share. */
    static void needs(GameTestHelper h) {
        var be = basin(h, false);
        h.runAfterDelay(25, () -> {
            h.assertTrue(be.status() == Status.NO_WATER && be.generating() == 0, "a dry pit: " + be.status());
            for (BlockPos p : BlockPos.betweenClosed(new BlockPos(3, 2, 2), new BlockPos(5, 3, 4))) h.setBlock(p, Blocks.WATER);
            sheepAt(h, new BlockPos(3, 2, 3), null);
            h.runAfterDelay(25, () -> {
                h.assertTrue(be.pool() == 18 && be.status() == Status.NO_SHEEP, "18 water and a plain sheep: " + be.pool() + " " + be.status());
                sheepAt(h, new BlockPos(5, 2, 3), BarelyFunctionalContraptions.id("tide"));
                int share = TidalBasinBlockEntity.power(1, 18, 1, QUARTER);
                h.succeedWhen(() -> {
                    h.assertTrue(be.sheepCount() == 1 && be.status() == Status.FLOWING, "a Tide sheep swimming: " + be.sheepCount() + " " + be.status());
                    h.assertTrue(be.generating() == share, "one sheep at noon in the smallest pool: " + be.generating() + " not " + share);
                    var report = MachineReports.report(be);
                    h.assertTrue(report != null && report.status().equals("flowing"), "the status panel: " + report);
                });
            });
        });
    }

    /** At high tide it makes more than at low; the full moon widens that and the new moon narrows it; the comparator reads the tide. */
    static void tides(GameTestHelper h) {
        var be = basin(h, true);
        sheepAt(h, new BlockPos(4, 2, 3), BarelyFunctionalContraptions.id("tide"));
        h.runAfterDelay(30, () -> {
            h.assertTrue(be.sheepCount() == 1 && be.status() == Status.FLOWING, "swimming: " + be.status());
            int high = be.generating();
            h.assertTrue(be.comparatorSignal() == 15, "high tide reads 15: " + be.comparatorSignal());
            be.setTimeOverride(DUSK);
            h.runAfterDelay(2, () -> {
                int low = be.generating();
                h.assertTrue(low < high && be.comparatorSignal() == 1, "low tide: " + low + " < " + high + ", reads " + be.comparatorSignal());
                be.setMoonOverride(FULL_MOON);
                be.setTimeOverride(NOON);
                h.runAfterDelay(2, () -> {
                    int fullHigh = be.generating();
                    h.assertTrue(fullHigh > high && fullHigh == TidalBasinBlockEntity.power(1, 18, 1, FULL_MOON), "a full moon's high tide: " + fullHigh);
                    be.setMoonOverride(NEW_MOON);
                    h.runAfterDelay(2, () -> {
                        h.assertTrue(be.generating() < high, "a new moon's high tide: " + be.generating() + " < " + high);
                        h.assertTrue(be.moon() == NEW_MOON, "it knows the moon");
                        h.succeed();
                    });
                });
            });
        });
    }

    /**
     * Full at high tide it overflows, spilling water onto an empty, solid-floored block round its pool's rim; full at
     * low tide it just waits. (Off in GameTests unless turned on, like every quirk.)
     */
    static void overflows(GameTestHelper h) {
        var be = basin(h, true);
        // Open the top of the rim along both sides and the far end, at its level (not by the pit, or the pool would run out).
        for (int z = 1; z <= 9; z++) {
            h.setBlock(new BlockPos(0, 3, z), Blocks.AIR);
            h.setBlock(new BlockPos(8, 3, z), Blocks.AIR);
        }
        for (int x = 1; x <= 7; x++) h.setBlock(new BlockPos(x, 3, 9), Blocks.AIR);
        sheepAt(h, new BlockPos(4, 2, 3), BarelyFunctionalContraptions.id("tide"));
        be.setTimeOverride(DUSK);
        be.fill();
        h.runAfterDelay(30, () -> {
            h.assertTrue(be.status() == Status.FULL, "full at low tide: " + be.status());
            h.assertTrue(be.rim(h.getLevel()).size() == 25, "25 open blocks round the rim: " + be.rim(h.getLevel()).size());
            be.setTimeOverride(NOON);
            h.runAfterDelay(2, () -> {
                h.assertTrue(be.status() == Status.OVERFLOWING, "full at high tide: " + be.status());
                var report = MachineReports.report(be);
                h.assertTrue(report != null && report.status().equals("overflowing"), "the status panel: " + report);
                h.assertTrue(be.spill(h.getLevel()) && be.spills() == 1, "it spills");
                h.assertTrue(be.rim(h.getLevel()).size() == 24, "one block of the rim is water now: " + be.rim(h.getLevel()).size());
                h.succeed();
            });
        });
    }
    /**
     * A Tide Core crafts from four Nautilus Shells and four Prismarine Crystals round a Tide Wool Bale (not another
     * bale), and the basin takes the core where it used to take a Heart of the Sea.
     */
    static void recipes(GameTestHelper h) {
        ItemStack c = new ItemStack(Items.PRISMARINE_CRYSTALS), n = new ItemStack(Items.NAUTILUS_SHELL);
        ItemStack tide = WoolBaleItem.create(BarelyFunctionalContraptions.id("tide"), 1);
        ItemStack iron = WoolBaleItem.create(BarelyFunctionalContraptions.id("iron"), 1);
        ItemStack core = craft(h, 3, 3, List.of(c, n, c, n, tide, n, c, n, c));
        h.assertTrue(core.is(ModItems.TIDE_CORE.get()) && core.getCount() == 1, "a Tide Core: " + core);
        h.assertTrue(craft(h, 3, 3, List.of(c, n, c, n, iron, n, c, n, c)).isEmpty(), "an Iron Wool Bale won't do");
        ItemStack p = new ItemStack(Items.PRISMARINE_BRICKS), m = new ItemStack(ModItems.FUNCTIONAL_MACHINE_BLOCK.get());
        ItemStack cube = new ItemStack(ModItems.HUME_ENERGY_CUBE.get());
        ItemStack basin = craft(h, 3, 3, List.of(p, core, p, tide, m, tide, p, cube, p));
        h.assertTrue(basin.is(ModItems.TIDAL_BASIN.get()), "the basin from a Tide Core: " + basin);
        h.assertTrue(craft(h, 3, 3, List.of(p, new ItemStack(Items.HEART_OF_THE_SEA), p, tide, m, tide, p, cube, p)).isEmpty(),
                "a Heart of the Sea no longer does");
        h.succeed();
    }
}
