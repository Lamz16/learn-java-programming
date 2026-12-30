package org.lamz.puzzles.m02_oop;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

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
            if (accountId == null || accountId.isBlank() || initialBalance == null || initialBalance.compareTo(BigDecimal.ZERO) <= 0) {
                throw new InsufficientBalanceException("Account ID is null or zero");
            }

            this.accountId = accountId;
            this.balance = initialBalance;
        }

        public String getAccountId() {
            return accountId;
        }

        public BigDecimal getBalance() {
            return balance;
        }

        /** Tambah saldo. Tolak amount null atau <= 0 dengan IllegalArgumentException. */
        public void deposit(BigDecimal amount) {
            if (amount == null ||  amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Invalid amount");
            }
            this.balance = this.balance.add(amount);
        }

        /**
         * Kurangi saldo. Tolak amount null atau <= 0 dengan IllegalArgumentException.
         * Jika saldo tidak cukup, lempar {@link InsufficientBalanceException}.
         */
        public void withdraw(BigDecimal amount) {
            if (amount == null ||  amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Invalid amount");
            }

            if (this.balance.compareTo(amount) <= 0) {
                throw new InsufficientBalanceException("Saldo tidak cukup: " + balance);
            }

            this.balance = this.balance.subtract(amount);
        }
    }

    /** Kontrak polymorphism untuk strategi diskon. */
    public interface DiscountPolicy {
        BigDecimal applyDiscount(BigDecimal price);
    }

    /** Kembalikan strategi diskon persentase (mis. 0.10 = diskon 10%, dibulatkan HALF_UP scale 2). */
    public static DiscountPolicy percentageDiscount(BigDecimal rate) {
        if (rate == null ) {
            throw new IllegalArgumentException("Invalid rate");
        }

        return price -> price.subtract(price.multiply(rate)).setScale(2, RoundingMode.HALF_UP);
    }

    /** Kembalikan strategi diskon nominal tetap (harga akhir tidak boleh negatif; minimal 0). */
    public static DiscountPolicy flatDiscount(BigDecimal flatAmount) {
        if (flatAmount == null || flatAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid flat amount");
        }

        return price -> price.subtract(flatAmount).max(BigDecimal.ZERO);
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
            if (this == o) return true;
            if (!(o instanceof SkuKey other)) return false;
            return Objects.equals(code, other.code);
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.code);
        }
    }
}
