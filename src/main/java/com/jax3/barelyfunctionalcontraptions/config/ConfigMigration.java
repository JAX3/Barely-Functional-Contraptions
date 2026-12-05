package com.jax3.barelyfunctionalcontraptions.config;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.toml.TomlParser;
import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Carries settings over from the four config files the mod had until 1.5.32 (two per half: sheep and mycelial, synced
 * and client) into the two it has now. When the new file loads and an old one sits beside it, every setting the new
 * file still has is copied across, the old file is renamed to {@code <name>.migrated} so this runs once, and the new
 * file is saved. Settings that became fixed values ({@link Tuning}) are dropped.
 */
public final class ConfigMigration {
    private static final String PREFIX = BarelyFunctionalContraptions.MOD_ID + "-";
    static final List<String> OLD_SYNCED = List.of(PREFIX + "sheep-synced.toml", PREFIX + "mycelial-synced.toml");
    static final List<String> OLD_CLIENT = List.of(PREFIX + "sheep-client.toml", PREFIX + "mycelial-client.toml");

    /** Where the Mycelial half's settings moved (old path to new); the sheep half's kept their paths. */
    static final Map<String, String> MYCELIAL_MOVED = Map.ofEntries(
            Map.entry("energy.baseGeneration", "mycelial_generator.baseGeneration"),
            Map.entry("energy.maxEnergyStorage", "mycelial_generator.maxEnergyStorage"),
            Map.entry("energy.outputTransferRate", "mycelial_generator.outputTransferRate"),
            Map.entry("water.tankCapacity", "mycelial_generator.tankCapacity"),
            Map.entry("water.consumptionAmount", "mycelial_generator.consumptionAmount"),
            Map.entry("fuel.fuels", "mycelial_generator.fuels"),
            Map.entry("mycelium.enabled", "mycelium.enabled"),
            Map.entry("mycelium.searchRadius", "mycelium.searchRadius"),
            Map.entry("mycelium.hugeMushroomChance", "mycelium.hugeMushroomChance"),
            Map.entry("compatibility.firePlaceEvents", "mycelium.firePlaceEvents"),
            Map.entry("wrench.dismantle_blocks", "wrench.dismantle_blocks"),
            Map.entry("effects.particles", "generatorParticles"),
            Map.entry("effects.sounds", "generatorSounds"));

    /**
     * The machine speed-ups old sheep files may not have had yet (their {@code revision.timingRevision} says how many
     * they had): for each setting, its old default and its new one. A setting still at a pass's old default moves to
     * its new one; one the player changed is kept.
     */
    static final List<String> TIMED = List.of("separator.processingSpeedMultiplier", "wool_packer.ticksPerBale",
            "infusion_altar.ticks", "chiller.ticksPerIce", "automatic_shears.shearInterval");
    private static final double[][][] TIMING_PASSES = {
            {{1.0, 1.35}, {40, 30}, {100, 75}, {200, 150}, {20, 15}},
            {{1.35, 2.0}, {30, 20}, {75, 50}, {150, 100}, {15, 10}},
    };

    private ConfigMigration() {}

    public static void onLoading(ModConfigEvent.Loading event) {
        ModConfig config = event.getConfig();
        boolean synced = config.getSpec() == ModConfigs.SERVER_SPEC;
        if (!synced && config.getSpec() != ModConfigs.CLIENT_SPEC) return;
        Path file;
        try {
            file = config.getFullPath();
        } catch (RuntimeException noFile) {
            return; // a copy received from a server, with no file of its own
        }
        if (file == null || file.getParent() == null) return;
        try {
            int carried = carryOverFrom(file.getParent(), synced);
            if (carried >= 0) {
                (synced ? ModConfigs.SERVER_SPEC : ModConfigs.CLIENT_SPEC).save();
                BarelyFunctionalContraptions.LOGGER.info("Carried {} settings over from the old config files into {}", carried, file.getFileName());
            }
        } catch (IOException | RuntimeException e) {
            BarelyFunctionalContraptions.LOGGER.warn("Could not carry settings over from the old config files", e);
        }
    }

