# 07 — Java Stream API

> **Puzzle Coding**: [StreamPuzzle.java](../src/main/java/org/lamz/puzzles/m07_stream/StreamPuzzle.java) · **Test**: [StreamPuzzleTest.java](../src/test/java/org/lamz/puzzles/m07_stream/StreamPuzzleTest.java)

## 1. Tujuan & Relevansi Spring Boot
Di codebase Spring Boot modern, transformasi data dari database ke response API hampir seluruhnya menggunakan Stream:
- `orders.stream().map(this::toDto).toList()`
- Aggregasi laporan per kategori/merchant dengan `Collectors.groupingBy(...)`
- Menggabungkan list bersarang (`Order -> List<OrderItem>`) menggunakan `flatMap(...)`

---

## 2. Anatomi Pipeline Stream

```mermaid
flowchart LR
    S["Source<br/>list.stream()"] --> I1["Intermediate (Lazy)<br/>filter / map / flatMap / distinct / sorted"]
    I1 --> I2["Intermediate (Lazy)<br/>limit / skip / peek"]
    I2 --> T["Terminal (Eager)<br/>toList / collect / reduce / count / findFirst"]
```

**3 Hukum Emas Stream**:
1. **Lazy Evaluation**: Intermediate operation **TIDAK dieksekusi** sampai ada terminal operation!
2. **Sekali Pakai (One-shot)**: Stream yang sudah ditutup terminal operation tidak bisa dipakai ulang → `IllegalStateException: stream has already been operated upon or closed`.
3. **Tidak Memodifikasi Source**: Stream tidak mengubah `List` aslinya.

### Operasi Wajib Kuasai
- **Mapping**: `map` (1→1), `flatMap` (1→banyak, meratakan nested stream).
- **Filtering**: `filter`, `distinct`, `limit`, `skip`, `takeWhile`, `dropWhile`.
- **Sorting**: `sorted(Comparator.comparing(Order::amount).reversed())`.
- **Short-circuit Terminal**: `findFirst`, `findAny`, `anyMatch`, `allMatch`, `noneMatch`.
- **Reduction**: `reduce(identity, accumulator)` atau primitif `mapToInt(...).sum()`.
- **Collectors Sakti**:
  - `toList()` (Java 16+, unmodifiable list — lebih ringkas dari `Collectors.toList()`).
  - `Collectors.toMap(keyFn, valFn, mergeFn)` → **selalu sediakan `mergeFn`** kalau ada potensi duplicate key!
  - `Collectors.groupingBy(Order::status, Collectors.counting())`
  - `Collectors.groupingBy(Order::status, Collectors.mapping(Order::id, Collectors.toList()))`
  - `Collectors.partitioningBy(o -> o.amount() > 100_000)`
  - `Collectors.joining(", ", "[", "]")`
  - `Collectors.teeing(c1, c2, merger)` (Java 12+) — hitung 2 agregasi dalam 1 pass!

---

## 3. Jebakan Umum (Production Gotchas)

1. **Duplicate Key di `Collectors.toMap()`**: Tanpa *merge function*, dua item dengan key sama langsung melempar `IllegalStateException: Duplicate key`.
2. **Overusing `parallelStream()` di Web Server**: `parallelStream()` memakai `ForkJoinPool.commonPool()` yang **dibagi satu JVM penuh!** Jangan pernah melakukan blocking I/O (query DB / HTTP call) di dalam `parallelStream()` karena bisa membuat seluruh request Tomcat ikut macet!
3. **N+1 / Heavy Work di Memory**: Kalau tabel punya 500.000 baris, **jangan** `findAll().stream().filter(...)`! Filter, sort, dan `GROUP BY` harus dilakukan di **SQL/database**, bukan ditarik semua ke Heap JVM!
4. **Salah pakai `peek()`**: `peek()` hanya untuk debugging — di Java 9+, jika tidak mempengaruhi hasil (misal `count()` pada sumber berukuran tetap), JVM boleh melewatinya!

---

## 4. Puzzle Pemahaman

### Puzzle 7.1 — Berapa Kali `filter` Dieksekusi?
```java
List.of(1, 2, 3, 4, 5).stream()
    .filter(n -> {
        System.out.print("F" + n + " ");
        return n % 2 == 0;
    })
    .map(n -> {
        System.out.print("M" + n + " ");
        return n * 10;
    })
    .findFirst();
```
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Output: `F1 F2 M2 `

Stream bekerja secara **vertical/element-by-element** (bukan per tahap seluruh list!) dan bersifat **lazy + short-circuit**. Begitu angka `2` lolos `filter`, masuk `map`, dan diterima `findFirst()`, elemen `3, 4, 5` tidak pernah disentuh!
</details>

### Puzzle 7.2 — Stream Tanpa Terminal Operation
```java
List<String> log = new ArrayList<>();
Stream.of("a", "b", "c").map(s -> { log.add(s); return s.toUpperCase(); });
System.out.println(log.size());
```
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Output: `0`

Karena tidak ada terminal operation (`toList()`, `forEach()`, dll), pipeline Stream tidak pernah dijalankan sama sekali!
</details>

### Puzzle 7.3 — Tantangan Coding (TDD)
Buka [StreamPuzzle.java](../src/main/java/org/lamz/puzzles/m07_stream/StreamPuzzle.java) — latihan nyata aggregasi e-commerce: `flatMap` item order, total revenue dengan `BigDecimal`, `groupingBy`, top-N kategori, dan `toMap` aman duplikat!
```powershell
.\gradlew.bat test --tests "org.lamz.puzzles.m07_stream.StreamPuzzleTest"
```

---

## 5. Checklist Sebelum Lanjut
- [ ] Saya paham beda `map` vs `flatMap` dan *lazy evaluation*.
- [ ] Saya tahu kapan pakai `SQL GROUP BY` vs `Stream groupingBy`.
- [ ] Saya selalu memberi *merge function* pada `Collectors.toMap()` bila key bisa berulang.
- [ ] Saya menghindari `parallelStream()` untuk operasi blocking I/O.
- [ ] Semua test di `StreamPuzzleTest` lulus 100%.

Lanjut ke **[08-java-date-time.md](08-java-date-time.md)** →
