package com.jax3.barelyfunctionalcontraptions.compat.jade;

import com.jax3.barelyfunctionalcontraptions.blockentity.MechanicalSeparatorBlockEntity;
import com.jax3.barelyfunctionalcontraptions.block.MechanicalSeparatorBlock;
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
        registration.registerBlockDataProvider(EnergyCableDataProvider.INSTANCE, com.jax3.barelyfunctionalcontraptions.blockentity.EnergyCableBlockEntity.class);
        registration.registerBlockDataProvider(PipeDataProvider.INSTANCE, com.jax3.barelyfunctionalcontraptions.blockentity.PipeBlockEntity.class);
        registration.registerBlockDataProvider(SheepTreadmillProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.blockentity.SheepTreadmillBlockEntity.class);
        registration.registerBlockDataProvider(FluidReservoirProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.blockentity.FluidReservoirBlockEntity.class);
        registration.registerBlockDataProvider(GlowPanelProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.blockentity.GlowPanelBlockEntity.class);
        registration.registerBlockDataProvider(BlazeFurnaceProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.blockentity.BlazeFurnaceBlockEntity.class);
        registration.registerBlockDataProvider(InfusionAltarProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.blockentity.InfusionAltarBlockEntity.class);
        registration.registerBlockDataProvider(WoolPackerProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.blockentity.WoolPackerBlockEntity.class);
        // The upgrade cards in any machine that takes them.
        registration.registerBlockDataProvider(UpgradesProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.blockentity.MechanicalSeparatorBlockEntity.class);
        registration.registerBlockDataProvider(UpgradesProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.blockentity.WoolPackerBlockEntity.class);
        registration.registerBlockDataProvider(UpgradesProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.blockentity.InfusionAltarBlockEntity.class);
        registration.registerBlockDataProvider(UpgradesProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.blockentity.AutomaticShearsBlockEntity.class);
        registration.registerBlockDataProvider(UpgradesProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.blockentity.ChillerBlockEntity.class);
        registration.registerBlockDataProvider(EnergyMeterProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.blockentity.EnergyMeterBlockEntity.class);
        registration.registerBlockDataProvider(ThermalReactionChamberProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.blockentity.ThermalReactionChamberBlockEntity.class);
        registration.registerBlockDataProvider(EchoChamberProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.blockentity.EchoChamberBlockEntity.class);
        registration.registerBlockDataProvider(HumeFieldGeneratorProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.blockentity.HumeFieldGeneratorBlockEntity.class);
        registration.registerBlockDataProvider(StaticGeneratorProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.blockentity.StaticGeneratorBlockEntity.class);
        registration.registerBlockDataProvider(StatusPanelProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.blockentity.StatusPanelBlockEntity.class);
        registration.registerBlockDataProvider(HerdCounterProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.blockentity.HerdCounterBlockEntity.class);
        registration.registerBlockDataProvider(GrassSeederProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.blockentity.GrassSeederBlockEntity.class);
        registration.registerBlockDataProvider(ImplosionChamberProvider.Server.INSTANCE, com.jax3.barelyfunctionalcontraptions.blockentity.ImplosionChamberBlockEntity.class);
        registration.registerEntityDataProvider(ThermalFatigueProvider.Server.INSTANCE, net.minecraft.world.entity.animal.sheep.Sheep.class);
        com.jax3.barelyfunctionalcontraptions.compat.jade.MycelialJade.register(registration);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerEntityComponent(SheepInfusionProvider.INSTANCE, LivingEntity.class);
        registration.registerBlockComponent(SeparatorStatusProvider.INSTANCE, MechanicalSeparatorBlock.class);
        registration.registerProgressClient(SeparatorProgressProvider.INSTANCE);
        registration.registerBlockComponent(ZeroPointModuleProvider.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.ZeroPointEnergyModuleBlock.class);
        registration.registerBlockComponent(EnergyCableProvider.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.EnergyCableBlock.class);
        registration.registerBlockComponent(PipeProvider.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.FluidPipeBlock.class);
        registration.registerBlockComponent(PipeProvider.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.ItemPipeBlock.class);
        registration.registerBlockComponent(SheepTreadmillProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.SheepTreadmillBlock.class);
        registration.registerBlockComponent(FluidReservoirProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.FluidReservoirBlock.class);
        registration.registerBlockComponent(GlowPanelProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.GlowPanelBlock.class);
        registration.registerBlockComponent(BlazeFurnaceProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.BlazeFurnaceBlock.class);
        registration.registerBlockComponent(InfusionAltarProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.InfusionAltarBlock.class);
        registration.registerBlockComponent(WoolPackerProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.WoolPackerBlock.class);
        registration.registerBlockComponent(UpgradesProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.MechanicalSeparatorBlock.class);
        registration.registerBlockComponent(UpgradesProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.WoolPackerBlock.class);
        registration.registerBlockComponent(UpgradesProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.InfusionAltarBlock.class);
        registration.registerBlockComponent(UpgradesProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.AutomaticShearsBlock.class);
        registration.registerBlockComponent(UpgradesProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.ChillerBlock.class);
        registration.registerBlockComponent(EnergyMeterProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.EnergyMeterBlock.class);
        registration.registerBlockComponent(SheepAttractorProvider.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.SheepAttractorBlock.class);
        registration.registerBlockComponent(ThermalReactionChamberProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.ThermalReactionChamberBlock.class);
        registration.registerBlockComponent(EchoChamberProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.EchoChamberBlock.class);
        EchoChamberProvider.redirect(registration);
        registration.registerBlockComponent(HumeFieldGeneratorProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.HumeFieldGeneratorBlock.class);
        HumeFieldGeneratorProvider.redirect(registration);
        registration.registerBlockComponent(StaticGeneratorProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.StaticGeneratorBlock.class);
        StaticGeneratorProvider.redirect(registration);
        registration.registerBlockComponent(StatusPanelProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.StatusPanelBlock.class);
        registration.registerBlockComponent(CrateProvider.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.CrateBlock.class);
        registration.registerBlockComponent(FleeceTrawlerProvider.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.FleeceTrawlerBlock.class);
        registration.registerBlockComponent(TidalBasinProvider.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.TidalBasinBlock.class);
        registration.registerBlockComponent(CrateControllerProvider.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.CrateControllerBlock.class);
        registration.registerBlockComponent(HerdCounterProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.HerdCounterBlock.class);
        registration.registerBlockComponent(GrassSeederProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.GrassSeederBlock.class);
        registration.registerBlockComponent(ImplosionChamberProvider.Client.INSTANCE, com.jax3.barelyfunctionalcontraptions.block.ImplosionChamberBlock.class);
        registration.registerEntityComponent(ThermalFatigueProvider.Client.INSTANCE, net.minecraft.world.entity.animal.sheep.Sheep.class);
        com.jax3.barelyfunctionalcontraptions.compat.jade.MycelialJade.registerClient(registration);
    }
}
