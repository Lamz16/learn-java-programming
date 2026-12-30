package org.lamz.puzzles.m15_thread;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * Modul 15 — Java Thread, Concurrency & Virtual Threads (Java 21) Puzzle.
 */
public final class ConcurrencyPuzzle {

    private ConcurrencyPuzzle() {
    }

    /** Akun dengan ReentrantLock sendiri (aman untuk Virtual Thread — bebas synchronized pinning!). */
    public static final class Wallet {
        private final long id;
        private BigDecimal balance;
        private final ReentrantLock lock = new ReentrantLock();

        public Wallet(long id, BigDecimal balance) {
            this.id = id;
            this.balance = balance;
        }

        public long getId() {
            return id;
        }

        public BigDecimal getBalance() {
            return balance;
        }

        public ReentrantLock getLock() {
            return lock;
        }

        public void debit(BigDecimal amount) {
            this.balance = this.balance.subtract(amount);
        }

        public void credit(BigDecimal amount) {
            this.balance = this.balance.add(amount);
        }
    }

    /**
     * Jalankan {@code threadCount} virtual thread yang masing-masing menaikkan counter sebanyak
     * {@code incrementsPerThread} kali secara thread-safe (pakai {@code AtomicInteger} atau lock).
     * Kembalikan nilai akhir counter (harus tepat {@code threadCount * incrementsPerThread}).
     */
    public static int runThreadSafeCounter(int threadCount, int incrementsPerThread) {
        throw new UnsupportedOperationException("TODO: implement runThreadSafeCounter");
    }

    /**
     * Transfer saldo antar dua Wallet TANPA risiko deadlock (even jika A->B dan B->A dipanggil bersamaan!).
     * Tip: selalu kunci Wallet dengan {@code id} lebih kecil terlebih dahulu, lalu {@code id} lebih besar,
     * dan selalu unlock di blok {@code finally}.
     */
    public static void transferDeadlockFree(Wallet from, Wallet to, BigDecimal amount) {
        throw new UnsupportedOperationException("TODO: implement transferDeadlockFree");
    }

    /**
     * Eksekusi seluruh {@code tasks} secara paralel menggunakan Java 21 Virtual Threads
     * ({@code Executors.newVirtualThreadPerTaskExecutor()}) dan kembalikan hasilnya sesuai urutan input.
     */
    public static <T> List<T> runAllOnVirtualThreads(List<Supplier<T>> tasks) {
        throw new UnsupportedOperationException("TODO: implement runAllOnVirtualThreads");
    }
}
