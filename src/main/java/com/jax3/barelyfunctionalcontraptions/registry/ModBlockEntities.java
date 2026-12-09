package com.jax3.barelyfunctionalcontraptions.registry;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.blockentity.AutomaticShearsBlockEntity;
import com.jax3.barelyfunctionalcontraptions.blockentity.CreativeGeneratorBlockEntity;
import com.jax3.barelyfunctionalcontraptions.blockentity.MechanicalSeparatorBlockEntity;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.jax3.barelyfunctionalcontraptions.blockentity.MycelialGeneratorBlockEntity;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> REGISTER = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, BarelyFunctionalContraptions.MOD_ID);

    public static final Supplier<BlockEntityType<MechanicalSeparatorBlockEntity>> MECHANICAL_SEPARATOR = REGISTER.register("mechanical_separator",
            () -> new BlockEntityType<>(MechanicalSeparatorBlockEntity::new, ModBlocks.MECHANICAL_SEPARATOR.get()));

    public static final Supplier<BlockEntityType<AutomaticShearsBlockEntity>> AUTOMATIC_SHEARS = REGISTER.register("automatic_shears",
            () -> new BlockEntityType<>(AutomaticShearsBlockEntity::new, ModBlocks.AUTOMATIC_SHEARS.get()));

    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.EnergyMeterBlockEntity>> ENERGY_METER = REGISTER.register("energy_meter",
            () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.EnergyMeterBlockEntity::new, ModBlocks.ENERGY_METER.get()));

    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.GlowPanelBlockEntity>> GLOW_PANEL = REGISTER.register("glow_panel",
            () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.GlowPanelBlockEntity::new, ModBlocks.GLOW_PANEL.get()));

    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.SheepTreadmillBlockEntity>> SHEEP_TREADMILL = REGISTER.register("sheep_treadmill",
            () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.SheepTreadmillBlockEntity::new, ModBlocks.SHEEP_TREADMILL.get()));
    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.StaticGeneratorBlockEntity>> STATIC_GENERATOR =
            REGISTER.register("static_generator",
                    () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.StaticGeneratorBlockEntity::new, ModBlocks.STATIC_GENERATOR.get()));
    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.StatusPanelBlockEntity>> STATUS_PANEL =
            REGISTER.register("status_panel",
                    () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.StatusPanelBlockEntity::new, ModBlocks.STATUS_PANEL.get()));
    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.CrateBlockEntity>> CRATE =
            REGISTER.register("wool_lined_crate",
                    () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.CrateBlockEntity::new, ModBlocks.CRATE.get()));
    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.TidalBasinBlockEntity>> TIDAL_BASIN =
            REGISTER.register("tidal_basin",
                    () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.TidalBasinBlockEntity::new, ModBlocks.TIDAL_BASIN.get()));
    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.FleeceTrawlerBlockEntity>> FLEECE_TRAWLER =
            REGISTER.register("fleece_trawler",
                    () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.FleeceTrawlerBlockEntity::new, ModBlocks.FLEECE_TRAWLER.get()));
    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.CrateControllerBlockEntity>> CRATE_CONTROLLER =
            REGISTER.register("crate_controller",
                    () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.CrateControllerBlockEntity::new, ModBlocks.CRATE_CONTROLLER.get()));
    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity>> HERD_COUNTER =
            REGISTER.register("herd_counter",
                    () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity::new, ModBlocks.HERD_COUNTER.get()));
    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.ImplosionChamberBlockEntity>> IMPLOSION_CHAMBER =
            REGISTER.register("implosion_chamber",
                    () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.ImplosionChamberBlockEntity::new, ModBlocks.IMPLOSION_CHAMBER.get()));
    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity>> GRASS_SEEDER =
            REGISTER.register("grass_seeder",
                    () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity::new, ModBlocks.GRASS_SEEDER.get()));
    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.HumeFieldGeneratorBlockEntity>> HUME_FIELD_GENERATOR =
            REGISTER.register("hume_field_generator",
                    () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.HumeFieldGeneratorBlockEntity::new, ModBlocks.HUME_FIELD_GENERATOR.get()));
    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.EchoChamberBlockEntity>> ECHO_CHAMBER =
            REGISTER.register("echo_chamber",
                    () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.EchoChamberBlockEntity::new, ModBlocks.ECHO_CHAMBER.get()));
    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.ThermalReactionChamberBlockEntity>> THERMAL_REACTION_CHAMBER = REGISTER.register("thermal_reaction_chamber",
            () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.ThermalReactionChamberBlockEntity::new, ModBlocks.THERMAL_REACTION_CHAMBER.get()));

    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.BlazeFurnaceBlockEntity>> BLAZE_FURNACE = REGISTER.register("blaze_furnace",
            () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.BlazeFurnaceBlockEntity::new, ModBlocks.BLAZE_FURNACE.get()));

    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.ChillerBlockEntity>> CHILLER = REGISTER.register("chiller",
            () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.ChillerBlockEntity::new, ModBlocks.CHILLER.get()));

    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.WoolPackerBlockEntity>> WOOL_PACKER = REGISTER.register("wool_packer",
            () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.WoolPackerBlockEntity::new, ModBlocks.WOOL_PACKER.get()));

    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.WoolBaleBlockEntity>> WOOL_BALE = REGISTER.register("wool_bale",
            () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.WoolBaleBlockEntity::new, ModBlocks.WOOL_BALE.get()));

    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.InfusionAltarBlockEntity>> INFUSION_ALTAR = REGISTER.register("infusion_altar",
            () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.InfusionAltarBlockEntity::new, ModBlocks.INFUSION_ALTAR.get()));

    public static final Supplier<BlockEntityType<CreativeGeneratorBlockEntity>> CREATIVE_GENERATOR = REGISTER.register("creative_generator",
            () -> new BlockEntityType<>(CreativeGeneratorBlockEntity::new, ModBlocks.CREATIVE_GENERATOR.get()));

    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.FluidReservoirBlockEntity>> FLUID_RESERVOIR = REGISTER.register("fluid_reservoir",
            () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.FluidReservoirBlockEntity::new, ModBlocks.FLUID_RESERVOIR.get()));

    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.EnergyCubeBlockEntity>> HUME_ENERGY_CUBE = REGISTER.register("hume_energy_cube",
            () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.EnergyCubeBlockEntity::new, ModBlocks.HUME_ENERGY_CUBE.get()));

    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.ZeroPointEnergyModuleBlockEntity>> ZERO_POINT_ENERGY_MODULE = REGISTER.register("zero_point_energy_module",
            () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.ZeroPointEnergyModuleBlockEntity::new, ModBlocks.ZERO_POINT_ENERGY_MODULE.get()));

    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.EnergyCableBlockEntity>> ENERGY_CABLE = REGISTER.register("energy_cable",
            () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.EnergyCableBlockEntity::new, ModBlocks.ENERGY_CABLE.get()));

    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.FluidPipeBlockEntity>> FLUID_PIPE = REGISTER.register("fluid_pipe",
            () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.FluidPipeBlockEntity::new, ModBlocks.FLUID_PIPE.get()));

    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.ItemPipeBlockEntity>> ITEM_PIPE = REGISTER.register("item_pipe",
            () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.ItemPipeBlockEntity::new, ModBlocks.ITEM_PIPE.get()));

    public static final Supplier<BlockEntityType<com.jax3.barelyfunctionalcontraptions.blockentity.FluidTankBlockEntity>> FLUID_TANK = REGISTER.register("fluid_tank",
            () -> new BlockEntityType<>(com.jax3.barelyfunctionalcontraptions.blockentity.FluidTankBlockEntity::new, ModBlocks.FLUID_TANK.get()));

    // ---- Mycelial Generator and wrench
    // BlockEntityType.Builder was removed in 1.21.2; NeoForge provides this (factory, blocks...) constructor.
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MycelialGeneratorBlockEntity>> MYCELIAL_GENERATOR =
            REGISTER.register("mycelial_generator",
                    () -> new BlockEntityType<>(MycelialGeneratorBlockEntity::new, ModBlocks.MYCELIAL_GENERATOR.get()));

    private ModBlockEntities() {}
}
