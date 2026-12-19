package com.jax3.barelyfunctionalcontraptions.config;

import com.jax3.barelyfunctionalcontraptions.config.EnergyRounding;
import com.jax3.barelyfunctionalcontraptions.blockentity.RedstoneMode;
import com.jax3.barelyfunctionalcontraptions.blockentity.RelativeSide;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Fixed tuning values. These were config options until 1.5.32, when the config was pruned to the settings a player or
 * pack maker would realistically change (see {@link ModConfigs}). Each keeps the default it had, and its old config
 * path is in its comment.
 */
public final class Tuning {
    private Tuning() {}

    /** FE buffer. (was automatic_shears.energyCapacity) */
    public static final int AUTOMATIC_SHEARS_ENERGY_CAPACITY = 50_000;

    /** FE accepted per tick (every face except the front). (was automatic_shears.maxEnergyInput) */
    public static final int AUTOMATIC_SHEARS_MAX_ENERGY_INPUT = 1_000;

    /** FE each furnace stores. (was blaze_furnace.capacity) */
    public static final int BLAZE_FURNACE_CAPACITY = 20_000;

    /** How much less each extra heat source adds: the 2nd gives (1 - falloff) of its power, the 3rd (1 - 2 x falloff) and so on. 0 = no falloff. (was blaze_furnace.falloff) */
    public static final double BLAZE_FURNACE_FALLOFF = 0.125;

    /** Most FE a furnace pushes into the blocks around it per tick, in total. (was blaze_furnace.outputPerTick) */
    public static final int BLAZE_FURNACE_OUTPUT_PER_TICK = 1_000;

    /** How much less each extra Snow sheep adds to the speed: the 2nd gives (1 - falloff), the 3rd (1 - 2 x falloff) and so on. 0 = no falloff. (was chiller.falloff) */
    public static final double CHILLER_FALLOFF = 0.125;

    /** Most Snow sheep one chiller counts. (was chiller.maxColdSources) */
    public static final int CHILLER_MAX_COLD_SOURCES = 4;

    /** How far out the chilling area reaches, in blocks: 2 = the 5x5 columns around it (default). It covers the chiller's own level and the block above. (was chiller.radius) */
    public static final int CHILLER_RADIUS = 2;

    /** mB of water a chiller holds. (was chiller.tankCapacity) */
    public static final int CHILLER_TANK_CAPACITY = 8_000;

    /** Seconds a frosted-over chiller takes to thaw once its Ice slot has room again. A Blaze sheep in its area thaws it at once. (was chiller.thawSeconds) */
    public static final int CHILLER_THAW_SECONDS = 30;

    /** Show extended status tooltips (energy per tick, recipe time) in the Mechanical Separator GUI. (was detailedMachineTooltips) */
    public static final boolean CLIENT_DETAILED_MACHINE_TOOLTIPS = true;

    /** How strongly a sheep's dye colour shows through infused wool (0 = pure resource colour, 1 = pure dye colour). Only applies when the server option preserveWoolColour is enabled. (was dyeTintStrength) */
    public static final double CLIENT_DYE_TINT_STRENGTH = 0.3;

    /** Render the glinting accent overlay on infused sheep wool. (was showSheepSparkleOverlay) */
    public static final boolean CLIENT_SHOW_SHEEP_SPARKLE_OVERLAY = true;

    /** Chance a full crate bursts each time a player pushes more at it, or each second a pipe or hopper does. (was crate.burstChance) */
    public static final double CRATE_BURST_CHANCE = 0.02;

    /** Items a bursting crate scatters. (was crate.burstItems) */
    public static final int CRATE_BURST_ITEMS = 8;

    /** Most Wool Bales one crate takes. (was crate.maxBales) */
    public static final int CRATE_MAX_BALES = 4;

    /** Stacks each Wool Bale packed into it adds. (was crate.stacksPerBale) */
    public static final int CRATE_STACKS_PER_BALE = 32;

    /** FE it stores. (was echo_chamber.capacity) */
    public static final int ECHO_CHAMBER_CAPACITY = 2_000_000;

    /** How long that Darkness lasts (200 = 10 seconds). (was echo_chamber.darknessTicks) */
    public static final int ECHO_CHAMBER_DARKNESS_TICKS = 200;

    /** How much less each extra sheep adds: the 2nd gives (1 - falloff), the 3rd (1 - 2 x falloff) and so on. 0.25 with 4 sheep = 20,000 FE/t. (was echo_chamber.falloff) */
    public static final double ECHO_CHAMBER_FALLOFF = 0.25;

