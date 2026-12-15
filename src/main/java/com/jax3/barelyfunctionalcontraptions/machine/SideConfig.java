package com.jax3.barelyfunctionalcontraptions.machine;

import com.jax3.barelyfunctionalcontraptions.blockentity.RelativeSide;
import com.jax3.barelyfunctionalcontraptions.registry.ModDataComponents;
import java.util.function.Function;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * The I/O panel's settings: an {@link IoMode} for each of a machine's six faces, relative to its front (a machine that
 * doesn't face a way counts north as its front). A face nobody has set follows the machine's default, worked out each
 * time (the Mechanical Separator's come from the config, so they change with it). Saved under {@code io_sides} as six
 * letters in {@link RelativeSide} order ({@code .} for a face left at its default), synced to clients for the panel,
 * and kept on the machine's item when any face is set, so a machine moved with the wrench keeps its sides.
 */
public final class SideConfig implements MachineModule {
    public static final String KEY = "io_sides";
    private static final RelativeSide[] SIDES = RelativeSide.values();
    private final BlockEntity owner;
    private final Function<RelativeSide, IoMode> defaults;
    /** Each face's mode, or null where it follows the default. */
    private final @org.jspecify.annotations.Nullable IoMode[] modes = new IoMode[SIDES.length];

    /** Every face {@link IoMode#BOTH}, as machines worked before the panel. */
    public SideConfig(BlockEntity owner) {
        this(owner, side -> IoMode.BOTH);
    }

    public SideConfig(BlockEntity owner, Function<RelativeSide, IoMode> defaults) {
        this.owner = owner;
        this.defaults = defaults;
    }

    public IoMode get(RelativeSide side) {
        IoMode mode = modes[side.ordinal()];
        return mode != null ? mode : defaults.apply(side);
    }

    public void set(RelativeSide side, IoMode mode) {
        if (modes[side.ordinal()] == mode) return;
        modes[side.ordinal()] = mode;
        changed();
    }

    /** One click on {@code side} in the panel: the next mode, or the one before ({@code back}). */
    public void cycle(RelativeSide side, boolean back) {
        set(side, get(side).cycle(back));
    }

    /** Whether every face follows the machine's defaults (nobody has set one). */
    public boolean isDefault() {
        for (IoMode mode : modes) if (mode != null) return false;
        return true;
    }

    /** Every face back to the machine's defaults. */
    public void reset() {
        java.util.Arrays.fill(modes, null);
        changed();
    }

    private void changed() {
        owner.setChanged();
        if (owner.getLevel() instanceof ServerLevel level) {
            // Pipes cache what they see on a face: tell them it changed, and the window's panel too.
            level.invalidateCapabilities(owner.getBlockPos());
            level.sendBlockUpdated(owner.getBlockPos(), owner.getBlockState(), owner.getBlockState(), 3);
        }
    }

    private String encode() {
        StringBuilder out = new StringBuilder(modes.length);
        for (IoMode mode : modes) out.append(mode == null ? '.' : mode.code());
        return out.toString();
    }

    /** Six letters back into modes ({@code .}: the default); anything else leaves them as they are. */
    private void decode(String saved) {
        if (saved.length() != SIDES.length) return;
        for (int i = 0; i < SIDES.length; i++) modes[i] = saved.charAt(i) == '.' ? null : IoMode.ofCode(saved.charAt(i));
    }

    @Override
    public void save(ValueOutput output) {
        output.putString(KEY, encode());
    }

    @Override
    public void load(ValueInput input) {
        decode(input.getStringOr(KEY, ""));
    }

    @Override
    public void collectComponents(DataComponentMap.Builder components) {
        if (!isDefault()) components.set(ModDataComponents.IO_SIDES.get(), encode());
    }

    @Override
    public void applyComponents(DataComponentGetter components) {
        String saved = components.get(ModDataComponents.IO_SIDES.get());
        if (saved != null) decode(saved);
    }

    @Override
    public void removeComponents(ValueOutput output) {
        output.discard(KEY);
    }

    @Override
    public void writeSync(CompoundTag tag) {
        tag.putString(KEY, encode());
    }

    @Override
    public void readSync(ValueInput input) {
        load(input);
    }
}
