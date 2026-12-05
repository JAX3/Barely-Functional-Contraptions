package com.jax3.barelyfunctionalcontraptions.sheep.compat.jade;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.FluidReservoirBlockEntity;
import com.jax3.barelyfunctionalcontraptions.sheep.blockentity.ReservoirStatus;
import com.jax3.barelyfunctionalcontraptions.util.Numbers;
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

/** Fluid Reservoir: whether it's filling (or why not) and how much water it holds. */
public final class FluidReservoirProvider {
    public static final Identifier UID = BarelyFunctionalContraptions.id("fluid_reservoir");

    private FluidReservoirProvider() {}

    public record Data(int status, int water, int capacity) {
        static final StreamCodec<RegistryFriendlyByteBuf, Data> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Data::status,
                ByteBufCodecs.VAR_INT, Data::water,
                ByteBufCodecs.VAR_INT, Data::capacity,
                Data::new);
    }

    public enum Server implements StreamServerDataProvider<BlockAccessor, Data> {
        INSTANCE;

        @Override
        public @Nullable Data streamData(BlockAccessor accessor) {
            return accessor.getBlockEntity() instanceof FluidReservoirBlockEntity be
                    ? new Data(be.getStatus().ordinal(), be.getTank().getAmount(), be.getTank().getCapacity()) : null;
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
            ReservoirStatus status = ReservoirStatus.byId(data.status());
            tooltip.add(Component.translatable("gui.barelyfunctionalcontraptions.reservoir.status." + status.name().toLowerCase(Locale.ROOT))
                    .withColor(status.color() & 0xFFFFFF));
            tooltip.add(Component.translatable("jade.barelyfunctionalcontraptions.fluid_reservoir.water",
                    Numbers.grouped(data.water()), Numbers.grouped(data.capacity())).withColor(0x5DA9FF));
        }

        @Override
        public Identifier getUid() {
            return UID;
        }
    }
}
