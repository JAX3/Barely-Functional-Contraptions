package com.jax3.barelyfunctionalcontraptions.sheep.compat.jade;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.SheepTreadmillBlockEntity;
import com.jax3.barelyfunctionalcontraptions.sheep.blocks.SheepTreadmillBlock;
import java.util.Locale;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.StreamServerDataProvider;
import snownee.jade.api.config.IPluginConfig;

/** Sheep Treadmill: what its sheep is doing and how much it makes, on either of its two blocks. */
public final class SheepTreadmillProvider {
    public static final Identifier UID = BarelyFunctionalContraptions.id("sheep_treadmill");

    private SheepTreadmillProvider() {}

    public record Data(int state, int generating) {
        static final StreamCodec<RegistryFriendlyByteBuf, Data> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Data::state,
                ByteBufCodecs.VAR_INT, Data::generating,
                Data::new);
    }

    public enum Server implements StreamServerDataProvider<BlockAccessor, Data> {
        INSTANCE;

        @Override
        public @Nullable Data streamData(BlockAccessor accessor) {
            var pos = SheepTreadmillBlock.back(accessor.getPosition(), accessor.getBlockState());
            return accessor.getLevel().getBlockEntity(pos) instanceof SheepTreadmillBlockEntity be
                    ? new Data(be.state().ordinal(), be.generating()) : null;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, Data> streamCodec() {
            return Data.CODEC;
        }

        @Override
        public Identifier getUid() {
            return UID;
        }
    }

    public enum Client implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            Data data = Server.INSTANCE.decodeFromData(accessor).orElse(null);
            if (data == null) return;
            var states = SheepTreadmillBlockEntity.State.values();
            var state = states[Math.floorMod(data.state(), states.length)];
            tooltip.add(Component.translatable("gui.barelyfunctionalcontraptions.sheep_treadmill.status." + state.name().toLowerCase(Locale.ROOT))
                    .withColor(state == SheepTreadmillBlockEntity.State.WALKING ? 0x55D66B : 0xE8B23A));
            if (data.generating() > 0) {
                tooltip.add(Component.translatable("jade.barelyfunctionalcontraptions.sheep_treadmill.generating", data.generating()).withColor(0xFFD25A));
            }
        }

        @Override
        public Identifier getUid() {
            return UID;
        }
    }
}
