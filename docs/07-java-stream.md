# 07 — Java Stream API

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥈 Junior → Mid Backend
- **Prasyarat:** Modul 05 (Collection) & Modul 06 (Lambda)
- **Estimasi Waktu:** 4–5 jam
- **Puzzle Coding:** [StreamPuzzle.java](../src/main/java/org/lamz/puzzles/m07_stream/StreamPuzzle.java) · **Test:** [StreamPuzzleTest.java](../src/test/java/org/lamz/puzzles/m07_stream/StreamPuzzleTest.java)
- **Target Terukur:** Bisa mengubah loop bersarang rumit menjadi pipeline Stream yang bersih (`filter`, `map`, `flatMap`, `distinct`, `sorted`, `groupingBy`, `reduce`).

---

## 🟢 Level 1 — Pemula (Analogi Ban Berjalan Pabrik)

Bayangkan **Stream** seperti ban berjalan (*conveyor belt*):
1. **Source** (data masuk): `orders.stream()`
2. **Intermediate** (stasiun pemrosesan — **lazy**, belum jalan!): `filter`, `map`, `flatMap`, `distinct`, `sorted`, `limit`
3. **Terminal** (tombol START & hasil keluar): `toList()`, `collect(...)`, `reduce(...)`, `count()`, `findFirst()`

```java
// Contoh sederhana: ambil nama uppercase yang panjangnya >= 4
List<String> hasil = List.of("ai", "java", "go", "spring").stream()
    .filter(s -> s.length() >= 4)   // lolos: "java", "spring"
    .map(String::toUpperCase)       // jadi:  "JAVA", "SPRING"
    .toList();                      // kumpulkan jadi List immutable
System.out.println(hasil); // Output: [JAVA, SPRING]
```

### Beda `map` vs `flatMap` (Sering Bikin Pemula Bingung!)
- **`map` (1 → 1):** 1 `Order` menjadi 1 `String orderId`.
- **`flatMap` (1 → banyak, lalu diratakan!):** 1 `Order` punya banyak `OrderItem`. Jika pakai `map`, hasilnya `Stream<List<OrderItem>>` (list di dalam list!). Jika pakai **`flatMap(o -> o.items().stream())`**, hasilnya rata menjadi **`Stream<OrderItem>`**!

---

## 🟡 Level 2 — Menengah (Agregasi & Collectors Sakti)

```java
// 1. Menjumlahkan BigDecimal (tidak ada sum() bawaan untuk BigDecimal -> pakai reduce!)
BigDecimal total = items.stream()
    .map(OrderItem::subtotal)
    .reduce(BigDecimal.ZERO, BigDecimal::add);

// 2. Grouping + jumlahkan int per kategori
Map<String, Integer> qtyPerKategori = items.stream()
    .collect(Collectors.groupingBy(
        OrderItem::category,
        Collectors.summingInt(OrderItem::qty)
    ));

// 3. Grouping + jumlahkan BigDecimal per kategori
Map<String, BigDecimal> revenuePerKategori = items.stream()
    .collect(Collectors.groupingBy(
        OrderItem::category,
        Collectors.reducing(BigDecimal.ZERO, OrderItem::subtotal, BigDecimal::add)
    ));

// 4. Urutkan Map berdasarkan value menurun & ambil Top-N key:
List<String> top2 = revenuePerKategori.entrySet().stream()
    .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
    .limit(2)
    .map(Map.Entry::getKey)
    .toList();
```
*(Perhatikan `Map.Entry.<String, BigDecimal>comparingByValue()` — tipe eksplisit membantu compiler Java saat langsung dirangkai `.reversed()`!)*

**3 Hukum Emas Stream:**
1. **Lazy Evaluation:** Tidak jalan sebelum ada terminal operation!
2. **Sekali Pakai:** Stream yang sudah ditutup tidak bisa dipakai lagi (`IllegalStateException`).
3. **Tidak Mengubah Source:** List asli tetap utuh.

---

## 🔴 Level 3 — Lanjutan & Expert (Jebakan Produksi)

