package com.jax3.barelyfunctionalcontraptions.mycelial.config;

import com.jax3.barelyfunctionalcontraptions.mycelial.fuel.FuelEntryParser;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * Server-side (per world, synced to clients) configuration. Every gameplay and balancing value of the
 * mod lives here. The generated file is {@code config/barelyfunctionalcontraptions-mycelial-synced.toml} (or {@code <world>/syncedconfig/}); a copy
 * placed in {@code defaultconfigs/} is used for new worlds.
 * <p>
 * NeoForge watches the file and reloads it while the server runs. All values are read live each tick,
 * so edits apply without a restart. The only exception is JEI, which shows the values received when the
 * player joined; rejoin the world to refresh JEI.
 */
public final class ServerConfig {
    public static final ModConfigSpec SPEC;

    // [general]
    public static final ModConfigSpec.BooleanValue REQUIRE_WATER;
    public static final ModConfigSpec.BooleanValue PAUSE_WHEN_ENERGY_FULL;
    public static final ModConfigSpec.IntValue ACTIVE_LIGHT_LEVEL;
    public static final ModConfigSpec.BooleanValue ALLOW_BUCKET_INTERACTION;

    // [energy]
    public static final ModConfigSpec.DoubleValue BASE_GENERATION;
    public static final ModConfigSpec.IntValue MAX_ENERGY_STORAGE;
    public static final ModConfigSpec.IntValue OUTPUT_TRANSFER_RATE;
    public static final ModConfigSpec.BooleanValue AUTO_OUTPUT;
    public static final ModConfigSpec.EnumValue<EnergyRounding> ROUNDING;

    // [wrench]
    public static final ModConfigSpec.BooleanValue WRENCH_DISMANTLE;

    // [fuel]
    public static final ModConfigSpec.ConfigValue<List<? extends String>> FUELS;

    // [water]
    public static final ModConfigSpec.IntValue TANK_CAPACITY;
    public static final ModConfigSpec.IntValue WATER_PER_INTERVAL;
    public static final ModConfigSpec.IntValue WATER_INTERVAL;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ACCEPTED_FLUIDS;
    public static final ModConfigSpec.BooleanValue ALLOW_FLUID_EXTRACTION;

    // [mycelium]
    public static final ModConfigSpec.BooleanValue MYCELIUM_ENABLED;
    public static final ModConfigSpec.DoubleValue INITIAL_CHANCE;
    public static final ModConfigSpec.DoubleValue CHANCE_INCREASE;
    public static final ModConfigSpec.DoubleValue MAX_CHANCE;
    public static final ModConfigSpec.IntValue ATTEMPT_INTERVAL;
    public static final ModConfigSpec.IntValue SEARCH_RADIUS;
    public static final ModConfigSpec.IntValue MAX_CONVERSIONS;
    public static final ModConfigSpec.BooleanValue ONLY_DIRT;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> CONVERTIBLE_BLOCKS;
    public static final ModConfigSpec.ConfigValue<String> RESULT_BLOCK;
    public static final ModConfigSpec.BooleanValue REQUIRE_AIR_ABOVE;
    public static final ModConfigSpec.BooleanValue REQUIRE_LIGHT;
    public static final ModConfigSpec.IntValue MIN_LIGHT;
    public static final ModConfigSpec.BooleanValue RESET_ON_SUCCESS;
    public static final ModConfigSpec.BooleanValue RESET_ON_STOP;
    public static final ModConfigSpec.BooleanValue TRACK_CONVERSIONS;
    public static final ModConfigSpec.BooleanValue HUGE_MUSHROOM_ENABLED;
    public static final ModConfigSpec.DoubleValue HUGE_MUSHROOM_CHANCE;
    public static final ModConfigSpec.DoubleValue HUGE_MUSHROOM_RED_RATIO;
    public static final ModConfigSpec.IntValue HUGE_MUSHROOM_MIN_DISTANCE;

