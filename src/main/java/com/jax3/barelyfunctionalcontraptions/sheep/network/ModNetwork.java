package com.jax3.barelyfunctionalcontraptions.sheep.network;

import com.jax3.barelyfunctionalcontraptions.mycelial.net.FuelTransferPayload;
import com.jax3.barelyfunctionalcontraptions.mycelial.net.GeneratorSyncPayload;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Every packet the mod sends, registered in one place. A GameTest ({@code every_packet_is_registered}) finds every
 * {@link CustomPacketPayload} in the mod and checks it's in {@link #registered()}, so a packet left out here fails the
 * tests instead of failing in the game.
 */
public final class ModNetwork {
    public static final String PROTOCOL_VERSION = "1";
    private static final Set<CustomPacketPayload.Type<?>> REGISTERED = new LinkedHashSet<>();

    private ModNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        // Handled on the main thread (default), since it replaces state read by rendering and JEI.
        toClient(registrar, SyncSheepResourcesPayload.TYPE, SyncSheepResourcesPayload.STREAM_CODEC, SyncSheepResourcesPayload::handle);
        toClient(registrar, CrateControllerSyncPayload.TYPE, CrateControllerSyncPayload.STREAM_CODEC, CrateControllerSyncPayload::handle);
        toServer(registrar, RenamePanelLinkPayload.TYPE, RenamePanelLinkPayload.STREAM_CODEC, RenamePanelLinkPayload::handle);
        // The Mycelial Generator's window (its live numbers) and JEI's move-fuel-into-the-generator button.
        toClient(registrar, GeneratorSyncPayload.TYPE, GeneratorSyncPayload.STREAM_CODEC, GeneratorSyncPayload::handle);
        toServer(registrar, FuelTransferPayload.TYPE, FuelTransferPayload.STREAM_CODEC, FuelTransferPayload::handle);
    }

    /** The packets registered so far (all of them once the registration event has run). */
    public static Set<CustomPacketPayload.Type<?>> registered() {
        return Collections.unmodifiableSet(REGISTERED);
    }

    private static <T extends CustomPacketPayload> void toClient(PayloadRegistrar registrar, CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        registrar.playToClient(type, codec, handler);
        REGISTERED.add(type);
    }

    private static <T extends CustomPacketPayload> void toServer(PayloadRegistrar registrar, CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        registrar.playToServer(type, codec, handler);
        REGISTERED.add(type);
    }
}
