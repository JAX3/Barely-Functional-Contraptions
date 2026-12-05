package com.jax3.barelyfunctionalcontraptions.gametest;

import com.jax3.barelyfunctionalcontraptions.sheep.gametest.ModGameTests;
import net.neoforged.bus.api.IEventBus;

/**
 * Registers every GameTest (all of them are listed in {@link ModGameTests}). Only called outside production, so
 * released jars, which leave the test code out (see {@code build.gradle}), never load it.
 */
public final class DevGameTests {
    private DevGameTests() {
    }

    public static void register(IEventBus modBus) {
        ModGameTests.FUNCTIONS.register(modBus);
        modBus.addListener(ModGameTests::registerTests);
    }
}
