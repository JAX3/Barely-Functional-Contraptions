package com.jax3.barelyfunctionalcontraptions.sheep;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.sheep.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.sheep.entity.SheepInfusionEvents;
import com.jax3.barelyfunctionalcontraptions.sheep.network.ModNetwork;
import com.jax3.barelyfunctionalcontraptions.sheep.registry.ModAttachments;
import com.jax3.barelyfunctionalcontraptions.sheep.registry.ModBlockEntities;
import com.jax3.barelyfunctionalcontraptions.sheep.registry.ModBlocks;
import com.jax3.barelyfunctionalcontraptions.sheep.registry.ModCapabilities;
import com.jax3.barelyfunctionalcontraptions.sheep.registry.ModDataComponents;
import com.jax3.barelyfunctionalcontraptions.sheep.registry.ModItems;
import com.jax3.barelyfunctionalcontraptions.sheep.registry.ModLootModifiers;
import com.jax3.barelyfunctionalcontraptions.sheep.registry.ModMenus;
import com.jax3.barelyfunctionalcontraptions.sheep.registry.ModRecipes;
import com.jax3.barelyfunctionalcontraptions.sheep.resource.SheepResourceManager;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

/**
 * Resourceful Sheep module of Barely Functional Contraptions.
 *
 * <p>Everything gameplay related is registered from here on the mod event bus; game-bus listeners live in
 * {@link SheepInfusionEvents} and {@link SheepResourceManager}. Client-only code is registered from
 * {@code ResourcefulSheepClient}, which is a separate {@code @Mod(dist = CLIENT)} entry point so that dedicated
 * servers never load client classes.</p>
 */
public final class ResourcefulSheep {
    public static final String MOD_ID = BarelyFunctionalContraptions.MOD_ID;
    public static final Logger LOGGER = LogUtils.getLogger();

    private ResourcefulSheep() {}

    public static void init(IEventBus modBus, ModContainer container) {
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
        com.jax3.barelyfunctionalcontraptions.sheep.registry.ModSounds.REGISTER.register(modBus);

        modBus.addListener(ModCapabilities::register);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(com.jax3.barelyfunctionalcontraptions.sheep.registry.ModAdvancements::onLivingDeath);
        modBus.addListener(ModNetwork::register);


        container.registerConfig(com.jax3.barelyfunctionalcontraptions.compat.Mc.SYNCED_CONFIG, ModConfigs.SERVER_SPEC, BarelyFunctionalContraptions.MOD_ID + "-sheep-synced.toml");
        container.registerConfig(ModConfig.Type.CLIENT, ModConfigs.CLIENT_SPEC, BarelyFunctionalContraptions.MOD_ID + "-sheep-client.toml");
        modBus.addListener((net.neoforged.fml.event.config.ModConfigEvent.Loading event) -> {
            if (event.getConfig().getSpec() == ModConfigs.SERVER_SPEC) ModConfigs.migrate();
        });

        NeoForge.EVENT_BUS.register(SheepResourceManager.Events.class);
        NeoForge.EVENT_BUS.register(com.jax3.barelyfunctionalcontraptions.sheep.furnace.FurnaceHeatManager.Events.class);
        modBus.addListener((net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent event) ->
                event.register(com.jax3.barelyfunctionalcontraptions.sheep.furnace.FurnaceBoostDataMap.TYPE));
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
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
