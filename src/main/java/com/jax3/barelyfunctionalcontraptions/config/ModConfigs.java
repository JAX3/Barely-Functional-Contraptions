package com.jax3.barelyfunctionalcontraptions.config;

import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * All of the mod's configuration, in two files.
 *
 * <p>{@link #SERVER} ({@code config/barelyfunctionalcontraptions-synced.toml}; on 26.3 a copy in
 * {@code <world>/syncedconfig/} overrides it per world) is synchronised to connected clients by NeoForge, so values that
 * affect what clients display (JEI energy figures) stay consistent in multiplayer. {@link #CLIENT}
 * ({@code config/barelyfunctionalcontraptions-client.toml}) holds purely visual preferences. Until 1.5.32 there were four
 * files, two per half of the mod; {@link ConfigMigration} carries their settings over.</p>
 *
 * <p>Only settings a player or pack maker would realistically change are here; fixed values are in {@link Tuning}.
 * Per-resource values (feeding item, outputs, colours...) live in data-pack JSON, see {@code SheepResourceManager}.</p>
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

    public static final class Server {
        // ---------------------------------------------------------------- sheep
        public final ModConfigSpec.BooleanValue feedingEnabled;
        public final ModConfigSpec.BooleanValue allowBabies;
        public final ModConfigSpec.BooleanValue breedingKeepsInfusion;
        public final ModConfigSpec.BooleanValue breedingNeedsBothParents;
        public final ModConfigSpec.BooleanValue allowReplacingInfusion;
        public final ModConfigSpec.BooleanValue infusionConsumedByShearing;
        public final ModConfigSpec.IntValue infusionUsesOverride;
        public final ModConfigSpec.BooleanValue killDropsEnabled;
        public final ModConfigSpec.DoubleValue woodSheepChance;
        public final ModConfigSpec.IntValue caveSheepSeconds;
        public final ModConfigSpec.IntValue caveSheepMaxNearby;

        // ---------------------------------------------------------------- separator
        public final ModConfigSpec.IntValue energyCapacity;
        public final ModConfigSpec.IntValue maxEnergyInput;
        public final ModConfigSpec.IntValue defaultEnergyCost;
        public final ModConfigSpec.DoubleValue primaryOutputMultiplier;
        public final ModConfigSpec.DoubleValue energyCostMultiplier;
        public final ModConfigSpec.DoubleValue processingSpeedMultiplier;
        public final ModConfigSpec.IntValue attractionRange;
        public final ModConfigSpec.DoubleValue separatorJamChance;
        public final ModConfigSpec.BooleanValue extractFromAnySide;
        public final ModConfigSpec.IntValue creativeGeneratorOutput;
        public final ModConfigSpec.IntValue glowPanelSunRate;
        public final ModConfigSpec.IntValue glowPanelLightRate;
        public final ModConfigSpec.IntValue glowPanelDustMinutes;
        public final ModConfigSpec.IntValue humeFieldUntunedMin;
        public final ModConfigSpec.IntValue humeFieldUntunedMax;
        public final ModConfigSpec.IntValue humeFieldMinPerSheep;
        public final ModConfigSpec.IntValue humeFieldMaxPerSheep;
        public final ModConfigSpec.IntValue humeFieldPulseInterval;
        public final ModConfigSpec.IntValue humeFieldTicksPerRoll;
        public final ModConfigSpec.IntValue humeFieldMaxSculk;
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
        public final ModConfigSpec.IntValue woolPackerEnergyPerBale;
        public final ModConfigSpec.IntValue woolPackerTicksPerBale;
        public final ModConfigSpec.DoubleValue woolPackerLooseChance;
        public final ModConfigSpec.DoubleValue baleYield;
        public final ModConfigSpec.IntValue treadmillPower;
        public final ModConfigSpec.IntValue treadmillTicksPerWheat;
        public final ModConfigSpec.IntValue treadmillWalkTicks;
        public final ModConfigSpec.IntValue treadmillRestTicks;
        public final ModConfigSpec.IntValue thermalPowerPerPair;
        public final ModConfigSpec.IntValue thermalMaxPairs;
        public final ModConfigSpec.IntValue thermalWaterPerTick;
        public final ModConfigSpec.IntValue thermalUnstableTicks;
        public final ModConfigSpec.BooleanValue thermalMeltdownExplodes;
        public final ModConfigSpec.DoubleValue thermalMeltdownPower;
        public final ModConfigSpec.IntValue thermalFatigueTicks;
        public final ModConfigSpec.ConfigValue<List<? extends String>> thermalHotSources;
        public final ModConfigSpec.ConfigValue<List<? extends String>> thermalColdSources;
        public final ModConfigSpec.IntValue echoPowerPerSheep;
        public final ModConfigSpec.IntValue echoMaxSheep;
        public final ModConfigSpec.IntValue echoQuietBelow;
        public final ModConfigSpec.IntValue echoLoudAbove;
        public final ModConfigSpec.IntValue echoSleepTicks;
        public final ModConfigSpec.IntValue echoWakeTicks;
        public final ModConfigSpec.IntValue echoShriekTicks;
        public final ModConfigSpec.IntValue echoShriekCooldown;
        public final ModConfigSpec.IntValue echoShriekRadius;
        public final ModConfigSpec.ConfigValue<List<? extends String>> echoSources;
        public final ModConfigSpec.IntValue staticPowerPerSheep;
        public final ModConfigSpec.IntValue staticMaxSheep;
        public final ModConfigSpec.ConfigValue<List<? extends String>> staticSheepPower;
        public final ModConfigSpec.DoubleValue staticShockStrength;
        public final ModConfigSpec.IntValue staticWearTicks;
        public final ModConfigSpec.IntValue statusPanelRange;
        public final ModConfigSpec.IntValue crateStacks;
        public final ModConfigSpec.BooleanValue crateBursting;
        public final ModConfigSpec.IntValue trawlerHaulTicks;
        public final ModConfigSpec.DoubleValue trawlerLureChance;
        public final ModConfigSpec.DoubleValue trawlerTangleChance;
        public final ModConfigSpec.IntValue tidalMeanPerSheep;
        public final ModConfigSpec.IntValue tidalSwingPerSheep;
        public final ModConfigSpec.IntValue tidalOverflowSeconds;
        public final ModConfigSpec.IntValue implosionSparkInterval;
        public final ModConfigSpec.IntValue implosionSparkEnergy;
        public final ModConfigSpec.IntValue implosionBatch;
        public final ModConfigSpec.DoubleValue implosionSpillChance;
        public final ModConfigSpec.IntValue explosiveRegrowSeconds;
        public final ModConfigSpec.IntValue energySheepCapacity;
        public final ModConfigSpec.IntValue energySheepChargePerTick;
        public final ModConfigSpec.IntValue magnetSheepRadius;
        public final ModConfigSpec.DoubleValue magnetSheepFlipChance;
        public final ModConfigSpec.BooleanValue magnetSheepPullsPlayerDrops;
        public final ModConfigSpec.IntValue glitchSheepJumpRadius;
        public final ModConfigSpec.BooleanValue glitchSheepCountersObserve;
        public final ModConfigSpec.IntValue woolSackSplitMinutes;
        public final ModConfigSpec.IntValue crateControllerRange;
        public final ModConfigSpec.IntValue crateControllerMaxCrates;
        public final ModConfigSpec.DoubleValue speedUpgradeTime;
        public final ModConfigSpec.DoubleValue speedUpgradeEnergy;
        public final ModConfigSpec.DoubleValue efficiencyUpgradeTime;
        public final ModConfigSpec.DoubleValue efficiencyUpgradeEnergy;
        public final ModConfigSpec.BooleanValue herdDoubleCount;
        public final ModConfigSpec.IntValue seederRadius;
        public final ModConfigSpec.IntValue seederEnergyPerTick;
        public final ModConfigSpec.DoubleValue seederGrazeMultiplier;
        public final ModConfigSpec.BooleanValue seederOvergrowth;
        public final ModConfigSpec.IntValue chillerFrostSeconds;
        public final ModConfigSpec.IntValue chillerTicksPerIce;
        public final ModConfigSpec.IntValue chillerWaterPerIce;
        public final ModConfigSpec.ConfigValue<List<? extends String>> chillerColdSources;
        public final ModConfigSpec.IntValue blazeFurnaceRadius;
        public final ModConfigSpec.IntValue blazeFurnaceMaxHeaters;
        public final ModConfigSpec.DoubleValue blazeFurnaceFireChance;
        public final ModConfigSpec.IntValue automaticShearsInterval;
        public final ModConfigSpec.DoubleValue automaticShearsNickChance;
        public final ModConfigSpec.IntValue automaticShearsEnergyPerShear;
        public final ModConfigSpec.IntValue reservoirWaterPerSecond;
        public final ModConfigSpec.IntValue reservoirCapacity;
        public final ModConfigSpec.BooleanValue reservoirRequireInfinite;
        public final ModConfigSpec.IntValue energyCubeCapacityPerCube;
        public final ModConfigSpec.IntValue energyCubeTransferPerCube;
        public final ModConfigSpec.IntValue energyCubeMaxGroupSize;
        public final ModConfigSpec.IntValue zpeEnergyPerBlock;
        public final ModConfigSpec.IntValue zpeMaxRange;
        public final ModConfigSpec.IntValue zpeCapacity;
        public final ModConfigSpec.IntValue zpeMaxOutput;
        public final ModConfigSpec.DoubleValue zpeBeamDamage;
        public final ModConfigSpec.IntValue cableTransferRate;
        public final ModConfigSpec.IntValue tankCapacityPerTank;
        public final ModConfigSpec.IntValue tankTransferPerTank;
        public final ModConfigSpec.IntValue pipeTransferRate;
        public final ModConfigSpec.IntValue itemPipeTransferRate;

        // ---------------------------------------------------------------- Mycelial Generator and wrench
        public final ModConfigSpec.DoubleValue mycelialBaseGeneration;
        public final ModConfigSpec.IntValue mycelialEnergyCapacity;
        public final ModConfigSpec.IntValue mycelialOutputRate;
        public final ModConfigSpec.IntValue mycelialTankCapacity;
        public final ModConfigSpec.IntValue mycelialWaterUse;
        public final ModConfigSpec.ConfigValue<List<? extends String>> mycelialFuels;
        public final ModConfigSpec.BooleanValue myceliumEnabled;
        public final ModConfigSpec.IntValue myceliumSearchRadius;
        public final ModConfigSpec.DoubleValue hugeMushroomChance;
        public final ModConfigSpec.BooleanValue myceliumPlaceEvents;
        public final ModConfigSpec.BooleanValue wrenchDismantle;

        // ---------------------------------------------------------------- /bfc generate
        public final ModConfigSpec.ConfigValue<List<? extends String>> generatorAllowedTabs;

        Server(ModConfigSpec.Builder b) {
            b.comment("Resource infusion of sheep. Per-resource settings live in data/<namespace>/barelyfunctionalcontraptions/sheep_resources/*.json")
                    .translation("barelyfunctionalcontraptions.configuration.sheep").push("sheep");
            feedingEnabled = b.comment("Allow players to infuse sheep by right-clicking them with a resource.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.feedingEnabled").define("feedingEnabled", true);
            allowBabies = b.comment("Allow lambs to be infused (their wool is only dropped once grown).")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.allowBabies").define("allowBabies", false);
            breedingKeepsInfusion = b.comment("Lambs bred from infused sheep are born infused with a parent's resource, with a full set of",
                            "shearings. Two parents with different resources pass on one of the two at random.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.breedingKeepsInfusion").define("breedingKeepsInfusion", true);
            breedingNeedsBothParents = b.comment("Only pass the infusion on when both parents are infused (otherwise one infused parent is enough).")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.breedingNeedsBothParents").define("breedingNeedsBothParents", false);
            allowReplacingInfusion = b.comment("Allow feeding a different resource to an already-infused sheep, replacing the old infusion (the old one is lost).")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.allowReplacingInfusion").define("allowReplacingInfusion", false);
            infusionConsumedByShearing = b.comment("If true, each shearing uses up one 'use' of the infusion; when none remain the sheep returns to normal.",
                            "If false, infusions are PERMANENT (turns sheep into an unlimited generator - not recommended for survival packs).")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.infusionConsumedByShearing").define("infusionConsumedByShearing", true);
            infusionUsesOverride = b.comment("Shearings every infusion lasts, for every wool type (built-in, generated and data-pack ones).",
                            "-1 uses each resource definition's own 'infusion_uses' (9 for blocks, 1 for gems...). The multiplier below still applies.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.infusionUsesOverride").defineInRange("infusionUsesOverride", 100, -1, 1_000_000);
            killDropsEnabled = b.comment("Killing an infused sheep that still has its wool drops its resource wool and the resource itself, a little more than shearing it.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep.killDropsEnabled").define("killDropsEnabled", true);
            b.pop();

            b.comment("Wood and Stone sheep found in the wild, already infused for their full shearings.").translation("barelyfunctionalcontraptions.configuration.natural_spawns").push("natural_spawns");
            woodSheepChance = b.comment("Chance (0-1) that a sheep spawning naturally in a forest or taiga (biome tag barelyfunctionalcontraptions:wood_sheep_spawn_in) is a Wood sheep. 0 = never.")
                    .translation("barelyfunctionalcontraptions.configuration.natural_spawns.woodSheepChance").defineInRange("woodSheepChance", 0.2, 0.0, 1.0);
            caveSheepSeconds = b.comment("Every this many seconds each player gets one try at Stone sheep appearing on a stone cave floor 24 to 48 blocks away (biome tag barelyfunctionalcontraptions:stone_sheep_spawn_in). 0 = never.")
                    .translation("barelyfunctionalcontraptions.configuration.natural_spawns.caveSheepSeconds").defineInRange("caveSheepSeconds", 30, 0, 3_600);
            caveSheepMaxNearby = b.comment("No more Stone sheep appear where this many are already within 48 blocks.")
                    .translation("barelyfunctionalcontraptions.configuration.natural_spawns.caveSheepMaxNearby").defineInRange("caveSheepMaxNearby", 3, 1, 32);
            b.pop();

            b.comment("Sheep attraction: a Blaze Sheep Furnace, Snow Sheep Chiller, Thermal Reaction Chamber, Echo Chamber or Static Generator with a Sheep Attractor fitted calls its sheep back into its working area when one wanders a little way out").translation("barelyfunctionalcontraptions.configuration.sheep_attraction").push("sheep_attraction");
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
            primaryOutputMultiplier = b.comment("Multiplier on the primary (resource) output. Fractions are applied as a chance for one extra item.")
                    .translation("barelyfunctionalcontraptions.configuration.separator.primaryOutputMultiplier").defineInRange("primaryOutputMultiplier", 1.0, 0.0, 64.0);
            energyCostMultiplier = b.comment("Efficiency multiplier on total energy cost. 0.5 = half the FE per operation.")
                    .translation("barelyfunctionalcontraptions.configuration.separator.energyCostMultiplier").defineInRange("energyCostMultiplier", 1.0, 0.0, 100.0);
            processingSpeedMultiplier = b.comment("Speed multiplier. 2.0 = operations take half as many ticks as each wool's processing_ticks (total energy is unchanged).")
                    .translation("barelyfunctionalcontraptions.configuration.separator.processingSpeedMultiplier").defineInRange("processingSpeedMultiplier", 2.0, 0.01, 100.0);
            separatorJamChance = b.comment("Chance (0-1) that the separator jams when it starts on a different wool from the last one: lint from",
                            "the old wool clogs it. 0 = it never jams.")
                    .translation("barelyfunctionalcontraptions.configuration.separator.jamChance").defineInRange("jamChance", 0.1, 0.0, 1.0);
            String sideHelp = "Valid values: FRONT, BACK, LEFT, RIGHT, TOP, BOTTOM (relative to the machine's front face).";
            extractFromAnySide = b.comment("Whether pipes (and other mods' item handlers) may take outputs from its input sides too, like the Automatic",
                            "Shears: how those sides start in its I/O panel (Input/Output, or Input when off). A side set in the panel keeps its setting.")
                    .translation("barelyfunctionalcontraptions.configuration.separator.pipesTakeOutputsFromAnySide").define("pipesTakeOutputsFromAnySide", true);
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
            glowPanelDustMinutes = b.comment("Minutes for a panel to gather a full coat of dust. Rain on it washes it clean, and so does a Brush. 0 = no dust.")
                    .translation("barelyfunctionalcontraptions.configuration.glow_panel.dustMinutes").defineInRange("dustMinutes", 30, 0, 100_000);
            b.pop();

            b.comment("Hume Field Generator (late game, 2x2x3). Every ticksPerRoll ticks its field rolls a random amount of FE per tick",
                    "and pushes that much each tick straight into whatever touches it. It has no buffer: whatever isn't taken that tick is lost.",
                    "Sculk sheep near it tune the field: with none it rolls between untunedMin and untunedMax, and each Sculk sheep raises the",
                    "low end by minPerSheep and the high end by maxPerSheep. Every pulseInterval ticks its field pulses (just for show).").translation("barelyfunctionalcontraptions.configuration.hume_field_generator").push("hume_field_generator");
            humeFieldUntunedMin = b.comment("Least FE it makes in a tick with no Sculk sheep.")
                    .translation("barelyfunctionalcontraptions.configuration.hume_field_generator.untunedMin").defineInRange("untunedMin", 0, 0, 1_000_000);
            humeFieldUntunedMax = b.comment("Most FE it makes in a tick with no Sculk sheep (if it's below untunedMin, the two are swapped).")
                    .translation("barelyfunctionalcontraptions.configuration.hume_field_generator.untunedMax").defineInRange("untunedMax", 800, 0, 1_000_000);
            humeFieldMinPerSheep = b.comment("How much each Sculk sheep raises the least it makes in a tick (FE/t).")
                    .translation("barelyfunctionalcontraptions.configuration.hume_field_generator.minPerSheep").defineInRange("minPerSheep", 150, 0, 1_000_000);
            humeFieldMaxPerSheep = b.comment("How much each Sculk sheep raises the most it makes in a tick (FE/t). Raising the low end more than the high end steadies it.")
                    .translation("barelyfunctionalcontraptions.configuration.hume_field_generator.maxPerSheep").defineInRange("maxPerSheep", 100, 0, 1_000_000);
            humeFieldTicksPerRoll = b.comment("Ticks each random amount lasts before its field rolls a new one (20 = a second; 1 = a new one every tick).")
                    .translation("barelyfunctionalcontraptions.configuration.hume_field_generator.ticksPerRoll").defineInRange("ticksPerRoll", 20, 1, 72_000);
            humeFieldPulseInterval = b.comment("Ticks between its field's pulses, a burst of sparks and a hum (20 = a second). 0: it never pulses.")
                    .translation("barelyfunctionalcontraptions.configuration.hume_field_generator.pulseInterval").defineInRange("pulseInterval", 100, 0, 72_000);
            humeFieldMaxSculk = b.comment("Most Sculk sheep that count. 0: sheep don't tune it.")
                    .translation("barelyfunctionalcontraptions.configuration.hume_field_generator.maxSculkSheep").defineInRange("maxSculkSheep", 4, 0, 16);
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
            b.pop();

            b.comment("Wool Packer (FE-powered; presses 9 of the same resource wool into a Wool Bale) and Wool Bales in the Mechanical Separator").translation("barelyfunctionalcontraptions.configuration.wool_packer").push("wool_packer");
            woolPackerEnergyPerBale = b.comment("FE to press one bale. 0 = the packer needs no power.")
                    .translation("barelyfunctionalcontraptions.configuration.wool_packer.energyPerBale").defineInRange("energyPerBale", 1_000, 0, Integer.MAX_VALUE);
            woolPackerTicksPerBale = b.comment("Ticks to press one bale (20 = one second).")
                    .translation("barelyfunctionalcontraptions.configuration.wool_packer.ticksPerBale").defineInRange("ticksPerBale", 20, 1, 72_000);
            woolPackerLooseChance = b.comment("Chance (0-1) that a bale is packed loose: one more wool goes into it and puffs away as fluff (only",
                            "when there are 10 or more wool in). 0 = it never packs loose.")
                    .translation("barelyfunctionalcontraptions.configuration.wool_packer.looseChance").defineInRange("looseChance", 0.05, 0.0, 1.0);
            baleYield = b.comment("What separating one bale gives, in pieces of wool's worth of outputs. One bale holds 9 wool, so above 9 is the reward for baling: 12 = a third more of every output. Counts are capped at a stack so a bale never jams the separator.")
                    .translation("barelyfunctionalcontraptions.configuration.wool_packer.baleYield").defineInRange("baleYield", 12.0, 1.0, 64.0);
            b.pop();

            b.comment("Blaze Sheep Furnace (makes FE from the heat of Blaze sheep in the area around and above it; heat sources are data-driven, see furnace_heat)").translation("barelyfunctionalcontraptions.configuration.blaze_furnace").push("blaze_furnace");
            blazeFurnaceRadius = b.comment("How far out the heating area reaches from the furnace, in blocks: 1 = the 3x3 columns around it, 2 = 5x5 (default), and so on. It always covers the furnace's own level and the block above. The area outline follows it.")
                    .translation("barelyfunctionalcontraptions.configuration.blaze_furnace.radius").defineInRange("radius", 2, 0, 8);
            blazeFurnaceMaxHeaters = b.comment("Most heat sources (sheep) one furnace counts; the hottest are used.")
                    .translation("barelyfunctionalcontraptions.configuration.blaze_furnace.maxHeatSources").defineInRange("maxHeatSources", 4, 1, 64);
            blazeFurnaceFireChance = b.comment("Chance (0-1), every half second while Blaze sheep heat it, that a spark lights a fire beside a",
                            "flammable block (wood, wool, leaves...) near it. 0 = it never does. Keep it in stone.")
                    .translation("barelyfunctionalcontraptions.configuration.blaze_furnace.fireChance").defineInRange("fireChance", 0.02, 0.0, 1.0);
            b.pop();

            b.comment("Sheep Treadmill (a sheep walks its belt for wheat and makes FE)").translation("barelyfunctionalcontraptions.configuration.sheep_treadmill").push("sheep_treadmill");
            treadmillPower = b.comment("FE/t while a sheep walks it, before the bonuses below.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep_treadmill.power").defineInRange("power", 20, 0, 1_000_000);
            treadmillTicksPerWheat = b.comment("Ticks of walking one Wheat feeds (600 = 30 seconds). A Hay Bale feeds nine times as long.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep_treadmill.ticksPerWheat").defineInRange("ticksPerWheat", 600, 1, 72_000);
            treadmillWalkTicks = b.comment("Ticks a sheep walks before it's worn out and needs a rest (2400 = 2 minutes), for a sheep with 1 Endurance.")
                    .translation("barelyfunctionalcontraptions.configuration.sheep_treadmill.walkTicks").defineInRange("walkTicks", 2400, 1, 720_000);
            treadmillRestTicks = b.comment("Ticks a worn-out sheep rests before it will walk again (600 = 30 seconds).")
                    .translation("barelyfunctionalcontraptions.configuration.sheep_treadmill.restTicks").defineInRange("restTicks", 600, 0, 720_000);
            b.pop();

            b.comment("Thermal Reaction Chamber (late-game generator: Blaze sheep against its hot side, Snow sheep against its cold side, water through the middle)").translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber").push("thermal_reaction_chamber");
            thermalPowerPerPair = b.comment("FE/t from the first pair (a Blaze sheep matched by a Snow sheep). Each pair after it adds less, see falloff.")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.powerPerPair").defineInRange("powerPerPair", 2_500, 0, 1_000_000);
            thermalMaxPairs = b.comment("Most pairs one chamber counts.")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.maxPairs").defineInRange("maxPairs", 6, 1, 64);
            thermalWaterPerTick = b.comment("mB of water it uses each tick while it reacts. Without water it stops and vents scalding steam out of its front.")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.waterPerTick").defineInRange("waterPerTick", 250, 0, 100_000);
            thermalUnstableTicks = b.comment("Ticks it can run hot or cold before it melts down or freezes solid (600 = 30 seconds). Running balanced counts it back down.")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.unstableTicks").defineInRange("unstableTicks", 600, 20, 72_000);
            thermalMeltdownExplodes = b.comment("Whether a meltdown explodes. If false it only singes the hot side's sheep and shuts down until it cools.")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.meltdownExplodes").define("meltdownExplodes", true);
            thermalMeltdownPower = b.comment("Size of the meltdown explosion (TNT is 4).")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.meltdownPower").defineInRange("meltdownPower", 4.0, 0.0, 16.0);
            thermalFatigueTicks = b.comment("Ticks a sheep can react before its fleece is spent and it must be re-infused (72000 = an hour). 0 = never.")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.fatigueTicks").defineInRange("fatigueTicks", 72_000, 0, Integer.MAX_VALUE);
            thermalHotSources = b.comment("Sheep resources whose sheep heat its hot side (with their fleece on).")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.hotSources").defineListAllowEmpty("hotSources", List.of("barelyfunctionalcontraptions:blaze"), () -> "barelyfunctionalcontraptions:blaze", o -> o instanceof String);
            thermalColdSources = b.comment("Sheep resources whose sheep chill its cold side (with their fleece on).")
                    .translation("barelyfunctionalcontraptions.configuration.thermal_reaction_chamber.coldSources").defineListAllowEmpty("coldSources", List.of("barelyfunctionalcontraptions:snow"), () -> "barelyfunctionalcontraptions:snow", o -> o instanceof String);
            b.pop();

            b.comment("Echo Chamber (late-game generator, 3x3x3: Warden sheep in front of its dish turn the vibrations they hear into power)").translation("barelyfunctionalcontraptions.configuration.echo_chamber").push("echo_chamber");
            echoPowerPerSheep = b.comment("FE/t from the first Warden sheep, with the noise in the sweet spot and perfectly steady. Each sheep after it adds less, see falloff.")
                    .translation("barelyfunctionalcontraptions.configuration.echo_chamber.powerPerSheep").defineInRange("powerPerSheep", 8_000, 0, 1_000_000);
            echoMaxSheep = b.comment("Most Warden sheep one chamber counts.")
                    .translation("barelyfunctionalcontraptions.configuration.echo_chamber.maxSheep").defineInRange("maxSheep", 4, 1, 64);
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
            echoSources = b.comment("Sheep resources whose sheep listen for it (with their fleece on).")
                    .translation("barelyfunctionalcontraptions.configuration.echo_chamber.sources").defineListAllowEmpty("sources", List.of("barelyfunctionalcontraptions:warden"), () -> "barelyfunctionalcontraptions:warden", o -> o instanceof String);
            b.pop();

            b.comment("Static Generator (mid-game generator: sheep rubbing against Copper Combs in its pen build static, which its dome arcs into power)").translation("barelyfunctionalcontraptions.configuration.static_generator").push("static_generator");
            staticPowerPerSheep = b.comment("FE/t of charge from a sheep against a fresh comb, unless sheepPower lists its resource: six plain sheep make 600 FE/t.")
                    .translation("barelyfunctionalcontraptions.configuration.static_generator.powerPerSheep").defineInRange("powerPerSheep", 100, 0, 1_000_000);
            staticMaxSheep = b.comment("Most sheep one generator counts.")
                    .translation("barelyfunctionalcontraptions.configuration.static_generator.maxSheep").defineInRange("maxSheep", 6, 1, 64);
            staticSheepPower = b.comment("FE/t of charge from sheep of particular resources, as \"resource=power\".")
                    .translation("barelyfunctionalcontraptions.configuration.static_generator.sheepPower").defineListAllowEmpty("sheepPower", List.of("barelyfunctionalcontraptions:copper=150", "barelyfunctionalcontraptions:redstone=125"),
                            () -> "barelyfunctionalcontraptions:copper=150", o -> o instanceof String str && str.contains("="));
            staticShockStrength = b.comment("How hard a shock knocks things back.")
                    .translation("barelyfunctionalcontraptions.configuration.static_generator.shockStrength").defineInRange("shockStrength", 1.2, 0.0, 10.0);
            staticWearTicks = b.comment("Ticks a comb can be worked before it oxidises a stage (24000 = 20 minutes). Waxed combs don't age.")
                    .translation("barelyfunctionalcontraptions.configuration.static_generator.wearTicks").defineInRange("wearTicks", 24_000, 1, Integer.MAX_VALUE);
            b.pop();

            b.comment("Machine Status Panel (a wall screen showing how the machines linked to it with the Barely Functional Wrench are doing)").translation("barelyfunctionalcontraptions.configuration.status_panel").push("status_panel");
            statusPanelRange = b.comment("How far from the panel a machine can be, in blocks.")
                    .translation("barelyfunctionalcontraptions.configuration.status_panel.range").defineInRange("range", 200, 1, 356);
            b.pop();

            b.comment("Wool-Lined Crate (holds lots of one kind of item and shows it on its front; bulges when nearly full, and may burst)").translation("barelyfunctionalcontraptions.configuration.crate").push("crate");
            crateStacks = b.comment("Stacks of its item a crate holds (32 = 2,048 of an item that stacks to 64).")
                    .translation("barelyfunctionalcontraptions.configuration.crate.stacks").defineInRange("stacks", 32, 1, 1_024);
            crateBursting = b.comment("Whether a full crate pushed for more can burst.")
                    .translation("barelyfunctionalcontraptions.configuration.crate.bursting").define("bursting", true);
            b.pop();

            b.comment("Fleece Trawler (fishes the pool in front of it, powered by Tide sheep swimming in it)").translation("barelyfunctionalcontraptions.configuration.fleece_trawler").push("fleece_trawler");
            trawlerHaulTicks = b.comment("Ticks one haul takes with one Tide sheep in a full-size pool (600 = 30 seconds); more sheep, a bigger pool, ocean or river water and rain make it quicker.")
                    .translation("barelyfunctionalcontraptions.configuration.fleece_trawler.haulTicks").defineInRange("haulTicks", 600, 20, 72_000);
            trawlerLureChance = b.comment("Chance a haul with resource wool in its lure slot brings up that resource instead of fish.")
                    .translation("barelyfunctionalcontraptions.configuration.fleece_trawler.lureChance").defineInRange("lureChance", 0.3, 0.0, 1.0);
            trawlerTangleChance = b.comment("Chance a haul tangles its net (it stops until it's cut free with shears).")
                    .translation("barelyfunctionalcontraptions.configuration.fleece_trawler.tangleChance").defineInRange("tangleChance", 0.04, 0.0, 1.0);
            b.pop();

            b.comment("Tidal Basin (makes FE from a tide that Tide sheep swimming in the pool in front of it raise; high at noon and midnight)").translation("barelyfunctionalcontraptions.configuration.tidal_basin").push("tidal_basin");
            tidalMeanPerSheep = b.comment("Average FE/t for each Tide sheep swimming in a full-size pool (up to 4 count). A smaller pool makes less, down to half at the least it needs.")
                    .translation("barelyfunctionalcontraptions.configuration.tidal_basin.meanPerSheep").defineInRange("meanPerSheep", 625, 0, 1_000_000);
            tidalSwingPerSheep = b.comment("FE/t the tide swings either side of the average, for each sheep: added at high tide, taken off at low tide. A full moon makes the swing 1.5 times this, a new moon half.")
                    .translation("barelyfunctionalcontraptions.configuration.tidal_basin.swingPerSheep").defineInRange("swingPerSheep", 375, 0, 1_000_000);
            tidalOverflowSeconds = b.comment("Seconds between the water sources it spills round its pool while it overflows (near high tide with its buffer full). 0 = it never overflows.")
                    .translation("barelyfunctionalcontraptions.configuration.tidal_basin.overflowSeconds").defineInRange("overflowSeconds", 30, 0, 3_600);
            b.pop();

            b.comment("Implosion Chamber (cracks cobblestone into gravel and gravel into sand with the blasts of Explosive sheep in its pen)").translation("barelyfunctionalcontraptions.configuration.implosion_chamber").push("implosion_chamber");
            implosionSparkInterval = b.comment("Ticks between the sparks it lights an Explosive sheep's fuse with (100 = 5 seconds).")
                    .translation("barelyfunctionalcontraptions.configuration.implosion_chamber.sparkInterval").defineInRange("sparkInterval", 100, 20, 12_000);
            implosionSparkEnergy = b.comment("FE each spark takes. 0 = runs without power.")
                    .translation("barelyfunctionalcontraptions.configuration.implosion_chamber.sparkEnergy").defineInRange("sparkEnergy", 1_000, 0, 1_000_000);
            implosionBatch = b.comment("Items one blast cracks a step: cobblestone into gravel, and gravel into sand.")
                    .translation("barelyfunctionalcontraptions.configuration.implosion_chamber.batch").defineInRange("batch", 8, 1, 64);
            implosionSpillChance = b.comment("Chance (0-1) that a blast spills some of what it cracked onto the floor of its pen. Nothing spills while a",
                            "hopper or pipe is right under it. 0 = it never spills.")
                    .translation("barelyfunctionalcontraptions.configuration.implosion_chamber.spillChance").defineInRange("spillChance", 0.25, 0.0, 1.0);
            explosiveRegrowSeconds = b.comment("About how many seconds a popped (or sheared) Explosive sheep takes to regrow its wool on its own, without grass. 0 = only by grazing, like any sheep.")
                    .translation("barelyfunctionalcontraptions.configuration.implosion_chamber.explosiveRegrowSeconds").defineInRange("explosiveRegrowSeconds", 20, 0, 3_600);
            b.pop();

            b.comment("Energy sheep (infused with a Hume Energy Cube: drains cubes near it and charges machines and powered tools round it, wirelessly)").translation("barelyfunctionalcontraptions.configuration.energy_sheep").push("energy_sheep");
            energySheepCapacity = b.comment("FE its fleece holds.")
                    .translation("barelyfunctionalcontraptions.configuration.energy_sheep.capacity").defineInRange("capacity", 100_000, 1, 100_000_000);
            energySheepChargePerTick = b.comment("Most FE a tick it shares out, between everything it charges.")
                    .translation("barelyfunctionalcontraptions.configuration.energy_sheep.chargePerTick").defineInRange("chargePerTick", 2_000, 0, 1_000_000);
            b.pop();

            b.comment("Magnet sheep (infused with a Lodestone: pulls loose items round it into its fleece; shearing empties it)").translation("barelyfunctionalcontraptions.configuration.magnet_sheep").push("magnet_sheep");
            magnetSheepRadius = b.comment("How far from it the loose items it pulls in can be, in blocks.")
                    .translation("barelyfunctionalcontraptions.configuration.magnet_sheep.radius").defineInRange("radius", 4, 1, 8);
            magnetSheepFlipChance = b.comment("Chance (0-1) its poles flip anyway, throwing out what it holds, each time it pulls something in. 0 = only when full.")
                    .translation("barelyfunctionalcontraptions.configuration.magnet_sheep.flipChance").defineInRange("flipChance", 0.05, 0.0, 1.0);
            magnetSheepPullsPlayerDrops = b.comment("Whether it pulls in items a player threw (once they can be picked up). False keeps it off players' drops on servers.")
                    .translation("barelyfunctionalcontraptions.configuration.magnet_sheep.pullsPlayerDrops").define("pullsPlayerDrops", true);
            b.pop();

            b.comment("Glitch sheep (infused with an Ender Pearl: blinks out and back in somewhere near, its fleece settling on the wool of a resource sheep round it)").translation("barelyfunctionalcontraptions.configuration.glitch_sheep").push("glitch_sheep");
            glitchSheepJumpRadius = b.comment("How far from where it vanished it can come back, in blocks. Fences and walls don't stop it.")
                    .translation("barelyfunctionalcontraptions.configuration.glitch_sheep.jumpRadius").defineInRange("jumpRadius", 8, 1, 16);
            glitchSheepCountersObserve = b.comment("Whether a Herd Counter observes the sheep in its area: an observed Glitch sheep doesn't blink, and its fleece stays as it is.")
                    .translation("barelyfunctionalcontraptions.configuration.glitch_sheep.countersObserve").define("countersObserve", true);
            b.pop();

            b.comment("Wool Sack (carries one sheep with everything it saves; its wool keeps growing while you carry it)").translation("barelyfunctionalcontraptions.configuration.wool_sack").push("wool_sack");
            woolSackSplitMinutes = b.comment("Minutes a sheep can be carried in a Wool Sack before its wool splits the sack. Time in a chest or crate doesn't count. 0 = never.")
                    .translation("barelyfunctionalcontraptions.configuration.wool_sack.splitMinutes").defineInRange("splitMinutes", 20, 0, 1_440);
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
            b.pop();

            b.comment("Herd Counter (counts the sheep in a pen in front of its screen, and puts any count on a comparator; needs no power)").translation("barelyfunctionalcontraptions.configuration.herd_counter").push("herd_counter");
            herdDoubleCount = b.comment("Whether it's barely functional: a sheep dashing past its screen (running, or knocked back) is now and then counted twice for a moment. Steady, in its window, smooths it out.")
                    .translation("barelyfunctionalcontraptions.configuration.herd_counter.doubleCount").define("doubleCount", true);
            b.pop();

            b.comment("Grass Seeder (turns the dirt its sheep have eaten back to grass, grows short grass, and gets sheared sheep grazing sooner)").translation("barelyfunctionalcontraptions.configuration.grass_seeder").push("grass_seeder");
            seederRadius = b.comment("How far out its area reaches: 2 = the 5x5 around it (default). It tends the ground it stands on.")
                    .translation("barelyfunctionalcontraptions.configuration.grass_seeder.radius").defineInRange("radius", 2, 1, 8);
            seederEnergyPerTick = b.comment("FE a tick while it tends, instead of Bone Meal (with water): taken for each block it tends, so 20 x 40 = 800 FE a block.")
                    .translation("barelyfunctionalcontraptions.configuration.grass_seeder.energyPerTick").defineInRange("energyPerTick", 20, 0, 1_000_000);
            seederGrazeMultiplier = b.comment("How much sooner sheared sheep in its area graze (and so regrow their wool) than on plain grass: 4 = four times as often. 1 = no boost.")
                    .translation("barelyfunctionalcontraptions.configuration.grass_seeder.grazeMultiplier").defineInRange("grazeMultiplier", 4.0, 1.0, 100.0);
            seederOvergrowth = b.comment("Whether it overgrows: with nothing to tend and Trim off, its short grass shoots up into tall grass, which sheep can't eat and Automatic Shears can't see them in. Trim, in its window, keeps it short.")
                    .translation("barelyfunctionalcontraptions.configuration.grass_seeder.overgrowth").define("overgrowth", true);
            b.pop();

            b.comment("Snow Sheep Chiller (freezes water into Ice with the cold of Snow sheep in the area around and above it; needs no power)").translation("barelyfunctionalcontraptions.configuration.chiller").push("chiller");
            chillerTicksPerIce = b.comment("Ticks to freeze one Ice with one Snow sheep (100 = 5 seconds). More sheep freeze faster.")
                    .translation("barelyfunctionalcontraptions.configuration.chiller.ticksPerIce").defineInRange("ticksPerIce", 100, 1, 72_000);
            chillerWaterPerIce = b.comment("mB of water each Ice takes (1000 = a bucket).")
                    .translation("barelyfunctionalcontraptions.configuration.chiller.waterPerIce").defineInRange("waterPerIce", 1_000, 0, 1_000_000);
            chillerColdSources = b.comment("Sheep resources whose sheep chill it (with their fleece on).")
                    .translation("barelyfunctionalcontraptions.configuration.chiller.coldSources").defineListAllowEmpty("coldSources", List.of("barelyfunctionalcontraptions:snow"), () -> "barelyfunctionalcontraptions:snow", o -> o instanceof String);
            chillerFrostSeconds = b.comment("Seconds its Snow sheep can keep chilling it with the Ice slot full before it frosts over. 0 = it never does.")
                    .translation("barelyfunctionalcontraptions.configuration.chiller.frostSeconds").defineInRange("frostSeconds", 60, 0, 72_000);
            b.pop();

            b.comment("Automatic Shears (FE-powered; shears sheep in the 3x3 area in front of it into its inventory)").translation("barelyfunctionalcontraptions.configuration.automatic_shears").push("automatic_shears");
            automaticShearsInterval = b.comment("Ticks between shearing sweeps (10 = half a second). Each sweep shears every ready sheep in the area.")
                    .translation("barelyfunctionalcontraptions.configuration.automatic_shears.shearInterval").defineInRange("shearInterval", 10, 1, 72_000);
            automaticShearsEnergyPerShear = b.comment("FE used for each sheep sheared. 0 = runs without power.")
                    .translation("barelyfunctionalcontraptions.configuration.automatic_shears.energyPerShear").defineInRange("energyPerShear", 2_000, 0, Integer.MAX_VALUE);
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
            b.pop();

            b.comment("Hume Energy Cube (FE storage; touching cubes join into one battery)").translation("barelyfunctionalcontraptions.configuration.energy_cube").push("energy_cube");
            energyCubeCapacityPerCube = b.comment("FE each cube adds to its group's buffer.")
                    .translation("barelyfunctionalcontraptions.configuration.energy_cube.capacityPerCube").defineInRange("capacityPerCube", 1_000_000, 1_000, Integer.MAX_VALUE);
            energyCubeTransferPerCube = b.comment("FE/t each cube adds to its group's transfer rate (in, out and pushing).")
                    .translation("barelyfunctionalcontraptions.configuration.energy_cube.transferPerCube").defineInRange("transferPerCube", 10_000, 1, Integer.MAX_VALUE);
            energyCubeMaxGroupSize = b.comment("Most cubes that join one group. Cubes beyond this form another group.")
                    .translation("barelyfunctionalcontraptions.configuration.energy_cube.maxGroupSize").defineInRange("maxGroupSize", 64, 1, 4096);
            b.pop();

            b.comment("Fluid Tank (stores one fluid; touching tanks join into one tank)").translation("barelyfunctionalcontraptions.configuration.fluid_tank").push("fluid_tank");
            tankCapacityPerTank = b.comment("mB each tank adds to its group's capacity (16000 = 16 buckets).")
                    .translation("barelyfunctionalcontraptions.configuration.fluid_tank.capacityPerTank")
                    .defineInRange("capacityPerTank", 16_000, 1_000, 100_000_000);
            tankTransferPerTank = b.comment("mB/t each tank adds to its group's transfer rate (in, out and pushing). 1000 = a bucket a tick.")
                    .translation("barelyfunctionalcontraptions.configuration.fluid_tank.transferPerTank")
                    .defineInRange("transferPerTank", 1_000, 1, 1_000_000);
            b.pop();

            b.comment("Zero Point Energy Module (two modules facing each other link with a beam; a Dragon sheep sent back and forth along it makes FE)").translation("barelyfunctionalcontraptions.configuration.zero_point_energy_module").push("zero_point_energy_module");
            zpeEnergyPerBlock = b.comment("FE/t a linked pair makes for every block of open space between the modules, while its beam holds a",
                            "Dragon sheep. With no Dragon sheep it makes nothing. The two modules share one pool, so all of it can be",
                            "taken from either module. Default: a 10-block gap makes 10,000 FE/t.")
                    .translation("barelyfunctionalcontraptions.configuration.zero_point_energy_module.energyPerBlock").defineInRange("energyPerBlock", 1000, 0, 1_000_000);
            zpeMaxRange = b.comment("Furthest apart (in blocks) two modules can be and still link.")
                    .translation("barelyfunctionalcontraptions.configuration.zero_point_energy_module.maxRange").defineInRange("maxRange", 16, 2, 384);
            zpeCapacity = b.comment("FE each module adds to the pair's shared buffer (a linked pair holds twice this).")
                    .translation("barelyfunctionalcontraptions.configuration.zero_point_energy_module.energyCapacity").defineInRange("energyCapacity", 50_000, 1, Integer.MAX_VALUE);
            zpeMaxOutput = b.comment("Most FE/t each module pushes into the machines and cables touching it (and that they can pull).",
                            "A linked module can always give out at least its pair's whole output, even when that is more than this,",
                            "so all of the pair's power can be taken from either module.")
                    .translation("barelyfunctionalcontraptions.configuration.zero_point_energy_module.maxOutput").defineInRange("maxOutput", 100_000, 1, Integer.MAX_VALUE);
            zpeBeamDamage = b.comment("Damage the beam does to anything living that touches it (2 = one heart), at most twice a second",
                            "while it stays in the beam (the usual hurt cooldown). 0 = the beam is harmless and doesn't burn.")
                    .translation("barelyfunctionalcontraptions.configuration.zero_point_energy_module.beamDamage").defineInRange("beamDamage", 4.0, 0.0, 1_000.0);
            b.pop();

            b.comment("Energy Cable (touching cables form one network that carries FE between generators, cubes and machines)").translation("barelyfunctionalcontraptions.configuration.energy_cable").push("energy_cable");
            cableTransferRate = b.comment("Most FE/t one cable network carries in total, however many cables and blocks are on it.")
                    .translation("barelyfunctionalcontraptions.configuration.energy_cable.transferRate").defineInRange("transferRate", 100_000, 1, Integer.MAX_VALUE);
            b.pop();

            b.comment("Fluid Pipe (touching pipes form one network that carries fluids between tanks)").translation("barelyfunctionalcontraptions.configuration.fluid_pipe").push("fluid_pipe");
            pipeTransferRate = b.comment("Most mB per tick one pipe network carries in total, however many pipes and blocks are on it.")
                    .translation("barelyfunctionalcontraptions.configuration.fluid_pipe.transferRate").defineInRange("transferRate", 4_000, 1, Integer.MAX_VALUE);
            b.pop();

            b.comment("Item Pipe (touching pipes form one network that carries items between inventories)").translation("barelyfunctionalcontraptions.configuration.item_pipe").push("item_pipe");
            itemPipeTransferRate = b.comment("Most items per tick one pipe network carries in total, however many pipes and blocks are on it.")
                    .translation("barelyfunctionalcontraptions.configuration.item_pipe.transferRate").defineInRange("transferRate", 16, 1, Integer.MAX_VALUE);
            b.pop();

            b.comment("Mycelial Generator: burns mushrooms with water for FE").translation("barelyfunctionalcontraptions.configuration.mycelial_generator").push("mycelial_generator");
            mycelialBaseGeneration = b.comment("FE/t produced by one running generator, before its fuel's energy multiplier.")
                    .translation("barelyfunctionalcontraptions.configuration.mycelial_generator.baseGeneration").defineInRange("baseGeneration", 200.0D, 0.0D, 1_000_000.0D);
            mycelialEnergyCapacity = b.comment("Internal energy buffer of each generator, in FE.")
                    .translation("barelyfunctionalcontraptions.configuration.mycelial_generator.maxEnergyStorage").defineInRange("maxEnergyStorage", 100_000, 1, Integer.MAX_VALUE);
            mycelialOutputRate = b.comment("Maximum FE per tick each generator pushes to (or lets be pulled by) neighbouring blocks.")
                    .translation("barelyfunctionalcontraptions.configuration.mycelial_generator.outputTransferRate").defineInRange("outputTransferRate", 4_000, 0, Integer.MAX_VALUE);
            mycelialTankCapacity = b.comment("Water tank capacity of each generator in mB. Lowering it discards water above the new capacity.")
                    .translation("barelyfunctionalcontraptions.configuration.mycelial_generator.tankCapacity").defineInRange("tankCapacity", 8_000, 1_000, 1_000_000);
            mycelialWaterUse = b.comment("mB of water a running generator uses each second (before fuel multipliers).")
                    .translation("barelyfunctionalcontraptions.configuration.mycelial_generator.consumptionAmount").defineInRange("consumptionAmount", 10, 0, 100_000);
            mycelialFuels = b.comment("Accepted mushroom fuels. Each entry is \"<item id or #tag>;burn=<ticks>;energy=<x>;water=<x>;mycelium=<x>\":",
                            "  burn     (required) ticks of generation per item, 1-1000000",
                            "  energy   multiplier on the base FE/t (default 1.0)",
                            "  water    multiplier on water use (default 1.0)",
                            "  mycelium multiplier on the mycelium chance increase per failed attempt (default 1.0)",
                            "Exact item entries take priority over tag entries. Example for another mod: \"#c:mushrooms;burn=400\"")
                    .translation("barelyfunctionalcontraptions.configuration.mycelial_generator.fuels").defineListAllowEmpty("fuels",
                            List.of(
                                    "minecraft:brown_mushroom;burn=400;energy=1.0;water=1.0;mycelium=1.0",
                                    "minecraft:red_mushroom;burn=600;energy=1.25;water=1.0;mycelium=1.0"),
                            () -> "minecraft:brown_mushroom;burn=400",
                            com.jax3.barelyfunctionalcontraptions.fuel.FuelEntryParser::isValid);
            b.pop();

            b.comment("Mycelium spreading: while running, a generator now and then turns a nearby dirt block into mycelium.",
                    "Each attempt that finds dirt but fails raises the chance, so one always succeeds in the end.").translation("barelyfunctionalcontraptions.configuration.mycelium").push("mycelium");
            myceliumEnabled = b.comment("Enable mycelium conversion.")
                    .translation("barelyfunctionalcontraptions.configuration.mycelium.enabled").define("enabled", true);
            myceliumSearchRadius = b.comment("Radius (in blocks, on every axis) of the cube searched for dirt.")
                    .translation("barelyfunctionalcontraptions.configuration.mycelium.searchRadius").defineInRange("searchRadius", 4, 0, 8);
            hugeMushroomChance = b.comment("Chance that each converted block sprouts a huge mushroom (0.05 = 5%). 0 = never.",
                            "The mushroom only grows if it has room and every chunk it would touch is loaded.")
                    .translation("barelyfunctionalcontraptions.configuration.mycelium.hugeMushroomChance").defineInRange("hugeMushroomChance", 0.05D, 0.0D, 1.0D);
            myceliumPlaceEvents = b.comment("If true, each conversion fires a block place event as a fake player so protection mods",
                            "(claims, regions) can cancel it.")
                    .translation("barelyfunctionalcontraptions.configuration.mycelium.firePlaceEvents").define("firePlaceEvents", true);
            b.pop();

            b.comment("The Barely Functional Wrench").translation("barelyfunctionalcontraptions.configuration.wrench").push("wrench");
            wrenchDismantle = b.comment("Hitting any of this mod's blocks with the wrench breaks it at once and puts it, and anything that",
                            "spills out of it, straight into the player's inventory. Dismantling doesn't use up the wrench.")
                    .translation("barelyfunctionalcontraptions.configuration.wrench.dismantle_blocks").define("dismantle_blocks", true);
            b.pop();

            b.comment("Which items /bfc generate may turn into wool types (feeding items and separator outputs).",
                    "Applies to generate, generate all, preview, material, item and hand. Existing definitions are not touched.").translation("barelyfunctionalcontraptions.configuration.generator").push("generator");
            generatorAllowedTabs = b.comment("Creative tabs an item must appear in. Default: Building Blocks, Ingredients and Food & Drinks.",
                            "Modded items count when their mod adds them to one of these tabs. Empty = any creative tab.")
                    .translation("barelyfunctionalcontraptions.configuration.generator.allowedCreativeTabs").defineListAllowEmpty("allowedCreativeTabs",
                            List.of("minecraft:building_blocks", "minecraft:ingredients", "minecraft:food_and_drinks"),
                            () -> "minecraft:ingredients", o -> o instanceof String str && net.minecraft.resources.Identifier.tryParse(str) != null);
            b.pop();
        }

    }

    public static final class Client {
        public final ModConfigSpec.BooleanValue ambientParticles;
        public final ModConfigSpec.BooleanValue showResourceGrowths;
        public final ModConfigSpec.BooleanValue blockTexturedWool;
        public final ModConfigSpec.BooleanValue glitchSheepEffects;
        public final ModConfigSpec.BooleanValue detailedWoolTooltips;

        public final ModConfigSpec.BooleanValue generatorParticles;
        public final ModConfigSpec.BooleanValue generatorSounds;

        Client(ModConfigSpec.Builder b) {
            ambientParticles = b.comment("Occasionally emit resource-coloured particles from infused sheep.")
                    .translation("barelyfunctionalcontraptions.configuration.ambientParticles").define("ambientParticles", true);
            showResourceGrowths = b.comment("Render small blocks of the infused resource growing out of the sheep's fleece (fewer as the infusion is used up).")
                    .translation("barelyfunctionalcontraptions.configuration.showResourceGrowths").define("showResourceGrowths", true);
            blockTexturedWool = b.comment("Infused sheep wear a fleece made from their resource's block (Block of Redstone, Oak Log...; not the themed sheep, which keep their own designs); off, a plain fleece in the resource's colour.")
                    .translation("barelyfunctionalcontraptions.configuration.blockTexturedWool").define("blockTexturedWool", true);
            glitchSheepEffects = b.comment("Glitch sheep effects: they jump about, snap their heads round and flash magenta-and-black missing-texture patches. Off, they keep still (they still blink out and back).")
                    .translation("barelyfunctionalcontraptions.configuration.glitchSheepEffects").define("glitchSheepEffects", true);
            detailedWoolTooltips = b.comment("Show separation output, energy and time in resource wool tooltips (otherwise only while holding Shift).")
                    .translation("barelyfunctionalcontraptions.configuration.detailedWoolTooltips").define("detailedWoolTooltips", false);
            generatorParticles = b.comment("Show spore particles around running Mycelial Generators.")
                    .translation("barelyfunctionalcontraptions.configuration.generatorParticles").define("generatorParticles", true);
            generatorSounds = b.comment("Play the Mycelial Generator's running sound.")
                    .translation("barelyfunctionalcontraptions.configuration.generatorSounds").define("generatorSounds", true);
        }
    }

}
