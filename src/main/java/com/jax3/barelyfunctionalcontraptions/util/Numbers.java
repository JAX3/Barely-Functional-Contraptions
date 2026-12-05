package com.jax3.barelyfunctionalcontraptions.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Every number format the mod shows, in windows, tooltips, JEI, Jade and on blocks. All are locale-independent, so a
 * server and its players see the same text. Most places use {@link #grouped}, {@link #decimal} or {@link #compact};
 * the rest are for tight spaces (a block face, a crate cell) or a particular reading (a countdown).
 */
public final class Numbers {
    private static final String[] SUFFIXES = {"", "k", "M", "G", "T", "P", "E"};
    private static final ThreadLocal<DecimalFormat> DECIMAL = ThreadLocal.withInitial(
            () -> new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.ROOT)));

    private Numbers() {}

    /** An amount of FE, mB or items with thousands separators: {@code 12480 -> "12,480"}. */
    public static String grouped(long value) {
        return String.format(Locale.ROOT, "%,d", value);
    }

    /** Up to two decimals, with separators: {@code 57.6 -> "57.6"}, {@code 1234.567 -> "1,234.57"}. */
    public static String decimal(double value) {
        if (!Double.isFinite(value)) return value > 0 ? "∞" : "0";
        return DECIMAL.get().format(value);
    }

    /** Short form for bars and narrow labels: {@code 950 -> "950"}, {@code 45200 -> "45.2k"}, {@code 3.1e6 -> "3.1M"}. */
    public static String compact(double value) {
        if (!Double.isFinite(value)) return value > 0 ? "∞" : "0";
        boolean negative = value < 0;
        double abs = Math.abs(value);
        if (abs < 1000) {
            String s = abs == Math.rint(abs) ? Long.toString((long) abs) : DECIMAL.get().format(abs);
            return negative ? "-" + s : s;
        }
        int index = 0;
        while (abs >= 1000 && index < SUFFIXES.length - 1) {
            abs /= 1000;
            index++;
        }
        String number;
        if (abs >= 100) number = Long.toString((long) Math.floor(abs));
        else if (abs >= 10) number = trim(String.format(Locale.ROOT, "%.1f", Math.floor(abs * 10) / 10));
        else number = trim(String.format(Locale.ROOT, "%.2f", Math.floor(abs * 100) / 100));
        return (negative ? "-" : "") + number + SUFFIXES[index];
    }

    /** A rate or amount that stays exact up to 9,999: {@code 9500 -> "9,500"}, {@code 12345 -> "12.3k"}. */
    public static String rate(long value) {
        return value < 10_000 ? grouped(value) : String.format(Locale.ROOT, "%.1fk", value / 1000.0);
    }

    /** At most four characters, for a block face: {@code 950}, {@code 1.5k}, {@code 45k}, {@code 1.2M}. */
    public static String fourChars(long value) {
        if (value < 1_000) return Long.toString(value);
        if (value < 1_000_000) return String.format(Locale.ROOT, value < 10_000 ? "%.1fk" : "%.0fk", value / 1_000.0);
        return String.format(Locale.ROOT, "%.1fM", value / 1_000_000.0);
    }

    /** Whole thousands, for a count in a slot-sized cell: {@code 950 -> "950"}, {@code 1500 -> "1k"}. */
    public static String thousands(long value) {
        return value < 1000 ? Long.toString(value) : (value / 1000) + "k";
    }

    /** Rounded to {@code places} decimals, trailing zeros dropped: {@code (1.5, 2) -> "1.5"}, {@code (2.0, 1) -> "2"}. */
    public static String trimmed(double value, int places) {
        if (!Double.isFinite(value)) return value > 0 ? "∞" : "0";
        return trim(String.format(Locale.ROOT, "%." + places + "f", value));
    }

    /** Exactly one decimal: {@code 2 -> "2.0"}, {@code 1.25 -> "1.3"} (for columns of figures that should line up). */
    public static String oneDecimal(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }

    /** A fraction as a percentage: {@code 0.055 -> "5.5%"}. */
    public static String percent(double fraction) {
        return decimal(fraction * 100.0D) + "%";
    }

    /** Ticks as a duration: {@code "2.5s"}, {@code "3m 20s"}, {@code "1h 5m"}. */
    public static String ticksToTime(long ticks) {
        if (ticks <= 0) return "0s";
        long totalSeconds = ticks / 20;
        if (totalSeconds < 60) return trim(String.format(Locale.ROOT, "%.1f", ticks / 20.0D)) + "s";
        long minutes = totalSeconds / 60;
        if (minutes >= 60) return (minutes / 60) + "h " + (minutes % 60) + "m";
        return minutes + "m " + (totalSeconds % 60) + "s";
    }

    /** Ticks as seconds, to a tenth: {@code 40 -> "2"}, {@code 30 -> "1.5"} (the unit comes from the text around it). */
    public static String seconds(long ticks) {
        return trimmed(ticks / 20.0D, 1);
    }

    /** Whole seconds left on a countdown, rounded up so it only reads 0 when it's over: {@code 1 -> "1"}, {@code 21 -> "2"}. */
    public static String secondsLeft(long ticks) {
        return Long.toString((ticks + 19) / 20);
    }

    private static String trim(String number) {
        if (number.indexOf('.') < 0) return number;
        String s = number.replaceAll("0+$", "");
        return s.endsWith(".") ? s.substring(0, s.length() - 1) : s;
    }
}