    /** Copies the old files in {@code dir} into the live config and renames them; -1 if there were none. */
    public static int carryOverFrom(Path dir, boolean synced) throws IOException {
        Map<String, Object> values = new LinkedHashMap<>();
        boolean found = false;
        for (String name : synced ? OLD_SYNCED : OLD_CLIENT) {
            Path old = dir.resolve(name);
            if (!Files.isRegularFile(old)) continue;
            found = true;
            values.putAll(carryOver(read(old), name.contains("-sheep-")));
        }
        if (!found) return -1;
        int carried = apply(values, synced ? ModConfigs.SERVER : ModConfigs.CLIENT);
        for (String name : synced ? OLD_SYNCED : OLD_CLIENT) {
            Path old = dir.resolve(name);
            if (Files.isRegularFile(old)) Files.move(old, dir.resolve(name + ".migrated"), StandardCopyOption.REPLACE_EXISTING);
        }
        return carried;
    }

    /** An old file's settings, flattened to dotted paths. */
    static Map<String, Object> read(Path file) throws IOException {
        try (Reader reader = Files.newBufferedReader(file)) {
            Map<String, Object> flat = new LinkedHashMap<>();
            flatten("", new TomlParser().parse(reader), flat);
            return flat;
        }
    }

    private static void flatten(String prefix, UnmodifiableConfig config, Map<String, Object> out) {
        for (UnmodifiableConfig.Entry entry : config.entrySet()) {
            Object value = entry.getRawValue();
            String path = prefix + entry.getKey();
            if (value instanceof UnmodifiableConfig nested) flatten(path + ".", nested, out);
            else out.put(path, value);
        }
    }

    /**
     * An old file's settings under their new paths. A sheep file keeps its paths, after the speed-ups it hadn't had;
     * a Mycelial file's settings move by {@link #MYCELIAL_MOVED}, and the rest are dropped.
     */
    public static Map<String, Object> carryOver(Map<String, Object> old, boolean sheepFile) {
        Map<String, Object> out = new LinkedHashMap<>();
        if (!sheepFile) {
            old.forEach((path, value) -> {
                String moved = MYCELIAL_MOVED.get(path);
                if (moved != null) out.put(moved, value);
            });
            return out;
        }
        out.putAll(old);
        int revision = old.get("revision.timingRevision") instanceof Number n ? n.intValue() : 0;
        out.remove("revision.timingRevision");
        for (int pass = Math.max(0, revision); pass < TIMING_PASSES.length; pass++) {
            for (int i = 0; i < TIMED.size(); i++) {
                double[] change = TIMING_PASSES[pass][i];
                if (out.get(TIMED.get(i)) instanceof Number n && Math.abs(n.doubleValue() - change[0]) < 1e-9) {
                    out.put(TIMED.get(i), change[1]);
                }
            }
        }
        return out;
    }

    /** Sets each value on the config value at its path (if it's a valid value for it); returns how many were set. */
    static int apply(Map<String, Object> values, Object holder) {
        int set = 0;
        for (Field field : holder.getClass().getFields()) {
            if (!ModConfigSpec.ConfigValue.class.isAssignableFrom(field.getType())) continue;
            try {
                @SuppressWarnings("unchecked")
                ModConfigSpec.ConfigValue<Object> value = (ModConfigSpec.ConfigValue<Object>) field.get(holder);
                Object raw = values.get(String.join(".", value.getPath()));
                Object converted = convert(raw, value.getDefault());
                if (converted != null && value.getSpec().test(converted)) {
                    value.set(converted);
                    set++;
                }
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        }
        return set;
    }

    static Object convert(Object raw, Object defaultValue) {
        if (raw == null) return null;
        if (defaultValue instanceof Integer) return raw instanceof Number n ? n.intValue() : null;
        if (defaultValue instanceof Double) return raw instanceof Number n ? n.doubleValue() : null;
        if (defaultValue instanceof Boolean) return raw instanceof Boolean ? raw : null;
        if (defaultValue instanceof List<?>) return raw instanceof List<?> list ? List.copyOf(list) : null;
        if (defaultValue instanceof String) return raw instanceof String ? raw : null;
        return null;
    }
}
