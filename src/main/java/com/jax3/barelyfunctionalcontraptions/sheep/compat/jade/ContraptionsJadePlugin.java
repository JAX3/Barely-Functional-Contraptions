package com.jax3.barelyfunctionalcontraptions.sheep.compat.jade;

import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.MechanicalSeparatorBlockEntity;
import com.jax3.barelyfunctionalcontraptions.sheep.blocks.MechanicalSeparatorBlock;
import net.minecraft.world.entity.LivingEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * Jade integration (optional: only loaded by Jade through {@link WailaPlugin}, so the mod runs without Jade).
 *
 * <ul>
 *     <li><b>Sheep</b> (any {@code #barelyfunctionalcontraptions:infusable} mob): infused resource, shearings left, cooldown.</li>
 *     <li><b>Mechanical Separator</b>: Jade's progress arrow plus the machine status and FE/t. Stored energy and the
 *     inventory are shown by Jade's built-in support for NeoForge's energy and item capabilities.</li>
 * </ul>
 * The Mycelial Generator's parts come from {@code MycelialJade}. Each part can be toggled in Jade's settings
 * (Plugins &gt; Barely Functional Contraptions).
 */
@WailaPlugin
public class ContraptionsJadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(SeparatorStatusDataProvider.INSTANCE, MechanicalSeparatorBlockEntity.class);
        registration.registerProgress(SeparatorProgressProvider.INSTANCE, MechanicalSeparatorBlockEntity.class);
        registration.registerBlockDataProvider(EnergyCableDataProvider.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EnergyCableBlockEntity.class);
        registration.registerBlockDataProvider(PipeDataProvider.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.PipeBlockEntity.class);
        registration.registerBlockDataProvider(SheepTreadmillProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.SheepTreadmillBlockEntity.class);
        registration.registerBlockDataProvider(FluidReservoirProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.FluidReservoirBlockEntity.class);
        registration.registerBlockDataProvider(GlowPanelProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.GlowPanelBlockEntity.class);
        registration.registerBlockDataProvider(BlazeFurnaceProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.BlazeFurnaceBlockEntity.class);
        registration.registerBlockDataProvider(InfusionAltarProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.InfusionAltarBlockEntity.class);
        registration.registerBlockDataProvider(WoolPackerProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.WoolPackerBlockEntity.class);
        // The upgrade cards in any machine that takes them.
        registration.registerBlockDataProvider(UpgradesProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.MechanicalSeparatorBlockEntity.class);
        registration.registerBlockDataProvider(UpgradesProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.WoolPackerBlockEntity.class);
        registration.registerBlockDataProvider(UpgradesProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.InfusionAltarBlockEntity.class);
        registration.registerBlockDataProvider(UpgradesProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.AutomaticShearsBlockEntity.class);
        registration.registerBlockDataProvider(UpgradesProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ChillerBlockEntity.class);
        registration.registerBlockDataProvider(EnergyMeterProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EnergyMeterBlockEntity.class);
        registration.registerBlockDataProvider(ThermalReactionChamberProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ThermalReactionChamberBlockEntity.class);
        registration.registerBlockDataProvider(EchoChamberProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.EchoChamberBlockEntity.class);
        registration.registerBlockDataProvider(HumeFieldGeneratorProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.HumeFieldGeneratorBlockEntity.class);
        registration.registerBlockDataProvider(StaticGeneratorProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StaticGeneratorBlockEntity.class);
        registration.registerBlockDataProvider(StatusPanelProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.StatusPanelBlockEntity.class);
        registration.registerBlockDataProvider(HerdCounterProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.HerdCounterBlockEntity.class);
        registration.registerBlockDataProvider(GrassSeederProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.GrassSeederBlockEntity.class);
        registration.registerBlockDataProvider(ImplosionChamberProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ImplosionChamberBlockEntity.class);
        registration.registerEntityDataProvider(ThermalFatigueProvider.Server.INSTANCE, net.minecraft.world.entity.animal.sheep.Sheep.class);
        com.jax3.barelyfunctionalcontraptions.mycelial.compat.jade.MycelialJade.register(registration);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerEntityComponent(SheepInfusionProvider.INSTANCE, LivingEntity.class);
        registration.registerBlockComponent(SeparatorStatusProvider.INSTANCE, MechanicalSeparatorBlock.class);
        registration.registerProgressClient(SeparatorProgressProvider.INSTANCE);
        registration.registerBlockComponent(ZeroPointModuleProvider.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.ZeroPointEnergyModuleBlock.class);
        registration.registerBlockComponent(EnergyCableProvider.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.EnergyCableBlock.class);
        registration.registerBlockComponent(PipeProvider.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.FluidPipeBlock.class);
        registration.registerBlockComponent(PipeProvider.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.ItemPipeBlock.class);
        registration.registerBlockComponent(SheepTreadmillProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.SheepTreadmillBlock.class);
        registration.registerBlockComponent(FluidReservoirProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.FluidReservoirBlock.class);
        registration.registerBlockComponent(GlowPanelProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.GlowPanelBlock.class);
        registration.registerBlockComponent(BlazeFurnaceProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.BlazeFurnaceBlock.class);
        registration.registerBlockComponent(InfusionAltarProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.InfusionAltarBlock.class);
        registration.registerBlockComponent(WoolPackerProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.WoolPackerBlock.class);
        registration.registerBlockComponent(UpgradesProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.MechanicalSeparatorBlock.class);
        registration.registerBlockComponent(UpgradesProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.WoolPackerBlock.class);
        registration.registerBlockComponent(UpgradesProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.InfusionAltarBlock.class);
        registration.registerBlockComponent(UpgradesProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.AutomaticShearsBlock.class);
        registration.registerBlockComponent(UpgradesProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.ChillerBlock.class);
        registration.registerBlockComponent(EnergyMeterProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.EnergyMeterBlock.class);
        registration.registerBlockComponent(SheepAttractorProvider.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.SheepAttractorBlock.class);
        registration.registerBlockComponent(ThermalReactionChamberProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.ThermalReactionChamberBlock.class);
        registration.registerBlockComponent(EchoChamberProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.EchoChamberBlock.class);
        EchoChamberProvider.redirect(registration);
        registration.registerBlockComponent(HumeFieldGeneratorProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.HumeFieldGeneratorBlock.class);
        HumeFieldGeneratorProvider.redirect(registration);
        registration.registerBlockComponent(StaticGeneratorProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.StaticGeneratorBlock.class);
        StaticGeneratorProvider.redirect(registration);
        registration.registerBlockComponent(StatusPanelProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.StatusPanelBlock.class);
        registration.registerBlockComponent(CrateProvider.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.CrateBlock.class);
        registration.registerBlockComponent(FleeceTrawlerProvider.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.FleeceTrawlerBlock.class);
        registration.registerBlockComponent(CrateControllerProvider.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.CrateControllerBlock.class);
        registration.registerBlockComponent(HerdCounterProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.HerdCounterBlock.class);
        registration.registerBlockComponent(GrassSeederProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.GrassSeederBlock.class);
        registration.registerBlockComponent(ImplosionChamberProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.sheep.blocks.ImplosionChamberBlock.class);
        registration.registerEntityComponent(ThermalFatigueProvider.Client.INSTANCE, net.minecraft.world.entity.animal.sheep.Sheep.class);
        com.jax3.barelyfunctionalcontraptions.mycelial.compat.jade.MycelialJade.registerClient(registration);
    }
}
