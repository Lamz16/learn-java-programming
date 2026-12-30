package org.lamz.puzzles.m15_thread;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConcurrencyPuzzleTest {

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void shouldCountWithoutRaceCondition() {
        assertEquals(50_000, ConcurrencyPuzzle.runThreadSafeCounter(50, 1_000));
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void shouldTransferBidirectionallyWithoutDeadlock() {
        var a = new ConcurrencyPuzzle.Wallet(1L, new BigDecimal("10000"));
        var b = new ConcurrencyPuzzle.Wallet(2L, new BigDecimal("10000"));

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 500; i++) {
                executor.submit(() -> ConcurrencyPuzzle.transferDeadlockFree(a, b, BigDecimal.ONE));
                executor.submit(() -> ConcurrencyPuzzle.transferDeadlockFree(b, a, BigDecimal.ONE));
            }
        }

        assertEquals(0, new BigDecimal("10000").compareTo(a.getBalance()));
        assertEquals(0, new BigDecimal("10000").compareTo(b.getBalance()));
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void shouldRunTasksInParallelPreservingOrder() {
        List<Supplier<String>> tasks = List.of(
            () -> "USER",
            () -> "ORDERS",
            () -> "NOTIFICATIONS"
        );
        assertEquals(List.of("USER", "ORDERS", "NOTIFICATIONS"),
            ConcurrencyPuzzle.runAllOnVirtualThreads(tasks));
    }
}
