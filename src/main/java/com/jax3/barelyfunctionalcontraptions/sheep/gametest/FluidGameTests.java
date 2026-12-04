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

/** GameTests: Fluid Reservoir and Fluid Tanks. Registered in {@link ModGameTests}. */
final class FluidGameTests {
    private FluidGameTests() {}

    /** One tank: 16,000 mB of one fluid, 1,000 mB per transfer, in and out on any face; other fluids are refused. */
    static void tankSingle(GameTestHelper h) {
        var t = tank(h, new BlockPos(2, 1, 2));
        var face = h.getLevel().getCapability(net.neoforged.neoforge.capabilities.Capabilities.Fluid.BLOCK, h.absolutePos(new BlockPos(2, 1, 2)), Direction.NORTH);
        h.assertTrue(face != null, "fluid capability on every face");
        try (Transaction tx = Transaction.openRoot()) {
            h.assertTrue(face.insert(water(), 5_000, tx) == 1_000, "one transfer moves at most 1,000 mB");
        }
        h.assertTrue(pour(face, water(), 20_000) == 16_000, "a tank holds 16,000 mB");
        h.assertTrue(face.getAmountAsLong(0) == 16_000 && face.getResource(0).equals(water()), "full of water");
        h.assertTrue(pour(face, lava(), 1_000) == 0, "lava is refused while it holds water");
        h.assertTrue(drain(face, water(), 600) == 600 && t.getFluid().getAmount() == 15_400, "water comes back out");
        h.assertTrue(drain(face, lava(), 600) == 0, "nothing comes out for the wrong fluid");
        h.succeed();
    }

    /**
     * Two tanks side by side with a third on top: one group of 3 (48,000 mB, 3,000 mB/t). 20,000 mB settles into the
     * bottom layer, split evenly; 40,000 fills the bottom layer and puts the rest on top.
     */
    static void tankGroup(GameTestHelper h) {
        var a = tank(h, new BlockPos(1, 1, 2));
        var b = tank(h, new BlockPos(2, 1, 2));
        var top = tank(h, new BlockPos(2, 2, 2));
        var group = top.group();
        h.assertTrue(group == a.group() && group.size() == 3, "3 tanks form one group, got " + group.size());
        h.assertTrue(group.capacity() == 48_000 && group.rate() == 3_000, "48,000 mB at 3,000 mB/t");
        h.assertTrue(pour(top.getFluidHandler(), water(), 20_000) == 20_000, "poured in through the top tank");
        h.runAfterDelay(2, () -> {
            h.assertTrue(a.getFluid().getAmount() == 10_000 && b.getFluid().getAmount() == 10_000 && top.getFluid().isEmpty(),
                    "settles into the bottom layer, evenly: " + a.getFluid().getAmount() + "/" + b.getFluid().getAmount() + "/" + top.getFluid().getAmount());
            pour(a.getFluidHandler(), water(), 20_000);
        });
        h.runAfterDelay(4, () -> {
            h.assertTrue(a.getFluid().getAmount() == 16_000 && b.getFluid().getAmount() == 16_000 && top.getFluid().getAmount() == 8_000,
                    "bottom layer full, the rest on top: " + a.getFluid().getAmount() + "/" + b.getFluid().getAmount() + "/" + top.getFluid().getAmount());
            h.assertTrue(group.amount() == 40_000, "nothing made or lost");
            h.succeed();
        });
    }

    /** Touching tanks of water and lava stay separate groups; an empty tank joins whichever it touches. */
    static void tankFluidsApart(GameTestHelper h) {
        var water = tank(h, new BlockPos(1, 1, 2));
        pour(water.getFluidHandler(), water(), 5_000);
        var lava = tank(h, new BlockPos(3, 1, 2));
        pour(lava.getFluidHandler(), lava(), 5_000);
        var middle = tank(h, new BlockPos(2, 1, 2)); // touches both
        for (var t : List.of(water, lava, middle)) t.invalidateGroup();
        int together = (water.group() == middle.group() ? 1 : 0) + (lava.group() == middle.group() ? 1 : 0);
        h.assertTrue(water.group() != lava.group(), "water and lava never share a group");
        h.assertTrue(together == 1, "the empty tank joins exactly one of them");
        h.succeed();
    }

