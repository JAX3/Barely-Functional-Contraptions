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

/** GameTests: Infusion, shearing, breeding, stats, wool and definitions. Registered in {@link ModGameTests}. */
final class SheepGameTests {
    private SheepGameTests() {}

    /**
     * Breeding two Iron sheep gives an Iron lamb with a full set of shearings (the parents had used one each), one
     * Iron parent and a plain one also give an Iron lamb, and two plain sheep give a plain lamb.
     */
    static void breedingKeepsInfusion(GameTestHelper h) {
        Sheep lamb = breed(h, sheepAt(h, new BlockPos(1, 1, 1), IRON), sheepAt(h, new BlockPos(1, 1, 2), IRON));
        // A full set for this lamb: the resource's uses, raised by the Endurance it was born with.
        int full = SheepInfusionEvents.infusionUses(lamb, SheepResourceRegistry.server().byId(IRON).orElseThrow());
        SheepInfusion infusion = SheepInfusionEvents.getInfusion(lamb);
        h.assertTrue(infusion.resource().map(IRON::equals).orElse(false), "two Iron parents make an Iron lamb, got " + infusion);
        h.assertTrue(infusion.usesRemaining() == full, "the lamb gets a full " + full + " shearings, got " + infusion.usesRemaining());
        Sheep one = breed(h, sheepAt(h, new BlockPos(4, 1, 1), IRON), sheepAt(h, new BlockPos(4, 1, 2), null));
        h.assertTrue(SheepInfusionEvents.getInfusion(one).resource().map(IRON::equals).orElse(false), "one Iron parent is enough by default");
        Sheep plain = breed(h, sheepAt(h, new BlockPos(1, 1, 4), null), sheepAt(h, new BlockPos(1, 1, 5), null));
        h.assertFalse(SheepInfusionEvents.getInfusion(plain).isInfused(), "two plain sheep make a plain lamb");
        h.succeed();
    }

    /**
     * Iron and Gold parents pass on either one at random (both turn up over 40 lambs). With breedingNeedsBothParents
     * one infused parent isn't enough; with breedingKeepsInfusion off nothing is passed on.
     */
    static void breedingRules(GameTestHelper h) {
        Identifier gold = BarelyFunctionalContraptions.id("gold");
        Sheep iron = sheepAt(h, new BlockPos(1, 1, 1), IRON), golden = sheepAt(h, new BlockPos(1, 1, 2), gold), plain = sheepAt(h, new BlockPos(1, 1, 3), null);
        var random = net.minecraft.util.RandomSource.create(42);
        java.util.Set<Identifier> seen = new java.util.HashSet<>();
        for (int i = 0; i < 40; i++) {
            SheepInfusionEvents.inheritedResource(iron, golden, random).ifPresent(r -> seen.add(r.id()));
        }
        h.assertTrue(seen.equals(java.util.Set.of(IRON, gold)), "mixed parents pass on either resource, saw " + seen);
        boolean oldBoth = ModConfigs.SERVER.breedingNeedsBothParents.get(), oldKeep = ModConfigs.SERVER.breedingKeepsInfusion.get();
        try {
            ModConfigs.SERVER.breedingNeedsBothParents.set(true);
            h.assertTrue(SheepInfusionEvents.inheritedResource(iron, plain, random).isEmpty(), "needs both parents: one isn't enough");
            h.assertTrue(SheepInfusionEvents.inheritedResource(iron, golden, random).isPresent(), "needs both parents: two are");
            ModConfigs.SERVER.breedingNeedsBothParents.set(false);
            ModConfigs.SERVER.breedingKeepsInfusion.set(false);
            h.assertTrue(SheepInfusionEvents.inheritedResource(iron, iron, random).isEmpty(), "turned off, nothing is passed on");
        } finally {
            ModConfigs.SERVER.breedingNeedsBothParents.set(oldBoth);
            ModConfigs.SERVER.breedingKeepsInfusion.set(oldKeep);
        }
        h.succeed();
    }

