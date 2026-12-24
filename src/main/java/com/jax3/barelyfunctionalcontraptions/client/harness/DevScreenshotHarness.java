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
import java.util.Map;
import java.util.function.BiConsumer;

import static com.jax3.barelyfunctionalcontraptions.client.harness.HarnessActions.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.WorldScenes.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.SheepScenes.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.PowerScenes.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.MachineScenes.*;
import static com.jax3.barelyfunctionalcontraptions.client.harness.UiScenes.*;

/**
 * Developer tool: with {@code -Dbarelyfunctionalcontraptions.screenshotHarness=true} the client creates a flat test world,
 * stages sheep/machines, captures screenshots into {@code run/screenshots/} and quits. The scenes are in {@link UiScenes}, {@link MachineScenes}, {@link PowerScenes},
 * {@link SheepScenes} and {@link WorldScenes}, with shared helpers in {@link HarnessActions}. Used to visually verify the
 * mod's rendering in CI-like environments. It does nothing unless the system property is set.
 */
public final class DevScreenshotHarness {
    static int tick = -1;
    private static boolean worldRequested;
    static BlockPos origin = BlockPos.ZERO;
    private static boolean confirmedExperimental;

    /** Every named scene ({@code -PharnessScene=<name>}); with no name, {@link UiScenes#defaultTick} runs. */
    private static final Map<String, BiConsumer<Minecraft, MinecraftServer>> SCENES = Map.ofEntries(
            Map.entry("meter_setups", (mc, server) -> meterSetupsTick(mc, server)),
            Map.entry("interactions", (mc, server) -> interactionsTick(mc, server)),
            Map.entry("new_blocks", (mc, server) -> newBlocksTick(mc, server)),
            Map.entry("keep_contents", (mc, server) -> keepContentsTick(mc, server)),
            Map.entry("showcase", (mc, server) -> showcaseTick(mc, server)),
            Map.entry("altar", (mc, server) -> altarTick(mc, server)),
            Map.entry("wool_packer", (mc, server) -> woolPackerTick(mc, server)),
            Map.entry("perf", (mc, server) -> perfTick(mc, server)),
            Map.entry("magnet_world_check", (mc, server) -> magnetWorldCheckTick(mc, server)),
            Map.entry("world_tour", (mc, server) -> worldTourTick(mc, server)),
            Map.entry("wrench_dismantle", (mc, server) -> wrenchDismantleTick(mc, server)),
            Map.entry("creative_sections", (mc, server) -> creativeSectionsTick(mc, server)),
            Map.entry("chiller", (mc, server) -> chillerTick(mc, server)),
            Map.entry("snow_sheep", (mc, server) -> snowSheepTick(mc, server)),
            Map.entry("ore_line", (mc, server) -> oreLineTick(mc, server)),
            Map.entry("zero_point_spin", (mc, server) -> zeroPointSpinTick(mc, server)),
            Map.entry("thermal_reaction_chamber", (mc, server) -> thermalTick(mc, server)),
            Map.entry("sheep_treadmill", (mc, server) -> sheepTreadmillTick(mc, server)),
            Map.entry("hume_field", (mc, server) -> humeFieldTick(mc, server)),
            Map.entry("echo_chamber", (mc, server) -> echoChamberTick(mc, server)),
            Map.entry("crate_controller", (mc, server) -> crateControllerTick(mc, server)),
            Map.entry("crate", (mc, server) -> crateTick(mc, server)),
            Map.entry("status_panel", (mc, server) -> statusPanelTick(mc, server)),
            Map.entry("herd_counter", (mc, server) -> herdCounterTick(mc, server)),
            Map.entry("grass_seeder", (mc, server) -> grassSeederTick(mc, server)),
            Map.entry("static_generator", (mc, server) -> staticGeneratorTick(mc, server)),
            Map.entry("list_command", (mc, server) -> listCommandTick(mc)),
            Map.entry("square_world", (mc, server) -> squareWorldTick(mc, server)),
            Map.entry("survey_world", (mc, server) -> surveyWorldTick(mc, server)),
            Map.entry("extend_world", (mc, server) -> extendWorldTick(mc, server)),
            Map.entry("blaze_furnace", (mc, server) -> blazeFurnaceTick(mc, server)),
            Map.entry("mycelial_window", (mc, server) -> mycelialWindowTick(mc, server)),
            Map.entry("power_blocks", (mc, server) -> powerBlocksTick(mc, server)),
            Map.entry("upgrades", (mc, server) -> upgradesTick(mc, server)),
            Map.entry("cover", (mc, server) -> coverTick(mc, server, false)),
            Map.entry("cover_sheep", (mc, server) -> coverTick(mc, server, true)),
            Map.entry("fleece_trawler", (mc, server) -> fleeceTrawlerTick(mc, server)),
            Map.entry("io_panel", (mc, server) -> MachineScenes.ioPanelTick(mc, server)),
            Map.entry("io_panel_generators", (mc, server) -> MachineScenes.ioPanelGeneratorsTick(mc, server)),
            Map.entry("mouse_tweaks", (mc, server) -> MouseTweaksScene.tick(mc, server)),
            Map.entry("glitch_sheep", (mc, server) -> GlitchSheepScene.tick(mc, server)),
            Map.entry("wool_sack", (mc, server) -> WoolSackScene.tick(mc, server)),
            Map.entry("tidal_basin", (mc, server) -> tidalBasinTick(mc, server)),
            Map.entry("blue_steel", (mc, server) -> blueSteelTick(mc, server)),
            Map.entry("block_wool", (mc, server) -> blockWoolTick(mc, server)),
            Map.entry("guideme", (mc, server) -> guideMeTick(mc, server)),
            Map.entry("wool_items", (mc, server) -> woolItemsTick(mc, server)),
            Map.entry("generator_fronts", (mc, server) -> generatorFrontsTick(mc, server)),
            Map.entry("sheep_generators", (mc, server) -> sheepGeneratorsTick(mc, server)),
            Map.entry("energy_glow", (mc, server) -> energyGlowTick(mc, server)),
            Map.entry("reworks", (mc, server) -> reworksTick(mc, server)),
            Map.entry("attractor_sides", (mc, server) -> attractorSidesTick(mc, server)),
            Map.entry("attractor_recipe", (mc, server) -> attractorRecipeTick(mc, server)),
            Map.entry("muffler_recipe", (mc, server) -> mufflerRecipeTick(mc, server)),
            Map.entry("config_audit", (mc, server) -> configAuditTick(mc, server)),
            Map.entry("wild_sheep", (mc, server) -> wildSheepTick(mc, server)),
            Map.entry("magnet_sheep", (mc, server) -> magnetSheepTick(mc, server)),
            Map.entry("energy_sheep", (mc, server) -> energySheepTick(mc, server)),
            Map.entry("implosion_chamber", (mc, server) -> implosionChamberTick(mc, server)),
            Map.entry("explosive_sheep", (mc, server) -> explosiveSheepTick(mc, server)),
            Map.entry("themed_sheep", (mc, server) -> themedSheepTick(mc, server)));

