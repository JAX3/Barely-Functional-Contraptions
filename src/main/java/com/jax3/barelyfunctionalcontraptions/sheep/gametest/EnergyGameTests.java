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

/** GameTests: Hume Energy Cubes, Energy Cables, the Energy Meter and the Creative Generator. Registered in {@link ModGameTests}. */
final class EnergyGameTests {
    private EnergyGameTests() {}

    /** Cables join cables, plug into blocks with an energy connection, ignore everything else, and follow changes. */
    static void cableConnects(GameTestHelper h) {
        var CABLE = com.jax3.barelyfunctionalcontraptions.sheep.blocks.CableConnection.CABLE;
        var MACHINE = com.jax3.barelyfunctionalcontraptions.sheep.blocks.CableConnection.MACHINE;
        var NONE = com.jax3.barelyfunctionalcontraptions.sheep.blocks.CableConnection.NONE;
        var E = net.minecraft.core.Direction.EAST;
        var W = net.minecraft.core.Direction.WEST;
        var U = net.minecraft.core.Direction.UP;
        cube(h, new BlockPos(1, 1, 2));
        h.setBlock(new BlockPos(3, 2, 2), net.minecraft.world.level.block.Blocks.STONE);
        var a = cable(h, new BlockPos(2, 1, 2));
        var b = cable(h, new BlockPos(3, 1, 2));
        h.assertTrue(side(h, new BlockPos(2, 1, 2), W) == MACHINE, "plugs into the cube");
        h.assertTrue(side(h, new BlockPos(2, 1, 2), E) == CABLE && side(h, new BlockPos(3, 1, 2), W) == CABLE, "joins the next cable");
        h.assertTrue(side(h, new BlockPos(3, 1, 2), U) == NONE && side(h, new BlockPos(3, 1, 2), E) == NONE, "ignores stone and air");
        h.assertTrue(a.network() == b.network() && a.network().size() == 2 && a.network().endpoints().size() == 1,
                "one network of 2 cables with the cube plugged in");
        // A machine placed next to a cable later plugs in; removing it unplugs.
        h.setBlock(new BlockPos(4, 1, 2), ModBlocks.MECHANICAL_SEPARATOR.get());
        h.assertTrue(side(h, new BlockPos(3, 1, 2), E) == MACHINE, "plugs into a separator placed beside it");
        h.assertTrue(a.network().endpoints().size() == 2, "the network sees the new machine");
        h.setBlock(new BlockPos(1, 1, 2), net.minecraft.world.level.block.Blocks.AIR);
        h.assertTrue(side(h, new BlockPos(2, 1, 2), W) == NONE, "unplugs from a removed cube");
        h.assertTrue(a.network().endpoints().size() == 1, "the network forgets the removed cube");
        h.succeed();
    }

    /** Creative Generator -> 3 cables -> Hume Energy Cube: the cube charges, and the cables hold nothing themselves. */
    static void cableCarriesPower(GameTestHelper h) {
        h.setBlock(new BlockPos(0, 1, 2), ModBlocks.CREATIVE_GENERATOR.get());
        var first = cable(h, new BlockPos(1, 1, 2));
        cable(h, new BlockPos(2, 1, 2));
        cable(h, new BlockPos(3, 1, 2));
        var target = cube(h, new BlockPos(4, 1, 2));
        // Re-place the end cables so they plug into the blocks placed after them.
        cable(h, new BlockPos(3, 1, 2));
        cable(h, new BlockPos(1, 1, 2));
        h.succeedWhen(() -> {
            h.assertTrue(first.network().size() == 3 && first.network().endpoints().size() == 2, "3 cables, generator and cube plugged in");
            h.assertTrue(target.group().amount() >= 200_000, "the cube charged through the cables, has " + target.group().amount());
            h.assertTrue(first.getEnergyHandler(null).getAmountAsLong() == 0, "cables hold no energy");
            h.assertTrue(first.network().rate() > 0, "the network reports the FE/t it moves");
        });
    }

