# 15 — Java Thread, Concurrency & Virtual Threads (Java 21)

> **Puzzle Coding**: [ConcurrencyPuzzle.java](../src/main/java/org/lamz/puzzles/m15_thread/ConcurrencyPuzzle.java) · **Test**: [ConcurrencyPuzzleTest.java](../src/test/java/org/lamz/puzzles/m15_thread/ConcurrencyPuzzleTest.java)

## 1. Tujuan & Relevansi Spring Boot
Aplikasi Spring Boot secara alami **MULTITHREAD**! Setiap HTTP request yang masuk dilayani oleh satu thread Tomcat (default ~200 worker thread) — sementara bean `@Service` / `@Controller` / `@Repository` secara default adalah **SINGLETON** (satu instance dibagi oleh ratusan thread sekaligus!).

Memahami concurrency adalah pembeda utama antara junior dan senior backend.

---

## 2. Konsep Inti

### A. Aturan Emas Spring Singleton Bean
**Jangan pernah menyimpan *mutable state* milik user/request di field `@Service` atau `@Controller`!**
```java
@Service
public class DiscountService {
    private BigDecimal currentDiscount; // ❌ BENCANA RACE CONDITION antar user!
}
```
Simpan state per request di **variabel lokal** (berada di Stack masing-masing thread).

### B. 3 Bahaya Utama Multithreading
1. **Race Condition (Atomicity)**: `count++` sebenarnya terdiri dari 3 langkah (*read → add → write*). Dua thread bisa menimpa hasil satu sama lain!
   - Solusi: `AtomicInteger` / `AtomicLong` (lock-free CAS), `synchronized`, atau `ReentrantLock`.
2. **Visibility Bug**: Thread A mengubah `boolean running = false;`, Thread B terus melihat `true` karena nilai masih ter-cache di CPU register.
   - Solusi: keyword **`volatile`** (menjamin visibility *happens-before*, tapi **TIDAK** menjamin atomicity untuk `count++`!).
3. **Deadlock**: Thread 1 memegang Lock A dan menunggu Lock B, sementara Thread 2 memegang Lock B dan menunggu Lock A → aplikasi membeku selamanya!
   - Solusi: **Selalu ambil lock dengan urutan yang konsisten** (misal urutkan berdasarkan ID akun terkecil dulu!).

### C. Jangan Bikin `new Thread()` Manual! Pakai `ExecutorService`
- Thread OS (platform thread) mahal (~1 MB stack per thread).
- Gunakan `ExecutorService` (thread pool) dan selalu panggil `shutdown()` / gunakan `try (var executor = ...)` (**Java 19+**, `ExecutorService` mengimplementasikan `AutoCloseable`!).
- Untuk task asynchronous yang saling dirangkai: **`CompletableFuture`**.
  ```java
  CompletableFuture<UserDto> userF = CompletableFuture.supplyAsync(() -> fetchUser(id), executor);
  CompletableFuture<List<OrderDto>> ordersF = CompletableFuture.supplyAsync(() -> fetchOrders(id), executor);
  UserDashboardDto result = userF.thenCombine(ordersF, UserDashboardDto::new).join();
  ```
  *(Selalu oper `executor` khusus untuk blocking I/O agar tidak menyumbat `ForkJoinPool.commonPool()`!)*

### D. Thread-Safe Collections & Synchronizer
- `ConcurrentHashMap` (pengganti `HashMap` di shared cache; pakai `computeIfAbsent` atau `merge`).
- `CopyOnWriteArrayList` (bagus bila **99% baca, 1% tulis**, mis. daftar listener).
- `CountDownLatch`, `Semaphore` (rate limiter / membatasi konkurensi ke API eksternal!).

