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

/** GameTests: Mechanical Separator. Registered in {@link ModGameTests}. */
final class SeparatorGameTests {
    private SeparatorGameTests() {}

    /**
     * A Wither Wool Bale needs more FE a tick than the separator's 1,000 FE/t input limit: the limit rises to twice what
     * the bale needs, so a Creative Generator beside it keeps it running without a pause.
     */
    static void separatorFeedsCostlyBales(GameTestHelper h) {
        BlockPos pos = new BlockPos(2, 1, 2);
        h.setBlock(pos, ModBlocks.MECHANICAL_SEPARATOR.get());
        var sep = h.getBlockEntity(pos, MechanicalSeparatorBlockEntity.class);
        sep.getInventory().setStack(SeparatorInventory.INPUT, com.jax3.barelyfunctionalcontraptions.sheep.items.WoolBaleItem.create(BarelyFunctionalContraptions.id("wither"), 1));
        h.setBlock(pos.east(), ModBlocks.CREATIVE_GENERATOR.get());
        java.util.List<com.jax3.barelyfunctionalcontraptions.sheep.blockentity.MachineStatus> seen = new java.util.ArrayList<>();
        h.onEachTick(() -> seen.add(sep.getStatus()));
        h.runAfterDelay(60, () -> {
            int perTick = sep.getEnergyPerTick();
            h.assertTrue(perTick > 1_000, "a Wither bale needs more than 1,000 FE/t, needs " + perTick);
            var handler = h.getLevel().getCapability(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK, h.absolutePos(pos), Direction.UP);
            int accepted;
            try (var tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) {
                accepted = handler.insert(Integer.MAX_VALUE, tx); // not committed: just how much it would take
            }
            h.assertTrue(accepted >= Math.min(2 * perTick, handler.getCapacityAsInt() - handler.getAmountAsInt()) || accepted == 0,
                    "it takes up to twice that a tick, took " + accepted);
            long waiting = seen.stream().skip(5).filter(st -> st == com.jax3.barelyfunctionalcontraptions.sheep.blockentity.MachineStatus.NO_ENERGY).count();
            h.assertTrue(waiting == 0, "and never runs short of power, short " + waiting + " ticks: " + seen);
            h.assertTrue(sep.getProgress() >= 50, "it keeps going, progress " + sep.getProgress());
            h.succeed();
        });
    }