    /** How far it hears vibrations from, in blocks, measured from the middle of its dish (a sculk sensor hears 8). (was echo_chamber.listenRadius) */
    public static final int ECHO_CHAMBER_LISTEN_RADIUS = 8;

    /** Most FE it pushes out of its power port (the middle of its back) per tick. (was echo_chamber.output) */
    public static final int ECHO_CHAMBER_OUTPUT = 40_000;

    /** Size of the listening pen in front of its dish: 2 = 5x5 (default), 1 = 3x3. It covers the chamber's bottom level and the block above. (was echo_chamber.radius) */
    public static final int ECHO_CHAMBER_RADIUS = 2;

    /** Ticks of noise the noise level averages over (200 = 10 seconds). The level is vibrations per 5 seconds; steadiness compares the five fifths of this window. (was echo_chamber.windowTicks) */
    public static final int ECHO_CHAMBER_WINDOW_TICKS = 200;

    /** Most cables in one network. Longer runs split into separate networks, which still pass energy along only through the blocks plugged into both. (was energy_cable.maxNetworkSize) */
    public static final int ENERGY_CABLE_MAX_NETWORK_SIZE = 4096;

    /** Push energy into machines and cables touching the group every tick. false = they must pull it. (was energy_cube.autoOutput) */
    public static final boolean ENERGY_CUBE_AUTO_OUTPUT = true;

    /** How far from it the machines and players it charges can be, in blocks. (was energy_sheep.chargeRadius) */
    public static final int ENERGY_SHEEP_CHARGE_RADIUS = 8;

    /** Most FE a tick it draws from cubes. (was energy_sheep.drainPerTick) */
    public static final int ENERGY_SHEEP_DRAIN_PER_TICK = 2_000;

    /** How far from it the Hume Energy Cubes it drains can be, in blocks. (was energy_sheep.drainRadius) */
    public static final int ENERGY_SHEEP_DRAIN_RADIUS = 3;

    /** Resource hauls one resource wool lure lasts. (was fleece_trawler.lureUses) */
    public static final int FLEECE_TRAWLER_LURE_USES = 8;

    /** Most Tide sheep that count. (was fleece_trawler.maxSheep) */
    public static final int FLEECE_TRAWLER_MAX_SHEEP = 4;

    /** Fewest water source blocks its pool needs (18 = 3x3, 2 deep). (was fleece_trawler.minPool) */
    public static final int FLEECE_TRAWLER_MIN_POOL = 18;

    /** Speed while it's raining on it. (was fleece_trawler.rainBonus) */
    public static final double FLEECE_TRAWLER_RAIN_BONUS = 1.25;

    /** Chance a haul drags up a confused sheep. (was fleece_trawler.straySheepChance) */
    public static final double FLEECE_TRAWLER_STRAY_SHEEP_CHANCE = 0.005;

    /** Speed in ocean or river biomes. (was fleece_trawler.waterBonus) */
    public static final double FLEECE_TRAWLER_WATER_BONUS = 1.25;

    /** FE its buffer holds. */
    public static final int TIDAL_BASIN_CAPACITY = 200_000;

    /** Most FE a tick it pushes into the blocks beside it. */
    public static final int TIDAL_BASIN_OUTPUT_PER_TICK = 10_000;

    /** Most Tide sheep that count. */
    public static final int TIDAL_BASIN_MAX_SHEEP = 4;

    /** Fewest water source blocks its pool needs (18 = 3x3, 2 deep). */
    public static final int TIDAL_BASIN_MIN_POOL = 18;

    /** How much a full moon swells the tide (a new moon shrinks it by as much: 1.5 here, 0.5 then). */
    public static final double TIDAL_BASIN_FULL_MOON = 1.5;

    /** How high the tide must be (-1 lowest to 1 highest) for a full buffer to overflow. */
    public static final double TIDAL_BASIN_HIGH_WATER = 0.75;

    /** Most pipes in one network. Longer runs split into separate networks, which only pass fluid along through the blocks plugged into both. (was fluid_pipe.maxNetworkSize) */
    public static final int FLUID_PIPE_MAX_NETWORK_SIZE = 4096;

    /** mB pushed each tick into neighbouring tanks (sides and top), e.g. a Mycelial Generator. 0 = no pushing. (was fluid_reservoir.outputPerTick) */
    public static final int FLUID_RESERVOIR_OUTPUT_PER_TICK = 1_000;

    /** Push fluid into machines and pipes touching the group every tick (never into other tanks). false = they must pull it. (was fluid_tank.autoOutput) */
    public static final boolean FLUID_TANK_AUTO_OUTPUT = true;