1. **`Collectors.toMap()` tanpa *merge function*:** Jika ada 2 item ber-key sama → langsung crash `IllegalStateException: Duplicate key`! Selalu pakai `Collectors.toMap(k, v, (oldV, newV) -> newV)`.
2. **`parallelStream()` + Blocking I/O di Web Server:** `parallelStream()` memakai `ForkJoinPool.commonPool()` bersama satu JVM. Memanggil query DB / HTTP di dalamnya bisa memblokir **semua request Tomcat** sekaligus!
3. **Filter di JVM vs SQL:** Untuk 500.000 baris database, **JANGAN** `repository.findAll().stream().filter(...)`! Lakukan `WHERE`, `ORDER BY`, dan `GROUP BY` di SQL agar Heap tidak meledak (OOM).
4. **Hati-hati `peek()`:** Hanya untuk debugging — di Java 9+ JVM boleh melewatkannya pada optimasi tertentu!

---

## 🧩 Tantangan Puzzle Bertingkat

### A. Puzzle Teori
#### 🟡 Puzzle 7.1 — Berapa Kali `filter` Jalan?
```java
List.of(1, 2, 3, 4, 5).stream()
    .filter(n -> { System.out.print("F" + n + " "); return n % 2 == 0; })
    .map(n -> { System.out.print("M" + n + " "); return n * 10; })
    .findFirst();
```
<details><summary>💡 Hint</summary>Stream memproses satu elemen dari atas ke bawah (vertikal), bukan seluruh list sekaligus.</details>
<details><summary>✅ Kunci & Pembahasan</summary>Output: <code>F1 F2 M2 </code>. Begitu angka <code>2</code> diterima <code>findFirst()</code>, angka <code>3, 4, 5</code> tidak pernah diproses.</details>

#### 🟢 Puzzle 7.2 — Tanpa Terminal Operation
```java
List<String> log = new ArrayList<>();
Stream.of("a", "b").map(s -> { log.add(s); return s; });
System.out.println(log.size());
```
<details><summary>✅ Kunci & Pembahasan</summary>Output: <code>0</code>. Intermediate operation bersifat lazy dan tidak pernah jalan tanpa terminal operation.</details>

---

### B. Puzzle Coding (TDD di [StreamPuzzle.java](../src/main/java/org/lamz/puzzles/m07_stream/StreamPuzzle.java))

Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m07_stream.StreamPuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟢 | `totalPaidRevenue(List<Order>)` | <details><summary>💡 Hint</summary><code>filter(o -&gt; "PAID".equals(o.status()))</code> → <code>flatMap(o -&gt; o.items().stream())</code> → <code>map(OrderItem::subtotal)</code> → <code>reduce(BigDecimal.ZERO, BigDecimal::add)</code>.</details> |
| 🟡 | `paidQuantityByCategory(List<Order>)` | <details><summary>💡 Hint</summary>Sama seperti di atas, lalu <code>collect(Collectors.groupingBy(OrderItem::category, Collectors.summingInt(OrderItem::qty)))</code>.</details> |
| 🟢 | `distinctPaidSkusSorted(List<Order>)` | <details><summary>💡 Hint</summary><code>map(OrderItem::sku).distinct().sorted().toList()</code>.</details> |
| 🔴 | `topCategoriesByRevenue(List<Order>, int)` | <details><summary>💡 Hint</summary>Kelompokkan total revenue per kategori pakai <code>Collectors.groupingBy(..., Collectors.reducing(BigDecimal.ZERO, OrderItem::subtotal, BigDecimal::add))</code>, lalu stream <code>entrySet()</code> → <code>sorted(comparingByValue().reversed())</code> → <code>limit(limit)</code> → <code>map(Map.Entry::getKey).toList()</code>.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa menulis pipeline `filter` → `map` → `toList()` dan mengerti *lazy evaluation*.
- **🥈 Silver:** Semua test di `StreamPuzzleTest` **hijau**, paham beda `map` vs `flatMap` dan `groupingBy`.
- **🥇 Gold:** Tahu kapan **tidak** memakai Stream (query besar harus di SQL) dan bahaya `parallelStream()` untuk blocking I/O.

Lanjut ke **[08-java-date-time.md](08-java-date-time.md)** →
