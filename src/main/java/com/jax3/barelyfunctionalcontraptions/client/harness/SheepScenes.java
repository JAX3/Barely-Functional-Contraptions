package com.jax3.barelyfunctionalcontraptions.client.harness;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.compat.McTest;
import com.jax3.barelyfunctionalcontraptions.compat.McClient;
import com.jax3.barelyfunctionalcontraptions.compat.Vanilla;
import com.jax3.barelyfunctionalcontraptions.blockentity.MechanicalSeparatorBlockEntity;
import com.jax3.barelyfunctionalcontraptions.blockentity.SeparatorInventory;
import com.jax3.barelyfunctionalcontraptions.block.MechanicalSeparatorBlock;
import com.jax3.barelyfunctionalcontraptions.entity.SheepInfusion;
import com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents;
import com.jax3.barelyfunctionalcontraptions.item.ResourceWoolItem;
import com.jax3.barelyfunctionalcontraptions.registry.ModBlocks;
import com.jax3.barelyfunctionalcontraptions.registry.ModItems;
import com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry;
import java.io.IOException;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.FileUtil;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import com.jax3.barelyfunctionalcontraptions.client.*;

import static com.jax3.barelyfunctionalcontraptions.client.harness.DevScreenshotHarness.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.HarnessActions.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.WorldScenes.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.PowerScenes.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.MachineScenes.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.UiScenes.*;

/** Harness scenes for the sheep themselves: infused and themed sheep, their wool and what they do. Dev only, like {@link DevScreenshotHarness}. */
final class SheepScenes {
    private SheepScenes() {}


    static final java.util.List<net.minecraft.world.entity.animal.sheep.Sheep> explosiveSheep = new java.util.ArrayList<>();

