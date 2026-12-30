# 18 — Design Patterns, SOLID & Clean Architecture

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥇 Senior / Expert Backend
- **Prasyarat:** Modul 02 (OOP), 05 (Map), 06 (Lambda) & 16 (DI/Proxy)
- **Estimasi Waktu:** 3 jam
- **Puzzle Coding:** [BackendPatternPuzzle.java](../src/main/java/org/lamz/puzzles/m18_patterns/BackendPatternPuzzle.java) · **Test:** [BackendPatternPuzzleTest.java](../src/test/java/org/lamz/puzzles/m18_patterns/BackendPatternPuzzleTest.java)
- **Target Terukur:** Bisa mengganti `if-else` panjang dengan **Strategy Pattern + Registry**, membungkus perilaku dengan **Decorator**, dan membuat **Builder Pattern** yang tervalidasi.

---

## 🟢 Level 1 — Pemula (SOLID Versi Bahasa Manusia)

| Prinsip | Artinya | Contoh Nyata di Backend |
| :--- | :--- | :--- |
| **S — Single Responsibility** | 1 class punya 1 tugas utama | Pisahkan kalkulasi pajak, query SQL, render PDF, dan kirim email |
| **O — Open/Closed** | Tambah fitur baru tanpa mengedit `if-else` lama | Tambah payment method `GoPay` cukup tambah class baru |
| **L — Liskov Substitution** | Subclass tidak boleh merusak kontrak induk | Jangan override method lalu melempar `UnsupportedOperationException` |
| **I — Interface Segregation** | Pecah interface gemuk menjadi kecil | Pisah `OrderReader` & `OrderWriter` |
| **D — Dependency Inversion** | Bergantung pada `interface`, bukan class konkret | `OrderService` bergantung pada `PaymentGateway` interface |

---

## 🟡 Level 2 — Menengah (3 Pattern Paling Sering Dipakai)

### 1. Strategy + Registry (Hapus `if-else` Payment Method!)
```java
// Di Spring Boot, Spring OTOMATIS menyuntik semua bean PaymentStrategy sebagai List!
public class PaymentDispatcher {
    private final Map<String, PaymentStrategy> strategies;

    public PaymentDispatcher(List<PaymentStrategy> list) {
        this.strategies = list.stream()
            .collect(Collectors.toUnmodifiableMap(PaymentStrategy::code, Function.identity()));
    }

    public String pay(String code, BigDecimal amount) {
        PaymentStrategy strategy = strategies.get(code);
        if (strategy == null) {
            throw new IllegalArgumentException("Metode tidak didukung: " + code);
        }
        return strategy.charge(amount);
    }
}
```

### 2. Decorator Pattern (Tambahkan Fitur Tanpa Ubah Kode Asli!)
Membungkus sebuah `Supplier<T>` agar otomatis melakukan retry:
```java
public static <T> Supplier<T> withRetry(int maxAttempts, Supplier<T> action) {
    return () -> {
        RuntimeException last = null;
        for (int i = 0; i < maxAttempts; i++) {
            try { return action.get(); }
            catch (RuntimeException e) { last = e; }
        }
        throw last;
    };
}
```

### 3. Builder Pattern (Hindari Constructor 10 Parameter!)
Membaca `PageQuery.builder().page(2).size(50).ascending(false).build()` jauh lebih jelas daripada `new PageQuery(2, 50, "id", false)`.

---

## 🔴 Level 3 — Lanjutan & Expert (Hindari Over-Engineering!)

- **YAGNI (*You Aren't Gonna Need It*):** Jangan buat 5 lapis interface/factory kalau fiturnya baru punya 1 implementasi sederhana!
- Pattern dibuat untuk **menyelesaikan rasa sakit nyata** (kode sering bentrok, sulit dites, atau duplikasi), bukan untuk terlihat "keren".
- Pattern lain yang otomatis kamu pakai di Spring: **Proxy/AOP** (`@Transactional`, `@Cacheable`), **Template Method** (`JdbcTemplate`, `TransactionTemplate`), dan **Repository** (`JpaRepository`).

---

## 🧩 Tantangan Puzzle Bertingkat

### Puzzle Coding (TDD di [BackendPatternPuzzle.java](../src/main/java/org/lamz/puzzles/m18_patterns/BackendPatternPuzzle.java))

Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m18_patterns.BackendPatternPuzzleTest"`

| Tingkat | Bagian | Hint |
| :---: | :--- | :--- |
| 🟢 | `PaymentDispatcher` | <details><summary>💡 Hint</summary>Lihat contoh lengkap Strategy + Registry di Level 2 di atas!</details> |
| 🟡 | `withRetry(int, Supplier<T>)` | <details><summary>💡 Hint</summary>Lihat contoh Decorator di Level 2 di atas (validasi <code>maxAttempts &gt;= 1</code> agar tidak mengembalikan null exception).</details> |
| 🟢 | `PageQuery.Builder` | <details><summary>💡 Hint</summary>Validasi <code>page &gt;= 0</code> dan <code>size &gt;= 1 &amp;&amp; size &lt;= 100</code>, kembalikan <code>this</code> di tiap setter fluent, dan <code>return new PageQuery(page, size, sortBy, ascending);</code> di <code>build()</code>.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa menjelaskan 5 huruf SOLID dengan bahasa sendiri.
- **🥈 Silver:** Semua test di `BackendPatternPuzzleTest` **hijau**!
- **🥇 Gold:** Tahu kapan **tidak** memakai pattern (hindari over-engineering) dan bisa memetakan Strategy/Proxy/Template Method di Spring Boot.

Lanjut ke **[19-bridge-ke-spring-boot.md](19-bridge-ke-spring-boot.md)** →
