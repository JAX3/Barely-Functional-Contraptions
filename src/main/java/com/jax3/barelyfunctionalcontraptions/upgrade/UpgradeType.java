package com.jax3.barelyfunctionalcontraptions.upgrade;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import com.jax3.barelyfunctionalcontraptions.config.Tuning;
import com.jax3.barelyfunctionalcontraptions.config.ModConfigs;
import java.util.Locale;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/**
 * The kinds of upgrade card. Each trades one thing for another: what it does to a job's time and to its total FE (as
 * multipliers, from {@code [upgrades]} in the config), and which machines take it (the block tag
 * {@code #barelyfunctionalcontraptions:accepts_upgrade/<name>}).
 */
public enum UpgradeType {
    /** Jobs take less time, but cost more FE. */
    SPEED,
    /** Jobs cost less FE, but take a little longer. */
    EFFICIENCY,
    /** Stores and takes in more FE. */
    CAPACITY,
    /** A bigger working area. */
    RANGE,
    /** More of each output (the Mechanical Separator). */
    YIELD,
    /** Silences the machine. */
    MUFFLER;

    private final TagKey<Block> machines = TagKey.create(Registries.BLOCK, BarelyFunctionalContraptions.id("accepts_upgrade/" + id()));

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** The machines that take this card. */
    public TagKey<Block> machines() {
        return machines;
    }

    /** The blocks in {@link #machines()}, in the tag's order (empty until tags have loaded). */
    public java.util.List<Block> machineBlocks() {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(machines)
                .map(set -> set.stream().map(net.minecraft.core.Holder::value).toList()).orElse(java.util.List.of());
    }

    /** The cards {@code block} takes, in this enum's order. */
    public static java.util.List<UpgradeType> takenBy(Block block) {
        return java.util.Arrays.stream(values()).filter(type -> block.defaultBlockState().is(type.machines())).toList();
    }

    /** "A, B, C": the components joined with commas. */
    public static net.minecraft.network.chat.Component joined(java.util.List<? extends net.minecraft.network.chat.Component> parts) {
        var out = net.minecraft.network.chat.Component.empty();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) out.append(", ");
            out.append(parts.get(i));
        }
        return out;
    }

    /** "Goes in: …", the machines that take this card, read from its tag so it can't fall out of date. */
    public net.minecraft.network.chat.Component goesIn() {
        return net.minecraft.network.chat.Component.translatable("tooltip.barelyfunctionalcontraptions.upgrade.goes_in",
                joined(machineBlocks().stream().map(Block::getName).toList()));
    }

    /** Multiplier on a job's time with one card. */
    public double time() {
        return switch (this) {
            case SPEED -> ModConfigs.getDouble(ModConfigs.SERVER.speedUpgradeTime);
            case EFFICIENCY -> ModConfigs.getDouble(ModConfigs.SERVER.efficiencyUpgradeTime);
            default -> 1;
        };
    }

    /** Multiplier on a job's total FE with one card. */
    public double energy() {
        return switch (this) {
            case SPEED -> ModConfigs.getDouble(ModConfigs.SERVER.speedUpgradeEnergy);
            case EFFICIENCY -> ModConfigs.getDouble(ModConfigs.SERVER.efficiencyUpgradeEnergy);
            default -> 1;
        };
    }

    /** Multiplier on the energy buffer and the most FE taken in a tick, with one card. */
    public double capacity() {
        return this == CAPACITY ? Tuning.UPGRADES_CAPACITY_MULTIPLIER : 1;
    }

    /** Extra of each output a job gives, with one card. */
    public int yield() {
        return this == YIELD ? Tuning.UPGRADES_YIELD_BONUS : 0;
    }

    /** Blocks added to the working area on every side, with one card. */
    public int range() {
        return this == RANGE ? Tuning.UPGRADES_RANGE_BLOCKS : 0;
    }
}