### E. Virtual Threads (Project Loom — Java 21 LTS!)
Di Java 21, kamu bisa menjalankan **jutaan** *virtual thread* yang sangat ringan (dikelola JVM di atas sedikit *carrier platform thread*)!
```java
try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
    // Cocok sekali untuk workload I/O-bound (DB, HTTP, Redis)!
    Future<String> res = executor.submit(() -> callExternalApi());
}
```
Di Spring Boot 3.2+, cukup aktifkan `spring.threads.virtual.enabled=true`!
- **Catatan Penting Java 21**: Hindari blocking I/O di dalam blok **`synchronized`** yang lama (di Java 21 bisa menyebabkan *thread pinning* ke carrier thread — ganti dengan `ReentrantLock`!). Dan Virtual Thread tidak mempercepat komputasi CPU-bound (tetap pakai pool seukuran CPU core).

---

## 3. Jebakan Umum (Production Gotchas)

1. **Mengira `volatile count++` itu thread-safe**: SALAH! `volatile` hanya menjamin *visibility*, bukan *atomicity*. Pakai `AtomicLong` atau `LongAdder`.
2. **Deadlock pada transfer antar 2 akun**: User A transfer ke B bersamaan dengan User B transfer ke A → kunci ID selalu dalam urutan ascending (`min(fromId, toId)` lalu `max(fromId, toId)`).
3. **Menelan `InterruptedException`**: Jika menangkap `InterruptedException`, **WAJIB** kembalikan status interrupt: `Thread.currentThread().interrupt();` agar graceful shutdown server berjalan benar!
4. **Lupa mematikan `ExecutorService`**: Thread non-daemon akan mencegah JVM berhenti saat shutdown/deploy.

---

## 4. Puzzle Pemahaman

### Puzzle 15.1 — Tebak Nilai Akhir `counter`
Dua thread masing-masing menjalankan `counter++` sebanyak `100_000` kali pada field `volatile int counter = 0;`. Apakah hasil akhirnya pasti `200_000`?
<details>
<summary>Lihat Kunci & Pembahasan</summary>

**TIDAK!** Nilainya kemungkinan besar jauh di bawah `200_000` (mis. `134_812`). Keyword `volatile` **tidak** membuat operasi *read-modify-write* (`++`) menjadi atomic. Gunakan `AtomicInteger.incrementAndGet()` atau `synchronized` / `ReentrantLock`.
</details>

### Puzzle 15.2 — Mengapa `ConcurrentHashMap` Tetap Bisa Race Condition?
```java
if (!map.containsKey(key)) {
    map.put(key, createExpensiveValue(key));
}
```
Apa bug pada kode ini walaupun `map` adalah `ConcurrentHashMap`?
<details>
<summary>Lihat Kunci & Pembahasan</summary>

**Check-Then-Act Race Condition!** Dua operasi terpisah (`containsKey` lalu `put`) **bukan** satu operasi atomic! Dua thread bisa sama-sama melihat `containsKey == false`, lalu keduanya memanggil `createExpensiveValue(key)`. Solusi: gunakan method atomic **`map.computeIfAbsent(key, k -> createExpensiveValue(k))`**!
</details>

### Puzzle 15.3 — Tantangan Coding (TDD)
Buka [ConcurrencyPuzzle.java](../src/main/java/org/lamz/puzzles/m15_thread/ConcurrencyPuzzle.java) — kamu akan memperbaiki **race condition counter**, mencegah **deadlock** pada transfer 2 akun dengan lock ordering, dan menjalankan task paralel pakai **Java 21 Virtual Threads** + `CompletableFuture`!
```powershell
.\gradlew.bat test --tests "org.lamz.puzzles.m15_thread.ConcurrencyPuzzleTest"
```

---

## 5. Checklist Sebelum Lanjut
- [ ] Saya paham kenapa Spring `@Service` harus *stateless* (tanpa mutable instance field).
- [ ] Saya mengerti beda *Race Condition*, *Visibility (`volatile`)*, *Atomicity (`Atomic*`)*, dan *Deadlock*.
- [ ] Saya tahu cara memakai `CompletableFuture` dengan custom executor dan `Executors.newVirtualThreadPerTaskExecutor()`.
- [ ] Semua test di `ConcurrencyPuzzleTest` lulus 100%.

Lanjut ke **[16-java-reflection-dan-annotation.md](16-java-reflection-dan-annotation.md)** →
