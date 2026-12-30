package org.lamz.puzzles.m02_oop;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OopPuzzleTest {

    @Test
    void shouldProtectBankAccountInvariants() {
        var account = new OopPuzzle.BankAccount("ACC-1", new BigDecimal("100000"));
        account.deposit(new BigDecimal("50000"));
        assertEquals(0, new BigDecimal("150000").compareTo(account.getBalance()));

        account.withdraw(new BigDecimal("40000"));
        assertEquals(0, new BigDecimal("110000").compareTo(account.getBalance()));

        assertThrows(OopPuzzle.InsufficientBalanceException.class,
            () -> account.withdraw(new BigDecimal("200000")));
        assertThrows(IllegalArgumentException.class,
            () -> account.deposit(new BigDecimal("-10")));
    }

    @Test
    void shouldApplyDiscountPolymorphically() {
        OopPuzzle.DiscountPolicy pct = OopPuzzle.percentageDiscount(new BigDecimal("0.10"));
        OopPuzzle.DiscountPolicy flat = OopPuzzle.flatDiscount(new BigDecimal("50000"));

        assertEquals(0, new BigDecimal("90000.00").compareTo(pct.applyDiscount(new BigDecimal("100000"))));
        assertEquals(0, BigDecimal.ZERO.compareTo(flat.applyDiscount(new BigDecimal("30000"))));
        assertEquals(0, new BigDecimal("25000").compareTo(flat.applyDiscount(new BigDecimal("75000"))));
    }

    @Test
    void shouldWorkInsideHashSetWithProperEqualsAndHashCode() {
        Set<OopPuzzle.SkuKey> set = new HashSet<>();
        set.add(new OopPuzzle.SkuKey("sku-001"));
        assertTrue(set.contains(new OopPuzzle.SkuKey(" SKU-001 ")));
        assertEquals(1, set.size());
    }
}
