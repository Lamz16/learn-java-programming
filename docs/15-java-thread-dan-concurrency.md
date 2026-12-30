# 15 — Java Thread, Concurrency & Virtual Threads (Java 21)

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥇 Senior / Expert Backend
- **Prasyarat:** Modul 01 (Stack/Heap), 06 (Lambda), 09 (`try-with-resources`)
- **Estimasi Waktu:** 5–6 jam
- **Puzzle Coding:** [ConcurrencyPuzzle.java](../src/main/java/org/lamz/puzzles/m15_thread/ConcurrencyPuzzle.java) · **Test:** [ConcurrencyPuzzleTest.java](../src/test/java/org/lamz/puzzles/m15_thread/ConcurrencyPuzzleTest.java)
- **Target Terukur:** Mengamankan bean `@Service` singleton multithread, mencegah *race condition* & *deadlock*, mengatur `ThreadPoolExecutor` / `CompletableFuture` dengan timeout, memakai **Virtual Threads Java 21**, dan mampu membaca **Thread Dump (`jstack`)** saat insiden freeze.

---

## 🟢 Level 1 — Pemula (Kenapa Spring Boot Itu Multithread?)

Setiap HTTP request masuk dilayani 1 thread Tomcat (default ~200 worker thread), sedangkan bean **`@Service` / `@Controller` / `@Repository` hanya ada 1 instance (SINGLETON)** yang dibagi bersama seluruh thread!
```java
@Service
public class PromoService {
    private String currentUserId; // ❌ BENCANA! User A dan User B saling menimpa!
    private final DateFormat fmt = new SimpleDateFormat("yyyy-MM-dd"); // ❌ TIDAK thread-safe!
}
```
**Aturan #1:** Semua bean Spring wajib **stateless** (hanya field `private final` berupa dependency/config immutable).

Untuk counter bersama, gunakan **`AtomicInteger`** (bukan `int count++` yang terdiri dari 3 langkah *read → add → write*!).

---

## 🟡 Level 2 — Menengah (Pool, `CompletableFuture` Timeout, Lock Ordering & Virtual Threads)

### 1. Deadlock-Free Transfer (*Lock Ordering*)
Selalu kunci lock berdasarkan urutan deterministik (mis. `id` terkecil dulu), dan selalu `unlock()` di `finally`!
```java
if (from.getId() == to.getId()) return; // cegah self-transfer deadlock/double-lock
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

### 2. `CompletableFuture` Produksi (WAJIB Custom Executor + Timeout!)
```java
CompletableFuture<UserDto> userF = CompletableFuture
    .supplyAsync(() -> userClient.fetch(id), ioExecutor)
    .orTimeout(3, TimeUnit.SECONDS); // Java 9+! Jangan biarkan menggantung selamanya!

CompletableFuture<List<OrderDto>> ordersF = CompletableFuture
    .supplyAsync(() -> orderClient.fetch(id), ioExecutor)
    .orTimeout(3, TimeUnit.SECONDS)
    .exceptionally(ex -> List.of()); // graceful degradation jika riwayat order sedang gangguan!

