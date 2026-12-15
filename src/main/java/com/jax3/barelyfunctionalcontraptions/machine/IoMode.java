package com.jax3.barelyfunctionalcontraptions.machine;

import java.util.Locale;

/**
 * What one face of a machine lets hoppers and pipes do with its items, set in its window's I/O panel. A face's mode
 * only narrows the machine's own slot rules: an input slot never gives items up, whatever its face says.
 */
public enum IoMode {
    /** Items go in and come out (the default, as before the panel). */
    BOTH('B', 0xFF5FC35F),
    /** Items go in only. */
    INPUT('I', 0xFF4F86E0),
    /** Items come out only (and the Mechanical Separator pushes its outputs here). */
    OUTPUT('O', 0xFFE0893C),
    /** Nothing: hoppers and pipes don't see the machine from this face. */
    OFF('X', 0xFF5A5F69);

    private final char code;
    private final int color;

    IoMode(char code, int color) {
        this.code = code;
        this.color = color;
    }

    public boolean canInsert() {
        return this == BOTH || this == INPUT;
    }

    public boolean canExtract() {
        return this == BOTH || this == OUTPUT;
    }

    /** The next mode on a click ({@code back}: the one before, on a right-click). */
    public IoMode cycle(boolean back) {
        IoMode[] all = values();
        return all[Math.floorMod(ordinal() + (back ? -1 : 1), all.length)];
    }

    /** Its colour in the I/O panel. */
    public int color() {
        return color;
    }

    /** The one letter it's saved as. */
    public char code() {
        return code;
    }

    public static IoMode ofCode(char code) {
        for (IoMode mode : values()) if (mode.code == code) return mode;
        return BOTH;
    }

    /** Its lang key suffix: both, input, output, off. */
    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }
}
