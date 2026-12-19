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
 * @param observedUntil game time until which clients draw it as observed by a Herd Counter (no glitching). Coarser
 *                    than the server's own record, so it isn't re-sent every count.
 */
public record QuantumState(Optional<Identifier> settled, long nextBlink, long goneUntil, int hiddenFlags, long observedUntil) {
    public static final QuantumState NONE = new QuantumState(Optional.empty(), 0L, 0L, 0, 0L);

    public QuantumState(Optional<Identifier> settled, long nextBlink, long goneUntil, int hiddenFlags) {
        this(settled, nextBlink, goneUntil, hiddenFlags, 0L);
    }

    public static final int WAS_SHEARED = 1, WAS_INVISIBLE = 2, HAD_NO_AI = 4;

    public static final MapCodec<QuantumState> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Identifier.CODEC.optionalFieldOf("settled").forGetter(QuantumState::settled),
            Codec.LONG.optionalFieldOf("next_blink", 0L).forGetter(QuantumState::nextBlink),
            Codec.LONG.optionalFieldOf("gone_until", 0L).forGetter(QuantumState::goneUntil),
            Codec.INT.optionalFieldOf("hidden_flags", 0).forGetter(QuantumState::hiddenFlags),
            Codec.LONG.optionalFieldOf("observed_until", 0L).forGetter(QuantumState::observedUntil)
    ).apply(i, QuantumState::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, QuantumState> STREAM_CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC.apply(ByteBufCodecs::optional), QuantumState::settled,
            ByteBufCodecs.VAR_LONG, QuantumState::nextBlink,
            ByteBufCodecs.VAR_LONG, QuantumState::goneUntil,
            ByteBufCodecs.VAR_INT, QuantumState::hiddenFlags,
            ByteBufCodecs.VAR_LONG, QuantumState::observedUntil,
            QuantumState::new);

    public boolean isGone() {
        return goneUntil > 0;
    }

    public boolean had(int flag) {
        return (hiddenFlags & flag) != 0;
    }

    public QuantumState withNextBlink(long time) {
        return new QuantumState(settled, time, goneUntil, hiddenFlags, observedUntil);
    }

    public QuantumState withObservedUntil(long time) {
        return new QuantumState(settled, nextBlink, goneUntil, hiddenFlags, time);
    }

    public QuantumState gone(long until, int flags) {
        return new QuantumState(settled, 0L, until, flags, 0L);
    }

    public QuantumState back(Optional<Identifier> settledOn, long nextBlinkAt) {
        return new QuantumState(settledOn, nextBlinkAt, 0L, 0, observedUntil);
    }
}
