package org.lamz.puzzles.m06_lambda;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Modul 06 — Java Lambda & Functional Interface Puzzle.
 */
public final class LambdaPuzzle {

    private LambdaPuzzle() {
    }

    /**
     * Gabungkan seluruh predicate dengan logika AND (jika list kosong -> selalu true).
     */
    public static <T> Predicate<T> allOf(List<Predicate<T>> predicates) {
        throw new UnsupportedOperationException("TODO: implement allOf");
    }

    /**
     * Rangkai daftar fungsi {@code Unary/Function<T, T>} secara berurutan (dari index 0 ke akhir)
     * memakai {@code Function::andThen}.
     */
    public static <T> Function<T, T> composePipeline(List<Function<T, T>> steps) {
        throw new UnsupportedOperationException("TODO: implement composePipeline");
    }

    /**
     * Jalankan {@code action.get()} maksimal {@code maxAttempts} kali sampai berhasil tanpa exception.
     * Jika seluruh percobaan gagal, lempar ulang exception terakhir.
     */
    public static <T> T retry(int maxAttempts, Supplier<T> action) {
        throw new UnsupportedOperationException("TODO: implement retry");
    }
}