    /** Most tanks that join one group. Tanks beyond this form another group. (was fluid_tank.maxGroupSize) */
    public static final int FLUID_TANK_MAX_GROUP_SIZE = 64;

    /** Blacklist every item that does not stack (max stack size 1): tools, armour, buckets, potions, stews... (was generator.requireStackable) */
    public static final boolean GENERATOR_REQUIRE_STACKABLE = true;

    /** FE each panel stores. (was glow_panel.capacity) */
    public static final int GLOW_PANEL_CAPACITY = 10_000;

    /** Share of its power a fully dusty panel loses (0-1); a half-dusty one loses half that. (was glow_panel.dustLoss) */
    public static final double GLOW_PANEL_DUST_LOSS = 0.5;

    /** Most FE a panel pushes into the blocks beside and below it per tick, in total. (was glow_panel.outputPerTick) */
    public static final int GLOW_PANEL_OUTPUT_PER_TICK = 1_000;

    /** Blocks one Bone Meal tends. (was grass_seeder.boneMealBlocks) */
    public static final int GRASS_SEEDER_BONE_MEAL_BLOCKS = 8;

    /** FE it stores. (was grass_seeder.capacity) */
    public static final int GRASS_SEEDER_CAPACITY = 20_000;

    /** FE it takes in per tick. (was grass_seeder.maxInput) */
    public static final int GRASS_SEEDER_MAX_INPUT = 200;

    /** Chance on each turn with nothing else to do that a tuft of short grass grows tall (0.25 = about every 8 seconds). (was grass_seeder.overgrowthChance) */
    public static final double GRASS_SEEDER_OVERGROWTH_CHANCE = 0.25;

    /** Share of the grass in its area it keeps short grass growing on, for the sheep to eat (0.4 = 40%). 0 = none. (was grass_seeder.shortGrass) */
    public static final double GRASS_SEEDER_SHORT_GRASS = 0.4;

    /** mB of water it holds. (was grass_seeder.tankCapacity) */
    public static final int GRASS_SEEDER_TANK_CAPACITY = 4_000;

    /** Ticks between the blocks it tends (40 = 2 seconds): one block each time. (was grass_seeder.tickInterval) */
    public static final int GRASS_SEEDER_TICK_INTERVAL = 40;

    /** mB of water each block takes when it runs on FE. (was grass_seeder.waterPerBlock) */
    public static final int GRASS_SEEDER_WATER_PER_BLOCK = 10;

    /** How many sheep a new Herd Counter's Full mode waits for. (was herd_counter.fullTarget) */
    public static final int HERD_COUNTER_FULL_TARGET = 6;

    /** Ticks between counts (20 = every second). (was herd_counter.interval) */
    public static final int HERD_COUNTER_INTERVAL = 20;

    /** A sheep counts as low on infusion below this share of its infusion's uses (0.25 = a quarter). (was herd_counter.lowInfusion) */
    public static final double HERD_COUNTER_LOW_INFUSION = 0.25;

    /** How far its area reaches: 3 = the 7x7 in front of its screen (default). (was herd_counter.radius) */
    public static final int HERD_COUNTER_RADIUS = 3;

    /** Comparator strength each sheep counted adds (up to 15), in every mode but Full. (was herd_counter.signalPerSheep) */
    public static final int HERD_COUNTER_SIGNAL_PER_SHEEP = 1;

    /** With Steady on, how many seconds of counts it averages: steadier, but slower to follow the pen. (was herd_counter.steadySeconds) */
    public static final int HERD_COUNTER_STEADY_SECONDS = 5;

    /** How far round the machine (in blocks) Sculk sheep tune its field. (was hume_field_generator.sculkRadius) */
    public static final int HUME_FIELD_SCULK_RADIUS = 4;

    /** Its energy buffer, in FE. (was implosion_chamber.capacity) */
    public static final int IMPLOSION_CHAMBER_CAPACITY = 20_000;

    /** Most FE it takes in a tick. (was implosion_chamber.maxInput) */
    public static final int IMPLOSION_CHAMBER_MAX_INPUT = 1_000;

    /** How far its pen reaches out from it on each side (2 = 5x5, centred on it). (was implosion_chamber.radius) */
    public static final int IMPLOSION_CHAMBER_RADIUS = 2;

    /** Most items one spill throws out. (was implosion_chamber.spillCount) */
    public static final int IMPLOSION_CHAMBER_SPILL_COUNT = 2;

    /** FE the altar stores. (was infusion_altar.energyCapacity) */
    public static final int INFUSION_ALTAR_ENERGY_CAPACITY = 250_000;

