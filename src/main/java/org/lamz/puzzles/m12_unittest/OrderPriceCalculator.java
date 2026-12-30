package org.lamz.puzzles.m12_unittest;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Modul 12 — Bug Hunt Puzzle!
 *
 * <p>Aturan bisnis yang BENAR:
 * <ol>
 *   <li>subtotal harus tidak null dan >= 0 (jika tidak, lempar IllegalArgumentException).</li>
 *   <li>Jika member VIP dan subtotal >= 100.000 -> diskon 10%.</li>
 *   <li>Jika kode kupon "HEMAT20K" -> potongan tambahan 20.000 (case-insensitive, di-strip).</li>
 *   <li>Total setelah diskon tidak boleh negatif (minimal 0).</li>
 *   <li>Bulatkan HALF_UP ke 2 angka desimal.</li>
 * </ol>
 *
 * <p>PERINGATAN: Implementasi di bawah ini mengandung 3 BUG tersembunyi!
 * Tulis unit test di {@code OrderPriceCalculatorTest} untuk mengungkap semua bug-nya, lalu perbaiki!
 */
public class OrderPriceCalculator {

    private static final BigDecimal VIP_THRESHOLD = new BigDecimal("100000");
    private static final BigDecimal VIP_RATE = new BigDecimal("0.10");
    private static final BigDecimal COUPON_VALUE = new BigDecimal("20000");

    public BigDecimal calculateTotal(BigDecimal subtotal, boolean isVip, String couponCode) {
        if (subtotal == null || subtotal.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("subtotal tidak valid");
        }

        BigDecimal total = subtotal;

        if (isVip && subtotal.compareTo(VIP_THRESHOLD) > 0) {
            total = total.subtract(subtotal.multiply(VIP_RATE));
        }

        if ("HEMAT20K".equals(couponCode)) {
            total = total.subtract(COUPON_VALUE);
        }

        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
