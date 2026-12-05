package com.jax3.barelyfunctionalcontraptions.mycelial.compat.jade;

import com.jax3.barelyfunctionalcontraptions.mycelial.block.MycelialGeneratorBlock;
import com.jax3.barelyfunctionalcontraptions.mycelial.blockentity.MycelialGeneratorBlockEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;

/**
 * The Mycelial Generator's part of the Jade plugin ({@code ContraptionsJadePlugin} calls both): its state, FE/t and
 * burning mushroom, and a fuel progress bar. Stored energy, the water tank and the slots come from Jade's built-in
 * support for NeoForge's energy, fluid and item capabilities.
 */
public final class MycelialJade {
    private MycelialJade() {}

    public static void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(GeneratorDataProvider.INSTANCE, MycelialGeneratorBlockEntity.class);
        registration.registerProgress(GeneratorFuelProgressProvider.INSTANCE, MycelialGeneratorBlockEntity.class);
    }

    public static void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(GeneratorInfoProvider.INSTANCE, MycelialGeneratorBlock.class);
        registration.registerProgressClient(GeneratorFuelProgressProvider.INSTANCE);
    }
}
