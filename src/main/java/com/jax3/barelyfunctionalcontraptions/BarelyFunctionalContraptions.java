package com.jax3.barelyfunctionalcontraptions;

import com.jax3.barelyfunctionalcontraptions.config.ConfigMigration;
import com.jax3.barelyfunctionalcontraptions.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.mycelial.event.CommonEvents;
import com.jax3.barelyfunctionalcontraptions.registry.ContraptionsCreativeTab;
import com.jax3.barelyfunctionalcontraptions.registry.ModAdvancements;
import com.jax3.barelyfunctionalcontraptions.registry.ModAttachments;
import com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities;
import com.jax3.barelyfunctionalcontraptions.registry.ModBlocks;
import com.jax3.barelyfunctionalcontraptions.registry.ModCapabilities;
import com.jax3.barelyfunctionalcontraptions.registry.ModDataComponents;
import com.jax3.barelyfunctionalcontraptions.registry.ModItems;
import com.jax3.barelyfunctionalcontraptions.registry.ModLootModifiers;
import com.jax3.barelyfunctionalcontraptions.registry.ModMenus;
import com.jax3.barelyfunctionalcontraptions.registry.ModRecipes;
import com.jax3.barelyfunctionalcontraptions.registry.ModSounds;
import com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepInfusionEvents;
import com.jax3.barelyfunctionalcontraptions.sheep.network.ModNetwork;
import com.jax3.barelyfunctionalcontraptions.sheep.resource.SheepResourceManager;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.datamaps.DataMapsUpdatedEvent;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import org.slf4j.Logger;

/**
 * Entry point for Barely Functional Contraptions: registries, configs, networking and game-event listeners.
 * Client-only code is registered from {@code BarelyFunctionalContraptionsClient}, a separate
 * {@code @Mod(dist = CLIENT)} entry point, so dedicated servers never load client classes.
 *
 * <p>The code is still split into the {@code sheep} and {@code mycelial} packages it came from (the mod was once two),
 * but everything is registered here, from one set of registries and one pair of config files.</p>
 */
@Mod(BarelyFunctionalContraptions.MOD_ID)
public final class BarelyFunctionalContraptions {
    public static final String MOD_ID = "barelyfunctionalcontraptions";
    public static final Logger LOGGER = LogUtils.getLogger();

    public BarelyFunctionalContraptions(IEventBus modBus, ModContainer container) {
        ModDataComponents.REGISTER.register(modBus);
        ModAttachments.REGISTER.register(modBus);
        ModBlocks.REGISTER.register(modBus);
        ModItems.REGISTER.register(modBus);
        ModBlockEntities.REGISTER.register(modBus);
        ModMenus.REGISTER.register(modBus);
        ModRecipes.TYPES.register(modBus);
        ModRecipes.SERIALIZERS.register(modBus);
        ModRecipes.BOOK_CATEGORIES.register(modBus);
        ModRecipes.INGREDIENT_TYPES.register(modBus);
        ModLootModifiers.REGISTER.register(modBus);
        ModSounds.REGISTER.register(modBus);
        ContraptionsCreativeTab.REGISTER.register(modBus);

        container.registerConfig(com.jax3.barelyfunctionalcontraptions.compat.Mc.SYNCED_CONFIG, ModConfigs.SERVER_SPEC, MOD_ID + "-synced.toml");
        container.registerConfig(ModConfig.Type.CLIENT, ModConfigs.CLIENT_SPEC, MOD_ID + "-client.toml");
        modBus.addListener(ConfigMigration::onLoading);
        modBus.addListener(CommonEvents::onConfigLoading);
        modBus.addListener(CommonEvents::onConfigReloading);

        modBus.addListener(ModCapabilities::register);
        modBus.addListener(ModNetwork::register);
        modBus.addListener((RegisterDataMapTypesEvent event) -> {
            event.register(com.jax3.barelyfunctionalcontraptions.sheep.furnace.FurnaceBoostDataMap.TYPE);
            event.register(com.jax3.barelyfunctionalcontraptions.mycelial.fuel.MycelialFuelDataMap.TYPE);
        });

        NeoForge.EVENT_BUS.addListener(ModAdvancements::onLivingDeath);
        NeoForge.EVENT_BUS.addListener(CommonEvents::onTagsUpdated);
        NeoForge.EVENT_BUS.addListener((DataMapsUpdatedEvent event) ->
                com.jax3.barelyfunctionalcontraptions.mycelial.fuel.FuelRegistry.invalidate());
        NeoForge.EVENT_BUS.register(SheepResourceManager.Events.class);
        NeoForge.EVENT_BUS.register(com.jax3.barelyfunctionalcontraptions.sheep.furnace.FurnaceHeatManager.Events.class);
        NeoForge.EVENT_BUS.register(SheepInfusionEvents.class);
        NeoForge.EVENT_BUS.register(com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepNaturalSpawns.class);
        NeoForge.EVENT_BUS.register(com.jax3.barelyfunctionalcontraptions.sheep.entity.MyceliumGrazing.class);
        NeoForge.EVENT_BUS.addListener(com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ZeroPointEnergyModuleBlockEntity::onSheepTick);
        NeoForge.EVENT_BUS.register(com.jax3.barelyfunctionalcontraptions.sheep.blocks.CrateEvents.class);
        NeoForge.EVENT_BUS.register(com.jax3.barelyfunctionalcontraptions.sheep.blocks.SheepAttractorBlock.class);
        NeoForge.EVENT_BUS.register(com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepStatsEvents.class);
        NeoForge.EVENT_BUS.register(com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepTrailEvents.class);
        NeoForge.EVENT_BUS.register(com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepFeatureEvents.class);
        NeoForge.EVENT_BUS.register(com.jax3.barelyfunctionalcontraptions.sheep.entity.ExplosiveSheep.class);
        NeoForge.EVENT_BUS.register(com.jax3.barelyfunctionalcontraptions.sheep.entity.EnergySheep.class);
        NeoForge.EVENT_BUS.register(com.jax3.barelyfunctionalcontraptions.sheep.entity.MagnetSheep.class);
        NeoForge.EVENT_BUS.register(com.jax3.barelyfunctionalcontraptions.sheep.command.ResourcefulSheepCommand.class);
        NeoForge.EVENT_BUS.register(com.jax3.barelyfunctionalcontraptions.mycelial.item.WrenchDismantling.class);

        // GameTests and the screenshot harness are dev tools: released jars leave them out (see build.gradle).
        if (!net.neoforged.fml.loading.FMLEnvironment.isProduction()) {
            devOnly("gametest.DevGameTests", "register", IEventBus.class, modBus);
        }
    }

    /** Calls a dev-only class by name, so production code never refers to the classes the released jar leaves out. */
    public static void devOnly(String className, String method, Class<?> argType, Object arg) {
        try {
            Class<?> type = Class.forName("com.jax3.barelyfunctionalcontraptions." + className);
            if (argType == null) type.getMethod(method).invoke(null);
            else type.getMethod(method, argType).invoke(null, arg);
        } catch (ReflectiveOperationException e) {
            LOGGER.warn("Dev-only {} is not available", className, e);
        }
    }

    /** The one way to build an id in this mod's namespace. */
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
