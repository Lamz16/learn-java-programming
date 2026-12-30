# 07 — Java Stream API (Workshop Lengkap: Mengganti Loop Bersarang dengan Pipeline)

> **Catatan Cara Baca:** Kita mulai dari **loop `for` biasa yang sudah kamu kenal**, lalu kita terjemahkan **baris demi baris** menjadi pipeline Stream agar kamu melihat *persis* apa yang terjadi di balik `filter`, `map`, `flatMap`, `reduce`, dan `groupingBy`!
>
> **Puzzle Coding:** [StreamPuzzle.java](../src/main/java/org/lamz/puzzles/m07_stream/StreamPuzzle.java) · **Test:** [StreamPuzzleTest.java](../src/test/java/org/lamz/puzzles/m07_stream/StreamPuzzleTest.java)

---

## 1. Loop Biasa vs Stream (Perbandingan Berdampingan!)

Tugas: *"Ambil semua SKU unik dari order berstatus `PAID`, urutkan A–Z."*

**Cara Loop Biasa:**
```java
Set<String> uniqueSkus = new HashSet<>();
for (Order order : orders) {
    if ("PAID".equals(order.status())) {           // 1. Saring order PAID
        for (OrderItem item : order.items()) {     // 2. Bongkar daftar item di tiap order
            uniqueSkus.add(item.sku());            // 3. Ambil sku (unik)
        }
    }
}
List<String> sortedSkus = new ArrayList<>(uniqueSkus);
Collections.sort(sortedSkus);                      // 4. Urutkan A-Z
```

**Cara Stream (Langkah yang SAMA, Dibaca Lurus dari Atas ke Bawah!):**
```java
List<String> sortedSkus = orders.stream()          // buka aliran Stream<Order>
    .filter(o -> "PAID".equals(o.status()))        // 1. saring -> Stream<Order>
    .flatMap(o -> o.items().stream())              // 2. bongkar list item -> Stream<OrderItem>
    .map(OrderItem::sku)                           // 3. ambil sku -> Stream<String>
    .distinct()                                    // 4. buang duplikat
    .sorted()                                      // 5. urutkan A-Z
    .toList();                                     // 6. kumpulkan jadi List immutable (Java 16+)
```

---

## 2. Bedah 3 Tahap & *Lazy Evaluation*

```text
SOURCE                INTERMEDIATE (MALAS/LAZY!)                   TERMINAL (PEMICU!)
orders.stream()  -->  filter -> flatMap -> map -> distinct    -->  toList() / reduce() / collect()
```
1. **Lazy:** Kalau kamu menghapus `.toList()`, **tidak satu pun** baris `filter`/`map` dieksekusi!
2. **Vertical Execution:** Stream memproses 1 elemen dari atas ke bawah sampai ujung, bukan memproses seluruh list di tahap 1 dulu baru lanjut tahap 2. Karena itu `findFirst()` sangat cepat!
3. **One-Shot:** Begitu terminal operation selesai, Stream tertutup. Memakainya lagi melempar `IllegalStateException`.
4. **Source Aman:** List `orders` asli **tidak pernah berubah**.

---

## 3. Membedah `map` vs `flatMap` (Sering Bikin Bingung!)

Bayangkan ada 2 order:
- `Order 1` berisi `[ItemA, ItemB]`
- `Order 2` berisi `[ItemC]`

- Jika memakai **`.map(o -> o.items())`**: hasilnya 2 **kotak** → `Stream<List<OrderItem>>`: `[ [ItemA, ItemB], [ItemC] ]`.
- Jika memakai **`.flatMap(o -> o.items().stream())`**: kotak-kotak itu **dibongkar dan diratakan** → `Stream<OrderItem>`: `[ ItemA, ItemB, ItemC ]`!

---

## 4. Membedah `reduce()` & `Collectors` Satu per Satu