    // [performance]
    public static final ModConfigSpec.IntValue GUI_SYNC_INTERVAL;
    public static final ModConfigSpec.IntValue CONTAINER_INTERVAL;
    public static final ModConfigSpec.IntValue OUTPUT_INTERVAL;

    // [compatibility]
    public static final ModConfigSpec.BooleanValue FIRE_PLACE_EVENTS;
    public static final ModConfigSpec.BooleanValue RESPECT_SPAWN_PROTECTION;
    public static final ModConfigSpec.ConfigValue<String> FAKE_PLAYER_NAME;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        b.comment("General machine behaviour.").translation("barelyfunctionalcontraptions.configuration.general").push("general");
        REQUIRE_WATER = b.comment("If true, a generator only runs while its tank holds enough water for its next consumption.",
                        "If false, water is still consumed when present but its absence never stops the generator.")
                .translation("barelyfunctionalcontraptions.configuration.general.requireWater").define("requireWater", true);
        PAUSE_WHEN_ENERGY_FULL = b.comment("If true, a generator whose energy buffer is full pauses: it keeps its fuel progress and",
                        "consumes no mushrooms or water until energy is extracted. If false, it keeps burning and the",
                        "energy that does not fit is discarded.")
                .translation("barelyfunctionalcontraptions.configuration.general.pauseWhenEnergyFull").define("pauseWhenEnergyFull", true);
        ACTIVE_LIGHT_LEVEL = b.comment("Light level emitted by a running generator (0 disables light).")
                .translation("barelyfunctionalcontraptions.configuration.general.activeLightLevel").defineInRange("activeLightLevel", 10, 0, 15);
        ALLOW_BUCKET_INTERACTION = b.comment("If true, right-clicking the generator with a water bucket or other fluid container fills its tank.")
                .translation("barelyfunctionalcontraptions.configuration.general.allowBucketInteraction").define("allowBucketInteraction", true);
        b.pop();

        b.comment("Energy generation, storage and output.").translation("barelyfunctionalcontraptions.configuration.energy").push("energy");
        BASE_GENERATION = b.comment("FE/t produced by one running generator, before its fuel's energy multiplier.")
                .translation("barelyfunctionalcontraptions.configuration.energy.baseGeneration").defineInRange("baseGeneration", 200.0D, 0.0D, 1_000_000.0D);
        MAX_ENERGY_STORAGE = b.comment("Internal energy buffer of each generator, in FE.")
                .translation("barelyfunctionalcontraptions.configuration.energy.maxEnergyStorage").defineInRange("maxEnergyStorage", 100_000, 1, Integer.MAX_VALUE);
        OUTPUT_TRANSFER_RATE = b.comment("Maximum FE per tick each generator pushes to (or lets be pulled by) neighbouring blocks.")
                .translation("barelyfunctionalcontraptions.configuration.energy.outputTransferRate").defineInRange("outputTransferRate", 4_000, 0, Integer.MAX_VALUE);
        AUTO_OUTPUT = b.comment("If true, generators actively push energy into adjacent energy receivers (cables, machines).",
                        "If false, energy must be pulled out by the neighbouring block.")
                .translation("barelyfunctionalcontraptions.configuration.energy.autoOutput").define("autoOutput", true);
        ROUNDING = b.comment("How fractional FE/t values become whole FE each tick:",
                        "ACCUMULATE = carry fractions between ticks (exact long-run output),",
                        "NEAREST = round each tick, FLOOR = round down, CEILING = round up.",
                        "The window shows NEAREST for ACCUMULATE and the chosen mode otherwise.")
                .translation("barelyfunctionalcontraptions.configuration.energy.rounding").defineEnum("rounding", EnergyRounding.ACCUMULATE);
        b.pop();

        b.comment("The Barely Functional Wrench.").translation("barelyfunctionalcontraptions.configuration.wrench").push("wrench");
        WRENCH_DISMANTLE = b.comment("Hitting any of this mod's blocks with the wrench breaks it at once and puts it, and anything that",
                        "spills out of it, straight into the player's inventory. Dismantling doesn't use up the wrench.")
                .translation("barelyfunctionalcontraptions.configuration.wrench.dismantle_blocks").define("dismantle_blocks", true);
        b.pop();

