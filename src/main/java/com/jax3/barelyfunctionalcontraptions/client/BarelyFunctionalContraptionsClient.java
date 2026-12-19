package com.jax3.barelyfunctionalcontraptions.client;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.client.screen.MycelialGeneratorScreen;
import com.jax3.barelyfunctionalcontraptions.client.*;
import com.jax3.barelyfunctionalcontraptions.compat.McClient;
import com.jax3.barelyfunctionalcontraptions.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.entity.SheepInfusion;
import com.jax3.barelyfunctionalcontraptions.entity.SheepInfusionEvents;
import com.jax3.barelyfunctionalcontraptions.recipe.SeparationLookup;
import com.jax3.barelyfunctionalcontraptions.registry.ModAttachments;
import com.jax3.barelyfunctionalcontraptions.registry.ModMenus;
import com.jax3.barelyfunctionalcontraptions.registry.ModTags;
import com.jax3.barelyfunctionalcontraptions.resource.SheepResourceRegistry;
import java.util.Map;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.SheepRenderer;
import net.minecraft.client.renderer.entity.state.SheepRenderState;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.crafting.RecipeMap;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Client-only entry point: screens, renderers, models, tints and tooltips. Never loaded on a dedicated server. */
@Mod(value = BarelyFunctionalContraptions.MOD_ID, dist = Dist.CLIENT)
public final class BarelyFunctionalContraptionsClient {
    public BarelyFunctionalContraptionsClient(IEventBus modBus, ModContainer container) {
        // One config screen for both of the mod's config files (synced and client).
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modBus.addListener(BarelyFunctionalContraptionsClient::registerScreens);
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterBlockStateModels event) -> {
            event.registerModel(EnergyCubeModel.CUBE.type(), EnergyCubeModel.Unbaked.MAP_CODEC);
            event.registerModel(EnergyCubeModel.TANK.type(), EnergyCubeModel.Unbaked.TANK_CODEC);
            event.registerModel(WoolBaleModel.TYPE, WoolBaleModel.Unbaked.MAP_CODEC);
        });
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterSpriteSourcesEvent event) ->
                event.register(BlockWoolSprites.TYPE, BlockWoolSprites.MAP_CODEC));
        modBus.addListener(BarelyFunctionalContraptionsClient::registerTintSources);
        modBus.addListener((RegisterColorHandlersEvent.BlockTintSources event) -> event.register(
                java.util.List.of(WoolBaleTint.INSTANCE, WoolBaleTint.SECOND), com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.WOOL_BALE.get()));
        modBus.addListener((RegisterColorHandlersEvent.BlockTintSources event) -> event.register(
                java.util.List.of(CrateLiningTint.INSTANCE), com.jax3.barelyfunctionalcontraptions.registry.ModBlocks.CRATE.get()));
        modBus.addListener(BarelyFunctionalContraptionsClient::registerRenderStateModifiers);
        modBus.addListener(BarelyFunctionalContraptionsClient::addLayers);
        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> {
            event.registerLayerDefinition(SheepExtrasModel.LAYER, SheepExtrasModel::createLayer);
            event.registerLayerDefinition(SheepSkullsModel.LAYER, SheepSkullsModel::createLayer);
            event.registerLayerDefinition(SheepSkullFaceModel.LAYER, SheepSkullFaceModel::createLayer);
            event.registerLayerDefinition(PlayerSkinSheepModel.WIDE, () -> PlayerSkinSheepModel.createLayer(false));
            event.registerLayerDefinition(PlayerSkinSheepModel.SLIM, () -> PlayerSkinSheepModel.createLayer(true));
            event.registerLayerDefinition(InfusedWoolLayer.BONES_LAYER, InfusedWoolLayer::createBonesLayer);
        });
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
            event.registerBlockEntityRenderer(
                    com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities.ZERO_POINT_ENERGY_MODULE.get(), context -> new ZeroPointBeamRenderer());
            event.registerBlockEntityRenderer(
                    com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities.FLUID_TANK.get(), context -> new FluidTankRenderer());
            event.registerBlockEntityRenderer(
                    com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities.ENERGY_METER.get(), context -> new EnergyMeterRenderer());
            event.registerBlockEntityRenderer(
                    com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities.AUTOMATIC_SHEARS.get(), context -> new AreaOutlineRenderer<>());
            event.registerBlockEntityRenderer(
                    com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities.BLAZE_FURNACE.get(), context -> new AreaOutlineRenderer<>());
            event.registerBlockEntityRenderer(
                    com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities.INFUSION_ALTAR.get(), context -> new AreaOutlineRenderer<>());
            event.registerBlockEntityRenderer(
                    com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities.CHILLER.get(), context -> new AreaOutlineRenderer<>());
            event.registerBlockEntityRenderer(
                    com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities.THERMAL_REACTION_CHAMBER.get(), context -> new AreaOutlineRenderer<>());
            event.registerBlockEntityRenderer(
                    com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities.ECHO_CHAMBER.get(), context -> new AreaOutlineRenderer<>());
            event.registerBlockEntityRenderer(
                    com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities.STATIC_GENERATOR.get(), context -> new AreaOutlineRenderer<>());
            event.registerBlockEntityRenderer(
                    com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities.GRASS_SEEDER.get(), context -> new AreaOutlineRenderer<>());
            event.registerBlockEntityRenderer(
                    com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities.IMPLOSION_CHAMBER.get(), context -> new AreaOutlineRenderer<>());
            event.registerBlockEntityRenderer(
                    com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities.HERD_COUNTER.get(), context -> new HerdCounterRenderer());
            event.registerBlockEntityRenderer(
                    com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities.STATUS_PANEL.get(), context -> new StatusPanelRenderer());
            event.registerBlockEntityRenderer(
                    com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities.CRATE.get(), context -> new CrateRenderer());
            event.registerBlockEntityRenderer(
                    com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities.CRATE_CONTROLLER.get(), context -> new CrateControllerRenderer());
            event.registerBlockEntityRenderer(
                    com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities.FLEECE_TRAWLER.get(), context -> new AreaOutlineRenderer<>());
            event.registerBlockEntityRenderer(
                    com.jax3.barelyfunctionalcontraptions.registry.ModBlockEntities.TIDAL_BASIN.get(), context -> new AreaOutlineRenderer<>());
        });

        NeoForge.EVENT_BUS.addListener(BarelyFunctionalContraptionsClient::onRecipesReceived);
        NeoForge.EVENT_BUS.addListener(BarelyFunctionalContraptionsClient::onLoggingOut);
        NeoForge.EVENT_BUS.addListener(BarelyFunctionalContraptionsClient::onEntityTick);
        NeoForge.EVENT_BUS.addListener(BarelyFunctionalContraptionsClient::onItemTooltip);
        NeoForge.EVENT_BUS.register(CreativeTabSections.class);
        NeoForge.EVENT_BUS.register(TreadmillWalkAnimation.class);

        com.jax3.barelyfunctionalcontraptions.blockentity.ZeroPointEnergyModuleBlockEntity.clientTickHandler = ZeroPointHumSound::tick;
        com.jax3.barelyfunctionalcontraptions.blockentity.CrateBlockEntity.clientLiningWarmer = CrateLiningTint::colourOf;
        com.jax3.barelyfunctionalcontraptions.item.GuideBookItem.openGuide = () -> McClient.setScreen(net.minecraft.client.Minecraft.getInstance(), new GuideScreen());
        if (Boolean.getBoolean("barelyfunctionalcontraptions.screenshotHarness")) {
            BarelyFunctionalContraptions.devOnly("client.harness.DevScreenshotHarness", "registerIfEnabled", null, null);
        }
    }

    private static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.MYCELIAL_GENERATOR.get(), MycelialGeneratorScreen::new);
        event.register(ModMenus.MECHANICAL_SEPARATOR.get(), MechanicalSeparatorScreen::new);
        event.register(ModMenus.AUTOMATIC_SHEARS.get(), AutomaticShearsScreen::new);
        event.register(ModMenus.FLUID_RESERVOIR.get(), FluidReservoirScreen::new);
        event.register(ModMenus.HUME_ENERGY_CUBE.get(), EnergyCubeScreen::new);
        event.register(ModMenus.FLUID_TANK.get(), FluidTankScreen::new);
        event.register(ModMenus.ZERO_POINT_ENERGY_MODULE.get(), ZeroPointModuleScreen::new);
        event.register(ModMenus.PIPE_FILTER.get(), PipeFilterScreen::new);
        event.register(ModMenus.BLAZE_FURNACE.get(), BlazeFurnaceScreen::new);
        event.register(ModMenus.CHILLER.get(), ChillerScreen::new);
        event.register(ModMenus.FLEECE_TRAWLER.get(), FleeceTrawlerScreen::new);
        event.register(ModMenus.TIDAL_BASIN.get(), TidalBasinScreen::new);
        event.register(ModMenus.SHEEP_TREADMILL.get(), SheepTreadmillScreen::new);
        event.register(ModMenus.THERMAL_REACTION_CHAMBER.get(), ThermalReactionChamberScreen::new);
        event.register(ModMenus.ECHO_CHAMBER.get(), EchoChamberScreen::new);
        event.register(ModMenus.HUME_FIELD_GENERATOR.get(), HumeFieldGeneratorScreen::new);
        event.register(ModMenus.STATIC_GENERATOR.get(), StaticGeneratorScreen::new);
        event.register(ModMenus.GRASS_SEEDER.get(), GrassSeederScreen::new);
        event.register(ModMenus.IMPLOSION_CHAMBER.get(), ImplosionChamberScreen::new);
        event.register(ModMenus.HERD_COUNTER.get(), HerdCounterScreen::new);
        event.register(ModMenus.STATUS_PANEL.get(), StatusPanelScreen::new);
        event.register(ModMenus.CRATE_CONTROLLER.get(), CrateControllerScreen::new);
        event.register(ModMenus.WOOL_PACKER.get(), WoolPackerScreen::new);
        event.register(ModMenus.INFUSION_ALTAR.get(), InfusionAltarScreen::new);
    }

    private static void registerTintSources(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(BarelyFunctionalContraptions.id("resource_wool"), ResourceWoolTintSource.MAP_CODEC);
    }

    private static void registerRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.<Sheep, SheepRenderState>registerEntityModifier(SheepRenderer.class, (sheep, state) -> {
            PlayerSkinSheepLayer.extract(sheep, state);
            InfusedWoolLayer.extract(sheep, state);
            GlitchSheepLook.extract(sheep, state);
        });
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void addLayers(EntityRenderersEvent.AddLayers event) {
        // Vanilla sheep plus any modded entity whose renderer extends SheepRenderer.
        for (EntityType<?> type : event.getEntityTypes()) {
            EntityRenderer<?, ?> renderer = event.getRenderer((EntityType) type);
            if (renderer instanceof SheepRenderer sheepRenderer) {
                sheepRenderer.addLayer(new PlayerSkinSheepLayer(sheepRenderer, event.getEntityModels()));
                sheepRenderer.addLayer(new InfusedWoolLayer(sheepRenderer, event.getEntityModels()));
            }
        }
    }

    private static void onRecipesReceived(RecipesReceivedEvent event) {
        RecipeMap map = event.getRecipeMap();
        SeparationLookup.setClientRecipes(map);
    }

    private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        CrateLiningTint.clear();
        BlockWoolTextures.clear();
        SheepResourceRegistry.setClient(new SheepResourceRegistry(Map.of()));
        SeparationLookup.setClientRecipes(RecipeMap.EMPTY);
    }

    private static void onItemTooltip(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent event) {
        // Machines with a front explain the Shift-to-reverse placement.
        var held = event.getItemStack();
        if (held.is(com.jax3.barelyfunctionalcontraptions.registry.ModItems.MYCELIAL_GENERATOR.get())
                || held.is(com.jax3.barelyfunctionalcontraptions.registry.ModItems.MECHANICAL_SEPARATOR.get())
                || held.is(com.jax3.barelyfunctionalcontraptions.registry.ModItems.AUTOMATIC_SHEARS.get())) {
            event.getToolTip().add(net.minecraft.network.chat.Component.translatable("tooltip.barelyfunctionalcontraptions.shift_place")
                    .withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
        }
        // A broken Wool-Lined Crate: what's still in it.
        var crate = event.getItemStack().get(com.jax3.barelyfunctionalcontraptions.registry.ModDataComponents.CRATE_CONTENTS.get());
        if (crate != null) {
            var lines = event.getToolTip();
            int at = Math.min(1, lines.size());
            if (crate.count() > 0) {
                lines.add(at++, net.minecraft.network.chat.Component.translatable("tooltip.barelyfunctionalcontraptions.crate.holds",
                        String.format(java.util.Locale.ROOT, "%,d", crate.count()), crate.item().getHoverName()).withStyle(net.minecraft.ChatFormatting.GOLD));
            }
            if (crate.locked()) {
                lines.add(at++, net.minecraft.network.chat.Component.translatable("tooltip.barelyfunctionalcontraptions.crate.locked",
                        crate.item().getHoverName()).withStyle(net.minecraft.ChatFormatting.GRAY));
            }
            if (crate.bales() > 0) {
                lines.add(at, net.minecraft.network.chat.Component.translatable("tooltip.barelyfunctionalcontraptions.crate.bales", crate.bales())
                        .withStyle(net.minecraft.ChatFormatting.GRAY));
            }
        }
        if (event.getItemStack().is(com.jax3.barelyfunctionalcontraptions.registry.ModItems.CREATIVE_GENERATOR.get())) {
            event.getToolTip().add(1, net.minecraft.network.chat.Component.translatable("tooltip.barelyfunctionalcontraptions.creative_generator")
                    .withStyle(net.minecraft.ChatFormatting.GRAY));
        }
        if (event.getItemStack().is(com.jax3.barelyfunctionalcontraptions.registry.ModItems.HUME_FIELD_GENERATOR.get())) {
            event.getToolTip().add(1, net.minecraft.network.chat.Component.translatable("tooltip.barelyfunctionalcontraptions.hume_field_generator")
                    .withStyle(net.minecraft.ChatFormatting.GRAY));
        }
        // A machine item carrying upgrade cards (broken or picked up with them in) lists them.
        var upgrades = event.getItemStack().get(com.jax3.barelyfunctionalcontraptions.registry.ModDataComponents.MACHINE_UPGRADES.get());
        if (upgrades != null) {
            var names = upgrades.nonEmptyItemCopyStream().map(card -> card.getHoverName().getString()).toList();
            if (!names.isEmpty()) {
                event.getToolTip().add(Math.min(1, event.getToolTip().size()), net.minecraft.network.chat.Component.translatable(
                        "tooltip.barelyfunctionalcontraptions.machine_upgrades", String.join(", ", names)).withStyle(net.minecraft.ChatFormatting.AQUA));
            }
        }
        for (var tipped : java.util.List.of(com.jax3.barelyfunctionalcontraptions.registry.ModItems.STATIC_GENERATOR,
                com.jax3.barelyfunctionalcontraptions.registry.ModItems.COPPER_COMB,
                com.jax3.barelyfunctionalcontraptions.registry.ModItems.GRASS_SEEDER,
                com.jax3.barelyfunctionalcontraptions.registry.ModItems.IMPLOSION_CHAMBER,
                com.jax3.barelyfunctionalcontraptions.registry.ModItems.HERD_COUNTER,
                com.jax3.barelyfunctionalcontraptions.registry.ModItems.STATUS_PANEL,
                com.jax3.barelyfunctionalcontraptions.registry.ModItems.CRATE,
                com.jax3.barelyfunctionalcontraptions.registry.ModItems.BLUE_STEEL,
                com.jax3.barelyfunctionalcontraptions.registry.ModItems.BLUE_STEEL_BLOCK,
                com.jax3.barelyfunctionalcontraptions.registry.ModItems.CRATE_CONTROLLER,
                com.jax3.barelyfunctionalcontraptions.registry.ModItems.FLEECE_TRAWLER,
                com.jax3.barelyfunctionalcontraptions.registry.ModItems.TIDAL_BASIN,
                com.jax3.barelyfunctionalcontraptions.registry.ModItems.TIDE_CORE,
                com.jax3.barelyfunctionalcontraptions.registry.ModItems.CRATE_STRAP,
                com.jax3.barelyfunctionalcontraptions.registry.ModItems.UPGRADE_BASE)) {
            if (event.getItemStack().is(tipped.get())) {
                event.getToolTip().add(1, net.minecraft.network.chat.Component.translatable("tooltip.barelyfunctionalcontraptions." + tipped.getId().getPath())
                        .withStyle(net.minecraft.ChatFormatting.GRAY));
            }
        }
        if (event.getItemStack().is(com.jax3.barelyfunctionalcontraptions.registry.ModItems.ECHO_CHAMBER.get())) {
            event.getToolTip().add(1, net.minecraft.network.chat.Component.translatable("tooltip.barelyfunctionalcontraptions.echo_chamber")
                    .withStyle(net.minecraft.ChatFormatting.GRAY));
        }
        if (event.getItemStack().is(com.jax3.barelyfunctionalcontraptions.registry.ModItems.ZERO_POINT_ENERGY_MODULE.get())) {
            event.getToolTip().add(1, net.minecraft.network.chat.Component.translatable("tooltip.barelyfunctionalcontraptions.zero_point_energy_module")
                    .withStyle(net.minecraft.ChatFormatting.GRAY));
        }
        if (event.getItemStack().is(com.jax3.barelyfunctionalcontraptions.registry.ModItems.ENERGY_CABLE.get())) {
            event.getToolTip().add(1, net.minecraft.network.chat.Component.translatable("tooltip.barelyfunctionalcontraptions.energy_cable",
                    String.format(java.util.Locale.ROOT, "%,d", com.jax3.barelyfunctionalcontraptions.blockentity.CableNetwork.transferRate()))
                    .withStyle(net.minecraft.ChatFormatting.GRAY));
        }
        for (var item : java.util.List.of(com.jax3.barelyfunctionalcontraptions.registry.ModItems.GLOW_PANEL,
                com.jax3.barelyfunctionalcontraptions.registry.ModItems.BLAZE_FURNACE, com.jax3.barelyfunctionalcontraptions.registry.ModItems.CHILLER,
                com.jax3.barelyfunctionalcontraptions.registry.ModItems.SHEEP_TREADMILL,
                com.jax3.barelyfunctionalcontraptions.registry.ModItems.SHEEP_ATTRACTOR,
                com.jax3.barelyfunctionalcontraptions.registry.ModItems.THERMAL_REACTION_CHAMBER)) {
            if (event.getItemStack().is(item.get())) {
                event.getToolTip().add(1, net.minecraft.network.chat.Component.translatable("tooltip.barelyfunctionalcontraptions." + item.getId().getPath())
                        .withStyle(net.minecraft.ChatFormatting.GRAY));
            }
        }
        if (event.getItemStack().is(com.jax3.barelyfunctionalcontraptions.registry.ModItems.CONTRAPTIONS_MANUAL.get())) {
            event.getToolTip().add(1, net.minecraft.network.chat.Component.translatable("tooltip.barelyfunctionalcontraptions.contraptions_manual")
                    .withStyle(net.minecraft.ChatFormatting.GRAY));
        }
        if (event.getItemStack().is(com.jax3.barelyfunctionalcontraptions.registry.ModItems.ENERGY_METER.get())) {
            event.getToolTip().add(1, net.minecraft.network.chat.Component.translatable("tooltip.barelyfunctionalcontraptions.energy_meter")
                    .withStyle(net.minecraft.ChatFormatting.GRAY));
        }
        if (event.getItemStack().is(com.jax3.barelyfunctionalcontraptions.registry.ModItems.FLUID_PIPE.get())) {
            event.getToolTip().add(1, net.minecraft.network.chat.Component.translatable("tooltip.barelyfunctionalcontraptions.fluid_pipe",
                    String.format(java.util.Locale.ROOT, "%,d", com.jax3.barelyfunctionalcontraptions.blockentity.PipeKind.FLUID.transferRate()))
                    .withStyle(net.minecraft.ChatFormatting.GRAY));
        }
        if (event.getItemStack().is(com.jax3.barelyfunctionalcontraptions.registry.ModItems.ITEM_PIPE.get())) {
            event.getToolTip().add(1, net.minecraft.network.chat.Component.translatable("tooltip.barelyfunctionalcontraptions.item_pipe",
                    String.format(java.util.Locale.ROOT, "%,d", com.jax3.barelyfunctionalcontraptions.blockentity.PipeKind.ITEM.transferRate()))
                    .withStyle(net.minecraft.ChatFormatting.GRAY));
        }
        if (event.getItemStack().is(com.jax3.barelyfunctionalcontraptions.registry.ModItems.FLUID_TANK.get())) {
            event.getToolTip().add(1, net.minecraft.network.chat.Component.translatable("tooltip.barelyfunctionalcontraptions.fluid_tank")
                    .withStyle(net.minecraft.ChatFormatting.GRAY));
            var fluid = event.getItemStack().get(com.jax3.barelyfunctionalcontraptions.registry.ModDataComponents.FLUID_CONTENTS.get());
            if (fluid != null && !fluid.isEmpty()) {
                var stack = fluid.copy();
                event.getToolTip().add(2, net.minecraft.network.chat.Component.translatable("tooltip.barelyfunctionalcontraptions.fluid_tank.stored",
                        String.format(java.util.Locale.ROOT, "%,d", stack.getAmount()), stack.getHoverName()).withStyle(net.minecraft.ChatFormatting.AQUA));
            }
        }
        if (event.getItemStack().is(com.jax3.barelyfunctionalcontraptions.registry.ModItems.HUME_ENERGY_CUBE.get())) {
            event.getToolTip().add(1, net.minecraft.network.chat.Component.translatable("tooltip.barelyfunctionalcontraptions.hume_energy_cube")
                    .withStyle(net.minecraft.ChatFormatting.GRAY));
            var contents = event.getItemStack().get(com.jax3.barelyfunctionalcontraptions.registry.ModDataComponents.MACHINE_CONTENTS.get());
            if (contents != null && contents.energy() > 0) {
                event.getToolTip().add(2, net.minecraft.network.chat.Component.translatable("tooltip.barelyfunctionalcontraptions.hume_energy_cube.stored",
                        String.format(java.util.Locale.ROOT, "%,d", contents.energy())).withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE));
            }
        }
        if (event.getItemStack().is(com.jax3.barelyfunctionalcontraptions.registry.ModItems.FLUID_RESERVOIR.get())) {
            event.getToolTip().add(1, net.minecraft.network.chat.Component.translatable("tooltip.barelyfunctionalcontraptions.fluid_reservoir")
                    .withStyle(net.minecraft.ChatFormatting.GRAY));
        }
        if (event.getItemStack().is(com.jax3.barelyfunctionalcontraptions.registry.ModItems.FUNCTIONAL_MACHINE_BLOCK.get())) {
            event.getToolTip().add(1, net.minecraft.network.chat.Component.translatable("tooltip.barelyfunctionalcontraptions.functional_machine_block")
                    .withStyle(net.minecraft.ChatFormatting.GRAY));
        }
        if (event.getItemStack().is(com.jax3.barelyfunctionalcontraptions.registry.ModItems.AUTOMATIC_SHEARS.get())) {
            event.getToolTip().add(1, net.minecraft.network.chat.Component.translatable("tooltip.barelyfunctionalcontraptions.automatic_shears")
                    .withStyle(net.minecraft.ChatFormatting.GRAY));
        }
    }

    /** Occasional resource-coloured particles around infused sheep that still have wool. */
    private static void onEntityTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (!entity.level().isClientSide() || !(entity instanceof LivingEntity living)) return;
        if (!entity.hasData(ModAttachments.SHEEP_INFUSION) || !ModTags.isInfusable(entity)) return;
        if (!ModConfigs.getBool(ModConfigs.CLIENT.ambientParticles) || entity.tickCount % 10 != 0) return;
        if (entity.isInvisible() || living.getRandom().nextInt(4) != 0) return;
        if (entity instanceof Sheep sheep && sheep.isSheared()) return;
        SheepInfusion infusion = entity.getData(ModAttachments.SHEEP_INFUSION);
        if (!infusion.isInfused()) return;
        SheepInfusionEvents.getInfusedResource(entity).ifPresent(resource -> entity.level().addParticle(
                new DustParticleOptions(resource.accentColor(), 0.7F),
                entity.getRandomX(0.6), entity.getY() + entity.getBbHeight() * (0.55 + living.getRandom().nextDouble() * 0.4), entity.getRandomZ(0.6),
                0, 0.01, 0));
    }
}
