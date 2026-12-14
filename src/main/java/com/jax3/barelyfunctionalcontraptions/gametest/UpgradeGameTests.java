package com.jax3.barelyfunctionalcontraptions.gametest;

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

/** GameTests: Upgrade cards. Registered in {@link ModGameTests}. */
final class UpgradeGameTests {
    private UpgradeGameTests() {}

    /**
     * The cards' numbers: Speed 60% of the time for 150% of the power, Efficiency 115% of the time for 75%; a second
     * card of a kind does half as much; together they multiply. What each machine makes of them: a 50-tick altar
     * infusion in 30, the shears' 10-tick sweep in 6 at 1.5x the FE a sheep, the furnace's 31 FE/t at 78.
     */
    static void upgradeNumbers(GameTestHelper h) {
        var none = com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades.effectsOf(List.of());
        var speed = com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades.effectsOf(List.of(card(true)));
        var twoSpeed = com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades.effectsOf(List.of(card(true), card(true)));
        var efficiency = com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades.effectsOf(List.of(card(false)));
        var both = com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades.effectsOf(List.of(card(true), card(false)));
        h.assertTrue(none.isNone() && none.ticks(50) == 50 && none.energy(20_000L) == 20_000, "no cards, no change");
        h.assertTrue(Math.abs(speed.time() - 0.6) < 1e-9 && Math.abs(speed.energy() - 1.5) < 1e-9, "Speed: 60% time, 150% power, got " + speed);
        h.assertTrue(Math.abs(twoSpeed.time() - 0.48) < 1e-9 && Math.abs(twoSpeed.energy() - 1.875) < 1e-9, "a second Speed card at half strength, got " + twoSpeed);
        h.assertTrue(Math.abs(efficiency.time() - 1.15) < 1e-9 && Math.abs(efficiency.energy() - 0.75) < 1e-9, "Efficiency: 115% time, 75% power, got " + efficiency);
        h.assertTrue(Math.abs(both.time() - 0.69) < 1e-9 && Math.abs(both.energy() - 1.125) < 1e-9, "both multiply, got " + both);
        h.assertTrue(speed.ticks(50) == 30 && speed.energy(20_000L) == 30_000 && efficiency.ticks(20) == 23 && efficiency.energy(1_000) == 750,
                "a 50-tick job in 30 for 30,000 FE; a 20-tick one in 23 for 750");
        h.assertTrue(speed.perTick(31) == 78, "the furnace's FE/t with Speed, got " + speed.perTick(31));
        var shears = shearsAt(h, new BlockPos(1, 1, 1), Direction.NORTH);
        int plain = shears.energyPerShear();
        shears.upgrades().setItem(0, card(true));
        h.assertTrue(shears.energyPerShear() == (int) Math.ceil(plain * 1.5), "the shears cost 1.5x the FE a sheep, " + shears.energyPerShear() + " from " + plain);
        h.runAfterDelay(3, () -> {
            h.assertTrue(shears.getInterval() == 6, "and sweep every 6 ticks, got " + shears.getInterval());
            h.succeed();
        });
    }

    /** Two separators on the same Iron Wool: with a Speed card it's done in 30 ticks for 30,000 FE; without, 50 for 20,000. */
    static void speedUpgradeSeparator(GameTestHelper h) {
        MechanicalSeparatorBlockEntity plain = separator(h, new BlockPos(1, 1, 1));
        MechanicalSeparatorBlockEntity fast = separator(h, new BlockPos(4, 1, 1));
        for (var be : List.of(plain, fast)) {
            be.getInventory().setStack(SeparatorInventory.INPUT, ResourceWoolItem.create(IRON, 1));
            insertEnergy(be.getEnergy(), 100_000);
        }
        fast.upgrades().setItem(0, card(true));
        h.runAfterDelay(40, () -> {
            h.assertTrue(fast.getInventory().getStack(SeparatorInventory.PRIMARY).is(Items.RAW_IRON), "with Speed the wool is done by 40 ticks");
            h.assertTrue(fast.getEnergy().getEnergy() == 70_000, "for 30,000 FE, has " + fast.getEnergy().getEnergy());
            h.assertTrue(plain.getInventory().getStack(SeparatorInventory.PRIMARY).isEmpty(), "without, not yet");
        });
        h.runAfterDelay(60, () -> {
            h.assertTrue(plain.getInventory().getStack(SeparatorInventory.PRIMARY).is(Items.RAW_IRON) && plain.getEnergy().getEnergy() == 80_000,
                    "without: done by 60 for 20,000 FE, has " + plain.getEnergy().getEnergy());
            h.succeed();
        });
    }

