# 15 — Java Thread, Concurrency & Virtual Threads (Workshop Lengkap)

> **Catatan Cara Baca:** Banyak pemula takut dengan multithreading karena langsung disuguhi istilah `happens-before` atau `ForkJoinPool`. Di sini kita mulai dari **cara membuat 1 thread**, melihat dengan mata kepala sendiri bagaimana **2 thread merusak angka `count++`**, cara memperbaikinya dengan `AtomicInteger` & `ReentrantLock`, cara mencegah **Deadlock**, hingga memakai **Virtual Threads Java 21**!
>
> **Puzzle Coding:** [ConcurrencyPuzzle.java](../src/main/java/org/lamz/puzzles/m15_thread/ConcurrencyPuzzle.java) · **Test:** [ConcurrencyPuzzleTest.java](../src/test/java/org/lamz/puzzles/m15_thread/ConcurrencyPuzzleTest.java)

---

## 1. Apa Itu Thread & Kenapa Server Spring Boot Itu Multithread?

Bayangkan **1 Thread = 1 pekerja** yang menjalankan kode Java dari atas ke bawah dengan **Stack-nya sendiri**, tapi **berbagi Heap (objek) yang sama** dengan pekerja lain.
Di Spring Boot (Tomcat), ketika 50 user membuka website bersamaan, ada **50 thread pekerja** yang secara serentak memanggil bean `@Service` yang sama (singleton!).

### Cara Paling Dasar Membuat Thread (Untuk Memahami Konsep)
```java
Thread t = new Thread(() -> {
    System.out.println("Halo dari thread: " + Thread.currentThread().getName());
});
t.start(); // WAJIB start(), bukan t.run()! (run() hanya jalan di thread yang sama!)
t.join();  // tunggu sampai thread t selesai
```
*(Di aplikasi nyata kita **tidak** membuat `new Thread()` manual di request — kita memakai **`ExecutorService`** / thread pool!)*

---

## 2. Melihat *Race Condition* dengan Jelas & Solusi `AtomicInteger`

Misalkan `int counter = 0;`. Baris `counter++;` di CPU sebenarnya **3 langkah terpisah**:
1. Baca nilai `counter` dari memori (mis. `10`)
2. Tambah `1` (jadi `11`)
3. Tulis `11` balik ke memori

Jika Thread A dan Thread B sama-sama menjalankan langkah 1 di waktu bersamaan:
- Thread A baca `10`, Thread B baca `10`
- Thread A tulis `11`, Thread B tulis `11` → **seharusnya `12`, malah jadi `11`!** (1 hitungan hilang selamanya!).

### Solusi: `AtomicInteger` (Operasi 1 Langkah Tidak Bisa Disela!)
```java
AtomicInteger counter = new AtomicInteger(0);
// Di dalam try-with-resources, Java 21 otomatis menunggu SEMUA task selesai sebelum lanjut!
try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
    for (int i = 0; i < threadCount; i++) {
        executor.submit(() -> {
            for (int j = 0; j < incrementsPerThread; j++) {
                counter.incrementAndGet(); // ATOMIC! Tidak pernah kehilangan hitungan!
            }
        });
    }
}
int finalValue = counter.get(); // dijamin TEPAT threadCount * incrementsPerThread!
```

---

## 3. Cara Menggunakan `ReentrantLock` & Mencegah **Deadlock**

**Apa itu Lock (Gembok)?** Satu thread mengunci `lock.lock()` agar hanya ia yang boleh mengubah saldo `Wallet`, lalu **wajib** membuka gembok `lock.unlock()` di blok **`finally`** (supaya kalau terjadi error, gembok tidak terkunci selamanya!).

### Kenapa Bisa Terjadi Deadlock?
- Thread 1 transfer **Wallet 1 → Wallet 2**: kunci Wallet 1, lalu mau kunci Wallet 2.
- Thread 2 transfer **Wallet 2 → Wallet 1**: kunci Wallet 2, lalu mau kunci Wallet 1.
- Keduanya saling menunggu gembok milik yang lain → **BEKU SELAMATNYA!**

### Solusi Pasti (*Lock Ordering* — Urutkan ID Terkecil Dulu!)
```java
public static void transferDeadlockFree(Wallet from, Wallet to, BigDecimal amount) {
    if (from.getId() == to.getId()) {
        return; // transfer ke diri sendiri: tidak perlu mengunci 2x
    }
    // Aturan mutlak: SEMUA thread mengunci ID yang lebih kecil lebih dulu!
    Wallet first  = from.getId() < to.getId() ? from : to;
    Wallet second = from.getId() < to.getId() ? to   : from;

    first.getLock().lock();
    try {
        second.getLock().lock();
        try {
            from.debit(amount);
            to.credit(amount);
        } finally {
            second.getLock().unlock(); // buka dari dalam ke luar!
        }
    } finally {
        first.getLock().unlock();
    }
}
```
Sekarang baik `1 -> 2` maupun `2 -> 1` **sama-sama mengunci Wallet 1 dulu** — deadlock menjadi **secara matematis mustahil terjadi!**

