package org.lamz.puzzles.m14_database;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MiniConnectionAndTxPuzzleTest {

    @Test
    void shouldBorrowAndReturnConnectionsToPool() {
        var pool = new MiniConnectionAndTxPuzzle.MiniConnectionPool(2);

        try (var c1 = pool.borrow(); var c2 = pool.borrow()) {
            assertEquals(2, pool.activeConnections());
            assertThrows(IllegalStateException.class, pool::borrow);
        }

        assertEquals(0, pool.activeConnections());
    }

    @Test
    void shouldCommitTransferWhenNoFailureOccurs() {
        Map<String, BigDecimal> ledger = new HashMap<>(Map.of(
            "A", new BigDecimal("100000"),
            "B", new BigDecimal("50000")
        ));

        MiniConnectionAndTxPuzzle.transferAtomic(ledger, "A", "B", new BigDecimal("30000"), () -> {});

        assertEquals(0, new BigDecimal("70000").compareTo(ledger.get("A")));
        assertEquals(0, new BigDecimal("80000").compareTo(ledger.get("B")));
    }

    @Test
    void shouldRollbackSenderDebitWhenStepFails() {
        Map<String, BigDecimal> ledger = new HashMap<>(Map.of(
            "A", new BigDecimal("100000"),
            "B", new BigDecimal("50000")
        ));

        assertThrows(RuntimeException.class, () -> MiniConnectionAndTxPuzzle.transferAtomic(
            ledger, "A", "B", new BigDecimal("30000"),
            () -> {
                throw new RuntimeException("DB timeout saat kredit penerima");
            }
        ));

        assertEquals(0, new BigDecimal("100000").compareTo(ledger.get("A")));
        assertEquals(0, new BigDecimal("50000").compareTo(ledger.get("B")));
    }
}
