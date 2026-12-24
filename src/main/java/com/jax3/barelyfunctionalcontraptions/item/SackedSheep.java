package com.jax3.barelyfunctionalcontraptions.item;

import com.jax3.barelyfunctionalcontraptions.entity.SheepStats;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.component.CustomData;

/**
 * The sheep in a Wool Sack: its entity type and everything it saves (infusion, stats, a Magnet sheep's fleece, a
 * Glitch sheep's state and the rest), plus what the tooltip shows without reading that, and how long it has been
 * carried, in ticks.
 */
public record SackedSheep(Identifier type, CompoundTag data, Optional<Identifier> resource, SheepStats stats, int carried) {
    public static final Codec<SackedSheep> CODEC = RecordCodecBuilder.create(i -> i.group(
            Identifier.CODEC.fieldOf("type").forGetter(SackedSheep::type),
            CustomData.COMPOUND_TAG_CODEC.fieldOf("data").forGetter(SackedSheep::data),
            Identifier.CODEC.optionalFieldOf("resource").forGetter(SackedSheep::resource),
            SheepStats.CODEC.forGetter(SackedSheep::stats),
            Codec.INT.optionalFieldOf("carried", 0).forGetter(SackedSheep::carried)
    ).apply(i, SackedSheep::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, SackedSheep> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC);

    public SackedSheep withCarried(int ticks) {
        return new SackedSheep(type, data, resource, stats, ticks);
    }
}
