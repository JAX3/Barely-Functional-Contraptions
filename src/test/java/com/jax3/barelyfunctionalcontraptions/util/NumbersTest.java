package com.jax3.barelyfunctionalcontraptions.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NumbersTest {
    @Test
    void grouped() {
        assertEquals("2,064", Numbers.grouped(2064));
        assertEquals("0", Numbers.grouped(0));
    }

    @Test
    void compact() {
        assertEquals("950", Numbers.compact(950));
        assertEquals("57.6", Numbers.compact(57.6));
        assertEquals("45.2k", Numbers.compact(45_200));
        assertEquals("100k", Numbers.compact(100_000));
        assertEquals("2.14G", Numbers.compact(Integer.MAX_VALUE));
        assertEquals("1.5M", Numbers.compact(1_500_000));
    }

    @Test
    void percentAndTime() {
        assertEquals("5.5%", Numbers.percent(0.055));
        assertEquals("100%", Numbers.percent(1.0));
        assertEquals("30s", Numbers.ticksToTime(600));
        assertEquals("1m 0s", Numbers.ticksToTime(1200));
        assertEquals("1s", Numbers.ticksToTime(20));
        assertEquals("0.5s", Numbers.ticksToTime(10));
    }

    @Test
    void tightSpacesAndCountdowns() {
        assertEquals("9,500", Numbers.rate(9500));
        assertEquals("12.3k", Numbers.rate(12_345));
        assertEquals("950", Numbers.fourChars(950));
        assertEquals("1.5k", Numbers.fourChars(1500));
        assertEquals("45k", Numbers.fourChars(45_200));
        assertEquals("1.2M", Numbers.fourChars(1_200_000));
        assertEquals("1k", Numbers.thousands(1500));
        assertEquals("950", Numbers.thousands(950));
        assertEquals("2", Numbers.secondsLeft(21));
        assertEquals("0", Numbers.secondsLeft(0));
        assertEquals("1.5", Numbers.seconds(30));
        assertEquals("2", Numbers.seconds(40));
    }

    @Test
    void trimmedDropsTrailingZerosAndThePoint() {
        assertEquals("1.5", Numbers.trimmed(1.5, 2));
        assertEquals("2", Numbers.trimmed(1.999, 2)); // the Blaze Furnace's old format gave "2."
        assertEquals("1.25", Numbers.trimmed(1.25, 2));
        assertEquals("3", Numbers.trimmed(3.0, 1));
        assertEquals("2.0", Numbers.oneDecimal(2));
    }
}