        b.comment("Mushroom fuels. Each entry is a string: \"<item id or #tag>;burn=<ticks>;energy=<x>;water=<x>;mycelium=<x>;scaling=<x>\"",
                "  burn     (required) ticks of generation per item, 1-1000000",
                "  energy   multiplier on the base FE/t (default 1.0)",
                "  water    multiplier on water consumption (default 1.0)",
                "  mycelium multiplier on the mycelium chance increase per failed attempt (default 1.0)",
                "  scaling  no longer used (generators no longer form networks); accepted and ignored",
                "Exact item entries take priority over tag entries. Example for another mod: \"#c:mushrooms;burn=400\"").translation("barelyfunctionalcontraptions.configuration.fuel").push("fuel");
        FUELS = b.comment("Accepted mushroom fuels.")
                .translation("barelyfunctionalcontraptions.configuration.fuel.fuels").defineListAllowEmpty("fuels",
                        List.of(
                                "minecraft:brown_mushroom;burn=400;energy=1.0;water=1.0;mycelium=1.0",
                                "minecraft:red_mushroom;burn=600;energy=1.25;water=1.0;mycelium=1.0"),
                        () -> "minecraft:brown_mushroom;burn=400",
                        FuelEntryParser::isValid);
        b.pop();

        b.comment("Water tank and consumption.").translation("barelyfunctionalcontraptions.configuration.water").push("water");
        TANK_CAPACITY = b.comment("Water tank capacity of each generator in mB. Lowering it discards water above the new capacity.")
                .translation("barelyfunctionalcontraptions.configuration.water.tankCapacity").defineInRange("tankCapacity", 8_000, 1_000, 1_000_000);
        WATER_PER_INTERVAL = b.comment("mB of water a running generator consumes every 'consumptionInterval' ticks (before fuel multipliers).")
                .translation("barelyfunctionalcontraptions.configuration.water.consumptionAmount").defineInRange("consumptionAmount", 10, 0, 100_000);
        WATER_INTERVAL = b.comment("Ticks between water consumptions.")
                .translation("barelyfunctionalcontraptions.configuration.water.consumptionInterval").defineInRange("consumptionInterval", 20, 1, 72_000);
        ACCEPTED_FLUIDS = b.comment("Fluids accepted into the tank. Fluid ids or #tags.")
                .translation("barelyfunctionalcontraptions.configuration.water.acceptedFluids").defineListAllowEmpty("acceptedFluids", List.of("minecraft:water"), () -> "minecraft:water", ServerConfig::isResourceIdOrTag);
        ALLOW_FLUID_EXTRACTION = b.comment("If true, pipes and buckets may drain water back out of a generator.")
                .translation("barelyfunctionalcontraptions.configuration.water.allowFluidExtraction").define("allowFluidExtraction", false);
        b.pop();

