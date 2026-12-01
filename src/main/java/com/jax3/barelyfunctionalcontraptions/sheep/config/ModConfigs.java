package com.jax3.barelyfunctionalcontraptions.sheep.config;

import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.RedstoneMode;
import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.RelativeSide;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Supplier;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * All global configuration for Resourceful Sheep.
 *
 * <p>The {@link #SERVER} config ({@code config/barelyfunctionalcontraptions-sheep-synced.toml}; a copy in {@code <world>/syncedconfig/} overrides it per world) and is
 * synchronised to connected clients by NeoForge, so values that affect what clients display (JEI energy figures,
 * wool colour blending) stay consistent in multiplayer. {@link #CLIENT} holds purely visual preferences.</p>
 *
 * <p>Per-resource values (feeding item, outputs, colours...) live in data-pack JSON, see
 * {@code SheepResourceManager}. Values here act as global defaults and multipliers on top of them.</p>
 */
public final class ModConfigs {
    public static final Server SERVER;
    public static final ModConfigSpec SERVER_SPEC;
    public static final Client CLIENT;
    public static final ModConfigSpec CLIENT_SPEC;

    static {
        var server = new ModConfigSpec.Builder().configure(Server::new);
        SERVER = server.getLeft();
        SERVER_SPEC = server.getRight();
        var client = new ModConfigSpec.Builder().configure(Client::new);
        CLIENT = client.getLeft();
        CLIENT_SPEC = client.getRight();
    }

    private ModConfigs() {}

    /** Reads a config value, falling back to its default before the config file is loaded (e.g. on the main menu). */
    public static <T> T get(ModConfigSpec.ConfigValue<T> value) {
        try {
            return value.get();
        } catch (IllegalStateException notLoaded) {
            return value.getDefault();
        }
    }

    public static int getInt(ModConfigSpec.IntValue value) {
        return get(value);
    }

    public static double getDouble(ModConfigSpec.DoubleValue value) {
        return get(value);
    }

    public static boolean getBool(ModConfigSpec.BooleanValue value) {
        return get(value);
    }

    /**
     * The machine timings sped up by each timing revision: the settings (see {@link #timedValues}), each with its old
     * default and its new one. Revision 1 made the machines about a quarter faster, revision 2 about half as fast again.
     */
    private static final double[][][] TIMING_PASSES = {
            // separator speed, packer ticks, altar ticks, chiller ticks, shears interval (the Powered Furnace's two are gone)
            {{1.0, 1.35}, {40, 30}, {100, 75}, {200, 150}, {20, 15}},
            {{1.35, 2.0}, {30, 20}, {75, 50}, {150, 100}, {15, 10}},
    };

    private static List<ModConfigSpec.ConfigValue<? extends Number>> timedValues() {
        return List.of(SERVER.processingSpeedMultiplier, SERVER.woolPackerTicksPerBale, SERVER.altarTicks,
                SERVER.chillerTicksPerIce, SERVER.automaticShearsInterval);
    }

    /**
     * Brings an existing config file up to the latest machine timings. NeoForge keeps whatever a file already holds,
     * so a changed default never reaches an old file on its own: each pass the file hasn't had yet moves a setting still
     * at that pass's old default to its new one, while one the player changed is left alone. Then records the revision.
     */
    public static void migrate() {
        try {
            if (applyTimingPasses()) SERVER_SPEC.save();
        } catch (IllegalStateException | NullPointerException notLoaded) {
            // A copy received from a server (already migrated there), or not loaded yet: nothing to do.
        }
    }

    /**
     * {@link #migrate()} without saving the file (saving makes NeoForge reload it a moment later, which would undo any
     * value set in memory since, as GameTests do): applies the passes the loaded config hasn't had; false if none.
     */
    public static boolean applyTimingPasses() {
        int revision = SERVER.timingRevision.get();
        if (revision >= TIMING_PASSES.length) return false;
        List<ModConfigSpec.ConfigValue<? extends Number>> values = timedValues();
        for (int pass = revision; pass < TIMING_PASSES.length; pass++) {
            for (int i = 0; i < values.size(); i++) {
                var value = values.get(i);
                double[] change = TIMING_PASSES[pass][i];
                if (change[0] == change[1] || Math.abs(value.get().doubleValue() - change[0]) > 1e-9) continue;
                if (value instanceof ModConfigSpec.IntValue intValue) intValue.set((int) change[1]);
                else if (value instanceof ModConfigSpec.DoubleValue doubleValue) doubleValue.set(change[1]);
            }
        }
        SERVER.timingRevision.set(TIMING_PASSES.length);
        return true;
    }

    public static final class Server {
        // ---------------------------------------------------------------- sheep
        public final ModConfigSpec.BooleanValue feedingEnabled;
        public final ModConfigSpec.IntValue feedingAmountOverride;
        public final ModConfigSpec.BooleanValue allowBabies;
        public final ModConfigSpec.BooleanValue breedingKeepsInfusion;
        public final ModConfigSpec.BooleanValue breedingNeedsBothParents;
        public final ModConfigSpec.BooleanValue allowFeedingShearedSheep;
        public final ModConfigSpec.BooleanValue allowReplacingInfusion;
        public final ModConfigSpec.BooleanValue sameResourceRefreshesUses;
        public final ModConfigSpec.BooleanValue infusionConsumedByShearing;
        public final ModConfigSpec.IntValue infusionUsesOverride;
        public final ModConfigSpec.DoubleValue infusionUsesMultiplier;
        public final ModConfigSpec.IntValue woolDropCountOverride;
        public final ModConfigSpec.DoubleValue shearingBonusChance;
        public final ModConfigSpec.IntValue shearingBonusAmount;
        public final ModConfigSpec.BooleanValue killDropsEnabled;
        public final ModConfigSpec.IntValue killWoolBonus;
        public final ModConfigSpec.BooleanValue killDropsResource;
        public final ModConfigSpec.BooleanValue preserveWoolColour;
        public final ModConfigSpec.BooleanValue feedingParticles;
        public final ModConfigSpec.IntValue infusionCooldownTicks;
        public final ModConfigSpec.BooleanValue creativeConsumesItems;
        public final ModConfigSpec.BooleanValue creativeIgnoresCooldown;
        public final ModConfigSpec.BooleanValue sneakToInspect;
        public final ModConfigSpec.DoubleValue woodSheepChance;
        public final ModConfigSpec.IntValue caveSheepSeconds;
        public final ModConfigSpec.IntValue caveSheepMaxNearby;

        // ---------------------------------------------------------------- separator
        public final ModConfigSpec.IntValue energyCapacity;
        public final ModConfigSpec.IntValue maxEnergyInput;
        public final ModConfigSpec.IntValue defaultEnergyCost;
        public final ModConfigSpec.IntValue energyPerTickOverride;
        public final ModConfigSpec.IntValue defaultProcessingTicks;
        public final ModConfigSpec.IntValue defaultStringOutput;
        public final ModConfigSpec.DoubleValue primaryOutputMultiplier;
        public final ModConfigSpec.DoubleValue bonusPrimaryChance;
        public final ModConfigSpec.DoubleValue energyCostMultiplier;
        public final ModConfigSpec.DoubleValue processingSpeedMultiplier;
        public final ModConfigSpec.IntValue timingRevision;
        public final ModConfigSpec.BooleanValue attractionEnabled;
        public final ModConfigSpec.IntValue attractionRange;
        public final ModConfigSpec.BooleanValue resetProgressWhenUnpowered;
        public final ModConfigSpec.DoubleValue separatorJamChance;
        public final ModConfigSpec.IntValue separatorJamSeconds;
        public final ModConfigSpec.ConfigValue<List<? extends String>> energyInputSides;
        public final ModConfigSpec.ConfigValue<List<? extends String>> itemInputSides;
        public final ModConfigSpec.ConfigValue<List<? extends String>> itemOutputSides;
        public final ModConfigSpec.BooleanValue extractFromAnySide;
        public final ModConfigSpec.BooleanValue autoPushOutputs;
        public final ModConfigSpec.IntValue autoPushInterval;
        public final ModConfigSpec.BooleanValue redstoneControlEnabled;
        public final ModConfigSpec.EnumValue<RedstoneMode> defaultRedstoneMode;
        public final ModConfigSpec.IntValue creativeGeneratorOutput;
        public final ModConfigSpec.IntValue glowPanelSunRate;
        public final ModConfigSpec.IntValue glowPanelLightRate;
        public final ModConfigSpec.IntValue glowPanelCapacity;
        public final ModConfigSpec.IntValue glowPanelOutput;
        public final ModConfigSpec.IntValue glowPanelDustMinutes;
        public final ModConfigSpec.DoubleValue glowPanelDustLoss;
        public final ModConfigSpec.IntValue humeFieldMinPerTick;
        public final ModConfigSpec.IntValue humeFieldMaxPerTick;
        public final ModConfigSpec.IntValue humeFieldPulseInterval;
        public final ModConfigSpec.IntValue humeFieldTicksPerRoll;
        public final ModConfigSpec.IntValue humeFieldSculkRadius;
        public final ModConfigSpec.IntValue humeFieldMaxSculk;
        public final ModConfigSpec.DoubleValue humeFieldSculkSteady;
        public final ModConfigSpec.BooleanValue statsEnabled;
        public final ModConfigSpec.IntValue statsMax;
        public final ModConfigSpec.DoubleValue statsIncreaseChance;
        public final ModConfigSpec.DoubleValue statsDecreaseChance;
        public final ModConfigSpec.DoubleValue statsYieldPerPoint;
        public final ModConfigSpec.DoubleValue statsGrowthPerPoint;
        public final ModConfigSpec.DoubleValue statsEndurancePerPoint;
        public final ModConfigSpec.IntValue handFeedingMaxTier;
        public final ModConfigSpec.IntValue altarBaseEnergy;
        public final ModConfigSpec.IntValue altarHighTierEnergy;
        public final ModConfigSpec.IntValue altarTicks;
        public final ModConfigSpec.DoubleValue altarFizzleChance;
        public final ModConfigSpec.IntValue altarFizzleSeconds;
        public final ModConfigSpec.IntValue altarCapacity;
        public final ModConfigSpec.IntValue altarMaxInput;
        public final ModConfigSpec.IntValue altarSlowness;
        public final ModConfigSpec.IntValue woolPackerCapacity;
        public final ModConfigSpec.IntValue woolPackerMaxInput;
        public final ModConfigSpec.IntValue woolPackerEnergyPerBale;
        public final ModConfigSpec.IntValue woolPackerTicksPerBale;
        public final ModConfigSpec.DoubleValue woolPackerLooseChance;
        public final ModConfigSpec.DoubleValue baleYield;
        public final ModConfigSpec.DoubleValue baleEnergy;
        public final ModConfigSpec.DoubleValue baleTime;
        public final ModConfigSpec.BooleanValue woollenBootsMuffle;
        public final ModConfigSpec.IntValue treadmillPower;
        public final ModConfigSpec.IntValue treadmillAttractRadius;
        public final ModConfigSpec.IntValue treadmillTicksPerWheat;
        public final ModConfigSpec.IntValue treadmillWalkTicks;
        public final ModConfigSpec.IntValue treadmillRestTicks;
        public final ModConfigSpec.DoubleValue treadmillEnduranceBonus;
        public final ModConfigSpec.DoubleValue treadmillSpeedBonus;
        public final ModConfigSpec.DoubleValue treadmillShearedBonus;
        public final ModConfigSpec.IntValue treadmillCapacity;
        public final ModConfigSpec.IntValue treadmillOutput;
        public final ModConfigSpec.BooleanValue muffleVibrations;
        public final ModConfigSpec.IntValue thermalPowerPerPair;
        public final ModConfigSpec.DoubleValue thermalFalloff;
        public final ModConfigSpec.IntValue thermalMaxPairs;
        public final ModConfigSpec.IntValue thermalRadius;
        public final ModConfigSpec.IntValue thermalWaterPerTick;
        public final ModConfigSpec.IntValue thermalTankCapacity;
        public final ModConfigSpec.IntValue thermalBoostTicks;
        public final ModConfigSpec.DoubleValue thermalBoostMultiplier;
        public final ModConfigSpec.DoubleValue thermalImbalancePenalty;
        public final ModConfigSpec.IntValue thermalUnstableTicks;
        public final ModConfigSpec.BooleanValue thermalMeltdownExplodes;
        public final ModConfigSpec.DoubleValue thermalMeltdownPower;
        public final ModConfigSpec.IntValue thermalFatigueTicks;
        public final ModConfigSpec.IntValue thermalCapacity;
        public final ModConfigSpec.IntValue thermalOutput;
        public final ModConfigSpec.ConfigValue<List<? extends String>> thermalHotSources;
        public final ModConfigSpec.ConfigValue<List<? extends String>> thermalColdSources;
        public final ModConfigSpec.IntValue echoPowerPerSheep;
        public final ModConfigSpec.DoubleValue echoFalloff;
        public final ModConfigSpec.IntValue echoMaxSheep;
        public final ModConfigSpec.IntValue echoRadius;
        public final ModConfigSpec.IntValue echoListenRadius;
        public final ModConfigSpec.IntValue echoWindowTicks;
        public final ModConfigSpec.IntValue echoQuietBelow;
        public final ModConfigSpec.IntValue echoLoudAbove;
        public final ModConfigSpec.IntValue echoSleepTicks;
        public final ModConfigSpec.IntValue echoWakeTicks;
        public final ModConfigSpec.IntValue echoShriekTicks;
        public final ModConfigSpec.IntValue echoShriekCooldown;
        public final ModConfigSpec.IntValue echoShriekRadius;
        public final ModConfigSpec.IntValue echoDarknessTicks;
        public final ModConfigSpec.IntValue echoCapacity;
        public final ModConfigSpec.IntValue echoOutput;
        public final ModConfigSpec.ConfigValue<List<? extends String>> echoSources;
        public final ModConfigSpec.IntValue staticPowerPerSheep;
        public final ModConfigSpec.DoubleValue staticFalloff;
        public final ModConfigSpec.IntValue staticMaxSheep;
        public final ModConfigSpec.IntValue staticRadius;
        public final ModConfigSpec.IntValue staticMaxCombs;
        public final ModConfigSpec.DoubleValue staticCombReach;
        public final ModConfigSpec.ConfigValue<List<? extends String>> staticSheepPower;
        public final ModConfigSpec.IntValue staticArcTicks;
        public final ModConfigSpec.IntValue staticDomeCapacity;
        public final ModConfigSpec.DoubleValue staticShockAt;
        public final ModConfigSpec.DoubleValue staticShockStrength;
        public final ModConfigSpec.IntValue staticWearTicks;
        public final ModConfigSpec.DoubleValue staticWaxedEfficiency;
        public final ModConfigSpec.IntValue staticCapacity;
        public final ModConfigSpec.IntValue staticOutput;
        public final ModConfigSpec.IntValue statusPanelRows;
        public final ModConfigSpec.IntValue statusPanelRange;
        public final ModConfigSpec.IntValue statusPanelRefresh;
        public final ModConfigSpec.IntValue statusPanelMaxWidth;
        public final ModConfigSpec.IntValue statusPanelMaxHeight;
        public final ModConfigSpec.IntValue crateStacks;
        public final ModConfigSpec.IntValue crateStacksPerBale;
        public final ModConfigSpec.IntValue crateMaxBales;
        public final ModConfigSpec.BooleanValue crateBursting;
        public final ModConfigSpec.DoubleValue crateBurstChance;
        public final ModConfigSpec.IntValue crateBurstItems;
        public final ModConfigSpec.IntValue trawlerHaulTicks;
        public final ModConfigSpec.IntValue trawlerMaxSheep;
        public final ModConfigSpec.IntValue trawlerMinPool;
        public final ModConfigSpec.DoubleValue trawlerLureChance;
        public final ModConfigSpec.IntValue trawlerLureUses;
        public final ModConfigSpec.DoubleValue trawlerTangleChance;
        public final ModConfigSpec.DoubleValue trawlerStraySheepChance;
        public final ModConfigSpec.DoubleValue trawlerWaterBonus;
        public final ModConfigSpec.DoubleValue trawlerRainBonus;
        public final ModConfigSpec.IntValue implosionRadius;
        public final ModConfigSpec.IntValue implosionSparkInterval;
        public final ModConfigSpec.IntValue implosionSparkEnergy;
        public final ModConfigSpec.IntValue implosionBatch;
        public final ModConfigSpec.DoubleValue implosionSpillChance;
        public final ModConfigSpec.IntValue implosionSpillCount;
        public final ModConfigSpec.IntValue implosionCapacity;
        public final ModConfigSpec.IntValue implosionMaxInput;
        public final ModConfigSpec.IntValue explosiveRegrowSeconds;
        public final ModConfigSpec.IntValue energySheepCapacity;
        public final ModConfigSpec.IntValue energySheepDrainRadius;
        public final ModConfigSpec.IntValue energySheepDrainPerTick;
        public final ModConfigSpec.IntValue energySheepChargeRadius;
        public final ModConfigSpec.IntValue energySheepChargePerTick;
        public final ModConfigSpec.IntValue magnetSheepRadius;
        public final ModConfigSpec.IntValue magnetSheepBagStacks;
        public final ModConfigSpec.DoubleValue magnetSheepFlipChance;
        public final ModConfigSpec.IntValue magnetSheepRestSeconds;
        public final ModConfigSpec.BooleanValue magnetSheepPullsPlayerDrops;
        public final ModConfigSpec.IntValue crateControllerRange;
        public final ModConfigSpec.IntValue crateControllerMaxCrates;
        public final ModConfigSpec.DoubleValue speedUpgradeTime;
        public final ModConfigSpec.DoubleValue speedUpgradeEnergy;
        public final ModConfigSpec.DoubleValue efficiencyUpgradeTime;
        public final ModConfigSpec.DoubleValue efficiencyUpgradeEnergy;
        public final ModConfigSpec.DoubleValue secondUpgradeStrength;
        public final ModConfigSpec.DoubleValue capacityUpgradeMultiplier;
        public final ModConfigSpec.IntValue rangeUpgradeBlocks;
        public final ModConfigSpec.IntValue yieldUpgradeBonus;
        public final ModConfigSpec.IntValue herdRadius;
        public final ModConfigSpec.IntValue herdInterval;
        public final ModConfigSpec.IntValue herdSignalPerSheep;
        public final ModConfigSpec.DoubleValue herdLowInfusion;
        public final ModConfigSpec.IntValue herdFullTarget;
        public final ModConfigSpec.BooleanValue herdDoubleCount;
        public final ModConfigSpec.IntValue herdSteadySeconds;
        public final ModConfigSpec.IntValue seederRadius;
        public final ModConfigSpec.IntValue seederInterval;
        public final ModConfigSpec.IntValue seederBoneMealBlocks;
        public final ModConfigSpec.IntValue seederEnergyPerTick;
        public final ModConfigSpec.IntValue seederWaterPerBlock;
        public final ModConfigSpec.DoubleValue seederGrazeMultiplier;
        public final ModConfigSpec.DoubleValue seederShortGrass;
        public final ModConfigSpec.BooleanValue seederOvergrowth;
        public final ModConfigSpec.DoubleValue seederOvergrowthChance;
        public final ModConfigSpec.IntValue seederCapacity;
        public final ModConfigSpec.IntValue seederMaxInput;
        public final ModConfigSpec.IntValue seederTankCapacity;
        public final ModConfigSpec.IntValue chillerRadius;
        public final ModConfigSpec.IntValue chillerMaxSources;
        public final ModConfigSpec.DoubleValue chillerFalloff;
        public final ModConfigSpec.IntValue chillerFrostSeconds;
        public final ModConfigSpec.IntValue chillerThawSeconds;
        public final ModConfigSpec.IntValue chillerTicksPerIce;
        public final ModConfigSpec.IntValue chillerWaterPerIce;
        public final ModConfigSpec.IntValue chillerTankCapacity;
        public final ModConfigSpec.ConfigValue<List<? extends String>> chillerColdSources;
        public final ModConfigSpec.IntValue blazeFurnaceRadius;
        public final ModConfigSpec.IntValue blazeFurnaceMaxHeaters;
        public final ModConfigSpec.DoubleValue blazeFurnaceFalloff;
        public final ModConfigSpec.IntValue blazeFurnaceCapacity;
        public final ModConfigSpec.DoubleValue blazeFurnaceFireChance;
        public final ModConfigSpec.IntValue blazeFurnaceOutput;
        public final ModConfigSpec.IntValue automaticShearsInterval;
        public final ModConfigSpec.DoubleValue automaticShearsNickChance;
        public final ModConfigSpec.IntValue automaticShearsEnergyPerShear;
        public final ModConfigSpec.IntValue automaticShearsEnergyCapacity;
        public final ModConfigSpec.IntValue automaticShearsMaxEnergyInput;
        public final ModConfigSpec.IntValue reservoirWaterPerSecond;
        public final ModConfigSpec.IntValue reservoirCapacity;
        public final ModConfigSpec.BooleanValue reservoirRequireInfinite;
        public final ModConfigSpec.IntValue reservoirOutputPerTick;
        public final ModConfigSpec.IntValue energyCubeCapacityPerCube;
        public final ModConfigSpec.IntValue energyCubeTransferPerCube;
        public final ModConfigSpec.IntValue energyCubeMaxGroupSize;
        public final ModConfigSpec.BooleanValue energyCubeAutoOutput;
        public final ModConfigSpec.IntValue zpeEnergyPerBlock;
        public final ModConfigSpec.IntValue zpeMinGap;
        public final ModConfigSpec.IntValue zpeMaxRange;
        public final ModConfigSpec.IntValue zpeCapacity;
        public final ModConfigSpec.IntValue zpeMaxOutput;
        public final ModConfigSpec.DoubleValue zpeBeamDamage;
        public final ModConfigSpec.IntValue zpeBeamBurnSeconds;
        public final ModConfigSpec.IntValue zpeMaxDragons;
        public final ModConfigSpec.DoubleValue zpeDragonBonus;
        public final ModConfigSpec.IntValue cableTransferRate;
        public final ModConfigSpec.IntValue tankCapacityPerTank;
        public final ModConfigSpec.IntValue tankTransferPerTank;
        public final ModConfigSpec.IntValue tankMaxGroupSize;
        public final ModConfigSpec.BooleanValue tankAutoOutput;
        public final ModConfigSpec.IntValue cableMaxNetworkSize;
        public final ModConfigSpec.IntValue pipeTransferRate;
        public final ModConfigSpec.IntValue pipeMaxNetworkSize;
        public final ModConfigSpec.IntValue itemPipeTransferRate;
        public final ModConfigSpec.IntValue itemPipeMaxNetworkSize;

        // ---------------------------------------------------------------- /bfc generate
        public final ModConfigSpec.ConfigValue<List<? extends String>> generatorAllowedTabs;
        public final ModConfigSpec.BooleanValue generatorRequireStackable;

        Server(ModConfigSpec.Builder b) {
            b.comment("Resource infusion of sheep. Per-resource settings live in data/<namespace>/barelyfunctionalcontraptions/sheep_resources/*.json")
                    .translation("barelyfunctionalcontraptions.configuration.sheep").push("sheep");
            feedingEnabled = b.comment("Allow players to infuse sheep by right-clicking them with a resource.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.feedingEnabled").define("feedingEnabled", true);
            feedingAmountOverride = b.comment("Items consumed per feeding. -1 uses each resource definition's 'feeding_amount'.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.feedingAmountOverride").defineInRange("feedingAmountOverride", -1, -1, 64);
            allowBabies = b.comment("Allow lambs to be infused (their wool is only dropped once grown).")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.allowBabies").define("allowBabies", false);
            breedingKeepsInfusion = b.comment("Lambs bred from infused sheep are born infused with a parent's resource, with a full set of",
                            "shearings. Two parents with different resources pass on one of the two at random.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.breedingKeepsInfusion").define("breedingKeepsInfusion", true);
            breedingNeedsBothParents = b.comment("Only pass the infusion on when both parents are infused (otherwise one infused parent is enough).")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.breedingNeedsBothParents").define("breedingNeedsBothParents", false);
            allowFeedingShearedSheep = b.comment("Allow infusing a sheep that is currently sheared; its wool regrows infused.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.allowFeedingShearedSheep").define("allowFeedingShearedSheep", true);
            allowReplacingInfusion = b.comment("Allow feeding a different resource to an already-infused sheep, replacing the old infusion (the old one is lost).")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.allowReplacingInfusion").define("allowReplacingInfusion", false);
            sameResourceRefreshesUses = b.comment("Feeding the same resource again tops the remaining shear count back up to full.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.sameResourceRefreshesUses").define("sameResourceRefreshesUses", true);
            infusionConsumedByShearing = b.comment("If true, each shearing uses up one 'use' of the infusion; when none remain the sheep returns to normal.",
                            "If false, infusions are PERMANENT (turns sheep into an unlimited generator - not recommended for survival packs).")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.infusionConsumedByShearing").define("infusionConsumedByShearing", true);
            infusionUsesOverride = b.comment("Shearings every infusion lasts, for every wool type (built-in, generated and data-pack ones).",
                            "-1 uses each resource definition's own 'infusion_uses' (9 for blocks, 1 for gems...). The multiplier below still applies.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.infusionUsesOverride").defineInRange("infusionUsesOverride", 100, -1, 1_000_000);
            infusionUsesMultiplier = b.comment("Multiplier applied to each resource's 'infusion_uses' (number of shearings an infusion lasts). Result is rounded, minimum 1.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.infusionUsesMultiplier").defineInRange("infusionUsesMultiplier", 1.0, 0.01, 100.0);
            woolDropCountOverride = b.comment("Infused wool items dropped per shearing. -1 uses each resource definition's 'wool_drop_count'.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.woolDropCountOverride").defineInRange("woolDropCountOverride", -1, -1, 64);
            shearingBonusChance = b.comment("Chance (0-1) for a shearing to drop bonus infused wool.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.shearingBonusChance").defineInRange("shearingBonusChance", 0.0, 0.0, 1.0);
            shearingBonusAmount = b.comment("Number of bonus infused wool items when the shearing bonus triggers.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.shearingBonusAmount").defineInRange("shearingBonusAmount", 1, 0, 64);
            killDropsEnabled = b.comment("Killing an infused sheep that still has its wool drops its resource wool and the resource itself, a little more than shearing it.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.killDropsEnabled").define("killDropsEnabled", true);
            killWoolBonus = b.comment("Extra resource wool a killed infused sheep drops on top of what one shearing gives.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.killWoolBonus").defineInRange("killWoolBonus", 1, 0, 64);
            killDropsResource = b.comment("Whether a killed infused sheep also drops the resource itself (one Mechanical Separator roll of its primary output, e.g. 2-4 Raw Gold).")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.killDropsResource").define("killDropsResource", true);
            preserveWoolColour = b.comment("If true an infused sheep's wool keeps a hint of its dye colour; if false it shows only the resource colour.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.preserveWoolColour").define("preserveWoolColour", true);
            feedingParticles = b.comment("Show resource-coloured particles and play a sound when a sheep is infused.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.feedingParticles").define("feedingParticles", true);
            infusionCooldownTicks = b.comment("Ticks after an infusion runs out before the sheep can be infused again. 0 disables.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.infusionCooldownTicks").defineInRange("infusionCooldownTicks", 0, 0, 24000 * 10);
            creativeConsumesItems = b.comment("Whether feeding consumes items for players in creative mode.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.creativeConsumesItems").define("creativeConsumesItems", false);
            creativeIgnoresCooldown = b.comment("Whether creative-mode players bypass the infusion cooldown and replacement restrictions.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.creativeIgnoresCooldown").define("creativeIgnoresCooldown", true);
            sneakToInspect = b.comment("Sneak + right-click a sheep with an empty hand to see its infusion in the action bar.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.sneakToInspect").define("sneakToInspect", true);
            b.pop();

            b.comment("Wood and Stone sheep found in the wild, already infused for their full shearings.").translation("barelyfunctionalcontraptions.configuration.natural_spawns").push("natural_spawns");
            woodSheepChance = b.comment("Chance (0-1) that a sheep spawning naturally in a forest or taiga (biome tag barelyfunctionalcontraptions:wood_sheep_spawn_in) is a Wood sheep. 0 = never.")
                    .translation("barelyfunctionalcontraptions.configuration.natural_spawns.woodSheepChance").defineInRange("woodSheepChance", 0.2, 0.0, 1.0);
            caveSheepSeconds = b.comment("Every this many seconds each player gets one try at Stone sheep appearing on a stone cave floor 24 to 48 blocks away (biome tag barelyfunctionalcontraptions:stone_sheep_spawn_in). 0 = never.")
                    .translation("barelyfunctionalcontraptions.configuration.natural_spawns.caveSheepSeconds").defineInRange("caveSheepSeconds", 30, 0, 3_600);
            caveSheepMaxNearby = b.comment("No more Stone sheep appear where this many are already within 48 blocks.")
                    .translation("barelyfunctionalcontraptions.configuration.natural_spawns.caveSheepMaxNearby").defineInRange("caveSheepMaxNearby", 3, 1, 32);
            b.pop();

            b.comment("Bookkeeping: which machine-speed pass this file has had. Leave it alone.").translation("barelyfunctionalcontraptions.configuration.revision").push("revision");
            timingRevision = b.comment("How many of the machines' speed-ups have been applied (2 = both): settings still at their old defaults were moved to the new ones; anything you had changed was left as it was.")
                    .translation("barelyfunctionalcontraptions.configuration.revision.timingRevision").defineInRange("timingRevision", 0, 0, 100);
            b.pop();

            b.comment("Sheep attraction: a Blaze Sheep Furnace, Snow Sheep Chiller, Thermal Reaction Chamber, Echo Chamber or Static Generator with a Sheep Attractor fitted calls its sheep back into its working area when one wanders a little way out").translation("barelyfunctionalcontraptions.configuration.sheep_attraction").push("sheep_attraction");
            attractionEnabled = b.comment("Whether Sheep Attractors work at all.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep_attraction.enabled").define("enabled", true);
            attractionRange = b.comment("How far outside the working area, in blocks, a sheep is still called back. The area outline shows it faintly.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep_attraction.range").defineInRange("range", 4, 0, 16);
            b.pop();

            b.comment("Mechanical Separator machine").translation("barelyfunctionalcontraptions.configuration.separator").push("separator");
            energyCapacity = b.comment("Internal FE buffer size.")
                    .translation("barelyfunctionalcontraptions.configuration.separator.energyCapacity").defineInRange("energyCapacity", 100_000, 1, Integer.MAX_VALUE);
            maxEnergyInput = b.comment("Maximum FE accepted per tick (per insertion call).")
                    .translation("barelyfunctionalcontraptions.configuration.separator.maxEnergyInput").defineInRange("maxEnergyInput", 1_000, 1, Integer.MAX_VALUE);
            defaultEnergyCost = b.comment("Total FE to separate one wool when a resource/recipe does not specify 'energy_cost'.")
                    .translation("barelyfunctionalcontraptions.configuration.separator.defaultEnergyCost").defineInRange("defaultEnergyCost", 20_000, 0, Integer.MAX_VALUE);
            energyPerTickOverride = b.comment("If > 0, the machine always uses exactly this much FE per tick (total = this x processing ticks),",
                            "ignoring per-recipe energy costs. 0 = derive per-tick usage from each recipe's total energy cost.")
                    .translation("barelyfunctionalcontraptions.configuration.separator.energyPerTickOverride").defineInRange("energyPerTickOverride", 0, 0, Integer.MAX_VALUE);
            defaultProcessingTicks = b.comment("Processing time in ticks when a resource/recipe does not specify 'processing_ticks'.")
                    .translation("barelyfunctionalcontraptions.configuration.separator.defaultProcessingTicks").defineInRange("defaultProcessingTicks", 100, 1, 72_000);
            defaultStringOutput = b.comment("String produced per wool when a resource does not specify 'secondary_count'.")
                    .translation("barelyfunctionalcontraptions.configuration.separator.defaultStringOutput").defineInRange("defaultStringOutput", 2, 0, 64);
            primaryOutputMultiplier = b.comment("Multiplier on the primary (resource) output. Fractions are applied as a chance for one extra item.")
                    .translation("barelyfunctionalcontraptions.configuration.separator.primaryOutputMultiplier").defineInRange("primaryOutputMultiplier", 1.0, 0.0, 64.0);
            bonusPrimaryChance = b.comment("Global chance (0-1) to produce one extra primary output per operation, in addition to any per-resource bonus.")
                    .translation("barelyfunctionalcontraptions.configuration.separator.bonusPrimaryChance").defineInRange("bonusPrimaryChance", 0.0, 0.0, 1.0);
            energyCostMultiplier = b.comment("Efficiency multiplier on total energy cost. 0.5 = half the FE per operation.")
                    .translation("barelyfunctionalcontraptions.configuration.separator.energyCostMultiplier").defineInRange("energyCostMultiplier", 1.0, 0.0, 100.0);
            processingSpeedMultiplier = b.comment("Speed multiplier. 2.0 = operations take half as many ticks as each wool's processing_ticks (total energy is unchanged).")
                    .translation("barelyfunctionalcontraptions.configuration.separator.processingSpeedMultiplier").defineInRange("processingSpeedMultiplier", 2.0, 0.01, 100.0);
            resetProgressWhenUnpowered = b.comment("If true, progress resets when the machine runs out of energy instead of pausing.")
                    .translation("barelyfunctionalcontraptions.configuration.separator.resetProgressWhenUnpowered").define("resetProgressWhenUnpowered", false);
            separatorJamChance = b.comment("Chance (0-1) that the separator jams when it starts on a different wool from the last one: lint from",
                            "the old wool clogs it. 0 = it never jams.")
                    .translation("barelyfunctionalcontraptions.configuration.separator.jamChance").defineInRange("jamChance", 0.1, 0.0, 1.0);
            separatorJamSeconds = b.comment("Seconds a jam lasts before it shakes itself clear. Shears on the separator clear it at once.")
                    .translation("barelyfunctionalcontraptions.configuration.separator.jamSeconds").defineInRange("jamSeconds", 10, 1, 3600);
            String sideHelp = "Valid values: FRONT, BACK, LEFT, RIGHT, TOP, BOTTOM (relative to the machine's front face).";
            energyInputSides = b.comment("Sides that accept FE.", sideHelp)
                    .translation("barelyfunctionalcontraptions.configuration.separator.energyInputSides").defineListAllowEmpty("energyInputSides", List.of("BACK", "LEFT", "RIGHT", "TOP", "BOTTOM"), () -> "BACK", ModConfigs::isSide);
            itemInputSides = b.comment("Sides through which hoppers/pipes may insert wool.", sideHelp)
                    .translation("barelyfunctionalcontraptions.configuration.separator.itemInputSides").defineListAllowEmpty("itemInputSides", List.of("TOP", "BACK", "LEFT", "RIGHT"), () -> "TOP", ModConfigs::isSide);
            itemOutputSides = b.comment("Sides through which hoppers/pipes may extract outputs, and that outputs are auto-pushed into.", sideHelp)
                    .translation("barelyfunctionalcontraptions.configuration.separator.itemOutputSides").defineListAllowEmpty("itemOutputSides", List.of("BOTTOM"), () -> "BOTTOM", ModConfigs::isSide);
            extractFromAnySide = b.comment("Whether pipes (and other mods' item handlers) may take outputs from every side that has one, input sides",
                            "included, like the Automatic Shears. Off: only from itemOutputSides. Automatic pushing always uses itemOutputSides.")
                    .translation("barelyfunctionalcontraptions.configuration.separator.pipesTakeOutputsFromAnySide").define("pipesTakeOutputsFromAnySide", true);
            autoPushOutputs = b.comment("Automatically push outputs into inventories adjacent to output sides.")
                    .translation("barelyfunctionalcontraptions.configuration.separator.autoPushOutputs").define("autoPushOutputs", true);
            autoPushInterval = b.comment("Ticks between automatic output pushes.")
                    .translation("barelyfunctionalcontraptions.configuration.separator.autoPushInterval").defineInRange("autoPushInterval", 10, 1, 1200);
            redstoneControlEnabled = b.comment("Allow players to change the redstone mode from the GUI. If false every machine uses defaultRedstoneMode.")
                    .translation("barelyfunctionalcontraptions.configuration.separator.redstoneControlEnabled").define("redstoneControlEnabled", true);
            defaultRedstoneMode = b.comment("Redstone mode for newly placed machines.")
                    .translation("barelyfunctionalcontraptions.configuration.separator.defaultRedstoneMode").defineEnum("defaultRedstoneMode", RedstoneMode.IGNORED);
            b.pop();

            b.comment("Creative Generator (creative-only infinite FE source for testing)").translation("barelyfunctionalcontraptions.configuration.creative_generator").push("creative_generator");
            creativeGeneratorOutput = b.comment("FE pushed into each adjacent energy receiver per tick (receivers still apply their own input limits). 0 disables pushing.")
                    .translation("barelyfunctionalcontraptions.configuration.creative_generator.creativeGeneratorOutput").defineInRange("creativeGeneratorOutput", 1_000_000, 0, Integer.MAX_VALUE);
            b.pop();

            b.comment("Glow Panel (makes FE from sunlight, or from block light or a Glow Ink sheep over it)").translation("barelyfunctionalcontraptions.configuration.glow_panel").push("glow_panel");
            glowPanelSunRate = b.comment("FE/t in full sunlight. Scales down with the sky light (time of day, weather, shade).")
                    .translation("barelyfunctionalcontraptions.configuration.glow_panel.sunRate").defineInRange("sunRate", 60, 0, 1_000_000);
            glowPanelLightRate = b.comment("FE/t under block light 15 (glowstone, or a Glow Ink sheep over it). Scales with the light level; the panel uses whichever of sun or block light gives more.")
                    .translation("barelyfunctionalcontraptions.configuration.glow_panel.lightRate").defineInRange("lightRate", 40, 0, 1_000_000);
            glowPanelCapacity = b.comment("FE each panel stores.")
                    .translation("barelyfunctionalcontraptions.configuration.glow_panel.capacity").defineInRange("capacity", 10_000, 1, Integer.MAX_VALUE);
            glowPanelOutput = b.comment("Most FE a panel pushes into the blocks beside and below it per tick, in total.")
                    .translation("barelyfunctionalcontraptions.configuration.glow_panel.outputPerTick").defineInRange("outputPerTick", 1_000, 0, Integer.MAX_VALUE);
            glowPanelDustMinutes = b.comment("Minutes for a panel to gather a full coat of dust. Rain on it washes it clean, and so does a Brush. 0 = no dust.")
                    .translation("barelyfunctionalcontraptions.configuration.glow_panel.dustMinutes").defineInRange("dustMinutes", 30, 0, 100_000);
            glowPanelDustLoss = b.comment("Share of its power a fully dusty panel loses (0-1); a half-dusty one loses half that.")
                    .translation("barelyfunctionalcontraptions.configuration.glow_panel.dustLoss").defineInRange("dustLoss", 0.5, 0.0, 1.0);
            b.pop();

            b.comment("Hume Field Generator (late game, 2x2x3). Every ticksPerRoll ticks its field rolls a random amount of FE per tick",
                    "between minPerTick and maxPerTick, and pushes that much each tick straight into whatever touches it. It has no buffer:",
                    "whatever isn't taken that tick is lost. Every pulseInterval ticks its field pulses (sparks and a hum, just for show).").translation("barelyfunctionalcontraptions.configuration.hume_field_generator").push("hume_field_generator");
            humeFieldMinPerTick = b.comment("Least FE it makes in a tick.")
                    .translation("barelyfunctionalcontraptions.configuration.hume_field_generator.minPerTick").defineInRange("minPerTick", 200, 0, 1_000_000);
            humeFieldMaxPerTick = b.comment("Most FE it makes in a tick (if it's below minPerTick, the two are swapped).")
                    .translation("barelyfunctionalcontraptions.configuration.hume_field_generator.maxPerTick").defineInRange("maxPerTick", 1_200, 0, 1_000_000);
            humeFieldTicksPerRoll = b.comment("Ticks each random amount lasts before its field rolls a new one (20 = a second; 1 = a new one every tick).")
                    .translation("barelyfunctionalcontraptions.configuration.hume_field_generator.ticksPerRoll").defineInRange("ticksPerRoll", 20, 1, 72_000);
            humeFieldPulseInterval = b.comment("Ticks between its field's pulses, a burst of sparks and a hum (20 = a second). 0: it never pulses.")
                    .translation("barelyfunctionalcontraptions.configuration.hume_field_generator.pulseInterval").defineInRange("pulseInterval", 100, 0, 72_000);
            humeFieldSculkRadius = b.comment("How far round the machine (in blocks) Sculk sheep steady its field.")
                    .translation("barelyfunctionalcontraptions.configuration.hume_field_generator.sculkRadius").defineInRange("sculkRadius", 4, 0, 16);
            humeFieldMaxSculk = b.comment("Most Sculk sheep that count. 0: sheep don't steady it.")
                    .translation("barelyfunctionalcontraptions.configuration.hume_field_generator.maxSculkSheep").defineInRange("maxSculkSheep", 4, 0, 16);
            humeFieldSculkSteady = b.comment("How much each Sculk sheep narrows the random range towards its middle (0.2 = a fifth).",
                            "The range never narrows to nothing: at most 95%.")
                    .translation("barelyfunctionalcontraptions.configuration.hume_field_generator.sculkSteadyPerSheep").defineInRange("sculkSteadyPerSheep", 0.2, 0.0, 1.0);
            b.pop();

            b.comment("Sheep stats from breeding: Yield, Growth and Endurance, each 1 (wild) to maxStat. A lamb gets its parents' average, with a chance of one more.").translation("barelyfunctionalcontraptions.configuration.sheep_stats").push("sheep_stats");
            statsEnabled = b.comment("Whether bred stats are passed on and have any effect. Off: every sheep acts like a wild one (stats already bred are kept).")
                    .translation("barelyfunctionalcontraptions.configuration.sheep_stats.enabled").define("enabled", true);
            statsMax = b.comment("Highest a stat can reach.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep_stats.maxStat").defineInRange("maxStat", 10, 1, 100);
            statsIncreaseChance = b.comment("Chance (0-1) that each of a lamb's stats comes out one higher than its parents' average.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep_stats.increaseChance").defineInRange("increaseChance", 0.25, 0.0, 1.0);
            statsDecreaseChance = b.comment("Chance (0-1) that each of a lamb's stats comes out one lower than its parents' average.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep_stats.decreaseChance").defineInRange("decreaseChance", 0.05, 0.0, 1.0);
            statsYieldPerPoint = b.comment("Yield: extra wool per shearing for each point above 1, as a share of the normal amount. 0.15 = Yield 10 shears 2.35 times as much (fractions are a chance of one more).")
                    .translation("barelyfunctionalcontraptions.configuration.sheep_stats.yieldPerPoint").defineInRange("yieldPerPoint", 0.15, 0.0, 10.0);
            statsGrowthPerPoint = b.comment("Growth: chance per second, for each point above 1, that a sheared sheep regrows its wool on its own without eating grass. 0.01 = Growth 10 regrows in about 11 seconds on average.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep_stats.growthPerPoint").defineInRange("growthPerPoint", 0.01, 0.0, 1.0);
            statsEndurancePerPoint = b.comment("Endurance: extra shearings an infusion lasts for each point above 1, as a share of its normal uses. 0.1 = Endurance 10 lasts 1.9 times as long.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep_stats.endurancePerPoint").defineInRange("endurancePerPoint", 0.1, 0.0, 10.0);
            b.pop();

            b.comment("Infusion Altar (FE-powered; infuses the sheep beside it, with catalysts for the higher tiers; each resource's tier and catalysts are in its definition's 'altar' block)").translation("barelyfunctionalcontraptions.configuration.infusion_altar").push("infusion_altar");
            // Replaces altarOnlyFromTier (tier 2 and up altar-only), under a new name so older config files pick up the new default.
            handFeedingMaxTier = b.comment("The highest tier of sheep that can still be fed by hand; everything above it is infused at an Infusion Altar. Most sheep are tier 1; the Wither, Dragon and Warden sheep are tier 2.",
                            "0 = every sheep needs the altar (the default). 1 = tier 1 sheep can be fed by hand again, as before. 3 = every sheep can be fed by hand.")
                    .translation("barelyfunctionalcontraptions.configuration.infusion_altar.handFeedingMaxTier").defineInRange("handFeedingMaxTier", 0, 0, 3);
            altarBaseEnergy = b.comment("FE a tier 1 infusion takes at the altar, when its definition doesn't say.")
                    .translation("barelyfunctionalcontraptions.configuration.infusion_altar.baseEnergy").defineInRange("baseEnergy", 20_000, 0, Integer.MAX_VALUE);
            altarHighTierEnergy = b.comment("FE a tier 2 or 3 infusion takes, when its definition doesn't say.")
                    .translation("barelyfunctionalcontraptions.configuration.infusion_altar.highTierEnergy").defineInRange("highTierEnergy", 200_000, 0, Integer.MAX_VALUE);
            altarTicks = b.comment("Ticks one infusion takes at the altar (the energy is spread over them).")
                    .translation("barelyfunctionalcontraptions.configuration.infusion_altar.ticks").defineInRange("ticks", 50, 1, 72_000);
            altarFizzleChance = b.comment("Chance (0-1) that a finished infusion fizzles instead of taking: one of its catalysts is used up, the",
                            "resource isn't, the sheep isn't infused, and progress falls back to half. 0 = it never fizzles.")
                    .translation("barelyfunctionalcontraptions.configuration.infusion_altar.fizzleChance").defineInRange("fizzleChance", 0.1, 0.0, 1.0);
            altarFizzleSeconds = b.comment("Seconds the altar smokes after a fizzle before it carries on.")
                    .translation("barelyfunctionalcontraptions.configuration.infusion_altar.fizzleSeconds").defineInRange("fizzleSeconds", 5, 0, 3600);
            altarCapacity = b.comment("FE the altar stores.")
                    .translation("barelyfunctionalcontraptions.configuration.infusion_altar.energyCapacity").defineInRange("energyCapacity", 250_000, 1, Integer.MAX_VALUE);
            altarMaxInput = b.comment("Most FE the altar accepts per tick.")
                    .translation("barelyfunctionalcontraptions.configuration.infusion_altar.maxEnergyInput").defineInRange("maxEnergyInput", 5_000, 1, Integer.MAX_VALUE);
            altarSlowness = b.comment("Level of Slowness on the sheep while the altar infuses it, so it doesn't wander off; taken off when the infusion ends. Only the sheep is slowed. 5 = nearly still, 0 = off.")
                    .translation("barelyfunctionalcontraptions.configuration.infusion_altar.sheepSlowness").defineInRange("sheepSlowness", 5, 0, 10);
            b.pop();

            b.comment("Wool Packer (FE-powered; presses 9 of the same resource wool into a Wool Bale) and Wool Bales in the Mechanical Separator").translation("barelyfunctionalcontraptions.configuration.wool_packer").push("wool_packer");
            woolPackerCapacity = b.comment("FE each Wool Packer stores.")
                    .translation("barelyfunctionalcontraptions.configuration.wool_packer.energyCapacity").defineInRange("energyCapacity", 20_000, 1, Integer.MAX_VALUE);
            woolPackerMaxInput = b.comment("Most FE a Wool Packer accepts per tick.")
                    .translation("barelyfunctionalcontraptions.configuration.wool_packer.maxEnergyInput").defineInRange("maxEnergyInput", 1_000, 1, Integer.MAX_VALUE);
            woolPackerEnergyPerBale = b.comment("FE to press one bale. 0 = the packer needs no power.")
                    .translation("barelyfunctionalcontraptions.configuration.wool_packer.energyPerBale").defineInRange("energyPerBale", 1_000, 0, Integer.MAX_VALUE);
            woolPackerTicksPerBale = b.comment("Ticks to press one bale (20 = one second).")
                    .translation("barelyfunctionalcontraptions.configuration.wool_packer.ticksPerBale").defineInRange("ticksPerBale", 20, 1, 72_000);
            woolPackerLooseChance = b.comment("Chance (0-1) that a bale is packed loose: one more wool goes into it and puffs away as fluff (only",
                            "when there are 10 or more wool in). 0 = it never packs loose.")
                    .translation("barelyfunctionalcontraptions.configuration.wool_packer.looseChance").defineInRange("looseChance", 0.05, 0.0, 1.0);
            baleYield = b.comment("What separating one bale gives, in pieces of wool's worth of outputs. One bale holds 9 wool, so above 9 is the reward for baling: 12 = a third more of every output. Counts are capped at a stack so a bale never jams the separator.")
                    .translation("barelyfunctionalcontraptions.configuration.wool_packer.baleYield").defineInRange("baleYield", 12.0, 1.0, 64.0);
            baleEnergy = b.comment("FE to separate one bale, in pieces of wool's worth: 15 = 15 times the wool's energy cost, more than its 9 wool would take.")
                    .translation("barelyfunctionalcontraptions.configuration.wool_packer.baleEnergy").defineInRange("baleEnergy", 15.0, 0.0, 1_000.0);
            baleTime = b.comment("Time to separate one bale, in pieces of wool's worth: 9 = as long as its 9 wool one at a time.")
                    .translation("barelyfunctionalcontraptions.configuration.wool_packer.baleTime").defineInRange("baleTime", 9.0, 0.05, 1_000.0);
            b.pop();

            b.comment("Blaze Sheep Furnace (makes FE from the heat of Blaze sheep in the area around and above it; heat sources are data-driven, see furnace_heat)").translation("barelyfunctionalcontraptions.configuration.blaze_furnace").push("blaze_furnace");
            blazeFurnaceRadius = b.comment("How far out the heating area reaches from the furnace, in blocks: 1 = the 3x3 columns around it, 2 = 5x5 (default), and so on. It always covers the furnace's own level and the block above. The area outline follows it.")
                    .translation("barelyfunctionalcontraptions.configuration.blaze_furnace.radius").defineInRange("radius", 2, 0, 8);
            blazeFurnaceMaxHeaters = b.comment("Most heat sources (sheep) one furnace counts; the hottest are used.")
                    .translation("barelyfunctionalcontraptions.configuration.blaze_furnace.maxHeatSources").defineInRange("maxHeatSources", 4, 1, 64);
            blazeFurnaceFalloff = b.comment("How much less each extra heat source adds: the 2nd gives (1 - falloff) of its power, the 3rd (1 - 2 x falloff) and so on. 0 = no falloff.")
                    .translation("barelyfunctionalcontraptions.configuration.blaze_furnace.falloff").defineInRange("falloff", 0.125, 0.0, 1.0);
            blazeFurnaceCapacity = b.comment("FE each furnace stores.")
                    .translation("barelyfunctionalcontraptions.configuration.blaze_furnace.capacity").defineInRange("capacity", 20_000, 1, Integer.MAX_VALUE);
            blazeFurnaceFireChance = b.comment("Chance (0-1), every half second while Blaze sheep heat it, that a spark lights a fire beside a",
                            "flammable block (wood, wool, leaves...) near it. 0 = it never does. Keep it in stone.")
                    .translation("barelyfunctionalcontraptions.configuration.blaze_furnace.fireChance").defineInRange("fireChance", 0.02, 0.0, 1.0);
            blazeFurnaceOutput = b.comment("Most FE a furnace pushes into the blocks around it per tick, in total.")
                    .translation("barelyfunctionalcontraptions.configuration.blaze_furnace.outputPerTick").defineInRange("outputPerTick", 1_000, 0, Integer.MAX_VALUE);
            b.pop();

            b.comment("Sheep Treadmill (a sheep walks its belt for wheat and makes FE)").translation("barelyfunctionalcontraptions.configuration.sheep_treadmill").push("sheep_treadmill");
            treadmillPower = b.comment("FE/t while a sheep walks it, before the bonuses below.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep_treadmill.power").defineInRange("power", 20, 0, 1_000_000);
            treadmillAttractRadius = b.comment("How far away, in blocks, a treadmill with food in it calls a grown sheep over to its belt. 0 = it doesn't.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep_treadmill.attractRadius").defineInRange("attractRadius", 8, 0, 32);
            treadmillTicksPerWheat = b.comment("Ticks of walking one Wheat feeds (600 = 30 seconds). A Hay Bale feeds nine times as long.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep_treadmill.ticksPerWheat").defineInRange("ticksPerWheat", 600, 1, 72_000);
            treadmillWalkTicks = b.comment("Ticks a sheep walks before it's worn out and needs a rest (2400 = 2 minutes), for a sheep with 1 Endurance.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep_treadmill.walkTicks").defineInRange("walkTicks", 2400, 1, 720_000);
            treadmillRestTicks = b.comment("Ticks a worn-out sheep rests before it will walk again (600 = 30 seconds).")
                    .translation("barelyfunctionalcontraptions.configuration.sheep_treadmill.restTicks").defineInRange("restTicks", 600, 0, 720_000);
            treadmillEnduranceBonus = b.comment("How much longer a sheep walks for each Endurance point above 1: 0.25 = 25% longer per point.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep_treadmill.enduranceBonus").defineInRange("enduranceBonus", 0.25, 0.0, 10.0);
            treadmillSpeedBonus = b.comment("Extra power for each level of Speed the sheep has: 0.2 = 20% more per level. Slowness takes as much off.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep_treadmill.speedBonus").defineInRange("speedBonus", 0.2, 0.0, 10.0);
            treadmillShearedBonus = b.comment("Extra power while the sheep is sheared and running light: 0.25 = 25% more.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep_treadmill.shearedBonus").defineInRange("shearedBonus", 0.25, 0.0, 10.0);
            treadmillCapacity = b.comment("FE it stores.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep_treadmill.capacity").defineInRange("capacity", 20_000, 1, Integer.MAX_VALUE);
            treadmillOutput = b.comment("Most FE it pushes into the blocks around it per tick.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep_treadmill.output").defineInRange("output", 200, 0, Integer.MAX_VALUE);
            b.pop();

            b.comment("Thermal Reaction Chamber (late-game generator: Blaze sheep against its hot side, Snow sheep against its cold side, water through the middle)").translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber").push("thermal_reaction_chamber");
            thermalPowerPerPair = b.comment("FE/t from the first pair (a Blaze sheep matched by a Snow sheep). Each pair after it adds less, see falloff.")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.powerPerPair").defineInRange("powerPerPair", 2_500, 0, 1_000_000);
            thermalFalloff = b.comment("How much less each extra pair adds: the 2nd gives (1 - falloff), the 3rd (1 - 2 x falloff) and so on. 0 = no falloff.")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.falloff").defineInRange("falloff", 0.13, 0.0, 1.0);
            thermalMaxPairs = b.comment("Most pairs one chamber counts.")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.maxPairs").defineInRange("maxPairs", 6, 1, 64);
            thermalRadius = b.comment("Size of each pen beside it: 2 = 5x5 (default), 1 = 3x3. A pen sits against its side face and covers the chamber's level and the block above.")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.radius").defineInRange("radius", 2, 0, 8);
            thermalWaterPerTick = b.comment("mB of water it uses each tick while it reacts. Without water it stops and vents scalding steam out of its front.")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.waterPerTick").defineInRange("waterPerTick", 250, 0, 100_000);
            thermalTankCapacity = b.comment("mB of water it holds.")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.tankCapacity").defineInRange("tankCapacity", 16_000, 1_000, 1_000_000);
            thermalBoostTicks = b.comment("Ticks one Blaze Rod (hot slot) or Blue Ice (cold slot) burns (600 = 30 seconds).")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.boostTicks").defineInRange("boostTicks", 600, 1, 72_000);
            thermalBoostMultiplier = b.comment("Output multiplier while both boosts burn. One boost alone tips the balance instead, like an extra sheep on that side.")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.boostMultiplier").defineInRange("boostMultiplier", 2.0, 1.0, 100.0);
            thermalImbalancePenalty = b.comment("Output lost for each step the balance is off: 0.25 = a quarter less for each unpaired sheep (or lone boost).")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.imbalancePenalty").defineInRange("imbalancePenalty", 0.25, 0.0, 1.0);
            thermalUnstableTicks = b.comment("Ticks it can run hot or cold before it melts down or freezes solid (600 = 30 seconds). Running balanced counts it back down.")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.unstableTicks").defineInRange("unstableTicks", 600, 20, 72_000);
            thermalMeltdownExplodes = b.comment("Whether a meltdown explodes. If false it only singes the hot side's sheep and shuts down until it cools.")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.meltdownExplodes").define("meltdownExplodes", true);
            thermalMeltdownPower = b.comment("Size of the meltdown explosion (TNT is 4).")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.meltdownPower").defineInRange("meltdownPower", 4.0, 0.0, 16.0);
            thermalFatigueTicks = b.comment("Ticks a sheep can react before its fleece is spent and it must be re-infused (72000 = an hour). 0 = never.")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.fatigueTicks").defineInRange("fatigueTicks", 72_000, 0, Integer.MAX_VALUE);
            thermalCapacity = b.comment("FE it stores.")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.capacity").defineInRange("capacity", 2_000_000, 1, Integer.MAX_VALUE);
            thermalOutput = b.comment("Most FE it pushes into the blocks around it per tick, in total.")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.output").defineInRange("output", 40_000, 0, Integer.MAX_VALUE);
            thermalHotSources = b.comment("Sheep resources whose sheep heat its hot side (with their fleece on).")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.hotSources").defineListAllowEmpty("hotSources", List.of("barelyfunctionalcontraptions:blaze"), () -> "barelyfunctionalcontraptions:blaze", o -> o instanceof String);
            thermalColdSources = b.comment("Sheep resources whose sheep chill its cold side (with their fleece on).")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.coldSources").defineListAllowEmpty("coldSources", List.of("barelyfunctionalcontraptions:snow"), () -> "barelyfunctionalcontraptions:snow", o -> o instanceof String);
            b.pop();

            b.comment("Echo Chamber (late-game generator, 3x3x3: Warden sheep in front of its dish turn the vibrations they hear into power)").translation("barelyfunctionalcontraptions.configuration.echo_chamber").push("echo_chamber");
            echoPowerPerSheep = b.comment("FE/t from the first Warden sheep, with the noise in the sweet spot and perfectly steady. Each sheep after it adds less, see falloff.")
                    .translation("barelyfunctionalcontraptions.configuration.echo_chamber.powerPerSheep").defineInRange("powerPerSheep", 8_000, 0, 1_000_000);
            echoFalloff = b.comment("How much less each extra sheep adds: the 2nd gives (1 - falloff), the 3rd (1 - 2 x falloff) and so on. 0.25 with 4 sheep = 20,000 FE/t.")
                    .translation("barelyfunctionalcontraptions.configuration.echo_chamber.falloff").defineInRange("falloff", 0.25, 0.0, 1.0);
            echoMaxSheep = b.comment("Most Warden sheep one chamber counts.")
                    .translation("barelyfunctionalcontraptions.configuration.echo_chamber.maxSheep").defineInRange("maxSheep", 4, 1, 64);
            echoRadius = b.comment("Size of the listening pen in front of its dish: 2 = 5x5 (default), 1 = 3x3. It covers the chamber's bottom level and the block above.")
                    .translation("barelyfunctionalcontraptions.configuration.echo_chamber.radius").defineInRange("radius", 2, 0, 8);
            echoListenRadius = b.comment("How far it hears vibrations from, in blocks, measured from the middle of its dish (a sculk sensor hears 8).")
                    .translation("barelyfunctionalcontraptions.configuration.echo_chamber.listenRadius").defineInRange("listenRadius", 8, 1, 32);
            echoWindowTicks = b.comment("Ticks of noise the noise level averages over (200 = 10 seconds). The level is vibrations per 5 seconds; steadiness compares the five fifths of this window.")
                    .translation("barelyfunctionalcontraptions.configuration.echo_chamber.windowTicks").defineInRange("windowTicks", 200, 20, 6_000);
            echoQuietBelow = b.comment("Noise levels below this are too quiet: the output falls away towards nothing in silence.")
                    .translation("barelyfunctionalcontraptions.configuration.echo_chamber.quietBelow").defineInRange("quietBelow", 5, 1, 15);
            echoLoudAbove = b.comment("Noise levels above this are too loud: the output falls by a fifth for each level over, to nothing five levels above.")
                    .translation("barelyfunctionalcontraptions.configuration.echo_chamber.loudAbove").defineInRange("loudAbove", 10, 1, 15);
            echoSleepTicks = b.comment("Ticks of noise below the sweet spot before its Warden sheep fall asleep and it stops (600 = 30 seconds). Back in the sweet spot, the drowsiness wears off twice as fast.")
                    .translation("barelyfunctionalcontraptions.configuration.echo_chamber.sleepTicks").defineInRange("sleepTicks", 600, 20, 72_000);
            echoWakeTicks = b.comment("Ticks the Warden sheep take to settle after the noise wakes them, making nothing (100 = 5 seconds).")
                    .translation("barelyfunctionalcontraptions.configuration.echo_chamber.wakeTicks").defineInRange("wakeTicks", 100, 0, 6_000);
            echoShriekTicks = b.comment("Ticks of noise above the sweet spot before the room shrieks (200 = 10 seconds). Below it, the shriek meter drains again.")
                    .translation("barelyfunctionalcontraptions.configuration.echo_chamber.shriekTicks").defineInRange("shriekTicks", 200, 20, 72_000);
            echoShriekCooldown = b.comment("Ticks it stops for after it shrieks (1200 = a minute).")
                    .translation("barelyfunctionalcontraptions.configuration.echo_chamber.shriekCooldown").defineInRange("shriekCooldown", 1_200, 0, 72_000);
            echoShriekRadius = b.comment("How far from its dish players get Darkness when it shrieks, in blocks. 0 = no Darkness.")
                    .translation("barelyfunctionalcontraptions.configuration.echo_chamber.shriekRadius").defineInRange("shriekRadius", 16, 0, 64);
            echoDarknessTicks = b.comment("How long that Darkness lasts (200 = 10 seconds).")
                    .translation("barelyfunctionalcontraptions.configuration.echo_chamber.darknessTicks").defineInRange("darknessTicks", 200, 1, 6_000);
            echoCapacity = b.comment("FE it stores.")
                    .translation("barelyfunctionalcontraptions.configuration.echo_chamber.capacity").defineInRange("capacity", 2_000_000, 1, Integer.MAX_VALUE);
            echoOutput = b.comment("Most FE it pushes out of its power port (the middle of its back) per tick.")
                    .translation("barelyfunctionalcontraptions.configuration.echo_chamber.output").defineInRange("output", 40_000, 0, Integer.MAX_VALUE);
            echoSources = b.comment("Sheep resources whose sheep listen for it (with their fleece on).")
                    .translation("barelyfunctionalcontraptions.configuration.echo_chamber.sources").defineListAllowEmpty("sources", List.of("barelyfunctionalcontraptions:warden"), () -> "barelyfunctionalcontraptions:warden", o -> o instanceof String);
            b.pop();

            b.comment("Static Generator (mid-game generator: sheep rubbing against Copper Combs in its pen build static, which its dome arcs into power)").translation("barelyfunctionalcontraptions.configuration.static_generator").push("static_generator");
            staticPowerPerSheep = b.comment("FE/t of charge from a sheep against a fresh comb, unless sheepPower lists its resource: six plain sheep make 600 FE/t.")
                    .translation("barelyfunctionalcontraptions.configuration.static_generator.powerPerSheep").defineInRange("powerPerSheep", 100, 0, 1_000_000);
            staticFalloff = b.comment("How much less each extra sheep adds: the 2nd gives (1 - falloff), the 3rd (1 - 2 x falloff) and so on. 0 (default): every sheep counts in full.")
                    .translation("barelyfunctionalcontraptions.configuration.static_generator.falloff").defineInRange("falloff", 0.0, 0.0, 1.0);
            staticMaxSheep = b.comment("Most sheep one generator counts.")
                    .translation("barelyfunctionalcontraptions.configuration.static_generator.maxSheep").defineInRange("maxSheep", 6, 1, 64);
            staticRadius = b.comment("Size of its pen, centred on it: 2 = 5x5 (default). Combs and sheep count anywhere in it, at its level and the one above.")
                    .translation("barelyfunctionalcontraptions.configuration.static_generator.radius").defineInRange("radius", 2, 1, 8);
            staticMaxCombs = b.comment("Most Copper Combs one generator uses (the nearest).")
                    .translation("barelyfunctionalcontraptions.configuration.static_generator.maxCombs").defineInRange("maxCombs", 4, 1, 16);
            staticCombReach = b.comment("How close a sheep must stand to a comb to be rubbed by it, in blocks from the comb's centre.")
                    .translation("barelyfunctionalcontraptions.configuration.static_generator.combReach").defineInRange("combReach", 1.5, 0.5, 4.0);
            staticSheepPower = b.comment("FE/t of charge from sheep of particular resources, as \"resource=power\".")
                    .translation("barelyfunctionalcontraptions.configuration.static_generator.sheepPower").defineListAllowEmpty("sheepPower", List.of("barelyfunctionalcontraptions:copper=150", "barelyfunctionalcontraptions:redstone=125"),
                            () -> "barelyfunctionalcontraptions:copper=150", o -> o instanceof String str && str.contains("="));
            staticArcTicks = b.comment("Ticks between arcs, when its dome discharges into its buffer (60 = 3 seconds).")
                    .translation("barelyfunctionalcontraptions.configuration.static_generator.arcTicks").defineInRange("arcTicks", 60, 1, 6_000);
            staticDomeCapacity = b.comment("FE of charge its dome holds. With its buffer full the dome keeps charging, up to this.")
                    .translation("barelyfunctionalcontraptions.configuration.static_generator.domeCapacity").defineInRange("domeCapacity", 100_000, 1, Integer.MAX_VALUE);
            staticShockAt = b.comment("How full its dome is (0-1) before it starts shocking anything in its pen: players and mobs get knocked back. Sheep don't.")
                    .translation("barelyfunctionalcontraptions.configuration.static_generator.shockAt").defineInRange("shockAt", 0.5, 0.0, 1.0);
            staticShockStrength = b.comment("How hard a shock knocks things back. Each piece of Woollen Armour takes a quarter off; a full set stops it.")
                    .translation("barelyfunctionalcontraptions.configuration.static_generator.shockStrength").defineInRange("shockStrength", 1.2, 0.0, 10.0);
            staticWearTicks = b.comment("Ticks a comb can be worked before it oxidises a stage (24000 = 20 minutes). Waxed combs don't age.")
                    .translation("barelyfunctionalcontraptions.configuration.static_generator.wearTicks").defineInRange("wearTicks", 24_000, 1, Integer.MAX_VALUE);
            staticWaxedEfficiency = b.comment("How much charge a waxed comb gives, against a fresh one: the wax insulates a little.")
                    .translation("barelyfunctionalcontraptions.configuration.static_generator.waxedEfficiency").defineInRange("waxedEfficiency", 0.85, 0.0, 1.0);
            staticCapacity = b.comment("FE it stores.")
                    .translation("barelyfunctionalcontraptions.configuration.static_generator.capacity").defineInRange("capacity", 500_000, 1, Integer.MAX_VALUE);
            staticOutput = b.comment("Most FE it pushes into the blocks around its base per tick, in total.")
                    .translation("barelyfunctionalcontraptions.configuration.static_generator.output").defineInRange("output", 2_000, 0, Integer.MAX_VALUE);
            b.pop();

            b.comment("Machine Status Panel (a wall screen showing how the machines linked to it with the Barely Functional Wrench are doing)").translation("barelyfunctionalcontraptions.configuration.status_panel").push("status_panel");
            statusPanelRows = b.comment("Machines one panel shows.")
                    .translation("barelyfunctionalcontraptions.configuration.status_panel.rowsPerPanel").defineInRange("rowsPerPanel", 4, 1, 4);
            statusPanelRange = b.comment("How far from the panel a machine can be, in blocks.")
                    .translation("barelyfunctionalcontraptions.configuration.status_panel.range").defineInRange("range", 200, 1, 356);
            statusPanelRefresh = b.comment("Ticks between reads of its machines (20 = every second).")
                    .translation("barelyfunctionalcontraptions.configuration.status_panel.refreshTicks").defineInRange("refreshTicks", 20, 1, 1_200);
            statusPanelMaxWidth = b.comment("Most panels across that join into one screen.")
                    .translation("barelyfunctionalcontraptions.configuration.status_panel.maxWidth").defineInRange("maxWidth", 3, 1, 3);
            statusPanelMaxHeight = b.comment("Most panels high that join into one screen.")
                    .translation("barelyfunctionalcontraptions.configuration.status_panel.maxHeight").defineInRange("maxHeight", 3, 1, 3);
            b.pop();

            b.comment("Wool-Lined Crate (holds lots of one kind of item and shows it on its front; bulges when nearly full, and may burst)").translation("barelyfunctionalcontraptions.configuration.crate").push("crate");
            crateStacks = b.comment("Stacks of its item a crate holds (32 = 2,048 of an item that stacks to 64).")
                    .translation("barelyfunctionalcontraptions.configuration.crate.stacks").defineInRange("stacks", 32, 1, 1_024);
            crateStacksPerBale = b.comment("Stacks each Wool Bale packed into it adds.")
                    .translation("barelyfunctionalcontraptions.configuration.crate.stacksPerBale").defineInRange("stacksPerBale", 32, 0, 1_024);
            crateMaxBales = b.comment("Most Wool Bales one crate takes.")
                    .translation("barelyfunctionalcontraptions.configuration.crate.maxBales").defineInRange("maxBales", 4, 0, 16);
            crateBursting = b.comment("Whether a full crate pushed for more can burst.")
                    .translation("barelyfunctionalcontraptions.configuration.crate.bursting").define("bursting", true);
            crateBurstChance = b.comment("Chance a full crate bursts each time a player pushes more at it, or each second a pipe or hopper does.")
                    .translation("barelyfunctionalcontraptions.configuration.crate.burstChance").defineInRange("burstChance", 0.02, 0.0, 1.0);
            crateBurstItems = b.comment("Items a bursting crate scatters.")
                    .translation("barelyfunctionalcontraptions.configuration.crate.burstItems").defineInRange("burstItems", 8, 0, 64);
            b.pop();

            b.comment("Fleece Trawler (fishes the pool in front of it, powered by Tide sheep swimming in it)").translation("barelyfunctionalcontraptions.configuration.fleece_trawler").push("fleece_trawler");
            trawlerHaulTicks = b.comment("Ticks one haul takes with one Tide sheep in a full-size pool (600 = 30 seconds); more sheep, a bigger pool, ocean or river water and rain make it quicker.")
                    .translation("barelyfunctionalcontraptions.configuration.fleece_trawler.haulTicks").defineInRange("haulTicks", 600, 20, 72_000);
            trawlerMaxSheep = b.comment("Most Tide sheep that count.")
                    .translation("barelyfunctionalcontraptions.configuration.fleece_trawler.maxSheep").defineInRange("maxSheep", 4, 1, 16);
            trawlerMinPool = b.comment("Fewest water source blocks its pool needs (18 = 3x3, 2 deep).")
                    .translation("barelyfunctionalcontraptions.configuration.fleece_trawler.minPool").defineInRange("minPool", 18, 1, 196);
            trawlerLureChance = b.comment("Chance a haul with resource wool in its lure slot brings up that resource instead of fish.")
                    .translation("barelyfunctionalcontraptions.configuration.fleece_trawler.lureChance").defineInRange("lureChance", 0.3, 0.0, 1.0);
            trawlerLureUses = b.comment("Resource hauls one resource wool lure lasts.")
                    .translation("barelyfunctionalcontraptions.configuration.fleece_trawler.lureUses").defineInRange("lureUses", 8, 1, 1_000);
            trawlerTangleChance = b.comment("Chance a haul tangles its net (it stops until it's cut free with shears).")
                    .translation("barelyfunctionalcontraptions.configuration.fleece_trawler.tangleChance").defineInRange("tangleChance", 0.04, 0.0, 1.0);
            trawlerStraySheepChance = b.comment("Chance a haul drags up a confused sheep.")
                    .translation("barelyfunctionalcontraptions.configuration.fleece_trawler.straySheepChance").defineInRange("straySheepChance", 0.005, 0.0, 1.0);
            trawlerWaterBonus = b.comment("Speed in ocean or river biomes.")
                    .translation("barelyfunctionalcontraptions.configuration.fleece_trawler.waterBonus").defineInRange("waterBonus", 1.25, 1.0, 10.0);
            trawlerRainBonus = b.comment("Speed while it's raining on it.")
                    .translation("barelyfunctionalcontraptions.configuration.fleece_trawler.rainBonus").defineInRange("rainBonus", 1.25, 1.0, 10.0);
            b.pop();

            b.comment("Implosion Chamber (cracks cobblestone into gravel and gravel into sand with the blasts of Explosive sheep in its pen)").translation("barelyfunctionalcontraptions.configuration.implosion_chamber").push("implosion_chamber");
            implosionRadius = b.comment("How far its pen reaches out from it on each side (2 = 5x5, centred on it).")
                    .translation("barelyfunctionalcontraptions.configuration.implosion_chamber.radius").defineInRange("radius", 2, 1, 4);
            implosionSparkInterval = b.comment("Ticks between the sparks it lights an Explosive sheep's fuse with (100 = 5 seconds).")
                    .translation("barelyfunctionalcontraptions.configuration.implosion_chamber.sparkInterval").defineInRange("sparkInterval", 100, 20, 12_000);
            implosionSparkEnergy = b.comment("FE each spark takes. 0 = runs without power.")
                    .translation("barelyfunctionalcontraptions.configuration.implosion_chamber.sparkEnergy").defineInRange("sparkEnergy", 1_000, 0, 1_000_000);
            implosionBatch = b.comment("Items one blast cracks a step: cobblestone into gravel, and gravel into sand.")
                    .translation("barelyfunctionalcontraptions.configuration.implosion_chamber.batch").defineInRange("batch", 8, 1, 64);
            implosionSpillChance = b.comment("Chance (0-1) that a blast spills some of what it cracked onto the floor of its pen. Nothing spills while a",
                            "hopper or pipe is right under it. 0 = it never spills.")
                    .translation("barelyfunctionalcontraptions.configuration.implosion_chamber.spillChance").defineInRange("spillChance", 0.25, 0.0, 1.0);
            implosionSpillCount = b.comment("Most items one spill throws out.")
                    .translation("barelyfunctionalcontraptions.configuration.implosion_chamber.spillCount").defineInRange("spillCount", 2, 1, 64);
            implosionCapacity = b.comment("Its energy buffer, in FE.")
                    .translation("barelyfunctionalcontraptions.configuration.implosion_chamber.capacity").defineInRange("capacity", 20_000, 0, 10_000_000);
            implosionMaxInput = b.comment("Most FE it takes in a tick.")
                    .translation("barelyfunctionalcontraptions.configuration.implosion_chamber.maxInput").defineInRange("maxInput", 1_000, 0, 1_000_000);
            explosiveRegrowSeconds = b.comment("About how many seconds a popped (or sheared) Explosive sheep takes to regrow its wool on its own, without grass. 0 = only by grazing, like any sheep.")
                    .translation("barelyfunctionalcontraptions.configuration.implosion_chamber.explosiveRegrowSeconds").defineInRange("explosiveRegrowSeconds", 20, 0, 3_600);
            b.pop();

            b.comment("Energy sheep (infused with a Hume Energy Cube: drains cubes near it and charges machines and powered tools round it, wirelessly)").translation("barelyfunctionalcontraptions.configuration.energy_sheep").push("energy_sheep");
            energySheepCapacity = b.comment("FE its fleece holds.")
                    .translation("barelyfunctionalcontraptions.configuration.energy_sheep.capacity").defineInRange("capacity", 100_000, 1, 100_000_000);
            energySheepDrainRadius = b.comment("How far from it the Hume Energy Cubes it drains can be, in blocks.")
                    .translation("barelyfunctionalcontraptions.configuration.energy_sheep.drainRadius").defineInRange("drainRadius", 3, 1, 8);
            energySheepDrainPerTick = b.comment("Most FE a tick it draws from cubes.")
                    .translation("barelyfunctionalcontraptions.configuration.energy_sheep.drainPerTick").defineInRange("drainPerTick", 2_000, 0, 1_000_000);
            energySheepChargeRadius = b.comment("How far from it the machines and players it charges can be, in blocks.")
                    .translation("barelyfunctionalcontraptions.configuration.energy_sheep.chargeRadius").defineInRange("chargeRadius", 8, 1, 16);
            energySheepChargePerTick = b.comment("Most FE a tick it shares out, between everything it charges.")
                    .translation("barelyfunctionalcontraptions.configuration.energy_sheep.chargePerTick").defineInRange("chargePerTick", 2_000, 0, 1_000_000);
            b.pop();

            b.comment("Magnet sheep (infused with a Lodestone: pulls loose items round it into its fleece; shearing empties it)").translation("barelyfunctionalcontraptions.configuration.magnet_sheep").push("magnet_sheep");
            magnetSheepRadius = b.comment("How far from it the loose items it pulls in can be, in blocks.")
                    .translation("barelyfunctionalcontraptions.configuration.magnet_sheep.radius").defineInRange("radius", 4, 1, 8);
            magnetSheepBagStacks = b.comment("How many stacks its fleece holds before its poles flip and it throws them all back out.")
                    .translation("barelyfunctionalcontraptions.configuration.magnet_sheep.bagStacks").defineInRange("bagStacks", 9, 1, 27);
            magnetSheepFlipChance = b.comment("Chance (0-1) its poles flip anyway, throwing out what it holds, each time it pulls something in. 0 = only when full.")
                    .translation("barelyfunctionalcontraptions.configuration.magnet_sheep.flipChance").defineInRange("flipChance", 0.05, 0.0, 1.0);
            magnetSheepRestSeconds = b.comment("Seconds it pulls nothing after its poles flip, so it doesn't pull the same items straight back in.")
                    .translation("barelyfunctionalcontraptions.configuration.magnet_sheep.restSeconds").defineInRange("restSeconds", 30, 1, 3_600);
            magnetSheepPullsPlayerDrops = b.comment("Whether it pulls in items a player threw (once they can be picked up). False keeps it off players' drops on servers.")
                    .translation("barelyfunctionalcontraptions.configuration.magnet_sheep.pullsPlayerDrops").define("pullsPlayerDrops", true);
            b.pop();

            b.comment("Crate Controller (links Wool-Lined Crates into one store: crates touching it join by themselves, others with the wrench)").translation("barelyfunctionalcontraptions.configuration.crate_controller").push("crate_controller");
            crateControllerRange = b.comment("How far from the controller a crate linked with the wrench can be, in blocks.")
                    .translation("barelyfunctionalcontraptions.configuration.crate_controller.range").defineInRange("range", 200, 1, 356);
            crateControllerMaxCrates = b.comment("Most crates one controller's store holds.")
                    .translation("barelyfunctionalcontraptions.configuration.crate_controller.maxCrates").defineInRange("maxCrates", 64, 1, 1_024);
            b.pop();

            b.comment("Upgrade cards: two slots in the Mechanical Separator, Wool Packer, Powered Furnace, Infusion Altar, Automatic Shears",
                    "and Snow Sheep Chiller. Speed and Efficiency multiply a job's time and its total FE; Capacity the energy buffer;",
                    "Range grows the working area; Yield adds to a separation's outputs; Muffler silences a machine.").translation("barelyfunctionalcontraptions.configuration.upgrades").push("upgrades");
            speedUpgradeTime = b.comment("Speed card: its job time (0.6 = 60% of the time).")
                    .translation("barelyfunctionalcontraptions.configuration.upgrades.speedTime").defineInRange("speedTime", 0.6, 0.05, 10.0);
            speedUpgradeEnergy = b.comment("Speed card: its FE a job (1.5 = half as much again).")
                    .translation("barelyfunctionalcontraptions.configuration.upgrades.speedEnergy").defineInRange("speedEnergy", 1.5, 0.0, 100.0);
            efficiencyUpgradeTime = b.comment("Efficiency card: its job time (1.15 = 15% longer).")
                    .translation("barelyfunctionalcontraptions.configuration.upgrades.efficiencyTime").defineInRange("efficiencyTime", 1.15, 0.05, 10.0);
            efficiencyUpgradeEnergy = b.comment("Efficiency card: its FE a job (0.75 = three quarters).")
                    .translation("barelyfunctionalcontraptions.configuration.upgrades.efficiencyEnergy").defineInRange("efficiencyEnergy", 0.75, 0.0, 100.0);
            secondUpgradeStrength = b.comment("How much of its effect a second card of the same kind has (0.5 = half; 1 = as much as the first).")
                    .translation("barelyfunctionalcontraptions.configuration.upgrades.secondCardStrength").defineInRange("secondCardStrength", 0.5, 0.0, 1.0);
            capacityUpgradeMultiplier = b.comment("Capacity card: its energy buffer and the most FE it takes in a tick (4 = four times).")
                    .translation("barelyfunctionalcontraptions.configuration.upgrades.capacityMultiplier").defineInRange("capacityMultiplier", 4.0, 1.0, 1_000.0);
            rangeUpgradeBlocks = b.comment("Range card: blocks added to the working area on every side.")
                    .translation("barelyfunctionalcontraptions.configuration.upgrades.rangeBlocks").defineInRange("rangeBlocks", 1, 0, 8);
            yieldUpgradeBonus = b.comment("Yield card: extra of each output a separation gives (its main output and its second one).")
                    .translation("barelyfunctionalcontraptions.configuration.upgrades.yieldBonus").defineInRange("yieldBonus", 1, 0, 64);
            b.pop();

            b.comment("Herd Counter (counts the sheep in a pen in front of its screen, and puts any count on a comparator; needs no power)").translation("barelyfunctionalcontraptions.configuration.herd_counter").push("herd_counter");
            herdRadius = b.comment("How far its area reaches: 3 = the 7x7 in front of its screen (default).")
                    .translation("barelyfunctionalcontraptions.configuration.herd_counter.radius").defineInRange("radius", 3, 1, 8);
            herdInterval = b.comment("Ticks between counts (20 = every second).")
                    .translation("barelyfunctionalcontraptions.configuration.herd_counter.interval").defineInRange("interval", 20, 1, 1_200);
            herdSignalPerSheep = b.comment("Comparator strength each sheep counted adds (up to 15), in every mode but Full.")
                    .translation("barelyfunctionalcontraptions.configuration.herd_counter.signalPerSheep").defineInRange("signalPerSheep", 1, 1, 15);
            herdLowInfusion = b.comment("A sheep counts as low on infusion below this share of its infusion's uses (0.25 = a quarter).")
                    .translation("barelyfunctionalcontraptions.configuration.herd_counter.lowInfusion").defineInRange("lowInfusion", 0.25, 0.0, 1.0);
            herdFullTarget = b.comment("How many sheep a new Herd Counter's Full mode waits for.")
                    .translation("barelyfunctionalcontraptions.configuration.herd_counter.fullTarget").defineInRange("fullTarget", 6, 1, 64);
            herdDoubleCount = b.comment("Whether it's barely functional: a sheep dashing past its screen (running, or knocked back) is now and then counted twice for a moment. Steady, in its window, smooths it out.")
                    .translation("barelyfunctionalcontraptions.configuration.herd_counter.doubleCount").define("doubleCount", true);
            herdSteadySeconds = b.comment("With Steady on, how many seconds of counts it averages: steadier, but slower to follow the pen.")
                    .translation("barelyfunctionalcontraptions.configuration.herd_counter.steadySeconds").defineInRange("steadySeconds", 5, 1, 60);
            b.pop();

            b.comment("Grass Seeder (turns the dirt its sheep have eaten back to grass, grows short grass, and gets sheared sheep grazing sooner)").translation("barelyfunctionalcontraptions.configuration.grass_seeder").push("grass_seeder");
            seederRadius = b.comment("How far out its area reaches: 2 = the 5x5 around it (default). It tends the ground it stands on.")
                    .translation("barelyfunctionalcontraptions.configuration.grass_seeder.radius").defineInRange("radius", 2, 1, 8);
            seederInterval = b.comment("Ticks between the blocks it tends (40 = 2 seconds): one block each time.")
                    .translation("barelyfunctionalcontraptions.configuration.grass_seeder.tickInterval").defineInRange("tickInterval", 40, 1, 72_000);
            seederBoneMealBlocks = b.comment("Blocks one Bone Meal tends.")
                    .translation("barelyfunctionalcontraptions.configuration.grass_seeder.boneMealBlocks").defineInRange("boneMealBlocks", 8, 1, 64);
            seederEnergyPerTick = b.comment("FE a tick while it tends, instead of Bone Meal (with water): taken for each block it tends, so 20 x 40 = 800 FE a block.")
                    .translation("barelyfunctionalcontraptions.configuration.grass_seeder.energyPerTick").defineInRange("energyPerTick", 20, 0, 1_000_000);
            seederWaterPerBlock = b.comment("mB of water each block takes when it runs on FE.")
                    .translation("barelyfunctionalcontraptions.configuration.grass_seeder.waterPerBlock").defineInRange("waterPerBlock", 10, 0, 1_000_000);
            seederGrazeMultiplier = b.comment("How much sooner sheared sheep in its area graze (and so regrow their wool) than on plain grass: 4 = four times as often. 1 = no boost.")
                    .translation("barelyfunctionalcontraptions.configuration.grass_seeder.grazeMultiplier").defineInRange("grazeMultiplier", 4.0, 1.0, 100.0);
            seederShortGrass = b.comment("Share of the grass in its area it keeps short grass growing on, for the sheep to eat (0.4 = 40%). 0 = none.")
                    .translation("barelyfunctionalcontraptions.configuration.grass_seeder.shortGrass").defineInRange("shortGrass", 0.4, 0.0, 1.0);
            seederOvergrowth = b.comment("Whether it overgrows: with nothing to tend and Trim off, its short grass shoots up into tall grass, which sheep can't eat and Automatic Shears can't see them in. Trim, in its window, keeps it short.")
                    .translation("barelyfunctionalcontraptions.configuration.grass_seeder.overgrowth").define("overgrowth", true);
            seederOvergrowthChance = b.comment("Chance on each turn with nothing else to do that a tuft of short grass grows tall (0.25 = about every 8 seconds).")
                    .translation("barelyfunctionalcontraptions.configuration.grass_seeder.overgrowthChance").defineInRange("overgrowthChance", 0.25, 0.0, 1.0);
            seederCapacity = b.comment("FE it stores.")
                    .translation("barelyfunctionalcontraptions.configuration.grass_seeder.capacity").defineInRange("capacity", 20_000, 1, Integer.MAX_VALUE);
            seederMaxInput = b.comment("FE it takes in per tick.")
                    .translation("barelyfunctionalcontraptions.configuration.grass_seeder.maxInput").defineInRange("maxInput", 200, 1, Integer.MAX_VALUE);
            seederTankCapacity = b.comment("mB of water it holds.")
                    .translation("barelyfunctionalcontraptions.configuration.grass_seeder.tankCapacity").defineInRange("tankCapacity", 4_000, 100, 1_000_000);
            b.pop();

            b.comment("Woollen Armour (crafted from wool, in the wool's colour)").translation("barelyfunctionalcontraptions.configuration.woollen_armor").push("woollen_armor");
            woollenBootsMuffle = b.comment("Whether Woollen Boots give the Muffled effect while worn (no sounds from the wearer).")
                    .translation("barelyfunctionalcontraptions.configuration.woollen_armor.bootsMuffle").define("bootsMuffle", true);
            muffleVibrations = b.comment("Whether Muffled also hides the wearer's vibrations from sculk sensors, shriekers and Wardens.")
                    .translation("barelyfunctionalcontraptions.configuration.woollen_armor.muffleVibrations").define("muffleVibrations", true);
            b.pop();

            b.comment("Snow Sheep Chiller (freezes water into Ice with the cold of Snow sheep in the area around and above it; needs no power)").translation("barelyfunctionalcontraptions.configuration.chiller").push("chiller");
            chillerRadius = b.comment("How far out the chilling area reaches, in blocks: 2 = the 5x5 columns around it (default). It covers the chiller's own level and the block above.")
                    .translation("barelyfunctionalcontraptions.configuration.chiller.radius").defineInRange("radius", 2, 0, 8);
            chillerMaxSources = b.comment("Most Snow sheep one chiller counts.")
                    .translation("barelyfunctionalcontraptions.configuration.chiller.maxColdSources").defineInRange("maxColdSources", 4, 1, 64);
            chillerFalloff = b.comment("How much less each extra Snow sheep adds to the speed: the 2nd gives (1 - falloff), the 3rd (1 - 2 x falloff) and so on. 0 = no falloff.")
                    .translation("barelyfunctionalcontraptions.configuration.chiller.falloff").defineInRange("falloff", 0.125, 0.0, 1.0);
            chillerTicksPerIce = b.comment("Ticks to freeze one Ice with one Snow sheep (100 = 5 seconds). More sheep freeze faster.")
                    .translation("barelyfunctionalcontraptions.configuration.chiller.ticksPerIce").defineInRange("ticksPerIce", 100, 1, 72_000);
            chillerWaterPerIce = b.comment("mB of water each Ice takes (1000 = a bucket).")
                    .translation("barelyfunctionalcontraptions.configuration.chiller.waterPerIce").defineInRange("waterPerIce", 1_000, 0, 1_000_000);
            chillerTankCapacity = b.comment("mB of water a chiller holds.")
                    .translation("barelyfunctionalcontraptions.configuration.chiller.tankCapacity").defineInRange("tankCapacity", 8_000, 1_000, 1_000_000);
            chillerColdSources = b.comment("Sheep resources whose sheep chill it (with their fleece on).")
                    .translation("barelyfunctionalcontraptions.configuration.chiller.coldSources").defineListAllowEmpty("coldSources", List.of("barelyfunctionalcontraptions:snow"), () -> "barelyfunctionalcontraptions:snow", o -> o instanceof String);
            chillerFrostSeconds = b.comment("Seconds its Snow sheep can keep chilling it with the Ice slot full before it frosts over. 0 = it never does.")
                    .translation("barelyfunctionalcontraptions.configuration.chiller.frostSeconds").defineInRange("frostSeconds", 60, 0, 72_000);
            chillerThawSeconds = b.comment("Seconds a frosted-over chiller takes to thaw once its Ice slot has room again. A Blaze sheep in its",
                            "area thaws it at once.")
                    .translation("barelyfunctionalcontraptions.configuration.chiller.thawSeconds").defineInRange("thawSeconds", 30, 1, 72_000);
            b.pop();

            b.comment("Automatic Shears (FE-powered; shears sheep in the 3x3 area in front of it into its inventory)").translation("barelyfunctionalcontraptions.configuration.automatic_shears").push("automatic_shears");
            automaticShearsInterval = b.comment("Ticks between shearing sweeps (10 = half a second). Each sweep shears every ready sheep in the area.")
                    .translation("barelyfunctionalcontraptions.configuration.automatic_shears.shearInterval").defineInRange("shearInterval", 10, 1, 72_000);
            automaticShearsEnergyPerShear = b.comment("FE used for each sheep sheared. 0 = runs without power.")
                    .translation("barelyfunctionalcontraptions.configuration.automatic_shears.energyPerShear").defineInRange("energyPerShear", 2_000, 0, Integer.MAX_VALUE);
            automaticShearsEnergyCapacity = b.comment("FE buffer.")
                    .translation("barelyfunctionalcontraptions.configuration.automatic_shears.energyCapacity").defineInRange("energyCapacity", 50_000, 1, Integer.MAX_VALUE);
            automaticShearsMaxEnergyInput = b.comment("FE accepted per tick (every face except the front).")
                    .translation("barelyfunctionalcontraptions.configuration.automatic_shears.maxEnergyInput").defineInRange("maxEnergyInput", 1_000, 1, Integer.MAX_VALUE);
            automaticShearsNickChance = b.comment("Chance (0-1) that the blades nick a sheep as they shear it: half a heart, never enough to kill it.",
                            "0 = they never slip.")
                    .translation("barelyfunctionalcontraptions.configuration.automatic_shears.nickChance").defineInRange("nickChance", 0.05, 0.0, 1.0);
            b.pop();

            b.comment("Fluid Reservoir (makes water while placed directly on top of an infinite water source)").translation("barelyfunctionalcontraptions.configuration.fluid_reservoir").push("fluid_reservoir");
            reservoirWaterPerSecond = b.comment("mB of water made per second (1000 = one bucket a second).")
                    .translation("barelyfunctionalcontraptions.configuration.fluid_reservoir.waterPerSecond").defineInRange("waterPerSecond", 1_000, 1, 1_000_000);
            reservoirCapacity = b.comment("Internal tank size in mB (10000 = 10 buckets).")
                    .translation("barelyfunctionalcontraptions.configuration.fluid_reservoir.capacity").defineInRange("capacity", 10_000, 1_000, 1_000_000);
            reservoirRequireInfinite = b.comment("Only make water over an infinite source: a water source with at least two neighbouring",
                            "water sources and something solid (or more water) under it, i.e. one that refills itself. false = any water source works.")
                    .translation("barelyfunctionalcontraptions.configuration.fluid_reservoir.requireInfiniteSource").define("requireInfiniteSource", true);
            reservoirOutputPerTick = b.comment("mB pushed each tick into neighbouring tanks (sides and top), e.g. a Mycelial Generator. 0 = no pushing.")
                    .translation("barelyfunctionalcontraptions.configuration.fluid_reservoir.outputPerTick").defineInRange("outputPerTick", 1_000, 0, 1_000_000);
            b.pop();

            b.comment("Hume Energy Cube (FE storage; touching cubes join into one battery)").translation("barelyfunctionalcontraptions.configuration.energy_cube").push("energy_cube");
            energyCubeCapacityPerCube = b.comment("FE each cube adds to its group's buffer.")
                    .translation("barelyfunctionalcontraptions.configuration.energy_cube.capacityPerCube").defineInRange("capacityPerCube", 1_000_000, 1_000, Integer.MAX_VALUE);
            energyCubeTransferPerCube = b.comment("FE/t each cube adds to its group's transfer rate (in, out and pushing).")
                    .translation("barelyfunctionalcontraptions.configuration.energy_cube.transferPerCube").defineInRange("transferPerCube", 10_000, 1, Integer.MAX_VALUE);
            energyCubeMaxGroupSize = b.comment("Most cubes that join one group. Cubes beyond this form another group.")
                    .translation("barelyfunctionalcontraptions.configuration.energy_cube.maxGroupSize").defineInRange("maxGroupSize", 64, 1, 4096);
            energyCubeAutoOutput = b.comment("Push energy into machines and cables touching the group every tick. false = they must pull it.")
                    .translation("barelyfunctionalcontraptions.configuration.energy_cube.autoOutput").define("autoOutput", true);
            b.pop();

            b.comment("Fluid Tank (stores one fluid; touching tanks join into one tank)").translation("barelyfunctionalcontraptions.configuration.fluid_tank").push("fluid_tank");
            tankCapacityPerTank = b.comment("mB each tank adds to its group's capacity (16000 = 16 buckets).")
                    .translation("barelyfunctionalcontraptions.configuration.fluid_tank.capacityPerTank")
                    .defineInRange("capacityPerTank", 16_000, 1_000, 100_000_000);
            tankTransferPerTank = b.comment("mB/t each tank adds to its group's transfer rate (in, out and pushing). 1000 = a bucket a tick.")
                    .translation("barelyfunctionalcontraptions.configuration.fluid_tank.transferPerTank")
                    .defineInRange("transferPerTank", 1_000, 1, 1_000_000);
            tankMaxGroupSize = b.comment("Most tanks that join one group. Tanks beyond this form another group.")
                    .translation("barelyfunctionalcontraptions.configuration.fluid_tank.maxGroupSize")
                    .defineInRange("maxGroupSize", 64, 1, 4096);
            tankAutoOutput = b.comment("Push fluid into machines and pipes touching the group every tick (never into other tanks).",
                            "false = they must pull it.")
                    .translation("barelyfunctionalcontraptions.configuration.fluid_tank.autoOutput")
                    .define("autoOutput", true);
            b.pop();

            b.comment("Zero Point Energy Module (two modules in one column, facing each other, generate FE across the gap)").translation("barelyfunctionalcontraptions.configuration.zero_point_energy_module").push("zero_point_energy_module");
            zpeEnergyPerBlock = b.comment("FE/t a linked pair makes for every block of open space between the modules.",
                            "The two modules share one pool, so all of it can be taken from either module.",
                            "Default: a 10-block gap makes 10,000 FE/t.")
                    .translation("barelyfunctionalcontraptions.configuration.zero_point_energy_module.energyPerBlock").defineInRange("energyPerBlock", 1000, 0, 1_000_000);
            zpeMinGap = b.comment("Fewest blocks of open space needed between the two modules before they link.")
                    .translation("barelyfunctionalcontraptions.configuration.zero_point_energy_module.minGap").defineInRange("minGap", 1, 1, 256);
            zpeMaxRange = b.comment("Furthest apart (in blocks) two modules can be and still link.")
                    .translation("barelyfunctionalcontraptions.configuration.zero_point_energy_module.maxRange").defineInRange("maxRange", 64, 2, 384);
            zpeCapacity = b.comment("FE each module adds to the pair's shared buffer (a linked pair holds twice this).")
                    .translation("barelyfunctionalcontraptions.configuration.zero_point_energy_module.energyCapacity").defineInRange("energyCapacity", 50_000, 1, Integer.MAX_VALUE);
            zpeMaxOutput = b.comment("Most FE/t each module pushes into the machines and cables touching it (and that they can pull).",
                            "A linked module can always give out at least its pair's whole output, even when that is more than this,",
                            "so all of the pair's power can be taken from either module.")
                    .translation("barelyfunctionalcontraptions.configuration.zero_point_energy_module.maxOutput").defineInRange("maxOutput", 100_000, 1, Integer.MAX_VALUE);
            zpeBeamDamage = b.comment("Damage the beam does to anything living that touches it (2 = one heart), at most twice a second",
                            "while it stays in the beam (the usual hurt cooldown). 0 = the beam is harmless and doesn't burn.")
                    .translation("barelyfunctionalcontraptions.configuration.zero_point_energy_module.beamDamage").defineInRange("beamDamage", 4.0, 0.0, 1_000.0);
            zpeBeamBurnSeconds = b.comment("Seconds the beam sets things on fire for. 0 = no fire, only the beam's own damage.")
                    .translation("barelyfunctionalcontraptions.configuration.zero_point_energy_module.beamBurnSeconds").defineInRange("beamBurnSeconds", 5, 0, 600);
            zpeMaxDragons = b.comment("Most Dragon sheep standing in the beam that boost it. 0: sheep don't boost it.")
                    .translation("barelyfunctionalcontraptions.configuration.zero_point_energy_module.maxDragonSheep").defineInRange("maxDragonSheep", 4, 0, 16);
            zpeDragonBonus = b.comment("Extra output for each Dragon sheep standing in the beam (0.25 = +25%). The beam doesn't burn them.")
                    .translation("barelyfunctionalcontraptions.configuration.zero_point_energy_module.dragonBonus").defineInRange("dragonBonus", 0.25, 0.0, 10.0);
            b.pop();

            b.comment("Energy Cable (touching cables form one network that carries FE between generators, cubes and machines)").translation("barelyfunctionalcontraptions.configuration.energy_cable").push("energy_cable");
            cableTransferRate = b.comment("Most FE/t one cable network carries in total, however many cables and blocks are on it.")
                    .translation("barelyfunctionalcontraptions.configuration.energy_cable.transferRate").defineInRange("transferRate", 100_000, 1, Integer.MAX_VALUE);
            cableMaxNetworkSize = b.comment("Most cables in one network. Longer runs split into separate networks, which still pass",
                            "energy along only through the blocks plugged into both.")
                    .translation("barelyfunctionalcontraptions.configuration.energy_cable.maxNetworkSize").defineInRange("maxNetworkSize", 4096, 1, 1_000_000);
            b.pop();

            b.comment("Fluid Pipe (touching pipes form one network that carries fluids between tanks)").translation("barelyfunctionalcontraptions.configuration.fluid_pipe").push("fluid_pipe");
            pipeTransferRate = b.comment("Most mB per tick one pipe network carries in total, however many pipes and blocks are on it.")
                    .translation("barelyfunctionalcontraptions.configuration.fluid_pipe.transferRate").defineInRange("transferRate", 4_000, 1, Integer.MAX_VALUE);
            pipeMaxNetworkSize = b.comment("Most pipes in one network. Longer runs split into separate networks, which only pass",
                            "fluid along through the blocks plugged into both.")
                    .translation("barelyfunctionalcontraptions.configuration.fluid_pipe.maxNetworkSize").defineInRange("maxNetworkSize", 4096, 1, 1_000_000);
            b.pop();

            b.comment("Item Pipe (touching pipes form one network that carries items between inventories)").translation("barelyfunctionalcontraptions.configuration.item_pipe").push("item_pipe");
            itemPipeTransferRate = b.comment("Most items per tick one pipe network carries in total, however many pipes and blocks are on it.")
                    .translation("barelyfunctionalcontraptions.configuration.item_pipe.transferRate").defineInRange("transferRate", 16, 1, Integer.MAX_VALUE);
            itemPipeMaxNetworkSize = b.comment("Most pipes in one network. Longer runs split into separate networks, which only pass",
                            "items along through the blocks plugged into both.")
                    .translation("barelyfunctionalcontraptions.configuration.item_pipe.maxNetworkSize").defineInRange("maxNetworkSize", 4096, 1, 1_000_000);
            b.pop();

            b.comment("Which items /bfc generate may turn into wool types (feeding items and separator outputs).",
                    "Applies to generate, generate all, preview, material, item and hand. Existing definitions are not touched.").translation("barelyfunctionalcontraptions.configuration.generator").push("generator");
            generatorAllowedTabs = b.comment("Creative tabs an item must appear in. Default: Building Blocks, Ingredients and Food & Drinks.",
                            "Modded items count when their mod adds them to one of these tabs. Empty = any creative tab.")
                    .translation("barelyfunctionalcontraptions.configuration.generator.allowedCreativeTabs").defineListAllowEmpty("allowedCreativeTabs",
                            List.of("minecraft:building_blocks", "minecraft:ingredients", "minecraft:food_and_drinks"),
                            () -> "minecraft:ingredients", o -> o instanceof String str && net.minecraft.resources.Identifier.tryParse(str) != null);
            generatorRequireStackable = b.comment("Blacklist every item that does not stack (max stack size 1): tools, armour, buckets, potions, stews...")
                    .translation("barelyfunctionalcontraptions.configuration.generator.requireStackable").define("requireStackable", true);
            b.pop();
        }

        public Set<RelativeSide> sides(ModConfigSpec.ConfigValue<List<? extends String>> value) {
            EnumSet<RelativeSide> set = EnumSet.noneOf(RelativeSide.class);
            for (String s : get(value)) {
                RelativeSide side = RelativeSide.parse(s);
                if (side != null) set.add(side);
            }
            return set;
        }
    }

    public static final class Client {
        public final ModConfigSpec.BooleanValue ambientParticles;
        public final ModConfigSpec.DoubleValue dyeTintStrength;
        public final ModConfigSpec.BooleanValue showSheepSparkleOverlay;
        public final ModConfigSpec.BooleanValue showResourceGrowths;
        public final ModConfigSpec.BooleanValue blockTexturedWool;
        public final ModConfigSpec.BooleanValue detailedWoolTooltips;
        public final ModConfigSpec.BooleanValue detailedMachineTooltips;

        Client(ModConfigSpec.Builder b) {
            ambientParticles = b.comment("Occasionally emit resource-coloured particles from infused sheep.")
                    .translation("barelyfunctionalcontraptions.configuration.ambientParticles").define("ambientParticles", true);
            dyeTintStrength = b.comment("How strongly a sheep's dye colour shows through infused wool (0 = pure resource colour, 1 = pure dye colour).",
                            "Only applies when the server option preserveWoolColour is enabled.")
                    .translation("barelyfunctionalcontraptions.configuration.dyeTintStrength").defineInRange("dyeTintStrength", 0.3, 0.0, 1.0);
            showSheepSparkleOverlay = b.comment("Render the glinting accent overlay on infused sheep wool.")
                    .translation("barelyfunctionalcontraptions.configuration.showSheepSparkleOverlay").define("showSheepSparkleOverlay", true);
            showResourceGrowths = b.comment("Render small blocks of the infused resource growing out of the sheep's fleece (fewer as the infusion is used up).")
                    .translation("barelyfunctionalcontraptions.configuration.showResourceGrowths").define("showResourceGrowths", true);
            blockTexturedWool = b.comment("Infused sheep wear a fleece made from their resource's block (Block of Redstone, Oak Log...; not the themed sheep, which keep their own designs); off, a plain fleece in the resource's colour.")
                    .translation("barelyfunctionalcontraptions.configuration.blockTexturedWool").define("blockTexturedWool", true);
            detailedWoolTooltips = b.comment("Show separation output, energy and time in resource wool tooltips (otherwise only while holding Shift).")
                    .translation("barelyfunctionalcontraptions.configuration.detailedWoolTooltips").define("detailedWoolTooltips", false);
            detailedMachineTooltips = b.comment("Show extended status tooltips (energy per tick, recipe time) in the Mechanical Separator GUI.")
                    .translation("barelyfunctionalcontraptions.configuration.detailedMachineTooltips").define("detailedMachineTooltips", true);
        }
    }

    private static boolean isSide(Object o) {
        return o instanceof String s && RelativeSide.parse(s) != null;
    }

    static String upper(String s) {
        return s.trim().toUpperCase(Locale.ROOT);
    }

    /** Small convenience for lambdas that need lazily-evaluated config values. */
    public static <T> Supplier<T> lazy(ModConfigSpec.ConfigValue<T> value) {
        return () -> get(value);
    }
}
