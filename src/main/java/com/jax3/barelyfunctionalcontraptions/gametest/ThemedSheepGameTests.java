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

/** GameTests: Themed sheep: their looks and behaviours. Registered in {@link ModGameTests}. */
final class ThemedSheepGameTests {
    private ThemedSheepGameTests() {}

    static void themedSheep(GameTestHelper h) {
        var registry = SheepResourceRegistry.server();
        java.util.Map<String, List<Feature>> expected = new java.util.LinkedHashMap<>();
        expected.put("hay", List.of());
        expected.put("snow", List.of());
        expected.put("wither", List.of(Feature.EXTRA_HEADS));
        expected.put("dragon", List.of(Feature.WINGS));
        expected.put("glow_ink", List.of(Feature.GLOWING));
        expected.put("skeleton", List.of(Feature.BONES));
        expected.put("wither_skeleton", List.of(Feature.BONES));
        expected.put("spider", List.of(Feature.EXTRA_LEGS, Feature.GLOWING_EYES));
        expected.put("warden", List.of(Feature.SCULK));
        expected.put("blaze", List.of(Feature.ON_FIRE));
        expected.put("ghast", List.of(Feature.TENTACLES));
        expected.put("tide", List.of(Feature.FINS));
        expected.put("explosive", List.of(Feature.FUSE));
        expected.put("energy", List.of(Feature.CHARGED));
        expected.put("magnet", List.of(Feature.MAGNET));
        expected.put("quantum", List.of(Feature.QUANTUM));
        expected.forEach((name, features) -> {
            SheepResource resource = registry.byId(BarelyFunctionalContraptions.id(name)).orElseThrow(() -> new AssertionError("missing themed sheep " + name));
            for (var feature : features) {
                h.assertTrue(resource.appearance().has(feature), name + " should have " + feature.getSerializedName() + ", has " + resource.appearance().features());
            }
        });
        h.assertTrue(registry.byId(BarelyFunctionalContraptions.id("hay")).orElseThrow().appearance().woolTexture().isPresent(), "hay sheep use the hay-bale fleece");
        h.assertTrue(registry.byFeedingItem(new ItemStack(Items.NETHER_STAR)).map(r -> r.id().getPath()).orElse("").equals("wither"), "nether stars make a Wither sheep");
        h.assertTrue(registry.byId(BarelyFunctionalContraptions.id("wither")).orElseThrow().separation().primary().create().is(Items.NETHER_STAR), "Wither wool separates into nether stars");
        // Resources without an appearance block (the original 14) are unchanged.
        h.assertTrue(registry.byId(IRON).orElseThrow().appearance().isEmpty(), "iron has no extra features");
        h.succeed();
    }