    /**
     * Three Energy sheep at night, empty, half charged and full, to show their fleece glowing brighter the fuller it is:
     * {@code -PharnessScene=energy_glow}.
     */
    /**
     * Checks the test world's Dragon and Sculk sheep at their generators: logs what the Zero Point pairs and the first
     * Hume Field Generator see, and shoots each, with the Hume Field Generator's window:
     * {@code -PharnessScene=sheep_generators -PharnessWorld="BFC Test World"}.
     */
    static void sheepGeneratorsTick(Minecraft mc, MinecraftServer server) {
        BlockPos upright = new BlockPos(129, 35, 38), sideways = new BlockPos(98, 36, 61), hume = new BlockPos(95, 35, 176);
        switch (tick) {
            case 60 -> {
                McClient.clearChat(mc);
                for (String c : new String[]{"gamerule send_command_feedback false", "time set noon", "weather clear", "gamemode spectator @a",
                        "forceload add 90 30 135 70", "forceload add 90 170 100 180"}) command(server, c);
            }
            case 62 -> setHudHidden(mc, true);
            case 64 -> command(server, "tp @a 131.5 37 43.5 165 10");
            case 140 -> server.execute(() -> {
                ServerLevel level = server.overworld();
                for (BlockPos p : new BlockPos[]{upright, sideways}) {
                    if (level.getBlockEntity(p) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.ZeroPointEnergyModuleBlockEntity be) {
                        BarelyFunctionalContraptions.LOGGER.info("CHECK zero point {}: gap {}, {} Dragon sheep, {} FE/t", p, be.getLinkDistance() - 1, be.getDragons(), be.getPairOutput());
                    }
                }
                if (level.getBlockEntity(hume) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.HumeFieldGeneratorBlockEntity be) {
                    BarelyFunctionalContraptions.LOGGER.info("CHECK hume field {}: {} Sculk sheep, range {}-{}, making {}", hume, be.sculk(), be.steadyMin(), be.steadyMax(), be.generated());
                }
            });
            case 150 -> shot(mc, "check_zero_point_dragon_upright");
            case 155 -> command(server, "tp @a 103.5 38 65.5 135 15");
            case 200 -> shot(mc, "check_zero_point_dragon_sideways");
            case 205 -> command(server, "tp @a 97.5 38 169.5 0 30");
            case 250 -> shot(mc, "check_hume_field_sculk");
            case 255 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                command(server, "gamemode creative @a");
                if (server.overworld().getBlockEntity(hume) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.HumeFieldGeneratorBlockEntity be) {
                    player.openMenu(be, hume);
                }
            });
            case 262 -> setHudHidden(mc, false);
            case 290 -> shot(mc, "check_hume_field_sculk_window");
            case 292 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                player.closeContainer();
                command(server, "gamemode spectator @a");
                command(server, "time set midnight");
                command(server, "tp @a 41.5 37.5 85.5 135 30");
            });
            case 294 -> setHudHidden(mc, true);
            case 340 -> server.execute(() -> {
                if (server.overworld().getBlockEntity(new BlockPos(39, 35, 82)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.GlowPanelBlockEntity be) {
                    BarelyFunctionalContraptions.LOGGER.info("CHECK glow panel 39 35 82 at midnight: sheep {}, {} FE/t", be.sheepLit(), be.generating());
                }
            });
            case 345 -> shot(mc, "check_glow_ink_panel_night");
            case 347 -> { command(server, "time set noon"); command(server, "tp @a 103.5 37.5 109.5 135 35"); }
            case 390 -> shot(mc, "check_sheep_attractor_chiller");
            case 392 -> command(server, "tp @a 19.5 38.5 157.5 135 30");
            case 430 -> shot(mc, "check_sheep_attractor_static");
            case 435 -> mc.stop();
            default -> {}
        }
    }

    static void energyGlowTick(Minecraft mc, MinecraftServer server) {
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set midnight", "weather clear", "gamerule send_command_feedback false", "gamemode spectator @a"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-16, 0, -14), origin.offset(16, 4, 2))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-16, -1, -14), origin.offset(16, -1, 2))) level.setBlock(p, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                var energy = BarelyFunctionalContraptions.id("energy");
                int uses = com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry.server().byId(energy).orElseThrow().effectiveInfusionUses();
                int capacity = com.jax3.barelyfunctionalcontraptions.entity.EnergySheep.capacity();
                float[] charges = {0F, 0.5F, 1F};
                for (int i = 0; i < 3; i++) {
                    var sheep = Vanilla.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                    sheep.snapTo(origin.getX() - 8.5 + i * 9.0, origin.getY(), origin.getZ() - 8.5, 90, 0);
                    sheep.setNoAi(true);
                    level.addFreshEntity(sheep);
                    com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents.setInfusion(sheep,
                            com.jax3.barelyfunctionalcontraptions.entity.SheepInfusion.NONE.withResource(energy, uses));
                    com.jax3.barelyfunctionalcontraptions.entity.EnergySheep.setCharge(sheep, Math.round(capacity * charges[i]));
                }
            });
            case 62 -> setHudHidden(mc, true);
            case 64 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %.1f %.1f 180 30", origin.getX() + 0.5, origin.getY() + 4.0, origin.getZ() + 2.5));
            case 110 -> shot(mc, "118_energy_sheep_glow");
            case 114 -> mc.stop();
            default -> {}
        }
    }

    /**
     * An Energy sheep beside a charged bank of Hume Energy Cubes, sparks arcing from it to two Wool Packers a few
     * blocks off; then Jade on the sheep and on a furnace: {@code -PharnessScene=energy_sheep}.
     */
    /**
     * Three Magnet sheep in a row: an empty one pulling in a scatter of loose items, one half full and one nearly full
     * (their fleeces puffed up to match), then Jade on the half-full one: {@code -PharnessScene=magnet_sheep}.
     */
    static void magnetSheepTick(Minecraft mc, MinecraftServer server) {
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamemode spectator @a"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-14, 0, -12), origin.offset(14, 4, 2))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-14, -1, -12), origin.offset(14, -1, 2))) level.setBlock(p, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                var magnet = BarelyFunctionalContraptions.id("magnet");
                int uses = com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry.server().byId(magnet).orElseThrow().effectiveInfusionUses();
                int[] stacks = {0, 5, 8};
                for (int i = 0; i < 3; i++) {
                    var sheep = Vanilla.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                    sheep.snapTo(origin.getX() - 8.5 + i * 8, origin.getY(), origin.getZ() - 6.5, 160, 0);
                    sheep.setNoAi(true);
                    level.addFreshEntity(sheep);
                    com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents.setInfusion(sheep,
                            com.jax3.barelyfunctionalcontraptions.entity.SheepInfusion.NONE.withResource(magnet, uses));
                    if (stacks[i] > 0) com.jax3.barelyfunctionalcontraptions.entity.MagnetSheep.add(sheep, new ItemStack(Items.COBBLESTONE, 64 * stacks[i]));
                }
                // Loose items round the empty one, to pull in.
                net.minecraft.world.item.Item[] loose = {Items.FEATHER, Items.MUTTON, Items.IRON_NUGGET, Items.STRING, Items.WHEAT, Items.BONE};
                for (int k = 0; k < loose.length; k++) {
                    double a = k * Math.PI * 2 / loose.length;
                    var item = new net.minecraft.world.entity.item.ItemEntity(level, origin.getX() - 8.5 + Math.cos(a) * 3.2, origin.getY() + 0.2,
                            origin.getZ() - 6.5 + Math.sin(a) * 3.2, new ItemStack(loose[k], 3));
                    item.setPickUpDelay(30);
                    level.addFreshEntity(item);
                }
            });
            case 62 -> setHudHidden(mc, true);
            case 64 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %.1f %.1f 180 22", origin.getX() - 0.5, origin.getY() + 2.6, origin.getZ() + 1.5));
            case 98 -> shot(mc, "119_magnet_sheep_pulling");
            case 140 -> shot(mc, "119_magnet_sheep");
            // The half-full one side on: red north pole at its head, blue south pole at its rump, its field lines.
            case 142 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 100 14", origin.getX() + 2.4, origin.getY() + 0.5, origin.getZ() - 6.0));
            case 170 -> shot(mc, "119_magnet_sheep_close");
            case 172 -> {
                command(server, "gamemode creative @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 30", origin.getX() - 0.5, origin.getY() + 0.0, origin.getZ() - 3.8));
            }
            case 176 -> { setHudHidden(mc, false); McClient.clearChat(mc); }
            case 200 -> shot(mc, "119_magnet_sheep_jade");
            // Its items: Magnet Wool, a Wool Bale and the spawn egg in the hotbar (with Iron's to compare), and Magnet
            // Wool Bales placed on each axis beside an Iron one.
            case 202 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                var magnet = BarelyFunctionalContraptions.id("magnet");
                var iron = BarelyFunctionalContraptions.id("iron");
                net.minecraft.core.Direction.Axis[] axes = {net.minecraft.core.Direction.Axis.Y, net.minecraft.core.Direction.Axis.X, net.minecraft.core.Direction.Axis.Z, net.minecraft.core.Direction.Axis.Y};
                for (int i = 0; i < 4; i++) {
                    BlockPos at = origin.offset(-3 + i * 2, 0, -3);
                    level.setBlock(at, ModBlocks.WOOL_BALE.get().defaultBlockState().setValue(com.jax3.barelyfunctionalcontraptions.block.WoolBaleBlock.AXIS, axes[i]), 3);
                    if (level.getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.WoolBaleBlockEntity bale) bale.setResource(i < 3 ? magnet : iron);
                }
                var inv = player.getInventory();
                inv.setItem(0, com.jax3.barelyfunctionalcontraptions.item.ResourceWoolItem.create(magnet, 16));
                inv.setItem(1, com.jax3.barelyfunctionalcontraptions.item.WoolBaleItem.create(magnet, 4));
                inv.setItem(2, com.jax3.barelyfunctionalcontraptions.item.ResourceSheepSpawnEggItem.create(magnet, 1));
                inv.setItem(4, com.jax3.barelyfunctionalcontraptions.item.ResourceWoolItem.create(iron, 16));
                inv.setItem(5, com.jax3.barelyfunctionalcontraptions.item.WoolBaleItem.create(iron, 4));
                inv.setItem(6, com.jax3.barelyfunctionalcontraptions.item.ResourceSheepSpawnEggItem.create(iron, 1));
                inv.setSelectedSlot(8);
            });
            case 204 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 28", origin.getX() + 0.5, origin.getY() + 0.2, origin.getZ() + 1.0));
            case 226 -> { McClient.clearChat(mc); shot(mc, "119_magnet_sheep_items"); }
            case 230 -> mc.stop();
            default -> {}
        }
    }

    static BlockPos wildForest, wildCave;
    static int wildCaveSecondsWas;

    /** Infusion id of a sheep, or "plain". */
    static String infusionOf(Sheep sheep) {
        return com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents.getInfusion(sheep).resource().map(Object::toString).orElse("plain");
    }

    /**
     * Wood and Stone sheep in a fresh world: finds a forest, lets its chunks generate and counts its sheep; then sits in a
     * dripstone cave with Stone sheep trying every second for a minute and counts those, with shots of each:
     * {@code -PharnessScene=wild_sheep}.
     */
    static void wildSheepTick(Minecraft mc, MinecraftServer server) {
        ServerLevel level = server.overworld();
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamemode creative @a", "effect give @a minecraft:night_vision infinite 0 true"}) command(server, c);
                var found = level.findClosestBiome3d(b -> b.is(net.minecraft.tags.BiomeTags.IS_FOREST), player.blockPosition(), 6400, 32, 64);
                wildForest = found == null ? player.blockPosition() : found.getFirst();
                BarelyFunctionalContraptions.LOGGER.info("WILD forest at {} ({})", wildForest, found == null ? "none" : found.getSecond().getRegisteredName());
                command(server, String.format(java.util.Locale.ROOT, "tp @a %d 140 %d 0 60", wildForest.getX(), wildForest.getZ()));
                player.getAbilities().flying = true;
                player.onUpdateAbilities();
            });
            case 400 -> server.execute(() -> {
                var sheep = level.getEntitiesOfClass(Sheep.class, new net.minecraft.world.phys.AABB(wildForest).inflate(160, 200, 160));
                java.util.Map<String, Integer> counts = new java.util.TreeMap<>();
                int forestSheep = 0;
                for (Sheep sh : sheep) {
                    counts.merge(infusionOf(sh), 1, Integer::sum);
                    if (level.getBiome(sh.blockPosition()).is(com.jax3.barelyfunctionalcontraptions.entity.SheepNaturalSpawns.WOOD_SHEEP_BIOMES)) forestSheep++;
                }
                BarelyFunctionalContraptions.LOGGER.info("WILD forest sheep: {} in all, {} in forest/taiga biomes, by infusion {}", sheep.size(), forestSheep, counts);
                sheep.stream().filter(sh -> infusionOf(sh).endsWith(":wood")).findFirst().ifPresent(sh -> {
                    sh.setNoAi(true);
                    origin = sh.blockPosition();
                    command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f %.1f 25", sh.getX() + 3.0, sh.getY() + 1.6, sh.getZ() + 1.0, 108F));
                });
            });
            case 440 -> { McClient.clearChat(mc); setHudHidden(mc, true); }
            case 460 -> shot(mc, "wild_wood_sheep");
            case 462 -> server.execute(() -> {
                setHudHidden(mc, false);
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                var found = level.findClosestBiome3d(b -> b.is(net.minecraft.world.level.biome.Biomes.DRIPSTONE_CAVES), player.blockPosition(), 6400, 32, 32);
                wildCave = found == null ? player.blockPosition().atY(0) : found.getFirst();
                BarelyFunctionalContraptions.LOGGER.info("WILD dripstone caves at {}", wildCave);
                wildCaveSecondsWas = com.jax3.barelyfunctionalcontraptions.config.ModConfigs.SERVER.caveSheepSeconds.get();
                com.jax3.barelyfunctionalcontraptions.config.ModConfigs.SERVER.caveSheepSeconds.set(1);
                command(server, String.format(java.util.Locale.ROOT, "tp @a %d %d %d", wildCave.getX(), wildCave.getY(), wildCave.getZ()));
            });
            case 1700 -> server.execute(() -> {
                com.jax3.barelyfunctionalcontraptions.config.ModConfigs.SERVER.caveSheepSeconds.set(wildCaveSecondsWas);
                var sheep = level.getEntitiesOfClass(Sheep.class, new net.minecraft.world.phys.AABB(wildCave).inflate(80));
                java.util.Map<String, Integer> counts = new java.util.TreeMap<>();
                for (Sheep sh : sheep) {
                    counts.merge(infusionOf(sh), 1, Integer::sum);
                    BarelyFunctionalContraptions.LOGGER.info("WILD cave sheep {} at {} on {}, sky {}", infusionOf(sh), sh.blockPosition(),
                            level.getBlockState(sh.blockPosition().below()).getBlock(), level.canSeeSky(sh.blockPosition()));
                }
                BarelyFunctionalContraptions.LOGGER.info("WILD cave sheep near {}: {} in all, by infusion {}", wildCave, sheep.size(), counts);
                sheep.stream().filter(sh -> infusionOf(sh).endsWith(":stone")).findFirst().ifPresent(sh -> {
                    sh.setNoAi(true);
                    command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f facing entity %s", sh.getX() + 2.5, sh.getY() + 1.0, sh.getZ() + 1.5, sh.getStringUUID()));
                });
            });
            case 1730 -> { McClient.clearChat(mc); setHudHidden(mc, true); }
            case 1750 -> shot(mc, "wild_stone_sheep");
            case 1754 -> mc.stop();
            default -> {}
        }
    }

    static void energySheepTick(Minecraft mc, MinecraftServer server) {
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamemode spectator @a"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-8, 0, -12), origin.offset(8, 4, 2))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-8, -1, -12), origin.offset(8, -1, 2))) level.setBlock(p, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                BlockPos bank = origin.offset(-4, 0, -6);
                for (BlockPos p : new BlockPos[]{bank, bank.above(), bank.north(), bank.north().above()}) {
                    level.setBlock(p, ModBlocks.HUME_ENERGY_CUBE.get().defaultBlockState(), 3);
                    if (level.getBlockEntity(p) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.EnergyCubeBlockEntity cube) {
                        cube.storage().set((int) cube.storage().getCapacityAsLong());
                    }
                }
                for (BlockPos p : new BlockPos[]{origin.offset(3, 0, -9), origin.offset(4, 0, -4)}) {
                    level.setBlock(p, ModBlocks.WOOL_PACKER.get().defaultBlockState(), 3);
                }
                var energy = BarelyFunctionalContraptions.id("energy");
                int uses = com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry.server().byId(energy).orElseThrow().effectiveInfusionUses();
                var sheep = Vanilla.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                sheep.snapTo(bank.getX() + 2.0, origin.getY(), bank.getZ() + 0.0, 250, 0);
                sheep.setNoAi(true);
                level.addFreshEntity(sheep);
                com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents.setInfusion(sheep,
                        com.jax3.barelyfunctionalcontraptions.entity.SheepInfusion.NONE.withResource(energy, uses));
            });
            case 62 -> setHudHidden(mc, true);
            case 64 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %.1f %.1f 180 30", origin.getX() + 0.5, origin.getY() + 3.0, origin.getZ() + 1.5));
            case 110 -> shot(mc, "118_energy_sheep");
            case 112 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %.1f %.1f 130 18", origin.getX() + 1.0, origin.getY() + 0.2, origin.getZ() - 3.5));
            case 140 -> shot(mc, "118_energy_sheep_close");
            case 142 -> {
                command(server, "gamemode creative @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 135 38", origin.getX() - 0.5, origin.getY() + 0.0, origin.getZ() - 4.5));
            }
            case 146 -> { setHudHidden(mc, false); McClient.clearChat(mc); }
            case 170 -> shot(mc, "118_energy_sheep_jade");
            // Its reach, as a sneak-right-click with the wrench shows it.
            case 172 -> {
                setHudHidden(mc, true);
                command(server, "gamemode spectator @a");
                server.execute(() -> {
                    ServerLevel level = server.getPlayerList().getPlayers().getFirst().level();
                    for (var sh : level.getEntitiesOfClass(net.minecraft.world.entity.animal.sheep.Sheep.class, new net.minecraft.world.phys.AABB(origin).inflate(12))) {
                        com.jax3.barelyfunctionalcontraptions.entity.EnergySheep.showReachFor(level, sh);
                    }
                });
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %.1f %.1f 180 35", origin.getX() + 0.5, origin.getY() + 9.0, origin.getZ() + 10.5));
            }
            case 200 -> shot(mc, "118_energy_sheep_reach");
            case 206 -> mc.stop();
            default -> {}
        }
    }

    /**
     * Three Explosive sheep in a little pen: side on, close up, then the middle one lit with flint and steel, hissing,
     * and just after it pops its fleece off: {@code -PharnessScene=explosive_sheep}.
     */
    static void explosiveSheepTick(Minecraft mc, MinecraftServer server) {
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamemode spectator @a"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-6, 0, -8), origin.offset(6, 4, 2))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-6, -1, -8), origin.offset(6, -1, 2))) level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                var explosive = BarelyFunctionalContraptions.id("explosive");
                int uses = com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry.server().byId(explosive).orElseThrow().effectiveInfusionUses();
                for (int i = 0; i < 3; i++) {
                    var sheep = Vanilla.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                    sheep.snapTo(origin.getX() - 2.5 + i * 3, origin.getY(), origin.getZ() - 5.5 + (i == 1 ? 0.6 : 0), 90, 0);
                    sheep.setNoAi(true);
                    level.addFreshEntity(sheep);
                    com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents.setInfusion(sheep,
                            com.jax3.barelyfunctionalcontraptions.entity.SheepInfusion.NONE.withResource(explosive, uses));
                    explosiveSheep.add(sheep);
                }
            });
            case 70 -> setHudHidden(mc, true);
            case 80 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %.1f %.1f 180 22", origin.getX() + 1.0, origin.getY() + 1.6, origin.getZ() + 0.5));
            case 110 -> shot(mc, "116_explosive_sheep");
            case 112 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %.1f %.1f 180 18", origin.getX() + 1.0, origin.getY() + 1.0, origin.getZ() - 2.6));
            case 140 -> shot(mc, "116_explosive_sheep_close");
            // The middle sheep (facing west) close up: its north flank, its south flank, its face, and its back.
            case 142 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 0 15", origin.getX() + 1.0, origin.getY() + 0.3, origin.getZ() - 7.4));
            case 162 -> shot(mc, "116_explosive_detail_north");
            case 164 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 15", origin.getX() + 1.0, origin.getY() + 0.3, origin.getZ() - 2.4));
            case 184 -> shot(mc, "116_explosive_detail_south");
            case 186 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 270 10", origin.getX() - 1.6, origin.getY() + 0.2, origin.getZ() - 4.9));
            case 206 -> shot(mc, "116_explosive_detail_face");
            case 208 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 0 60", origin.getX() + 1.0, origin.getY() + 1.6, origin.getZ() - 6.6));
            case 228 -> shot(mc, "116_explosive_detail_back");
            case 230 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %.1f %.1f 180 18", origin.getX() + 1.0, origin.getY() + 1.0, origin.getZ() - 2.6));
            case 242 -> server.execute(() -> com.jax3.barelyfunctionalcontraptions.entity.ExplosiveSheep.light(explosiveSheep.get(1)));
            case 262 -> shot(mc, "116_explosive_sheep_hissing");
            case 273 -> shot(mc, "116_explosive_sheep_pop");
            case 290 -> shot(mc, "116_explosive_sheep_after");
            case 296 -> mc.stop();
            default -> {}
        }
    }

    /** Snow sheep walking a grass field and leaving snow behind them: {@code -PharnessScene=snow_sheep}. */
    static void snowSheepTick(Minecraft mc, MinecraftServer server) {
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamemode spectator @a"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-8, 0, -14), origin.offset(8, 4, 2))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-8, -1, -14), origin.offset(8, -1, 2))) level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                var snow = com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry.server().byId(BarelyFunctionalContraptions.id("snow")).orElseThrow();
                for (int i = 0; i < 3; i++) {
                    var sheep = Vanilla.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                    sheep.snapTo(origin.getX() - 5.5 + i * 4, origin.getY(), origin.getZ() - 10.5 + i * 2, 0, 0);
                    level.addFreshEntity(sheep);
                    com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents.setInfusion(sheep,
                            com.jax3.barelyfunctionalcontraptions.entity.SheepInfusion.NONE.withResource(snow.id(), snow.effectiveInfusionUses()));
                    snowWalkers.add(sheep);
                }
                label(server, origin.offset(0, 1, -12), "Snow Sheep", "aqua");
            });
            case 70 -> setHudHidden(mc, true);
            case 80 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %.1f %.1f 180 30", origin.getX() + 0.5, origin.getY() + 2.0, origin.getZ() + 1.5));
            default -> {}
        }
        // Walk them back and forth across the field for the trail.
        if (tick >= 80 && tick < 400 && tick % 20 == 0) {
            server.execute(() -> {
                for (int i = 0; i < snowWalkers.size(); i++) {
                    var sheep = snowWalkers.get(i);
                    double tx = origin.getX() + ((tick / 100 + i) % 2 == 0 ? 6.5 : -6.5);
                    double tz = origin.getZ() - 12.5 + ((tick / 60 + i) % 3) * 4;
                    sheep.getNavigation().moveTo(tx, origin.getY(), tz, 1.1);
                }
            });
        }
        if (tick == 420) shot(mc, "99_snow_sheep");
        if (tick == 426) mc.stop();
    }

    static final java.util.List<net.minecraft.world.entity.animal.sheep.Sheep> snowWalkers = new java.util.ArrayList<>();

    /**
     * A basic ore processing line, as planned: six Iron sheep in a pen that is exactly the Automatic Shears' 3x3 area;
     * pipes over the top carry their wool to a Mechanical Separator; a pipe trench under the row takes its Raw Iron to
     * three Wool Packers (once furnaces), its String, and the ingots, nuggets and spare String to a chest (the only
     * filter, on the chest's side). A Mycelial Generator watered by a Fluid Reservoir powers it all through a cable
     * behind the row. Machines at the player's feet level; the trench is in the floor.
     */
    static void oreLineScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false"}) {
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
        }
        BlockPos o = origin;
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-4, 0, -6), o.offset(10, 4, 4))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-4, -1, -6), o.offset(10, -1, 4))) level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
        // The pen: a fence round exactly the shears' 3x3 area (x -1..1, z -3..-1), grass inside and all round it.
        for (int x = -2; x <= 2; x++) for (int z = -4; z <= 0; z++) {
            boolean edge = x == -2 || x == 2 || z == -4 || z == 0;
            if (edge && !(z == 0 && (x == 0 || x == 2))) level.setBlock(o.offset(x, 0, z), Blocks.OAK_FENCE.defaultBlockState(), 3);
        }
        // The row: shears and separator facing into the pen, three Wool Packers, a chest.
        level.setBlock(o, ModBlocks.AUTOMATIC_SHEARS.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.AutomaticShearsBlock.FACING, Direction.NORTH), 3);
        level.setBlock(o.east(2), ModBlocks.MECHANICAL_SEPARATOR.get().defaultBlockState().setValue(MechanicalSeparatorBlock.FACING, Direction.NORTH), 3);
        for (int x = 3; x <= 5; x++) {
            level.setBlock(o.east(x), ModBlocks.WOOL_PACKER.get().defaultBlockState()
                    .setValue(com.jax3.barelyfunctionalcontraptions.block.WoolPackerBlock.FACING, Direction.SOUTH), 3);
        }
        level.setBlock(o.east(7), Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.FACING, Direction.SOUTH), 3);
        // Power: a Mycelial Generator watered by a Fluid Reservoir on a 2x2 pool, and a cable along the back of the row.
        for (int x = 8; x <= 9; x++) for (int z = 1; z <= 2; z++) {
            level.setBlock(o.offset(x, -2, z), Blocks.STONE.defaultBlockState(), 2);
            level.setBlock(o.offset(x, -1, z), Blocks.WATER.defaultBlockState(), 3);
        }
        level.setBlock(o.offset(8, 0, 1), ModBlocks.FLUID_RESERVOIR.get().defaultBlockState(), 3);
        level.setBlock(o.offset(7, 0, 1), com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.MYCELIAL_GENERATOR.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.MycelialGeneratorBlock.FACING, Direction.SOUTH), 3);
        if (level.getBlockEntity(o.offset(7, 0, 1)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.MycelialGeneratorBlockEntity generator) {
            generator.getInventory().setStackInSlot(com.jax3.barelyfunctionalcontraptions.capability.GeneratorItemHandler.FUEL_SLOT, new ItemStack(Items.RED_MUSHROOM, 64));
        }
        var cable = ModBlocks.ENERGY_CABLE.get();
        for (int x = 0; x <= 6; x++) {
            BlockPos pos = o.offset(x, 0, 1);
            level.setBlock(pos, cable.withConnections(cable.defaultBlockState(), level, pos), 3);
        }
        // Items: network A over the top (shears to the separator's top), network B in a trench under the row.
        var pipe = ModBlocks.ITEM_PIPE.get();
        java.util.List<BlockPos> pipes = new java.util.ArrayList<>();
        for (int x = 0; x <= 2; x++) pipes.add(o.offset(x, 1, 0));
        for (int x = 2; x <= 7; x++) pipes.add(o.offset(x, -1, 0));
        for (BlockPos pos : pipes) level.setBlock(pos, pipe.withConnections(pipe.defaultBlockState(), level, pos), 3);
        // The one filter: the chest only takes ingots, nuggets and String, so Raw Iron goes to the furnaces.
        if (level.getBlockEntity(o.offset(7, -1, 0)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.PipeBlockEntity<?> chestPipe) {
            var side = com.jax3.barelyfunctionalcontraptions.blockentity.PipeSide.DEFAULT;
            for (String id : new String[]{"iron_ingot", "iron_nugget", "string"}) side = side.toggle(net.minecraft.resources.Identifier.withDefaultNamespace(id));
            chestPipe.setSide(Direction.UP, side);
        }
        // Six Iron sheep, infused for 100 shearings, in the pen.
        int[][] spots = {{-1, -1}, {0, -1}, {1, -1}, {-1, -3}, {0, -3}, {1, -3}};
        for (int[] spot : spots) {
            var sheep = Vanilla.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            sheep.snapTo(o.getX() + spot[0] + 0.5, o.getY(), o.getZ() + spot[1] + 0.5, 180, 0);
            level.addFreshEntity(sheep);
            SheepInfusionEvents.setInfusion(sheep, new SheepInfusion(Optional.of(BarelyFunctionalContraptions.id("iron")), 100, 0));
        }
        label(server, o.offset(3, 2, -2), "Ore processing line", "white");
    }

    /** The ore line, from above the front, a while after it starts, then the chest it fills: {@code -PharnessScene=ore_line}. */
    static void oreLineTick(Minecraft mc, MinecraftServer server) {
        switch (tick) {
            case 60 -> server.execute(() -> {
                oreLineScene(server);
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "gamemode spectator @a");
            });
            case 70 -> setHudHidden(mc, true);
            case 80 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 34", origin.getX() + 3.5, origin.getY() + 5.0, origin.getZ() + 8.0));
            case 600 -> shot(mc, "104_ore_line");
            case 602 -> server.execute(() -> {
                ServerLevel level = server.getPlayerList().getPlayers().getFirst().level();
                StringBuilder report = new StringBuilder("ORELINE");
                if (level.getBlockEntity(origin.east(7)) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity chest) {
                    for (int i = 0; i < chest.getContainerSize(); i++) if (!chest.getItem(i).isEmpty()) report.append(" chest:").append(chest.getItem(i));
                }
                for (int x = 3; x <= 5; x++) {
                    if (level.getBlockEntity(origin.east(x)) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.WoolPackerBlockEntity f) {
                        report.append(" furnace").append(x).append(':').append(f.getItem(0)).append('/').append(f.output()).append('/').append(f.status());
                    }
                }
                if (level.getBlockEntity(origin.east(2)) instanceof MechanicalSeparatorBlockEntity sep) report.append(" separatorIn:").append(sep.getInventory().getStack(SeparatorInventory.INPUT));
                BarelyFunctionalContraptions.LOGGER.warn(report.toString());
            });
            case 604 -> {
                setHudHidden(mc, false);
                command(server, "gamemode creative @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 30", origin.getX() + 7.5, origin.getY(), origin.getZ() + 2.5));
            }
            case 612 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                if (player.level().getBlockEntity(origin.east(7)) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity chest) player.openMenu(chest);
            });
            case 635 -> shot(mc, "104_ore_line_chest");
            case 640 -> mc.stop();
            default -> {}
        }
    }

    /** The themed sheep (wings, extra heads, legs...) only: {@code -PharnessScene=themed_sheep}. */
    static final String[] THEMED = {"hay", "snow", "wither", "dragon", "glow_ink", "skeleton", "wither_skeleton", "spider", "warden", "blaze", "ghast"};

    static void themedSheepTick(Minecraft mc, MinecraftServer server) {
        // 60: stage; 120: overview; then one close-up per sheep every 25 ticks; then the overview again at night.
        int closeStart = 130, perSheep = 25, night = closeStart + THEMED.length * perSheep + 125;
        if (tick == 60) server.execute(() -> themedSheepScene(server));
        else if (tick == 70) setHudHidden(mc, true);
        else if (tick == 120) shot(mc, "52_themed_sheep");
        else if (tick >= closeStart && tick < closeStart + THEMED.length * perSheep) {
            int i = (tick - closeStart) / perSheep, step = (tick - closeStart) % perSheep;
            if (step == 0) {
                // Slightly in front of the sheep's left side, looking back at it.
                // The Ghast sheep is twice the size, so the camera stands further back for it.
                double back = THEMED[i].equals("ghast") ? 6.5 : 3.6;
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %d %.2f 180 14", themedX(i), origin.getY(), origin.getZ() - 5 + back));
            } else if (step == perSheep - 1) {
                shot(mc, "53_themed_" + THEMED[i]);
            }
        } else if (tick == night - 120 || tick == night - 90) {
            // The Skeleton and Wither Skeleton sheep from the front, to show their skull faces.
            int i = tick == night - 120 ? 4 : 5;
            command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %d %.2f 250 18", themedX(i) - 2.6, origin.getY(), origin.getZ() - 5 + 1.6));
        } else if (tick == night - 92) {
            shot(mc, "53_themed_skeleton_front");
        } else if (tick == night - 62) {
            shot(mc, "53_themed_wither_skeleton_front");
        } else if (tick == night - 60) {
            command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %d %.2f 160 16", origin.getX() + 1.5, origin.getY(), origin.getZ() + 5.8));
        } else if (tick == night - 32) {
            shot(mc, "55_player_skin_sheep");
        } else if (tick == night - 30) {
            // The Wither sheep from the front, to show the three heads side by side.
            command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %d %.2f 250 18", themedX(1) - 2.6, origin.getY(), origin.getZ() - 5 + 1.6));
        } else if (tick == night - 2) {
            shot(mc, "53_themed_wither_front");
        } else if (tick == night) {
            command(server, "time set midnight");
            command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 18", origin.getX() + 0.5, origin.getY() + 2, origin.getZ() + 5.5));
        } else if (tick == night + 50) shot(mc, "54_themed_sheep_night");
        else if (tick == night + 60) mc.stop();
    }

    /**
     * Blue Steel: a few Blocks of it and Blue Steel in an item frame; then JEI's recipes for it and for the
     * Functional Machine Block (which takes it now): {@code -PharnessScene=blue_steel}.
     */
    static void blueSteelTick(Minecraft mc, MinecraftServer server) {
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamemode creative @a"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                BlockPos o = origin, w = o.offset(0, 0, -3);
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-4, 0, -6), o.offset(4, 4, 2))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-4, -1, -6), o.offset(4, -1, 2))) level.setBlock(p, Blocks.SPRUCE_PLANKS.defaultBlockState(), 2);
                for (BlockPos p : new BlockPos[]{w.west(), w, w.east(), w.above()}) level.setBlock(p, ModBlocks.BLUE_STEEL_BLOCK.get().defaultBlockState(), 3);
                level.setBlock(w.north().above(), Blocks.STONE_BRICKS.defaultBlockState(), 3);
                level.setBlock(w.east().north().above(), Blocks.STONE_BRICKS.defaultBlockState(), 3);
                var frame2 = new net.minecraft.world.entity.decoration.ItemFrame(level, w.east().above(), Direction.SOUTH);
                frame2.setItem(new ItemStack(ModItems.BLUE_STEEL.get()));
                level.addFreshEntity(frame2);
                player.getInventory().setItem(0, new ItemStack(ModItems.BLUE_STEEL.get(), 32));
                player.getInventory().setItem(1, new ItemStack(ModItems.BLUE_STEEL_BLOCK.get(), 8));
                player.getInventory().setSelectedSlot(0);
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                        String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 20", o.getX() + 0.5, o.getY(), o.getZ() - 0.5));
            });
            case 100 -> { McClient.clearChat(mc); shot(mc, "114_blue_steel"); }
            case 104 -> {
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) {
                    com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.show(new ItemStack(ModItems.BLUE_STEEL.get()), true);
                }
            }
            case 112 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 124 -> shot(mc, "114_blue_steel_jei");
            case 126 -> {
                McClient.setScreen(mc, null);
                if (net.neoforged.fml.ModList.get().isLoaded("jei")) {
                    com.jax3.barelyfunctionalcontraptions.compat.jei.JeiDevHook.show(new ItemStack(ModItems.FUNCTIONAL_MACHINE_BLOCK.get()), true);
                }
            }
            case 134 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4);
            case 146 -> shot(mc, "114_blue_steel_machine_block");
            case 150 -> mc.stop();
            default -> {}
        }
    }

    /** The resources of the cover banner's sheep, left to right. */
    static final String[] COVER_SHEEP = {"diamond", "gold", "emerald", "blaze", "lapis", "redstone", "iron", "glow_ink"};
    /** ... and of the sheep-only banner's longer row, across the whole width. */
    static final String[] COVER_SHEEP_WIDE = {"copper", "diamond", "gold", "emerald", "quartz", "blaze", "lapis", "redstone", "iron",
            "glow_ink", "coal"};

    /**
     * Resourceful sheep in a row on a grass field, side-on and turned a little towards the camera, with a fence and trees
     * behind: the picture for the profile cover banner, which {@code tools/make_cover.py} crops to 1920x220 and puts the
     * logo on. Run at 1920x1080: {@code -PharnessScene=cover -PharnessWidth=1920 -PharnessHeight=1080}.
     */
    static void coverTick(Minecraft mc, MinecraftServer server, boolean wide) {
        String[] row = wide ? COVER_SHEEP_WIDE : COVER_SHEEP;
        // The logo version's row starts left of the middle, leaving room for the logo; the sheep-only one is centred.
        double first = wide ? -(row.length - 1) * 1.92 / 2 : -3.2, spacing = wide ? 1.92 : 1.85;
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set 1500", "weather clear", "gamerule send_command_feedback false", "gamerule advance_time false",
                        "gamerule advance_weather false", "gamemode spectator @a"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                BlockPos o = origin;
                // Plains, for green grass (the test world's superflat is desert-tinted).
                // (In slices: one fillbiome may change at most 32,768 blocks.)
                for (int z = -48; z <= 16; z += 8) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), String.format(java.util.Locale.ROOT,
                            "fillbiome %d %d %d %d %d %d minecraft:plains", o.getX() - 48, o.getY() - 4, o.getZ() + z, o.getX() + 48, o.getY() + 12, o.getZ() + z + 7));
                }
                BarelyFunctionalContraptions.LOGGER.warn("COVER biome under the sheep: {}", level.getBiome(o).getRegisteredName());
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-40, 0, -40), o.offset(40, 10, 14))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-40, -2, -40), o.offset(40, -2, 14))) level.setBlock(p, Blocks.DIRT.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-40, -1, -40), o.offset(40, -1, 14))) level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                var random = net.minecraft.util.RandomSource.create(1776);
                // Tufts of grass and a few flowers, but none in front of the sheep.
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-40, 0, -40), o.offset(40, 0, 14))) {
                    if (p.getZ() >= o.getZ() - 1 && p.getZ() <= o.getZ() + 8) continue;
                    float r = random.nextFloat();
                    if (r < 0.18F) level.setBlock(p, Blocks.SHORT_GRASS.defaultBlockState(), 2);
                    else if (r < 0.2F) level.setBlock(p, Blocks.DANDELION.defaultBlockState(), 2);
                    else if (r < 0.215F) level.setBlock(p, Blocks.POPPY.defaultBlockState(), 2);
                    else if (r < 0.225F) level.setBlock(p, Blocks.CORNFLOWER.defaultBlockState(), 2);
                }
                // A fence behind them, and trees further back.
                for (int x = -20; x <= 20; x++) level.setBlockAndUpdate(o.offset(x, 0, -3), Blocks.OAK_FENCE.defaultBlockState());
                for (int x = -20; x <= 20; x++) level.setBlockAndUpdate(o.offset(x, 0, -3), level.getBlockState(o.offset(x, 0, -3)));
                int[][] trees = {{-14, -16}, {-6, -22}, {3, -14}, {11, -19}, {19, -15}, {27, -24}, {-24, -20}, {7, -30}};
                for (int[] t : trees) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                            String.format(java.util.Locale.ROOT, "place feature minecraft:oak %d %d %d", o.getX() + t[0], o.getY(), o.getZ() + t[1]));
                }
                for (int i = 0; i < row.length; i++) {
                    Sheep sh = Vanilla.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                    // Facing left (west) and a little towards the camera, alternately more and less.
                    sh.snapTo(o.getX() + first + i * spacing, o.getY(), o.getZ() + (i % 2 == 0 ? 0.3 : -0.3), i % 2 == 0 ? 55 : 75, 0);
                    sh.setYHeadRot(i % 2 == 0 ? 40 : 70);
                    sh.setYBodyRot(i % 2 == 0 ? 55 : 75);
                    SheepInfusionEvents.setInfusion(sh, new SheepInfusion(Optional.of(BarelyFunctionalContraptions.id(row[i])), 9, 0));
                    sh.setNoAi(true);
                    sh.setPersistenceRequired();
                    level.addFreshEntity(sh);
                }
            });
            case 70 -> setHudHidden(mc, true);
            case 80 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f 180 3", origin.getX() + 0.0, origin.getY() - 0.6, origin.getZ() + 9.0));
            case 84 -> McClient.clearChat(mc);
            case 200 -> shot(mc, wide ? "cover_sheep_raw" : "cover_raw");
            case 201 -> { if (wide) mc.stop(); }
            // The profile picture: close up on the diamond sheep's face, from in front and a little to its side, the
            // rest of the row behind it. (It faces yaw 55: towards the camera's side and the left.)
            case 202 -> {
                double sx = origin.getX() - 3.2, sz = origin.getZ() + 0.3;
                double yaw = Math.toRadians(40); // a little off its own heading, so its face and side both show
                double cx = sx - Math.sin(yaw) * 2.1, cz = sz + Math.cos(yaw) * 2.1;
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f %.1f 8", cx, origin.getY() - 0.45, cz, 40 + 180.0));
            }
            case 240 -> shot(mc, "pfp_raw");
            case 246 -> mc.stop();
            default -> {}
        }
    }

    /** Every built-in resource, for {@link #blockWoolTick}. */
    static final String[] ALL_RESOURCES = {"stone", "coal", "iron", "copper", "gold", "redstone", "lapis", "diamond", "emerald", "quartz",
            "netherite", "wood", "hay", "brown_mushroom", "red_mushroom", "snow", "glow_ink", "blaze", "ghast", "spider", "skeleton", "wither_skeleton",
            "warden", "wither", "dragon", "tide"};

    /**
     * One sheep of every built-in resource, side on in five rows of five, each with its name over it, wearing the fleece
     * made of its block; then each row close up: {@code -PharnessScene=block_wool}.
     */
    static void blockWoolTick(Minecraft mc, MinecraftServer server) {
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamerule advance_time false", "gamemode spectator @a"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                BlockPos o = origin;
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-14, 0, -26), o.offset(14, 6, 4))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-14, -1, -26), o.offset(14, -1, 4))) level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                for (int i = 0; i < ALL_RESOURCES.length; i++) {
                    int col = i % 5, row = i / 5;
                    double x = o.getX() - 9.5 + col * 4.5, z = o.getZ() - 4.5 - row * 4.5;
                    Sheep sh = Vanilla.SHEEP.create(level, EntitySpawnReason.COMMAND);
                    sh.snapTo(x, o.getY(), z, 90, 0);
                    sh.setYHeadRot(90);
                    sh.yHeadRotO = 90;
                    sh.setYBodyRot(90);
                    sh.yBodyRotO = 90;
                    sh.setNoAi(true);
                    SheepInfusionEvents.setInfusion(sh, new SheepInfusion(Optional.of(BarelyFunctionalContraptions.id(ALL_RESOURCES[i])), 9, 0));
                    level.addFreshEntity(sh);
                    label(server, BlockPos.containing(x, o.getY() + 2.2, z), ALL_RESOURCES[i].replace('_', ' '), "white");
                }
            });
            case 70 -> setHudHidden(mc, true);
            case 80 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 40", origin.getX() + 0.5, origin.getY() + 8, origin.getZ() + 0.5));
            case 130 -> shot(mc, "113_block_wool");
            default -> {
                // Each row close up, from in front of it.
                int start = 140, per = 40;
                if (tick >= start && tick < start + 5 * per) {
                    int row = (tick - start) / per, step = (tick - start) % per;
                    if (step == 0) {
                        command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %.1f %.1f 180 16", origin.getX() + 0.5, origin.getY() + 1.6,
                                origin.getZ() - 4.5 - row * 4.5 + 5.2));
                    } else if (step == per - 1) {
                        shot(mc, "113_block_wool_row_" + (row + 1));
                    }
                }
                if (tick == start + 5 * per + 10) mc.stop();
            }
        }
    }

    /** The plain resources, whose wool and bales are made of their block, then Hay (a tinted bale) to compare. */
    static final String[] PLAIN_RESOURCES = {"stone", "coal", "iron", "copper", "gold", "redstone", "lapis", "diamond", "emerald", "quartz",
            "netherite", "wood", "red_mushroom", "brown_mushroom", "hay"};

    /**
     * A Wool Bale of each plain resource placed in three rows (on all three axes), each with its wool floating over it;
     * then the same wool and bales in the inventory: {@code -PharnessScene=wool_items}.
     */
    static void woolItemsTick(Minecraft mc, MinecraftServer server) {
        switch (tick) {
            case 60 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                origin = player.blockPosition();
                for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamerule advance_time false", "gamemode spectator @a"}) {
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
                }
                BlockPos o = origin;
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-12, 0, -16), o.offset(12, 6, 4))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-12, -1, -16), o.offset(12, -1, 4))) level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                net.minecraft.core.Direction.Axis[] axes = {net.minecraft.core.Direction.Axis.Y, net.minecraft.core.Direction.Axis.X, net.minecraft.core.Direction.Axis.Z};
                for (int i = 0; i < PLAIN_RESOURCES.length; i++) {
                    int col = i % 5, row = i / 5;
                    BlockPos at = o.offset(-6 + col * 3, 0, -4 - row * 3);
                    level.setBlock(at, ModBlocks.WOOL_BALE.get().defaultBlockState().setValue(com.jax3.barelyfunctionalcontraptions.block.WoolBaleBlock.AXIS, axes[row]), 3);
                    if (level.getBlockEntity(at) instanceof com.jax3.barelyfunctionalcontraptions.blockentity.WoolBaleBlockEntity bale) {
                        bale.setResource(BarelyFunctionalContraptions.id(PLAIN_RESOURCES[i]));
                        level.sendBlockUpdated(at, bale.getBlockState(), bale.getBlockState(), 3);
                    }
                    command(server, String.format(java.util.Locale.ROOT,
                            "summon item_display %.1f %.1f %.1f {billboard:\"center\",item:{id:\"barelyfunctionalcontraptions:resource_wool\",count:1,"
                                    + "components:{\"barelyfunctionalcontraptions:sheep_resource\":\"barelyfunctionalcontraptions:%s\"}},"
                                    + "transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[0.8f,0.8f,0.8f]}}",
                            at.getX() + 0.5, at.getY() + 1.7, at.getZ() + 0.5, PLAIN_RESOURCES[i]));
                }
            });
            case 70 -> setHudHidden(mc, true);
            case 80 -> command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 30", origin.getX() + 0.5, origin.getY() + 5, origin.getZ() + 3.5));
            case 130 -> shot(mc, "120_wool_items_world");
            case 140 -> server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                command(server, "gamemode survival @a");
                command(server, String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 30", origin.getX() + 0.5, origin.getY(), origin.getZ() + 3.5));
                var inv = player.getInventory();
                inv.clearContent();
                for (int i = 0; i < PLAIN_RESOURCES.length; i++) {
                    // Wool along the top rows, bales below it.
                    inv.setItem(9 + i, ResourceWoolItem.create(BarelyFunctionalContraptions.id(PLAIN_RESOURCES[i]), 16));
                    if (i < 9) inv.setItem(i, com.jax3.barelyfunctionalcontraptions.item.WoolBaleItem.create(BarelyFunctionalContraptions.id(PLAIN_RESOURCES[i]), 4));
                    else inv.setItem(24 + i - 9, com.jax3.barelyfunctionalcontraptions.item.WoolBaleItem.create(BarelyFunctionalContraptions.id(PLAIN_RESOURCES[i]), 4));
                }
            });
            case 150 -> mc.execute(() -> McClient.setScreen(mc, new InventoryScreen(mc.player)));
            case 160 -> McClient.mouseMove(mc, mc.getWindow().handle(), 4, 4); // park the cursor in a corner
            case 170 -> shot(mc, "120_wool_items_inventory");
            // Then the spawn eggs: the plain resources' on the hotbar and the row above, Hay's last to compare.
            case 180 -> server.execute(() -> {
                var inv = server.getPlayerList().getPlayers().getFirst().getInventory();
                inv.clearContent();
                for (int i = 0; i < PLAIN_RESOURCES.length; i++) {
                    inv.setItem(i < 9 ? i : 27 + i - 9, com.jax3.barelyfunctionalcontraptions.item.ResourceSheepSpawnEggItem.create(BarelyFunctionalContraptions.id(PLAIN_RESOURCES[i]), 1));
                    inv.setItem(9 + i, ResourceWoolItem.create(BarelyFunctionalContraptions.id(PLAIN_RESOURCES[i]), 1));
                }
            });
            case 200 -> shot(mc, "121_spawn_eggs_inventory");
            // Then the Contraptions Manual beside the mod's other tools, in the inventory and in hand.
            case 210 -> server.execute(() -> {
                var inv = server.getPlayerList().getPlayers().getFirst().getInventory();
                inv.clearContent();
                String[] ids = {"contraptions_manual", "wrench", "blue_steel", "upgrade_base", "speed_upgrade", "functional_machine_block"};
                for (int i = 0; i < ids.length; i++) {
                    inv.setItem(i, new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(BarelyFunctionalContraptions.id(ids[i]))));
                }
                com.jax3.barelyfunctionalcontraptions.compat.guideme.GuideMeCompat.guideItem().ifPresent(guide -> inv.setItem(9, guide));
                inv.setSelectedSlot(0);
            });
            case 220 -> shot(mc, "123_manual_inventory");
            case 230 -> mc.execute(() -> McClient.setScreen(mc, null));
            case 235 -> setHudHidden(mc, false);
            case 260 -> shot(mc, "123_manual_held");
            case 270 -> mc.execute(() -> mc.player.getInventory().setSelectedSlot(1));
            case 300 -> shot(mc, "124_wrench_held");
            case 310 -> mc.stop();
            default -> {}
        }
    }

    static double themedX(int i) {
        return origin.getX() + (i - THEMED.length / 2) * 2.6 + 0.5;
    }

    /** The ten themed sheep in a row, all facing west so the camera (to the south) sees their left sides. */
    static void themedSheepScene(MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        ServerLevel level = player.level();
        origin = player.blockPosition();
        for (String c : new String[]{"time set noon", "weather clear", "gamerule send_command_feedback false", "gamerule advance_time false", "gamerule advance_weather false"}) {
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), c);
        }
        BlockPos o = origin;
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-16, 0, -10), o.offset(16, 5, 7))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-16, -1, -10), o.offset(16, -1, 7))) level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
        for (int i = 0; i < THEMED.length; i++) {
            Sheep sh = Vanilla.SHEEP.create(level, EntitySpawnReason.COMMAND);
            sh.snapTo(themedX(i), o.getY(), o.getZ() - 5 + 0.5, 90, 0);
            sh.setYHeadRot(90);
            sh.yHeadRotO = 90;
            sh.setYBodyRot(90);
            sh.yBodyRotO = 90;
            sh.setNoAi(true);
            SheepInfusionEvents.setInfusion(sh, new SheepInfusion(Optional.of(BarelyFunctionalContraptions.id(THEMED[i])), 9, 0));
            level.addFreshEntity(sh);
        }
        // Sheep fed Melon Slices, facing the camera at an angle: plain, sheared to show the body, and infused with iron.
        String melon = SheepInfusionEvents.MELON_SKIN_PLAYER.toString();
        String[][] skinned = {{melon, "", "false"}, {melon, "", "true"}, {melon, "iron", "false"}};
        for (int i = 0; i < skinned.length; i++) {
            Sheep sh = Vanilla.SHEEP.create(level, EntitySpawnReason.COMMAND);
            sh.snapTo(o.getX() - 1.5 + i * 2.0, o.getY(), o.getZ() + 2.5, -20, 0);
            sh.setYHeadRot(-20);
            sh.yHeadRotO = -20;
            sh.setYBodyRot(-20);
            sh.yBodyRotO = -20;
            sh.setNoAi(true);
            sh.setSheared(Boolean.parseBoolean(skinned[i][2]));
            var profile = net.minecraft.world.item.component.ResolvableProfile.createUnresolved(java.util.UUID.fromString(skinned[i][0]));
            sh.setData(com.jax3.barelyfunctionalcontraptions.registry.ModAttachments.SHEEP_SKIN, com.jax3.barelyfunctionalcontraptions.entity.SheepSkin.of(profile));
            if (!skinned[i][1].isEmpty()) {
                SheepInfusionEvents.setInfusion(sh, new SheepInfusion(Optional.of(BarelyFunctionalContraptions.id(skinned[i][1])), 9, 0));
            }
            level.addFreshEntity(sh);
        }
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f 180 18", o.getX() + 0.5, o.getY() + 2, o.getZ() + 9.5));
    }
}