    /** A charged cube powers the shears through cables, but never fills the other cube on the same network. */
    static void cableCubeToMachine(GameTestHelper h) {
        var source = cube(h, new BlockPos(0, 1, 2));
        source.storage().set(500_000);
        var other = cube(h, new BlockPos(2, 2, 2));
        h.setBlock(new BlockPos(4, 1, 2), ModBlocks.AUTOMATIC_SHEARS.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.AutomaticShearsBlock.FACING, net.minecraft.core.Direction.EAST));
        var shears = h.getBlockEntity(new BlockPos(4, 1, 2), com.jax3.barelyfunctionalcontraptions.sheep.blockentity.AutomaticShearsBlockEntity.class);
        for (int x = 1; x <= 3; x++) cable(h, new BlockPos(x, 1, 2));
        h.succeedWhen(() -> {
            h.assertTrue(shears.getEnergy().getEnergy() >= 5_000, "shears charged through the cables, has " + shears.getEnergy().getEnergy());
            h.assertTrue(other.group().amount() == 0, "the second cube must not be filled from the first, has " + other.group().amount());
            h.assertTrue(source.group().amount() == 500_000 - shears.getEnergy().getEnergy(), "energy only moved, none made or lost");
        });
    }

    /** With transferRate = 1,000 a network never moves more than 1,000 FE in a tick. */
    static void cableRate(GameTestHelper h) {
        int old = ModConfigs.SERVER.cableTransferRate.get();
        ModConfigs.SERVER.cableTransferRate.set(1_000);
        h.setBlock(new BlockPos(0, 1, 2), ModBlocks.CREATIVE_GENERATOR.get());
        var target = cube(h, new BlockPos(2, 1, 2));
        cable(h, new BlockPos(1, 1, 2));
        long[] start = new long[1];
        h.runAfterDelay(2, () -> start[0] = target.group().amount());
        h.runAfterDelay(12, () -> {
            try {
                long gained = target.group().amount() - start[0];
                h.assertTrue(gained > 0 && gained <= 10 * 1_000, "10 ticks at 1,000 FE/t, gained " + gained);
            } finally {
                ModConfigs.SERVER.cableTransferRate.set(old);
            }
            h.succeed();
        });
    }

    /** A linked Zero Point pair charges a Hume Energy Cube through cables. */
    static void cableZeroPoint(GameTestHelper h) {
        h.setBlock(new BlockPos(1, 1, 1), zpe(Direction.UP));
        h.setBlock(new BlockPos(1, 4, 1), zpe(Direction.DOWN));
        sheepAt(h, new BlockPos(1, 2, 1), ResourcefulSheep.id("dragon")); // the beam needs one to make power
        var target = cube(h, new BlockPos(4, 1, 1));
        for (int x = 2; x <= 3; x++) cable(h, new BlockPos(x, 1, 1));
        h.succeedWhen(() -> h.assertTrue(target.group().amount() >= 20_000,
                "the cube charged from the Zero Point pair through the cables, has " + target.group().amount()));
    }

    /** Breaking the middle cable splits the network: the cube stops charging. */
    static void cableBreakSplits(GameTestHelper h) {
        h.setBlock(new BlockPos(0, 1, 2), ModBlocks.CREATIVE_GENERATOR.get());
        var target = cube(h, new BlockPos(4, 1, 2));
        var first = cable(h, new BlockPos(1, 1, 2));
        cable(h, new BlockPos(2, 1, 2));
        var last = cable(h, new BlockPos(3, 1, 2));
        long[] stopped = new long[1];
        h.runAfterDelay(3, () -> {
            h.assertTrue(target.group().amount() > 0, "charging before the break");
            h.setBlock(new BlockPos(2, 1, 2), net.minecraft.world.level.block.Blocks.AIR);
            h.assertTrue(first.network() != last.network() && first.network().size() == 1, "split into two networks of 1");
            stopped[0] = target.group().amount();
        });
        h.runAfterDelay(8, () -> {
            h.assertTrue(target.group().amount() == stopped[0], "no energy crosses the gap");
            h.succeed();
        });
    }

    /**
     * Broken by a player (survival or creative), a charged cube and a filled tank drop themselves with what they held;
     * placed back by a player next to another one, they hold it again and the group adds it up.
     */
    static void keepContentsThroughPlayer(GameTestHelper h) {
        Player survival = playerHolding(h, new ItemStack(Items.IRON_PICKAXE));
        // Survival: a lone cube with 300,000 FE and a lone tank with 5,000 mB of lava.
        BlockPos cubePos = new BlockPos(1, 1, 1), tankPos = new BlockPos(1, 1, 4);
        cube(h, cubePos).storage().set(300_000);
        pour(tank(h, tankPos).getFluidHandler(), lava(), 5_000);
        breakLikeAPlayer(h, survival, cubePos);
        breakLikeAPlayer(h, survival, tankPos);
        ItemStack cubeItem = droppedNear(h, cubePos, com.jax3.barelyfunctionalcontraptions.sheep.registry.ModItems.HUME_ENERGY_CUBE.get());
        ItemStack tankItem = droppedNear(h, tankPos, com.jax3.barelyfunctionalcontraptions.sheep.registry.ModItems.FLUID_TANK.get());
        var energy = cubeItem.get(com.jax3.barelyfunctionalcontraptions.sheep.registry.ModDataComponents.MACHINE_CONTENTS.get());
        var fluid = tankItem.get(com.jax3.barelyfunctionalcontraptions.sheep.registry.ModDataComponents.FLUID_CONTENTS.get());
        h.assertTrue(energy != null && energy.energy() == 300_000, "a survival-broken cube's item keeps 300,000 FE, got " + energy);
        h.assertTrue(fluid != null && fluid.copy().getAmount() == 5_000, "a survival-broken tank's item keeps 5,000 mB, got " + fluid);
        // Placed back by the player beside an empty cube / tank: the group holds it all.
        BlockPos cube2 = new BlockPos(4, 1, 1), tank2 = new BlockPos(4, 1, 4);
        var emptyCube = cube(h, cube2);
        var emptyTank = tank(h, tank2);
        placeLikeAPlayer(h, survival, cube2.east(), cubeItem);
        placeLikeAPlayer(h, survival, tank2.east(), tankItem);
        h.assertTrue(h.getBlockState(cube2.east()).is(ModBlocks.HUME_ENERGY_CUBE.get()), "the player placed the cube, found " + h.getBlockState(cube2.east())
                + " below " + h.getBlockState(cube2.east().below()));
        var placedCube = h.getBlockEntity(cube2.east(), com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EnergyCubeBlockEntity.class);
        h.assertTrue(placedCube.storage().getAmountAsInt() == 300_000, "the placed cube holds its 300,000 FE itself, has " + placedCube.storage().getAmountAsInt()
                + ", group " + placedCube.group().amount() + " of " + placedCube.group().size());
        h.assertTrue(emptyCube.group().amount() == 300_000 && emptyCube.group().size() == 2,
                "placed next to an empty cube, the group has 300,000 FE, got " + emptyCube.group().amount() + " in " + emptyCube.group().size());
        h.assertTrue(emptyTank.getFluidHandler().getAmountAsInt(0) == 5_000,
                "placed next to an empty tank, the group has 5,000 mB, got " + emptyTank.getFluidHandler().getAmountAsInt(0));
        // Creative: breaking a charged cube or a filled tank still drops it with its contents (an empty one doesn't drop).
        Player creative = h.makeMockPlayer(GameType.CREATIVE);
        GameType.CREATIVE.updatePlayerAbilities(creative.getAbilities()); // what the game does for a real creative player
        BlockPos cCube = new BlockPos(1, 1, 7), cTank = new BlockPos(4, 1, 7), cEmpty = new BlockPos(7, 1, 7);
        cube(h, cCube).storage().set(50_000);
        pour(tank(h, cTank).getFluidHandler(), lava(), 2_000);
        cube(h, cEmpty);
        breakLikeAPlayer(h, creative, cCube);
        breakLikeAPlayer(h, creative, cTank);
        breakLikeAPlayer(h, creative, cEmpty);
        var cEnergy = droppedNear(h, cCube, com.jax3.barelyfunctionalcontraptions.sheep.registry.ModItems.HUME_ENERGY_CUBE.get())
                .get(com.jax3.barelyfunctionalcontraptions.sheep.registry.ModDataComponents.MACHINE_CONTENTS.get());
        var cFluid = droppedNear(h, cTank, com.jax3.barelyfunctionalcontraptions.sheep.registry.ModItems.FLUID_TANK.get())
                .get(com.jax3.barelyfunctionalcontraptions.sheep.registry.ModDataComponents.FLUID_CONTENTS.get());
        h.assertTrue(cEnergy != null && cEnergy.energy() == 50_000, "a creative-broken charged cube drops with its 50,000 FE, got " + cEnergy);
        h.assertTrue(cFluid != null && cFluid.copy().getAmount() == 2_000, "a creative-broken tank drops with its 2,000 mB, got " + cFluid);
        h.assertTrue(droppedNear(h, cEmpty, com.jax3.barelyfunctionalcontraptions.sheep.registry.ModItems.HUME_ENERGY_CUBE.get()).isEmpty(),
                "an empty cube broken in creative drops nothing");
        h.succeed();
    }

    static void creativeGeneratorPowers(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 1, 3);
        MechanicalSeparatorBlockEntity be = separator(h, pos); // facing north: back (south) accepts FE
        h.setBlock(new BlockPos(3, 1, 4), ModBlocks.CREATIVE_GENERATOR.get());
        be.getInventory().setStack(SeparatorInventory.INPUT, ResourceWoolItem.create(IRON, 1));
        // Pull side: any face of the generator offers unlimited energy.
        EnergyHandler source = h.getLevel().getCapability(Capabilities.Energy.BLOCK, h.absolutePos(new BlockPos(3, 1, 4)), Direction.UP);
        h.assertTrue(source != null, "generator exposes an energy handler");
        try (Transaction tx = Transaction.openRoot()) {
            h.assertTrue(source.extract(5_000_000, tx) == 5_000_000, "unlimited extraction");
        }
        h.succeedWhen(() -> {
            h.assertTrue(be.getEnergy().getEnergy() > 0, "generator should push FE into the separator");
            h.assertTrue(be.getInventory().getStack(SeparatorInventory.PRIMARY).is(Items.RAW_IRON), "separator runs on generator power");
        });
    }

    /** However the meter is placed, it faces from the source to the receiver; the wrench flips it. */
    static void energyMeterPlacement(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack meterItem = new ItemStack(ModItems.ENERGY_METER.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, meterItem);
        var block = ModBlocks.ENERGY_METER.get();
        var facing = com.jax3.barelyfunctionalcontraptions.sheep.blocks.EnergyMeterBlock.FACING;
        java.util.function.BiFunction<BlockPos, Direction, Direction> place = (against, face) -> {
            BlockPos abs = h.absolutePos(against);
            var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(abs).relative(face, 0.5), face, abs, false);
            var context = new net.minecraft.world.item.context.BlockPlaceContext(h.getLevel(), player, InteractionHand.MAIN_HAND, meterItem, hit);
            return block.getStateForPlacement(context).getValue(facing);
        };
        // Clicking the floor between a Creative Generator (west) and a cube (east), looking any way: in from the generator.
        h.setBlock(new BlockPos(1, 1, 2), ModBlocks.CREATIVE_GENERATOR.get());
        cube(h, new BlockPos(3, 1, 2));
        h.setBlock(new BlockPos(2, 0, 2), Blocks.STONE);
        h.setBlock(new BlockPos(2, 0, 5), Blocks.STONE);
        Direction floorFacing = place.apply(new BlockPos(2, 0, 2), Direction.UP);
        h.assertTrue(floorFacing == Direction.EAST, "between a generator and a cube it points at the cube, got " + floorFacing);
        // The screen faces the player, on a side that isn't a port.
        var screenProp = com.jax3.barelyfunctionalcontraptions.sheep.blocks.EnergyMeterBlock.SCREEN;
        java.util.function.Function<net.minecraft.world.phys.Vec3, Direction> screenFor = at -> {
            player.setPos(at);
            BlockPos floor = h.absolutePos(new BlockPos(2, 0, 2));
            var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(floor).add(0, 0.5, 0), Direction.UP, floor, false);
            return block.getStateForPlacement(new net.minecraft.world.item.context.BlockPlaceContext(h.getLevel(), player, InteractionHand.MAIN_HAND, meterItem, hit)).getValue(screenProp);
        };
        var centre = net.minecraft.world.phys.Vec3.atCenterOf(h.absolutePos(new BlockPos(2, 1, 2)));
        h.assertTrue(screenFor.apply(centre.add(0, 0, 3)) == Direction.SOUTH, "a player to the south sees the screen on the south side");
        h.assertTrue(screenFor.apply(centre.add(0, 0, -3)) == Direction.NORTH, "a player to the north sees it on the north side");
        Direction fromEnd = screenFor.apply(centre.add(-3, 0, 0.4));
        h.assertTrue(fromEnd == Direction.SOUTH, "from the generator's end (west, slightly south) it goes on the nearer side, not on a port: " + fromEnd);
        // A charged cube to the east and an empty one to the west: in from the charged one.
        var charged = cube(h, new BlockPos(3, 1, 5));
        cube(h, new BlockPos(1, 1, 5));
        cubeInsert(cubeFace(h, new BlockPos(3, 1, 5), Direction.UP), 5_000);
        h.assertTrue(place.apply(new BlockPos(2, 0, 5), Direction.UP) == Direction.WEST, "between a charged and an empty cube it takes from the charged one");
        // Placed against a cube's side: in from that cube.
        h.assertTrue(place.apply(new BlockPos(3, 1, 2), Direction.SOUTH) == Direction.SOUTH, "placed against a cube, it takes from the cube");
        // The wrench flips it; sneaking turns it to the next direction.
        h.setBlock(new BlockPos(5, 1, 2), block.defaultBlockState().setValue(facing, Direction.EAST));
        com.jax3.barelyfunctionalcontraptions.sheep.blocks.EnergyMeterBlock.turnWithWrench(h.getLevel(), h.absolutePos(new BlockPos(5, 1, 2)), player);
        h.assertTrue(h.getBlockState(new BlockPos(5, 1, 2)).getValue(facing) == Direction.WEST, "the wrench flips it end to end");
        h.assertTrue(h.getBlockState(new BlockPos(5, 1, 2)).getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.EnergyMeterBlock.SCREEN) == Direction.NORTH,
                "flipping keeps the screen where it was");
        player.setShiftKeyDown(true);
        for (int i = 0; i < 6; i++) {
            com.jax3.barelyfunctionalcontraptions.sheep.blocks.EnergyMeterBlock.turnWithWrench(h.getLevel(), h.absolutePos(new BlockPos(5, 1, 2)), player);
            var turned = h.getBlockState(new BlockPos(5, 1, 2));
            h.assertTrue(turned.getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.EnergyMeterBlock.SCREEN).getAxis() != turned.getValue(facing).getAxis(),
                    "turning never leaves the screen on a port: " + turned);
        }
        h.succeed();
    }

    static void energyMeter(GameTestHelper h) {
        var east = net.minecraft.core.Direction.EAST;
        var west = net.minecraft.core.Direction.WEST;
        // Pushing: Creative Generator -> meter (in at the west, out at the east) -> Hume Energy Cube.
        h.setBlock(new BlockPos(1, 1, 1), ModBlocks.CREATIVE_GENERATOR.get());
        var pushed = meter(h, new BlockPos(2, 1, 1), east);
        var cube = cube(h, new BlockPos(3, 1, 1));
        // Pulling: a charged cube behind a meter, pulled from the meter's front.
        cube(h, new BlockPos(1, 1, 4));
        var pulled = meter(h, new BlockPos(2, 1, 4), east);
        h.assertTrue(cubeInsert(cubeFace(h, new BlockPos(1, 1, 4), net.minecraft.core.Direction.UP), 10_000) == 10_000, "charge the source cube");
        EnergyHandler front = cubeFace(h, new BlockPos(2, 1, 4), west.getOpposite());
        EnergyHandler back = cubeFace(h, new BlockPos(2, 1, 4), west);
        h.assertTrue(cubeFace(h, new BlockPos(2, 1, 4), net.minecraft.core.Direction.UP) == null, "the meter only connects at the back and the front");
        int got;
        try (Transaction tx = Transaction.openRoot()) {
            got = front.extract(5_000, tx);
            tx.commit();
        }
        h.assertTrue(got == 5_000, "pulling from the front draws from the block behind, got " + got);
        h.assertTrue(cubeInsert(front, 1_000) == 0, "energy can't be pushed in at the front");
        h.assertTrue(pulled.total() == 5_000, "the pulled energy is counted, total " + pulled.total());
        // A rolled-back transfer isn't counted.
        try (Transaction tx = Transaction.openRoot()) {
            front.extract(3_000, tx);
        }
        h.assertTrue(pulled.total() == 5_000, "a cancelled transfer isn't counted, total " + pulled.total());
        h.runAfterDelay(45, () -> {
            int perTick = com.jax3.barelyfunctionalcontraptions.sheep.config.ModConfigs.getInt(com.jax3.barelyfunctionalcontraptions.sheep.config.ModConfigs.SERVER.energyCubeTransferPerCube);
            h.assertTrue(cube.getEnergyHandler().getAmountAsLong() > 0, "the cube in front is charged through the meter");
            h.assertTrue(pushed.rate() == perTick, "the meter reads the cube's " + perTick + " FE/t, got " + pushed.rate());
            h.assertTrue(pushed.total() >= cube.getEnergyHandler().getAmountAsLong(), "the total covers what reached the cube: " + pushed.total() + " vs " + cube.getEnergyHandler().getAmountAsLong());
            int signal = h.getBlockState(new BlockPos(2, 1, 1)).getAnalogOutputSignal(h.getLevel(), h.absolutePos(new BlockPos(2, 1, 1)), east);
            h.assertTrue(signal == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EnergyMeterBlockEntity.signalFor(perTick) && signal == 10,
                    "10,000 FE/t gives comparator signal 10, got " + signal);
            h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EnergyMeterBlockEntity.signalFor(0) == 0
                    && com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EnergyMeterBlockEntity.signalFor(1) == 1
                    && com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EnergyMeterBlockEntity.signalFor(2_000_000) == 15, "signal scale");
            h.succeed();
        });
    }

    /** One cube: 1,000,000 FE buffer, 10,000 FE/t in and out, on every side. */
    static void cubeSingle(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 1, 3);
        cube(h, pos);
        for (var side : net.minecraft.core.Direction.values()) {
            h.assertTrue(cubeFace(h, pos, side) != null, "energy on the " + side + " face");
        }
        EnergyHandler top = cubeFace(h, pos, net.minecraft.core.Direction.UP);
        h.assertTrue(top.getCapacityAsLong() == 1_000_000, "1,000,000 FE buffer, was " + top.getCapacityAsLong());
        h.assertTrue(cubeInsert(top, 50_000) == 10_000, "takes 10,000 FE per transfer");
        h.assertTrue(cubeExtract(cubeFace(h, pos, net.minecraft.core.Direction.WEST), 50_000) == 10_000, "gives 10,000 FE per transfer, from another side");
        h.assertTrue(top.getAmountAsLong() == 0, "empty again");
        h.succeed();
    }

    /** Three cubes in a row are one battery with 3x the buffer and rate; a fourth touching one joins; a separate cube doesn't. */
    static void cubeGroupScales(GameTestHelper h) {
        BlockPos a = new BlockPos(1, 1, 3), b = new BlockPos(2, 1, 3), c = new BlockPos(3, 1, 3), lone = new BlockPos(5, 1, 3);
        cube(h, a);
        cube(h, b);
        var last = cube(h, c);
        var separate = cube(h, lone);
        h.assertTrue(last.group().size() == 3 && separate.group().size() == 1, "groups of 3 and 1, got " + last.group().size() + " and " + separate.group().size());
        EnergyHandler first = cubeFace(h, a, net.minecraft.core.Direction.WEST);
        h.assertTrue(first.getCapacityAsLong() == 3_000_000, "3x buffer, was " + first.getCapacityAsLong());
        h.assertTrue(cubeInsert(first, 100_000) == 30_000, "3x transfer rate in");
        h.assertTrue(cubeFace(h, c, net.minecraft.core.Direction.EAST).getAmountAsLong() == 30_000, "the energy is seen from the far end");
        h.assertTrue(cubeExtract(cubeFace(h, c, net.minecraft.core.Direction.UP), 100_000) == 30_000, "and taken out there, at 3x the rate");

        cube(h, new BlockPos(2, 2, 3)); // on top of the middle one
        h.assertTrue(last.group().size() == 4, "a fourth cube joins, size " + last.group().size());
        h.assertTrue(cubeFace(h, a, net.minecraft.core.Direction.WEST).getCapacityAsLong() == 4_000_000, "4x buffer");
        h.assertTrue(separate.group().size() == 1, "the cube two blocks away stays separate");
        h.succeed();
    }

    /** Breaking the middle cube splits the group; the ends keep their energy and the broken cube's item keeps its share. */
    static void cubeBreakSplits(GameTestHelper h) {
        BlockPos a = new BlockPos(1, 1, 3), b = new BlockPos(2, 1, 3), c = new BlockPos(3, 1, 3);
        var ca = cube(h, a);
        var cb = cube(h, b);
        var cc = cube(h, c);
        ca.storage().set(100_000);
        cb.storage().set(200_000);
        cc.storage().set(300_000);
        h.assertTrue(ca.group().amount() == 600_000, "600,000 FE in the group");
        var components = cb.collectComponents();
        var contents = components.get(com.jax3.barelyfunctionalcontraptions.sheep.registry.ModDataComponents.MACHINE_CONTENTS.get());
        h.assertTrue(contents != null && contents.energy() == 200_000, "the middle cube's item would keep its 200,000 FE");
        h.setBlock(b, net.minecraft.world.level.block.Blocks.AIR);
        h.assertTrue(ca.group().size() == 1 && cc.group().size() == 1, "split into two single cubes");
        h.assertTrue(ca.group().amount() == 100_000 && cc.group().amount() == 300_000, "each end keeps its own energy");
        h.succeed();
    }

    /** A charged cube pushes FE into a machine touching it, at the group's rate. */
    static void cubePushes(GameTestHelper h) {
        BlockPos cubePos = new BlockPos(2, 1, 3);
        var energyCube = cube(h, cubePos);
        cube(h, new BlockPos(1, 1, 3)); // a second cube: its neighbours are not push targets
        energyCube.storage().set(500_000);
        BlockPos machinePos = new BlockPos(3, 1, 3);
        h.setBlock(machinePos, ModBlocks.AUTOMATIC_SHEARS.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.AutomaticShearsBlock.FACING, net.minecraft.core.Direction.EAST));
        var shears = h.getBlockEntity(machinePos, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.AutomaticShearsBlockEntity.class);
        h.succeedWhen(() -> {
            h.assertTrue(shears.getEnergy().getEnergy() >= 5_000, "shears charged by the cube, has " + shears.getEnergy().getEnergy());
            h.assertTrue(energyCube.group().amount() == 500_000 - shears.getEnergy().getEnergy(), "energy only moved, none made or lost");
        });
    }

    /** With maxGroupSize = 2, three cubes in a row form a group of 2 and a group of 1. */
    static void cubeMaxGroup(GameTestHelper h) {
        int old = ModConfigs.SERVER.energyCubeMaxGroupSize.get();
        try {
            ModConfigs.SERVER.energyCubeMaxGroupSize.set(2);
            var ca = cube(h, new BlockPos(1, 1, 3));
            var cb = cube(h, new BlockPos(2, 1, 3));
            var cc = cube(h, new BlockPos(3, 1, 3));
            for (var cube : List.of(ca, cb, cc)) cube.invalidateGroup();
            int sizeA = ca.group().size();
            int sizeC = cc.group().size();
            h.assertTrue(sizeA == 2 && sizeC == 1, "groups of 2 and 1, got " + sizeA + " and " + sizeC);
            h.assertTrue(ca.group().rate() == 20_000, "2 cubes, 20,000 FE/t, was " + ca.group().rate());
        } finally {
            ModConfigs.SERVER.energyCubeMaxGroupSize.set(old);
        }
        h.succeed();
    }

    /** The side windows follow the group's fill in eighths: empty 0, a quarter 2, half 4, nearly full 7, full 8. */
    static void cubeWindow(GameTestHelper h) {
        var charge = com.jax3.barelyfunctionalcontraptions.sheep.blocks.EnergyCubeBlock.CHARGE;
        int[][] cases = {{0, 0}, {250_000, 2}, {500_000, 4}, {990_000, 7}, {1_000_000, 8}, {1_000, 1}};
        BlockPos[] spots = new BlockPos[cases.length];
        for (int i = 0; i < cases.length; i++) {
            spots[i] = new BlockPos(i, 1, i % 2 == 0 ? 1 : 4); // apart, so each is its own group
            cube(h, spots[i]).storage().set(cases[i][0]);
        }
        h.succeedWhen(() -> {
            for (int i = 0; i < cases.length; i++) {
                int expected = cases[i][1];
                h.assertBlockProperty(spots[i], charge, expected);
            }
        });
    }

    /**
     * The GUI's numbers, read through a real menu: two cubes' buffer and rate, the stored energy, and the measured
     * flow in (5,000 FE every tick) and its Charging status, then Discharging once energy is only taken out.
     */
    static void cubeGui(GameTestHelper h) {
        BlockPos a = new BlockPos(2, 1, 3), b = new BlockPos(3, 1, 3);
        var cubeA = cube(h, a);
        cube(h, b);
        Player player = h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var menu = (com.jax3.barelyfunctionalcontraptions.sheep.menu.EnergyCubeMenu) cubeA.createMenu(0, player.getInventory(), player);
        EnergyHandler face = cubeFace(h, a, net.minecraft.core.Direction.WEST);
        h.startSequence()
                .thenExecuteFor(45, () -> cubeInsert(face, 5_000))
                .thenExecute(() -> {
                    h.assertTrue(menu.getCubes() == 2, "2 cubes, got " + menu.getCubes());
                    h.assertTrue(menu.getCapacity() == 2_000_000L, "2,000,000 FE buffer, got " + menu.getCapacity());
                    h.assertTrue(menu.getRate() == 20_000, "20,000 FE/t, got " + menu.getRate());
                    h.assertTrue(menu.getAmount() == cubeA.group().amount() && menu.getAmount() >= 200_000, "stored energy, got " + menu.getAmount());
                    h.assertTrue(menu.getInRate() == 5_000 && menu.getOutRate() == 0, "5,000 FE/t in, 0 out; got " + menu.getInRate() + " / " + menu.getOutRate());
                    h.assertTrue(menu.getStatus() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.CubeStatus.CHARGING, "Charging, got " + menu.getStatus());
                })
                .thenExecuteFor(45, () -> cubeExtract(face, 3_000))
                .thenExecute(() -> {
                    h.assertTrue(menu.getInRate() == 0 && menu.getOutRate() == 3_000, "0 in, 3,000 FE/t out; got " + menu.getInRate() + " / " + menu.getOutRate());
                    h.assertTrue(menu.getStatus() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.CubeStatus.DISCHARGING, "Discharging, got " + menu.getStatus());
                })
                .thenSucceed();
    }

    /**
     * Touching cubes connect (their shared faces lose the frame), and a stack fills like one tank: two layers at 75%
     * show a full bottom layer and a half-full top layer; at 25% a half-full bottom and an empty top.
     */
    static void cubeStack(GameTestHelper h) {
        var charge = com.jax3.barelyfunctionalcontraptions.sheep.blocks.EnergyCubeBlock.CHARGE;
        var connected = com.jax3.barelyfunctionalcontraptions.sheep.blocks.EnergyCubeBlock.CONNECTED;
        BlockPos bottomL = new BlockPos(2, 1, 3), bottomR = new BlockPos(3, 1, 3), topL = new BlockPos(2, 2, 3), topR = new BlockPos(3, 2, 3);
        var a = cube(h, bottomL);
        var b = cube(h, bottomR);
        var c = cube(h, topL);
        var d = cube(h, topR);
        h.assertBlockProperty(bottomL, connected.get(net.minecraft.core.Direction.UP), true);
        h.assertBlockProperty(bottomL, connected.get(net.minecraft.core.Direction.EAST), true);
        h.assertBlockProperty(bottomL, connected.get(net.minecraft.core.Direction.WEST), false);
        h.assertBlockProperty(topR, connected.get(net.minecraft.core.Direction.DOWN), true);
        h.assertBlockProperty(topR, connected.get(net.minecraft.core.Direction.UP), false);
        for (var cube : List.of(a, b, c, d)) cube.storage().set(750_000); // 75% of 4,000,000
        h.startSequence()
                .thenWaitUntil(() -> {
                    h.assertBlockProperty(bottomL, charge, 8);
                    h.assertBlockProperty(bottomR, charge, 8);
                    h.assertBlockProperty(topL, charge, 4);
                    h.assertBlockProperty(topR, charge, 4);
                })
                .thenExecute(() -> { for (var cube : List.of(a, b, c, d)) cube.storage().set(250_000); }) // 25%
                .thenWaitUntil(() -> {
                    h.assertBlockProperty(bottomL, charge, 4);
                    h.assertBlockProperty(topR, charge, 0);
                })
                .thenExecute(() -> h.setBlock(topL, net.minecraft.world.level.block.Blocks.AIR))
                .thenExecute(() -> h.assertBlockProperty(bottomL, connected.get(net.minecraft.core.Direction.UP), false))
                .thenSucceed();
    }
}