    /** Seconds the altar smokes after a fizzle before it carries on. (was infusion_altar.fizzleSeconds) */
    public static final int INFUSION_ALTAR_FIZZLE_SECONDS = 5;

    /** Most FE the altar accepts per tick. (was infusion_altar.maxEnergyInput) */
    public static final int INFUSION_ALTAR_MAX_ENERGY_INPUT = 5_000;

    /** Level of Slowness on the sheep while the altar infuses it, so it doesn't wander off; taken off when the infusion ends. Only the sheep is slowed. 5 = nearly still, 0 = off. (was infusion_altar.sheepSlowness) */
    public static final int INFUSION_ALTAR_SHEEP_SLOWNESS = 5;

    /** Most pipes in one network. Longer runs split into separate networks, which only pass items along through the blocks plugged into both. (was item_pipe.maxNetworkSize) */
    public static final int ITEM_PIPE_MAX_NETWORK_SIZE = 4096;

    /** How many stacks its fleece holds before its poles flip and it throws them all back out. (was magnet_sheep.bagStacks) */
    public static final int MAGNET_SHEEP_BAG_STACKS = 9;

    /** Seconds it pulls nothing after its poles flip, so it doesn't pull the same items straight back in. (was magnet_sheep.restSeconds) */
    public static final int MAGNET_SHEEP_REST_SECONDS = 30;

    /** Shortest and longest time a Quantum sheep stays before it blinks out, in seconds. */
    public static final int QUANTUM_SHEEP_VISIBLE_MIN_SECONDS = 30, QUANTUM_SHEEP_VISIBLE_MAX_SECONDS = 90;

    /** Shortest and longest time a Quantum sheep is gone, in seconds. */
    public static final int QUANTUM_SHEEP_GONE_MIN_SECONDS = 5, QUANTUM_SHEEP_GONE_MAX_SECONDS = 20;

    /** How far round a Quantum sheep the infused sheep it can settle on may be, in blocks. */
    public static final int QUANTUM_SHEEP_ENTANGLE_RADIUS = 8;

    /** The share of a sheep's wool a Quantum sheep settled on it gives when sheared (rounded up, at least 1). */
    public static final double QUANTUM_SHEEP_YIELD_FACTOR = 0.5;

    /** Light level emitted by a running generator (0 disables light). (was general.activeLightLevel) */
    public static final int MYCELIAL_ACTIVE_LIGHT_LEVEL = 10;

    /** If true, right-clicking the generator with a water bucket or other fluid container fills its tank. (was general.allowBucketInteraction) */
    public static final boolean MYCELIAL_ALLOW_BUCKET_INTERACTION = true;

    /** If true, pipes and buckets may drain water back out of a generator. (was water.allowFluidExtraction) */
    public static final boolean MYCELIAL_ALLOW_FLUID_EXTRACTION = false;

    /** If true, generators actively push energy into adjacent energy receivers (cables, machines). If false, energy must be pulled out by the neighbouring block. (was energy.autoOutput) */
    public static final boolean MYCELIAL_AUTO_OUTPUT = true;

    /** Ticks between water consumptions. (was water.consumptionInterval) */
    public static final int MYCELIAL_CONSUMPTION_INTERVAL = 20;

    /** Ticks between attempts to empty fluid containers placed in the bucket slot. (was performance.containerProcessInterval) */
    public static final int MYCELIAL_CONTAINER_PROCESS_INTERVAL = 10;

    /** Ticks between energy pushes to neighbours. Each push sends up to outputTransferRate x interval FE. (was performance.energyOutputInterval) */
    public static final int MYCELIAL_ENERGY_OUTPUT_INTERVAL = 1;

    /** Name of the fake player used for protection checks. (was compatibility.fakePlayerName) */
    public static final String MYCELIAL_FAKE_PLAYER_NAME = "[MycelialPower]";

    /** Ticks between GUI updates sent to players viewing a generator. (was performance.guiSyncInterval) */
    public static final int MYCELIAL_GUI_SYNC_INTERVAL = 5;

    /** Spore particles spawned per animation tick (0-8). (was effects.particleDensity) */
    public static final int MYCELIAL_PARTICLE_DENSITY = 2;

    /** If true, a generator whose energy buffer is full pauses: it keeps its fuel progress and consumes no mushrooms or water until energy is extracted. If false, it keeps burning and the energy that does not fit is discarded. (was general.pauseWhenEnergyFull) */
    public static final boolean MYCELIAL_PAUSE_WHEN_ENERGY_FULL = true;

