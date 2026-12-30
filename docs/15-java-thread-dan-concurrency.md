# 15 — Java Thread, Concurrency & Virtual Threads (Java 21)

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥇 Senior / Expert Backend
- **Prasyarat:** Modul 01 (Stack/Heap), 06 (Lambda), 09 (`try-with-resources`)
- **Estimasi Waktu:** 5 jam
- **Puzzle Coding:** [ConcurrencyPuzzle.java](../src/main/java/org/lamz/puzzles/m15_thread/ConcurrencyPuzzle.java) · **Test:** [ConcurrencyPuzzleTest.java](../src/test/java/org/lamz/puzzles/m15_thread/ConcurrencyPuzzleTest.java)
- **Target Terukur:** Paham kenapa server Spring Boot bersifat multithread, mampu mencegah *race condition* (`AtomicInteger`), mencegah *deadlock* (lock ordering), dan menjalankan task paralel memakai **Virtual Threads Java 21**.

---

## 🟢 Level 1 — Pemula (Analogi Kasir & Masalah Berbagi Data)

Setiap HTTP request di Spring Boot dilayani oleh **1 thread** (bayangkan 1 pelayan restoran). Sementara `@Service` secara default adalah **SINGLETON** (1 buku catatan bersama untuk 200 pelayan sekaligus!).

**Aturan Nomor 1 Spring Boot:**
```java
@Service
public class DiscountService {
    private BigDecimal currentDiscount; // ❌ BENCANA! User A dan User B saling menimpa nilai!
}
```
Simpan data per-request di **variabel lokal** (di Stack milik thread itu sendiri), bukan di field `@Service`!

### Race Condition & Solusi Pertama: `AtomicInteger`
`count++` terlihat 1 baris, tapi di CPU sebenarnya **3 langkah**: *baca → tambah 1 → tulis balik*. Dua thread bisa membaca angka `10` bersamaan, keduanya menulis `11` (1 hitungan **hilang**!).
```java
AtomicInteger counter = new AtomicInteger(0);
counter.incrementAndGet(); // 1 operasi ATOMIC — tidak bisa dipotong thread lain!
```

---

## 🟡 Level 2 — Menengah (`ExecutorService`, Lock Ordering & Virtual Threads)

### Java 21 Virtual Threads (`Executors.newVirtualThreadPerTaskExecutor()`)
Dulu membuat 10.000 thread OS akan menghabiskan ~10 GB RAM. Di **Java 21**, *Virtual Thread* sangat ringan (dikelola JVM) — cocok sekali untuk kerjaan **I/O-bound** (query DB, panggil REST API, Redis):
```java
// try-with-resources otomatis menunggu semua task selesai lalu menutup executor!
try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
    List<Future<String>> futures = tasks.stream()
        .map(task -> executor.submit(task::get))
        .toList();

    List<String> results = new ArrayList<>();
    for (Future<String> f : futures) {
        results.add(f.get()); // mengambil hasil sesuai urutan input!
    }
    return results;
}
```
*(Di Spring Boot 3.2+, cukup set `spring.threads.virtual.enabled=true`!)*

### Deadlock & Cara Mengalahkannya (*Lock Ordering*)
**Deadlock:** Thread 1 mengunci Dompet A lalu menunggu Dompet B; bersamaan Thread 2 mengunci Dompet B lalu menunggu Dompet A → **keduanya beku selamanya!**

**Solusi Pasti:** **Selalu kunci ID terkecil dulu**, baru ID terbesar — dan selalu `unlock()` di `finally`!
```java
Wallet first  = from.getId() < to.getId() ? from : to;
Wallet second = from.getId() < to.getId() ? to   : from;

first.getLock().lock();
try {
    second.getLock().lock();
    try {
        from.debit(amount);
        to.credit(amount);
    } finally {
        second.getLock().unlock();
    }
} finally {
    first.getLock().unlock();
}
```

### `CompletableFuture` untuk Memanggil 2 API Paralel
```java
var userF = CompletableFuture.supplyAsync(() -> fetchUser(id), executor);
var ordersF = CompletableFuture.supplyAsync(() -> fetchOrders(id), executor);
var dashboard = userF.thenCombine(ordersF, Dashboard::new).join();
```

---

## 🔴 Level 3 — Lanjutan & Expert (Jebakan Produksi)

1. **`volatile` ≠ Thread-Safe Counter:** `volatile` hanya menjamin *visibility* antar CPU core, **BUKAN** atomicity untuk `count++`! Gunakan `AtomicInteger` / `AtomicLong` / `LongAdder`.
2. **`ConcurrentHashMap` Check-Then-Act Bug:** `if (!map.containsKey(k)) map.put(k, v);` **bukan** operasi atomic! Gunakan **`map.computeIfAbsent(k, ...)`**.
3. **Virtual Thread Pinning (Java 21):** Hindari melakukan blocking I/O (DB/HTTP) di dalam blok `synchronized` yang lama — pakai **`ReentrantLock`** (seperti di `Wallet` pada puzzle kita!).
4. **Jangan Telan `InterruptedException`:** Jika menangkap `InterruptedException`, panggil `Thread.currentThread().interrupt();` agar shutdown server tidak menggantung!

---

## 🧩 Tantangan Puzzle Bertingkat

### A. Puzzle Teori
#### 🟡 Puzzle 15.1 — `volatile int count = 0`
2 thread masing-masing melakukan `count++` sebanyak 100.000 kali. Apakah hasilnya pasti 200.000?
<details><summary>✅ Kunci & Pembahasan</summary><strong>Tidak!</strong> <code>volatile</code> hanya menjamin visibility, bukan atomicity read-modify-write. Pakai <code>AtomicInteger</code>.</details>

---

### B. Puzzle Coding (TDD di [ConcurrencyPuzzle.java](../src/main/java/org/lamz/puzzles/m15_thread/ConcurrencyPuzzle.java))

Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m15_thread.ConcurrencyPuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟢 | `runThreadSafeCounter(int, int)` | <details><summary>💡 Hint</summary>Buat <code>AtomicInteger counter = new AtomicInteger(0);</code> lalu submit <code>threadCount</code> task di dalam <code>try (var exec = Executors.newVirtualThreadPerTaskExecutor())</code>.</details> |
| 🟡 | `transferDeadlockFree(Wallet, Wallet, BigDecimal)` | <details><summary>💡 Hint</summary>Lihat contoh <em>Lock Ordering</em> (<code>first</code> vs <code>second</code>) lengkap di Level 2 di atas! Jangan lupa tangani kasus jika <code>from.getId() == to.getId()</code> (langsung return).</details> |
| 🟡 | `runAllOnVirtualThreads(List<Supplier<T>>)` | <details><summary>💡 Hint</summary>Submit semua task dulu menjadi <code>List&lt;Future&lt;T&gt;&gt;</code> (agar berjalan <strong>paralel</strong>!), baru loop <code>f.get()</code> dan tangani <code>InterruptedException</code> (restore interrupt flag) / <code>ExecutionException</code>.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Paham kenapa `@Service` Spring harus *stateless* (tanpa mutable instance field).
- **🥈 Silver:** Semua test di `ConcurrencyPuzzleTest` **hijau** termasuk Virtual Threads & transfer bebas deadlock!
- **🥇 Gold:** Bisa membedakan *visibility* (`volatile`) vs *atomicity* (`Atomic*`), bug *check-then-act* di `ConcurrentHashMap`, dan *pinning* di Java 21.

Lanjut ke **[16-java-reflection-dan-annotation.md](16-java-reflection-dan-annotation.md)** →
