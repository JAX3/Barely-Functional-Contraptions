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
 * Where a Glitch sheep is in its blinking (see {@link GlitchSheep}). Saved with the sheep and synced to clients (its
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
public record GlitchState(Optional<Identifier> settled, long nextBlink, long goneUntil, int hiddenFlags, long observedUntil) {
    public static final GlitchState NONE = new GlitchState(Optional.empty(), 0L, 0L, 0, 0L);

    public GlitchState(Optional<Identifier> settled, long nextBlink, long goneUntil, int hiddenFlags) {
        this(settled, nextBlink, goneUntil, hiddenFlags, 0L);
    }

    public static final int WAS_SHEARED = 1, WAS_INVISIBLE = 2, HAD_NO_AI = 4;

    public static final MapCodec<GlitchState> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Identifier.CODEC.optionalFieldOf("settled").forGetter(GlitchState::settled),
            Codec.LONG.optionalFieldOf("next_blink", 0L).forGetter(GlitchState::nextBlink),
            Codec.LONG.optionalFieldOf("gone_until", 0L).forGetter(GlitchState::goneUntil),
            Codec.INT.optionalFieldOf("hidden_flags", 0).forGetter(GlitchState::hiddenFlags),
            Codec.LONG.optionalFieldOf("observed_until", 0L).forGetter(GlitchState::observedUntil)
    ).apply(i, GlitchState::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, GlitchState> STREAM_CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC.apply(ByteBufCodecs::optional), GlitchState::settled,
            ByteBufCodecs.VAR_LONG, GlitchState::nextBlink,
            ByteBufCodecs.VAR_LONG, GlitchState::goneUntil,
            ByteBufCodecs.VAR_INT, GlitchState::hiddenFlags,
            ByteBufCodecs.VAR_LONG, GlitchState::observedUntil,
            GlitchState::new);

    public boolean isGone() {
        return goneUntil > 0;
    }

    public boolean had(int flag) {
        return (hiddenFlags & flag) != 0;
    }

    public GlitchState withNextBlink(long time) {
        return new GlitchState(settled, time, goneUntil, hiddenFlags, observedUntil);
    }

    public GlitchState withObservedUntil(long time) {
        return new GlitchState(settled, nextBlink, goneUntil, hiddenFlags, time);
    }

    public GlitchState gone(long until, int flags) {
        return new GlitchState(settled, 0L, until, flags, 0L);
    }

    public GlitchState back(Optional<Identifier> settledOn, long nextBlinkAt) {
        return new GlitchState(settledOn, nextBlinkAt, 0L, 0, observedUntil);
    }
}
