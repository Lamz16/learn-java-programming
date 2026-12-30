package org.lamz.puzzles.m03_standard_classes;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StandardClassesPuzzleTest {

    @Test
    void shouldSplitBillWithRounding() {
        assertEquals(0, new BigDecimal("33.33").compareTo(StandardClassesPuzzle.splitBill(new BigDecimal("100"), 3)));
        assertThrows(IllegalArgumentException.class, () -> StandardClassesPuzzle.splitBill(new BigDecimal("100"), 0));
    }

    @Test
    void shouldCompareMoneyIgnoringScale() {
        assertTrue(StandardClassesPuzzle.isSameMoney(new BigDecimal("100.0"), new BigDecimal("100.00")));
        assertTrue(StandardClassesPuzzle.isSameMoney(null, null));
        assertFalse(StandardClassesPuzzle.isSameMoney(new BigDecimal("10"), null));
        assertFalse(StandardClassesPuzzle.isSameMoney(new BigDecimal("10.01"), new BigDecimal("10.00")));
    }

    @Test
    void shouldNotInvokeFallbackWhenOptionalIsPresent() {
        var calls = new AtomicInteger(0);
        String present = StandardClassesPuzzle.resolveWithLazyFallback(
            Optional.of("CACHE_HIT"),
            () -> {
                calls.incrementAndGet();
                return "DB_QUERY";
            }
        );
        assertEquals("CACHE_HIT", present);
        assertEquals(0, calls.get());

        String absent = StandardClassesPuzzle.resolveWithLazyFallback(
            Optional.empty(),
            () -> {
                calls.incrementAndGet();
                return "DB_QUERY";
            }
        );
        assertEquals("DB_QUERY", absent);
        assertEquals(1, calls.get());
    }

    @Test
    void shouldMaskPhoneSafely() {
        assertEquals("0812****7890", StandardClassesPuzzle.maskPhoneForLog("081234567890"));
        assertEquals("****", StandardClassesPuzzle.maskPhoneForLog("081234"));
        assertEquals("", StandardClassesPuzzle.maskPhoneForLog("   "));
    }

    @Test
    void shouldJoinNonBlankValues() {
        assertEquals("java, spring, boot",
            StandardClassesPuzzle.joinNonBlank(Arrays.asList(" java ", "", null, "  ", "spring", "boot ")));
    }
}