    /**
     * Lambs average their parents' stats with a chance of one more: wild sheep give 1s, or 2s when the chance comes
     * up; 4 and 7 average to 5 or 6; nothing passes the cap; the stats are saved on the lamb from real breeding.
     */
    static void sheepStatsBred(GameTestHelper h) {
        var random = net.minecraft.util.RandomSource.create(7);
        com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepStats wild = com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepStats.WILD;
        var mid = new com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepStats(4, 4, 4);
        var high = new com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepStats(7, 7, 7);
        var top = new com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepStats(10, 10, 10);
        withStatChances(0, 0, () -> {
            var child = com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepStats.bred(wild, wild, random);
            h.assertTrue(child.equals(wild), "two wild sheep with no luck make a wild lamb, got " + child);
            for (int i = 0; i < 20; i++) {
                var c = com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepStats.bred(mid, high, random);
                h.assertTrue(c.yield() >= 5 && c.yield() <= 6, "4 and 7 average to 5 or 6, got " + c);
            }
        });
        withStatChances(1, 0, () -> {
            h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepStats.bred(wild, wild, random).equals(new com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepStats(2, 2, 2)),
                    "with the chance always coming up, wild parents give 2s");
            h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepStats.bred(top, top, random).equals(top), "never past the cap of 10");
            // Real breeding: two 7s make 8s, saved on the lamb.
            Sheep a = sheepAt(h, new BlockPos(1, 1, 1), null), b = sheepAt(h, new BlockPos(1, 1, 2), null);
            SheepInfusionEvents.setStats(a, high);
            SheepInfusionEvents.setStats(b, high);
            Sheep lamb = breed(h, a, b);
            var stats = SheepInfusionEvents.getStats(lamb);
            h.assertTrue(stats.equals(new com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepStats(8, 8, 8)), "two 7s bred make an 8 lamb, got " + stats);
            h.assertTrue(SheepInfusionEvents.describe(lamb).getString().contains("Yield 8"), "inspecting it shows its stats: " + SheepInfusionEvents.describe(lamb).getString());
        });
        withStatChances(0, 1, () -> h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepStats.bred(wild, wild, random).equals(wild), "never below 1"));
        h.succeed();
    }

    /**
     * Yield 10 shears 2.35 times the wool (infused and plain); Endurance 10 makes an infusion last 1.9 times as long;
     * Growth 10 regrows wool 9% of seconds and Growth 1 never on its own.
     */
    static void sheepStatsEffects(GameTestHelper h) {
        var best = new com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepStats(10, 10, 10);
        // Yield on Iron Wool (1 a shearing): 2.35, so 2 or 3.
        Sheep iron = sheepAt(h, new BlockPos(1, 1, 1), IRON);
        SheepInfusionEvents.setStats(iron, best);
        int ironWool = count(shear(h, iron), st -> IRON.equals(ResourceWoolItem.getResourceId(st)));
        h.assertTrue(ironWool == 2 || ironWool == 3, "Yield 10 shears 2-3 Iron Wool, got " + ironWool);
        // Yield on plain wool: vanilla's 1-3 becomes at least 2.
        Sheep plain = sheepAt(h, new BlockPos(3, 1, 1), null);
        SheepInfusionEvents.setStats(plain, best);
        int white = count(shear(h, plain), st -> st.is(Vanilla.wool(DyeColor.WHITE)));
        h.assertTrue(white >= 2 && white <= 8, "Yield 10 shears more plain wool, got " + white);
        // Endurance: feeding Iron to an Endurance-10 sheep.
        Sheep tough = sheepAt(h, new BlockPos(5, 1, 1), null);
        SheepInfusionEvents.setStats(tough, best);
        feed(playerHolding(h, new ItemStack(Items.IRON_INGOT)), tough);
        int base = SheepResourceRegistry.server().byId(IRON).orElseThrow().effectiveInfusionUses();
        int uses = SheepInfusionEvents.getInfusion(tough).usesRemaining();
        h.assertTrue(uses == Math.round(base * 1.9), "Endurance 10 makes " + base + " shearings last " + Math.round(base * 1.9) + ", got " + uses);
        // Growth.
        h.assertTrue(Math.abs(best.regrowChancePerSecond() - 0.09) < 1e-9, "Growth 10: 9% a second, got " + best.regrowChancePerSecond());
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepStats.WILD.regrowChancePerSecond() == 0, "Growth 1 never regrows on its own");
        Sheep shorn = sheepAt(h, new BlockPos(1, 1, 4), null);
        shorn.setSheared(true);
        h.runAfterDelay(100, () -> {
            h.assertTrue(shorn.isSheared(), "a wild sheep with no grass stays sheared");
            // With the chance at 100%, a Growth-2 sheep regrows within a second.
            double old = ModConfigs.SERVER.statsGrowthPerPoint.get();
            ModConfigs.SERVER.statsGrowthPerPoint.set(1.0);
            SheepInfusionEvents.setStats(shorn, new com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepStats(1, 2, 1));
            h.runAfterDelay(25, () -> {
                ModConfigs.SERVER.statsGrowthPerPoint.set(old);
                h.assertFalse(shorn.isSheared(), "Growth regrows the wool without grass");
                h.succeed();
            });
        });
    }

    /**
     * Settings carried over from the four config files of 1.5.31 and earlier: a sheep file from before the second
     * speed-up moves settings still at its old defaults to the new ones and keeps one the player changed; a Mycelial
     * file's settings move to their new sections; and real old files beside the new one are read, applied to the live
     * config and renamed so it happens once.
     */
    static void configMigration(GameTestHelper h) {
        var sheep = com.jax3.barelyfunctionalcontraptions.config.ConfigMigration.carryOver(java.util.Map.of(
                "revision.timingRevision", 1, "separator.processingSpeedMultiplier", 1.35, "wool_packer.ticksPerBale", 30,
                "automatic_shears.shearInterval", 12, "crate.stacks", 40), true);
        h.assertTrue(Double.valueOf(2.0).equals(sheep.get("separator.processingSpeedMultiplier")) && Double.valueOf(20).equals(sheep.get("wool_packer.ticksPerBale")),
                "old defaults move to the new ones, got " + sheep);
        h.assertTrue(Integer.valueOf(12).equals(sheep.get("automatic_shears.shearInterval")) && Integer.valueOf(40).equals(sheep.get("crate.stacks")),
                "changed settings are kept, got " + sheep);
        h.assertFalse(sheep.containsKey("revision.timingRevision"), "the bookkeeping setting is dropped");
        var both = com.jax3.barelyfunctionalcontraptions.config.ConfigMigration.carryOver(java.util.Map.of(
                "separator.processingSpeedMultiplier", 1.0, "automatic_shears.shearInterval", 20), true);
        h.assertTrue(Double.valueOf(2.0).equals(both.get("separator.processingSpeedMultiplier")) && Double.valueOf(10).equals(both.get("automatic_shears.shearInterval")),
                "a file from before both speed-ups gets both, got " + both);
        var mycelial = com.jax3.barelyfunctionalcontraptions.config.ConfigMigration.carryOver(java.util.Map.of(
                "energy.baseGeneration", 300.0, "compatibility.firePlaceEvents", false, "performance.guiSyncInterval", 7), false);
        h.assertTrue(Double.valueOf(300.0).equals(mycelial.get("mycelial_generator.baseGeneration"))
                        && Boolean.FALSE.equals(mycelial.get("mycelium.firePlaceEvents")) && mycelial.size() == 2,
                "Mycelial settings move and dropped ones go, got " + mycelial);

        var c = ModConfigs.SERVER;
        java.nio.file.Path dir = null;
        try {
            dir = java.nio.file.Files.createTempDirectory("bfc-config-migration");
            java.nio.file.Files.writeString(dir.resolve(BarelyFunctionalContraptions.MOD_ID + "-sheep-synced.toml"),
                    "[revision]\ntimingRevision = 2\n[crate]\nstacks = 48\nburstChance = 0.5\n[separator]\njamChance = 2.0\n");
            java.nio.file.Files.writeString(dir.resolve(BarelyFunctionalContraptions.MOD_ID + "-mycelial-synced.toml"),
                    "[energy]\nbaseGeneration = 250.0\n[wrench]\ndismantle_blocks = false\n");
            int carried = com.jax3.barelyfunctionalcontraptions.config.ConfigMigration.carryOverFrom(dir, true);
            h.assertTrue(carried == 3, "three settings carried over (an out-of-range one and a fixed one are not), got " + carried);
            h.assertTrue(c.crateStacks.get() == 48 && c.mycelialBaseGeneration.get() == 250.0 && !c.wrenchDismantle.get(),
                    "the live config holds the old values");
            h.assertTrue(c.separatorJamChance.get() == 0.1, "an out-of-range old value is left at the default");
            h.assertTrue(java.nio.file.Files.exists(dir.resolve(BarelyFunctionalContraptions.MOD_ID + "-sheep-synced.toml.migrated"))
                            && !java.nio.file.Files.exists(dir.resolve(BarelyFunctionalContraptions.MOD_ID + "-sheep-synced.toml")),
                    "the old files are renamed so it happens once");
            h.assertTrue(com.jax3.barelyfunctionalcontraptions.config.ConfigMigration.carryOverFrom(dir, true) == -1, "and a second run finds nothing");
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        } finally {
            c.crateStacks.set(32);
            c.mycelialBaseGeneration.set(200.0);
            c.wrenchDismantle.set(true);
            c.separatorJamChance.set(0.1);
            if (dir != null) {
                try (var files = java.nio.file.Files.list(dir)) {
                    for (var f : files.toList()) java.nio.file.Files.deleteIfExists(f);
                    java.nio.file.Files.deleteIfExists(dir);
                } catch (java.io.IOException ignored) {
                }
            }
        }
        h.succeed();
    }

    /**
     * Blue Steel from an Iron Ingot and any wool, nine into a block and back; and no crafting recipe of the mod's
     * takes an Iron Ingot or a Block of Iron any more (but Blue Steel's own).
     */
    static void blueSteel(GameTestHelper h) {
        var steel = com.jax3.barelyfunctionalcontraptions.registry.ModItems.BLUE_STEEL.get();
        var block = com.jax3.barelyfunctionalcontraptions.registry.ModItems.BLUE_STEEL_BLOCK.get();
        ItemStack made = craft(h, 2, 1, List.of(new ItemStack(Items.IRON_INGOT), new ItemStack(com.jax3.barelyfunctionalcontraptions.compat.Vanilla.wool(net.minecraft.world.item.DyeColor.LIME))));
        h.assertTrue(made.is(steel) && made.getCount() == 1, "an Iron Ingot and lime wool make Blue Steel: " + made);
        List<ItemStack> nine = new java.util.ArrayList<>();
        for (int i = 0; i < 9; i++) nine.add(new ItemStack(steel));
        ItemStack packed = craft(h, 3, 3, nine);
        h.assertTrue(packed.is(block), "nine make a block: " + packed);
        ItemStack back = craft(h, 1, 1, List.of(new ItemStack(block)));
        h.assertTrue(back.is(steel) && back.getCount() == 9, "and the block gives nine back: " + back);
        int checked = 0;
        for (var holder : h.getLevel().getServer().getRecipeManager().getRecipes()) {
            if (!holder.id().identifier().getNamespace().equals(BarelyFunctionalContraptions.MOD_ID) || holder.id().identifier().getPath().startsWith("blue_steel")) continue;
            if (!(holder.value() instanceof net.minecraft.world.item.crafting.CraftingRecipe crafting)) continue;
            for (var ingredient : crafting.placementInfo().ingredients()) {
                h.assertFalse(ingredient.test(new ItemStack(Items.IRON_INGOT)) || ingredient.test(new ItemStack(Items.IRON_BLOCK)),
                        holder.id().identifier() + " still takes iron");
            }
            checked++;
        }
        h.assertTrue(checked >= 20, "checked the mod's crafting recipes: " + checked);
        h.succeed();
    }

    /**
     * Recipes that took a Copper Ingot take Copper Wool now (a Copper Wool Bale for the mid- and late-game machines),
     * and the Copper Ingot no longer does; the Functional Machine Block keeps its Copper Ingots, so a new world can
     * still build the Infusion Altar that makes its first Copper sheep.
     */
    static void copperWoolRecipes(GameTestHelper h) {
        ItemStack wool = com.jax3.barelyfunctionalcontraptions.sheep.items.ResourceWoolItem.create(BarelyFunctionalContraptions.id("copper"), 1);
        ItemStack ironWool = com.jax3.barelyfunctionalcontraptions.sheep.items.ResourceWoolItem.create(BarelyFunctionalContraptions.id("iron"), 1);
        ItemStack bale = com.jax3.barelyfunctionalcontraptions.sheep.items.WoolBaleItem.create(BarelyFunctionalContraptions.id("copper"), 1);
        ItemStack ingot = new ItemStack(Items.COPPER_INGOT), glass = new ItemStack(Items.GLASS), hopper = new ItemStack(Items.HOPPER);
        ItemStack steel = new ItemStack(ModItems.BLUE_STEEL.get()), redstone = new ItemStack(Items.REDSTONE);
        java.util.function.Function<ItemStack, List<ItemStack>> pipe = c -> List.of(c, c, c, glass, hopper, glass, c, c, c);
        ItemStack pipes = craft(h, 3, 3, pipe.apply(wool));
        h.assertTrue(pipes.is(ModItems.ITEM_PIPE.get()) && pipes.getCount() == 8, "Copper Wool makes 8 Item Pipes, got " + pipes);
        h.assertTrue(craft(h, 3, 3, pipe.apply(ingot)).isEmpty(), "a Copper Ingot no longer makes them");
        h.assertTrue(craft(h, 3, 3, pipe.apply(ironWool)).isEmpty(), "nor does Iron Wool");
        ItemStack machine = new ItemStack(ModItems.FUNCTIONAL_MACHINE_BLOCK.get());
        java.util.function.Function<ItemStack, List<ItemStack>> zpm = c -> List.of(steel, new ItemStack(Items.BEACON), steel,
                new ItemStack(Items.AMETHYST_SHARD), machine, new ItemStack(Items.AMETHYST_SHARD), c, new ItemStack(Items.REDSTONE_BLOCK), c);
        h.assertTrue(craft(h, 3, 3, zpm.apply(bale)).is(ModItems.ZERO_POINT_ENERGY_MODULE.get()), "a late-game machine takes Copper Wool Bales");
        h.assertTrue(craft(h, 3, 3, zpm.apply(wool)).isEmpty(), "single Copper Wool won't do for it");
        h.assertTrue(craft(h, 3, 3, List.of(steel, ingot, steel, ingot, redstone, ingot, steel, ingot, steel)).is(ModItems.FUNCTIONAL_MACHINE_BLOCK.get()),
                "the Functional Machine Block still takes Copper Ingots");
        h.succeed();
    }

    /** {@code /bfc list} prints a header and one line per loaded sheep. */
    static void listCommand(GameTestHelper h) {
        var server = h.getLevel().getServer();
        List<String> lines = new java.util.ArrayList<>();
        net.minecraft.commands.CommandSource collector = new net.minecraft.commands.CommandSource() {
            @Override public void sendSystemMessage(net.minecraft.network.chat.Component message) { lines.add(message.getString()); }
            @Override public boolean acceptsSuccess() { return true; }
            @Override public boolean acceptsFailure() { return true; }
            @Override public boolean shouldInformAdmins() { return false; }
        };
        var source = server.createCommandSourceStack().withSource(collector);
        server.getCommands().performPrefixedCommand(source, "bfc list");
        BarelyFunctionalContraptions.LOGGER.info("[list test] {}", lines);
        int loaded = SheepResourceRegistry.server().all().size();
        h.assertTrue(lines.size() == loaded + 1, "a header and " + loaded + " sheep, got " + lines);
        h.succeed();
    }

    static void definitionsLoaded(GameTestHelper h) {
        SheepResourceRegistry reg = SheepResourceRegistry.server();
        for (String name : List.of("iron", "gold", "copper", "diamond", "emerald", "redstone", "lapis", "coal", "netherite", "stone", "wood", "quartz")) {
            h.assertTrue(reg.byId(BarelyFunctionalContraptions.id(name)).isPresent(), "missing built-in resource " + name);
        }
        h.assertTrue(reg.byFeedingItem(new ItemStack(Items.IRON_INGOT)).map(SheepResource::id).orElse(null) != null
                && reg.byFeedingItem(new ItemStack(Items.IRON_INGOT)).get().id().equals(IRON), "iron ingot should map to iron");
        h.assertTrue(reg.byFeedingItem(new ItemStack(Items.IRON_BLOCK)).isEmpty(), "iron block is no longer a feeding item (ingots are)");
        Separation iron = reg.byId(IRON).get().separation();
        h.assertTrue(iron.primary().create().is(Items.RAW_IRON) && iron.primaryRange().equals(new com.jax3.barelyfunctionalcontraptions.sheep.resource.CountRange(2, 4)),
                "iron separates to 2-4 raw iron, got " + iron.primaryRange());
        h.assertTrue(iron.secondary().isPresent() && iron.secondary().get().create().is(Items.STRING) && iron.secondary().get().count() == 2, "iron gives 2 string");
        h.assertTrue(iron.effectiveEnergy() == 20000 && iron.effectiveTicks() == 50, "iron costs 20,000 FE over 50 ticks (100 at the x2 speed), got " + iron.effectiveEnergy() + "/" + iron.effectiveTicks());
        h.succeed();
    }

    static void feedIronBlock(GameTestHelper h) {
        Sheep sheep = sheep(h);
        Player player = playerHolding(h, new ItemStack(Items.IRON_INGOT, 3));
        feed(player, sheep);
        SheepInfusion infusion = SheepInfusionEvents.getInfusion(sheep);
        h.assertTrue(infusion.resource().map(IRON::equals).orElse(false), "sheep should be infused with iron, was " + infusion);
        h.assertTrue(infusion.usesRemaining() == 100, "infusions last 100 shearings by default (infusionUsesOverride), was " + infusion.usesRemaining());
        h.assertTrue(player.getMainHandItem().getCount() == 2, "one iron ingot should be consumed");
        h.assertTrue(sheep.getColor() == DyeColor.WHITE, "dye colour must be preserved");
        // Feeding again at full uses is refused and does not consume.
        feed(player, sheep);
        h.assertTrue(player.getMainHandItem().getCount() == 2, "a fully infused sheep must not consume more items");
        h.succeed();
    }

    static void unrecognisedItemIgnored(GameTestHelper h) {
        Sheep sheep = sheep(h);
        Player player = playerHolding(h, new ItemStack(Items.DIRT, 5));
        feed(player, sheep);
        h.assertFalse(SheepInfusionEvents.getInfusion(sheep).isInfused(), "dirt must not infuse");
        h.assertTrue(player.getMainHandItem().getCount() == 5, "dirt must not be consumed");
        h.succeed();
    }

    static void killInfused(GameTestHelper h) {
        java.util.function.Predicate<ItemStack> ironWool = st -> IRON.equals(ResourceWoolItem.getResourceId(st));
        // Infused with its wool: shearing's 1 Iron Wool + 1, plus one separator roll of Raw Iron (2-4), no white wool.
        Sheep infused = sheep(h);
        feed(playerHolding(h, new ItemStack(Items.IRON_INGOT)), infused);
        List<ItemStack> drops = killDrops(h, infused);
        h.assertTrue(count(drops, ironWool) == 2, "killed iron sheep drops 2 iron wool (1 more than shearing): " + drops);
        int raw = count(drops, st -> st.is(Items.RAW_IRON));
        h.assertTrue(raw >= 2 && raw <= 4, "killed iron sheep drops 2-4 raw iron: " + drops);
        h.assertTrue(count(drops, st -> st.is(Vanilla.wool(DyeColor.WHITE))) == 0, "no plain wool from an infused sheep: " + drops);
        h.assertTrue(count(drops, st -> st.is(Items.MUTTON) || st.is(Items.COOKED_MUTTON)) > 0, "mutton still drops: " + drops);
        h.assertFalse(SheepInfusionEvents.getInfusion(infused).isInfused(), "the infusion is used up by the kill");

        // Already sheared: nothing extra, so shearing and then killing does not pay twice.
        Sheep sheared = sheep(h);
        feed(playerHolding(h, new ItemStack(Items.IRON_INGOT)), sheared);
        shear(h, sheared);
        List<ItemStack> shearedDrops = killDrops(h, sheared);
        h.assertTrue(count(shearedDrops, ironWool) == 0 && count(shearedDrops, st -> st.is(Items.RAW_IRON)) == 0,
                "a sheared infused sheep drops only its normal loot: " + shearedDrops);

        // A plain sheep keeps its vanilla wool.
        List<ItemStack> plain = killDrops(h, sheep(h));
        h.assertTrue(count(plain, st -> st.is(Vanilla.wool(DyeColor.WHITE))) == 1 && count(plain, ironWool) == 0, "plain sheep drops white wool: " + plain);
        h.succeed();
    }

    static void shearInfused(GameTestHelper h) {
        Sheep sheep = sheep(h);
        feed(playerHolding(h, new ItemStack(Items.IRON_INGOT)), sheep);
        List<ItemStack> drops = shear(h, sheep);
        h.assertTrue(sheep.isSheared(), "sheep should be sheared");
        h.assertTrue(drops.stream().noneMatch(s -> s.is(Vanilla.wool(DyeColor.WHITE))), "infused sheep must not drop normal wool: " + drops);
        long ironWool = drops.stream().filter(s -> IRON.equals(ResourceWoolItem.getResourceId(s))).mapToInt(ItemStack::getCount).sum();
        h.assertTrue(ironWool == 1, "expected exactly 1 iron wool, got " + drops);
        h.assertTrue(SheepInfusionEvents.getInfusion(sheep).usesRemaining() == 99, "one use consumed");
        // Already sheared: a second shear attempt does nothing (no duplication).
        h.assertFalse(((IShearable) sheep).isShearable(null, new ItemStack(Items.SHEARS), h.getLevel(), sheep.blockPosition()), "sheared sheep not shearable");
        h.succeed();
    }

    /**
     * Regrowing wool by eating grass keeps the infusion: shear an iron sheep, let vanilla's own grass-eating goal
     * (EatBlockGoal) eat a real grass block, then shear again and get Iron Wool again.
     */
    static void infusionSurvivesEatingGrass(GameTestHelper h) {
        Sheep sheep = sheep(h);
        BlockPos below = new BlockPos(3, 0, 3);
        h.setBlock(below, net.minecraft.world.level.block.Blocks.GRASS_BLOCK);
        feed(playerHolding(h, new ItemStack(Items.IRON_INGOT)), sheep);
        h.assertTrue(SheepInfusionEvents.getInfusion(sheep).usesRemaining() == 100, "100 uses by default");

        List<ItemStack> first = shear(h, sheep);
        h.assertTrue(sheep.isSheared(), "sheep should be sheared");
        h.assertTrue(first.stream().anyMatch(s -> IRON.equals(ResourceWoolItem.getResourceId(s))), "first shearing drops iron wool: " + first);
        h.assertTrue(SheepInfusionEvents.getInfusion(sheep).usesRemaining() == 99, "one use consumed");

        // Run the sheep's real grass-eating goal to completion (the same code that runs when a sheep grazes).
        var eat = sheep.goalSelector.getAvailableGoals().stream()
                .map(net.minecraft.world.entity.ai.goal.WrappedGoal::getGoal)
                .filter(g -> g instanceof net.minecraft.world.entity.ai.goal.EatBlockGoal)
                .findFirst().orElseThrow(() -> h.assertionException("sheep has no EatBlockGoal"));
        eat.start();
        for (int i = 0; i < 60 && sheep.isSheared(); i++) eat.tick();
        eat.stop();
        h.assertFalse(sheep.isSheared(), "eating grass should regrow the wool");
        h.assertBlockPresent(net.minecraft.world.level.block.Blocks.DIRT, below);

        // Still the same infusion with the same uses left, and it still renders as infused.
        h.assertTrue(SheepInfusionEvents.getInfusedResource(sheep).map(r -> r.id().equals(IRON)).orElse(false),
                "still infused with iron after eating grass");
        h.assertTrue(SheepInfusionEvents.getInfusion(sheep).usesRemaining() == 99, "eating grass must not change the uses left");

        List<ItemStack> second = shear(h, sheep);
        h.assertTrue(second.stream().noneMatch(s -> s.is(Vanilla.wool(DyeColor.WHITE))), "regrown wool must not be normal wool: " + second);
        h.assertTrue(second.stream().anyMatch(s -> IRON.equals(ResourceWoolItem.getResourceId(s))), "regrown wool shears as iron wool: " + second);
        h.assertTrue(SheepInfusionEvents.getInfusion(sheep).usesRemaining() == 98, "second shearing uses one more");
        h.succeed();
    }

    static void generatedResourceKeepsInfusion(GameTestHelper h) {
        var server = h.getLevel().getServer();
        Identifier slime = Identifier.fromNamespaceAndPath(com.jax3.barelyfunctionalcontraptions.sheep.command.ResourceGenerator.NAMESPACE, "slime");
        Sheep[] sheep = new Sheep[1];
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "bfc generate material slime");
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(SheepResourceRegistry.server().byId(slime).isPresent(), "generated slime resource loaded"))
                .thenExecute(() -> {
                    sheep[0] = sheep(h);
                    feed(playerHolding(h, new ItemStack(Items.SLIME_BLOCK, 2)), sheep[0]); // generated resources take 2 blocks
                    var infusion = SheepInfusionEvents.getInfusion(sheep[0]);
                    BarelyFunctionalContraptions.LOGGER.info("[generated test] after feeding: {}", infusion);
                    h.assertTrue(infusion.resource().map(slime::equals).orElse(false), "fed a slime block: infused with generated slime, got " + infusion);
                    h.assertTrue(SheepInfusionEvents.getInfusedResource(sheep[0]).isPresent(), "infusion resolves to the loaded resource");

                    TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, h.getLevel().registryAccess());
                    sheep[0].saveWithoutId(out);
                    Sheep loaded = (Sheep) EntityType.create(Vanilla.SHEEP, TagValueInput.create(ProblemReporter.DISCARDING,
                            h.getLevel().registryAccess(), out.buildResult()), h.getLevel(), EntitySpawnReason.LOAD).orElseThrow();
                    BarelyFunctionalContraptions.LOGGER.info("[generated test] after save/load: {}", SheepInfusionEvents.getInfusion(loaded));
                    h.assertTrue(SheepInfusionEvents.getInfusion(loaded).equals(infusion), "save/load kept " + SheepInfusionEvents.getInfusion(loaded));

                    List<ItemStack> drops = shear(h, sheep[0]);
                    BarelyFunctionalContraptions.LOGGER.info("[generated test] first shear drops {}, infusion {}", drops, SheepInfusionEvents.getInfusion(sheep[0]));
                    h.assertTrue(drops.stream().anyMatch(st -> slime.equals(ResourceWoolItem.getResourceId(st))), "slime wool dropped: " + drops);
                    h.assertTrue(SheepInfusionEvents.getInfusion(sheep[0]).resource().isPresent(), "still infused after one shearing");
                    sheep[0].ate(); // regrow (the same call grass-eating makes)
                    h.assertTrue(SheepInfusionEvents.getInfusion(sheep[0]).resource().isPresent(), "still infused after regrowing");
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "reload");
                })
                .thenExecuteAfter(40, () -> {
                    BarelyFunctionalContraptions.LOGGER.info("[generated test] after /reload: {} (resource loaded: {})",
                            SheepInfusionEvents.getInfusion(sheep[0]), SheepResourceRegistry.server().byId(slime).isPresent());
                    h.assertTrue(SheepResourceRegistry.server().byId(slime).isPresent(), "generated resource still loaded after /reload");
                    h.assertTrue(SheepInfusionEvents.getInfusedResource(sheep[0]).isPresent(), "still infused after /reload");
                    List<ItemStack> drops = shear(h, sheep[0]);
                    BarelyFunctionalContraptions.LOGGER.info("[generated test] second shear drops {}, infusion {}", drops, SheepInfusionEvents.getInfusion(sheep[0]));
                    h.assertTrue(drops.stream().anyMatch(st -> slime.equals(ResourceWoolItem.getResourceId(st))), "slime wool again: " + drops);
                    // Now the case that used to break: a wool type added on its own with "generate item"...
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "bfc generate item minecraft:amethyst_block");
                })
                .thenWaitUntil(() -> h.assertTrue(SheepResourceRegistry.server().byId(AMETHYST_GEN).isPresent(), "generated amethyst loaded"))
                .thenExecute(() -> {
                    sheep[0] = sheepAt(h, 1, 5);
                    feed(playerHolding(h, new ItemStack(Items.AMETHYST_BLOCK, 2)), sheep[0]);
                    h.assertTrue(SheepInfusionEvents.getInfusion(sheep[0]).resource().map(AMETHYST_GEN::equals).orElse(false),
                            "infused with generated amethyst: " + SheepInfusionEvents.getInfusion(sheep[0]));
                    // ...followed by a plain "generate", which used to delete every generated file it didn't plan itself.
                    REGISTRY_BEFORE[0] = SheepResourceRegistry.server();
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "bfc generate");
                })
                .thenWaitUntil(() -> h.assertTrue(SheepResourceRegistry.server() != REGISTRY_BEFORE[0], "generate reloaded"))
                .thenExecute(() -> {
                    BarelyFunctionalContraptions.LOGGER.info("[generated test] after plain generate: amethyst loaded {}, infusion {}",
                            SheepResourceRegistry.server().byId(AMETHYST_GEN).isPresent(), SheepInfusionEvents.getInfusion(sheep[0]));
                    h.assertTrue(SheepResourceRegistry.server().byId(AMETHYST_GEN).isPresent(), "running generate again must keep the amethyst wool type");
                    h.assertTrue(SheepResourceRegistry.server().byId(slime).isPresent(), "and slime");
                    h.assertTrue(SheepInfusionEvents.getInfusedResource(sheep[0]).isPresent(), "the amethyst sheep is still infused");
                    List<ItemStack> drops = shear(h, sheep[0]);
                    h.assertTrue(drops.stream().anyMatch(st -> AMETHYST_GEN.equals(ResourceWoolItem.getResourceId(st))), "amethyst wool: " + drops);
                    // Tidy up so later runs in the same world start clean.
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "bfc generate remove amethyst");
                })
                .thenSucceed();
    }

    /**
     * A sheep infused with a wool type that isn't loaded (pack removed, mod missing) keeps that infusion through
     * shearing (it drops normal wool meanwhile), and can still be fed a different resource.
     */
    static void unloadedInfusionKept(GameTestHelper h) {
        Sheep sheep = sheep(h);
        Identifier missing = Identifier.fromNamespaceAndPath("some_removed_pack", "tin");
        SheepInfusionEvents.setInfusion(sheep, new SheepInfusion(Optional.of(missing), 5, 0));
        List<ItemStack> drops = shear(h, sheep);
        h.assertTrue(drops.stream().anyMatch(st -> st.is(Vanilla.wool(DyeColor.WHITE))), "unloaded wool type shears as normal wool: " + drops);
        h.assertTrue(SheepInfusionEvents.getInfusion(sheep).equals(new SheepInfusion(Optional.of(missing), 5, 0)),
                "infusion kept untouched for when the wool type returns: " + SheepInfusionEvents.getInfusion(sheep));
        sheep.ate();
        feed(playerHolding(h, new ItemStack(Items.IRON_INGOT)), sheep);
        h.assertTrue(SheepInfusionEvents.getInfusion(sheep).resource().map(IRON::equals).orElse(false),
                "a stale infusion doesn't block feeding a new resource: " + SheepInfusionEvents.getInfusion(sheep));
        h.succeed();
    }

    static void shearPlain(GameTestHelper h) {
        Sheep sheep = sheep(h);
        List<ItemStack> drops = shear(h, sheep);
        h.assertTrue(!drops.isEmpty() && drops.stream().allMatch(s -> s.is(Vanilla.wool(DyeColor.WHITE))), "plain sheep drops white wool, got " + drops);
        h.succeed();
    }

    /** With infusionUsesOverride = -1, each wool type's own uses apply: a diamond (1 use) runs out after one shearing. */
    static void infusionRunsOut(GameTestHelper h) {
        int old = ModConfigs.SERVER.infusionUsesOverride.get();
        ModConfigs.SERVER.infusionUsesOverride.set(-1);
        try {
            Sheep iron = sheep(h);
            feed(playerHolding(h, new ItemStack(Items.IRON_INGOT)), iron);
            h.assertTrue(SheepInfusionEvents.getInfusion(iron).usesRemaining() == 9, "override off: iron's own 9 uses");
            Sheep sheep = sheep(h);
            feed(playerHolding(h, new ItemStack(Items.DIAMOND)), sheep); // diamond: 1 use
            List<ItemStack> first = shear(h, sheep);
            h.assertTrue(first.stream().anyMatch(s -> BarelyFunctionalContraptions.id("diamond").equals(ResourceWoolItem.getResourceId(s))), "diamond wool dropped");
            h.assertFalse(SheepInfusionEvents.getInfusion(sheep).isInfused(), "single-use infusion must be cleared after shearing");
            sheep.setSheared(false); // regrow
            List<ItemStack> second = shear(h, sheep);
            h.assertTrue(second.stream().allMatch(s -> s.is(Vanilla.wool(DyeColor.WHITE))), "sheep returns to normal wool, got " + second);
        } finally {
            ModConfigs.SERVER.infusionUsesOverride.set(old);
        }
        h.succeed();
    }

    static void infusionPersists(GameTestHelper h) {
        Sheep sheep = sheep(h);
        feed(playerHolding(h, new ItemStack(Items.EMERALD)), sheep);
        TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, h.getLevel().registryAccess());
        sheep.saveWithoutId(out);
        CompoundTag tag = out.buildResult();
        Sheep loaded = (Sheep) EntityType.create(Vanilla.SHEEP, TagValueInput.create(ProblemReporter.DISCARDING, h.getLevel().registryAccess(), tag),
                h.getLevel(), EntitySpawnReason.LOAD).orElseThrow();
        h.assertTrue(SheepInfusionEvents.getInfusion(loaded).equals(SheepInfusionEvents.getInfusion(sheep)),
                "infusion lost on reload: " + SheepInfusionEvents.getInfusion(loaded));
        h.succeed();
    }

    static void replaceRefused(GameTestHelper h) {
        Sheep sheep = sheep(h);
        feed(playerHolding(h, new ItemStack(Items.IRON_INGOT)), sheep);
        Player player = playerHolding(h, new ItemStack(Items.GOLD_INGOT));
        feed(player, sheep);
        h.assertTrue(SheepInfusionEvents.getInfusion(sheep).resource().map(IRON::equals).orElse(false), "iron infusion must not be replaced");
        h.assertTrue(player.getMainHandItem().getCount() == 1, "refused feeding must not consume");
        h.succeed();
    }

    static void configMultipliers(GameTestHelper h) {
        Separation iron = SheepResourceRegistry.server().byId(IRON).orElseThrow().separation();
        double oldEnergy = ModConfigs.SERVER.energyCostMultiplier.get();
        double oldSpeed = ModConfigs.SERVER.processingSpeedMultiplier.get();
        try {
            ModConfigs.SERVER.energyCostMultiplier.set(0.5);
            ModConfigs.SERVER.processingSpeedMultiplier.set(2.0);
            h.assertTrue(iron.effectiveTicks() == 50, "speed x2 halves ticks, got " + iron.effectiveTicks());
            h.assertTrue(iron.effectiveEnergy() == 10_000, "energy x0.5 halves cost, got " + iron.effectiveEnergy());
        } finally {
            ModConfigs.SERVER.energyCostMultiplier.set(oldEnergy);
            ModConfigs.SERVER.processingSpeedMultiplier.set(oldSpeed);
        }
        h.assertTrue(iron.effectiveEnergy() == 20_000, "restored");
        h.succeed();
    }

    static void customDefinitionParses(GameTestHelper h) {
        String json = """
                {
                  "feeding_item": "#c:storage_blocks/iron",
                  "feeding_amount": 2,
                  "display_name": "Test Metal",
                  "wool_color": "#123456",
                  "accent_color": [255, 0, 0],
                  "category": "ore",
                  "separator": { "primary_output": { "id": "minecraft:iron_nugget", "count": 4 }, "secondary_count": 0 }
                }""";
        var ops = h.getLevel().registryAccess().createSerializationContext(JsonOps.INSTANCE);
        SheepResource.Definition def = SheepResource.DEFINITION_CODEC.parse(ops, JsonParser.parseString(json)).getOrThrow();
        SheepResource r = SheepResource.withId(BarelyFunctionalContraptions.id("test_metal"), def);
        h.assertTrue(r.feedingItem().test(new ItemStack(Items.IRON_BLOCK)), "tag-based feeding item should accept iron blocks");
        h.assertTrue(r.woolColor() == 0x123456 && r.accentColor() == 0xFF0000, "colours parsed");
        h.assertTrue(r.effectiveFeedingAmount() == 2, "feeding amount");
        Separation s = r.separation();
        h.assertTrue(s.primary().create().is(Items.IRON_NUGGET) && s.primary().count() == 4 && s.secondary().isEmpty(), "separator block parsed: " + s);
        h.assertTrue(r.name().getString().equals("Test Metal"), "display name");

        String bad = "{ \"feeding_item\": \"notamod:missing_item\" }";
        h.assertTrue(SheepResource.DEFINITION_CODEC.parse(ops, JsonParser.parseString(bad)).error().isPresent(), "missing items are reported as errors");
        h.assertTrue(ModItems.RESOURCE_WOOL.get() != null, "items registered");
        h.succeed();
    }

    /** The default [generator] filter: outputs from Building Blocks / Ingredients / Food & Drinks, never a non-stacking item. */
    static void generatorFilter(GameTestHelper h) {
        var server = h.getLevel().getServer();
        var registries = server.registryAccess();
        var filter = com.jax3.barelyfunctionalcontraptions.sheep.command.GeneratorItemFilter.fromConfig(server);
        h.assertTrue(filter.requireStackable() && filter.tabs().size() == 3, "default filter: 3 tabs + stackable only, got " + filter);

        // Tabs: one item from each allowed tab passes; a redstone-tab item does not.
        h.assertTrue(filter.allowsOutput(Items.STONE_BRICKS), "building blocks allowed");
        h.assertTrue(filter.allowsOutput(Items.RAW_IRON), "ingredients allowed");
        h.assertTrue(filter.allowsOutput(Items.BREAD), "food allowed");
        h.assertFalse(filter.allowsOutput(Items.REDSTONE_TORCH), "redstone tab is not allowed");
        // Non-stacking items are blacklisted even inside an allowed tab (stew is food) and as feeding items.
        h.assertFalse(filter.allowsOutput(Items.MUSHROOM_STEW), "stew doesn't stack");
        h.assertTrue(filter.feedingRejection(Items.DIAMOND_SWORD).isPresent(), "swords can't be fed");
        h.assertTrue(filter.feedingRejection(Items.WATER_BUCKET).isPresent(), "buckets can't be fed");
        h.assertTrue(filter.feedingRejection(Items.IRON_BLOCK).isEmpty(), "iron blocks can be fed");

        // generate / generate all: everything planned passes the filter.
        var plan = com.jax3.barelyfunctionalcontraptions.sheep.command.ResourceGenerator.plan(registries, SheepResourceRegistry.server(), true, filter);
        h.assertFalse(plan.isEmpty(), "filtered plan should still find storage-block materials");
        var unfiltered = com.jax3.barelyfunctionalcontraptions.sheep.command.ResourceGenerator.plan(registries, SheepResourceRegistry.server(), true);
        BarelyFunctionalContraptions.LOGGER.info("Generator filter: kept {}, dropped {}",
                plan.stream().map(g -> g.name() + "->" + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(g.output()).getPath()).toList(),
                unfiltered.stream().map(g -> g.name()).filter(n -> plan.stream().noneMatch(g -> g.name().equals(n))).toList());
        for (var g : plan) {
            h.assertTrue(filter.allowsOutput(g.output()), g.name() + " output " + g.output() + " should pass the filter");
            var parsed = SheepResource.DEFINITION_CODEC.parse(registries.createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE), g.json());
            h.assertTrue(parsed.result().isPresent(), g.name() + " should parse: " + parsed.error().map(Object::toString).orElse(""));
            for (var item : SheepResource.withId(BarelyFunctionalContraptions.id(g.name()), parsed.result().get()).feedingItems()) {
                h.assertTrue(filter.allowsFeeding(item.value()), g.name() + " feeds with non-stacking " + item.value());
            }
        }
        h.assertTrue(plan.stream().anyMatch(g -> g.name().equals("slime") && g.output() == Items.SLIME_BALL), "slime -> slime ball (ingredient) kept");
        var materials = com.jax3.barelyfunctionalcontraptions.sheep.command.ResourceGenerator.storageMaterials(registries, filter);
        h.assertTrue(materials.contains("iron") && materials.contains("slime"), "suggestions keep allowed materials: " + materials);

        // generate item: food is fine, a redstone component is rejected for its output, a sword for feeding.
        var bread = com.jax3.barelyfunctionalcontraptions.sheep.command.ResourceGenerator.forItem(registries, Items.BREAD, filter);
        h.assertTrue(bread.output() == Items.BREAD && filter.outputRejection(bread.output()).isEmpty(), "bread wool gives bread");
        var torch = com.jax3.barelyfunctionalcontraptions.sheep.command.ResourceGenerator.forItem(registries, Items.REDSTONE_TORCH, filter);
        h.assertTrue(filter.outputRejection(torch.output()).isPresent(), "redstone torch rejected (not in an allowed tab)");

        // An empty tab list allows any tab, but the stack rule still applies.
        var anyTab = com.jax3.barelyfunctionalcontraptions.sheep.command.GeneratorItemFilter.create(registries, server.getWorldData().enabledFeatures(), List.of(), true);
        h.assertTrue(anyTab.allowsOutput(Items.REDSTONE_TORCH) && !anyTab.allowsOutput(Items.DIAMOND_SWORD), "empty tab list = any stackable item");
        h.succeed();
    }

    static void generatorCreatesDefinitions(GameTestHelper h) {
        var registries = h.getLevel().registryAccess();
        var plan = com.jax3.barelyfunctionalcontraptions.sheep.command.ResourceGenerator.plan(registries, SheepResourceRegistry.server(), false);
        java.util.Set<String> names = new java.util.HashSet<>();
        plan.forEach(g -> names.add(g.name()));
        h.assertTrue(names.contains("slime") && names.contains("dried_kelp"), "vanilla storage-block materials discovered: " + names);
        // Hay Bales and Bone Blocks already feed the built-in Hay and Skeleton sheep.
        h.assertFalse(names.contains("wheat") || names.contains("bone_meal"), "materials the themed sheep cover are skipped: " + names);
        h.assertFalse(names.contains("iron") || names.contains("diamond") || names.contains("netherite"), "already-defined materials skipped: " + names);
        h.assertFalse(names.stream().anyMatch(n -> n.startsWith("raw_")), "raw ore blocks skipped: " + names);
        var slime = plan.stream().filter(g -> g.name().equals("slime")).findFirst().orElseThrow();
        h.assertTrue(slime.output() == Items.SLIME_BALL && slime.uses() == 9, "slime block -> 9 slime balls, got " + slime.output() + " x" + slime.uses());

        // Every generated file must load through the real definition codec, and actually accept its block.
        var ops = registries.createSerializationContext(JsonOps.INSTANCE);
        for (var g : plan) {
            var parsed = SheepResource.DEFINITION_CODEC.parse(ops, g.json());
            h.assertTrue(parsed.error().isEmpty(), g.name() + " does not parse: " + parsed.error().map(Object::toString).orElse(""));
            SheepResource r = SheepResource.withId(BarelyFunctionalContraptions.id(g.name()), parsed.getOrThrow());
            h.assertTrue(com.jax3.barelyfunctionalcontraptions.util.IngredientItems.of(r.feedingItem()).findAny().isPresent(), g.name() + " feeds nothing");
        }
        // Writing produces one file per definition plus pack.mcmeta.
        try {
            java.nio.file.Path tmp = java.nio.file.Files.createTempDirectory("rs-gen");
            java.nio.file.Path pack = com.jax3.barelyfunctionalcontraptions.sheep.command.ResourceGenerator.write(tmp, plan);
            h.assertTrue(java.nio.file.Files.exists(pack.resolve("pack.mcmeta")), "pack.mcmeta written");
            try (var files = java.nio.file.Files.list(pack.resolve("data/barelyfunctionalcontraptions_generated/barelyfunctionalcontraptions/sheep_resources"))) {
                h.assertTrue(files.count() == plan.size(), "one JSON per resource");
            }
        } catch (java.io.IOException e) {
            h.fail("write failed: " + e);
        }
        h.succeed();
    }

    static void generatorDedupe(GameTestHelper h) {
        var registries = h.getLevel().registryAccess();
        var ops = registries.createSerializationContext(JsonOps.INSTANCE);
        // "generate all" on purpose: produces copies of built-ins (iron, gold, diamond...) alongside new materials.
        var plan = com.jax3.barelyfunctionalcontraptions.sheep.command.ResourceGenerator.plan(registries, SheepResourceRegistry.server(), true);
        java.util.Map<Identifier, SheepResource> combined = new java.util.HashMap<>(SheepResourceRegistry.server().asMap());
        for (var g : plan) {
            Identifier id = Identifier.fromNamespaceAndPath(com.jax3.barelyfunctionalcontraptions.sheep.command.ResourceGenerator.NAMESPACE, g.name());
            combined.put(id, SheepResource.withId(id, SheepResource.DEFINITION_CODEC.parse(ops, g.json()).getOrThrow()));
        }
        var dups = com.jax3.barelyfunctionalcontraptions.sheep.command.ResourceGenerator.findDuplicates(new SheepResourceRegistry(combined));
        java.util.Set<String> dupNames = new java.util.HashSet<>();
        dups.forEach(d -> dupNames.add(d.resource().id().getPath()));
        for (String n : List.of("iron", "gold", "copper", "redstone", "lapis", "coal", "diamond", "emerald", "netherite", "wheat", "bone_meal")) {
            h.assertTrue(dupNames.contains(n), "generated " + n + " should be flagged as a duplicate: " + dupNames);
        }
        for (String n : List.of("slime", "dried_kelp")) {
            h.assertFalse(dupNames.contains(n), n + " is unique and must be kept: " + dupNames);
        }
        h.assertTrue(dups.stream().noneMatch(d -> !com.jax3.barelyfunctionalcontraptions.sheep.command.ResourceGenerator.isGenerated(d.resource())),
                "built-in definitions are never flagged");
        try {
            java.nio.file.Path tmp = java.nio.file.Files.createTempDirectory("rs-dedupe");
            java.nio.file.Path pack = com.jax3.barelyfunctionalcontraptions.sheep.command.ResourceGenerator.write(tmp, plan);
            int removed = com.jax3.barelyfunctionalcontraptions.sheep.command.ResourceGenerator.delete(tmp, dups.stream().map(d -> d.resource()).toList());
            h.assertTrue(removed == dups.size(), "every duplicate file deleted: " + removed + "/" + dups.size());
            try (var files = java.nio.file.Files.list(pack.resolve("data/barelyfunctionalcontraptions_generated/barelyfunctionalcontraptions/sheep_resources"))) {
                h.assertTrue(files.count() == plan.size() - dups.size(), "unique definitions remain on disk");
            }
        } catch (java.io.IOException e) {
            h.fail("file handling failed: " + e);
        }
        h.succeed();
    }

    static void generatorPickAndChoose(GameTestHelper h) {
        var registries = h.getLevel().registryAccess();
        var gen = com.jax3.barelyfunctionalcontraptions.sheep.command.ResourceGenerator.class;
        var materials = com.jax3.barelyfunctionalcontraptions.sheep.command.ResourceGenerator.storageMaterials(registries);
        h.assertTrue(materials.contains("slime") && !materials.contains("raw_iron"), "material suggestions: " + materials);
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.command.ResourceGenerator.forMaterial(registries, "not_a_material").isEmpty(), "unknown material rejected");

        var slime = com.jax3.barelyfunctionalcontraptions.sheep.command.ResourceGenerator.forMaterial(registries, "slime").orElseThrow();
        h.assertTrue(slime.feeding().equals("#c:storage_blocks/slime") && slime.uses() == 9, "slime material: " + slime.feeding() + " x" + slime.uses());

        // Any item: amethyst block is not a c:storage_blocks entry, so it is fed directly and defaults to 1 use.
        var amethyst = com.jax3.barelyfunctionalcontraptions.sheep.command.ResourceGenerator.forItem(registries, Items.AMETHYST_BLOCK);
        h.assertTrue(amethyst.name().equals("amethyst") && amethyst.feeding().equals("minecraft:amethyst_block"), "amethyst: " + amethyst.name() + " " + amethyst.feeding());
        h.assertTrue(amethyst.output() == Items.AMETHYST_SHARD && amethyst.uses() == 1, "amethyst -> shard x1, got " + amethyst.output() + " x" + amethyst.uses());
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.command.ResourceGenerator.coveredBy(registries, SheepResourceRegistry.server(), amethyst).isEmpty(), "amethyst is new");

        // A storage block picked by item uses the whole tag; iron is already covered by the built-in definition.
        var iron = com.jax3.barelyfunctionalcontraptions.sheep.command.ResourceGenerator.forItem(registries, Items.IRON_BLOCK);
        h.assertTrue(iron.feeding().equals("#c:storage_blocks/iron"), "iron block uses the storage tag: " + iron.feeding());
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.sheep.command.ResourceGenerator.coveredBy(registries, SheepResourceRegistry.server(), iron)
                .map(r -> r.id().equals(IRON)).orElse(false), "iron already covered by the built-in");

        var ops = registries.createSerializationContext(JsonOps.INSTANCE);
        h.assertTrue(SheepResource.DEFINITION_CODEC.parse(ops, amethyst.json()).error().isEmpty(), "amethyst JSON parses");
        // writeOne adds a file without removing the others.
        try {
            java.nio.file.Path tmp = java.nio.file.Files.createTempDirectory("rs-pick");
            java.nio.file.Path pack = com.jax3.barelyfunctionalcontraptions.sheep.command.ResourceGenerator.write(tmp, List.of(slime));
            com.jax3.barelyfunctionalcontraptions.sheep.command.ResourceGenerator.writeOne(tmp, amethyst);
            try (var files = java.nio.file.Files.list(pack.resolve("data/barelyfunctionalcontraptions_generated/barelyfunctionalcontraptions/sheep_resources"))) {
                h.assertTrue(files.count() == 2, "writeOne keeps existing files");
            }
        } catch (java.io.IOException e) {
            h.fail("write failed: " + e);
        }
        h.succeed();
    }

    /** Infused sheep show blocks of their resource in the fleece, not flat items. */
    static void growthBlocks(GameTestHelper h) {
        var registry = SheepResourceRegistry.server();
        java.util.Map<String, net.minecraft.world.item.Item> expected = java.util.Map.ofEntries(
                java.util.Map.<String, net.minecraft.world.item.Item>entry("iron", Items.IRON_BLOCK), java.util.Map.<String, net.minecraft.world.item.Item>entry("gold", Items.GOLD_BLOCK),
                java.util.Map.<String, net.minecraft.world.item.Item>entry("copper", net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace("copper_block"))), java.util.Map.<String, net.minecraft.world.item.Item>entry("diamond", Items.DIAMOND_BLOCK),
                java.util.Map.<String, net.minecraft.world.item.Item>entry("emerald", Items.EMERALD_BLOCK), java.util.Map.<String, net.minecraft.world.item.Item>entry("redstone", Items.REDSTONE_BLOCK),
                java.util.Map.<String, net.minecraft.world.item.Item>entry("lapis", Items.LAPIS_BLOCK), java.util.Map.<String, net.minecraft.world.item.Item>entry("coal", Items.COAL_BLOCK),
                java.util.Map.<String, net.minecraft.world.item.Item>entry("netherite", Items.ANCIENT_DEBRIS), java.util.Map.<String, net.minecraft.world.item.Item>entry("stone", Items.COBBLESTONE),
                java.util.Map.<String, net.minecraft.world.item.Item>entry("wood", Items.OAK_LOG), java.util.Map.<String, net.minecraft.world.item.Item>entry("quartz", Items.QUARTZ_BLOCK),
                java.util.Map.<String, net.minecraft.world.item.Item>entry("red_mushroom", Items.RED_MUSHROOM_BLOCK), java.util.Map.<String, net.minecraft.world.item.Item>entry("brown_mushroom", Items.BROWN_MUSHROOM_BLOCK));
        expected.forEach((name, item) -> {
            ItemStack growth = registry.byId(BarelyFunctionalContraptions.id(name)).orElseThrow().growthStack();
            h.assertTrue(growth.is(item), name + " should grow " + item + ", grows " + growth);
        });
        for (SheepResource resource : registry.all()) {
            ItemStack growth = resource.growthStack();
            if (!growth.isEmpty() && !(growth.getItem() instanceof net.minecraft.world.item.BlockItem)) {
                // Only allowed when the resource's item has no block form at all.
                h.assertTrue(SheepResource.blockForm(growth.getItem()).isEmpty(), resource.id() + " grows a flat item " + growth);
            }
        }
        h.succeed();
    }

    static void recipeSupport(GameTestHelper h) {
        var ops = h.getLevel().registryAccess().createSerializationContext(JsonOps.INSTANCE);
        java.util.function.Function<String, net.minecraft.world.item.crafting.Ingredient> parse = json ->
                net.minecraft.world.item.crafting.Ingredient.CODEC.parse(ops, JsonParser.parseString(json)).getOrThrow();
        var ironWool = com.jax3.barelyfunctionalcontraptions.sheep.items.ResourceWoolItem.create(IRON, 1);
        var diamondWool = com.jax3.barelyfunctionalcontraptions.sheep.items.ResourceWoolItem.create(BarelyFunctionalContraptions.id("diamond"), 1);
        var iron = parse.apply("{\"neoforge:ingredient_type\": \"barelyfunctionalcontraptions:resource_wool\", \"resource\": \"barelyfunctionalcontraptions:iron\"}");
        h.assertTrue(iron.test(ironWool) && !iron.test(diamondWool) && !iron.test(new ItemStack(Items.IRON_INGOT)), "the resource wool ingredient matches only Iron Wool");
        var gems = parse.apply("{\"neoforge:ingredient_type\": \"barelyfunctionalcontraptions:resource_wool\", \"category\": \"gem\"}");
        h.assertTrue(gems.test(diamondWool) && !gems.test(ironWool), "a category matches the wool of every resource in it");
        var any = parse.apply("{\"neoforge:ingredient_type\": \"barelyfunctionalcontraptions:resource_wool\"}");
        h.assertTrue(any.test(ironWool) && any.test(diamondWool) && !any.test(new ItemStack(Vanilla.wool(DyeColor.WHITE))), "no filter matches any resource wool, not plain wool");
        // It works inside the mod's own recipe type too.
        var recipe = com.jax3.barelyfunctionalcontraptions.sheep.recipe.SeparatingRecipe.MAP_CODEC.codec().parse(ops, JsonParser.parseString(
                "{\"ingredient\": {\"neoforge:ingredient_type\": \"barelyfunctionalcontraptions:resource_wool\", \"resource\": \"barelyfunctionalcontraptions:iron\"},"
                        + " \"primary_output\": \"minecraft:iron_ingot\"}")).getOrThrow();
        h.assertTrue(recipe.ingredient().test(ironWool), "a separating recipe can use it");
        // Generator fuels from the barelyfunctionalcontraptions:mycelial_fuel data map, after the config's.
        var crimson = com.jax3.barelyfunctionalcontraptions.mycelial.fuel.FuelRegistry.get(new ItemStack(Items.CRIMSON_FUNGUS));
        h.assertTrue(crimson != null && crimson.burnTicks() == 300 && Math.abs(crimson.energyMultiplier() - 1.1) < 1e-9, "Crimson Fungus is a fuel from the data map: " + crimson);
        var warped = com.jax3.barelyfunctionalcontraptions.mycelial.fuel.FuelRegistry.get(new ItemStack(Items.WARPED_FUNGUS));
        h.assertTrue(warped != null && Math.abs(warped.waterMultiplier() - 0.8) < 1e-9, "Warped Fungus uses less water: " + warped);
        var red = com.jax3.barelyfunctionalcontraptions.mycelial.fuel.FuelRegistry.get(new ItemStack(Items.RED_MUSHROOM));
        h.assertTrue(red != null && red.burnTicks() == 600, "the config's Red Mushroom is unchanged: " + red);
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.mycelial.fuel.FuelRegistry.definitions().stream().anyMatch(d -> d.id().equals("minecraft:crimson_fungus")),
                "data map fuels are listed (for JEI)");
        h.assertFalse(com.jax3.barelyfunctionalcontraptions.mycelial.fuel.FuelRegistry.isFuel(new ItemStack(Items.DIRT)), "dirt still isn't fuel");
        h.succeed();
    }

    /** A placed bale keeps its wool: it drops the same bale, and pick-block gives it too. */
    static void woolBaleBlock(GameTestHelper h) {
        BlockPos pos = new BlockPos(2, 1, 2);
        h.setBlock(pos, ModBlocks.WOOL_BALE.get());
        var be = h.getBlockEntity(pos, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.WoolBaleBlockEntity.class);
        be.applyComponentsFromItemStack(com.jax3.barelyfunctionalcontraptions.sheep.items.WoolBaleItem.create(IRON, 1));
        h.assertTrue(IRON.equals(be.resource()), "placing a bale stores its wool, got " + be.resource());
        var drops = net.minecraft.world.level.block.Block.getDrops(h.getBlockState(pos), h.getLevel(), h.absolutePos(pos), be);
        h.assertTrue(drops.size() == 1 && isBaleOf(drops.getFirst(), IRON, 1), "breaking it gives the Iron Wool Bale back, got " + drops);
        ItemStack picked = h.getBlockState(pos).getCloneItemStack(h.getLevel(), h.absolutePos(pos), false);
        h.assertTrue(isBaleOf(picked, IRON, 1), "pick-block gives the same bale, got " + picked);
        h.assertTrue(h.getBlockState(pos).is(net.minecraft.tags.BlockTags.MINEABLE_WITH_HOE), "a hoe breaks it fastest");
        h.succeed();
    }

    /** A Wool Bale alone in a crafting grid gives back its 9 wool, of the same resource; anything else doesn't match. */
    static void woolBaleUnpacks(GameTestHelper h) {
        var level = h.getLevel();
        java.util.function.Function<List<ItemStack>, ItemStack> craft = items -> {
            var input = net.minecraft.world.item.crafting.CraftingInput.of(3, 3, items);
            return level.recipeAccess().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level)
                    .map(holder -> holder.value().assemble(input)).orElse(ItemStack.EMPTY);
        };
        java.util.function.Function<ItemStack, List<ItemStack>> grid = stack -> {
            List<ItemStack> items = new java.util.ArrayList<>(java.util.Collections.nCopies(9, ItemStack.EMPTY));
            items.set(4, stack);
            return items;
        };
        var bale = com.jax3.barelyfunctionalcontraptions.sheep.items.WoolBaleItem.create(IRON, 1);
        ItemStack out = craft.apply(grid.apply(bale));
        h.assertTrue(out.getCount() == 9 && out.getItem() instanceof ResourceWoolItem && IRON.equals(ResourceWoolItem.getResourceId(out)),
                "an Iron Wool Bale unpacks into 9 Iron Wool, got " + out);
        var gold = com.jax3.barelyfunctionalcontraptions.sheep.items.WoolBaleItem.create(BarelyFunctionalContraptions.id("gold"), 1);
        List<ItemStack> corner = new java.util.ArrayList<>(java.util.Collections.nCopies(9, ItemStack.EMPTY));
        corner.set(0, gold);
        ItemStack goldOut = craft.apply(corner);
        h.assertTrue(goldOut.getCount() == 9 && BarelyFunctionalContraptions.id("gold").equals(ResourceWoolItem.getResourceId(goldOut)),
                "anywhere in the grid, and it keeps the wool: " + goldOut);
        List<ItemStack> two = grid.apply(bale);
        two.set(0, bale.copy());
        h.assertTrue(craft.apply(two).isEmpty() || !(craft.apply(two).getItem() instanceof ResourceWoolItem), "two bales at once don't unpack");
        h.assertTrue(!(craft.apply(grid.apply(new ItemStack(ModItems.WOOL_BALE.get()))).getItem() instanceof ResourceWoolItem),
                "a bale with no wool gives nothing");
        h.succeed();
    }

    /** The main tab holds the machines and tools only; every resource wool, and a bale of each, is in the Resource Wool tab. */
    static void creativeTabs(GameTestHelper h) {
        var level = h.getLevel();
        net.minecraft.world.item.CreativeModeTabs.tryRebuildTabContents(level.enabledFeatures(), true, level.registryAccess());
        var main = com.jax3.barelyfunctionalcontraptions.registry.ContraptionsCreativeTab.MAIN.get().getDisplayItems();
        // Leave out the section banners and blanks (an invisible placeholder item), and check each tab has them.
        var allWool = com.jax3.barelyfunctionalcontraptions.registry.ContraptionsCreativeTab.RESOURCE_WOOL.get().getDisplayItems();
        var wool = allWool.stream().filter(s -> !s.is(ModItems.TAB_SECTION.get())).toList();
        java.util.function.Function<java.util.Collection<ItemStack>, java.util.List<String>> banners = stacks -> stacks.stream()
                .map(com.jax3.barelyfunctionalcontraptions.registry.ContraptionsCreativeTab::section)
                .filter(s -> s != null && s.isBanner() && s.index() == 0).map(com.jax3.barelyfunctionalcontraptions.registry.TabSection::section).toList();
        h.assertTrue(banners.apply(main).equals(java.util.List.of("power", "logistics", "production", "utility")), "the main tab's sections, got " + banners.apply(main));
        h.assertTrue(banners.apply(allWool).equals(java.util.List.of("wool", "bales", "eggs")), "the wool tab's sections, got " + banners.apply(allWool));
        h.assertTrue(main.size() % 9 == 0 && allWool.size() % 9 == 0, "every section fills whole rows");
        h.assertTrue(main.stream().noneMatch(s -> s.is(ModItems.RESOURCE_WOOL.get())), "no resource wool in the main tab");
        h.assertTrue(main.stream().anyMatch(s -> s.is(ModItems.MECHANICAL_SEPARATOR.get()))
                && main.stream().anyMatch(s -> s.is(ModItems.HUME_ENERGY_CUBE.get())), "machines stay in the main tab");
        h.assertTrue(main.stream().noneMatch(s -> s.is(ModItems.WOOL_BALE.get())), "no bales in the main tab");
        h.assertTrue(!wool.isEmpty() && wool.stream().allMatch(s -> s.is(ModItems.RESOURCE_WOOL.get()) || s.is(ModItems.WOOL_BALE.get())
                        || s.is(ModItems.RESOURCE_SHEEP_SPAWN_EGG.get())), "the wool tab holds only resource wool, bales and spawn eggs");
        h.assertTrue(main.stream().noneMatch(s -> s.is(ModItems.RESOURCE_SHEEP_SPAWN_EGG.get())), "no spawn eggs in the main tab");
        long eggs = wool.stream().filter(s -> s.is(ModItems.RESOURCE_SHEEP_SPAWN_EGG.get())).count();
        long pieces = wool.stream().filter(s -> s.is(ModItems.RESOURCE_WOOL.get())).count();
        long bales = wool.stream().filter(s -> s.is(ModItems.WOOL_BALE.get())).count();
        h.assertTrue(pieces >= com.jax3.barelyfunctionalcontraptions.registry.ContraptionsCreativeTab.BUILT_IN_WOOL.size(),
                "every built-in wool type, got " + pieces);
        h.assertTrue(bales == pieces, "a bale of every wool, got " + bales + " for " + pieces);
        h.assertTrue(eggs == pieces, "a spawn egg of every sheep, got " + eggs + " for " + pieces);
        h.succeed();
    }

    /** A resource egg on the ground spawns a sheep already infused for its full shearings; on a sheep, an infused lamb. */
    static void spawnEggs(GameTestHelper h) {
        var egg = com.jax3.barelyfunctionalcontraptions.sheep.items.ResourceSheepSpawnEggItem.create(BarelyFunctionalContraptions.id("diamond"), 2);
        Player player = playerHolding(h, egg);
        h.assertTrue(egg.getHoverName().getString().equals("Diamond Sheep Spawn Egg"), "named for its sheep, was " + egg.getHoverName().getString());
        BlockPos floor = h.absolutePos(new BlockPos(2, 0, 2));
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(floor), net.minecraft.core.Direction.UP, floor, false);
        var result = egg.useOn(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        h.assertTrue(result.consumesAction(), "the egg is used, got " + result);
        var spawned = h.getLevel().getEntitiesOfClass(Sheep.class, new net.minecraft.world.phys.AABB(floor.above()).inflate(1));
        h.assertTrue(spawned.size() == 1, "one sheep spawns, got " + spawned.size());
        Sheep sheep = spawned.get(0);
        int uses = SheepResourceRegistry.server().byId(BarelyFunctionalContraptions.id("diamond")).orElseThrow().effectiveInfusionUses();
        h.assertTrue(SheepInfusionEvents.getInfusion(sheep).resource().map(BarelyFunctionalContraptions.id("diamond")::equals).orElse(false), "it comes infused with Diamond");
        h.assertTrue(SheepInfusionEvents.getInfusion(sheep).usesRemaining() == uses, "for its full shearings, has " + SheepInfusionEvents.getInfusion(sheep).usesRemaining());
        h.assertTrue(egg.getCount() == 1, "one egg used");

        var lamb = com.jax3.barelyfunctionalcontraptions.sheep.items.ResourceSheepSpawnEggItem.spawnLamb(h.getLevel(), player, sheep, egg);
        h.assertTrue(lamb.isPresent() && lamb.get().isBaby(), "used on a sheep it gives a lamb");
        h.assertTrue(SheepInfusionEvents.getInfusion(lamb.get()).resource().map(BarelyFunctionalContraptions.id("diamond")::equals).orElse(false), "and the lamb is infused too");
        h.succeed();
    }
}
