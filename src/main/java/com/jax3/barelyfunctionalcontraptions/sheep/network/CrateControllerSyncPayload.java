package com.jax3.barelyfunctionalcontraptions.sheep.network;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.sheep.menu.CrateControllerMenu;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Server to client: what an open Crate Controller window shows, every crate in its store and the store's totals.
 * Sent when it changes, at most once a second.
 */
public record CrateControllerSyncPayload(int containerId, List<Entry> crates, int missing, int taken, int maxCrates)
        implements CustomPacketPayload {
    public static final Type<CrateControllerSyncPayload> TYPE = new Type<>(BarelyFunctionalContraptions.id("crate_controller_sync"));

    /** Flags of an {@link Entry}. */
    public static final int LOCKED = 1, BULGING = 2, STRAPPED = 4, RISKY = 8;

    /** One crate: where it is, what it holds (a single item, or empty), how many, how many it takes, and its flags. */
    public record Entry(BlockPos pos, ItemStack item, int count, int capacity, int flags) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, Entry::pos,
                ItemStack.OPTIONAL_STREAM_CODEC, Entry::item,
                ByteBufCodecs.VAR_INT, Entry::count,
                ByteBufCodecs.VAR_INT, Entry::capacity,
                ByteBufCodecs.VAR_INT, Entry::flags,
                Entry::new);

        public boolean has(int flag) {
            return (flags & flag) != 0;
        }

        /** Equal when everything shown is the same (ItemStack has no value equality). */
        boolean same(Entry other) {
            return pos.equals(other.pos) && count == other.count && capacity == other.capacity && flags == other.flags
                    && ItemStack.isSameItemSameComponents(item, other.item);
        }
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, CrateControllerSyncPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CrateControllerSyncPayload::containerId,
            Entry.STREAM_CODEC.apply(ByteBufCodecs.list()), CrateControllerSyncPayload::crates,
            ByteBufCodecs.VAR_INT, CrateControllerSyncPayload::missing,
            ByteBufCodecs.VAR_INT, CrateControllerSyncPayload::taken,
            ByteBufCodecs.VAR_INT, CrateControllerSyncPayload::maxCrates,
            CrateControllerSyncPayload::new);

    /** Whether this shows the same as {@code other}. */
    public boolean same(CrateControllerSyncPayload other) {
        if (other == null || missing != other.missing || taken != other.taken || maxCrates != other.maxCrates
                || crates.size() != other.crates.size()) return false;
        for (int i = 0; i < crates.size(); i++) {
            if (!crates.get(i).same(other.crates.get(i))) return false;
        }
        return true;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /** Uses only common classes, so it's safe to load on a dedicated server. */
    public static void handle(CrateControllerSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().containerMenu instanceof CrateControllerMenu menu && menu.containerId == payload.containerId()) {
                menu.setView(payload);
            }
        });
    }
}
