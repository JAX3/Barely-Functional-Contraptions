package com.jax3.barelyfunctionalcontraptions.mycelial.event;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.config.ModConfigs;
import com.jax3.barelyfunctionalcontraptions.mycelial.fuel.FuelRegistry;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;

/** Keeps caches consistent with the config, tags and world lifecycle. */
public final class CommonEvents {
    private CommonEvents() {
    }

    public static void onConfigLoading(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == ModConfigs.SERVER_SPEC) {
            invalidateCaches();
        }
    }

    public static void onConfigReloading(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == ModConfigs.SERVER_SPEC) {
            BarelyFunctionalContraptions.LOGGER.info("Synced config reloaded; rebuilding the Mycelial Generator fuel list");
            invalidateCaches();
        }
    }

    private static void invalidateCaches() {
        FuelRegistry.invalidate();
    }

    public static void onTagsUpdated(TagsUpdatedEvent event) {
        FuelRegistry.invalidate();
    }
}
