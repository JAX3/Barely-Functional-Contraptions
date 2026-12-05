package com.jax3.barelyfunctionalcontraptions.registry;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Sound events of the Resourceful Sheep half. Files and subtitles are in assets/barelyfunctionalcontraptions/sounds.json. */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> REGISTER = DeferredRegister.create(Registries.SOUND_EVENT, BarelyFunctionalContraptions.MOD_ID);

    /** The Zero Point Energy Module's looping energy hum, played while it is linked. */
    public static final DeferredHolder<SoundEvent, SoundEvent> ZERO_POINT_HUM = REGISTER.register("block.zero_point_energy_module.hum",
            () -> SoundEvent.createVariableRangeEvent(BarelyFunctionalContraptions.id("block.zero_point_energy_module.hum")));

    // ---- Mycelial Generator and wrench
    public static final DeferredHolder<SoundEvent, SoundEvent> GENERATOR_RUNNING = REGISTER.register("block.mycelial_generator.running",
            () -> SoundEvent.createVariableRangeEvent(BarelyFunctionalContraptions.id("block.mycelial_generator.running")));

    private ModSounds() {}
}