    /** A Wool Packer with an Efficiency card presses a bale for 750 FE instead of 1,000, in 23 ticks instead of 20. */
    static void efficiencyUpgradePacker(GameTestHelper h) {
        var be = packer(h, new BlockPos(1, 1, 1), ResourceWoolItem.create(IRON, 9), true);
        be.upgrades().setItem(0, card(false));
        int start = be.getEnergyHandler().getAmountAsInt();
        h.runAfterDelay(21, () -> h.assertTrue(be.output().isEmpty(), "not done at 21 ticks (23 with the card)"));
        h.runAfterDelay(30, () -> {
            h.assertTrue(isBaleOf(be.output(), IRON, 1), "one bale by 30 ticks, got " + be.output());
            int used = start - be.getEnergyHandler().getAmountAsInt();
            h.assertTrue(used == 750, "for 750 FE, used " + used);
            h.succeed();
        });
    }

    /**
     * The window: two upgrade slots after the player's inventory. Shift-clicking a card puts one in a free slot (so
     * a stack of three leaves one once both are full); the chiller's block takes no cards, dirt goes in no upgrade slot; shift-
     * clicking a card out sends it back. Pipes and hoppers still see only the machine's own slots.
     */
    static void upgradeWindow(GameTestHelper h) {
        var furnace = cardMachine(h, new BlockPos(1, 1, 1), false, ItemStack.EMPTY);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.getInventory().setItem(0, new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.SPEED_UPGRADE.get(), 3));
        player.getInventory().setItem(1, new ItemStack(Items.DIRT, 8));
        var menu = (com.jax3.barelyfunctionalcontraptions.menu.MachineMenu) furnace.createMenu(0, player.getInventory(), player);
        h.assertTrue(menu.hasUpgradeSlots(), "the packer's window has upgrade slots");
        int cardsAt = -1, dirtAt = -1;
        for (var slot : menu.slots) {
            if (slot.container == player.getInventory() && slot.getContainerSlot() == 0) cardsAt = slot.index;
            if (slot.container == player.getInventory() && slot.getContainerSlot() == 1) dirtAt = slot.index;
        }
        menu.quickMoveStack(player, cardsAt);
        h.assertTrue(furnace.upgrades().getItem(0).getCount() == 1 && furnace.upgrades().getItem(1).isEmpty()
                && player.getInventory().getItem(0).getCount() == 2, "a shift-click puts one card in, got " + furnace.upgrades().getItem(0));
        menu.quickMoveStack(player, cardsAt);
        h.assertTrue(furnace.upgrades().getItem(1).getCount() == 1 && player.getInventory().getItem(0).getCount() == 1, "another fills the second slot");
        menu.quickMoveStack(player, cardsAt);
        h.assertTrue(countIn(player.getInventory(), com.jax3.barelyfunctionalcontraptions.registry.ModItems.SPEED_UPGRADE.get()) == 1
                && furnace.upgrades().cards().size() == 2, "with both full, the third stays with the player");
        menu.quickMoveStack(player, dirtAt);
        h.assertTrue(furnace.upgrades().cards().size() == 2 && furnace.upgrades().cards().stream().allMatch(c -> c.is(com.jax3.barelyfunctionalcontraptions.registry.ModItems.SPEED_UPGRADE.get())), "no dirt in the upgrade slots");
        var upgradeSlot = menu.slots.stream().filter(menu::isUpgradeSlot).findFirst().orElseThrow();
        menu.quickMoveStack(player, upgradeSlot.index);
        h.assertTrue(furnace.upgrades().cards().size() == 1, "shift-clicking a card takes it back out");
        h.assertFalse(upgradeSlot.mayPlace(new ItemStack(Items.DIRT)), "the slot refuses dirt");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades.accepts(furnace.getBlockState(), card(false)), "the packer takes Efficiency");
        h.assertFalse(com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades.accepts(ModBlocks.CHILLER.get().defaultBlockState(), card(true)), "the Snow Sheep Chiller takes no cards");
        h.assertTrue(furnace.getContainerSize() == 2, "pipes and hoppers still see 2 slots, not the upgrades");
        h.succeed();
    }

    /**
     * Capacity: four times the buffer and input rate with one card (ten with two); the separator holds 400,000 FE and
     * takes 4,000 a tick. Taking the card out loses what's over. Shears kept with energy over their usual buffer and the
     * card keep it all when placed again. Capacity goes in powered machines, not the chiller.
     */
    static void capacityUpgrade(GameTestHelper h) {
        var one = com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades.effectsOf(List.of(new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.CAPACITY_UPGRADE.get())));
        var two = com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades.effectsOf(List.of(new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.CAPACITY_UPGRADE.get()), new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.CAPACITY_UPGRADE.get())));
        h.assertTrue(Math.abs(one.capacity() - 4) < 1e-9 && Math.abs(two.capacity() - 10) < 1e-9 && one.time() == 1 && one.energy() == 1,
                "Capacity: x4, x10 with two (the second at half strength), nothing else: " + one + " " + two);
        MechanicalSeparatorBlockEntity sep = separator(h, new BlockPos(1, 1, 1));
        int baseCapacity = ModConfigs.getInt(ModConfigs.SERVER.energyCapacity), baseInput = ModConfigs.getInt(ModConfigs.SERVER.maxEnergyInput);
        sep.upgrades().setItem(0, new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.CAPACITY_UPGRADE.get()));
        var shears = shearsAt(h, new BlockPos(5, 1, 1), Direction.NORTH);
        shears.upgrades().setItem(0, new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.CAPACITY_UPGRADE.get()));
        h.assertFalse(com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades.accepts(ModBlocks.CHILLER.get().defaultBlockState(), new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.CAPACITY_UPGRADE.get())), "the chiller takes no Capacity card");
        h.runAfterDelay(2, () -> {
            h.assertTrue(sep.getEnergy().getCapacityAsInt() == baseCapacity * 4, "the separator holds four times as much, " + sep.getEnergy().getCapacityAsInt());
            h.assertTrue(insertEnergy(sep.getEnergy(), baseCapacity * 3) == baseCapacity * 3, "and fills past its usual buffer");
            try (Transaction tx = Transaction.openRoot()) {
                h.assertTrue(sep.getEnergy().insert(Integer.MAX_VALUE, tx) == baseInput * 4, "taking in four times as much a tick");
            }
            sep.upgrades().setItem(0, ItemStack.EMPTY);
        });
        h.runAfterDelay(4, () -> {
            h.assertTrue(sep.getEnergy().getEnergy() == baseCapacity, "without the card, what's over its usual buffer is lost: " + sep.getEnergy().getEnergy());
            int shearsBase = shears.getEnergy().getCapacityAsInt() / 4;
            shears.getEnergy().set(shearsBase * 3);
            var drops = net.minecraft.world.level.block.Block.getDrops(shears.getBlockState(), h.getLevel(), shears.getBlockPos(), shears);
            h.setBlock(new BlockPos(5, 1, 1), Blocks.AIR);
            var placed = shearsAt(h, new BlockPos(5, 1, 1), Direction.NORTH);
            placed.applyComponentsFromItemStack(drops.getFirst());
            h.assertTrue(placed.getEnergy().getEnergy() == shearsBase * 3, "picked up and placed again, the shears keep all their energy, have "
                    + placed.getEnergy().getEnergy() + " of " + shearsBase * 3);
            h.succeed();
        });
    }

    /**
     * Range: one block more on every side, two with two cards. The shears' 3x3 becomes 5x5 (still starting a block in
     * front) and shears a sheep 4 blocks out that plain shears can't reach; the altar reaches 7x7, the chiller 7x7. It
     * goes in those three, not the separator.
     */
    static void rangeUpgrade(GameTestHelper h) {
        var range = new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.RANGE_UPGRADE.get());
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades.effectsOf(List.of(range)).range() == 1 && com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades.effectsOf(List.of(range, range.copy())).range() == 2,
                "one block a card");
        h.assertFalse(com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades.accepts(ModBlocks.MECHANICAL_SEPARATOR.get().defaultBlockState(), range), "the separator takes no Range card");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades.accepts(ModBlocks.CHILLER.get().defaultBlockState(), range), "the chiller does");
        var plain = shearsAt(h, new BlockPos(1, 1, 1), Direction.SOUTH);
        var far = shearsAt(h, new BlockPos(6, 1, 1), Direction.SOUTH);
        far.upgrades().setItem(0, range.copy());
        for (var s : List.of(plain, far)) insertEnergy(s.getEnergy(), 50_000);
        h.assertTrue(plain.displayedArea().getXsize() == 3 && far.displayedArea().getXsize() == 5 && far.displayedArea().getZsize() == 5,
                "the shears' area grows from 3x3 to 5x5: " + far.displayedArea());
        h.assertTrue(far.displayedArea().minZ == h.absolutePos(new BlockPos(6, 1, 2)).getZ(), "still starting a block in front");
        Sheep nearPlain = sheepAt(h, new BlockPos(1, 1, 5), null);
        Sheep nearFar = sheepAt(h, new BlockPos(6, 1, 5), null);
        h.setBlock(new BlockPos(3, 1, 7), ModBlocks.INFUSION_ALTAR.get());
        var altar = h.getBlockEntity(new BlockPos(3, 1, 7), com.jax3.barelyfunctionalcontraptions.blockentity.InfusionAltarBlockEntity.class);
        altar.upgrades().setItem(0, range.copy());
        h.assertTrue(altar.displayedArea().getXsize() == 7 && altar.displayedArea().getZsize() == 7, "the altar reaches 7x7: " + altar.displayedArea());
        h.setBlock(new BlockPos(8, 1, 7), ModBlocks.CHILLER.get());
        var chiller = h.getBlockEntity(new BlockPos(8, 1, 7), com.jax3.barelyfunctionalcontraptions.blockentity.ChillerBlockEntity.class);
        int plainSize = (int) chiller.displayedArea().getXsize();
        chiller.upgrades().setItem(0, range.copy());
        h.assertTrue(chiller.displayedArea().getXsize() == plainSize + 2, "the chiller's area grows by a block each way: " + chiller.displayedArea());
        h.succeedWhen(() -> {
            h.assertTrue(nearFar.isSheared(), "the shears with a Range card reach the sheep 4 blocks out");
            h.assertFalse(nearPlain.isSheared(), "plain shears don't");
        });
    }

    /**
     * Yield: +1 of the main output and of the string with one card (+1.5 on average with two: one, and a 50% chance of
     * another). A separator with one turns an Iron Wool into 3-5 Raw Iron and 3 String; with its outputs nearly full it
     * waits instead of overfilling. Only the separator takes it.
     */
    static void yieldUpgrade(GameTestHelper h) {
        var card = new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.YIELD_UPGRADE.get());
        var one = com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades.effectsOf(List.of(card));
        var two = com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades.effectsOf(List.of(card, card.copy()));
        h.assertTrue(one.yield() == 1 && one.maxExtra() == 1 && Math.abs(two.yield() - 1.5) < 1e-9 && two.maxExtra() == 2, "+1, and +1.5 with two: " + one + " " + two);
        h.assertTrue(one.time() == 1 && one.energy() == 1, "it changes nothing else");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades.accepts(ModBlocks.MECHANICAL_SEPARATOR.get().defaultBlockState(), card), "the separator takes it");
        h.assertFalse(com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades.accepts(ModBlocks.WOOL_PACKER.get().defaultBlockState(), card), "the packer doesn't");
        MechanicalSeparatorBlockEntity sep = separator(h, new BlockPos(1, 1, 1));
        sep.getInventory().setStack(SeparatorInventory.INPUT, ResourceWoolItem.create(IRON, 1));
        insertEnergy(sep.getEnergy(), 100_000);
        sep.upgrades().setItem(0, card.copy());
        // One with room for a plain job's outputs but not the extra: it waits.
        MechanicalSeparatorBlockEntity full = separator(h, new BlockPos(4, 1, 1));
        full.getInventory().setStack(SeparatorInventory.INPUT, ResourceWoolItem.create(IRON, 1));
        full.getInventory().setStack(SeparatorInventory.PRIMARY, new ItemStack(Items.RAW_IRON, 60));
        insertEnergy(full.getEnergy(), 100_000);
        full.upgrades().setItem(0, card.copy());
        h.runAfterDelay(70, () -> {
            ItemStack iron = sep.getInventory().getStack(SeparatorInventory.PRIMARY), string = sep.getInventory().getStack(SeparatorInventory.SECONDARY);
            h.assertTrue(iron.is(Items.RAW_IRON) && iron.getCount() >= 3 && iron.getCount() <= 5, "3-5 Raw Iron with the card, got " + iron);
            h.assertTrue(string.is(Items.STRING) && string.getCount() == 3, "and 3 String, got " + string);
            h.assertTrue(full.getStatus() == MachineStatus.OUTPUT_FULL && full.getInventory().getStack(SeparatorInventory.PRIMARY).getCount() == 60,
                    "with room for 4 but not 5 more, it waits: " + full.getStatus());
            h.succeed();
        });
    }

    /**
     * Muffler: silences a machine (its own sounds, on each player's client): the separator, packer, altar and
     * chiller take it, the shears (whose only sound is the sheep's) don't. The server tells clients it's in.
     */
    static void mufflerUpgrade(GameTestHelper h) {
        var card = new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.MUFFLER_UPGRADE.get());
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades.effectsOf(List.of(card)).muffled() && !com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades.effectsOf(List.of()).muffled(), "it mutes");
        for (var block : List.of(ModBlocks.MECHANICAL_SEPARATOR.get(), ModBlocks.WOOL_PACKER.get(),
                ModBlocks.INFUSION_ALTAR.get(), ModBlocks.CHILLER.get())) {
            h.assertTrue(com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades.accepts(block.defaultBlockState(), card), block + " takes a Muffler");
        }
        h.assertFalse(com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades.accepts(ModBlocks.AUTOMATIC_SHEARS.get().defaultBlockState(), card), "the shears don't");
        MechanicalSeparatorBlockEntity sep = separator(h, new BlockPos(1, 1, 1));
        h.assertFalse(sep.muffled(), "not muffled at first");
        h.assertFalse(sep.getUpdateTag(h.getLevel().registryAccess()).getBooleanOr("upgrade_muffled", true), "and clients are told so");
        sep.upgrades().setItem(0, card.copy());
        h.assertTrue(sep.muffled() && sep.getUpdateTag(h.getLevel().registryAccess()).getBooleanOr("upgrade_muffled", false),
                "with the card, muffled, and clients are told");
        h.succeed();
    }

    /** A Wool Packer broken with cards in drops itself with them on its item; placed again, it has them back. */
    static void upgradesKept(GameTestHelper h) {
        BlockPos pos = new BlockPos(1, 1, 1);
        var furnace = cardMachine(h, pos, false, ItemStack.EMPTY);
        furnace.upgrades().setItem(0, card(true));
        furnace.upgrades().setItem(1, card(false));
        var drops = net.minecraft.world.level.block.Block.getDrops(furnace.getBlockState(), h.getLevel(), h.absolutePos(pos), furnace);
        h.assertTrue(drops.size() == 1 && drops.getFirst().is(ModItems.WOOL_PACKER.get()), "it drops itself, got " + drops);
        var kept = drops.getFirst().get(com.jax3.barelyfunctionalcontraptions.registry.ModDataComponents.MACHINE_UPGRADES.get());
        h.assertTrue(kept != null && kept.nonEmptyItemCopyStream().count() == 2, "with both cards on it, got " + kept);
        h.setBlock(pos, Blocks.AIR);
        var placed = cardMachine(h, pos, false, ItemStack.EMPTY);
        placed.applyComponentsFromItemStack(drops.getFirst());
        h.assertTrue(placed.upgrades().getItem(0).is(com.jax3.barelyfunctionalcontraptions.registry.ModItems.SPEED_UPGRADE.get()) && placed.upgrades().getItem(1).is(com.jax3.barelyfunctionalcontraptions.registry.ModItems.EFFICIENCY_UPGRADE.get()),
                "placed again, it has them back: " + placed.upgrades().cards());
        // Saved and loaded with the world.
        var saved = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, h.getLevel().registryAccess());
        placed.saveWithoutMetadata(saved);
        h.assertTrue(saved.buildResult().toString().contains("speed_upgrade"), "and saved with it");
        h.succeed();
    }

    /** A Range card widens the Grass Seeder's ground a block each side; a Speed card makes the Fleece Trawler haul sooner. */
    static void seederAndTrawlerCards(GameTestHelper h) {
        h.setBlock(new BlockPos(1, 2, 1), ModBlocks.GRASS_SEEDER.get());
        var seeder = h.getBlockEntity(new BlockPos(1, 2, 1), com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity.class);
        int reach = seeder.reach();
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades.accepts(seeder.getBlockState(), new ItemStack(ModItems.RANGE_UPGRADE.get())),
                "the Grass Seeder takes a Range card");
        seeder.upgrades().setItem(0, new ItemStack(ModItems.RANGE_UPGRADE.get()));
        h.assertTrue(seeder.reach() == reach + 1, "a Range card widens its ground: " + reach + " -> " + seeder.reach());
        h.setBlock(new BlockPos(4, 2, 4), ModBlocks.FLEECE_TRAWLER.get());
        var trawler = h.getBlockEntity(new BlockPos(4, 2, 4), com.jax3.barelyfunctionalcontraptions.blockentity.FleeceTrawlerBlockEntity.class);
        int haul = trawler.haulTicks();
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.upgrade.MachineUpgrades.accepts(trawler.getBlockState(), new ItemStack(ModItems.SPEED_UPGRADE.get())),
                "the Fleece Trawler takes a Speed card");
        trawler.upgrades().setItem(0, new ItemStack(ModItems.SPEED_UPGRADE.get()));
        h.assertTrue(trawler.haulTicks() < haul, "a Speed card hauls sooner: " + haul + " -> " + trawler.haulTicks());
        h.succeed();
    }

    /**
     * Every machine that takes a card (read from the cards' tags) keeps its cards on its item when broken, and each
     * card's "Goes in" line names exactly the machines its tag lists: the trawler is on the Speed and Range cards', not the Efficiency card's.
     */
    static void everyCardMachineKeepsItsCards(GameTestHelper h) {
        var machines = new java.util.LinkedHashSet<net.minecraft.world.level.block.Block>();
        for (var type : com.jax3.barelyfunctionalcontraptions.upgrade.UpgradeType.values()) machines.addAll(type.machineBlocks());
        h.assertTrue(machines.size() >= 8, "the tags list the card machines, got " + machines);
        BlockPos pos = new BlockPos(2, 2, 2);
        for (var block : machines) {
            h.setBlock(pos, block);
            var be = h.getLevel().getBlockEntity(h.absolutePos(pos));
            h.assertTrue(be instanceof com.jax3.barelyfunctionalcontraptions.upgrade.Upgradeable, block + " has upgrade slots");
            var type = com.jax3.barelyfunctionalcontraptions.upgrade.UpgradeType.takenBy(block).getFirst();
            var card = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions.id(type.id() + "_upgrade"));
            ((com.jax3.barelyfunctionalcontraptions.upgrade.Upgradeable) be).upgrades().setItem(0, new ItemStack(card));
            var drops = net.minecraft.world.level.block.Block.getDrops(be.getBlockState(), h.getLevel(), h.absolutePos(pos), be);
            var kept = drops.stream().map(d -> d.get(com.jax3.barelyfunctionalcontraptions.registry.ModDataComponents.MACHINE_UPGRADES.get()))
                    .filter(java.util.Objects::nonNull).findFirst();
            h.assertTrue(kept.isPresent() && kept.get().nonEmptyItemCopyStream().anyMatch(c -> c.is(card)), block + " keeps its " + type.id() + " card when broken, got " + drops);
            h.setBlock(pos, Blocks.AIR);
        }
        String speed = com.jax3.barelyfunctionalcontraptions.upgrade.UpgradeType.SPEED.goesIn().getString();
        String range = com.jax3.barelyfunctionalcontraptions.upgrade.UpgradeType.RANGE.goesIn().getString();
        String efficiency = com.jax3.barelyfunctionalcontraptions.upgrade.UpgradeType.EFFICIENCY.goesIn().getString();
        String trawler = ModBlocks.FLEECE_TRAWLER.get().getName().getString();
        h.assertTrue(speed.contains(trawler) && range.contains(trawler) && !efficiency.contains(trawler),
                "Speed and Range list the trawler, Efficiency (no power) doesn't: " + speed + " / " + range + " / " + efficiency);
        h.assertFalse(speed.contains("Furnace") || range.contains("Furnace"), "no machines that are gone");
        h.succeed();
    }
}
