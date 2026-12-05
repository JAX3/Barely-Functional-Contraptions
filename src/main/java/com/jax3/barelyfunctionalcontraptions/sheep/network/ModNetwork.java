package com.jax3.barelyfunctionalcontraptions.sheep.network;

import com.jax3.barelyfunctionalcontraptions.mycelial.net.FuelTransferPayload;
import com.jax3.barelyfunctionalcontraptions.mycelial.net.GeneratorSyncPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetwork {
    public static final String PROTOCOL_VERSION = "1";

    private ModNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        // Handled on the main thread (default), since it replaces state read by rendering and JEI.
        registrar.playToClient(SyncSheepResourcesPayload.TYPE, SyncSheepResourcesPayload.STREAM_CODEC, SyncSheepResourcesPayload::handle);
        registrar.playToClient(CrateControllerSyncPayload.TYPE, CrateControllerSyncPayload.STREAM_CODEC, CrateControllerSyncPayload::handle);
        registrar.playToServer(RenamePanelLinkPayload.TYPE, RenamePanelLinkPayload.STREAM_CODEC, RenamePanelLinkPayload::handle);
        // The Mycelial Generator's window (its live numbers) and JEI's move-fuel-into-the-generator button.
        registrar.playToClient(GeneratorSyncPayload.TYPE, GeneratorSyncPayload.STREAM_CODEC, GeneratorSyncPayload::handle);
        registrar.playToServer(FuelTransferPayload.TYPE, FuelTransferPayload.STREAM_CODEC, FuelTransferPayload::handle);
    }
}
