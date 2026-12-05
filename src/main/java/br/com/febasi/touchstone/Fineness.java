/*
 * Copyright 2026 Febasi
 * SPDX-License-Identifier: Apache-2.0
 */
package br.com.febasi.touchstone;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Objects;

/**
 * The fineness of gold in parts per thousand (per mille), from 0 to 1000.
 *
 * <p>Karats measure the same thing in twenty-fourths. This type uses the arithmetic
 * convention: 24K is 1000 per mille (pure gold), and a karat value converts with
 * {@code karats * 1000 / 24}, rounded half up. 18K is therefore 750 and 14K is 583. The
 * commercial marks "999.9" (four nines) and "999" both count as 24K, and legal standards
 * such as 585 for 14K or 916 for 22K are plain per mille values here.
 *
 * @param perMille parts of gold per thousand, from 0 to 1000
 */
public record Fineness(int perMille) implements Comparable<Fineness> {

    /** The most karats a fineness can have. */
    public static final int MAX_KARATS = 24;

    /** Pure gold: 1000 per mille, 24K. */
    public static final Fineness PURE = new Fineness(1000);

    /**
     * Creates a fineness.
     *
     * @throws IllegalArgumentException when {@code perMille} is below 0 or above 1000
     */
    public Fineness {
        if (perMille < 0 || perMille > 1000) {
            throw new IllegalArgumentException(
                    "fineness must be from 0 to 1000 per mille, got " + perMille);
        }
    }

    /**
     * The fineness of {@code perMille} parts per thousand.
     *
     * @throws IllegalArgumentException when {@code perMille} is below 0 or above 1000
     */
    public static Fineness ofPerMille(int perMille) {
        return new Fineness(perMille);
    }

    /**
     * The fineness of a karat value: {@code karats * 1000 / 24}, rounded half up.
     *
     * @throws IllegalArgumentException when {@code karats} is below 0 or above 24
     */
    public static Fineness ofKarats(int karats) {
        if (karats < 0 || karats > MAX_KARATS) {
            throw new IllegalArgumentException("karats must be from 0 to 24, got " + karats);
        }
        return new Fineness((karats * 2000 + MAX_KARATS) / (2 * MAX_KARATS));
    }

    /**
     * Reads a hallmark: per mille digits ({@code "750"}) or karats followed by {@code K} or
     * {@code k} ({@code "18K"}). Surrounding spaces are ignored.
     *
     * @throws IllegalArgumentException when the text is neither form, or out of range
     */
    public static Fineness parse(String hallmark) {
        if (hallmark == null) {
            throw new IllegalArgumentException("hallmark must not be null");
        }
        String text = hallmark.strip();
        boolean karat = text.endsWith("K") || text.endsWith("k");
        String digits = karat ? text.substring(0, text.length() - 1) : text;
        if (digits.isEmpty() || digits.length() > 4 || !digits.chars().allMatch(c -> c >= '0' && c <= '9')) {
            throw new IllegalArgumentException(
                    "hallmark must be per mille digits such as \"750\" or karats such as \"18K\", got \""
                            + hallmark + "\"");
        }
        int value = Integer.parseInt(digits);
        return karat ? ofKarats(value) : ofPerMille(value);
    }

    /** The karats of this fineness, exactly: {@code perMille * 24 / 1000}. */
    public double karats() {
        return perMille * (double) MAX_KARATS / 1000;
    }

    /** The nearest whole karat, rounded half up: 750 is 18, 585 is 14, 999 is 24. */
    public int nearestKarat() {
        return (perMille * 2 * MAX_KARATS + 1000) / 2000;
    }

    /** The per mille hallmark, at least three digits: {@code "750"}, {@code "090"}, {@code "1000"}. */
    public String hallmark() {
        return String.format(Locale.ROOT, "%03d", perMille);
    }

    /** The karat hallmark of the nearest whole karat: {@code "18K"}. */
    public String karatHallmark() {
        return nearestKarat() + "K";
    }

    /**
     * The mass of pure gold in an item of this fineness: {@code mass * perMille / 1000}, in the
     * unit of {@code mass}. 10 grams of 750 hold 7.5 grams of gold.
     *
     * @throws IllegalArgumentException when {@code mass} is negative
     * @since 1.1.0
     */
    public BigDecimal fineGold(BigDecimal mass) {
        Objects.requireNonNull(mass, "mass");
        if (mass.signum() < 0) {
            throw new IllegalArgumentException("mass must not be negative, got " + mass);
        }
        return mass.multiply(BigDecimal.valueOf(perMille)).movePointLeft(3).stripTrailingZeros();
    }

    @Override
    public int compareTo(Fineness other) {
        return Integer.compare(perMille, other.perMille);
    }

    @Override
    public String toString() {
        return hallmark() + " (" + karatHallmark() + ")";
    }
}
