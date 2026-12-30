package org.lamz.puzzles.m04_generics;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * Modul 04 — Java Generics & PECS Puzzle.
 */
public final class GenericsPuzzle {

    private GenericsPuzzle() {
    }

    /** Wrapper API response generik yang mendukung transformasi map() tanpa merusak tipe data. */
    public record ApiResult<T>(boolean success, T data, String errorMessage) {

        public static <T> ApiResult<T> ok(T data) {
            return new ApiResult<>(true, data, null);
        }

        public static <T> ApiResult<T> fail(String errorMessage) {
            return new ApiResult<>(false, null, errorMessage);
        }

        /**
         * Jika success, transformasikan {@code data} memakai {@code mapper} dan kembalikan {@code ApiResult.ok(...)}.
         * Jika gagal, teruskan {@code errorMessage} sebagai {@code ApiResult.fail(...)}.
         */
        public <R> ApiResult<R> map(Function<? super T, ? extends R> mapper) {
            throw new UnsupportedOperationException("TODO: implement map");
        }
    }

    /**
     * Covariant wildcard (? extends): jumlahkan semua Number sebagai double.
     * Harus bisa menerima {@code List<Integer>}, {@code List<Double>}, {@code List<BigDecimal>}, dll!
     */
    public static double sumNumbers(List<? extends Number> numbers) {
        throw new UnsupportedOperationException("TODO: implement sumNumbers");
    }

    /**
     * PECS lengkap (Producer Extends, Consumer Super):
     * Salin semua elemen dari {@code source} ke {@code destination}.
     */
    public static <T> void copyAll(List<? extends T> source, List<? super T> destination) {
        throw new UnsupportedOperationException("TODO: implement copyAll");
    }

    /**
     * Bounded type parameter: cari elemen terbesar dalam list berdasarkan {@link Comparable}.
     * Kembalikan {@link Optional#empty()} jika list kosong.
     */
    public static <T extends Comparable<? super T>> Optional<T> findMax(List<T> items) {
        throw new UnsupportedOperationException("TODO: implement findMax");
    }
}
