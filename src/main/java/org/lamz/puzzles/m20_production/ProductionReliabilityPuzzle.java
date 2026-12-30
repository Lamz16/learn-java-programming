package org.lamz.puzzles.m20_production;

import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.function.Supplier;

/**
 * Modul 21 & 22 — Production Reliability Puzzle (Pure Java 21, tanpa Spring/Redis).
 *
 * <p>Tiga mekanisme nyata yang wajib dijaga seorang senior backend di production:
 * <ol>
 *   <li>{@link IdempotencyGuard} — mencegah double-charge saat client retry {@code POST /transfer}.</li>
 *   <li>{@link KeysetPaginator} — pagination cepat tanpa {@code OFFSET} &amp; tanpa {@code COUNT(*)}.</li>
 *   <li>{@link TokenBucketRateLimiter} — melindungi API dari spike traffic / abuse menggunakan {@link Clock}.</li>
 * </ol>
 */
public final class ProductionReliabilityPuzzle {

    private ProductionReliabilityPuzzle() {
    }

    /** Dilempar saat Idempotency-Key yang sama dipakai ulang dengan payload berbeda (map ke HTTP 409!). */
    public static final class IdempotencyConflictException extends RuntimeException {
        public IdempotencyConflictException(String message) {
            super(message);
        }
    }

    /**
     * Penyimpan hasil idempotent sederhana (simulasi tabel DB dengan {@code UNIQUE(idempotency_key)}):
     * <ul>
     *   <li>Validasi {@code key} dan {@code payloadHash} tidak null/blank.</li>
     *   <li>Jika {@code key} belum pernah ada: jalankan {@code action.get()}, simpan {@code (payloadHash, result)},
     *       dan kembalikan {@code result}.</li>
     *   <li>Jika {@code key} sudah ada dengan {@code payloadHash} SAMA: kembalikan hasil tersimpan
     *       TANPA memanggil {@code action} lagi!</li>
     *   <li>Jika {@code key} sudah ada dengan {@code payloadHash} BERBEDA: lempar {@link IdempotencyConflictException}!</li>
     * </ul>
     */
    public static final class IdempotencyGuard<T> {
        public synchronized T execute(String key, String payloadHash, Supplier<T> action) {
            throw new UnsupportedOperationException("TODO: implement IdempotencyGuard.execute");
        }
    }

    public record OrderRow(long id) {
    }

    public record CursorPage<T>(List<T> items, boolean hasNext, Long nextCursorId) {
    }

    /**
     * Keyset / Cursor Pagination descending berdasarkan {@code id}:
     * <ul>
     *   <li>Validasi {@code limit >= 1}.</li>
     *   <li>Urutkan {@code allRows} berdasarkan {@code id} descending (terbaru dulu).</li>
     *   <li>Jika {@code afterCursorId != null}, ambil hanya baris dengan {@code row.id() < afterCursorId}.</li>
     *   <li>Gunakan trik {@code limit + 1} untuk mengetahui {@code hasNext} tanpa {@code COUNT(*)}:
     *       jika hasil > {@code limit}, potong jadi {@code limit}, set {@code hasNext = true},
     *       dan {@code nextCursorId = items.getLast().id()}. Jika tidak, {@code hasNext = false}
     *       dan {@code nextCursorId = null}.</li>
     * </ul>
     */
    public static CursorPage<OrderRow> paginateDescending(
        List<OrderRow> allRows,
        Long afterCursorId,
        int limit
    ) {
        throw new UnsupportedOperationException("TODO: implement paginateDescending");
    }

    /**
     * Rate Limiter sederhana berbasis Token Bucket (thread-safe &amp; deterministik lewat {@link Clock}):
     * <ul>
     *   <li>Bucket mulai penuh dengan {@code capacity} token.</li>
     *   <li>Setiap {@code refillInterval}, token diisi ulang (maksimal {@code capacity}).</li>
     *   <li>{@code tryAcquire()}: refill dulu berdasarkan waktu sekarang dari {@code clock}.
     *       Jika tersedia >= 1 token, kurangi 1 dan kembalikan {@code true}; jika habis kembalikan {@code false}.</li>
     * </ul>
     */
    public static final class TokenBucketRateLimiter {
        public TokenBucketRateLimiter(int capacity, Duration refillInterval, Clock clock) {
            throw new UnsupportedOperationException("TODO: implement TokenBucketRateLimiter constructor");
        }

        public synchronized boolean tryAcquire() {
            throw new UnsupportedOperationException("TODO: implement tryAcquire");
        }
    }
}