    /** It draws loose amethyst shards in from a couple of blocks away into its fleece, but leaves items that can't be picked up yet. */
    static void magnetSheepPulls(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(6, 0, 6))) h.setBlock(p, Blocks.STONE);
        Sheep sheep = sheepAt(h, new BlockPos(3, 1, 3), MAGNET);
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.entity.MagnetSheep.isMagnetSheep(sheep), "it's a Magnet sheep");
        h.assertTrue(SheepResourceRegistry.server().byFeedingItem(new ItemStack(Items.LODESTONE)).map(r -> r.id().equals(MAGNET)).orElse(false),
                "a Lodestone is what makes a Magnet sheep");
        looseItem(h, new net.minecraft.world.phys.Vec3(1.5, 1.1, 3.5), new ItemStack(Items.AMETHYST_SHARD, 5), 0);
        looseItem(h, new net.minecraft.world.phys.Vec3(5.5, 1.1, 3.5), new ItemStack(Items.DIRT, 3), 6000);
        h.succeedWhen(() -> {
            h.assertTrue(com.jax3.barelyfunctionalcontraptions.entity.MagnetSheep.itemCount(sheep) == 5, "it takes the 5 amethyst shards in, holds "
                    + com.jax3.barelyfunctionalcontraptions.entity.MagnetSheep.bag(sheep));
            h.assertTrue(loose(h, sheep, Items.AMETHYST_SHARD) == 0, "none left on the ground");
            h.assertTrue(loose(h, sheep, Items.DIRT) == 3, "dirt that can't be picked up yet stays where it is");
        });
    }

    /** Shearing gives its wool and everything in its fleece, and empties it. */
    static void magnetSheepSheared(GameTestHelper h) {
        Sheep sheep = sheepAt(h, new BlockPos(3, 1, 3), MAGNET);
        com.jax3.barelyfunctionalcontraptions.entity.MagnetSheep.add(sheep, new ItemStack(Items.COBBLESTONE, 70));
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.entity.MagnetSheep.bag(sheep).size() == 2, "70 cobblestone take two stacks");
        List<ItemStack> drops = ((net.neoforged.neoforge.common.IShearable) sheep).onSheared(null, new ItemStack(Items.SHEARS), h.getLevel(), sheep.blockPosition());
        int cobble = drops.stream().filter(s -> s.is(Items.COBBLESTONE)).mapToInt(ItemStack::getCount).sum();
        h.assertTrue(cobble == 70, "shearing gives the 70 cobblestone, got " + drops);
        h.assertTrue(drops.stream().anyMatch(s -> s.is(com.jax3.barelyfunctionalcontraptions.registry.ModItems.RESOURCE_WOOL.get())), "and its wool");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.entity.MagnetSheep.bag(sheep).isEmpty(), "its fleece is empty after");
        h.succeed();
    }

    /** Naturally spawning sheep in forests and taigas are Wood sheep at woodSheepChance (0.2); nowhere else, and not from eggs. */
    static void woodSheepInForests(GameTestHelper h) {
        var biomes = h.getLevel().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME);
        var forest = biomes.getOrThrow(net.minecraft.world.level.biome.Biomes.FOREST);
        var taiga = biomes.getOrThrow(net.minecraft.world.level.biome.Biomes.TAIGA);
        var plains = biomes.getOrThrow(net.minecraft.world.level.biome.Biomes.PLAINS);
        var natural = net.minecraft.world.entity.EntitySpawnReason.NATURAL;
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.entity.SheepNaturalSpawns.isWoodSheep(forest, natural, 0.1), "a forest sheep rolling 0.1 is a Wood sheep");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.entity.SheepNaturalSpawns.isWoodSheep(taiga, net.minecraft.world.entity.EntitySpawnReason.CHUNK_GENERATION, 0.1), "so is a taiga sheep made with the world");
        h.assertFalse(com.jax3.barelyfunctionalcontraptions.entity.SheepNaturalSpawns.isWoodSheep(forest, natural, 0.5), "rolling 0.5 it stays plain");
        h.assertFalse(com.jax3.barelyfunctionalcontraptions.entity.SheepNaturalSpawns.isWoodSheep(plains, natural, 0.0), "plains sheep are never Wood sheep");
        h.assertFalse(com.jax3.barelyfunctionalcontraptions.entity.SheepNaturalSpawns.isWoodSheep(forest, net.minecraft.world.entity.EntitySpawnReason.SPAWN_ITEM_USE, 0.0), "nor are sheep from eggs");
        h.succeed();
    }

    /** Stone sheep appear on a stone floor under a roof, not under the sky or on grass, and stop at caveSheepMaxNearby. */
    static void stoneSheepInCaves(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(6, 0, 6))) h.setBlock(p, Blocks.STONE);
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 3, 0), new BlockPos(3, 3, 6))) h.setBlock(p, Blocks.DEEPSLATE); // a roof over the west half
        h.setBlock(new BlockPos(5, 0, 5), Blocks.GRASS_BLOCK);
        boolean[] done = {false};
        h.succeedWhen(() -> { // waits for the sky light to settle under the roof, then checks everything once
            if (done[0]) return;
            var level = h.getLevel();
            BlockPos cave = h.absolutePos(new BlockPos(1, 1, 3));
            h.assertTrue(com.jax3.barelyfunctionalcontraptions.entity.SheepNaturalSpawns.isCaveSpot(level, cave), "stone floor under a roof is a cave spot");
            done[0] = true;
            h.assertFalse(com.jax3.barelyfunctionalcontraptions.entity.SheepNaturalSpawns.isCaveSpot(level, h.absolutePos(new BlockPos(5, 1, 3))), "under the sky it isn't");
            h.assertFalse(com.jax3.barelyfunctionalcontraptions.entity.SheepNaturalSpawns.isCaveSpot(level, h.absolutePos(new BlockPos(5, 1, 5))), "nor on grass");
            int old = ModConfigs.SERVER.caveSheepMaxNearby.get();
            try {
                int near = com.jax3.barelyfunctionalcontraptions.entity.SheepNaturalSpawns.stoneSheepNear(level, cave);
                ModConfigs.SERVER.caveSheepMaxNearby.set(Math.min(32, near + 1));
                int spawned = com.jax3.barelyfunctionalcontraptions.entity.SheepNaturalSpawns.trySpawnCaveSheep(level, cave);
                h.assertTrue(spawned == 1, "with room for one more, one Stone sheep spawns, got " + spawned);
                h.assertTrue(com.jax3.barelyfunctionalcontraptions.entity.SheepNaturalSpawns.trySpawnCaveSheep(level, cave) == 0, "then it's crowded and no more come");
            } finally {
                ModConfigs.SERVER.caveSheepMaxNearby.set(old);
            }
            var sheep = level.getEntitiesOfClass(Sheep.class, new net.minecraft.world.phys.AABB(cave).inflate(1));
            h.assertTrue(sheep.size() == 1, "one sheep in the cave, got " + sheep.size());
            var infusion = SheepInfusionEvents.getInfusion(sheep.get(0));
            h.assertTrue(infusion.resource().map(BarelyFunctionalContraptions.id("stone")::equals).orElse(false), "it's a Stone sheep, got " + infusion.resource());
            h.assertTrue(infusion.usesRemaining() == SheepInfusionEvents.infusionUses(sheep.get(0), SheepResourceRegistry.server().byId(BarelyFunctionalContraptions.id("stone")).orElseThrow()),
                    "infused for its full shearings, has " + infusion.usesRemaining());
        });
    }

    /** Vacuum sheep, wool and spawn eggs saved before the rename load as Magnet ones. */
    static void vacuumLoadsAsMagnet(GameTestHelper h) {
        var vacuum = BarelyFunctionalContraptions.id("vacuum");
        var magnet = BarelyFunctionalContraptions.id("magnet");
        var ops = h.getLevel().registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE);
        var saved = com.google.gson.JsonParser.parseString("{\"resource\":\"" + vacuum + "\",\"uses_remaining\":40}");
        var infusion = SheepInfusion.CODEC.codec().parse(ops, saved).getOrThrow();
        h.assertTrue(infusion.resource().map(magnet::equals).orElse(false), "a saved Vacuum infusion loads as Magnet, got " + infusion.resource());
        h.assertTrue(infusion.usesRemaining() == 40, "keeping its uses, got " + infusion.usesRemaining());
        h.assertTrue(SheepResourceRegistry.server().byId(vacuum).map(r -> r.id().equals(magnet)).orElse(false), "the old id finds the Magnet sheep");
        Sheep sheep = h.spawn(Vanilla.SHEEP, new BlockPos(1, 1, 1));
        SheepInfusionEvents.setInfusion(sheep, SheepInfusion.NONE.withResource(vacuum, 40));
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.entity.MagnetSheep.isMagnetSheep(sheep), "a sheep still holding the old id is a Magnet sheep");
        var egg = com.jax3.barelyfunctionalcontraptions.item.ResourceSheepSpawnEggItem.create(vacuum, 1);
        var item = ItemStack.CODEC.parse(ops, ItemStack.CODEC.encodeStart(ops, egg).getOrThrow()).getOrThrow();
        h.assertTrue(magnet.equals(item.get(com.jax3.barelyfunctionalcontraptions.registry.ModDataComponents.SHEEP_RESOURCE.get())),
                "a saved Vacuum spawn egg loads as a Magnet one");
        h.succeed();
    }

    /** With a full fleece, one more item makes it flip everything out, and it rests from pulling. */
    static void magnetSheepFlips(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(6, 0, 6))) h.setBlock(p, Blocks.STONE);
        Sheep sheep = sheepAt(h, new BlockPos(3, 1, 3), MAGNET);
        int stacks = com.jax3.barelyfunctionalcontraptions.entity.MagnetSheep.bagStacks();
        h.runAfterDelay(2, () -> {
            com.jax3.barelyfunctionalcontraptions.entity.MagnetSheep.add(sheep, new ItemStack(Items.COBBLESTONE, 64 * stacks));
            h.assertTrue(com.jax3.barelyfunctionalcontraptions.entity.MagnetSheep.fullness(sheep) == 1F, "its fleece is full");
            // The item and the pull in the same tick, so no other test's Magnet sheep can take it first.
            looseItem(h, sheep.position().subtract(net.minecraft.world.phys.Vec3.atLowerCornerOf(h.absolutePos(BlockPos.ZERO))).add(0, 0.4, 0),
                    new ItemStack(Items.COBBLESTONE, 1), 0);
            com.jax3.barelyfunctionalcontraptions.entity.MagnetSheep.pull(h.getLevel(), sheep);
            h.assertTrue(com.jax3.barelyfunctionalcontraptions.entity.MagnetSheep.bag(sheep).isEmpty(), "it flipped its fleece empty, holds "
                    + com.jax3.barelyfunctionalcontraptions.entity.MagnetSheep.bag(sheep).size() + " stacks");
            h.assertTrue(loose(h, sheep, Items.COBBLESTONE) == 64 * stacks + 1, "everything is on the ground: " + loose(h, sheep, Items.COBBLESTONE));
            h.assertTrue(com.jax3.barelyfunctionalcontraptions.entity.MagnetSheep.isResting(sheep, h.getLevel().getGameTime()), "and it rests from pulling");
            h.succeed();
        });
    }

    /** Killed, it drops what was in its fleece. */
    static void magnetSheepDies(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(6, 0, 6))) h.setBlock(p, Blocks.STONE);
        Sheep sheep = sheepAt(h, new BlockPos(3, 1, 3), MAGNET);
        com.jax3.barelyfunctionalcontraptions.entity.MagnetSheep.add(sheep, new ItemStack(Items.REDSTONE, 12));
        sheep.kill(h.getLevel());
        h.succeedWhen(() -> h.assertTrue(loose(h, sheep, Items.REDSTONE) == 12, "its 12 redstone drop, found " + loose(h, sheep, Items.REDSTONE)));
    }

    static void glowingSheepLight(GameTestHelper h) {
        BlockPos rel = new BlockPos(2, 1, 2);
        Sheep sheep = sheepAt(h, rel, BarelyFunctionalContraptions.id("glow_ink"));
        BlockPos at = h.absolutePos(rel);
        var glow = com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.SHEEP_GLOW.get();
        h.runAfterDelay(com.jax3.barelyfunctionalcontraptions.entity.SheepFeatureEvents.GLOW_PLACE_TICKS * 2, () -> {
            h.assertTrue(h.getLevel().getBlockState(at).is(glow), "a glowing sheep lights the block it stands in, found " + h.getLevel().getBlockState(at));
            // The light itself is worked out on the light engine's own thread, which can fall behind on a busy test server.
            waitFor(h, 60, () -> h.getLevel().getBrightness(net.minecraft.world.level.LightLayer.BLOCK, at) == com.jax3.barelyfunctionalcontraptions.block.SheepGlowBlock.LIGHT_LEVEL,
                    () -> "the light is level 12, got " + h.getLevel().getBrightness(net.minecraft.world.level.LightLayer.BLOCK, at), () -> {
                // Sheared: no more glow, and the light goes out on its next check.
                sheep.setSheared(true);
                h.runAfterDelay(com.jax3.barelyfunctionalcontraptions.block.SheepGlowBlock.CHECK_TICKS + 2, () -> {
                    h.assertTrue(h.getLevel().getBlockState(at).isAir(), "the light goes out once the sheep is sheared, found " + h.getLevel().getBlockState(at));
                    h.succeed();
                });
            });
        });
    }

    static void melonSliceSkin(GameTestHelper h) {
        var skinAttachment = com.jax3.barelyfunctionalcontraptions.registry.ModAttachments.SHEEP_SKIN;
        java.util.UUID id = SheepInfusionEvents.MELON_SKIN_PLAYER;
        // Anyone else's Melon Slice does nothing and isn't eaten.
        Sheep sheep = sheep(h);
        Player stranger = playerHolding(h, new ItemStack(Items.MELON_SLICE, 3));
        feed(stranger, sheep);
        h.assertTrue(!sheep.hasData(skinAttachment) || sheep.getData(skinAttachment).profile().isEmpty(), "only that player can give the skin");
        h.assertFalse(SheepInfusionEvents.isMelonSheep(sheep), "not a melon sheep yet");
        h.assertTrue(stranger.getMainHandItem().getCount() == 3, "another player's slice isn't eaten, left " + stranger.getMainHandItem().getCount());
        // That player's Melon Slice gives the sheep their skin and head, and is eaten.
        Player player = playerHolding(h, new ItemStack(Items.MELON_SLICE, 3));
        player.setUUID(id);
        feed(player, sheep);
        var skin = sheep.getData(skinAttachment).profile();
        h.assertTrue(skin.isPresent() && skin.get().partialProfile().id().equals(id), "the sheep wears " + id + ", got " + skin);
        h.assertTrue(player.getMainHandItem().getCount() == 2, "one slice is eaten, left " + player.getMainHandItem().getCount());
        h.assertTrue(SheepInfusionEvents.isMelonSheep(sheep), "it is now a melon sheep (melon fleece)");
        h.assertTrue(!SheepInfusionEvents.getInfusion(sheep).isInfused(), "a melon slice is only a look, not an infusion");
        // A sheep that already has the skin doesn't eat another.
        feed(player, sheep);
        h.assertTrue(player.getMainHandItem().getCount() == 2, "no second slice is eaten, left " + player.getMainHandItem().getCount());
        // Player Heads don't change the skin any more.
        Sheep other = sheepAt(h, new BlockPos(1, 1, 1), null);
        feed(playerHolding(h, new ItemStack(Items.PLAYER_HEAD)), other);
        h.assertTrue(!other.hasData(skinAttachment) || other.getData(skinAttachment).profile().isEmpty(), "a Player Head does nothing");
        // The skin is saved with the sheep.
        var saved = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, h.getLevel().registryAccess());
        sheep.saveWithoutId(saved);
        Sheep copy = Vanilla.SHEEP.create(h.getLevel(), net.minecraft.world.entity.EntitySpawnReason.LOAD);
        copy.load(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, h.getLevel().registryAccess(), saved.buildResult()));
        h.assertTrue(copy.getData(skinAttachment).profile().map(p -> p.partialProfile().id().equals(id)).orElse(false), "the skin survives saving and loading");
        h.succeed();
    }

    static void themedAdvancements(GameTestHelper h) {
        var server = h.getLevel().getServer();
        for (String name : List.of("hay", "snow", "wither", "dragon", "glow_ink", "skeleton", "wither_skeleton", "spider", "warden", "blaze", "ghast", "tide", "explosive", "energy", "magnet", "quantum")) {
            var adv = server.getAdvancements().get(BarelyFunctionalContraptions.id("contraptions/sheep/" + name));
            h.assertTrue(adv != null && adv.value().parent().map(BarelyFunctionalContraptions.id("contraptions/infuse_sheep")::equals).orElse(false),
                    "themed advancement " + name + " is loaded under Infuse a Sheep");
        }
        var every = server.getAdvancements().get(BarelyFunctionalContraptions.id("contraptions/every_wool"));
        h.assertTrue(every != null && every.value().criteria().size() == 30, "the every-wool challenge has one criterion per built-in wool");
        h.assertTrue(every.value().criteria().keySet().containsAll(SheepResourceRegistry.server().all().stream()
                .filter(r -> r.id().getNamespace().equals(BarelyFunctionalContraptions.MOD_ID)).map(r -> r.id().getPath()).toList()), "every built-in resource is in the challenge");

        var player = new net.minecraft.server.level.ServerPlayer(server, h.getLevel(),
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "adv-sheep-test"), net.minecraft.server.level.ClientInformation.createDefault()) {
            @Override
            public void sendSystemMessage(net.minecraft.network.chat.Component message, boolean overlay) {}
        };
        player.setPos(net.minecraft.world.phys.Vec3.atCenterOf(h.absolutePos(new BlockPos(3, 1, 3))));
        com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.onInfused(player, SheepResourceRegistry.server().byId(BarelyFunctionalContraptions.id("wither")).orElseThrow());
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.isDone(player, "contraptions/infuse_sheep"), "infusing grants Wool You Look at That");
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.isDone(player, "contraptions/sheep/wither"), "a Nether Star grants Three Heads Are Better Than One");
        h.assertFalse(com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements.isDone(player, "contraptions/sheep/dragon"), "but not the dragon one");
        // Each criterion is met by picking up that resource's wool (the trigger checks the item that changed), and only that.
        java.util.function.Function<String, ItemStack> wool = name -> {
            ItemStack stack = new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.RESOURCE_WOOL.get());
            stack.set(com.jax3.barelyfunctionalcontraptions.registry.ModDataComponents.SHEEP_RESOURCE.get(), BarelyFunctionalContraptions.id(name));
            return stack;
        };
        for (var entry : every.value().criteria().entrySet()) {
            var criterion = entry.getValue();
            h.assertTrue(McTest.inventoryChangeMatches(criterion, player.getInventory(), wool.apply(entry.getKey())), entry.getKey() + " wool is recognised");
            String other = entry.getKey().equals("iron") ? "gold" : "iron";
            h.assertFalse(McTest.inventoryChangeMatches(criterion, player.getInventory(), wool.apply(other)), entry.getKey() + " isn't met by " + other + " wool");
        }
        h.succeed();
    }

    static void ghastSheepScale(GameTestHelper h) {
        Sheep ghast = sheepAt(h, new BlockPos(2, 1, 2), BarelyFunctionalContraptions.id("ghast"));
        float plainWidth = Vanilla.SHEEP.getWidth();
        int wait = com.jax3.barelyfunctionalcontraptions.entity.SheepFeatureEvents.GLOW_PLACE_TICKS * 2;
        h.runAfterDelay(wait, () -> {
            h.assertTrue(Math.abs(ghast.getScale() - 2.0F) < 1.0E-4, "a Ghast sheep is twice the size, scale " + ghast.getScale());
            h.assertTrue(Math.abs(ghast.getBbWidth() - plainWidth * 2) < 1.0E-3, "its hitbox doubles too, width " + ghast.getBbWidth());
            // Shearing doesn't shrink it; losing the infusion does.
            ghast.setSheared(true);
            SheepInfusionEvents.setInfusion(ghast, SheepInfusion.NONE);
            h.runAfterDelay(wait, () -> {
                h.assertTrue(Math.abs(ghast.getScale() - 1.0F) < 1.0E-4, "back to normal size once the infusion is gone, scale " + ghast.getScale());
                h.assertTrue(ghast.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SCALE)
                        .getModifier(com.jax3.barelyfunctionalcontraptions.entity.SheepFeatureEvents.SCALE_MODIFIER) == null, "the modifier is removed");
                h.succeed();
            });
        });
    }

    static void ghastSheepSounds(GameTestHelper h) {
        Sheep ghast = sheepAt(h, new BlockPos(1, 1, 1), BarelyFunctionalContraptions.id("ghast"));
        Sheep plain = sheepAt(h, new BlockPos(3, 1, 3), null);
        java.util.function.BiFunction<Sheep, net.minecraft.sounds.SoundEvent, Identifier> play = (sheep, sound) -> {
            var event = new net.neoforged.neoforge.event.PlayLevelSoundEvent.AtPosition(h.getLevel(), sheep.position(),
                    net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), net.minecraft.sounds.SoundSource.NEUTRAL, 1.0F, 1.0F);
            com.jax3.barelyfunctionalcontraptions.entity.SheepFeatureEvents.onSound(event);
            return event.getSound().value().location();
        };
        h.assertTrue(play.apply(ghast, net.minecraft.sounds.SoundEvents.SHEEP_AMBIENT).equals(net.minecraft.sounds.SoundEvents.GHAST_SCREAM.location()), "a Ghast sheep's bleat is the ghast's scream");
        h.assertTrue(play.apply(ghast, net.minecraft.sounds.SoundEvents.SHEEP_HURT).equals(net.minecraft.sounds.SoundEvents.GHAST_HURT.location()), "it hurts like a ghast");
        h.assertTrue(play.apply(ghast, net.minecraft.sounds.SoundEvents.SHEEP_DEATH).equals(net.minecraft.sounds.SoundEvents.GHAST_DEATH.location()), "it dies like a ghast");
        h.assertTrue(play.apply(plain, net.minecraft.sounds.SoundEvents.SHEEP_AMBIENT).equals(net.minecraft.sounds.SoundEvents.SHEEP_AMBIENT.location()), "a plain sheep still bleats");
        // Sheared, it keeps its voice.
        ghast.setSheared(true);
        h.assertTrue(play.apply(ghast, net.minecraft.sounds.SoundEvents.SHEEP_AMBIENT).equals(net.minecraft.sounds.SoundEvents.GHAST_SCREAM.location()), "a sheared Ghast sheep still screams");
        // The "screaming" feature on its own gives the screaming goat's sounds; listed sounds win over it.
        var screaming = new com.jax3.barelyfunctionalcontraptions.resource.SheepAppearance(Optional.empty(), List.of(Feature.SCREAMING), 0xFFFFFF, 1.0, Optional.empty(),
                com.jax3.barelyfunctionalcontraptions.resource.SheepAppearance.Sounds.NONE, false, Optional.empty());
        var replaced = com.jax3.barelyfunctionalcontraptions.entity.SheepFeatureEvents.replacement(screaming, net.minecraft.sounds.SoundEvents.SHEEP_HURT);
        h.assertTrue(replaced.isPresent() && replaced.get().value() == net.minecraft.sounds.SoundEvents.GOAT_SCREAMING_HURT, "screaming = screaming goat, got " + replaced);
        h.succeed();
    }

    /** A Tide sheep at the bottom of a pool never runs out of air (a plain one does). */
    static void tideBreathes(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 1, 0), new BlockPos(6, 4, 4))) h.setBlock(p, Blocks.STONE);
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(1, 2, 1), new BlockPos(5, 4, 3))) h.setBlock(p, Blocks.WATER);
        Sheep tide = sheepAt(h, new BlockPos(2, 2, 2), BarelyFunctionalContraptions.id("tide"));
        Sheep plain = sheepAt(h, new BlockPos(4, 2, 2), null);
        h.runAfterDelay(120, () -> {
            h.assertTrue(tide.getAirSupply() > tide.getMaxAirSupply() - 10, "the Tide sheep has its air: " + tide.getAirSupply());
            h.assertTrue(plain.getAirSupply() < plain.getMaxAirSupply() - 60, "a plain one is running out: " + plain.getAirSupply());
            h.succeed();
        });
    }

    /**
     * Flint and steel lights an Explosive sheep's fuse: it hisses for FUSE_TICKS, then pops. The pop blows its fleece
     * off as Explosive Wool (using up an infusion use, as shearing does), breaks no blocks and doesn't hurt it.
     *
     * <p>Everything is checked on the tick it pops, not a few ticks later: a popped Explosive sheep regrows its wool
     * on its own (a 1 in explosiveRegrowSeconds chance once a second), so a check even 5 ticks after the pop found it
     * woolly again about once in 80 runs. The fuse burns down by game time and the pop happens in the level tick,
     * before the test ticks, so on tick FUSE_TICKS it has just popped and no sheep tick has run since.</p>
     */
    static void explosiveSheepPops(GameTestHelper h) {
        var explosive = BarelyFunctionalContraptions.id("explosive");
        h.assertTrue(SheepResourceRegistry.server().byFeedingItem(new ItemStack(Items.TNT)).map(r -> r.id().equals(explosive)).orElse(false), "TNT makes an Explosive sheep");
        h.assertTrue(SheepResourceRegistry.server().byId(explosive).orElseThrow().separation().primary().create().is(Items.GUNPOWDER), "its wool separates into Gunpowder");
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(4, 0, 4))) h.setBlock(p, Blocks.STONE);
        h.setBlock(new BlockPos(3, 1, 2), Blocks.GLASS);
        Sheep sheep = sheepAt(h, new BlockPos(2, 1, 2), explosive);
        int uses = SheepInfusionEvents.getInfusion(sheep).usesRemaining();
        float health = sheep.getHealth();
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.entity.ExplosiveSheep.hasFuse(sheep), "a grown, unsheared Explosive sheep has a fuse");
        Player player = playerHolding(h, new ItemStack(Items.FLINT_AND_STEEL));
        player.interactOn(sheep, InteractionHand.MAIN_HAND, sheep.position());
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.entity.ExplosiveSheep.isLit(sheep), "flint and steel lights it");
        h.assertTrue(player.getMainHandItem().getDamageValue() == 1, "and wears the flint and steel");
        h.assertTrue(!sheep.isSheared(), "it doesn't go off at once");
        int fuse = com.jax3.barelyfunctionalcontraptions.entity.ExplosiveSheep.FUSE_TICKS;
        h.runAfterDelay(fuse - 1, () -> {
            h.assertTrue(com.jax3.barelyfunctionalcontraptions.entity.ExplosiveSheep.isLit(sheep) && !sheep.isSheared(),
                    "it is still hissing on tick " + (fuse - 1));
        });
        h.runAfterDelay(fuse, () -> {
            h.assertTrue(sheep.isSheared(), "it popped its fleece off on tick " + fuse);
            h.assertTrue(!com.jax3.barelyfunctionalcontraptions.entity.ExplosiveSheep.isLit(sheep), "its fuse is spent");
            var wool = h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(h.absolutePos(new BlockPos(2, 1, 2))).inflate(4),
                    e -> e.getItem().is(ModItems.RESOURCE_WOOL.get()));
            h.assertTrue(!wool.isEmpty() && wool.stream().allMatch(e -> explosive.equals(com.jax3.barelyfunctionalcontraptions.item.ResourceWoolItem.getResourceId(e.getItem()))),
                    "it dropped Explosive Wool");
            h.assertTrue(SheepInfusionEvents.getInfusion(sheep).usesRemaining() == uses - 1, "and used up one infusion use, as shearing does");
            h.assertBlockPresent(Blocks.GLASS, new BlockPos(3, 1, 2));
            h.assertTrue(sheep.isAlive() && sheep.getHealth() == health, "it isn't hurt");
            h.succeed();
        });
    }

    /** Fire lights it, and the pop puts the fire out; a sheared Explosive sheep has no fuse to light. */
    static void explosiveSheepFire(GameTestHelper h) {
        var explosive = BarelyFunctionalContraptions.id("explosive");
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(4, 0, 4))) h.setBlock(p, Blocks.STONE);
        Sheep burning = sheepAt(h, new BlockPos(1, 1, 1), explosive);
        burning.igniteForSeconds(10);
        Sheep sheared = sheepAt(h, new BlockPos(3, 1, 3), explosive);
        sheared.setSheared(true);
        h.assertTrue(!com.jax3.barelyfunctionalcontraptions.entity.ExplosiveSheep.light(sheared), "a sheared one can't be lit");
        h.runAfterDelay(10, () -> h.assertTrue(com.jax3.barelyfunctionalcontraptions.entity.ExplosiveSheep.isLit(burning)
                || burning.isSheared(), "fire lit it"));
        h.succeedWhen(() -> {
            h.assertTrue(burning.isSheared(), "it popped");
            h.assertTrue(!burning.isOnFire(), "and the pop put its fire out");
        });
    }

    /**
     * A sheared Explosive sheep grows its wool back on its own, without grass (about every explosiveRegrowSeconds; set
     * to 1 here so the test is quick); a sheared Iron sheep on stone doesn't.
     */
    static void explosiveRegrows(GameTestHelper h) {
        var setting = ModConfigs.SERVER.explosiveRegrowSeconds;
        int old = setting.get();
        setting.set(1);
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 1, 0), new BlockPos(6, 1, 6))) h.setBlock(p, Blocks.STONE);
        Sheep explosive = sheepAt(h, new BlockPos(2, 2, 2), BarelyFunctionalContraptions.id("explosive"));
        Sheep iron = sheepAt(h, new BlockPos(4, 2, 4), IRON);
        explosive.setSheared(true);
        iron.setSheared(true);
        h.runAfterDelay(100, () -> {
            setting.set(old);
            h.assertTrue(!explosive.isSheared(), "the Explosive sheep regrew its wool on its own");
            h.assertTrue(iron.isSheared(), "an Iron sheep on stone didn't");
            h.succeed();
        });
    }

    /**
     * An Energy sheep drains the charged Hume Energy Cube next to it and charges, wirelessly, a Wool Packer 5 blocks
     * away; not one 12 blocks away, and never another cube (in charge range, but cubes are what it drains).
     */
    static void energySheepCharges(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 1, 0), new BlockPos(20, 1, 6))) h.setBlock(p, Blocks.STONE);
        h.setBlock(new BlockPos(3, 2, 3), ModBlocks.HUME_ENERGY_CUBE.get());
        var cube = h.getBlockEntity(new BlockPos(3, 2, 3), com.jax3.barelyfunctionalcontraptions.blockentity.EnergyCubeBlockEntity.class);
        cube.storage().set((int) cube.storage().getCapacityAsLong());
        long full = cube.storage().getAmountAsLong();
        h.setBlock(new BlockPos(8, 2, 3), ModBlocks.HUME_ENERGY_CUBE.get());
        var other = h.getBlockEntity(new BlockPos(8, 2, 3), com.jax3.barelyfunctionalcontraptions.blockentity.EnergyCubeBlockEntity.class);
        h.setBlock(new BlockPos(9, 2, 1), ModBlocks.WOOL_PACKER.get());
        h.setBlock(new BlockPos(16, 2, 3), ModBlocks.WOOL_PACKER.get());
        var near = h.getBlockEntity(new BlockPos(9, 2, 1), com.jax3.barelyfunctionalcontraptions.blockentity.WoolPackerBlockEntity.class);
        var far = h.getBlockEntity(new BlockPos(16, 2, 3), com.jax3.barelyfunctionalcontraptions.blockentity.WoolPackerBlockEntity.class);
        Sheep sheep = sheepAt(h, new BlockPos(4, 2, 3), BarelyFunctionalContraptions.id("energy"));
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.entity.EnergySheep.isEnergySheep(sheep), "a Hume Energy Cube makes an Energy sheep");
        h.succeedWhen(() -> {
            h.assertTrue(cube.storage().getAmountAsLong() < full, "it drained the cube next to it");
            h.assertTrue(near.getEnergyHandler().getAmountAsLong() > 0, "it charged the packer 5 blocks away");
            h.assertTrue(far.getEnergyHandler().getAmountAsLong() == 0, "not the one 12 blocks away");
            h.assertTrue(other.storage().getAmountAsLong() == 0, "and it never charges a cube");
        });
    }

    /** Like a Glow Ink sheep it lights the block it stands in, as brightly as its charge: 15 full, 8 half, none empty. */
    static void energySheepGlows(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 1, 0), new BlockPos(12, 1, 4))) h.setBlock(p, Blocks.STONE);
        int capacity = com.jax3.barelyfunctionalcontraptions.entity.EnergySheep.capacity();
        int[][] cases = {{2, capacity, 15}, {6, capacity / 2, 8}, {10, 0, 0}};
        for (int[] c : cases) {
            Sheep sheep = sheepAt(h, new BlockPos(c[0], 2, 2), BarelyFunctionalContraptions.id("energy"));
            com.jax3.barelyfunctionalcontraptions.entity.EnergySheep.setCharge(sheep, c[1]);
        }
        h.succeedWhen(() -> {
            for (int[] c : cases) {
                // The light it places in its own block (its neighbours' light spills over, so not the block's brightness).
                var state = h.getBlockState(new BlockPos(c[0], 2, 2));
                int level = state.is(ModBlocks.SHEEP_GLOW.get()) ? state.getValue(com.jax3.barelyfunctionalcontraptions.block.SheepGlowBlock.LEVEL) : 0;
                h.assertTrue(level == c[2], "an Energy sheep holding " + c[1] + " FE lights its block at " + c[2] + ", got " + level);
            }
            // And it really is light: the full one's block is at 15.
            h.assertTrue(h.getLevel().getBrightness(net.minecraft.world.level.LightLayer.BLOCK, h.absolutePos(new BlockPos(2, 2, 2))) == 15, "the full one's block is lit at 15");
        });
    }

    /** Right-clicked with the wrench it pauses (draining nothing, keeping its charge); again, and it runs. */
    static void energySheepPauses(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 1, 0), new BlockPos(8, 1, 6))) h.setBlock(p, Blocks.STONE);
        h.setBlock(new BlockPos(3, 2, 3), ModBlocks.HUME_ENERGY_CUBE.get());
        var cube = h.getBlockEntity(new BlockPos(3, 2, 3), com.jax3.barelyfunctionalcontraptions.blockentity.EnergyCubeBlockEntity.class);
        cube.storage().set((int) cube.storage().getCapacityAsLong());
        long full = cube.storage().getAmountAsLong();
        Sheep sheep = sheepAt(h, new BlockPos(4, 2, 3), BarelyFunctionalContraptions.id("energy"));
        Player player = playerHolding(h, new ItemStack(com.jax3.barelyfunctionalcontraptions.registry.ModItems.WRENCH.get()));
        player.interactOn(sheep, InteractionHand.MAIN_HAND, sheep.position());
        h.assertTrue(com.jax3.barelyfunctionalcontraptions.entity.EnergySheep.isPaused(sheep), "the wrench pauses it");
        h.runAfterDelay(30, () -> {
            h.assertTrue(cube.storage().getAmountAsLong() == full, "paused, it drains nothing");
            player.interactOn(sheep, InteractionHand.MAIN_HAND, sheep.position());
            h.assertTrue(!com.jax3.barelyfunctionalcontraptions.entity.EnergySheep.isPaused(sheep), "the wrench again starts it");
            h.succeedWhen(() -> h.assertTrue(cube.storage().getAmountAsLong() < full, "running again, it drains the cube"));
        });
    }

    /** Sheared, it neither drains nor charges, and keeps what it holds until its wool grows back. */
    static void energySheepSheared(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 1, 0), new BlockPos(10, 1, 6))) h.setBlock(p, Blocks.STONE);
        h.setBlock(new BlockPos(3, 2, 3), ModBlocks.HUME_ENERGY_CUBE.get());
        var cube = h.getBlockEntity(new BlockPos(3, 2, 3), com.jax3.barelyfunctionalcontraptions.blockentity.EnergyCubeBlockEntity.class);
        cube.storage().set((int) cube.storage().getCapacityAsLong());
        long full = cube.storage().getAmountAsLong();
        h.setBlock(new BlockPos(6, 2, 3), ModBlocks.WOOL_PACKER.get());
        var furnace = h.getBlockEntity(new BlockPos(6, 2, 3), com.jax3.barelyfunctionalcontraptions.blockentity.WoolPackerBlockEntity.class);
        Sheep sheep = sheepAt(h, new BlockPos(4, 2, 3), BarelyFunctionalContraptions.id("energy"));
        sheep.setSheared(true);
        com.jax3.barelyfunctionalcontraptions.entity.EnergySheep.setCharge(sheep, 5_000);
        h.runAfterDelay(40, () -> {
            h.assertTrue(cube.storage().getAmountAsLong() == full, "a sheared Energy sheep drains nothing");
            h.assertTrue(furnace.getEnergyHandler().getAmountAsLong() == 0, "or charges anything");
            h.assertTrue(com.jax3.barelyfunctionalcontraptions.entity.EnergySheep.charge(sheep) == 5_000, "and keeps its charge");
            h.succeed();
        });
    }

    /**
     * A Snow sheep is infused at the altar with a Snow Block (2 more and a Wheat round it), and leaves snow where it
     * walks while its fleece is on; a sheared one, or a plain sheep, leaves none.
     */
    static void snowSheep(GameTestHelper h) {
        Identifier snowId = BarelyFunctionalContraptions.id("snow");
        var snow = SheepResourceRegistry.server().byId(snowId).orElseThrow();
        h.assertTrue(snow.trailBlock().map(Blocks.SNOW::equals).orElse(false), "the Snow sheep's trail is snow");
        h.assertTrue(snow.feedingItem().test(new ItemStack(Items.SNOW_BLOCK)) && snow.altar().catalysts().size() == 2, "fed Snow Blocks at the altar");
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(8, 0, 6))) h.setBlock(p, Blocks.STONE);
        Sheep walker = sheepAt(h, new BlockPos(1, 1, 1), snowId);
        walker.setNoAi(false);
        Sheep sheared = sheepAt(h, new BlockPos(1, 1, 3), snowId);
        sheared.setNoAi(false);
        sheared.setSheared(true);
        Sheep plain = sheepAt(h, new BlockPos(1, 1, 5), null);
        plain.setNoAi(false);
        h.onEachTick(() -> {
            walker.getNavigation().moveTo(h.absoluteVec(new net.minecraft.world.phys.Vec3(7.5, 1, 1.5)).x, h.absolutePos(new BlockPos(0, 1, 0)).getY(), h.absoluteVec(new net.minecraft.world.phys.Vec3(7.5, 1, 1.5)).z, 1.0);
            sheared.getNavigation().moveTo(h.absoluteVec(new net.minecraft.world.phys.Vec3(7.5, 1, 3.5)).x, h.absolutePos(new BlockPos(0, 1, 0)).getY(), h.absoluteVec(new net.minecraft.world.phys.Vec3(7.5, 1, 3.5)).z, 1.0);
            plain.getNavigation().moveTo(h.absoluteVec(new net.minecraft.world.phys.Vec3(7.5, 1, 5.5)).x, h.absolutePos(new BlockPos(0, 1, 0)).getY(), h.absoluteVec(new net.minecraft.world.phys.Vec3(7.5, 1, 5.5)).z, 1.0);
        });
        h.runAfterDelay(100, () -> {
            int[] rows = new int[7];
            for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 1, 0), new BlockPos(8, 1, 6))) {
                if (h.getBlockState(p).is(Blocks.SNOW)) rows[p.getZ()]++;
            }
            BarelyFunctionalContraptions.LOGGER.info("[snow test] snow per row {} walker at {}", java.util.Arrays.toString(rows), h.relativePos(walker.blockPosition()));
            h.assertTrue(rows[0] + rows[1] + rows[2] >= 3, "the Snow sheep leaves a trail of snow, rows " + java.util.Arrays.toString(rows));
            h.assertTrue(rows[3] + rows[4] + rows[5] + rows[6] == 0, "a sheared Snow sheep and a plain sheep leave none, rows " + java.util.Arrays.toString(rows));
            h.succeed();
        });
    }
}
