/*
 * Copyright 2026 Febasi
 * SPDX-License-Identifier: Apache-2.0
 */
package br.com.febasi.touchstone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class FinenessTest {

    @ParameterizedTest
    @CsvSource({"24, 1000", "22, 917", "18, 750", "14, 583", "10, 417", "9, 375", "0, 0"})
    void karatsConvertToPerMilleRoundedHalfUp(int karats, int perMille) {
        assertEquals(perMille, Fineness.ofKarats(karats).perMille());
    }

    @ParameterizedTest
    @CsvSource({"1000, 24", "999, 24", "916, 22", "750, 18", "585, 14", "583, 14", "375, 9", "0, 0"})
    void perMilleRoundsToTheNearestKarat(int perMille, int karats) {
        assertEquals(karats, Fineness.ofPerMille(perMille).nearestKarat());
    }

    @Test
    void karatsAreExact() {
        assertEquals(18.0, Fineness.ofPerMille(750).karats());
        assertEquals(24.0, Fineness.PURE.karats());
    }

    @Test
    void hallmarks() {
        Fineness gold = Fineness.ofKarats(18);
        assertEquals("750", gold.hallmark());
        assertEquals("18K", gold.karatHallmark());
        assertEquals("090", Fineness.ofPerMille(90).hallmark());
        assertEquals("750 (18K)", gold.toString());
    }

    @ParameterizedTest
    @CsvSource({"750, 750", "18K, 750", "18k, 750", "' 585 ', 585", "24K, 1000", "1000, 1000"})
    void parsesBothHallmarkForms(String text, int perMille) {
        assertEquals(perMille, Fineness.parse(text).perMille());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "K", "18 K", "999.9", "-1", "abc", "75O", "10000"})
    void rejectsMalformedHallmarks(String text) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> Fineness.parse(text));
        assertTrue(e.getMessage().startsWith("hallmark must be"), e.getMessage());
    }

    @Test
    void rejectsOutOfRangeValues() {
        assertThrows(IllegalArgumentException.class, () -> Fineness.ofPerMille(1001));
        assertThrows(IllegalArgumentException.class, () -> Fineness.ofPerMille(-1));
        assertThrows(IllegalArgumentException.class, () -> Fineness.ofKarats(25));
        assertThrows(IllegalArgumentException.class, () -> Fineness.parse("25K"));
        assertThrows(IllegalArgumentException.class, () -> Fineness.parse(null));
    }

    @Test
    void ordersByFineness() {
        assertTrue(Fineness.ofKarats(14).compareTo(Fineness.ofKarats(18)) < 0);
        assertEquals(0, Fineness.parse("18K").compareTo(Fineness.ofPerMille(750)));
    }

    @Test
    void fineGoldIsTheMassTimesTheFineness() {
        assertEquals(0, new BigDecimal("7.5").compareTo(Fineness.ofKarats(18).fineGold(BigDecimal.TEN)));
        assertEquals(0, new BigDecimal("2.925").compareTo(Fineness.ofPerMille(585).fineGold(new BigDecimal("5"))));
        assertEquals(0, BigDecimal.ZERO.compareTo(Fineness.ofPerMille(0).fineGold(BigDecimal.ONE)));
        assertThrows(IllegalArgumentException.class, () -> Fineness.PURE.fineGold(new BigDecimal("-1")));
    }
}
