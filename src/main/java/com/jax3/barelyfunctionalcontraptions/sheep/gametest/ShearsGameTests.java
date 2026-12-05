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

/** GameTests: Automatic Shears and dispenser shearing. Registered in {@link ModGameTests}. */
final class ShearsGameTests {
    private ShearsGameTests() {}

    /** Automatic Shears can't see a sheep standing in tall grass; once it's cut, they shear it. */
    static void shearsTallGrass(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(6, 0, 6))) h.setBlock(p, Blocks.GRASS_BLOCK);
        BlockPos shearsPos = new BlockPos(3, 1, 1);
        h.setBlock(shearsPos, ModBlocks.AUTOMATIC_SHEARS.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.AutomaticShearsBlock.FACING, Direction.SOUTH));
        var shears = h.getBlockEntity(shearsPos, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.AutomaticShearsBlockEntity.class);
        shears.getEnergy().set(50_000);
        BlockPos grass = h.absolutePos(new BlockPos(3, 1, 3));
        var level = h.getLevel();
        net.minecraft.world.level.block.DoublePlantBlock.placeAt(level, Blocks.TALL_GRASS.defaultBlockState(), grass, 3);
        Sheep sheep = Vanilla.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        sheep.snapTo(grass.getX() + 0.5, grass.getY(), grass.getZ() + 0.5, 0, 0);
        sheep.setNoAi(true);
        level.addFreshEntity(sheep);
        BlockPos abs = h.absolutePos(shearsPos);
        h.assertTrue(shears.shearArea(level, abs, Direction.SOUTH) == 0 && !sheep.isSheared(), "hidden in tall grass: not sheared");
        level.setBlock(grass.above(), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(grass, Blocks.AIR.defaultBlockState(), 3);
        h.assertTrue(shears.shearArea(level, abs, Direction.SOUTH) == 1 && sheep.isSheared(), "cut down: sheared");
        h.succeed();
    }

    /** Shears every sheep in the 3x3 in front (infused ones give resource wool), and none outside it. */
    static void autoShearsShearsArea(GameTestHelper h) {
        var shears = autoShears(h);
        Sheep iron = sheepAt(h, 3, 2);
        feed(playerHolding(h, new ItemStack(Items.IRON_INGOT)), iron);
        Sheep plain = sheepAt(h, 2, 3);
        Sheep cornerIn = sheepAt(h, 4, 1);
        Sheep beyond = sheepAt(h, 3, 5);   // 5 blocks out: past the 3x3
        Sheep beside = sheepAt(h, 5, 2);   // one column too far to the side
        h.runAfterDelay(5, () -> {
            h.assertTrue(iron.isSheared() && plain.isSheared() && cornerIn.isSheared(), "all three sheep in the 3x3 should be sheared");
            h.assertFalse(beyond.isSheared(), "sheep beyond the area must not be sheared");
            h.assertFalse(beside.isSheared(), "sheep beside the area must not be sheared");
            h.assertTrue(countIn(shears, s -> IRON.equals(ResourceWoolItem.getResourceId(s))) == 1, "1 iron wool stored");
            h.assertTrue(countIn(shears, s -> s.is(Vanilla.wool(DyeColor.WHITE))) >= 2, "plain sheep's white wool stored");
            h.assertTrue(SheepInfusionEvents.getInfusion(iron).usesRemaining() == 99, "infusion uses one shearing as usual");
            h.assertTrue(h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, h.getBounds()).isEmpty(),
                    "everything went into the inventory, nothing on the ground");
            h.assertTrue(shears.getBlockState().getAnalogOutputSignal(h.getLevel(), h.absolutePos(SHEARS_POS), net.minecraft.core.Direction.NORTH) > 0,
                    "comparator reads the stored wool");
            h.succeed();
        });
    }

    /**
     * With its nick odds at 1, the shears nick each sheep they shear for half a heart; a sheep with a heart or less
     * left is spared.
     */
    static void autoShearsNick(GameTestHelper h) {
        var shears = autoShears(h);
        shears.setNickChanceOverride(1.0);
        Sheep healthy = sheepAt(h, 3, 2);
        Sheep weak = sheepAt(h, 2, 3);
        weak.setHealth(1.5F);
        h.runAfterDelay(5, () -> {
            h.assertTrue(healthy.isSheared() && weak.isSheared(), "both are sheared");
            h.assertTrue(healthy.getHealth() == healthy.getMaxHealth() - com.jax3.barelyfunctionalcontraptions.sheep.blockentity.AutomaticShearsBlockEntity.NICK_DAMAGE,
                    "the healthy one is nicked for half a heart: " + healthy.getHealth());
            h.assertTrue(weak.isAlive() && weak.getHealth() == 1.5F, "the weak one is spared: " + weak.getHealth());
            h.assertTrue(shears.nicks() == 1, "one nick counted, got " + shears.nicks());
            h.succeed();
        });
    }

    /** A full inventory stops it shearing; emptying a slot starts it again. */
    static void autoShearsStopWhenFull(GameTestHelper h) {
        var shears = autoShears(h);
        for (int i = 0; i < shears.getContainerSize(); i++) shears.setItem(i, new ItemStack(Items.COBBLESTONE, 64));
        Sheep sheep = sheepAt(h, 3, 2);
        h.startSequence()
                .thenExecuteAfter(25, () -> h.assertFalse(sheep.isSheared(), "a full machine must not shear (and must not drop wool on the ground)"))
                .thenExecute(() -> shears.setItem(4, ItemStack.EMPTY))
                .thenWaitUntil(() -> h.assertTrue(sheep.isSheared(), "shears again once there is room"))
                .thenExecute(() -> h.assertTrue(countIn(shears, s -> s.is(Vanilla.wool(DyeColor.WHITE))) >= 1, "wool stored in the freed slot"))
                .thenSucceed();
    }

    /**
     * Redstone modes work like the separator's: "Active without Signal" pauses while powered and resumes when the signal
     * goes; "Disabled" never runs.
     */
    static void autoShearsRedstone(GameTestHelper h) {
        var shears = autoShears(h);
        shears.setRedstoneMode(RedstoneMode.LOW);
        BlockPos power = new BlockPos(4, 1, 0);
        h.setBlock(power, net.minecraft.world.level.block.Blocks.REDSTONE_BLOCK);
        Sheep sheep = sheepAt(h, 3, 2);
        h.startSequence()
                .thenExecuteAfter(25, () -> {
                    h.assertFalse(sheep.isSheared(), "active-without-signal + powered: paused");
                    h.assertTrue(shears.getStatus() == MachineStatus.REDSTONE_DISABLED, "status shows redstone, was " + shears.getStatus());
                })
                .thenExecute(() -> h.setBlock(power, net.minecraft.world.level.block.Blocks.AIR))
                .thenWaitUntil(() -> h.assertTrue(sheep.isSheared(), "signal removed: shears"))
                .thenExecute(() -> {
                    shears.setRedstoneMode(RedstoneMode.DISABLED);
                    sheep.setSheared(false); // wool back
                })
                .thenExecuteAfter(25, () -> h.assertFalse(sheep.isSheared(), "disabled: never shears"))
                .thenSucceed();
    }

    /** No FE, no shearing; power fed in from the back is used at energyPerShear per sheep; the front takes no power. */
    static void autoShearsNeedPower(GameTestHelper h) {
        var shears = unpoweredAutoShears(h);
        Sheep a = sheepAt(h, 3, 2);
        Sheep b = sheepAt(h, 2, 2);
        int cost = shears.energyPerShear();
        h.assertTrue(cost > 0, "default config needs power");
        var back = h.getLevel().getCapability(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK,
                h.absolutePos(SHEARS_POS), net.minecraft.core.Direction.NORTH);
        var front = h.getLevel().getCapability(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK,
                h.absolutePos(SHEARS_POS), net.minecraft.core.Direction.SOUTH);
        h.assertTrue(back != null, "accepts FE from the back");
        h.assertTrue(front == null, "the front (the blades) takes no FE");
        h.startSequence()
                .thenExecuteAfter(25, () -> {
                    h.assertFalse(a.isSheared() || b.isSheared(), "no power: no shearing");
                    h.assertTrue(shears.getStatus() == MachineStatus.NO_ENERGY, "status No Energy, was " + shears.getStatus());
                    h.assertBlockProperty(SHEARS_POS, com.jax3.barelyfunctionalcontraptions.sheep.blocks.AutomaticShearsBlock.ACTIVE, false);
                })
                // Exactly enough for one sheep: only one is sheared.
                .thenExecute(() -> h.assertTrue(insertEnergy(back, cost) == cost, "back face accepts FE"))
                .thenExecuteAfter(1, () -> h.assertBlockProperty(SHEARS_POS,
                        com.jax3.barelyfunctionalcontraptions.sheep.blocks.AutomaticShearsBlock.ACTIVE, true))
                .thenWaitUntil(() -> h.assertTrue(a.isSheared() || b.isSheared(), "one sheep sheared with one shear's worth of FE"))
                .thenExecuteAfter(25, () -> {
                    h.assertFalse(a.isSheared() && b.isSheared(), "the second sheep must wait for more power");
                    h.assertTrue(shears.getEnergy().getEnergy() == 0, "used exactly " + cost + " FE, left " + shears.getEnergy().getEnergy());
                })
                .thenExecute(() -> insertEnergy(back, cost))
                .thenWaitUntil(() -> h.assertTrue(a.isSheared() && b.isSheared(), "second sheep sheared once powered again"))
                .thenSucceed();
    }

    /** A hopper below takes the wool out; nothing can be put in; mobs outside the tag (a mooshroom) are left alone. */
    static void autoShearsHopperAndTag(GameTestHelper h) {
        var shears = autoShears(h);
        BlockPos hopper = new BlockPos(3, 0, 0);
        h.setBlock(hopper, net.minecraft.world.level.block.Blocks.HOPPER);
        var mooshroom = h.spawn(Vanilla.MOOSHROOM, new BlockPos(2, 1, 2));
        mooshroom.setNoAi(true);
        Sheep sheep = sheepAt(h, 4, 2);

        var handler = h.getLevel().getCapability(net.neoforged.neoforge.capabilities.Capabilities.Item.BLOCK, h.absolutePos(SHEARS_POS), net.minecraft.core.Direction.UP);
        h.assertTrue(handler != null, "exposes an item handler for pipes");
        try (Transaction tx = Transaction.openRoot()) {
            int inserted = handler.insert(net.neoforged.neoforge.transfer.item.ItemResource.of(Items.DIRT), 1, tx);
            h.assertTrue(inserted == 0, "output only: nothing can be inserted, got " + inserted);
        }
        h.assertFalse(shears.canPlaceItem(0, new ItemStack(Items.DIRT)), "hoppers above can't insert either");

        h.succeedWhen(() -> {
            h.assertTrue(sheep.isSheared(), "sheep sheared");
            var hopperBe = h.getBlockEntity(hopper, net.minecraft.world.level.block.entity.HopperBlockEntity.class);
            h.assertTrue(countIn(hopperBe, s -> s.is(Vanilla.wool(DyeColor.WHITE))) >= 1, "hopper below pulls the wool out");
            h.assertTrue(mooshroom.isAlive() && mooshroom.getType() == Vanilla.MOOSHROOM, "mooshroom is not auto-sheared into a cow");
        });
    }

    static void dispenserShears(GameTestHelper h) {
        Sheep sheep = h.spawn(Vanilla.SHEEP, new BlockPos(3, 1, 3));
        sheep.setNoAi(true);
        feed(playerHolding(h, new ItemStack(Items.GOLD_INGOT)), sheep);
        BlockPos dispenserPos = new BlockPos(3, 1, 2);
        h.setBlock(dispenserPos, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.SOUTH));
        DispenserBlockEntity dispenser = h.getBlockEntity(dispenserPos, DispenserBlockEntity.class);
        dispenser.setItem(0, new ItemStack(Items.SHEARS));
        h.setBlock(new BlockPos(2, 1, 2), Blocks.REDSTONE_BLOCK);
        h.succeedWhen(() -> {
            h.assertTrue(sheep.isSheared(), "dispenser should shear the sheep");
            AABB box = new AABB(h.absolutePos(new BlockPos(3, 1, 3))).inflate(3);
            List<ItemEntity> items = h.getLevel().getEntitiesOfClass(ItemEntity.class, box);
            h.assertTrue(items.stream().anyMatch(e -> BarelyFunctionalContraptions.id("gold").equals(ResourceWoolItem.getResourceId(e.getItem()))), "gold wool item entity expected");
            h.assertTrue(items.stream().noneMatch(e -> e.getItem().is(Vanilla.wool(DyeColor.WHITE))), "no plain wool expected");
        });
    }
}