    /** If true, a generator only runs while its tank holds enough water for its next consumption. If false, water is still consumed when present but its absence never stops the generator. (was general.requireWater) */
    public static final boolean MYCELIAL_REQUIRE_WATER = true;

    /** If true, conversions never happen inside vanilla spawn protection or outside the world border. (was compatibility.respectSpawnProtection) */
    public static final boolean MYCELIAL_RESPECT_SPAWN_PROTECTION = true;

    /** How fractional FE/t values become whole FE each tick: ACCUMULATE = carry fractions between ticks (exact long-run output), NEAREST = round each tick, FLOOR = round down, CEILING = round up. The window shows NEAREST for ACCUMULATE and the chosen mode otherwise. (was energy.rounding) */
    public static final EnergyRounding MYCELIAL_ROUNDING = EnergyRounding.ACCUMULATE;

    /** Volume of the machine running sound. (was effects.soundVolume) */
    public static final double MYCELIAL_SOUND_VOLUME = 0.35D;

    /** Ticks a generator must run between conversion attempts. (was mycelium.attemptInterval) */
    public static final int MYCELIUM_ATTEMPT_INTERVAL = 100;

    /** Increase in chance after each unsuccessful eligible attempt (0.005 = +0.5 percentage points). (was mycelium.chanceIncrease) */
    public static final double MYCELIUM_CHANCE_INCREASE = 0.005D;

    /** If true, a block that was just converted into mycelium may sprout a huge mushroom. (was mycelium.hugeMushroomEnabled) */
    public static final boolean MYCELIUM_HUGE_MUSHROOM_ENABLED = true;

    /** Minimum horizontal distance (in blocks) between the generator and a huge mushroom's stem, so caps do not wall in the machine. Converted blocks closer than this never sprout one. (was mycelium.hugeMushroomMinDistance) */
    public static final int MYCELIUM_HUGE_MUSHROOM_MIN_DISTANCE = 3;

    /** Share of huge mushrooms that are red (the rest are brown). 0.5 = half and half. (was mycelium.hugeMushroomRedRatio) */
    public static final double MYCELIUM_HUGE_MUSHROOM_RED_RATIO = 0.5D;

    /** Chance of the first attempt, and the value the chance resets to. (was mycelium.initialChance) */
    public static final double MYCELIUM_INITIAL_CHANCE = 0.01D;

    /** Upper limit of the chance. With 1.0 the attempt after reaching the limit is guaranteed to succeed. (was mycelium.maxChance) */
    public static final double MYCELIUM_MAX_CHANCE = 1.0D;

    /** Blocks converted by one successful attempt. (was mycelium.maxConversionsPerAttempt) */
    public static final int MYCELIUM_MAX_CONVERSIONS_PER_ATTEMPT = 1;

    /** Minimum light level used when requireLight = true (vanilla mycelium spreading uses 9). (was mycelium.minimumLightLevel) */
    public static final int MYCELIUM_MINIMUM_LIGHT_LEVEL = 9;

    /** If true, the block above the target must be air. (was mycelium.requireAirAbove) */
    public static final boolean MYCELIUM_REQUIRE_AIR_ABOVE = true;

    /** If true, the block above the target must have at least 'minimumLightLevel' light. (was mycelium.requireLight) */
    public static final boolean MYCELIUM_REQUIRE_LIGHT = false;

    /** If true, the chance resets to initialChance whenever the generator stops running. (was mycelium.resetChanceOnStop) */
    public static final boolean MYCELIUM_RESET_CHANCE_ON_STOP = false;

    /** If true, the chance resets to initialChance after a successful conversion. (was mycelium.resetChanceOnSuccess) */
    public static final boolean MYCELIUM_RESET_CHANCE_ON_SUCCESS = true;

    /** If true, the GUI shows how many blocks each generator converted since it was loaded. (was mycelium.trackConversions) */
    public static final boolean MYCELIUM_TRACK_CONVERSIONS = true;

    /** Ticks between automatic output pushes. (was separator.autoPushInterval) */
    public static final int SEPARATOR_AUTO_PUSH_INTERVAL = 10;

    /** Automatically push outputs into inventories adjacent to output sides. (was separator.autoPushOutputs) */
    public static final boolean SEPARATOR_AUTO_PUSH_OUTPUTS = true;

    /** Global chance (0-1) to produce one extra primary output per operation, in addition to any per-resource bonus. (was separator.bonusPrimaryChance) */
    public static final double SEPARATOR_BONUS_PRIMARY_CHANCE = 0.0;

    /** Processing time in ticks when a resource/recipe does not specify 'processing_ticks'. (was separator.defaultProcessingTicks) */
    public static final int SEPARATOR_DEFAULT_PROCESSING_TICKS = 100;

