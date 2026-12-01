package com.jax3.barelyfunctionalcontraptions.sheep.client;

import com.jax3.barelyfunctionalcontraptions.sheep.items.ResourceWoolItem;
import com.jax3.barelyfunctionalcontraptions.sheep.resource.SheepResource;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Item tint for {@code barelyfunctionalcontraptions:resource_wool} models: colours a greyscale wool layer with the resource's
 * wool or accent colour. Used by the fallback model so resources added by data packs always get a sensible texture.
 *
 * <pre>{@code "tints": [ { "type": "barelyfunctionalcontraptions:resource_wool", "channel": "wool" } ]}</pre>
 */
public record ResourceWoolTintSource(Channel channel) implements ItemTintSource {
    public static final MapCodec<ResourceWoolTintSource> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Channel.CODEC.optionalFieldOf("channel", Channel.WOOL).forGetter(ResourceWoolTintSource::channel)
    ).apply(i, ResourceWoolTintSource::new));

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
        // Resource wool and Wool Bales both carry the resource component.
        return com.jax3.barelyfunctionalcontraptions.sheep.resource.SheepResourceRegistry.client()
                .byId(stack.get(com.jax3.barelyfunctionalcontraptions.sheep.registry.ModDataComponents.SHEEP_RESOURCE.get()))
                .map(r -> ARGB.opaque(colorOf(r, channel)))
                .orElse(channel == Channel.ACCENT ? 0xFFFFFFFF : 0xFFE6E6E6);
    }

    @Override
    public MapCodec<ResourceWoolTintSource> type() {
        return MAP_CODEC;
    }

    public enum Channel implements StringRepresentable {
        WOOL, ACCENT,
        /** The second wool colour of a two-coloured fleece, else the wool colour (a Wool Bale's other end). */
        SECOND_WOOL;

        public static final com.mojang.serialization.Codec<Channel> CODEC = StringRepresentable.fromEnum(Channel::values);

        @Override
        public String getSerializedName() {
            return this == WOOL ? "wool" : this == ACCENT ? "accent" : "second_wool";
        }
    }

    static int colorOf(SheepResource r, Channel c) {
        return switch (c) {
            case WOOL -> r.woolColor();
            case ACCENT -> r.accentColor();
            case SECOND_WOOL -> r.appearance().secondWoolColor().orElse(r.woolColor());
        };
    }
}
