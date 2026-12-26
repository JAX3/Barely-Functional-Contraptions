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

/**
 * In-world tests, run with {@code ./gradlew runGameTestServer} (a real dedicated-server environment, which also
 * proves no client classes are loaded on the server).
 *
 * <p>This class registers every GameTest in the mod (by name, in the maps below) and holds the helpers they share.
 * The tests themselves are in one file per area: {@link MycelialGameTests}, {@code IntegrationGameTests}, {@link ShearsGameTests}, {@link SeparatorGameTests}, {@link EnergyGameTests},
 * {@link FluidGameTests}, {@link ItemPipeGameTests}, {@link CrateGameTests}, {@link GeneratorGameTests},
 * {@link EchoChamberGameTests}, {@link ImplosionChamberGameTests}, {@link UpgradeGameTests},
 * {@link StatusPanelGameTests}, {@link FarmMachineGameTests}, {@link MachineGameTests}, {@link ThemedSheepGameTests}
 * and {@link SheepGameTests}.
 */
public final class ModGameTests {
    public static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS = DeferredRegister.create(Registries.TEST_FUNCTION, BarelyFunctionalContraptions.MOD_ID);
    static final Identifier STRUCTURE = BarelyFunctionalContraptions.id("test_platform");
    static final Map<String, Consumer<GameTestHelper>> TESTS = new java.util.LinkedHashMap<>();
    static final java.util.Map<String, Consumer<GameTestHelper>> RELOAD_TESTS = new java.util.LinkedHashMap<>();
    static final java.util.Map<String, Consumer<GameTestHelper>> SOLO_TESTS = new java.util.LinkedHashMap<>();
    /**
     * Echo Chamber and Static Generator tests: each in a batch of its own (so no other test's noise reaches an Echo
     * Chamber, and a Static Generator calling sheep can't lure another test's away), on a bigger empty structure.
     */
    static final java.util.Map<String, Consumer<GameTestHelper>> ECHO_TESTS = new java.util.LinkedHashMap<>();
    static final Identifier BIG_STRUCTURE = BarelyFunctionalContraptions.id("tall_empty");
    /**
     * The Mycelial Generator's tests. Only their functions are registered here: their test instances (an empty
     * platform, clear weather, 100 or 400 ticks) are data, in {@code data/barelyfunctionalcontraptions/test_instance/}.
     */
    static final java.util.Map<String, Consumer<GameTestHelper>> MYCELIAL_TESTS = new java.util.LinkedHashMap<>();

    /** The one test that needs more than 400 ticks: a whole bale takes 45 seconds. */
    static final String LONG_BALE_TEST = "separator_separates_a_whole_bale";

