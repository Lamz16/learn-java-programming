package org.lamz.puzzles.m08_datetime;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DateTimePuzzleTest {

    @Test
    void shouldConvertJakartaDayToUtcRange() {
        var range = DateTimePuzzle.localDayToUtcRange(
            LocalDate.of(2026, 12, 30),
            ZoneId.of("Asia/Jakarta")
        );
        assertEquals(Instant.parse("2026-12-29T17:00:00Z"), range.startInclusive());
        assertEquals(Instant.parse("2026-12-30T17:00:00Z"), range.endExclusive());
    }

    @Test
    void shouldCheckOtpExpirationUsingClock() {
        Instant created = Instant.parse("2026-01-01T10:00:00Z");
        Duration ttl = Duration.ofMinutes(5);

        Clock atBoundary = Clock.fixed(Instant.parse("2026-01-01T10:05:00Z"), ZoneOffset.UTC);
        Clock afterBoundary = Clock.fixed(Instant.parse("2026-01-01T10:05:01Z"), ZoneOffset.UTC);

        assertFalse(DateTimePuzzle.isExpired(created, ttl, atBoundary));
        assertTrue(DateTimePuzzle.isExpired(created, ttl, afterBoundary));
    }

    @Test
    void shouldCountBusinessDaysExcludingWeekend() {
        // 2026-12-28 (Senin) s/d 2027-01-03 (Minggu) = 5 hari kerja
        assertEquals(5L, DateTimePuzzle.countBusinessDays(
            LocalDate.of(2026, 12, 28),
            LocalDate.of(2027, 1, 3)
        ));
        assertEquals(0L, DateTimePuzzle.countBusinessDays(
            LocalDate.of(2026, 12, 31),
            LocalDate.of(2026, 12, 30)
        ));
    }
}
