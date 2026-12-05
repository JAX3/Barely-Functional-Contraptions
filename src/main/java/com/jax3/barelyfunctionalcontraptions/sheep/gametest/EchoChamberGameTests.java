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

/** GameTests: Echo Chamber. Registered in {@link ModGameTests}. */
final class EchoChamberGameTests {
    private EchoChamberGameTests() {}

    /**
     * The work-in-progress Echo Chamber fills the 3x3x3 space behind and above where it's placed, facing the player;
     * breaking any block of it removes the lot, and it won't place where any of that space is taken.
     */
    static void echoChamber(GameTestHelper h) {
        var block = ModBlocks.ECHO_CHAMBER.get();
        var part = com.jax3.barelyfunctionalcontraptions.sheep.blocks.EchoChamberBlock.PART;
        var layer = com.jax3.barelyfunctionalcontraptions.sheep.blocks.EchoChamberBlock.LAYER;
        var facingProperty = com.jax3.barelyfunctionalcontraptions.sheep.blocks.EchoChamberBlock.FACING;
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(6, 0, 6))) h.setBlock(p, Blocks.STONE);
        // The middle of the platform, so it fits whichever way the mock player faces.
        BlockPos floor = h.absolutePos(new BlockPos(3, 0, 3));
        Runnable place = () -> {
            Player player = playerHolding(h, new ItemStack(ModItems.ECHO_CHAMBER.get()));
            player.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND,
                    new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(floor), Direction.UP, floor, false)));
        };
        place.run();
        BlockPos origin = floor.above();
        net.minecraft.world.level.block.state.BlockState placed = h.getLevel().getBlockState(origin);
        h.assertTrue(placed.is(block), "the front middle block is where it was placed, was " + placed);
        Direction facing = placed.getValue(facingProperty);
        java.util.List<BlockPos> all = new java.util.ArrayList<>();
        for (int p = 0; p < 9; p++) {
            for (int l = 0; l < 3; l++) {
                BlockPos at = com.jax3.barelyfunctionalcontraptions.sheep.blocks.EchoChamberBlock.at(origin, facing, p, l);
                net.minecraft.world.level.block.state.BlockState state = h.getLevel().getBlockState(at);
                h.assertTrue(state.is(block) && state.getValue(part) == p && state.getValue(layer) == l && state.getValue(facingProperty) == facing,
                        "column " + p + " layer " + l + " at " + at + ", was " + state);
                all.add(at);
            }
        }
        // (Test platforms can be rotated, so this checks world positions: its bottom layer stands on the stone floor.)
        h.assertTrue(all.stream().distinct().count() == 27 && all.stream().filter(at -> at.getY() == origin.getY())
                .allMatch(at -> h.getLevel().getBlockState(at.below()).is(Blocks.STONE)), "27 different blocks, standing on the floor");
        // Breaking the top back corner takes the rest with it.
        h.getLevel().destroyBlock(com.jax3.barelyfunctionalcontraptions.sheep.blocks.EchoChamberBlock.at(origin, facing, 8, 2), false);
        h.runAfterDelay(2, () -> {
            for (BlockPos at : all) h.assertTrue(h.getLevel().getBlockState(at).isAir(), at + " is gone too, was " + h.getLevel().getBlockState(at));
            // Blocked: a stone where its top back corner would go.
            h.getLevel().setBlockAndUpdate(com.jax3.barelyfunctionalcontraptions.sheep.blocks.EchoChamberBlock.at(origin, facing, 8, 2), Blocks.STONE.defaultBlockState());
            place.run();
            h.assertFalse(h.getLevel().getBlockState(origin).is(block), "it won't place where any of its space is taken");
            h.succeed();
        });
    }

    /** It counts the grown, fleeced Warden sheep in the pen in front of its dish, and no others. */
    static void echoCountsHerd(GameTestHelper h) {
        var be = buildEchoChamber(h);
        BlockPos front = be.getBlockPos().north();
        echoSheep(h, front.north(2), "warden");
        echoSheep(h, front.north(3).west(), "warden");
        echoSheep(h, front.north(2).east(2), "iron");                // not a Warden sheep
        echoSheep(h, front.north(4), "warden").setSheared(true);     // no fleece
        echoSheep(h, front.north(3).west(4), "warden");              // outside the pen
        echoSheep(h, front.north(4).east(), "warden").setAge(-24000); // a lamb
        be.scan(h.getLevel(), be.getBlockPos(), Direction.NORTH);
        h.assertTrue(be.herd() == 2, "two Warden sheep count, got " + be.herd());
        h.succeed();
    }

    /** The output follows the herd, the noise level and how steady it is; a comparator reads the noise level. */
    static void echoPower(GameTestHelper h) {
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EchoChamberBlockEntity.power(1, 7, 1.0) == 8_000, "one sheep, steady, in the sweet spot: 8,000");
        int[] herd = {8_000, 14_000, 18_000, 20_000};
        for (int n = 1; n <= 4; n++) {
            int got = com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EchoChamberBlockEntity.power(n, 7, 1.0);
            h.assertTrue(got == herd[n - 1], n + " sheep make " + herd[n - 1] + ", got " + got);
        }
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EchoChamberBlockEntity.power(5, 7, 1.0) == 20_000, "a fifth sheep adds nothing");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EchoChamberBlockEntity.power(4, 0, 1.0) == 0, "silence makes nothing");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EchoChamberBlockEntity.power(4, 3, 1.0) == 12_000, "too quiet (3 of 5): three fifths");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EchoChamberBlockEntity.power(4, 12, 1.0) == 12_000, "too loud (2 over): two fifths less");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EchoChamberBlockEntity.power(4, 15, 1.0) == 0, "far too loud makes nothing");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EchoChamberBlockEntity.power(4, 7, 0.0) == 10_000, "an erratic noise gets half");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EchoChamberBlockEntity.steadiness(new int[]{2, 2, 2, 2, 2}) == 1.0, "the same every fifth is perfectly steady");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EchoChamberBlockEntity.steadiness(new int[]{0, 0, 10, 0, 0}) == 0.0, "one burst is not steady at all");
        // In the world: two Warden sheep hearing a steady level 10 (four vibrations every two seconds).
        var be = buildEchoChamber(h);
        BlockPos front = be.getBlockPos().north();
        echoSheep(h, front.north(2), "warden");
        echoSheep(h, front.north(3), "warden");
        be.hearSteadily(4);
        h.runAfterDelay(2, () -> {
            h.assertTrue(be.noise() == 10 && be.herd() == 2, "noise 10 and two sheep, got " + be.noise() + " and " + be.herd());
            h.assertTrue(be.generating() == 14_000 && be.state() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EchoChamberBlockEntity.State.LISTENING,
                    "listening at 14,000 FE/t, got " + be.state() + " " + be.generating());
            var state = h.getLevel().getBlockState(front);
            h.assertTrue(state.getAnalogOutputSignal(h.getLevel(), front, Direction.NORTH) == 10, "a comparator reads the noise level, 10");
            h.succeed();
        });
    }

    /** It hears vibrations near its dish, but not its own Warden sheep moving, and not through a wall of wool. */
    static void echoHearing(GameTestHelper h) {
        var be = buildEchoChamber(h);
        BlockPos front = be.getBlockPos().north();
        net.minecraft.server.level.ServerLevel level = h.getLevel();
        Sheep listener = echoSheep(h, front.north(2), "warden");
        be.scan(level, be.getBlockPos(), Direction.NORTH);
        int before = be.hearingNow();
        BlockPos noteAt = front.north(4).above();
        level.gameEvent(net.minecraft.world.level.gameevent.GameEvent.NOTE_BLOCK_PLAY, noteAt, net.minecraft.world.level.gameevent.GameEvent.Context.of(Blocks.NOTE_BLOCK.defaultBlockState()));
        h.assertTrue(be.hearingNow() == before + 1, "a note block 4 blocks out is heard");
        level.gameEvent(net.minecraft.world.level.gameevent.GameEvent.STEP, listener.blockPosition(), net.minecraft.world.level.gameevent.GameEvent.Context.of(listener));
        h.assertTrue(be.hearingNow() == before + 1, "its own Warden sheep's steps aren't counted");
        Sheep stranger = echoSheep(h, front.north(3).west(2), "iron");
        level.gameEvent(net.minecraft.world.level.gameevent.GameEvent.STEP, stranger.blockPosition(), net.minecraft.world.level.gameevent.GameEvent.Context.of(stranger));
        h.assertTrue(be.hearingNow() == before + 2, "another sheep's steps are");
        // A note block shut in a box of wool can't be heard.
        BlockPos boxed = front.north(4).east(3).above();
        var wool = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace("white_wool")).defaultBlockState();
        for (BlockPos p : BlockPos.betweenClosed(boxed.offset(-1, -1, -1), boxed.offset(1, 1, 1))) {
            if (!p.equals(boxed)) level.setBlockAndUpdate(p, wool);
        }
        level.gameEvent(net.minecraft.world.level.gameevent.GameEvent.NOTE_BLOCK_PLAY, boxed, net.minecraft.world.level.gameevent.GameEvent.Context.of(Blocks.NOTE_BLOCK.defaultBlockState()));
        h.assertTrue(be.hearingNow() == before + 2, "nothing gets through the wool");
        h.succeed();
    }

    /**
     * Too quiet for long enough and its Warden sheep fall asleep and it stops; noise back in the sweet spot wakes them,
     * they take a moment to settle, and then it makes power again.
     */
    static void echoSleep(GameTestHelper h) {
        var be = buildEchoChamber(h);
        echoSheep(h, be.getBlockPos().north(3), "warden");
        int sleepTicks = ModConfigs.getInt(ModConfigs.SERVER.echoSleepTicks), wakeTicks = ModConfigs.getInt(ModConfigs.SERVER.echoWakeTicks);
        be.hearSteadily(0);
        be.setMeters(sleepTicks - 3, 0); // nearly asleep already
        h.runAfterDelay(5, () -> {
            h.assertTrue(be.asleep() && be.state() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EchoChamberBlockEntity.State.ASLEEP
                    && be.generating() == 0, "silence sends its sheep to sleep, got " + be.state());
            be.hearSteadily(3); // noise level 7: back in the sweet spot
            h.runAfterDelay(2, () -> {
                h.assertTrue(!be.asleep() && be.state() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EchoChamberBlockEntity.State.WAKING
                        && be.generating() == 0, "the noise wakes them, and they settle first, got " + be.state());
                h.runAfterDelay(wakeTicks, () -> {
                    be.hearSteadily(3);
                    h.runAfterDelay(1, () -> {
                        h.assertTrue(be.state() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EchoChamberBlockEntity.State.LISTENING
                                && be.generating() > 0, "then it listens again, got " + be.state() + " at " + be.generating() + " FE/t");
                        h.succeed();
                    });
                });
            });
        });
    }

    /**
     * Too loud for long enough and the room shrieks: it stops for its cooldown, and its shriek meter empties. (The
     * Darkness it gives nearby players is vanilla's own Warden helper; the screenshot harness shows it on a real player.)
     */
    static void echoShriek(GameTestHelper h) {
        var be = buildEchoChamber(h);
        echoSheep(h, be.getBlockPos().north(3), "warden");
        int shriekTicks = ModConfigs.getInt(ModConfigs.SERVER.echoShriekTicks), cooldown = ModConfigs.getInt(ModConfigs.SERVER.echoShriekCooldown);
        be.hearSteadily(7); // noise level 15: far too loud
        be.setMeters(0, shriekTicks - 3);
        h.runAfterDelay(5, () -> {
            h.assertTrue(be.state() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EchoChamberBlockEntity.State.SHRIEKED
                    && be.generating() == 0, "it shrieks and stops, got " + be.state());
            h.assertTrue(be.cooldown() > cooldown - 10 && be.shriekMeter() == 0, "for its cooldown, with the meter emptied, got " + be.cooldown() + " / " + be.shriekMeter());
            be.hearSteadily(3); // calm again: it still waits out the cooldown
            h.runAfterDelay(20, () -> {
                h.assertTrue(be.state() == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EchoChamberBlockEntity.State.SHRIEKED && be.generating() == 0,
                        "it stays stopped until the cooldown is over, got " + be.state());
                h.succeed();
            });
        });
    }

    /**
     * Its recipe (Blocks of Blue Steel and a Sculk Wool Bale; Sculk Wool Bales round an Echo Shard; Blocks of Blue Steel round a
     * Functional Machine Block) makes an Echo Chamber (another resource's bale won't do); breaking any block of a placed one drops one Echo Chamber, not one for each of its 27 blocks, and a
     * player needs a pickaxe for it.
     */
    static void echoRecipeAndDrop(GameTestHelper h) {
        ItemStack shard = new ItemStack(Items.ECHO_SHARD), e = ItemStack.EMPTY;
        ItemStack machine = new ItemStack(ModItems.FUNCTIONAL_MACHINE_BLOCK.get());
        ItemStack warden = com.jax3.barelyfunctionalcontraptions.sheep.items.WoolBaleItem.create(BarelyFunctionalContraptions.id("warden"), 1);
        ItemStack iron = com.jax3.barelyfunctionalcontraptions.sheep.items.WoolBaleItem.create(BarelyFunctionalContraptions.id("iron"), 1);
        ItemStack ironBlock = new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.BLUE_STEEL_BLOCK.get()), blackstone = new ItemStack(Items.BLACKSTONE);
        ItemStack made = craft(h, 3, 3, List.of(ironBlock, warden, ironBlock, warden, shard, warden, ironBlock, machine, ironBlock));
        h.assertTrue(made.is(ModItems.ECHO_CHAMBER.get()), "the recipe makes an Echo Chamber, got " + made);
        h.assertTrue(craft(h, 3, 3, List.of(ironBlock, warden, ironBlock, iron, shard, warden, ironBlock, machine, ironBlock)).isEmpty(), "an Iron Wool Bale won't do");
        h.assertTrue(craft(h, 3, 3, List.of(ironBlock, shard, ironBlock, shard, warden, shard, blackstone, machine, blackstone)).isEmpty(), "nor the old layout");
        h.assertTrue(craft(h, 3, 3, List.of(ironBlock, warden, ironBlock, warden, shard, warden, blackstone, machine, blackstone)).isEmpty(), "nor Blackstone at the bottom");
        // Placed on the platform, then broken from its top corner.
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(6, 0, 6))) h.setBlock(p, Blocks.STONE);
        BlockPos front = h.absolutePos(new BlockPos(3, 1, 1));
        com.jax3.barelyfunctionalcontraptions.sheep.blocks.EchoChamberBlock.fill(h.getLevel(), front, ModBlocks.ECHO_CHAMBER.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.EchoChamberBlock.FACING, Direction.NORTH));
        BlockPos corner = com.jax3.barelyfunctionalcontraptions.sheep.blocks.EchoChamberBlock.at(front, Direction.NORTH, 8, 2);
        h.getLevel().destroyBlock(corner, true);
        h.runAfterDelay(3, () -> {
            var area = new net.minecraft.world.phys.AABB(front).inflate(6);
            int dropped = h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, area,
                    i -> i.getItem().is(ModItems.ECHO_CHAMBER.get())).stream().mapToInt(i -> i.getItem().getCount()).sum();
            h.assertTrue(dropped == 1, "one Echo Chamber drops, got " + dropped);
            h.assertTrue(h.getLevel().getBlockState(front).isAir(), "and the whole machine is gone");
            for (var item : h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, area)) item.discard();
            // A player in survival mining its front corner with a pickaxe gets one too; with a bare hand, none.
            var state = ModBlocks.ECHO_CHAMBER.get().defaultBlockState().setValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.EchoChamberBlock.FACING, Direction.NORTH);
            var miner = McTest.mockServerPlayer(h, GameType.SURVIVAL);
            com.jax3.barelyfunctionalcontraptions.sheep.blocks.EchoChamberBlock.fill(h.getLevel(), front, state);
            miner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE));
            h.assertTrue(miner.gameMode.destroyBlock(com.jax3.barelyfunctionalcontraptions.sheep.blocks.EchoChamberBlock.at(front, Direction.NORTH, 0, 0)), "it breaks");
            com.jax3.barelyfunctionalcontraptions.sheep.blocks.EchoChamberBlock.fill(h.getLevel(), front, state);
            miner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            h.assertTrue(miner.gameMode.destroyBlock(com.jax3.barelyfunctionalcontraptions.sheep.blocks.EchoChamberBlock.at(front, Direction.NORTH, 2, 1)), "it breaks by hand too");
            h.runAfterDelay(3, () -> {
                int mined = h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, area,
                        i -> i.getItem().is(ModItems.ECHO_CHAMBER.get())).stream().mapToInt(i -> i.getItem().getCount()).sum();
                h.assertTrue(mined == 1, "one from the pickaxe and none by hand, got " + mined);
                h.assertTrue(h.getLevel().getBlockState(front.south()).isAir(), "and it's all gone");
                h.succeed();
            });
        });
    }

    /** It pushes its power out of the port in the middle of its back, and offers power on that face only. */
    static void echoPort(GameTestHelper h) {
        var be = buildEchoChamber(h);
        BlockPos core = be.getBlockPos(), port = core.south(), behind = port.south();
        net.minecraft.server.level.ServerLevel level = h.getLevel();
        h.assertTrue(level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK, port, Direction.SOUTH) != null, "the port offers power on its back face");
        h.assertTrue(level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK, port, Direction.EAST) == null, "but not on its sides");
        h.assertTrue(level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK, port.east(), Direction.SOUTH) == null, "and no other block of it does");
        level.setBlockAndUpdate(behind, ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState());
        echoSheep(h, core.north(3), "warden");
        be.hearSteadily(3);
        h.succeedWhen(() -> {
            var cube = level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK, behind, Direction.NORTH);
            h.assertTrue(cube != null && cube.getAmountAsLong() > 0, "the cube behind its port fills up");
        });
    }
}
