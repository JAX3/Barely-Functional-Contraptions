package com.jax3.barelyfunctionalcontraptions.registry;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.sheep.menu.AutomaticShearsMenu;
import com.jax3.barelyfunctionalcontraptions.sheep.menu.MechanicalSeparatorMenu;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.jax3.barelyfunctionalcontraptions.mycelial.menu.MycelialGeneratorMenu;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> REGISTER = DeferredRegister.create(Registries.MENU, BarelyFunctionalContraptions.MOD_ID);

    public static final Supplier<MenuType<MechanicalSeparatorMenu>> MECHANICAL_SEPARATOR = REGISTER.register("mechanical_separator",
            () -> IMenuTypeExtension.create(MechanicalSeparatorMenu::new));

    public static final Supplier<MenuType<AutomaticShearsMenu>> AUTOMATIC_SHEARS = REGISTER.register("automatic_shears",
            () -> IMenuTypeExtension.create(AutomaticShearsMenu::new));

    public static final Supplier<MenuType<com.jax3.barelyfunctionalcontraptions.sheep.menu.FluidReservoirMenu>> FLUID_RESERVOIR = REGISTER.register("fluid_reservoir",
            () -> IMenuTypeExtension.create(com.jax3.barelyfunctionalcontraptions.sheep.menu.FluidReservoirMenu::new));

    public static final Supplier<MenuType<com.jax3.barelyfunctionalcontraptions.sheep.menu.EnergyCubeMenu>> HUME_ENERGY_CUBE = REGISTER.register("hume_energy_cube",
            () -> IMenuTypeExtension.create(com.jax3.barelyfunctionalcontraptions.sheep.menu.EnergyCubeMenu::new));

    public static final Supplier<MenuType<com.jax3.barelyfunctionalcontraptions.sheep.menu.FluidTankMenu>> FLUID_TANK = REGISTER.register("fluid_tank",
            () -> IMenuTypeExtension.create(com.jax3.barelyfunctionalcontraptions.sheep.menu.FluidTankMenu::new));

    public static final Supplier<MenuType<com.jax3.barelyfunctionalcontraptions.sheep.menu.ZeroPointModuleMenu>> ZERO_POINT_ENERGY_MODULE = REGISTER.register("zero_point_energy_module",
            () -> IMenuTypeExtension.create(com.jax3.barelyfunctionalcontraptions.sheep.menu.ZeroPointModuleMenu::new));

    public static final Supplier<MenuType<com.jax3.barelyfunctionalcontraptions.sheep.menu.PipeFilterMenu>> PIPE_FILTER = REGISTER.register("pipe_filter",
            () -> IMenuTypeExtension.create(com.jax3.barelyfunctionalcontraptions.sheep.menu.PipeFilterMenu::new));

    public static final Supplier<MenuType<com.jax3.barelyfunctionalcontraptions.sheep.menu.BlazeFurnaceMenu>> BLAZE_FURNACE = REGISTER.register("blaze_furnace",
            () -> IMenuTypeExtension.create(com.jax3.barelyfunctionalcontraptions.sheep.menu.BlazeFurnaceMenu::new));

    public static final Supplier<MenuType<com.jax3.barelyfunctionalcontraptions.sheep.menu.FleeceTrawlerMenu>> FLEECE_TRAWLER = REGISTER.register("fleece_trawler",
            () -> IMenuTypeExtension.create(com.jax3.barelyfunctionalcontraptions.sheep.menu.FleeceTrawlerMenu::new));

    public static final Supplier<MenuType<com.jax3.barelyfunctionalcontraptions.sheep.menu.ChillerMenu>> CHILLER = REGISTER.register("chiller",
            () -> IMenuTypeExtension.create(com.jax3.barelyfunctionalcontraptions.sheep.menu.ChillerMenu::new));

    public static final Supplier<MenuType<com.jax3.barelyfunctionalcontraptions.sheep.menu.StatusPanelMenu>> STATUS_PANEL = REGISTER.register("status_panel",
            () -> IMenuTypeExtension.create(com.jax3.barelyfunctionalcontraptions.sheep.menu.StatusPanelMenu::new));

    public static final Supplier<MenuType<com.jax3.barelyfunctionalcontraptions.sheep.menu.CrateControllerMenu>> CRATE_CONTROLLER = REGISTER.register("crate_controller",
            () -> IMenuTypeExtension.create(com.jax3.barelyfunctionalcontraptions.sheep.menu.CrateControllerMenu::new));

    public static final Supplier<MenuType<com.jax3.barelyfunctionalcontraptions.sheep.menu.HerdCounterMenu>> HERD_COUNTER = REGISTER.register("herd_counter",
            () -> IMenuTypeExtension.create(com.jax3.barelyfunctionalcontraptions.sheep.menu.HerdCounterMenu::new));

    public static final Supplier<MenuType<com.jax3.barelyfunctionalcontraptions.sheep.menu.ImplosionChamberMenu>> IMPLOSION_CHAMBER = REGISTER.register("implosion_chamber",
            () -> IMenuTypeExtension.create(com.jax3.barelyfunctionalcontraptions.sheep.menu.ImplosionChamberMenu::new));

    public static final Supplier<MenuType<com.jax3.barelyfunctionalcontraptions.sheep.menu.GrassSeederMenu>> GRASS_SEEDER = REGISTER.register("grass_seeder",
            () -> IMenuTypeExtension.create(com.jax3.barelyfunctionalcontraptions.sheep.menu.GrassSeederMenu::new));

    public static final Supplier<MenuType<com.jax3.barelyfunctionalcontraptions.sheep.menu.ThermalReactionChamberMenu>> THERMAL_REACTION_CHAMBER = REGISTER.register("thermal_reaction_chamber",
            () -> IMenuTypeExtension.create(com.jax3.barelyfunctionalcontraptions.sheep.menu.ThermalReactionChamberMenu::new));
    public static final Supplier<MenuType<com.jax3.barelyfunctionalcontraptions.sheep.menu.StaticGeneratorMenu>> STATIC_GENERATOR =
            REGISTER.register("static_generator", () -> IMenuTypeExtension.create(com.jax3.barelyfunctionalcontraptions.sheep.menu.StaticGeneratorMenu::new));
    public static final Supplier<MenuType<com.jax3.barelyfunctionalcontraptions.sheep.menu.HumeFieldGeneratorMenu>> HUME_FIELD_GENERATOR =
            REGISTER.register("hume_field_generator", () -> IMenuTypeExtension.create(com.jax3.barelyfunctionalcontraptions.sheep.menu.HumeFieldGeneratorMenu::new));
    public static final Supplier<MenuType<com.jax3.barelyfunctionalcontraptions.sheep.menu.EchoChamberMenu>> ECHO_CHAMBER =
            REGISTER.register("echo_chamber", () -> IMenuTypeExtension.create(com.jax3.barelyfunctionalcontraptions.sheep.menu.EchoChamberMenu::new));
    public static final Supplier<MenuType<com.jax3.barelyfunctionalcontraptions.sheep.menu.SheepTreadmillMenu>> SHEEP_TREADMILL = REGISTER.register("sheep_treadmill",
            () -> IMenuTypeExtension.create(com.jax3.barelyfunctionalcontraptions.sheep.menu.SheepTreadmillMenu::new));

    public static final Supplier<MenuType<com.jax3.barelyfunctionalcontraptions.sheep.menu.WoolPackerMenu>> WOOL_PACKER = REGISTER.register("wool_packer",
            () -> IMenuTypeExtension.create(com.jax3.barelyfunctionalcontraptions.sheep.menu.WoolPackerMenu::new));

    public static final Supplier<MenuType<com.jax3.barelyfunctionalcontraptions.sheep.menu.InfusionAltarMenu>> INFUSION_ALTAR = REGISTER.register("infusion_altar",
            () -> IMenuTypeExtension.create(com.jax3.barelyfunctionalcontraptions.sheep.menu.InfusionAltarMenu::new));

    // ---- Mycelial Generator and wrench
    public static final DeferredHolder<MenuType<?>, MenuType<MycelialGeneratorMenu>> MYCELIAL_GENERATOR =
            REGISTER.register("mycelial_generator", () -> IMenuTypeExtension.create(MycelialGeneratorMenu::fromNetwork));

    private ModMenus() {}
}
