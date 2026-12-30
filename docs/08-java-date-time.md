# 07 — Java Stream API

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥈 Junior → Mid Backend
- **Prasyarat:** Modul 05 (Collection) & Modul 06 (Lambda)
- **Estimasi Waktu:** 4–5 jam
- **Puzzle Coding:** [StreamPuzzle.java](../src/main/java/org/lamz/puzzles/m07_stream/StreamPuzzle.java) · **Test:** [StreamPuzzleTest.java](../src/test/java/org/lamz/puzzles/m07_stream/StreamPuzzleTest.java)
- **Target Terukur:** Membangun pipeline data declarative (`filter`, `map`, `flatMap`, `groupingBy`, `reduce`, `toMap` aman duplikat) dan tahu batas tegas kapan harus pindah ke **SQL** daripada Stream di JVM.

---

## 🟢 Level 1 — Pemula (Analogi Ban Berjalan)

Stream = `Source` → `Intermediate (Lazy)` → `Terminal (Eager)`.
```java
List<String> activeEmails = users.stream()
    .filter(User::isActive)     // saring hanya yang aktif
    .map(User::getEmail)        // ubah User -> String email
    .toList();                  // kumpulkan ke List immutable (Java 16+)
```
**Beda `map` vs `flatMap`:**
- `map` = 1→1 (`Order` → `String orderId`).
- `flatMap` = 1→banyak lalu **diratakan** (`Order` → `Stream<OrderItem>`).

---

## 🟡 Level 2 — Menengah (Collectors Produksi & `BigDecimal`)

```java
// 1. Total uang (BigDecimal) — tidak ada sum() bawaan, gunakan reduce!
BigDecimal revenue = paidItems.stream()
    .map(OrderItem::subtotal)
    .reduce(BigDecimal.ZERO, BigDecimal::add);

// 2. Grouping + sum kuantitas per kategori
Map<String, Integer> qtyByCategory = paidItems.stream()
    .collect(Collectors.groupingBy(OrderItem::category, Collectors.summingInt(OrderItem::qty)));

// 3. toMap() AMAN DUPLIKAT (wajib merge function bila key bisa bentrok!)
Map<String, BigDecimal> latestPriceBySku = items.stream()
    .collect(Collectors.toMap(
        OrderItem::sku,
        OrderItem::unitPrice,
        (oldPrice, newPrice) -> newPrice // cegah IllegalStateException: Duplicate key!
    ));

// 4. Urutkan Map berdasarkan value descending & ambil Top-N key
List<String> topN = revenueByCategory.entrySet().stream()
    .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
    .limit(limit)
    .map(Map.Entry::getKey)
    .toList();
```
**3 Hukum Emas:** (1) *Lazy* sampai ada terminal op, (2) *One-shot* (tidak bisa dipakai ulang), (3) Tidak memodifikasi koleksi sumber.

---

## 🔴 Level 3 — Lanjutan & Expert (War Stories & Jebakan Produksi)

### 💀 War Story #1 — `OOMKilled` Gara-gara `findAll().stream().filter(...)`!
- **Gejala:** Endpoint laporan bulanan jalan mulus di staging (200 baris). Hari pertama rilis di production (1,2 juta baris di tabel `transactions`), pod Kubernetes langsung restart dengan `java.lang.OutOfMemoryError: Java heap space`!
- **Root Cause:** Engineer menarik seluruh tabel ke RAM memakai `txRepo.findAll()` lalu memfilter tanggal & melakukan `groupingBy` di Java Stream!
- **Fix:** **Push computation to the database!** Gunakan `SELECT category, SUM(amount) FROM transactions WHERE status = 'PAID' AND created_at >= ? AND created_at < ? GROUP BY category` (dengan index!). Data yang masuk ke JVM turun dari 1,2 juta baris jadi **8 baris**!

### 💀 War Story #2 — `parallelStream()` Melumpuhkan Seluruh Microservice
- **Gejala:** Saat 1 endpoint export PDF memakai `userIds.parallelStream().map(id -> httpClient.getProfile(id))`, endpoint login dan checkout ikut melambat dari 30 ms menjadi 15 detik!
- **Root Cause:** `parallelStream()` memakai **`ForkJoinPool.commonPool()`** (ukuran ≈ `jumlah CPU core - 1`, sering cuma **1–3 thread** di container Docker 2 vCPU!). Blocking HTTP call menyumbat pool bersama seluruh JVM!
- **Fix:** **Dilarang keras** melakukan blocking I/O (DB/HTTP/Redis) di dalam `parallelStream()`. Gunakan `CompletableFuture` dengan *custom executor* atau **Virtual Threads Java 21** (Modul 15)!

### Jebakan `Collectors.toMap` + Nilai `null`
`Collectors.toMap()` melempar **`NullPointerException`** jika *value* yang di-map bernilai `null` (bug/design choice terkenal di JDK `HashMap.merge`). Jika value bisa `null`, gunakan loop `for` dengan `HashMap` biasa!

---

## 🧩 Tantangan Puzzle Bertingkat

### A. Puzzle Teori
#### 🟡 Puzzle 7.1 — Berapa Kali `filter` Jalan?
`List.of(1, 2, 3, 4, 5).stream().filter(... genap ...).map(...).findFirst()`
<details><summary>✅ Kunci & Pembahasan</summary>Hanya elemen <code>1</code> dan <code>2</code> yang disentuh (vertical evaluation + short-circuit <code>findFirst</code>).</details>

#### 🔴 Puzzle 7.2 — `Collectors.toMap()` dengan Value `null`
Apa yang terjadi jika `items.stream().collect(Collectors.toMap(Item::id, Item::note))` dan salah satu `note` bernilai `null`?
<details><summary>✅ Kunci & Pembahasan</summary><strong><code>NullPointerException</code>!</strong> Ini perilaku terkenal <code>Collectors.toMap</code> yang memakai <code>Map.merge()</code> internal.</details>

---

### B. Puzzle Coding (TDD di [StreamPuzzle.java](../src/main/java/org/lamz/puzzles/m07_stream/StreamPuzzle.java))
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m07_stream.StreamPuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟢 | `totalPaidRevenue` | <details><summary>💡 Hint</summary><code>filter("PAID")</code> → <code>flatMap(o -&gt; o.items().stream())</code> → <code>map(OrderItem::subtotal)</code> → <code>reduce(BigDecimal.ZERO, BigDecimal::add)</code>.</details> |
| 🟡 | `paidQuantityByCategory` | <details><summary>💡 Hint</summary><code>Collectors.groupingBy(OrderItem::category, Collectors.summingInt(OrderItem::qty))</code>.</details> |
| 🟢 | `distinctPaidSkusSorted` | <details><summary>💡 Hint</summary><code>map(OrderItem::sku).distinct().sorted().toList()</code>.</details> |
| 🔴 | `topCategoriesByRevenue` | <details><summary>💡 Hint</summary><code>groupingBy(..., Collectors.reducing(BigDecimal.ZERO, OrderItem::subtotal, BigDecimal::add))</code> → sort <code>entrySet()</code> descending → <code>limit</code> → <code>map(Entry::getKey)</code>.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Paham pipeline `filter` → `map` → `toList()` dan *lazy evaluation*.
- **🥈 Silver:** Semua test di `StreamPuzzleTest` **hijau** + paham `flatMap` & `groupingBy`.
- **🥇 Gold:** Bisa menjelaskan bahaya `findAll().stream()`, `parallelStream()` + blocking I/O di container 2 vCPU, dan `NullPointerException` di `Collectors.toMap()`.

Lanjut ke **[08-java-date-time.md](08-java-date-time.md)** →