    static {
        TESTS.put("definitions_loaded", SheepGameTests::definitionsLoaded);
        TESTS.put("feed_iron_block_infuses_sheep", SheepGameTests::feedIronBlock);
        TESTS.put("unrecognised_item_is_ignored", SheepGameTests::unrecognisedItemIgnored);
        TESTS.put("shearing_infused_sheep_drops_resource_wool", SheepGameTests::shearInfused);
        TESTS.put("shearing_plain_sheep_drops_normal_wool", SheepGameTests::shearPlain);
        TESTS.put("infusion_runs_out_after_uses", SheepGameTests::infusionRunsOut);
        TESTS.put("dispenser_shears_infused_sheep", ShearsGameTests::dispenserShears);
        TESTS.put("infusion_survives_save_and_load", SheepGameTests::infusionPersists);
        TESTS.put("infusion_survives_eating_grass", SheepGameTests::infusionSurvivesEatingGrass);
        TESTS.put("unloaded_infusion_is_kept_but_replaceable", SheepGameTests::unloadedInfusionKept);
        TESTS.put("automatic_shears_shear_sheep_in_front", ShearsGameTests::autoShearsShearsArea);
        TESTS.put("automatic_shears_stop_when_full", ShearsGameTests::autoShearsStopWhenFull);
        TESTS.put("automatic_shears_redstone_modes", ShearsGameTests::autoShearsRedstone);
        TESTS.put("automatic_shears_need_power", ShearsGameTests::autoShearsNeedPower);
        TESTS.put("automatic_shears_hopper_output_only_sheep", ShearsGameTests::autoShearsHopperAndTag);
        TESTS.put("replacing_infusion_is_refused_by_default", SheepGameTests::replaceRefused);
        TESTS.put("separator_produces_raw_iron_and_string", SeparatorGameTests::separatorProcesses);
        TESTS.put("separator_halts_without_energy", SeparatorGameTests::separatorNoEnergy);
        TESTS.put("separator_automation_sides", SeparatorGameTests::separatorAutomationSides);
        TESTS.put("separator_hopper_chain", SeparatorGameTests::separatorHopperChain);
        TESTS.put("separator_never_overfills_output", SeparatorGameTests::separatorOutputFull);
        TESTS.put("separator_state_survives_save_and_load", SeparatorGameTests::separatorPersists);
        TESTS.put("separator_jams_when_the_wool_changes", SeparatorGameTests::separatorJams);
        TESTS.put("automatic_shears_now_and_then_nick_a_sheep", ShearsGameTests::autoShearsNick);
        TESTS.put("chiller_frosts_over_when_left_full", MachineGameTests::chillerFrosts);
        TESTS.put("blaze_furnace_sparks_light_fires", MachineGameTests::blazeFurnaceFires);
        TESTS.put("separating_recipe_handles_plain_wool", SeparatorGameTests::separatingRecipe);
        TESTS.put("config_multipliers_affect_values", SheepGameTests::configMultipliers);
        TESTS.put("custom_definition_with_tag_parses", SheepGameTests::customDefinitionParses);
        TESTS.put("creative_generator_powers_separator", EnergyGameTests::creativeGeneratorPowers);
        TESTS.put("generator_creates_valid_definitions", SheepGameTests::generatorCreatesDefinitions);
        TESTS.put("generator_dedupe_removes_duplicate_wool", SheepGameTests::generatorDedupe);
        TESTS.put("generator_pick_and_choose", SheepGameTests::generatorPickAndChoose);
        TESTS.put("separator_output_rolls_two_to_four", SeparatorGameTests::outputRange);
        TESTS.put("generator_filter_limits_tabs_and_stacking", SheepGameTests::generatorFilter);
        TESTS.put("fluid_reservoir_fills_over_infinite_source", FluidGameTests::reservoirFills);
        TESTS.put("fluid_reservoir_needs_infinite_source", FluidGameTests::reservoirNeedsInfiniteSource);
        TESTS.put("fluid_reservoir_buckets_and_pipes", FluidGameTests::reservoirBucketsAndPipes);
        TESTS.put("fluid_reservoir_config_rate_and_size", FluidGameTests::reservoirConfig);
        TESTS.put("infused_sheep_grow_resource_blocks", SheepGameTests::growthBlocks);
        TESTS.put("energy_cube_single", EnergyGameTests::cubeSingle);
        TESTS.put("energy_cube_group_scales", EnergyGameTests::cubeGroupScales);
        TESTS.put("energy_cube_break_splits_group", EnergyGameTests::cubeBreakSplits);
        TESTS.put("energy_cube_pushes_into_machines", EnergyGameTests::cubePushes);
        TESTS.put("energy_cube_max_group_size", EnergyGameTests::cubeMaxGroup);
        TESTS.put("energy_cube_window_shows_charge", EnergyGameTests::cubeWindow);
        TESTS.put("energy_cube_gui_values", EnergyGameTests::cubeGui);
        TESTS.put("energy_cube_stack_fills_bottom_up", EnergyGameTests::cubeStack);
        TESTS.put("creative_tabs_split_wool", SheepGameTests::creativeTabs);
        TESTS.put("resource_spawn_eggs_spawn_infused_sheep", SheepGameTests::spawnEggs);
        TESTS.put("killing_infused_sheep_drops_more_than_shearing", SheepGameTests::killInfused);
        TESTS.put("machines_are_built_from_functional_machine_block", MachineGameTests::machineBlockRecipes);
        TESTS.put("all_blocks_use_iron_block_sounds", MachineGameTests::ironSounds);
        TESTS.put("zero_point_modules_generate_across_a_gap", GeneratorGameTests::zeroPointModules);
        TESTS.put("zero_point_beam_burns_what_touches_it", GeneratorGameTests::zeroPointBeamBurns);
        TESTS.put("zero_point_modules_link_sideways", GeneratorGameTests::zeroPointSideways);
        TESTS.put("zero_point_beam_shuttles_a_dragon_sheep", GeneratorGameTests::zeroPointDragons);
        TESTS.put("bred_lambs_keep_the_infusion", SheepGameTests::breedingKeepsInfusion);
        TESTS.put("fluid_tank_single", FluidGameTests::tankSingle);
        TESTS.put("fluid_tank_group_fills_bottom_up", FluidGameTests::tankGroup);
        TESTS.put("fluid_tank_different_fluids_stay_apart", FluidGameTests::tankFluidsApart);
        TESTS.put("fluid_tank_keeps_its_share_when_broken", FluidGameTests::tankBreak);
        TESTS.put("cube_and_tank_keep_contents_through_a_player", EnergyGameTests::keepContentsThroughPlayer);
        TESTS.put("fluid_tank_buckets", FluidGameTests::tankBuckets);
        TESTS.put("breeding_inheritance_rules", SheepGameTests::breedingRules);
        TESTS.put("sheep_stats_are_bred", SheepGameTests::sheepStatsBred);
        TESTS.put("sheep_stats_yield_endurance_growth", SheepGameTests::sheepStatsEffects);
        TESTS.put("infusion_altar_infuses_a_wither_sheep", MachineGameTests::altarWither);
        TESTS.put("infusion_altar_waits_for_what_it_needs", MachineGameTests::altarWaits);
        TESTS.put("infusion_altar_ritual_fizzles", MachineGameTests::altarFizzles);
        TESTS.put("old_config_files_carry_over", SheepGameTests::configMigration);
        TESTS.put("upgrade_cards_change_time_and_power", UpgradeGameTests::upgradeNumbers);
        TESTS.put("speed_upgrade_separates_sooner_for_more_power", UpgradeGameTests::speedUpgradeSeparator);
        TESTS.put("efficiency_upgrade_packs_for_less_power", UpgradeGameTests::efficiencyUpgradePacker);
        TESTS.put("upgrade_slots_in_the_window", UpgradeGameTests::upgradeWindow);
        TESTS.put("machine_keeps_its_upgrades_when_broken", UpgradeGameTests::upgradesKept);
        TESTS.put("capacity_upgrade_holds_and_takes_in_more", UpgradeGameTests::capacityUpgrade);
        TESTS.put("range_upgrade_grows_working_areas", UpgradeGameTests::rangeUpgrade);
        TESTS.put("yield_upgrade_adds_to_each_output", UpgradeGameTests::yieldUpgrade);
        TESTS.put("muffler_upgrade_silences_and_syncs", UpgradeGameTests::mufflerUpgrade);
        TESTS.put("machine_frame_saves_like_before_and_offers_its_modules", MachineGameTests::machineFrame);
        TESTS.put("generators_on_the_machine_frame_save_like_before", MachineGameTests::generatorFrames);
        TESTS.put("infusion_altar_pulses_when_ready", MachineGameTests::altarPulse);
        TESTS.put("list_command_lists_every_sheep", SheepGameTests::listCommand);
        TESTS.put("snow_sheep_leaves_snow", ThemedSheepGameTests::snowSheep);
        TESTS.put("chiller_freezes_water_with_snow_sheep", MachineGameTests::chiller);
        TESTS.put("wrench_dismantles_machines_into_the_inventory", MachineGameTests::wrenchDismantles);
        TESTS.put("hume_field_generator_is_two_by_two", GeneratorGameTests::humeField);
        TESTS.put("hume_field_generator_makes_random_power_with_no_buffer", GeneratorGameTests::humeFieldPower);
        TESTS.put("hume_field_generator_window_recipe_and_drop", GeneratorGameTests::humeFieldWindowRecipeDrop);
        TESTS.put("hume_field_generator_pulses_on_its_own", GeneratorGameTests::humeFieldPulse);
        TESTS.put("status_panel_shows_the_hume_field_generator", GeneratorGameTests::humeFieldOnPanel);
        TESTS.put("hume_field_generator_is_tuned_by_sculk_sheep", GeneratorGameTests::humeFieldSculk);
        TESTS.put("echo_chamber_is_three_by_three", EchoChamberGameTests::echoChamber);
        ECHO_TESTS.put("echo_chamber_counts_its_warden_sheep", EchoChamberGameTests::echoCountsHerd);
        ECHO_TESTS.put("implosion_chamber_cracks_cobble_to_gravel_to_sand", ImplosionChamberGameTests::implosionCracks);
        ECHO_TESTS.put("implosion_chamber_can_stop_at_gravel", ImplosionChamberGameTests::implosionGravel);
        ECHO_TESTS.put("implosion_chamber_spills_on_the_floor", ImplosionChamberGameTests::implosionSpills);
        ECHO_TESTS.put("implosion_chamber_hopper_under_it_stops_spills", ImplosionChamberGameTests::implosionHopperStopsSpills);
        ECHO_TESTS.put("implosion_chamber_needs_sheep_power_and_stone", ImplosionChamberGameTests::implosionNeeds);
        ECHO_TESTS.put("implosion_chamber_on_the_status_panel", ImplosionChamberGameTests::implosionReport);
        ECHO_TESTS.put("implosion_chamber_takes_speed_range_and_muffler_cards", ImplosionChamberGameTests::implosionCards);
        TESTS.put("grass_seeder_range_card_and_trawler_speed_card", UpgradeGameTests::seederAndTrawlerCards);
        TESTS.put("every_card_machine_keeps_its_cards_when_broken", UpgradeGameTests::everyCardMachineKeepsItsCards);
        TESTS.put("io_panel_on_every_processing_machine", IoPanelGameTests::everyProcessingMachineHasThePanel);
        TESTS.put("io_panel_modes_limit_hoppers_and_pipes", IoPanelGameTests::modesLimitHoppersAndPipes);
        TESTS.put("io_panel_buttons_and_kept_on_item", IoPanelGameTests::panelButtonsAndKeptOnItem);
        TESTS.put("io_panel_separator_starts_from_config_and_pushes_to_outputs", IoPanelGameTests::separatorStartsFromConfigAndPushesToOutputs);
        TESTS.put("io_panel_on_the_generators_that_hold_items", IoPanelGameTests::generatorsHaveThePanel);
        TESTS.put("io_panel_mycelial_generator_modes", IoPanelGameTests::mycelialGeneratorModes);
        ECHO_TESTS.put("explosive_sheep_regrow_their_wool_quickly", ThemedSheepGameTests::explosiveRegrows);
        ECHO_TESTS.put("energy_sheep_drains_cubes_and_charges_machines", ThemedSheepGameTests::energySheepCharges);
        ECHO_TESTS.put("energy_sheep_does_nothing_sheared", ThemedSheepGameTests::energySheepSheared);
        ECHO_TESTS.put("energy_sheep_glows_with_its_charge", ThemedSheepGameTests::energySheepGlows);
        ECHO_TESTS.put("energy_sheep_pauses_with_the_wrench", ThemedSheepGameTests::energySheepPauses);
        ECHO_TESTS.put("magnet_sheep_pulls_in_loose_items", ThemedSheepGameTests::magnetSheepPulls);
        ECHO_TESTS.put("wool_sack_keeps_a_magnet_sheeps_fleece", WoolSackGameTests::keepsMagnetFleece);
        ECHO_TESTS.put("magnet_sheep_shearing_empties_its_fleece", ThemedSheepGameTests::magnetSheepSheared);
        ECHO_TESTS.put("magnet_sheep_flips_when_full", ThemedSheepGameTests::magnetSheepFlips);
        ECHO_TESTS.put("magnet_sheep_drops_its_fleece_when_it_dies", ThemedSheepGameTests::magnetSheepDies);
        ECHO_TESTS.put("vacuum_sheep_load_as_magnet_sheep", ThemedSheepGameTests::vacuumLoadsAsMagnet);
        ECHO_TESTS.put("glitch_sheep_blinks_out_and_back", GlitchSheepGameTests::blinksOutAndBack);
        ECHO_TESTS.put("glitch_sheep_comes_back_only_on_safe_ground", GlitchSheepGameTests::comesBackOnlyOnSafeGround);
        ECHO_TESTS.put("glitch_sheep_settles_on_nearby_resource_sheep", GlitchSheepGameTests::settlesOnNearbyResourceSheep);
        ECHO_TESTS.put("glitch_sheep_held_by_a_herd_counter", GlitchSheepGameTests::herdCounterObservesIt);
        ECHO_TESTS.put("glitch_sheep_saved_while_gone", GlitchSheepGameTests::savedWhileGone);
        ECHO_TESTS.put("glitch_sheep_ender_pearl_farm", GlitchSheepGameTests::enderPearlFarm);
        ECHO_TESTS.put("glitch_sheep_copies_a_rare_fleece", GlitchSheepGameTests::copiesARareFleece);
        ECHO_TESTS.put("glitch_sheep_not_infused_any_more_comes_back", GlitchSheepGameTests::notGlitchAnyMore);
        ECHO_TESTS.put("wood_sheep_spawn_in_forests", ThemedSheepGameTests::woodSheepInForests);
        ECHO_TESTS.put("stone_sheep_spawn_in_caves", ThemedSheepGameTests::stoneSheepInCaves);
        ECHO_TESTS.put("echo_chamber_power_follows_the_noise", EchoChamberGameTests::echoPower);
        ECHO_TESTS.put("echo_chamber_hears_vibrations_but_not_through_wool", EchoChamberGameTests::echoHearing);
        ECHO_TESTS.put("echo_chamber_pushes_power_out_of_its_port", EchoChamberGameTests::echoPort);
        ECHO_TESTS.put("echo_chamber_falls_asleep_in_silence", EchoChamberGameTests::echoSleep);
        ECHO_TESTS.put("echo_chamber_shrieks_when_too_loud", EchoChamberGameTests::echoShriek);
        TESTS.put("echo_chamber_recipe_and_drop", EchoChamberGameTests::echoRecipeAndDrop);
        TESTS.put("copper_wool_replaces_copper_ingots", SheepGameTests::copperWoolRecipes);
        TESTS.put("explosive_sheep_pops_its_fleece_off", ThemedSheepGameTests::explosiveSheepPops);
        TESTS.put("explosive_sheep_lit_by_fire_not_when_sheared", ThemedSheepGameTests::explosiveSheepFire);
        ECHO_TESTS.put("static_generator_counts_sheep_at_its_combs", GeneratorGameTests::staticCountsSheep);
        ECHO_TESTS.put("static_generator_combs_oxidise_and_wax", GeneratorGameTests::staticCombs);
        ECHO_TESTS.put("static_generator_arcs_into_its_buffer", GeneratorGameTests::staticArcs);
        ECHO_TESTS.put("static_generator_shocks_knock_back_but_spare_its_sheep", GeneratorGameTests::staticShocks);
        ECHO_TESTS.put("grass_seeder_regrasses_eaten_dirt_with_bone_meal", FarmMachineGameTests::seederBoneMeal);
        ECHO_TESTS.put("grass_seeder_runs_on_power_and_water_first", FarmMachineGameTests::seederPower);
        ECHO_TESTS.put("grass_seeder_grows_short_grass_then_rests", FarmMachineGameTests::seederShortGrass);
        ECHO_TESTS.put("grass_seeder_gets_sheared_sheep_grazing", FarmMachineGameTests::seederGrazing);
        ECHO_TESTS.put("grass_seeder_overgrows_unless_trimmed", FarmMachineGameTests::seederOvergrowth);
        ECHO_TESTS.put("grass_seeder_map_covers_big_areas", FarmMachineGameTests::seederBigMap);
        ECHO_TESTS.put("automatic_shears_cant_see_sheep_in_tall_grass", ShearsGameTests::shearsTallGrass);
        ECHO_TESTS.put("herd_counter_counts_its_pen", FarmMachineGameTests::herdCounterCounts);
        ECHO_TESTS.put("herd_counter_full_mode_waits_for_its_target", FarmMachineGameTests::herdCounterFull);
        ECHO_TESTS.put("herd_counter_double_counts_dashing_sheep_unless_steady", FarmMachineGameTests::herdCounterSteady);
        ECHO_TESTS.put("status_panel_shows_its_linked_machines", StatusPanelGameTests::statusPanel);
        ECHO_TESTS.put("status_panels_join_into_one_screen_up_to_3x3", StatusPanelGameTests::statusPanelJoin);
        ECHO_TESTS.put("status_panel_window_names_orders_and_alerts", StatusPanelGameTests::statusPanelWindow);
        ECHO_TESTS.put("status_panel_links_big_machines_from_any_of_their_blocks", StatusPanelGameTests::statusPanelBigMachines);
        ECHO_TESTS.put("crate_holds_one_kind_of_item_and_locks_to_it", CrateGameTests::crateStores);
        ECHO_TESTS.put("crate_bales_make_it_bigger_and_crates_stay_out", CrateGameTests::crateBales);
        ECHO_TESTS.put("crate_lining_matches_its_item_unless_dyed", CrateGameTests::crateLining);
        ECHO_TESTS.put("crate_fills_from_hoppers_and_pipes_and_reads_on_a_comparator", CrateGameTests::crateAutomation);
        ECHO_TESTS.put("crate_bulges_then_bursts_unless_strapped", CrateGameTests::crateBursts);
        ECHO_TESTS.put("crate_a_hopper_pushing_at_a_full_crate_strains_it", CrateGameTests::crateHopperStrains);
        ECHO_TESTS.put("blue_steel_replaces_iron_in_every_recipe", SheepGameTests::blueSteel);
        ECHO_TESTS.put("tide_sheep_breathe_underwater", ThemedSheepGameTests::tideBreathes);
        ECHO_TESTS.put("fleece_trawler_needs_water_and_tide_sheep", FarmMachineGameTests::trawlerNeeds);
        ECHO_TESTS.put("fleece_trawler_hauls_fish_and_lured_resources", FarmMachineGameTests::trawlerLures);
        ECHO_TESTS.put("fleece_trawler_range_and_yield_cards", FarmMachineGameTests::trawlerRangeAndYield);
        ECHO_TESTS.put("fleece_trawler_tangles_until_cut_free", FarmMachineGameTests::trawlerTangles);
        ECHO_TESTS.put("fleece_trawler_hauls_on_its_own_with_four_sheep", FarmMachineGameTests::trawlerRuns);
        ECHO_TESTS.put("tidal_basin_tide_moon_and_pool_maths", TidalBasinGameTests::maths);
        ECHO_TESTS.put("tidal_basin_needs_water_and_tide_sheep", TidalBasinGameTests::needs);
        ECHO_TESTS.put("tidal_basin_follows_the_tide_and_the_moon", TidalBasinGameTests::tides);
        ECHO_TESTS.put("tidal_basin_overflows_when_full_at_high_tide", TidalBasinGameTests::overflows);
        ECHO_TESTS.put("tidal_basin_and_tide_core_recipes", TidalBasinGameTests::recipes);
        ECHO_TESTS.put("crate_controller_takes_in_the_crates_touching_it", CrateGameTests::controllerJoins);
        ECHO_TESTS.put("crate_controller_puts_items_where_they_belong", CrateGameTests::controllerRoutes);
        ECHO_TESTS.put("crate_controller_links_far_crates_with_their_neighbours", CrateGameTests::controllerLinks);
        ECHO_TESTS.put("crate_controller_leaves_another_controllers_crates", CrateGameTests::controllerTaken);
        ECHO_TESTS.put("crate_controller_window_lists_and_locks_crates", CrateGameTests::controllerWindow);
        ECHO_TESTS.put("crate_controller_strains_a_full_crate_and_reports_it", CrateGameTests::controllerFull);
        ECHO_TESTS.put("crate_controller_fills_from_a_hopper", CrateGameTests::controllerHopper);
        ECHO_TESTS.put("crate_controller_crates_go_free_when_it_goes", CrateGameTests::controllerGone);
        ECHO_TESTS.put("crate_keeps_its_items_lining_and_strap_when_broken", CrateGameTests::crateKeeps);
        TESTS.put("sheep_treadmill_is_two_blocks_long", GeneratorGameTests::sheepTreadmill);
        TESTS.put("sheep_treadmill_makes_power_from_a_walking_sheep", GeneratorGameTests::sheepTreadmillPower);
        TESTS.put("sheep_treadmill_calls_a_sheep_over", GeneratorGameTests::sheepTreadmillAttracts);
        TESTS.put("separator_takes_power_fast_enough_for_a_wither_bale", SeparatorGameTests::separatorFeedsCostlyBales);
        TESTS.put("thermal_reaction_chamber_makes_power_from_pairs", GeneratorGameTests::thermalPower);
        TESTS.put("thermal_reaction_chamber_runs_dry_and_vents_steam", GeneratorGameTests::thermalDry);
        TESTS.put("thermal_reaction_chamber_spent_fleece_stops_counting", GeneratorGameTests::thermalFatigue);
        TESTS.put("thermal_reaction_chamber_keeps_its_balance_when_full", GeneratorGameTests::thermalFull);
        TESTS.put("chiller_calls_a_stray_snow_sheep_back", MachineGameTests::chillerAttracts);
        TESTS.put("sheep_attractor_turns_attraction_on", MachineGameTests::sheepAttractor);
        TESTS.put("sheep_attractor_clicks_onto_a_machine", MachineGameTests::sheepAttractorClick);
        TESTS.put("sheep_attractor_needs_magnet_wool", MachineGameTests::sheepAttractorRecipe);
        TESTS.put("wrench_has_its_common_tags", MachineGameTests::wrenchTags);
        TESTS.put("wool_sack_bags_and_releases_a_sheep", WoolSackGameTests::bagsAndReleases);
        TESTS.put("wool_sack_no_room_and_only_sheep", WoolSackGameTests::noRoomAndOnlySheep);
        TESTS.put("wool_sack_splits_when_carried_too_long", WoolSackGameTests::splitsWhenCarriedTooLong);
        TESTS.put("wool_sack_saved_with_the_item", WoolSackGameTests::savedWithTheItem);
        TESTS.put("thermal_reaction_chamber_calls_a_stray_back_to_even_its_herds", GeneratorGameTests::thermalAttracts);
        SOLO_TESTS.put("thermal_reaction_chamber_melts_down_when_hot", GeneratorGameTests::thermalMeltdown);
        SOLO_TESTS.put("thermal_reaction_chamber_freezes_solid_when_cold", GeneratorGameTests::thermalFreeze);
        TESTS.put("energy_cable_connects_to_cables_and_machines", EnergyGameTests::cableConnects);
        TESTS.put("energy_cable_carries_generator_power", EnergyGameTests::cableCarriesPower);
        TESTS.put("energy_cable_cube_powers_machines_not_cubes", EnergyGameTests::cableCubeToMachine);
        TESTS.put("energy_cable_respects_transfer_rate", EnergyGameTests::cableRate);
        TESTS.put("energy_cable_break_splits_network", EnergyGameTests::cableBreakSplits);
        TESTS.put("energy_cable_carries_zero_point_power", EnergyGameTests::cableZeroPoint);
        TESTS.put("item_pipe_connects_to_pipes_and_inventories", ItemPipeGameTests::itemPipeConnects);
        TESTS.put("item_pipe_shears_to_separator_to_chest", ItemPipeGameTests::itemPipeChain);
        TESTS.put("item_pipe_hopper_pushes_but_chests_are_not_drained", ItemPipeGameTests::itemPipePushAndChests);
        TESTS.put("item_pipe_respects_transfer_rate", ItemPipeGameTests::itemPipeRate);
        TESTS.put("item_pipe_pull_side_drains_a_chest_through_a_filter", ItemPipeGameTests::itemPipePullFilter);
        TESTS.put("item_pipe_on_a_separators_top_empties_it_into_a_crate_controller", ItemPipeGameTests::separatorTopToController);
        TESTS.put("item_pipe_side_modes_and_destination_filters", ItemPipeGameTests::itemPipeSideModes);
        TESTS.put("wrench_sets_pipe_modes_and_filters", ItemPipeGameTests::wrenchConfiguresPipes);
        TESTS.put("themed_sheep_have_their_features", ThemedSheepGameTests::themedSheep);
        TESTS.put("glowing_sheep_lights_the_block_it_stands_in", ThemedSheepGameTests::glowingSheepLight);
        TESTS.put("ghast_sheep_screams_like_a_ghast", ThemedSheepGameTests::ghastSheepSounds);
        TESTS.put("ghast_sheep_is_twice_the_size", ThemedSheepGameTests::ghastSheepScale);
        TESTS.put("themed_sheep_advancements", ThemedSheepGameTests::themedAdvancements);
        TESTS.put("energy_meter_measures_what_passes_through", EnergyGameTests::energyMeter);
        TESTS.put("energy_meter_faces_the_right_way_when_placed", EnergyGameTests::energyMeterPlacement);
        TESTS.put("glow_panel_runs_on_glow_ink_sheep", GeneratorGameTests::glowPanel);
        TESTS.put("glow_panel_gathers_dust_a_brush_cleans", GeneratorGameTests::glowPanelDust);
        TESTS.put("recipe_support_wool_ingredient_and_fuel_data_map", SheepGameTests::recipeSupport);
        TESTS.put("melon_slice_gives_a_sheep_the_skin", ThemedSheepGameTests::melonSliceSkin);
        TESTS.put("blaze_furnace_heats_from_blaze_sheep", MachineGameTests::blazeFurnaceHeat);
        TESTS.put("blaze_furnace_blaze_rod_boost", MachineGameTests::blazeFurnaceBoost);
        TESTS.put("blaze_furnace_heat_sources_are_data", MachineGameTests::blazeFurnaceData);
        TESTS.put("machines_show_their_working_area", MachineGameTests::machineAreaToggle);
        TESTS.put("wool_packer_presses_nine_wool_into_a_bale", MachineGameTests::woolPackerPresses);
        TESTS.put("wool_packer_packs_loose_bales", MachineGameTests::woolPackerLoose);
        TESTS.put("wool_packer_pauses_and_works_with_hoppers", MachineGameTests::woolPackerPausesAndHoppers);
        TESTS.put("wool_bale_separates_for_more", SeparatorGameTests::woolBaleSeparationNumbers);
        TESTS.put("wool_bale_block_keeps_its_wool", SheepGameTests::woolBaleBlock);
        TESTS.put("wool_bale_unpacks_into_nine_wool", SheepGameTests::woolBaleUnpacks);
        TESTS.put(LONG_BALE_TEST, SeparatorGameTests::separatorSeparatesBale);
        RELOAD_TESTS.put("generated_resource_keeps_infusion", SheepGameTests::generatedResourceKeepsInfusion);
        MYCELIAL_TESTS.put("single_generator_produces_energy", MycelialGameTests::singleGeneratorProducesEnergy);
        MYCELIAL_TESTS.put("touching_generators_stand_alone", MycelialGameTests::touchingGeneratorsStandAlone);
        MYCELIAL_TESTS.put("generator_without_water_stops", MycelialGameTests::generatorWithoutWaterStops);
        MYCELIAL_TESTS.put("mycelium_converts_dirt", MycelialGameTests::myceliumConvertsDirt);
        MYCELIAL_TESTS.put("converted_block_sprouts_huge_mushroom", MycelialGameTests::convertedBlockSproutsHugeMushroom);
        MYCELIAL_TESTS.put("state_survives_save_and_load", MycelialGameTests::stateSurvivesSaveAndLoad);
        TESTS.forEach((name, fn) -> FUNCTIONS.register(name, () -> fn));
        RELOAD_TESTS.forEach((name, fn) -> FUNCTIONS.register(name, () -> fn));
        SOLO_TESTS.forEach((name, fn) -> FUNCTIONS.register(name, () -> fn));
        ECHO_TESTS.forEach((name, fn) -> FUNCTIONS.register(name, () -> fn));
        MYCELIAL_TESTS.forEach((name, fn) -> FUNCTIONS.register(name, () -> fn));
        com.jax3.barelyfunctionalcontraptions.gametest.IntegrationGameTests.TESTS.forEach((name, fn) -> FUNCTIONS.register(name, () -> fn));
    }