---

## 4. Menjalankan Banyak Task Paralel dengan Virtual Threads (`Future`)

Kalau kamu punya 3 panggilan API (`USER`, `ORDERS`, `NOTIFICATIONS`), jangan dijalankan satu per satu (total 3 × 200 ms = 600 ms). Jalankan **paralel** (total ≈ 200 ms!) dan tetap menjaga **urutan hasil**:

```java
public static <T> List<T> runAllOnVirtualThreads(List<Supplier<T>> tasks) {
    try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
        // 1. SUBMIT SEMUA DULU agar benar-benar jalan bersamaan!
        List<Future<T>> futures = new ArrayList<>();
        for (Supplier<T> task : tasks) {
            futures.add(executor.submit(task::get));
        }

        // 2. BARU ambil hasilnya satu per satu sesuai urutan input!
        List<T> results = new ArrayList<>();
        for (Future<T> future : futures) {
            try {
                results.add(future.get());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // WAJIB kembalikan status interrupt!
                throw new IllegalStateException("Task diinterupsi", e);
            } catch (ExecutionException e) {
                throw new IllegalStateException("Task gagal dijalankan", e.getCause());
            }
        }
        return results;
    }
}
```
*(Perhatikan jebakan pemula: kalau kamu memanggil `executor.submit(task).get()` di dalam loop yang sama, task ke-2 menunggu task ke-1 selesai → berubah jadi **sekuensial**, bukan paralel!)*

### `CompletableFuture` dengan Timeout (Untuk Integrasi Microservice!)
```java
CompletableFuture<UserDto> userF = CompletableFuture
    .supplyAsync(() -> fetchUser(id), ioExecutor)
    .orTimeout(3, TimeUnit.SECONDS); // jangan biarkan menggantung selamanya!
```

---

## 5. Puzzle Coding: [ConcurrencyPuzzle.java](../src/main/java/org/lamz/puzzles/m15_thread/ConcurrencyPuzzle.java)
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m15_thread.ConcurrencyPuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟢 | `runThreadSafeCounter` | <details><summary>💡 Hint</summary>Lihat contoh lengkap <code>AtomicInteger</code> + <code>newVirtualThreadPerTaskExecutor()</code> di Bagian 2!</details> |
| 🟡 | `transferDeadlockFree` | <details><summary>💡 Hint</summary>Lihat contoh lengkap <em>Lock Ordering</em> di Bagian 3!</details> |
| 🟡 | `runAllOnVirtualThreads` | <details><summary>💡 Hint</summary>Lihat contoh lengkap 2-loop <code>List&lt;Future&lt;T&gt;&gt;</code> di Bagian 4!</details> |

---

## 6. Catatan Senior: War Stories & Thread Dump On-Call
1. **Jangan simpan mutable state user di field `@Service` Singleton Spring!**
2. **`volatile` ≠ atomic counter:** `volatile` hanya menjamin *visibility* antar CPU core, bukan atomicity `count++`.
3. **`ConcurrentHashMap` check-then-act:** Pakai **`map.computeIfAbsent(key, ...)`**, bukan `if (!containsKey) put(...)`.
4. **`Executors.newFixedThreadPool()`** memakai queue **tanpa batas** → berisiko `OOMKilled`! Selalu pakai `new ThreadPoolExecutor(...)` dengan `ArrayBlockingQueue` terbatas.
5. **Virtual Thread pinning (Java 21):** Hindari I/O blocking di dalam blok `synchronized` lama (pakai `ReentrantLock`; deteksi dengan `-Djdk.tracePinnedThreads=short`).
6. **Ambil thread dump saat app freeze:** `jcmd <PID> Thread.print > thread-dump.txt` → cari kata `deadlock` dan status `BLOCKED`/`WAITING`.

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa membuat thread, paham kenapa `@Service` Spring wajib stateless, dan memakai `AtomicInteger`.
- **🥈 Silver:** Semua test `ConcurrencyPuzzleTest` **hijau** (deadlock-free lock ordering & Virtual Threads paralel).
- **🥇 Gold:** Paham `volatile` vs atomicity, bounded `ThreadPoolExecutor`, pinning Java 21, dan cara membaca `jcmd Thread.print`.

Lanjut ke **[16-java-reflection-dan-annotation.md](16-java-reflection-dan-annotation.md)** →
