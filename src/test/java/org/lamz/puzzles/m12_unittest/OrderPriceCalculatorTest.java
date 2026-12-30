package org.lamz.puzzles.m12_unittest;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Modul 12 — Lengkapi unit test di sini untuk menemukan 3 bug di {@link OrderPriceCalculator},
 * lalu perbaiki implementasinya sampai seluruh test hijau!
 */
class OrderPriceCalculatorTest {

    private final OrderPriceCalculator calculator = new OrderPriceCalculator();

    @Test
    @DisplayName("Guest tanpa kupon membayar harga penuh")
    void shouldChargeFullPriceForGuest() {
        BigDecimal total = calculator.calculateTotal(new BigDecimal("50000"), false, null);
        assertEquals(0, new BigDecimal("50000.00").compareTo(total));
    }

    @Test
    @DisplayName("VIP tepat di batas 100.000 harus tetap dapat diskon 10%")
    void shouldApplyVipDiscountAtExactThreshold() {
        BigDecimal total = calculator.calculateTotal(new BigDecimal("100000"), true, null);
        assertEquals(0, new BigDecimal("90000.00").compareTo(total));
    }

    @ParameterizedTest
    @ValueSource(strings = {"HEMAT20K", "hemat20k", " HeMaT20k "})
    @DisplayName("Kode kupon harus di-strip dan case-insensitive")
    void shouldApplyCouponCaseInsensitively(String code) {
        BigDecimal total = calculator.calculateTotal(new BigDecimal("50000"), false, code);
        assertEquals(0, new BigDecimal("30000.00").compareTo(total));
    }

    @Test
    @DisplayName("Total tidak boleh negatif jika kupon melebihi subtotal")
    void shouldFloorTotalAtZero() {
        BigDecimal total = calculator.calculateTotal(new BigDecimal("10000"), false, "HEMAT20K");
        assertEquals(0, BigDecimal.ZERO.compareTo(total));
    }

    @Test
    @DisplayName("Subtotal negatif atau null harus melempar IllegalArgumentException")
    void shouldRejectInvalidSubtotal() {
        assertThrows(IllegalArgumentException.class,
            () -> calculator.calculateTotal(new BigDecimal("-1"), false, null));
        assertThrows(IllegalArgumentException.class,
            () -> calculator.calculateTotal(null, false, null));
    }
}