    /** Redstone mode for newly placed machines. (was separator.defaultRedstoneMode) */
    public static final RedstoneMode SEPARATOR_DEFAULT_REDSTONE_MODE = RedstoneMode.IGNORED;

    /** String produced per wool when a resource does not specify 'secondary_count'. (was separator.defaultStringOutput) */
    public static final int SEPARATOR_DEFAULT_STRING_OUTPUT = 2;

    /** Sides that accept FE. (relative to the machine's front) (was separator.energyInputSides) */
    public static final Set<RelativeSide> SEPARATOR_ENERGY_INPUT_SIDES = Collections.unmodifiableSet(EnumSet.of(RelativeSide.BACK, RelativeSide.LEFT, RelativeSide.RIGHT, RelativeSide.TOP, RelativeSide.BOTTOM));

    /** If > 0, the machine always uses exactly this much FE per tick (total = this x processing ticks), ignoring per-recipe energy costs. 0 = derive per-tick usage from each recipe's total energy cost. (was separator.energyPerTickOverride) */
    public static final int SEPARATOR_ENERGY_PER_TICK_OVERRIDE = 0;

    /** Sides through which hoppers/pipes may insert wool. (relative to the machine's front) (was separator.itemInputSides) */
    public static final Set<RelativeSide> SEPARATOR_ITEM_INPUT_SIDES = Collections.unmodifiableSet(EnumSet.of(RelativeSide.TOP, RelativeSide.BACK, RelativeSide.LEFT, RelativeSide.RIGHT));

    /** Sides through which hoppers/pipes may extract outputs, and that outputs are auto-pushed into. (relative to the machine's front) (was separator.itemOutputSides) */
    public static final Set<RelativeSide> SEPARATOR_ITEM_OUTPUT_SIDES = Collections.unmodifiableSet(EnumSet.of(RelativeSide.BOTTOM));

    /** Seconds a jam lasts before it shakes itself clear. Shears on the separator clear it at once. (was separator.jamSeconds) */
    public static final int SEPARATOR_JAM_SECONDS = 10;

    /** Allow players to change the redstone mode from the GUI. If false every machine uses defaultRedstoneMode. (was separator.redstoneControlEnabled) */
    public static final boolean SEPARATOR_REDSTONE_CONTROL_ENABLED = true;

    /** If true, progress resets when the machine runs out of energy instead of pausing. (was separator.resetProgressWhenUnpowered) */
    public static final boolean SEPARATOR_RESET_PROGRESS_WHEN_UNPOWERED = false;

    /** Allow infusing a sheep that is currently sheared; its wool regrows infused. (was sheep.allowFeedingShearedSheep) */
    public static final boolean SHEEP_ALLOW_FEEDING_SHEARED_SHEEP = true;

    /** Whether Sheep Attractors work at all. (was sheep_attraction.enabled) */
    public static final boolean SHEEP_ATTRACTION_ENABLED = true;

    /** Whether feeding consumes items for players in creative mode. (was sheep.creativeConsumesItems) */
    public static final boolean SHEEP_CREATIVE_CONSUMES_ITEMS = false;

    /** Whether creative-mode players bypass the infusion cooldown and replacement restrictions. (was sheep.creativeIgnoresCooldown) */
    public static final boolean SHEEP_CREATIVE_IGNORES_COOLDOWN = true;

    /** Items consumed per feeding. -1 uses each resource definition's 'feeding_amount'. (was sheep.feedingAmountOverride) */
    public static final int SHEEP_FEEDING_AMOUNT_OVERRIDE = -1;

    /** Show resource-coloured particles and play a sound when a sheep is infused. (was sheep.feedingParticles) */
    public static final boolean SHEEP_FEEDING_PARTICLES = true;

    /** Ticks after an infusion runs out before the sheep can be infused again. 0 disables. (was sheep.infusionCooldownTicks) */
    public static final int SHEEP_INFUSION_COOLDOWN_TICKS = 0;

    /** Multiplier applied to each resource's 'infusion_uses' (number of shearings an infusion lasts). Result is rounded, minimum 1. (was sheep.infusionUsesMultiplier) */
    public static final double SHEEP_INFUSION_USES_MULTIPLIER = 1.0;

    /** Whether a killed infused sheep also drops the resource itself (one Mechanical Separator roll of its primary output, e.g. 2-4 Raw Gold). (was sheep.killDropsResource) */
    public static final boolean SHEEP_KILL_DROPS_RESOURCE = true;