    private DevScreenshotHarness() {}

    public static void registerIfEnabled() {
        if (!Boolean.getBoolean("barelyfunctionalcontraptions.screenshotHarness")) return;
        BarelyFunctionalContraptions.LOGGER.warn("Barely Functional Contraptions screenshot harness enabled");
        NeoForge.EVENT_BUS.addListener(DevScreenshotHarness::onScreenOpened);
        NeoForge.EVENT_BUS.addListener(DevScreenshotHarness::onTick);
    }

    private static void onScreenOpened(ScreenEvent.Opening event) {
        if (worldRequested || !(event.getNewScreen() instanceof net.minecraft.client.gui.screens.TitleScreen
                || event.getNewScreen() instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen)) return;
        worldRequested = true;
        Minecraft mc = Minecraft.getInstance();
        String existing = System.getProperty("barelyfunctionalcontraptions.screenshotHarness.world");
        if (existing != null && !existing.isBlank()) {
            // Add to a world that's already there (the test world) instead of starting a fresh one.
            mc.execute(() -> mc.createWorldOpenFlows().openWorld(existing, () -> BarelyFunctionalContraptions.LOGGER.error("Harness could not open world {}", existing)));
            return;
        }
        mc.execute(() -> {
            try {
                LevelSettings settings = new LevelSettings("FR Harness", GameType.CREATIVE, LevelSettings.DifficultySettings.DEFAULT, true, WorldDataConfiguration.DEFAULT);
                String folder = FileUtil.findAvailableName(mc.getLevelSource().getBaseDir(), "FR Harness", "");
                mc.createWorldOpenFlows().createFreshLevel(folder, settings, new WorldOptions(42L, false, false),
                        // The wild_sheep scene needs real terrain (forests, caves); every other scene a flat test world.
                        "wild_sheep".equals(System.getProperty("barelyfunctionalcontraptions.screenshotHarness.scene"))
                                ? net.minecraft.world.level.levelgen.presets.WorldPresets::createNormalWorldDimensions : McTest::testWorldDimensions,
                        new net.minecraft.client.gui.screens.TitleScreen());
            } catch (IOException e) {
                BarelyFunctionalContraptions.LOGGER.error("Harness could not create world", e);
            }
        });
    }

    private static void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        MinecraftServer server = mc.getSingleplayerServer();
        // A mod's loading warnings (not errors) open a screen that waits for "Proceed to main menu": Mouse Tweaks'
        // 26.2 build raises one. Press it, so the harness reaches the title screen.
        if (mc.player == null && McClient.screen(mc) != null && McClient.screen(mc).getClass().getSimpleName().equals("LoadingErrorScreen")) {
            for (var child : McClient.screen(mc).children()) {
                if (child instanceof net.minecraft.client.gui.components.Button button && button.getMessage().getString().equals("Proceed to main menu")) {
                    BarelyFunctionalContraptions.LOGGER.warn("Harness: past the mod loading warnings");
                    button.onPress(new net.minecraft.client.input.KeyEvent(257, 0, 0));
                    break;
                }
            }
        }
        // Opening an existing test world (superflat test dimensions) first asks to confirm its experimental settings.
        if (mc.player == null && McClient.screen(mc) != null && System.getProperty("barelyfunctionalcontraptions.screenshotHarness.world") != null
                && !confirmedExperimental) {
            for (var child : McClient.screen(mc).children()) {
                if (child instanceof net.minecraft.client.gui.components.Button button && button.getMessage().getString().equals("I Know What I'm Doing!")) {
                    confirmedExperimental = true;
                    button.onPress(new net.minecraft.client.input.KeyEvent(257, 0, 0));
                    BarelyFunctionalContraptions.LOGGER.info("Harness: confirmed the world's experimental settings");
                    break;
                }
            }
        }
        if (mc.player == null || server == null || mc.level == null) return;
        tick++;
        McClient.clearToasts(mc);
        String name = System.getProperty("barelyfunctionalcontraptions.screenshotHarness.scene");
        BiConsumer<Minecraft, MinecraftServer> scene = name == null ? null : SCENES.get(name);
        if (scene != null) scene.accept(mc, server);
        else defaultTick(mc, server);
    }
}
