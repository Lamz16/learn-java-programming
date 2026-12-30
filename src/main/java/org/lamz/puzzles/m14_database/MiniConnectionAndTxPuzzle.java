package org.lamz.puzzles.m14_database;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Modul 14 — Java Database (Connection Pool & Transaction ACID) Puzzle.
 *
 * <p>Simulasi murni Java agar bisa langsung diuji tanpa server PostgreSQL/Docker!
 */
public final class MiniConnectionAndTxPuzzle {

    private MiniConnectionAndTxPuzzle() {
    }

    /** Koneksi simulasi yang wajib dikembalikan ke pool via {@code try-with-resources}. */
    public static final class PooledConnection implements AutoCloseable {
        private final MiniConnectionPool pool;
        private boolean closed;

        PooledConnection(MiniConnectionPool pool) {
            this.pool = pool;
        }

        public boolean isClosed() {
            return closed;
        }

        @Override
        public void close() {
            if (!closed) {
                closed = true;
                pool.release(this);
            }
        }
    }

    /**
     * Simulasi HikariCP mini:
     * <ul>
     *   <li>{@code borrow()}: jika kapasitas aktif sudah mencapai {@code maxPoolSize}, lempar {@link IllegalStateException}.</li>
     *   <li>{@code release(conn)}: kembalikan koneksi sehingga slot aktif berkurang (idempotent).</li>
     * </ul>
     */
    public static class MiniConnectionPool {
        private final int maxPoolSize;
        private int activeCount;

        public MiniConnectionPool(int maxPoolSize) {
            if (maxPoolSize <= 0) {
                throw new IllegalArgumentException("maxPoolSize harus > 0");
            }
            this.maxPoolSize = maxPoolSize;
        }

        public synchronized PooledConnection borrow() {
            throw new UnsupportedOperationException("TODO: implement borrow");
        }

        synchronized void release(PooledConnection connection) {
            throw new UnsupportedOperationException("TODO: implement release");
        }

        public synchronized int activeConnections() {
            return activeCount;
        }
    }

    /**
     * Simulasi transaksi transfer saldo yang ATOMIC (seperti {@code BEGIN -> UPDATE -> COMMIT / ROLLBACK}):
     * <ul>
     *   <li>Jika {@code fromId} atau {@code toId} tidak ada, atau {@code amount <= 0}, lempar {@link IllegalArgumentException}.</li>
     *   <li>Jika saldo pengirim kurang, lempar {@link IllegalStateException}.</li>
     *   <li>Jika {@code afterDebitHook} melempar exception, saldo pengirim WAJIB dikembalikan (ROLLBACK) dan exception dilempar ulang!</li>
     * </ul>
     */
    public static void transferAtomic(
        Map<String, BigDecimal> ledger,
        String fromId,
        String toId,
        BigDecimal amount,
        Runnable afterDebitHook
    ) {
        throw new UnsupportedOperationException("TODO: implement transferAtomic");
    }
}
