package org.lamz.puzzles.m18_patterns;

import org.junit.jupiter.api.Test;
import org.lamz.puzzles.m18_patterns.BackendPatternPuzzle.PageQuery;
import org.lamz.puzzles.m18_patterns.BackendPatternPuzzle.PaymentDispatcher;
import org.lamz.puzzles.m18_patterns.BackendPatternPuzzle.PaymentStrategy;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BackendPatternPuzzleTest {

    @Test
    void shouldDispatchPaymentWithoutIfElse() {
        PaymentStrategy qris = new PaymentStrategy() {
            @Override public String code() { return "QRIS"; }
            @Override public String charge(BigDecimal amount) { return "QRIS:" + amount; }
        };
        PaymentStrategy va = new PaymentStrategy() {
            @Override public String code() { return "VA"; }
            @Override public String charge(BigDecimal amount) { return "VA:" + amount; }
        };

        var dispatcher = new PaymentDispatcher(List.of(qris, va));
        assertEquals("QRIS:50000", dispatcher.pay("QRIS", new BigDecimal("50000")));
        assertEquals("VA:75000", dispatcher.pay("VA", new BigDecimal("75000")));
        assertThrows(IllegalArgumentException.class, () -> dispatcher.pay("CRYPTO", BigDecimal.TEN));
    }

    @Test
    void shouldDecorateActionWithRetry() {
        var calls = new AtomicInteger(0);
        var reliable = BackendPatternPuzzle.withRetry(3, () -> {
            if (calls.incrementAndGet() < 2) {
                throw new RuntimeException("temporary failure");
            }
            return "SUCCESS";
        });
        assertEquals("SUCCESS", reliable.get());
        assertEquals(2, calls.get());
    }

    @Test
    void shouldBuildValidatedPageQuery() {
        PageQuery query = PageQuery.builder()
            .page(2)
            .size(50)
            .sortBy("createdAt")
            .ascending(false)
            .build();

        assertEquals(2, query.page());
        assertEquals(50, query.size());
        assertEquals("createdAt", query.sortBy());
        assertFalse(query.ascending());

        assertThrows(IllegalArgumentException.class, () -> PageQuery.builder().size(500).build());
        assertThrows(IllegalArgumentException.class, () -> PageQuery.builder().page(-1).build());
    }
}
