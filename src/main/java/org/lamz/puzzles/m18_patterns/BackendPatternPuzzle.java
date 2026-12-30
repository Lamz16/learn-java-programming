package org.lamz.puzzles.m18_patterns;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Supplier;

/**
 * Modul 18 — Design Patterns & SOLID Puzzle (Strategy, Decorator, Builder).
 */
public final class BackendPatternPuzzle {

    private BackendPatternPuzzle() {
    }

    /** Kontrak Strategy Pattern untuk berbagai metode pembayaran. */
    public interface PaymentStrategy {
        String code();

        String charge(BigDecimal amount);
    }

    /**
     * Dispatcher tanpa {@code if-else}: daftarkan semua strategy ke dalam Map berdasarkan {@code code()},
     * lalu saat {@code pay(code, amount)} cari strategy tersebut (jika tidak ada lempar {@link IllegalArgumentException}).
     */
    public static class PaymentDispatcher {
        public PaymentDispatcher(List<PaymentStrategy> strategies) {
            throw new UnsupportedOperationException("TODO: bangun Map<String, PaymentStrategy> unmodifiable");
        }

        public String pay(String code, BigDecimal amount) {
            throw new UnsupportedOperationException("TODO: implement pay");
        }
    }

    /**
     * Decorator Pattern: bungkus {@code action} menjadi {@code Supplier<T>} baru yang mencoba ulang
     * hingga {@code maxAttempts} kali sebelum melempar exception terakhir.
     */
    public static <T> Supplier<T> withRetry(int maxAttempts, Supplier<T> action) {
        throw new UnsupportedOperationException("TODO: implement withRetry");
    }

    /**
     * Immutable Builder Pattern untuk query pagination (menghindari telescoping constructor).
     */
    public record PageQuery(int page, int size, String sortBy, boolean ascending) {

        public static Builder builder() {
            return new Builder();
        }

        public static final class Builder {
            private int page = 0;
            private int size = 20;
            private String sortBy = "id";
            private boolean ascending = true;

            public Builder page(int page) {
                throw new UnsupportedOperationException("TODO: set page & validasi >= 0");
            }

            public Builder size(int size) {
                throw new UnsupportedOperationException("TODO: set size & validasi 1..100");
            }

            public Builder sortBy(String sortBy) {
                throw new UnsupportedOperationException("TODO: set sortBy");
            }

            public Builder ascending(boolean ascending) {
                throw new UnsupportedOperationException("TODO: set ascending");
            }

            public PageQuery build() {
                throw new UnsupportedOperationException("TODO: return new PageQuery(...)");
            }
        }
    }
}