    /** Extra resource wool a killed infused sheep drops on top of what one shearing gives. (was sheep.killWoolBonus) */
    public static final int SHEEP_KILL_WOOL_BONUS = 1;

    /** If true an infused sheep's wool keeps a hint of its dye colour; if false it shows only the resource colour. (was sheep.preserveWoolColour) */
    public static final boolean SHEEP_PRESERVE_WOOL_COLOUR = true;

    /** Feeding the same resource again tops the remaining shear count back up to full. (was sheep.sameResourceRefreshesUses) */
    public static final boolean SHEEP_SAME_RESOURCE_REFRESHES_USES = true;

    /** Number of bonus infused wool items when the shearing bonus triggers. (was sheep.shearingBonusAmount) */
    public static final int SHEEP_SHEARING_BONUS_AMOUNT = 1;

    /** Chance (0-1) for a shearing to drop bonus infused wool. (was sheep.shearingBonusChance) */
    public static final double SHEEP_SHEARING_BONUS_CHANCE = 0.0;

    /** Sneak + right-click a sheep with an empty hand to see its infusion in the action bar. (was sheep.sneakToInspect) */
    public static final boolean SHEEP_SNEAK_TO_INSPECT = true;

    /** How far away, in blocks, a treadmill with food in it calls a grown sheep over to its belt. 0 = it doesn't. (was sheep_treadmill.attractRadius) */
    public static final int SHEEP_TREADMILL_ATTRACT_RADIUS = 8;

    /** FE it stores. (was sheep_treadmill.capacity) */
    public static final int SHEEP_TREADMILL_CAPACITY = 20_000;

    /** How much longer a sheep walks for each Endurance point above 1: 0.25 = 25% longer per point. (was sheep_treadmill.enduranceBonus) */
    public static final double SHEEP_TREADMILL_ENDURANCE_BONUS = 0.25;

    /** Most FE it pushes into the blocks around it per tick. (was sheep_treadmill.output) */
    public static final int SHEEP_TREADMILL_OUTPUT = 200;

    /** Extra power while the sheep is sheared and running light: 0.25 = 25% more. (was sheep_treadmill.shearedBonus) */
    public static final double SHEEP_TREADMILL_SHEARED_BONUS = 0.25;

    /** Extra power for each level of Speed the sheep has: 0.2 = 20% more per level. Slowness takes as much off. (was sheep_treadmill.speedBonus) */
    public static final double SHEEP_TREADMILL_SPEED_BONUS = 0.2;

    /** Infused wool items dropped per shearing. -1 uses each resource definition's 'wool_drop_count'. (was sheep.woolDropCountOverride) */
    public static final int SHEEP_WOOL_DROP_COUNT_OVERRIDE = -1;

    /** Ticks between arcs, when its dome discharges into its buffer (60 = 3 seconds). (was static_generator.arcTicks) */
    public static final int STATIC_GENERATOR_ARC_TICKS = 60;

    /** FE it stores. (was static_generator.capacity) */
    public static final int STATIC_GENERATOR_CAPACITY = 500_000;

    /** How close a sheep must stand to a comb to be rubbed by it, in blocks from the comb's centre. (was static_generator.combReach) */
    public static final double STATIC_GENERATOR_COMB_REACH = 1.5;

    /** FE of charge its dome holds. With its buffer full the dome keeps charging, up to this. (was static_generator.domeCapacity) */
    public static final int STATIC_GENERATOR_DOME_CAPACITY = 100_000;

    /** How much less each extra sheep adds: the 2nd gives (1 - falloff), the 3rd (1 - 2 x falloff) and so on. 0 (default): every sheep counts in full. (was static_generator.falloff) */
    public static final double STATIC_GENERATOR_FALLOFF = 0.0;

    /** Most Copper Combs one generator uses (the nearest). (was static_generator.maxCombs) */
    public static final int STATIC_GENERATOR_MAX_COMBS = 4;

    /** Most FE it pushes into the blocks around its base per tick, in total. (was static_generator.output) */
    public static final int STATIC_GENERATOR_OUTPUT = 2_000;

    /** Size of its pen, centred on it: 2 = 5x5 (default). Combs and sheep count anywhere in it, at its level and the one above. (was static_generator.radius) */
    public static final int STATIC_GENERATOR_RADIUS = 2;

    /** How full its dome is (0-1) before it starts shocking anything in its pen: players and mobs get knocked back. Sheep don't. (was static_generator.shockAt) */
    public static final double STATIC_GENERATOR_SHOCK_AT = 0.5;

    /** How much charge a waxed comb gives, against a fresh one: the wax insulates a little. (was static_generator.waxedEfficiency) */
    public static final double STATIC_GENERATOR_WAXED_EFFICIENCY = 0.85;

