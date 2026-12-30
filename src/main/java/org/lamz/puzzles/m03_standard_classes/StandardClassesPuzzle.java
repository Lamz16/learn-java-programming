package org.lamz.puzzles.m03_standard_classes;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Modul 03 — Java Standard Classes Puzzle.
 */
public final class StandardClassesPuzzle {

    private StandardClassesPuzzle() {
    }

    /**
     * Bagi {@code total} secara rata ke {@code parts} bagian, dibulatkan HALF_UP ke 2 angka desimal.
     * Tolak parts <= 0 atau total null dengan IllegalArgumentException.
     */
    public static BigDecimal splitBill(BigDecimal total, int parts) {
        throw new UnsupportedOperationException("TODO: implement splitBill");
    }

    /**
     * Cek apakah dua nominal BigDecimal bernilai sama secara matematis (abaikan beda scale seperti 10.0 vs 10.00).
     * Null-safe: dua-duanya null -> true, salah satu null -> false.
     */
    public static boolean isSameMoney(BigDecimal a, BigDecimal b) {
        throw new UnsupportedOperationException("TODO: implement isSameMoney");
    }

    /**
     * Ambil nilai dari Optional; jika kosong, panggil supplier fallback secara LAZY
     * (supplier TIDAK boleh dipanggil jika Optional ada isinya!).
     */
    public static String resolveWithLazyFallback(Optional<String> maybeValue, Supplier<String> fallback) {
        throw new UnsupportedOperationException("TODO: implement resolveWithLazyFallback");
    }

    /**
     * Masking nomor telepon agar aman dicatat di log:
     * Sisakan 4 digit awal dan 4 digit akhir, sisanya ganti '*'.
     * Contoh: "081234567890" -> "0812****7890".
     * Jika panjang <= 8, kembalikan "****". Jika null/blank, kembalikan "".
     */
    public static String maskPhoneForLog(String phone) {
        throw new UnsupportedOperationException("TODO: implement maskPhoneForLog");
    }

    /**
     * Gabungkan hanya item non-blank (di-strip) menjadi satu String dipisah ", ".
     * Gunakan StringBuilder atau StringJoiner/Stream — hindari concat '+' di dalam loop.
     */
    public static String joinNonBlank(List<String> items) {
        throw new UnsupportedOperationException("TODO: implement joinNonBlank");
    }
}