    /** A broken tank drops itself with its own share of fluid, and placing it again puts the fluid back. */
    static void tankBreak(GameTestHelper h) {
        BlockPos pos = new BlockPos(2, 1, 2);
        var t = tank(h, pos);
        pour(t.getFluidHandler(), lava(), 7_000);
        h.getLevel().destroyBlock(h.absolutePos(pos), true);
        var drops = h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                new net.minecraft.world.phys.AABB(h.absolutePos(pos)).inflate(2), e -> e.getItem().is(com.jax3.barelyfunctionalcontraptions.sheep.registry.ModItems.FLUID_TANK.get()));
        h.assertTrue(drops.size() == 1, "the tank drops itself");
        ItemStack item = drops.getFirst().getItem();
        var contents = item.get(com.jax3.barelyfunctionalcontraptions.sheep.registry.ModDataComponents.FLUID_CONTENTS.get());
        h.assertTrue(contents != null && contents.is(net.minecraft.world.level.material.Fluids.LAVA) && contents.copy().getAmount() == 7_000,
                "the item keeps 7,000 mB of lava");
        var placed = tank(h, pos);
        placed.applyComponentsFromItemStack(item);
        h.assertTrue(placed.getFluid().getAmount() == 7_000, "placed again, it holds the lava");
        h.succeed();
    }

    /** Right-clicking with a water bucket pours it in; with an empty bucket, takes it back out. */
    static void tankBuckets(GameTestHelper h) {
        BlockPos pos = new BlockPos(2, 1, 2);
        var t = tank(h, pos);
        Player player = playerHolding(h, new ItemStack(Items.WATER_BUCKET));
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(h.absolutePos(pos)), Direction.UP, h.absolutePos(pos), false);
        h.getLevel().getBlockState(h.absolutePos(pos)).useItemOn(player.getMainHandItem(), h.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        h.assertTrue(t.getFluid().getAmount() == 1_000 && player.getMainHandItem().is(Items.BUCKET), "the bucket emptied into the tank");
        h.getLevel().getBlockState(h.absolutePos(pos)).useItemOn(player.getMainHandItem(), h.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        h.assertTrue(t.getFluid().isEmpty() && player.getMainHandItem().is(Items.WATER_BUCKET), "an empty bucket takes it back");
        h.succeed();
    }

    /** Over a 2x2 pool it makes 1 bucket a second until its 10 buckets are full, without using up the source. */
    static void reservoirFills(GameTestHelper h) {
        infinitePool(h);
        var be = reservoir(h, RESERVOIR_POS);
        var tank = be.getTank();
        h.assertTrue(tank.getCapacity() == 10_000, "holds 10 buckets, was " + tank.getCapacity());
        h.startSequence()
                .thenExecuteAfter(40, () -> {
                    h.assertTrue(tank.getAmount() >= 1_500 && tank.getAmount() <= 2_500, "about 2 buckets after 2 seconds, was " + tank.getAmount() + " status " + be.getStatus() + " debug " + debugPool(h));
                    h.assertTrue(be.getStatus() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ReservoirStatus.FILLING, "status Filling, was " + be.getStatus());
                })
                .thenWaitUntil(() -> h.assertTrue(tank.getAmount() >= 10_000, "fills up, at " + tank.getAmount()))
                .thenExecuteAfter(25, () -> {
                    h.assertTrue(tank.getAmount() == 10_000, "never goes over 10,000 mB, was " + tank.getAmount());
                    h.assertTrue(be.getStatus() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ReservoirStatus.FULL, "status Full, was " + be.getStatus());
                    h.assertBlockProperty(RESERVOIR_POS, com.jax3.barelyfunctionalcontraptions.sheep.blocks.FluidReservoirBlock.FILL, 4);
                    h.assertTrue(h.getLevel().getFluidState(h.absolutePos(RESERVOIR_POS.below())).isSource(), "the water source below is not used up");
                })
                .thenSucceed();
    }

    /** A lone water source (no neighbouring sources) or no water at all: nothing is made. */
    static void reservoirNeedsInfiniteSource(GameTestHelper h) {
        for (int x = 4; x <= 6; x++) {
            for (int z = 4; z <= 6; z++) {
                h.setBlock(new BlockPos(x, 0, z), net.minecraft.world.level.block.Blocks.STONE);
                h.setBlock(new BlockPos(x, 1, z), x == 5 && z == 5 ? net.minecraft.world.level.block.Blocks.WATER : net.minecraft.world.level.block.Blocks.STONE);
            }
        }
        var lone = reservoir(h, new BlockPos(5, 2, 5));
        var dry = reservoir(h, new BlockPos(1, 1, 1));
        // Two sources in a line: each has only one source neighbour, so neither refills itself.
        h.setBlock(new BlockPos(1, 1, 4), net.minecraft.world.level.block.Blocks.STONE);
        for (int x = 0; x <= 3; x++) {
            for (int z = 3; z <= 5; z++) h.setBlock(new BlockPos(x, 0, z), net.minecraft.world.level.block.Blocks.STONE);
            h.setBlock(new BlockPos(x, 1, 3), net.minecraft.world.level.block.Blocks.STONE);
            h.setBlock(new BlockPos(x, 1, 5), net.minecraft.world.level.block.Blocks.STONE);
            h.setBlock(new BlockPos(x, 1, 4), x == 1 || x == 2 ? net.minecraft.world.level.block.Blocks.WATER : net.minecraft.world.level.block.Blocks.STONE);
        }
        var pair = reservoir(h, new BlockPos(1, 2, 4));
        h.startSequence()
                .thenExecuteAfter(30, () -> {
                    h.assertTrue(lone.getTank().getAmount() == 0 && dry.getTank().getAmount() == 0 && pair.getTank().getAmount() == 0,
                            "no water without an infinite source: " + lone.getTank().getAmount() + ", " + dry.getTank().getAmount() + ", " + pair.getTank().getAmount());
                    h.assertTrue(lone.getStatus() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ReservoirStatus.NOT_INFINITE, "lone source: " + lone.getStatus());
                    h.assertTrue(pair.getStatus() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ReservoirStatus.NOT_INFINITE, "two in a line: " + pair.getStatus());
                    h.assertTrue(dry.getStatus() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ReservoirStatus.NO_SOURCE, "on stone: " + dry.getStatus());
                    h.assertBlockProperty(new BlockPos(5, 2, 5), com.jax3.barelyfunctionalcontraptions.sheep.blocks.FluidReservoirBlock.FILL, 0);
                })
                .thenSucceed();
    }

    /** Empty buckets in its slot are filled, pipes can take water but not put any in, and right-clicking with a bucket fills it. */
    static void reservoirBucketsAndPipes(GameTestHelper h) {
        var be = reservoir(h, new BlockPos(3, 1, 3)); // on stone: makes nothing, so the amounts below are exact
        var tank = be.getTank();
        tank.generate(3_000);
        be.setItem(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.FluidReservoirBlockEntity.SLOT_INPUT, new ItemStack(Items.BUCKET, 2));
        h.assertFalse(be.canPlaceItem(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.FluidReservoirBlockEntity.SLOT_INPUT, new ItemStack(Items.DIRT)), "only buckets go in");
        h.startSequence()
                .thenExecuteAfter(2, () -> {
                    h.assertTrue(be.getItem(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.FluidReservoirBlockEntity.SLOT_OUTPUT).is(Items.WATER_BUCKET), "a water bucket comes out");
                    h.assertTrue(be.getItem(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.FluidReservoirBlockEntity.SLOT_INPUT).getCount() == 1, "one empty bucket used");
                    h.assertTrue(tank.getAmount() == 2_000, "1,000 mB per bucket, left " + tank.getAmount());

                    var fluid = h.getLevel().getCapability(net.neoforged.neoforge.capabilities.Capabilities.Fluid.BLOCK, h.absolutePos(new BlockPos(3, 1, 3)), net.minecraft.core.Direction.EAST);
                    h.assertTrue(fluid != null, "exposes a fluid handler for pipes");
                    var water = net.neoforged.neoforge.transfer.fluid.FluidResource.of(net.minecraft.world.level.material.Fluids.WATER);
                    try (Transaction tx = Transaction.openRoot()) {
                        h.assertTrue(fluid.insert(water, 1_000, tx) == 0, "nothing can be poured in");
                        h.assertTrue(fluid.extract(water, 500, tx) == 500, "pipes can take water out");
                        tx.commit();
                    }
                    h.assertTrue(tank.getAmount() == 1_500, "500 mB taken, left " + tank.getAmount());

                    Player player = playerHolding(h, new ItemStack(Items.BUCKET));
                    h.useBlock(new BlockPos(3, 1, 3), player);
                    h.assertTrue(player.getMainHandItem().is(Items.WATER_BUCKET), "right-click with a bucket fills it, holding " + player.getMainHandItem());
                    h.assertTrue(tank.getAmount() == 500, "another 1,000 mB taken, left " + tank.getAmount());
                })
                .thenSucceed();
    }

    /**
     * waterPerSecond and capacity apply straight away: 4,000 mB/s into a 2,000 mB tank, then the tank shrunk to 1,000.
     * Ticks the reservoir by hand so the changed config never leaks into other tests running at the same time.
     */
    static void reservoirConfig(GameTestHelper h) {
        infinitePool(h);
        var be = reservoir(h, RESERVOIR_POS);
        var tank = be.getTank();
        var level = h.getLevel();
        BlockPos pos = h.absolutePos(RESERVOIR_POS);
        int oldRate = ModConfigs.SERVER.reservoirWaterPerSecond.get();
        int oldCapacity = ModConfigs.SERVER.reservoirCapacity.get();
        Runnable tick = () -> com.jax3.barelyfunctionalcontraptions.sheep.blockentity.FluidReservoirBlockEntity.serverTick(level, pos, level.getBlockState(pos), be);
        try {
            ModConfigs.SERVER.reservoirWaterPerSecond.set(4_000);
            ModConfigs.SERVER.reservoirCapacity.set(2_000);
            for (int i = 0; i < 5; i++) tick.run();
            h.assertTrue(tank.getCapacity() == 2_000, "capacity follows the config, was " + tank.getCapacity());
            h.assertTrue(tank.getAmount() == 1_000, "4,000 mB/s makes 1,000 mB in 5 ticks, made " + tank.getAmount());
            for (int i = 0; i < 20; i++) tick.run();
            h.assertTrue(tank.getAmount() == 2_000, "stops at the configured 2,000 mB, has " + tank.getAmount());
            h.assertTrue(be.getStatus() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ReservoirStatus.FULL, "status Full, was " + be.getStatus());
            ModConfigs.SERVER.reservoirCapacity.set(1_000);
            tick.run();
            h.assertTrue(tank.getCapacity() == 1_000 && tank.getAmount() == 1_000, "a smaller tank drops the extra water: "
                    + tank.getAmount() + " of " + tank.getCapacity());
        } finally {
            ModConfigs.SERVER.reservoirWaterPerSecond.set(oldRate);
            ModConfigs.SERVER.reservoirCapacity.set(oldCapacity);
        }
        h.succeed();
    }
}