    /** Most panels high that join into one screen. (was status_panel.maxHeight) */
    public static final int STATUS_PANEL_MAX_HEIGHT = 3;

    /** Most panels across that join into one screen. (was status_panel.maxWidth) */
    public static final int STATUS_PANEL_MAX_WIDTH = 3;

    /** Ticks between reads of its machines (20 = every second). (was status_panel.refreshTicks) */
    public static final int STATUS_PANEL_REFRESH_TICKS = 20;

    /** Machines one panel shows. (was status_panel.rowsPerPanel) */
    public static final int STATUS_PANEL_ROWS_PER_PANEL = 4;

    /** Output multiplier while both boosts burn. One boost alone tips the balance instead, like an extra sheep on that side. (was thermal_reaction_chamber.boostMultiplier) */
    public static final double THERMAL_BOOST_MULTIPLIER = 2.0;

    /** Ticks one Blaze Rod (hot slot) or Blue Ice (cold slot) burns (600 = 30 seconds). (was thermal_reaction_chamber.boostTicks) */
    public static final int THERMAL_BOOST_TICKS = 600;

    /** FE it stores. (was thermal_reaction_chamber.capacity) */
    public static final int THERMAL_CAPACITY = 2_000_000;

    /** How much less each extra pair adds: the 2nd gives (1 - falloff), the 3rd (1 - 2 x falloff) and so on. 0 = no falloff. (was thermal_reaction_chamber.falloff) */
    public static final double THERMAL_FALLOFF = 0.13;

    /** Output lost for each step the balance is off: 0.25 = a quarter less for each unpaired sheep (or lone boost). (was thermal_reaction_chamber.imbalancePenalty) */
    public static final double THERMAL_IMBALANCE_PENALTY = 0.25;

    /** Most FE it pushes into the blocks around it per tick, in total. (was thermal_reaction_chamber.output) */
    public static final int THERMAL_OUTPUT = 40_000;

    /** Size of each pen beside it: 2 = 5x5 (default), 1 = 3x3. A pen sits against its side face and covers the chamber's level and the block above. (was thermal_reaction_chamber.radius) */
    public static final int THERMAL_RADIUS = 2;

    /** mB of water it holds. (was thermal_reaction_chamber.tankCapacity) */
    public static final int THERMAL_TANK_CAPACITY = 16_000;

    /** Capacity card: its energy buffer and the most FE it takes in a tick (4 = four times). (was upgrades.capacityMultiplier) */
    public static final double UPGRADES_CAPACITY_MULTIPLIER = 4.0;

    /** Range card: blocks added to the working area on every side. (was upgrades.rangeBlocks) */
    public static final int UPGRADES_RANGE_BLOCKS = 1;

    /** How much of its effect a second card of the same kind has (0.5 = half; 1 = as much as the first). (was upgrades.secondCardStrength) */
    public static final double UPGRADES_SECOND_CARD_STRENGTH = 0.5;

    /** Yield card: extra of each output a separation gives (its main output and its second one). (was upgrades.yieldBonus) */
    public static final int UPGRADES_YIELD_BONUS = 1;

    /** FE to separate one bale, in pieces of wool's worth: 15 = 15 times the wool's energy cost, more than its 9 wool would take. (was wool_packer.baleEnergy) */
    public static final double WOOL_PACKER_BALE_ENERGY = 15.0;

    /** Time to separate one bale, in pieces of wool's worth: 9 = as long as its 9 wool one at a time. (was wool_packer.baleTime) */
    public static final double WOOL_PACKER_BALE_TIME = 9.0;

    /** FE each Wool Packer stores. (was wool_packer.energyCapacity) */
    public static final int WOOL_PACKER_ENERGY_CAPACITY = 20_000;

    /** Most FE a Wool Packer accepts per tick. (was wool_packer.maxEnergyInput) */
    public static final int WOOL_PACKER_MAX_ENERGY_INPUT = 1_000;

    /** Seconds the beam sets things on fire for. 0 = no fire, only the beam's own damage. (was zero_point_energy_module.beamBurnSeconds) */
    public static final int ZPE_BEAM_BURN_SECONDS = 5;

    /** Fewest blocks of open space needed between the two modules before they link. (was zero_point_energy_module.minGap) */
    public static final int ZPE_MIN_GAP = 1;

    /** Blocks a second the beam carries its Dragon sheep from one module to the other and back. (was zero_point_energy_module.shuttleSpeed) */
    public static final double ZPE_SHUTTLE_SPEED = 3.0;
}