    static void separatorProcesses(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 1, 3);
        MechanicalSeparatorBlockEntity be = separator(h, pos);
        h.assertTrue(insertEnergy(be.getEnergy(), 100_000) == 100_000, "machine should accept 100,000 FE");
        be.getInventory().setStack(SeparatorInventory.INPUT, ResourceWoolItem.create(IRON, 1));
        h.succeedWhen(() -> {
            ItemStack raw = be.getInventory().getStack(SeparatorInventory.PRIMARY);
            h.assertTrue(raw.is(Items.RAW_IRON) && raw.getCount() >= 2 && raw.getCount() <= 4, "2-4 raw iron expected, got " + raw);
            h.assertTrue(be.getInventory().getStack(SeparatorInventory.SECONDARY).is(Items.STRING)
                    && be.getInventory().getStack(SeparatorInventory.SECONDARY).getCount() == 2, "2 string expected");
            h.assertTrue(be.getInventory().getStack(SeparatorInventory.INPUT).isEmpty(), "input consumed");
            h.assertTrue(be.getEnergy().getEnergy() == 80_000, "exactly 20,000 FE used, have " + be.getEnergy().getEnergy());
        });
    }

    /**
     * With its jam odds at 1, a separator that finished Iron Wool jams when Gold Wool goes in: it stops, then shears
     * on it clear the jam and it finishes the gold. The same wool again never jams it.
     */
    static void separatorJams(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 1, 3);
        MechanicalSeparatorBlockEntity be = separator(h, pos);
        be.setJamChanceOverride(1.0);
        insertEnergy(be.getEnergy(), 200_000);
        be.getInventory().setStack(SeparatorInventory.INPUT, ResourceWoolItem.create(IRON, 2));
        h.runAfterDelay(110, () -> {
            h.assertTrue(be.getInventory().getStack(SeparatorInventory.INPUT).isEmpty() && !be.isJammed(), "two Iron Wool in a row never jam it");
            be.getInventory().setStack(SeparatorInventory.PRIMARY, ItemStack.EMPTY);
            be.getInventory().setStack(SeparatorInventory.SECONDARY, ItemStack.EMPTY);
            be.getInventory().setStack(SeparatorInventory.BONUS, ItemStack.EMPTY); // iron nuggets would block gold's
            be.getInventory().setStack(SeparatorInventory.INPUT, ResourceWoolItem.create(BarelyFunctionalContraptions.id("gold"), 1));
        });
        h.runAfterDelay(130, () -> {
            h.assertTrue(be.isJammed() && be.getStatus() == MachineStatus.JAMMED, "a different wool jams it: " + be.getStatus());
            h.assertTrue(be.getProgress() == 0 && be.jamSecondsLeft() > 0, "it stops while jammed");
            Player player = h.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.SHEARS));
            h.useBlock(pos, player);
            h.assertTrue(!be.isJammed(), "shears clear the jam");
            h.assertTrue(player.getMainHandItem().getDamageValue() == 1, "and wear a little");
        });
        h.runAfterDelay(200, () -> {
            h.assertTrue(be.getInventory().getStack(SeparatorInventory.PRIMARY).is(Items.RAW_GOLD), "then it separates the gold");
            h.succeed();
        });
    }

    static void separatorNoEnergy(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 1, 3);
        MechanicalSeparatorBlockEntity be = separator(h, pos);
        be.getInventory().setStack(SeparatorInventory.INPUT, ResourceWoolItem.create(IRON, 1));
        insertEnergy(be.getEnergy(), 5_000); // 20,000 FE over 50 ticks is 400 FE a tick: enough for 12 of them
        h.runAfterDelay(60, () -> {
            h.assertTrue(be.getStatus() == MachineStatus.NO_ENERGY, "status should be NO_ENERGY, was " + be.getStatus());
            h.assertTrue(be.getProgress() == 12, "progress should pause at 12, was " + be.getProgress());
            h.assertTrue(!be.getInventory().getStack(SeparatorInventory.INPUT).isEmpty(), "input must remain");
            h.assertTrue(be.getInventory().getStack(SeparatorInventory.PRIMARY).isEmpty(), "no output without energy");
            h.assertFalse(h.getBlockState(pos).getValue(com.jax3.barelyfunctionalcontraptions.sheep.blocks.MechanicalSeparatorBlock.ACTIVE), "inactive when unpowered");
            insertEnergy(be.getEnergy(), 100_000);
        });
        h.runAfterDelay(160, () -> {
            h.assertTrue(be.getInventory().getStack(SeparatorInventory.PRIMARY).is(Items.RAW_IRON), "resumes and finishes once powered");
            h.succeed();
        });
    }

    static void separatorAutomationSides(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 1, 3);
        MechanicalSeparatorBlockEntity be = separator(h, pos); // facing north
        var level = h.getLevel();
        BlockPos abs = h.absolutePos(pos);
        ResourceHandler<ItemResource> top = level.getCapability(Capabilities.Item.BLOCK, abs, Direction.UP);
        ResourceHandler<ItemResource> bottom = level.getCapability(Capabilities.Item.BLOCK, abs, Direction.DOWN);
        ResourceHandler<ItemResource> front = level.getCapability(Capabilities.Item.BLOCK, abs, Direction.NORTH);
        h.assertTrue(top != null && bottom != null, "top and bottom expose item handlers");
        h.assertTrue(front == null, "front exposes no item handler by default");
        h.assertTrue(insertItem(top, new ItemStack(Items.DIRT)) == 0, "invalid input rejected");
        h.assertTrue(insertItem(top, ResourceWoolItem.create(IRON, 4)) == 4, "wool accepted from top");
        h.assertTrue(insertItem(bottom, ResourceWoolItem.create(IRON, 1)) == 0, "bottom is output-only");
        be.getInventory().setStack(SeparatorInventory.PRIMARY, new ItemStack(Items.RAW_IRON, 5));
        // By default a pipe on any side (here the top, an input side) can take the outputs, like the shears'.
        try (Transaction tx = Transaction.openRoot()) {
            h.assertTrue(top.extract(ItemResource.of(Items.RAW_IRON), 5, tx) == 5, "the top gives up outputs too");
        }
        // With pipesTakeOutputsFromAnySide off, only the output sides (the bottom) do.
        var anySide = ModConfigs.SERVER.extractFromAnySide;
        try {
            anySide.set(false);
            ResourceHandler<ItemResource> inputOnly = level.getCapability(Capabilities.Item.BLOCK, abs, Direction.UP);
            try (Transaction tx = Transaction.openRoot()) {
                h.assertTrue(inputOnly.extract(ItemResource.of(Items.RAW_IRON), 5, tx) == 0, "switched off, the top can't take outputs");
            }
            h.assertTrue(insertItem(inputOnly, ResourceWoolItem.create(IRON, 1)) == 1, "but still takes wool");
        } finally {
            anySide.set(true);
        }
        try (Transaction tx = Transaction.openRoot()) {
            h.assertTrue(bottom.extract(ItemResource.of(Items.RAW_IRON), 5, tx) == 5, "bottom extracts outputs");
            h.assertTrue(bottom.extract(ResourceWoolItem.getResource(ResourceWoolItem.create(IRON, 1), false).map(r -> ItemResource.of(ResourceWoolItem.create(IRON, 1))).orElseThrow(), 1, tx) == 0,
                    "input cannot be extracted");
        }
        EnergyHandler frontEnergy = level.getCapability(Capabilities.Energy.BLOCK, abs, Direction.NORTH);
        EnergyHandler backEnergy = level.getCapability(Capabilities.Energy.BLOCK, abs, Direction.SOUTH);
        h.assertTrue(frontEnergy == null && backEnergy != null, "energy accepted on back, not front");
        try (Transaction tx = Transaction.openRoot()) {
            h.assertTrue(backEnergy.insert(5_000, tx) == ModConfigs.getInt(ModConfigs.SERVER.maxEnergyInput), "insert rate limited");
            h.assertTrue(backEnergy.extract(100, tx) == 0, "machine never outputs energy");
        }
        h.succeed();
    }

    static void separatorHopperChain(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 2, 3);
        MechanicalSeparatorBlockEntity be = separator(h, pos);
        insertEnergy(be.getEnergy(), 100_000);
        h.setBlock(new BlockPos(3, 3, 3), Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.DOWN));
        h.setBlock(new BlockPos(3, 1, 3), Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.NORTH));
        h.setBlock(new BlockPos(3, 1, 2), Blocks.CHEST);
        HopperBlockEntity input = h.getBlockEntity(new BlockPos(3, 3, 3), HopperBlockEntity.class);
        input.setItem(0, ResourceWoolItem.create(BarelyFunctionalContraptions.id("coal"), 2));
        h.succeedWhen(() -> {
            BlockEntity chest = h.getBlockEntity(new BlockPos(3, 1, 2), BlockEntity.class);
            int coal = 0, string = 0;
            var container = (net.minecraft.world.Container) chest;
            for (int i = 0; i < container.getContainerSize(); i++) {
                ItemStack s = container.getItem(i);
                if (s.is(Items.COAL)) coal += s.getCount();
                if (s.is(Items.STRING)) string += s.getCount();
            }
            h.assertTrue(coal >= 4 && coal <= 8 && string == 4, "chest should receive 4-8 coal (2-4 per wool) and 4 string, has " + coal + "/" + string);
        });
    }

    static void separatorOutputFull(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 1, 3);
        MechanicalSeparatorBlockEntity be = separator(h, pos);
        insertEnergy(be.getEnergy(), 100_000);
        be.getInventory().setStack(SeparatorInventory.SECONDARY, new ItemStack(Items.STRING, 63));
        be.getInventory().setStack(SeparatorInventory.INPUT, ResourceWoolItem.create(IRON, 1));
        h.runAfterDelay(120, () -> {
            h.assertTrue(be.getStatus() == MachineStatus.OUTPUT_FULL, "should report OUTPUT_FULL, was " + be.getStatus());
            h.assertTrue(be.getInventory().getStack(SeparatorInventory.INPUT).getCount() == 1, "input untouched");
            h.assertTrue(be.getEnergy().getEnergy() == 100_000, "no energy used while blocked");
            h.succeed();
        });
    }

    static void separatorPersists(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 1, 3);
        MechanicalSeparatorBlockEntity be = separator(h, pos);
        insertEnergy(be.getEnergy(), 50_000);
        be.getInventory().setStack(SeparatorInventory.INPUT, ResourceWoolItem.create(IRON, 3));
        h.runAfterDelay(10, () -> {
            CompoundTag tag = be.saveWithFullMetadata(h.getLevel().registryAccess());
            BlockEntity loaded = BlockEntity.loadStatic(be.getBlockPos(), be.getBlockState(), tag, h.getLevel().registryAccess());
            h.assertTrue(loaded instanceof MechanicalSeparatorBlockEntity, "reload produced " + loaded);
            MechanicalSeparatorBlockEntity copy = (MechanicalSeparatorBlockEntity) loaded;
            h.assertTrue(copy.getEnergy().getEnergy() == be.getEnergy().getEnergy(), "energy persisted");
            h.assertTrue(copy.getProgress() == be.getProgress() && copy.getProgress() > 0, "progress persisted: " + copy.getProgress());
            h.assertTrue(ItemStack.matches(copy.getInventory().getStack(SeparatorInventory.INPUT), be.getInventory().getStack(SeparatorInventory.INPUT)), "inventory persisted");
            h.succeed();
        });
    }

    static void separatingRecipe(GameTestHelper h) {
        var sep = SeparationLookup.find(h.getLevel(), new ItemStack(Vanilla.wool(DyeColor.RED)));
        h.assertTrue(sep.isPresent() && sep.get().primary().create().is(Items.STRING) && sep.get().primary().count() == 3,
                "separating recipe should turn wool into 3 string: " + sep);
        h.assertTrue(SeparationLookup.find(h.getLevel(), new ItemStack(Items.DIRT)).isEmpty(), "dirt is not separable");
        h.succeed();
    }

    /** Materials come out 2 to 4 a wool; whole items (tag whole_items) exactly 1. */
    static void outputRange(GameTestHelper h) {
        java.util.Set<Integer> seen = new java.util.TreeSet<>();
        int wholeItems = 0;
        net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create(42);
        for (SheepResource r : SheepResourceRegistry.server().all()) {
            Separation s = r.separation();
            if (s.primary().create().is(WHOLE_ITEMS)) {
                // Whole items (a Compass, not a material) come back one at a time: exactly 1 a wool.
                h.assertTrue(s.primaryLabel().equals("1") && s.maxPrimaryCount() == 1, r.id() + " gives a whole item, so exactly 1, label " + s.primaryLabel());
                for (int i = 0; i < 100; i++) h.assertTrue(s.rollPrimaryCount(random) == 1, r.id() + " rolled more than 1");
                wholeItems++;
                continue;
            }
            h.assertTrue(s.primaryLabel().equals("2-4"), r.id() + " should output 2-4, label " + s.primaryLabel());
            h.assertTrue(s.maxPrimaryCount() == 4, r.id() + " machine reserves room for 4");
            for (int i = 0; i < 1000; i++) {
                int n = s.rollPrimaryCount(random);
                h.assertTrue(n >= 2 && n <= 4, r.id() + " rolled " + n);
                seen.add(n);
            }
        }
        h.assertTrue(seen.equals(java.util.Set.of(2, 3, 4)), "all of 2, 3 and 4 occur: " + seen);
        h.assertTrue(wholeItems >= 1, "the Magnet sheep's Compass is checked as a whole item");
        // Plain numbers still work and mean a fixed count.
        var ops = h.getLevel().registryAccess().createSerializationContext(JsonOps.INSTANCE);
        var fixed = com.jax3.barelyfunctionalcontraptions.sheep.resource.CountRange.CODEC.parse(ops, new com.google.gson.JsonPrimitive(3)).getOrThrow();
        h.assertTrue(fixed.isFixed() && fixed.min() == 3, "plain number = fixed count");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.resource.CountRange.CODEC.parse(ops, JsonParser.parseString("{\"min\":5,\"max\":2}")).error().isPresent(),
                "min > max rejected");
        h.succeed();
    }

    /** A bale gives 12 wool's worth for 15 wool's energy over 9 wool's time; counts never pass a stack. */
    static void woolBaleSeparationNumbers(GameTestHelper h) {
        var iron = com.jax3.barelyfunctionalcontraptions.sheep.recipe.SeparationLookup.find(h.getLevel(),
                com.jax3.barelyfunctionalcontraptions.sheep.items.WoolBaleItem.create(IRON, 1)).orElseThrow();
        h.assertTrue(iron.primary().item().value() == Items.RAW_IRON && iron.primaryRange().min() == 24 && iron.primaryRange().max() == 48,
                "an Iron Wool Bale gives 24-48 raw iron, got " + iron.primaryRange());
        h.assertTrue(iron.secondary().orElseThrow().count() == 24, "and 24 string, got " + iron.secondary());
        h.assertTrue(iron.bonus().orElseThrow().item().count() == 36 && Math.abs(iron.bonus().get().chance() - 0.1F) < 1e-6,
                "and a 10% chance of 36 iron nuggets, got " + iron.bonus());
        // 300,000 FE over 900 ticks of wool's time, which the x2 speed makes 450.
        h.assertTrue(iron.effectiveEnergy() == 300_000 && iron.effectiveTicks() == 450,
                "for 300,000 FE over 450 ticks, got " + iron.effectiveEnergy() + " / " + iron.effectiveTicks());
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.recipe.SeparationLookup.find(h.getLevel(),
                new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.WOOL_BALE.get())).isEmpty(), "a blank bale doesn't separate");
        // Ender pearls stack to 16: a bale of pearl wool gives at most a stack.
        var pearls = new com.jax3.barelyfunctionalcontraptions.sheep.resource.Separation(new net.minecraft.world.item.ItemStackTemplate(Items.ENDER_PEARL, 2), 4,
                java.util.Optional.empty(), java.util.Optional.of(new com.jax3.barelyfunctionalcontraptions.sheep.resource.ChanceOutput(
                        new net.minecraft.world.item.ItemStackTemplate(Items.ENDER_PEARL, 3), 0.5F)), java.util.Optional.empty(), java.util.Optional.empty()).baled();
        h.assertTrue(pearls.maxPrimaryCount() <= 16 && pearls.bonus().orElseThrow().item().count() <= 16,
                "bale outputs fit in a stack, got " + pearls.maxPrimaryCount() + " / " + pearls.bonus());
        h.succeed();
    }

    /** A whole Iron Wool Bale through the separator: 24-48 raw iron and 24 string, the bale used up. */
    static void separatorSeparatesBale(GameTestHelper h) {
        MechanicalSeparatorBlockEntity be = separator(h, new BlockPos(3, 1, 3));
        be.getInventory().setStack(SeparatorInventory.INPUT, com.jax3.barelyfunctionalcontraptions.sheep.items.WoolBaleItem.create(IRON, 1));
        h.onEachTick(() -> be.getEnergy().set(be.getEnergy().getCapacityAsInt()));
        h.succeedWhen(() -> {
            ItemStack raw = be.getInventory().getStack(SeparatorInventory.PRIMARY);
            h.assertTrue(raw.is(Items.RAW_IRON) && raw.getCount() >= 24 && raw.getCount() <= 48, "24-48 raw iron expected, got " + raw);
            h.assertTrue(be.getInventory().getStack(SeparatorInventory.SECONDARY).getCount() == 24, "24 string expected");
            h.assertTrue(be.getInventory().getStack(SeparatorInventory.INPUT).isEmpty(), "bale used up");
        });
    }
}