        b.comment("Mycelium spreading. While running, a generator periodically tries to turn a nearby block into mycelium.",
                "Each eligible attempt (one with at least one valid target) that fails raises the chance; at 100% the next attempt always succeeds.",
                "All chances are fractions: 0.01 = 1%.").translation("barelyfunctionalcontraptions.configuration.mycelium").push("mycelium");
        MYCELIUM_ENABLED = b.comment("Enable mycelium conversion.").translation("barelyfunctionalcontraptions.configuration.mycelium.enabled").define("enabled", true);
        INITIAL_CHANCE = b.comment("Chance of the first attempt, and the value the chance resets to.")
                .translation("barelyfunctionalcontraptions.configuration.mycelium.initialChance").defineInRange("initialChance", 0.01D, 0.0D, 1.0D);
        CHANCE_INCREASE = b.comment("Increase in chance after each unsuccessful eligible attempt (0.005 = +0.5 percentage points).")
                .translation("barelyfunctionalcontraptions.configuration.mycelium.chanceIncrease").defineInRange("chanceIncrease", 0.005D, 0.0D, 1.0D);
        MAX_CHANCE = b.comment("Upper limit of the chance. With 1.0 the attempt after reaching the limit is guaranteed to succeed.")
                .translation("barelyfunctionalcontraptions.configuration.mycelium.maxChance").defineInRange("maxChance", 1.0D, 0.0D, 1.0D);
        ATTEMPT_INTERVAL = b.comment("Ticks a generator must run between conversion attempts.")
                .translation("barelyfunctionalcontraptions.configuration.mycelium.attemptInterval").defineInRange("attemptInterval", 100, 1, 72_000);
        SEARCH_RADIUS = b.comment("Radius (in blocks, on every axis) of the cube searched for convertible blocks.")
                .translation("barelyfunctionalcontraptions.configuration.mycelium.searchRadius").defineInRange("searchRadius", 4, 0, 8);
        MAX_CONVERSIONS = b.comment("Blocks converted by one successful attempt.")
                .translation("barelyfunctionalcontraptions.configuration.mycelium.maxConversionsPerAttempt").defineInRange("maxConversionsPerAttempt", 1, 1, 64);
        ONLY_DIRT = b.comment("If true, only minecraft:dirt is converted. If false, the 'convertibleBlocks' list is used instead.")
                .translation("barelyfunctionalcontraptions.configuration.mycelium.onlyDirt").define("onlyDirt", true);
        CONVERTIBLE_BLOCKS = b.comment("Blocks (ids or #tags) that may be converted when onlyDirt = false.")
                .translation("barelyfunctionalcontraptions.configuration.mycelium.convertibleBlocks").defineListAllowEmpty("convertibleBlocks", List.of("minecraft:dirt", "minecraft:coarse_dirt", "minecraft:rooted_dirt"),
                        () -> "minecraft:dirt", ServerConfig::isResourceIdOrTag);
        RESULT_BLOCK = b.comment("Block placed by a successful conversion.")
                .translation("barelyfunctionalcontraptions.configuration.mycelium.resultBlock").define("resultBlock", "minecraft:mycelium", ServerConfig::isResourceId);
        REQUIRE_AIR_ABOVE = b.comment("If true, the block above the target must be air.").translation("barelyfunctionalcontraptions.configuration.mycelium.requireAirAbove").define("requireAirAbove", true);
        REQUIRE_LIGHT = b.comment("If true, the block above the target must have at least 'minimumLightLevel' light.")
                .translation("barelyfunctionalcontraptions.configuration.mycelium.requireLight").define("requireLight", false);
        MIN_LIGHT = b.comment("Minimum light level used when requireLight = true (vanilla mycelium spreading uses 9).")
                .translation("barelyfunctionalcontraptions.configuration.mycelium.minimumLightLevel").defineInRange("minimumLightLevel", 9, 0, 15);
        RESET_ON_SUCCESS = b.comment("If true, the chance resets to initialChance after a successful conversion.")
                .translation("barelyfunctionalcontraptions.configuration.mycelium.resetChanceOnSuccess").define("resetChanceOnSuccess", true);
        RESET_ON_STOP = b.comment("If true, the chance resets to initialChance whenever the generator stops running.")
                .translation("barelyfunctionalcontraptions.configuration.mycelium.resetChanceOnStop").define("resetChanceOnStop", false);
        TRACK_CONVERSIONS = b.comment("If true, the GUI shows how many blocks each generator converted since it was loaded.")
                .translation("barelyfunctionalcontraptions.configuration.mycelium.trackConversions").define("trackConversions", true);
        HUGE_MUSHROOM_ENABLED = b.comment("If true, a block that was just converted into mycelium may sprout a huge mushroom.")
                .translation("barelyfunctionalcontraptions.configuration.mycelium.hugeMushroomEnabled").define("hugeMushroomEnabled", true);
        HUGE_MUSHROOM_CHANCE = b.comment("Chance that each converted block sprouts a huge mushroom (0.05 = 5%).",
                        "The mushroom only grows if it has room and every chunk it would touch is loaded.")
                .translation("barelyfunctionalcontraptions.configuration.mycelium.hugeMushroomChance").defineInRange("hugeMushroomChance", 0.05D, 0.0D, 1.0D);
        HUGE_MUSHROOM_RED_RATIO = b.comment("Share of huge mushrooms that are red (the rest are brown). 0.5 = half and half.")
                .translation("barelyfunctionalcontraptions.configuration.mycelium.hugeMushroomRedRatio").defineInRange("hugeMushroomRedRatio", 0.5D, 0.0D, 1.0D);
        HUGE_MUSHROOM_MIN_DISTANCE = b.comment("Minimum horizontal distance (in blocks) between the generator and a huge mushroom's stem,",
                        "so caps do not wall in the machine. Converted blocks closer than this never sprout one.")
                .translation("barelyfunctionalcontraptions.configuration.mycelium.hugeMushroomMinDistance").defineInRange("hugeMushroomMinDistance", 3, 0, 8);
        b.pop();