    private ModGameTests() {}

    public static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(BarelyFunctionalContraptions.id("sheep_default"), new TestEnvironmentDefinition.AllOf());
        for (String name : TESTS.keySet()) {
            ResourceKey<Consumer<GameTestHelper>> fn = ResourceKey.create(Registries.TEST_FUNCTION, BarelyFunctionalContraptions.id(name));
            int maxTicks = name.equals(LONG_BALE_TEST) ? 1200 : 400; // a whole bale takes 45 seconds
            event.registerTest(BarelyFunctionalContraptions.id(name), new FunctionGameTestInstance(fn, new TestData<>(env, STRUCTURE, maxTicks, 0, true)));
        }
        // Tests that run /bfc generate (which reloads data packs) get their own batch, so the reload
        // never happens in the middle of the other tests.
        Holder<TestEnvironmentDefinition<?>> reloadEnv = event.registerEnvironment(BarelyFunctionalContraptions.id("sheep_reload"), new TestEnvironmentDefinition.AllOf());
        for (String name : RELOAD_TESTS.keySet()) {
            ResourceKey<Consumer<GameTestHelper>> fn = ResourceKey.create(Registries.TEST_FUNCTION, BarelyFunctionalContraptions.id(name));
            event.registerTest(BarelyFunctionalContraptions.id(name), new FunctionGameTestInstance(fn, new TestData<>(reloadEnv, STRUCTURE, 1200, 0, true)));
        }
        // Long tests that explode or freeze the blocks around them each get a batch of their own, away from the others.
        for (String name : SOLO_TESTS.keySet()) {
            Holder<TestEnvironmentDefinition<?>> soloEnv = event.registerEnvironment(BarelyFunctionalContraptions.id("solo_" + name), new TestEnvironmentDefinition.AllOf());
            ResourceKey<Consumer<GameTestHelper>> fn = ResourceKey.create(Registries.TEST_FUNCTION, BarelyFunctionalContraptions.id(name));
            event.registerTest(BarelyFunctionalContraptions.id(name), new FunctionGameTestInstance(fn, new TestData<>(soloEnv, STRUCTURE, 1200, 0, true)));
        }
        for (String name : ECHO_TESTS.keySet()) {
            Holder<TestEnvironmentDefinition<?>> echoEnv = event.registerEnvironment(BarelyFunctionalContraptions.id("solo_" + name), new TestEnvironmentDefinition.AllOf());
            ResourceKey<Consumer<GameTestHelper>> fn = ResourceKey.create(Registries.TEST_FUNCTION, BarelyFunctionalContraptions.id(name));
            event.registerTest(BarelyFunctionalContraptions.id(name), new FunctionGameTestInstance(fn, new TestData<>(echoEnv, BIG_STRUCTURE, 400, 0, true)));
        }
        // Where the sheep machines and the Mycelial Generator meet (IntegrationGameTests).
        Holder<TestEnvironmentDefinition<?>> integrationEnv = event.registerEnvironment(BarelyFunctionalContraptions.id("integration"), new TestEnvironmentDefinition.AllOf());
        for (String name : com.jax3.barelyfunctionalcontraptions.gametest.IntegrationGameTests.TESTS.keySet()) {
            ResourceKey<Consumer<GameTestHelper>> fn = ResourceKey.create(Registries.TEST_FUNCTION, BarelyFunctionalContraptions.id(name));
            event.registerTest(BarelyFunctionalContraptions.id(name), new FunctionGameTestInstance(fn, new TestData<>(integrationEnv, STRUCTURE, 600, 0, true)));
        }
    }

    // ------------------------------------------------------------------ energy cables

    /** Places a cable the way a player would: every side worked out from what is around it. */
    static com.jax3.barelyfunctionalcontraptions.blockentity.EnergyCableBlockEntity cable(GameTestHelper h, BlockPos pos) {
        var block = ModBlocks.ENERGY_CABLE.get();
        h.setBlock(pos, block.withConnections(block.defaultBlockState(), h.getLevel(), h.absolutePos(pos)));
        return h.getBlockEntity(pos, com.jax3.barelyfunctionalcontraptions.blockentity.EnergyCableBlockEntity.class);
    }

    static com.jax3.barelyfunctionalcontraptions.block.CableConnection side(GameTestHelper h, BlockPos pos, net.minecraft.core.Direction dir) {
        return h.getBlockState(pos).getValue(com.jax3.barelyfunctionalcontraptions.block.EnergyCableBlock.SIDES.get(dir));
    }

    // ------------------------------------------------------------------ item pipes

    static com.jax3.barelyfunctionalcontraptions.blockentity.ItemPipeBlockEntity itemPipe(GameTestHelper h, BlockPos pos) {
        var block = ModBlocks.ITEM_PIPE.get();
        h.setBlock(pos, block.withConnections(block.defaultBlockState(), h.getLevel(), h.absolutePos(pos)));
        return h.getBlockEntity(pos, com.jax3.barelyfunctionalcontraptions.blockentity.ItemPipeBlockEntity.class);
    }

    static int countIn(net.minecraft.world.Container container, net.minecraft.world.item.Item item) {
        int n = 0;
        for (int i = 0; i < container.getContainerSize(); i++) if (container.getItem(i).is(item)) n += container.getItem(i).getCount();
        return n;
    }

    static net.minecraft.world.Container chest(GameTestHelper h, BlockPos pos) {
        h.setBlock(pos, Blocks.CHEST);
        return (net.minecraft.world.Container) h.getBlockEntity(pos, BlockEntity.class);
    }

    static com.jax3.barelyfunctionalcontraptions.blockentity.AutomaticShearsBlockEntity shearsAt(GameTestHelper h, BlockPos pos, Direction facing) {
        h.setBlock(pos, ModBlocks.AUTOMATIC_SHEARS.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.AutomaticShearsBlock.FACING, facing));
        return h.getBlockEntity(pos, com.jax3.barelyfunctionalcontraptions.blockentity.AutomaticShearsBlockEntity.class);
    }

    /** Sets one side of a pipe and updates its block state, as a right-click on it would. */
    static void setPipeSide(GameTestHelper h, BlockPos pos, Direction dir, com.jax3.barelyfunctionalcontraptions.blockentity.PipeSide side) {
        var pipe = h.getBlockEntity(pos, com.jax3.barelyfunctionalcontraptions.blockentity.PipeBlockEntity.class);
        pipe.setSide(dir, side);
        var block = (com.jax3.barelyfunctionalcontraptions.block.ConduitBlock) h.getBlockState(pos).getBlock();
        h.getLevel().setBlock(h.absolutePos(pos), block.withConnections(h.getBlockState(pos), h.getLevel(), h.absolutePos(pos)), 3);
    }

    static com.jax3.barelyfunctionalcontraptions.blockentity.PipeSide side(com.jax3.barelyfunctionalcontraptions.blockentity.PipeSide.Mode mode, Identifier... filter) {
        return new com.jax3.barelyfunctionalcontraptions.blockentity.PipeSide(mode, List.of(filter));
    }

    // ------------------------------------------------------------------ Magnet sheep

    static final Identifier MAGNET = BarelyFunctionalContraptions.id("magnet");

    static net.minecraft.world.entity.item.ItemEntity looseItem(GameTestHelper h, net.minecraft.world.phys.Vec3 rel, ItemStack stack, int pickupDelay) {
        var at = h.absoluteVec(rel);
        var item = new net.minecraft.world.entity.item.ItemEntity(h.getLevel(), at.x, at.y, at.z, stack);
        item.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        item.setPickUpDelay(pickupDelay);
        h.getLevel().addFreshEntity(item);
        return item;
    }

    static int loose(GameTestHelper h, Sheep sheep, net.minecraft.world.item.Item item) {
        return h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, sheep.getBoundingBox().inflate(6), e -> e.getItem().is(item))
                .stream().mapToInt(e -> e.getItem().getCount()).sum();
    }

    /** Runs {@code then} as soon as {@code done} holds, checking every tick; fails with {@code why} after {@code ticks}. */
    static void waitFor(GameTestHelper h, int ticks, java.util.function.BooleanSupplier done, java.util.function.Supplier<String> why, Runnable then) {
        if (done.getAsBoolean()) {
            then.run();
        } else if (ticks <= 0) {
            h.fail(why.get());
        } else {
            h.runAfterDelay(1, () -> waitFor(h, ticks - 1, done, why, then));
        }
    }

    // ------------------------------------------------------------------ breeding

    static Sheep sheepAt(GameTestHelper h, BlockPos pos, @org.jspecify.annotations.Nullable Identifier infusion) {
        Sheep sheep = h.spawn(Vanilla.SHEEP, pos);
        sheep.setNoAi(true);
        if (infusion != null) {
            int uses = SheepResourceRegistry.server().byId(infusion).orElseThrow().effectiveInfusionUses();
            SheepInfusionEvents.setInfusion(sheep, SheepInfusion.NONE.withResource(infusion, uses).afterShearing(0, 0));
        }
        return sheep;
    }

    /** Breeds two sheep the vanilla way and returns the lamb. */
    static Sheep breed(GameTestHelper h, Sheep a, Sheep b) {
        var before = new java.util.HashSet<>(h.getLevel().getEntitiesOfClass(Sheep.class, a.getBoundingBox().inflate(4), Sheep::isBaby));
        a.spawnChildFromBreeding(h.getLevel(), b);
        return h.getLevel().getEntitiesOfClass(Sheep.class, a.getBoundingBox().inflate(4), Sheep::isBaby).stream()
                .filter(lamb -> !before.contains(lamb)).findFirst().orElseThrow(() -> new AssertionError("no lamb was born"));
    }

    // ------------------------------------------------------------------ sheep stats

    /** Runs {@code body} with the stat chances set, putting them back after. */
    static void withStatChances(double up, double down, Runnable body) {
        double oldUp = ModConfigs.SERVER.statsIncreaseChance.get(), oldDown = ModConfigs.SERVER.statsDecreaseChance.get();
        try {
            ModConfigs.SERVER.statsIncreaseChance.set(up);
            ModConfigs.SERVER.statsDecreaseChance.set(down);
            body.run();
        } finally {
            ModConfigs.SERVER.statsIncreaseChance.set(oldUp);
            ModConfigs.SERVER.statsDecreaseChance.set(oldDown);
        }
    }

    // ------------------------------------------------------------------ Infusion Altar

    static com.jax3.barelyfunctionalcontraptions.blockentity.InfusionAltarBlockEntity altar(GameTestHelper h, BlockPos pos, boolean powered, ItemStack... items) {
        h.setBlock(pos, ModBlocks.INFUSION_ALTAR.get());
        var be = h.getBlockEntity(pos, com.jax3.barelyfunctionalcontraptions.blockentity.InfusionAltarBlockEntity.class);
        for (int i = 0; i < items.length; i++) be.setItem(i, items[i]);
        if (powered) {
            var energy = (net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler) be.getEnergyHandler();
            energy.set(energy.getCapacityAsInt());
        }
        return be;
    }

    static com.jax3.barelyfunctionalcontraptions.blockentity.HumeFieldGeneratorBlockEntity humeFieldAt(GameTestHelper h, BlockPos origin) {
        var block = ModBlocks.HUME_FIELD_GENERATOR.get();
        for (int p = 0; p < 4; p++) {
            for (int l = 0; l < 3; l++) {
                h.setBlock(origin.offset(p & 1, l, p >> 1), block.defaultBlockState()
                        .setValue(com.jax3.barelyfunctionalcontraptions.block.HumeFieldGeneratorBlock.PART, p)
                        .setValue(com.jax3.barelyfunctionalcontraptions.block.HumeFieldGeneratorBlock.LAYER, l));
            }
        }
        return h.getBlockEntity(origin, com.jax3.barelyfunctionalcontraptions.blockentity.HumeFieldGeneratorBlockEntity.class);
    }

    // ------------------------------------------------------------------ Echo Chamber

    /**
     * Builds an Echo Chamber facing north in the middle of the big empty structure, on a stone floor, and returns its
     * block entity. (Test structures can be turned, so this works in world positions: the pen runs north of the dish.)
     */
    static com.jax3.barelyfunctionalcontraptions.blockentity.EchoChamberBlockEntity buildEchoChamber(GameTestHelper h) {
        BlockPos front = h.absolutePos(new BlockPos(6, 1, 6));
        for (BlockPos p : BlockPos.betweenClosed(front.offset(-5, -1, -5), front.offset(5, -1, 4))) h.getLevel().setBlockAndUpdate(p, Blocks.STONE.defaultBlockState());
        com.jax3.barelyfunctionalcontraptions.block.EchoChamberBlock.fill(h.getLevel(), front, ModBlocks.ECHO_CHAMBER.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.EchoChamberBlock.FACING, Direction.NORTH));
        return (com.jax3.barelyfunctionalcontraptions.blockentity.EchoChamberBlockEntity) h.getLevel().getBlockEntity(front.south());
    }

    /** A sheep standing still at world position {@code at}, infused with {@code resource} (spawned in world positions too). */
    static Sheep echoSheep(GameTestHelper h, BlockPos at, String resource) {
        Sheep sheep = Vanilla.SHEEP.create(h.getLevel(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        sheep.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
        sheep.setNoAi(true);
        Identifier id = BarelyFunctionalContraptions.id(resource);
        int uses = SheepResourceRegistry.server().byId(id).orElseThrow().effectiveInfusionUses();
        SheepInfusionEvents.setInfusion(sheep, SheepInfusion.NONE.withResource(id, uses).afterShearing(0, 0));
        h.getLevel().addFreshEntity(sheep);
        return sheep;
    }

    // ------------------------------------------------------------------ Static Generator

    /** A Static Generator in the middle of the platform (world positions, as test platforms can be turned). */
    static com.jax3.barelyfunctionalcontraptions.blockentity.StaticGeneratorBlockEntity buildStaticGenerator(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(6, 0, 6))) h.setBlock(p, Blocks.GRASS_BLOCK);
        BlockPos at = h.absolutePos(new BlockPos(3, 1, 3));
        var block = ModBlocks.STATIC_GENERATOR.get();
        var half = com.jax3.barelyfunctionalcontraptions.block.StaticGeneratorBlock.HALF;
        h.getLevel().setBlockAndUpdate(at, block.defaultBlockState());
        h.getLevel().setBlockAndUpdate(at.above(), block.defaultBlockState().setValue(half, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER));
        return (com.jax3.barelyfunctionalcontraptions.blockentity.StaticGeneratorBlockEntity) h.getLevel().getBlockEntity(at);
    }

    /** A Grass Seeder on a 7x7 grass floor; {@code dirt} of its ground blocks (by offset from it) eaten down to dirt. */
    static com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity buildSeeder(GameTestHelper h, int[]... dirt) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 0, 0), new BlockPos(6, 0, 6))) h.setBlock(p, Blocks.GRASS_BLOCK);
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 1, 0), new BlockPos(6, 2, 6))) h.setBlock(p, Blocks.AIR);
        BlockPos at = h.absolutePos(new BlockPos(3, 1, 3));
        h.getLevel().setBlockAndUpdate(at, ModBlocks.GRASS_SEEDER.get().defaultBlockState());
        for (int[] d : dirt) h.getLevel().setBlockAndUpdate(at.offset(d[0], -1, d[1]), Blocks.DIRT.defaultBlockState());
        return (com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity) h.getLevel().getBlockEntity(at);
    }

    /** A Herd Counter facing south in the middle of a grass floor (world positions: the pen is south of it). */
    static com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity buildHerdCounter(GameTestHelper h) {
        BlockPos at = h.absolutePos(new BlockPos(3, 1, 1));
        var level = h.getLevel();
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-3, -1, -2), at.offset(3, -1, 5))) level.setBlockAndUpdate(p, Blocks.GRASS_BLOCK.defaultBlockState());
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-3, 0, -2), at.offset(3, 3, 5))) level.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(at, ModBlocks.HERD_COUNTER.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.HerdCounterBlock.FACING, Direction.SOUTH));
        return (com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity) level.getBlockEntity(at);
    }

    static Sheep plainSheep(GameTestHelper h, BlockPos at) {
        Sheep sheep = Vanilla.SHEEP.create(h.getLevel(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        sheep.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
        sheep.setNoAi(true);
        h.getLevel().addFreshEntity(sheep);
        return sheep;
    }

    static com.jax3.barelyfunctionalcontraptions.blockentity.CrateBlockEntity crate(GameTestHelper h, BlockPos rel) {
        h.setBlock(rel.below(), Blocks.STONE);
        h.setBlock(rel, ModBlocks.CRATE.get().defaultBlockState().setValue(com.jax3.barelyfunctionalcontraptions.block.CrateBlock.FACING, Direction.SOUTH));
        return h.getBlockEntity(rel, com.jax3.barelyfunctionalcontraptions.blockentity.CrateBlockEntity.class);
    }

    static com.jax3.barelyfunctionalcontraptions.blockentity.CrateControllerBlockEntity controller(GameTestHelper h, BlockPos rel) {
        h.setBlock(rel.below(), Blocks.STONE);
        h.setBlock(rel, ModBlocks.CRATE_CONTROLLER.get());
        return h.getBlockEntity(rel, com.jax3.barelyfunctionalcontraptions.blockentity.CrateControllerBlockEntity.class);
    }

    static com.jax3.barelyfunctionalcontraptions.blockentity.CrateContents contents(net.minecraft.world.item.Item item, int count, boolean locked) {
        return new com.jax3.barelyfunctionalcontraptions.blockentity.CrateContents(new ItemStack(item), count, locked, 0);
    }

    /** A Wool Packer, the stand-in processing machine for the upgrade and machine-frame tests. */
    static com.jax3.barelyfunctionalcontraptions.blockentity.WoolPackerBlockEntity cardMachine(GameTestHelper h, BlockPos pos, boolean powered, ItemStack input) {
        return packer(h, pos, input, powered);
    }

    static ItemStack card(boolean speed) {
        return new ItemStack(speed ? com.jax3.barelyfunctionalcontraptions.registry.ModItems.SPEED_UPGRADE.get() : com.jax3.barelyfunctionalcontraptions.registry.ModItems.EFFICIENCY_UPGRADE.get());
    }

    // ------------------------------------------------------------------ Tide sheep and the Fleece Trawler

    /** A trawler at (4, 3, 1) facing south, over a 3x3, 2-deep pit (filled with water if {@code water}). */
    static com.jax3.barelyfunctionalcontraptions.blockentity.FleeceTrawlerBlockEntity trawler(GameTestHelper h, boolean water) {
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(2, 1, 0), new BlockPos(6, 3, 5))) h.setBlock(p, Blocks.STONE);
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(3, 2, 2), new BlockPos(5, 3, 4))) h.setBlock(p, water ? Blocks.WATER : Blocks.AIR);
        h.setBlock(new BlockPos(4, 3, 1), ModBlocks.FLEECE_TRAWLER.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.FleeceTrawlerBlock.FACING, Direction.SOUTH));
        return h.getBlockEntity(new BlockPos(4, 3, 1), com.jax3.barelyfunctionalcontraptions.blockentity.FleeceTrawlerBlockEntity.class);
    }

    // ------------------------------------------------------------------ implosion chamber

    static com.jax3.barelyfunctionalcontraptions.blockentity.ImplosionChamberBlockEntity implosionAt(GameTestHelper h, BlockPos pos) {
        var be = implosionAt(h, pos, true);
        return be;
    }

    static com.jax3.barelyfunctionalcontraptions.blockentity.ImplosionChamberBlockEntity implosionAt(GameTestHelper h, BlockPos pos, boolean powered) {
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-3, -1, -3), pos.offset(3, -1, 3))) h.setBlock(p, Blocks.STONE);
        h.setBlock(pos, ModBlocks.IMPLOSION_CHAMBER.get());
        var be = h.getBlockEntity(pos, com.jax3.barelyfunctionalcontraptions.blockentity.ImplosionChamberBlockEntity.class);
        if (powered) be.fillEnergy();
        return be;
    }

    // ------------------------------------------------------------------ energy sheep

    /** Crafts with whatever crafting recipe matches the grid, or EMPTY. */
    static ItemStack craft(GameTestHelper h, int width, int height, List<ItemStack> grid) {
        var input = net.minecraft.world.item.crafting.CraftingInput.of(width, height, grid);
        return h.getLevel().recipeAccess().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, h.getLevel())
                .map(r -> r.value().assemble(input)).orElse(ItemStack.EMPTY);
    }

    /** A Sheep Treadmill facing north with its back at {@code back}, and a grown sheep on its belt (or none). */
    static com.jax3.barelyfunctionalcontraptions.blockentity.SheepTreadmillBlockEntity treadmill(GameTestHelper h, BlockPos back,
                                                                                                             boolean withSheep, int wheat) {
        var block = ModBlocks.SHEEP_TREADMILL.get();
        var base = block.defaultBlockState().setValue(com.jax3.barelyfunctionalcontraptions.block.SheepTreadmillBlock.FACING, Direction.NORTH);
        h.setBlock(back, base);
        h.setBlock(back.north(), base.setValue(com.jax3.barelyfunctionalcontraptions.block.SheepTreadmillBlock.PART, 1));
        var be = h.getBlockEntity(back, com.jax3.barelyfunctionalcontraptions.blockentity.SheepTreadmillBlockEntity.class);
        if (wheat > 0) be.setItem(0, new ItemStack(Items.WHEAT, wheat));
        if (withSheep) {
            Sheep sheep = h.spawn(Vanilla.SHEEP, new net.minecraft.world.phys.Vec3(back.getX() + 0.5, back.getY() + 0.4, back.getZ() + 0.1));
            sheep.setNoAi(true);
        }
        return be;
    }

    static Sheep sheepOn(GameTestHelper h, BlockPos back) {
        var area = com.jax3.barelyfunctionalcontraptions.blockentity.SheepTreadmillBlockEntity.beltArea(h.absolutePos(back), Direction.NORTH);
        return h.getLevel().getEntitiesOfClass(Sheep.class, area.inflate(0.5)).getFirst();
    }

    // ------------------------------------------------------------------ Thermal Reaction Chamber

    static final BlockPos TRC = new BlockPos(3, 1, 3);

    /**
     * A Thermal Reaction Chamber facing north in the middle of the platform with water, and Blaze sheep on its hot
     * (east) side and Snow sheep on its cold (west) side, one and two blocks out.
     */
    static com.jax3.barelyfunctionalcontraptions.blockentity.ThermalReactionChamberBlockEntity chamber(GameTestHelper h, int blaze, int snow, int buckets) {
        h.setBlock(TRC, ModBlocks.THERMAL_REACTION_CHAMBER.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.ThermalReactionChamberBlock.FACING, Direction.NORTH));
        var be = h.getBlockEntity(TRC, com.jax3.barelyfunctionalcontraptions.blockentity.ThermalReactionChamberBlockEntity.class);
        for (int i = 0; i < buckets; i++) be.fillFromBucket();
        for (int i = 0; i < blaze; i++) sheepAt(h, new BlockPos(4 + i % 2, 1, 1 + i / 2 * 2 + i % 2), BarelyFunctionalContraptions.id("blaze"));
        for (int i = 0; i < snow; i++) sheepAt(h, new BlockPos(2 - i % 2, 1, 1 + i / 2 * 2 + i % 2), BarelyFunctionalContraptions.id("snow"));
        return be;
    }

    /** Keeps its tank topped up through its fluid capability, as a Fluid Reservoir would. */
    static void keepWatered(GameTestHelper h) {
        h.onEachTick(() -> {
            var handler = h.getLevel().getCapability(net.neoforged.neoforge.capabilities.Capabilities.Fluid.BLOCK, h.absolutePos(TRC), Direction.SOUTH);
            if (handler == null) return;
            try (var tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) {
                handler.insert(com.jax3.barelyfunctionalcontraptions.blockentity.ThermalReactionChamberBlockEntity.WATER, 1000, tx);
                tx.commit();
            }
        });
    }

    /** A Sheep Attractor fitted to {@code machine}'s face {@code face}. */
    static void fitAttractor(GameTestHelper h, BlockPos machine, Direction face) {
        h.setBlock(machine.relative(face), ModBlocks.SHEEP_ATTRACTOR.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.SheepAttractorBlock.FACING, face));
    }

    // ------------------------------------------------------------------ fluid tanks

    // Made when a test runs: fluid resources can't be created while the mod is still loading.
    static net.neoforged.neoforge.transfer.fluid.FluidResource water() {
        return net.neoforged.neoforge.transfer.fluid.FluidResource.of(net.minecraft.world.level.material.Fluids.WATER);
    }

    static net.neoforged.neoforge.transfer.fluid.FluidResource lava() {
        return net.neoforged.neoforge.transfer.fluid.FluidResource.of(net.minecraft.world.level.material.Fluids.LAVA);
    }

    static com.jax3.barelyfunctionalcontraptions.blockentity.FluidTankBlockEntity tank(GameTestHelper h, BlockPos pos) {
        h.setBlock(pos, ModBlocks.FLUID_TANK.get());
        return h.getBlockEntity(pos, com.jax3.barelyfunctionalcontraptions.blockentity.FluidTankBlockEntity.class);
    }

    /** Pours {@code amount} mB in through the capability, in as many transfers as the rate needs. */
    static int pour(net.neoforged.neoforge.transfer.ResourceHandler<net.neoforged.neoforge.transfer.fluid.FluidResource> handler,
                            net.neoforged.neoforge.transfer.fluid.FluidResource fluid, int amount) {
        int total = 0;
        while (total < amount) {
            try (Transaction tx = Transaction.openRoot()) {
                int in = handler.insert(fluid, amount - total, tx);
                tx.commit();
                if (in <= 0) break;
                total += in;
            }
        }
        return total;
    }

    static int drain(net.neoforged.neoforge.transfer.ResourceHandler<net.neoforged.neoforge.transfer.fluid.FluidResource> handler,
                             net.neoforged.neoforge.transfer.fluid.FluidResource fluid, int amount) {
        try (Transaction tx = Transaction.openRoot()) {
            int out = handler.extract(fluid, amount, tx);
            tx.commit();
            return out;
        }
    }

    /** The dropped item of {@code item} lying around {@code pos}, or empty. */
    static ItemStack droppedNear(GameTestHelper h, BlockPos pos, net.minecraft.world.item.Item item) {
        return h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                new net.minecraft.world.phys.AABB(h.absolutePos(pos)).inflate(2), e -> e.getItem().is(item))
                .stream().findFirst().map(e -> e.getItem().copy()).orElse(ItemStack.EMPTY);
    }

    /**
     * Breaks the block at {@code pos} the way a player's game mode does: the block's own playerWillDestroy, then, unless
     * the player is in creative, drops if the held tool can harvest it.
     */
    static void breakLikeAPlayer(GameTestHelper h, Player player, BlockPos pos) {
        var level = h.getLevel();
        BlockPos abs = h.absolutePos(pos);
        var state = level.getBlockState(abs);
        var be = level.getBlockEntity(abs);
        var adjusted = state.getBlock().playerWillDestroy(level, abs, state, player);
        boolean drops = !player.preventsBlockDrops() && adjusted.canHarvestBlock(level, abs, player);
        level.removeBlock(abs, false);
        if (drops) net.minecraft.world.level.block.Block.dropResources(adjusted, level, abs, be, player, player.getMainHandItem().copy()); // what playerDestroy does
    }

    /** Places {@code stack} the way a player does, by clicking the east face of the block west of {@code pos}. */
    static void placeLikeAPlayer(GameTestHelper h, Player player, BlockPos pos, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos west = h.absolutePos(pos.west());
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(west).add(0.5, 0, 0), Direction.EAST, west, false);
        stack.useOn(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND, hit));
    }

    // ------------------------------------------------------------------ helpers

    static final Identifier IRON = BarelyFunctionalContraptions.id("iron");

    static Sheep sheep(GameTestHelper h) {
        Sheep sheep = h.spawn(Vanilla.SHEEP, new BlockPos(3, 1, 3));
        sheep.setNoAi(true);
        sheep.setColor(DyeColor.WHITE);
        return sheep;
    }

    static Player playerHolding(GameTestHelper h, ItemStack stack) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        return player;
    }

    /**
     * Feeds the sheep by hand, the quick way most tests infuse a sheep. Every sheep needs the altar by default now, so
     * this allows hand feeding for tier 1 (as it used to be) for the one interaction; tier 2 still can't be fed by hand.
     */
    static void feed(Player player, Sheep sheep) {
        var setting = com.jax3.barelyfunctionalcontraptions.config.ModConfigs.SERVER.handFeedingMaxTier;
        int old = setting.get();
        setting.set(Math.max(old, 1));
        try {
            player.interactOn(sheep, InteractionHand.MAIN_HAND, sheep.position());
        } finally {
            setting.set(old);
        }
    }

    static List<ItemStack> shear(GameTestHelper h, Sheep sheep) {
        IShearable shearable = sheep;
        return shearable.onSheared(null, new ItemStack(Items.SHEARS), h.getLevel(), sheep.blockPosition());
    }

    static MechanicalSeparatorBlockEntity separator(GameTestHelper h, BlockPos pos) {
        h.setBlock(pos, ModBlocks.MECHANICAL_SEPARATOR.get().defaultBlockState());
        return h.getBlockEntity(pos, MechanicalSeparatorBlockEntity.class);
    }

    static int insertEnergy(EnergyHandler handler, int amount) {
        int total = 0;
        while (total < amount) {
            try (Transaction tx = Transaction.openRoot()) {
                int inserted = handler.insert(amount - total, tx);
                tx.commit();
                if (inserted <= 0) break;
                total += inserted;
            }
        }
        return total;
    }

    static int insertItem(ResourceHandler<ItemResource> handler, ItemStack stack) {
        try (Transaction tx = Transaction.openRoot()) {
            int n = handler.insert(ItemResource.of(stack), stack.getCount(), tx);
            tx.commit();
            return n;
        }
    }

    // ------------------------------------------------------------------ sheep tests

    /** Runs the sheep's own death loot table as if a player killed it, collecting the drops. */
    static List<ItemStack> killDrops(GameTestHelper h, Sheep sheep) {
        List<ItemStack> drops = new java.util.ArrayList<>();
        Player killer = h.makeMockPlayer(GameType.SURVIVAL);
        sheep.dropFromLootTable(h.getLevel(), h.getLevel().damageSources().playerAttack(killer), true,
                sheep.getLootTable().orElseThrow(), drops::add);
        return drops;
    }

    static int count(List<ItemStack> drops, java.util.function.Predicate<ItemStack> filter) {
        return drops.stream().filter(filter).mapToInt(ItemStack::getCount).sum();
    }

    // ------------------------------------------------------------------ Automatic Shears

    /** Automatic Shears on the north edge facing south: its 3x3 area is x 2-4, z 1-3 (relative), the middle of the platform. */
    static final BlockPos SHEARS_POS = new BlockPos(3, 1, 0);

    /** Places the shears with a full energy buffer. */
    static com.jax3.barelyfunctionalcontraptions.blockentity.AutomaticShearsBlockEntity autoShears(GameTestHelper h) {
        var be = unpoweredAutoShears(h);
        be.getEnergy().set(be.getEnergy().getCapacityAsInt());
        return be;
    }

    static com.jax3.barelyfunctionalcontraptions.blockentity.AutomaticShearsBlockEntity unpoweredAutoShears(GameTestHelper h) {
        h.setBlock(SHEARS_POS, ModBlocks.AUTOMATIC_SHEARS.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.AutomaticShearsBlock.FACING, net.minecraft.core.Direction.SOUTH));
        return h.getBlockEntity(SHEARS_POS, com.jax3.barelyfunctionalcontraptions.blockentity.AutomaticShearsBlockEntity.class);
    }

    static Sheep sheepAt(GameTestHelper h, int x, int z) {
        Sheep sheep = h.spawn(Vanilla.SHEEP, new BlockPos(x, 1, z));
        sheep.setNoAi(true);
        sheep.setColor(DyeColor.WHITE);
        return sheep;
    }

    static int countIn(net.minecraft.world.Container c, java.util.function.Predicate<ItemStack> match) {
        int n = 0;
        for (int i = 0; i < c.getContainerSize(); i++) if (match.test(c.getItem(i))) n += c.getItem(i).getCount();
        return n;
    }

    /**
     * A wool type made by {@code /bfc generate} keeps the sheep's infusion through everything a normal
     * one does: feeding, saving and loading the sheep, shearing, regrowing, and another data pack reload.
     */
    static final Identifier AMETHYST_GEN = Identifier.fromNamespaceAndPath(
            com.jax3.barelyfunctionalcontraptions.command.ResourceGenerator.NAMESPACE, "amethyst");
    static final SheepResourceRegistry[] REGISTRY_BEFORE = new SheepResourceRegistry[1];

    // ------------------------------------------------------------------ separator tests

    static net.minecraft.world.level.block.state.BlockState zpe(Direction facing) {
        return ModBlocks.ZERO_POINT_ENERGY_MODULE.get().defaultBlockState()
                .setValue(com.jax3.barelyfunctionalcontraptions.block.ZeroPointEnergyModuleBlock.FACING, facing);
    }

    static com.jax3.barelyfunctionalcontraptions.blockentity.ZeroPointEnergyModuleBlockEntity zpeAt(GameTestHelper h, BlockPos pos) {
        var be = h.getBlockEntity(pos, com.jax3.barelyfunctionalcontraptions.blockentity.ZeroPointEnergyModuleBlockEntity.class);
        be.updateLink(h.getLevel(), h.absolutePos(pos), h.getLevel().getBlockState(h.absolutePos(pos)));
        return be;
    }

    /** Separator outputs that are whole items rather than materials (barelyfunctionalcontraptions:whole_items): 1 a wool. */
    static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> WHOLE_ITEMS =
            net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, BarelyFunctionalContraptions.id("whole_items"));

    // ------------------------------------------------------------------ Fluid Reservoir

    static final BlockPos RESERVOIR_POS = new BlockPos(1, 2, 1);

    /** A 2x2 pool of water sources at y=1 (x,z 1..2) inside a stone rim, on the stone floor: an infinite source. */
    static void infinitePool(GameTestHelper h) {
        for (int x = 0; x <= 3; x++) {
            for (int z = 0; z <= 3; z++) {
                boolean inside = x >= 1 && x <= 2 && z >= 1 && z <= 2;
                h.setBlock(new BlockPos(x, 0, z), net.minecraft.world.level.block.Blocks.STONE);
                h.setBlock(new BlockPos(x, 1, z), inside ? net.minecraft.world.level.block.Blocks.WATER : net.minecraft.world.level.block.Blocks.STONE);
            }
        }
    }

    static String debugPool(GameTestHelper h) {
        BlockPos src = h.absolutePos(RESERVOIR_POS.below());
        StringBuilder sb = new StringBuilder();
        for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) sb.append(d).append('=').append(h.getLevel().getFluidState(src.relative(d))).append(' ');
        sb.append("under=").append(h.getLevel().getBlockState(src.below()));
        return sb.toString();
    }

    static com.jax3.barelyfunctionalcontraptions.blockentity.FluidReservoirBlockEntity reservoir(GameTestHelper h, BlockPos pos) {
        h.setBlock(pos, ModBlocks.FLUID_RESERVOIR.get());
        return h.getBlockEntity(pos, com.jax3.barelyfunctionalcontraptions.blockentity.FluidReservoirBlockEntity.class);
    }

    // ------------------------------------------------------------------ Energy Meter

    static com.jax3.barelyfunctionalcontraptions.blockentity.EnergyMeterBlockEntity meter(GameTestHelper h, BlockPos pos, net.minecraft.core.Direction out) {
        h.setBlock(pos, ModBlocks.ENERGY_METER.get().defaultBlockState().setValue(com.jax3.barelyfunctionalcontraptions.block.EnergyMeterBlock.FACING, out));
        return h.getBlockEntity(pos, com.jax3.barelyfunctionalcontraptions.blockentity.EnergyMeterBlockEntity.class);
    }

    // ------------------------------------------------------------------ Blaze Sheep Furnace

    static final BlockPos FURNACE_POS = new BlockPos(3, 1, 3);

    static com.jax3.barelyfunctionalcontraptions.blockentity.BlazeFurnaceBlockEntity furnace(GameTestHelper h) {
        h.getLevel().resetWeatherCycle(); // rain halves a sheep's heat
        h.setBlock(FURNACE_POS, ModBlocks.BLAZE_FURNACE.get());
        return h.getBlockEntity(FURNACE_POS, com.jax3.barelyfunctionalcontraptions.blockentity.BlazeFurnaceBlockEntity.class);
    }

    static net.minecraft.world.phys.BlockHitResult hitTop(GameTestHelper h, BlockPos rel) {
        BlockPos abs = h.absolutePos(rel);
        return new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(abs).add(0, 0.5, 0), Direction.UP, abs, false);
    }

    // ------------------------------------------------------------------ Wool Packer and Wool Bales

    static com.jax3.barelyfunctionalcontraptions.blockentity.WoolPackerBlockEntity packer(GameTestHelper h, BlockPos pos, ItemStack wool, boolean powered) {
        h.setBlock(pos, ModBlocks.WOOL_PACKER.get());
        var be = h.getBlockEntity(pos, com.jax3.barelyfunctionalcontraptions.blockentity.WoolPackerBlockEntity.class);
        be.setItem(com.jax3.barelyfunctionalcontraptions.blockentity.WoolPackerBlockEntity.INPUT, wool);
        if (powered) {
            var energy = (net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler) be.getEnergyHandler();
            energy.set(energy.getCapacityAsInt());
        }
        return be;
    }

    static boolean isBaleOf(ItemStack stack, Identifier resource, int count) {
        return stack.is(com.jax3.barelyfunctionalcontraptions.registry.ModItems.WOOL_BALE.get()) && stack.getCount() == count
                && resource.equals(stack.get(com.jax3.barelyfunctionalcontraptions.registry.ModDataComponents.SHEEP_RESOURCE.get()));
    }

    static com.jax3.barelyfunctionalcontraptions.blockentity.EnergyCubeBlockEntity cube(GameTestHelper h, BlockPos pos) {
        h.setBlock(pos, ModBlocks.HUME_ENERGY_CUBE.get());
        return h.getBlockEntity(pos, com.jax3.barelyfunctionalcontraptions.blockentity.EnergyCubeBlockEntity.class);
    }

    static EnergyHandler cubeFace(GameTestHelper h, BlockPos pos, net.minecraft.core.Direction side) {
        return h.getLevel().getCapability(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK, h.absolutePos(pos), side);
    }

    static int cubeInsert(EnergyHandler handler, int amount) {
        try (Transaction tx = Transaction.openRoot()) {
            int moved = handler.insert(amount, tx);
            tx.commit();
            return moved;
        }
    }

    static int cubeExtract(EnergyHandler handler, int amount) {
        try (Transaction tx = Transaction.openRoot()) {
            int moved = handler.extract(amount, tx);
            tx.commit();
            return moved;
        }
    }

}