DashboardDto result = userF.thenCombine(ordersF, DashboardDto::new).join();
```

### 3. Java 21 Virtual Threads (`Executors.newVirtualThreadPerTaskExecutor()`)
Ringan, murah dibuat jutaan buah, ideal untuk **I/O-bound** (DB/HTTP/Redis). Di Spring Boot 3.2+: `spring.threads.virtual.enabled=true`.
- **PENTING:** Virtual thread **bukan** peluru ajaib untuk memukul database lebih keras! Jika 10.000 virtual thread menyerbu HikariCP ukuran 10, tetap saja 9.990 mengantre (bahkan berisiko OOM). Gunakan **`Semaphore`** / rate limiter jika perlu membatasi konkurensi ke downstream!
- **CPU-bound** (kompresi gambar, hashing bcrypt, enkripsi) tetap gunakan platform thread pool seukuran jumlah CPU core!

---

## 🔴 Level 3 — Lanjutan & Expert (War Stories & Membaca Thread Dump)

### 💀 War Story #1 — `Executors.newFixedThreadPool()` Diam-Diam Bikin OOMKilled!
- **Root Cause:** `Executors.newFixedThreadPool(10)` memakai **`LinkedBlockingQueue` TANPA BATAS (kapasitas `Integer.MAX_VALUE`)**! Saat traffic naik dan worker lambat, antrean membengkak jutaan objek `Runnable` sampai Heap habis (`OOMKilled`)!
- **Fix:** Selalu bangun **`new ThreadPoolExecutor(...)` secara eksplisit** dengan bounded queue (mis. `new ArrayBlockingQueue<>(500)`), nama thread jelas (memudahkan pembacaan log/dump!), dan `RejectedExecutionHandler` (`AbortPolicy` / `CallerRunsPolicy`).

### 💀 War Story #2 — Virtual Thread *Pinning* di Java 21
Di Java 21, melakukan blocking I/O (HTTP/JDBC) di dalam blok **`synchronized`** yang lama menempelkan (*pin*) virtual thread ke *carrier OS thread* sehingga seluruh throughput macet!
- **Cara deteksi:** Jalankan JVM dengan flag **`-Djdk.tracePinnedThreads=short`**.
- **Fix:** Ganti `synchronized` dengan **`ReentrantLock`** (atau upgrade ke Java 24+ yang sudah menyelesaikan pinning via JEP 491!).

### Playbook On-Call: Cara Ambil & Baca Thread Dump Saat App Freeze!
```powershell
# 1. Lihat PID Java
jcmd
# 2. Ambil thread dump lengkap
jcmd <PID> Thread.print > thread-dump.txt
```
Yang dicari pertama di `thread-dump.txt`:
1. Cari kata **`deadlock`** (`Found one Java-level deadlock`).
2. Hitung berapa thread Tomcat (`http-nio-8080-exec-*`) dalam status **`WAITING`** atau **`BLOCKED`** — lihat baris stack trace pertama dari package `com.perusahaan.*`!
3. Jangan pernah telan `InterruptedException`: **selalu** `Thread.currentThread().interrupt();` agar graceful shutdown Docker/K8s berhasil dalam `< 30 detik`.

---

## 🧩 Tantangan Puzzle Bertingkat
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m15_thread.ConcurrencyPuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟢 | `runThreadSafeCounter` | <details><summary>💡 Hint</summary><code>AtomicInteger</code> + <code>try (var exec = Executors.newVirtualThreadPerTaskExecutor())</code>.</details> |
| 🟡 | `transferDeadlockFree` | <details><summary>💡 Hint</summary>Lock ordering berdasarkan <code>getId()</code> (tangani juga <code>from.getId() == to.getId()</code>); unlock di <code>finally</code>.</details> |
| 🟡 | `runAllOnVirtualThreads` | <details><summary>💡 Hint</summary>Submit semua task ke <code>List&lt;Future&lt;T&gt;&gt;</code> dulu agar paralel, baru kumpulkan hasil dengan <code>f.get()</code> (tangani <code>InterruptedException</code> dengan restore flag!).</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Paham kenapa `@Service` wajib stateless & beda `int++` vs `AtomicInteger`.
- **🥈 Silver:** Semua test di `ConcurrencyPuzzleTest` **hijau** (termasuk Virtual Threads & transfer bebas deadlock).
- **🥇 Gold:** Bisa menjelaskan bahaya unbounded queue `newFixedThreadPool`, pinning Java 21, `orTimeout()` di `CompletableFuture`, dan membaca `jcmd Thread.print`.

Lanjut ke **[16-java-reflection-dan-annotation.md](16-java-reflection-dan-annotation.md)** →
