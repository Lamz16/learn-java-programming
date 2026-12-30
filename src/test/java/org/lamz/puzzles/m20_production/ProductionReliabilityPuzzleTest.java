package org.lamz.puzzles.m20_production;

import org.junit.jupiter.api.Test;
import org.lamz.puzzles.m20_production.ProductionReliabilityPuzzle.CursorPage;
import org.lamz.puzzles.m20_production.ProductionReliabilityPuzzle.IdempotencyConflictException;
import org.lamz.puzzles.m20_production.ProductionReliabilityPuzzle.IdempotencyGuard;
import org.lamz.puzzles.m20_production.ProductionReliabilityPuzzle.OrderRow;
import org.lamz.puzzles.m20_production.ProductionReliabilityPuzzle.TokenBucketRateLimiter;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductionReliabilityPuzzleTest {

    private static final class MutableClock extends Clock {
        private Instant current;

        MutableClock(Instant start) {
            this.current = start;
        }

        void advance(Duration duration) {
            this.current = this.current.plus(duration);
        }

        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return current; }
    }

    @Test
    void shouldExecuteOncePerIdempotencyKeyAndRejectMismatchedPayload() {
        var guard = new IdempotencyGuard<String>();
        var charges = new AtomicInteger(0);

        String first = guard.execute("idem-1", "sha256-50k", () -> "TX-" + charges.incrementAndGet());
        String retry = guard.execute("idem-1", "sha256-50k", () -> "TX-" + charges.incrementAndGet());

        assertEquals("TX-1", first);
        assertEquals("TX-1", retry);
        assertEquals(1, charges.get());

        assertThrows(IdempotencyConflictException.class,
            () -> guard.execute("idem-1", "sha256-999k", () -> "TX-" + charges.incrementAndGet()));
        assertEquals(1, charges.get());
    }

    @Test
    void shouldPaginateUsingKeysetCursorWithoutOffset() {
        List<OrderRow> rows = List.of(
            new OrderRow(10), new OrderRow(30), new OrderRow(20),
            new OrderRow(50), new OrderRow(40)
        );

        CursorPage<OrderRow> page1 = ProductionReliabilityPuzzle.paginateDescending(rows, null, 2);
        assertEquals(List.of(new OrderRow(50), new OrderRow(40)), page1.items());
        assertTrue(page1.hasNext());
        assertEquals(40L, page1.nextCursorId());

        CursorPage<OrderRow> page2 = ProductionReliabilityPuzzle.paginateDescending(rows, page1.nextCursorId(), 2);
        assertEquals(List.of(new OrderRow(30), new OrderRow(20)), page2.items());
        assertTrue(page2.hasNext());
        assertEquals(20L, page2.nextCursorId());

        CursorPage<OrderRow> page3 = ProductionReliabilityPuzzle.paginateDescending(rows, page2.nextCursorId(), 2);
        assertEquals(List.of(new OrderRow(10)), page3.items());
        assertFalse(page3.hasNext());
        assertNull(page3.nextCursorId());
    }

    @Test
    void shouldAllowRequestsUpToCapacityAndRefillOverTime() {
        var clock = new MutableClock(Instant.parse("2026-12-30T00:00:00Z"));
        var limiter = new TokenBucketRateLimiter(2, Duration.ofSeconds(10), clock);

        assertTrue(limiter.tryAcquire());
        assertTrue(limiter.tryAcquire());
        assertFalse(limiter.tryAcquire());

        clock.advance(Duration.ofSeconds(5));
        assertFalse(limiter.tryAcquire());

        clock.advance(Duration.ofSeconds(5));
        assertTrue(limiter.tryAcquire());
        assertFalse(limiter.tryAcquire());
    }
}
