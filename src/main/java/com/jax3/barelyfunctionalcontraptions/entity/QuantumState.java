package com.jax3.barelyfunctionalcontraptions.entity;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

/**
 * Where a Quantum sheep is in its blinking (see {@link QuantumSheep}). Saved with the sheep and synced to clients (its
 * fleece is drawn as the resource it settled on; Jade).
 *
 * @param settled     the resource its fleece settled on when it last came back; empty for its own fleece
 * @param nextBlink   game time it blinks out next, while it's here; 0 until it's been scheduled
 * @param goneUntil   game time it comes back, while it's gone; 0 while it's here
 * @param hiddenFlags while it's gone, what it was before it vanished, to put back: {@link #WAS_SHEARED},
 *                    {@link #WAS_INVISIBLE}, {@link #HAD_NO_AI}
 */
public record QuantumState(Optional<Identifier> settled, long nextBlink, long goneUntil, int hiddenFlags) {
    public static final QuantumState NONE = new QuantumState(Optional.empty(), 0L, 0L, 0);

    public static final int WAS_SHEARED = 1, WAS_INVISIBLE = 2, HAD_NO_AI = 4;

    public static final MapCodec<QuantumState> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Identifier.CODEC.optionalFieldOf("settled").forGetter(QuantumState::settled),
            Codec.LONG.optionalFieldOf("next_blink", 0L).forGetter(QuantumState::nextBlink),
            Codec.LONG.optionalFieldOf("gone_until", 0L).forGetter(QuantumState::goneUntil),
            Codec.INT.optionalFieldOf("hidden_flags", 0).forGetter(QuantumState::hiddenFlags)
    ).apply(i, QuantumState::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, QuantumState> STREAM_CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC.apply(ByteBufCodecs::optional), QuantumState::settled,
            ByteBufCodecs.VAR_LONG, QuantumState::nextBlink,
            ByteBufCodecs.VAR_LONG, QuantumState::goneUntil,
            ByteBufCodecs.VAR_INT, QuantumState::hiddenFlags,
            QuantumState::new);

    public boolean isGone() {
        return goneUntil > 0;
    }

    public boolean had(int flag) {
        return (hiddenFlags & flag) != 0;
    }

    public QuantumState withNextBlink(long time) {
        return new QuantumState(settled, time, goneUntil, hiddenFlags);
    }

    public QuantumState gone(long until, int flags) {
        return new QuantumState(settled, 0L, until, flags);
    }

    public QuantumState back(Optional<Identifier> settledOn, long nextBlinkAt) {
        return new QuantumState(settledOn, nextBlinkAt, 0L, 0);
    }
}
