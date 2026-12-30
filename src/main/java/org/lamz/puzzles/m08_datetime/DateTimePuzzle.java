package org.lamz.puzzles.m08_datetime;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Modul 08 — Java Date & Time ({@code java.time}) Puzzle.
 */
public final class DateTimePuzzle {

    private DateTimePuzzle() {
    }

    public record UtcRange(Instant startInclusive, Instant endExclusive) {
    }

    /**
     * Hitung rentang waktu UTC ([startInclusive, endExclusive)) untuk satu hari penuh
     * di zona waktu lokal tertentu (misal {@code ZoneId.of("Asia/Jakarta")}).
     * Contoh: 2026-12-30 di WIB -> [2026-12-29T17:00:00Z, 2026-12-30T17:00:00Z).
     */
    public static UtcRange localDayToUtcRange(LocalDate date, ZoneId zone) {
        throw new UnsupportedOperationException("TODO: implement localDayToUtcRange");
    }

    /**
     * Cek apakah OTP yang dibuat pada {@code createdAt} dengan masa berlaku {@code ttl}
     * sudah kadaluwarsa saat diperiksa menggunakan {@code clock}.
     * Aturan: tepat pada batas {@code createdAt + ttl} dianggap BELUM expired; lewat setelahnya -> true.
     */
    public static boolean isExpired(Instant createdAt, Duration ttl, Clock clock) {
        throw new UnsupportedOperationException("TODO: implement isExpired");
    }

    /**
     * Hitung jumlah hari kerja (Senin–Jumat) dalam rentang [{@code startInclusive}, {@code endInclusive}].
     * Jika {@code startInclusive} setelah {@code endInclusive}, kembalikan 0.
     */
    public static long countBusinessDays(LocalDate startInclusive, LocalDate endInclusive) {
        throw new UnsupportedOperationException("TODO: implement countBusinessDays");
    }
}
