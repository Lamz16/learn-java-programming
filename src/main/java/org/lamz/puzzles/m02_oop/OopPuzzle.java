package org.lamz.puzzles.m02_oop;

import java.math.BigDecimal;

/**
 * Modul 02 — Java OOP Puzzle.
 *
 * <p>Selesaikan encapsulation, custom exception (RuntimeException), polymorphism,
 * serta kontrak {@code equals}/{@code hashCode}.
 */
public final class OopPuzzle {

    private OopPuzzle() {
    }

    /** Custom business exception (unchecked agar kompatibel dengan default rollback @Transactional). */
    public static class InsufficientBalanceException extends RuntimeException {
        public InsufficientBalanceException(String message) {
            super(message);
        }
    }

    /**
     * Domain object dengan encapsulation ketat (tidak ada setter publik untuk balance!).
     */
    public static class BankAccount {
        private final String accountId;
        private BigDecimal balance;

        public BankAccount(String accountId, BigDecimal initialBalance) {
            throw new UnsupportedOperationException("TODO: validasi accountId tidak blank & initialBalance >= 0");
        }

        public String getAccountId() {
            return accountId;
        }

        public BigDecimal getBalance() {
            return balance;
        }

        /** Tambah saldo. Tolak amount null atau <= 0 dengan IllegalArgumentException. */
        public void deposit(BigDecimal amount) {
            throw new UnsupportedOperationException("TODO: implement deposit");
        }

        /**
         * Kurangi saldo. Tolak amount null atau <= 0 dengan IllegalArgumentException.
         * Jika saldo tidak cukup, lempar {@link InsufficientBalanceException}.
         */
        public void withdraw(BigDecimal amount) {
            throw new UnsupportedOperationException("TODO: implement withdraw");
        }
    }

    /** Kontrak polymorphism untuk strategi diskon. */
    public interface DiscountPolicy {
        BigDecimal applyDiscount(BigDecimal price);
    }

    /** Kembalikan strategi diskon persentase (mis. 0.10 = diskon 10%, dibulatkan HALF_UP scale 2). */
    public static DiscountPolicy percentageDiscount(BigDecimal rate) {
        throw new UnsupportedOperationException("TODO: implement percentageDiscount");
    }

    /** Kembalikan strategi diskon nominal tetap (harga akhir tidak boleh negatif; minimal 0). */
    public static DiscountPolicy flatDiscount(BigDecimal flatAmount) {
        throw new UnsupportedOperationException("TODO: implement flatDiscount");
    }

    /**
     * Value object key untuk HashMap/HashSet.
     * TODO: perbaiki equals() dan hashCode() agar dua SkuKey dengan code yang sama (case-insensitive)
     * dianggap identik di dalam HashSet/HashMap!
     */
    public static final class SkuKey {
        private final String code;

        public SkuKey(String code) {
            if (code == null || code.isBlank()) {
                throw new IllegalArgumentException("SKU wajib diisi");
            }
            this.code = code.strip().toUpperCase();
        }

        public String getCode() {
            return code;
        }

        @Override
        public boolean equals(Object o) {
            throw new UnsupportedOperationException("TODO: implement equals");
        }

        @Override
        public int hashCode() {
            throw new UnsupportedOperationException("TODO: implement hashCode");
        }
    }
}