        b.comment("Performance tuning.").translation("barelyfunctionalcontraptions.configuration.performance").push("performance");
        GUI_SYNC_INTERVAL = b.comment("Ticks between GUI updates sent to players viewing a generator.")
                .translation("barelyfunctionalcontraptions.configuration.performance.guiSyncInterval").defineInRange("guiSyncInterval", 5, 1, 100);
        CONTAINER_INTERVAL = b.comment("Ticks between attempts to empty fluid containers placed in the bucket slot.")
                .translation("barelyfunctionalcontraptions.configuration.performance.containerProcessInterval").defineInRange("containerProcessInterval", 10, 1, 200);
        OUTPUT_INTERVAL = b.comment("Ticks between energy pushes to neighbours. Each push sends up to outputTransferRate x interval FE.")
                .translation("barelyfunctionalcontraptions.configuration.performance.energyOutputInterval").defineInRange("energyOutputInterval", 1, 1, 20);
        b.pop();

        b.comment("Compatibility with other mods.").translation("barelyfunctionalcontraptions.configuration.compatibility").push("compatibility");
        FIRE_PLACE_EVENTS = b.comment("If true, each mycelium conversion fires a block place event as a fake player so protection",
                        "mods (claims, regions) can cancel it.")
                .translation("barelyfunctionalcontraptions.configuration.compatibility.firePlaceEvents").define("firePlaceEvents", true);
        RESPECT_SPAWN_PROTECTION = b.comment("If true, conversions never happen inside vanilla spawn protection or outside the world border.")
                .translation("barelyfunctionalcontraptions.configuration.compatibility.respectSpawnProtection").define("respectSpawnProtection", true);
        FAKE_PLAYER_NAME = b.comment("Name of the fake player used for protection checks.")
                .translation("barelyfunctionalcontraptions.configuration.compatibility.fakePlayerName").define("fakePlayerName", "[MycelialPower]");
        b.pop();

        SPEC = b.build();
    }

    private ServerConfig() {
    }

    private static boolean isResourceId(Object o) {
        return o instanceof String s && Identifier.tryParse(s) != null;
    }

    private static boolean isResourceIdOrTag(Object o) {
        if (!(o instanceof String s)) {
            return false;
        }
        return Identifier.tryParse(s.startsWith("#") ? s.substring(1) : s) != null;
    }

    /** Whether the server config has been loaded (false on the title screen). */
    public static boolean isLoaded() {
        return SPEC.isLoaded();
    }

    /** Reads a value, falling back to its default when the config is not loaded yet (e.g. JEI on the title screen). */
    public static <T> T get(ModConfigSpec.ConfigValue<T> value) {
        return SPEC.isLoaded() ? value.get() : value.getDefault();
    }

    /** Effective maximum chance, never below the initial chance. */
    public static double maxChance() {
        return Math.max(get(MAX_CHANCE), 0.0D);
    }

    public static double initialChance() {
        return Math.min(get(INITIAL_CHANCE), maxChance());
    }
}