### 4.1 `reduce()` — Menggulung Banyak Nilai Menjadi 1 Nilai
Untuk `int`, kita bisa `.mapToInt(...).sum()`. Untuk **`BigDecimal`**, kita pakai `.reduce(nilaiAwal, caraMenggabungkan)`:
```java
BigDecimal totalRevenue = orders.stream()
    .filter(o -> "PAID".equals(o.status()))
    .flatMap(o -> o.items().stream())
    .map(OrderItem::subtotal)                 // Stream<BigDecimal>
    .reduce(BigDecimal.ZERO, BigDecimal::add); // mulai dari 0, lalu 0+a -> hasil+b -> dst!
```

### 4.2 `Collectors.groupingBy()` — Sama Seperti `GROUP BY` di SQL!
```java
// Bentuk dasar: hasil Map<String, List<OrderItem>>
Map<String, List<OrderItem>> byCat = paidItems.stream()
    .collect(Collectors.groupingBy(OrderItem::category));

// Bentuk + agregasi int: SUM(qty) GROUP BY category
Map<String, Integer> qtyByCat = paidItems.stream()
    .collect(Collectors.groupingBy(
        OrderItem::category,                    // key pengelompokan
        Collectors.summingInt(OrderItem::qty)   // cara menggabungkan isi kelompok!
    ));

// Bentuk + agregasi BigDecimal: SUM(subtotal) GROUP BY category
Map<String, BigDecimal> revenueByCat = paidItems.stream()
    .collect(Collectors.groupingBy(
        OrderItem::category,
        Collectors.reducing(BigDecimal.ZERO, OrderItem::subtotal, BigDecimal::add)
    ));
```

### 4.3 Mengurutkan `Map` Berdasarkan Value & Mengambil Top-N
```java
List<String> topCategories = revenueByCat.entrySet().stream()
    .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed()) // terbesar dulu!
    .limit(limit)                                                        // ambil N teratas
    .map(Map.Entry::getKey)                                              // ambil nama kategorinya saja
    .toList();
```

### 4.4 `Collectors.toMap()` yang Aman Duplikat
```java
// Tanpa argumen ke-3, duplicate key langsung melempar IllegalStateException!
Map<String, BigDecimal> priceBySku = items.stream()
    .collect(Collectors.toMap(
        OrderItem::sku,
        OrderItem::unitPrice,
        (lama, baru) -> baru // aturan saat key bentrok!
    ));
```

---

## 5. Puzzle Coding: [StreamPuzzle.java](../src/main/java/org/lamz/puzzles/m07_stream/StreamPuzzle.java)
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m07_stream.StreamPuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟢 | `totalPaidRevenue` | <details><summary>💡 Hint</summary>Lihat Bagian 4.1!</details> |
| 🟡 | `paidQuantityByCategory` | <details><summary>💡 Hint</summary>Lihat Bagian 4.2 (<code>summingInt</code>)!</details> |
| 🟢 | `distinctPaidSkusSorted` | <details><summary>💡 Hint</summary>Lihat Bagian 1!</details> |
| 🔴 | `topCategoriesByRevenue` | <details><summary>💡 Hint</summary>Gabungkan <code>revenueByCat</code> (Bagian 4.2) lalu sorting <code>entrySet()</code> (Bagian 4.3)!</details> |

---

## 6. Catatan Senior: War Stories
1. **`findAll().stream().filter(...)` → `OOMKilled`:** Untuk ratusan ribu baris DB, **WAJIB** filter/sort/`GROUP BY` di SQL, jangan di JVM Heap!
2. **`parallelStream()` + Blocking I/O:** Memakai `ForkJoinPool.commonPool()` bersama satu JVM (bisa cuma 1–3 thread di container 2 vCPU!). Jangan pernah taruh DB/HTTP call di `parallelStream()`.
3. **`Collectors.toMap()` + `null` value:** Melempar **`NullPointerException`**! Jika value bisa `null`, pakai loop `for` dengan `HashMap`.

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa mengubah loop `for + if` menjadi `filter -> map -> toList()`.
- **🥈 Silver:** Semua test `StreamPuzzleTest` **hijau**, paham `flatMap`, `reduce`, & `groupingBy`.
- **🥇 Gold:** Tahu kapan harus pindah ke SQL, bahaya `parallelStream()`, dan bug `null` di `Collectors.toMap()`.

Lanjut ke **[08-java-date-time.md](08-java-date-time.md)** →
