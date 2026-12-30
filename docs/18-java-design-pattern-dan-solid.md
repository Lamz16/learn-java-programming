# 18 — Design Patterns, SOLID & Transactional Outbox (Workshop Lengkap)

> **Catatan Cara Baca:** Pattern bukan hafalan 23 nama akademis. Di sini kita **membandingkan kode bermasalah ("sebelum") vs hasil refactor ("sesudah")** sehingga kamu langsung merasakan *kenapa* **Strategy**, **Decorator**, **Builder**, dan **Transactional Outbox** ada!
>
> **Puzzle Coding:** [BackendPatternPuzzle.java](../src/main/java/org/lamz/puzzles/m18_patterns/BackendPatternPuzzle.java) · **Test:** [BackendPatternPuzzleTest.java](../src/test/java/org/lamz/puzzles/m18_patterns/BackendPatternPuzzleTest.java)

---

## 1. Pattern 1: **Strategy + Registry** (Menghapus `if-else` Panjang!)

### Sebelum (Melanggar Open/Closed Principle!)
```java
public String pay(String method, BigDecimal amount) {
    if ("QRIS".equals(method)) {
        return qrisClient.charge(amount);
    } else if ("VA".equals(method)) {
        return vaClient.charge(amount);
    } else if ("CC".equals(method)) { // setiap ada metode baru, edit file yang sama!
        return ccClient.charge(amount);
    }
    throw new IllegalArgumentException("Metode tidak dikenal: " + method);
}
```

### Sesudah (Strategy + `Map` Registry — Tambah Metode Tanpa Edit Dispatcher!)
1. Buat kontrak interface `PaymentStrategy` (punya `code()` dan `charge(amount)`).
2. Buat 1 class per metode (`QrisStrategy`, `VaStrategy`).
3. Simpan semua strategy ke `Map<String, PaymentStrategy>` di constructor `PaymentDispatcher`:
```java
public static class PaymentDispatcher {
    private final Map<String, PaymentStrategy> strategies;

    public PaymentDispatcher(List<PaymentStrategy> list) {
        Map<String, PaymentStrategy> map = new HashMap<>();
        for (PaymentStrategy s : list) {
            map.put(s.code(), s);
        }
        this.strategies = Collections.unmodifiableMap(map); // tidak bisa diubah dari luar!
    }

    public String pay(String code, BigDecimal amount) {
        PaymentStrategy strategy = strategies.get(code);
        if (strategy == null) {
            throw new IllegalArgumentException("Metode pembayaran tidak didukung: " + code);
        }
        return strategy.charge(amount);
    }
}
```
> **Di Spring Boot:** karena constructor menerima `List<PaymentStrategy>`, Spring **secara otomatis mengumpulkan dan menyuntikkan SEMUA bean `@Component` yang meng-implement `PaymentStrategy`!**

---

## 2. Pattern 2: **Decorator** (Membungkus Perilaku Baru Tanpa Mengubah Kode Asli!)

Bayangkan `Supplier<T>` yang memanggil API eksternal dan kadang gagal sementara. Kita bungkus menjadi `Supplier<T>` baru yang punya kemampuan **retry**:
```java
public static <T> Supplier<T> withRetry(int maxAttempts, Supplier<T> action) {
    if (maxAttempts < 1) {
        throw new IllegalArgumentException("maxAttempts harus >= 1: " + maxAttempts);
    }
    return () -> {
        RuntimeException lastError = null;
        for (int i = 0; i < maxAttempts; i++) {
            try {
                return action.get(); // jika berhasil, langsung return!
            } catch (RuntimeException e) {
                lastError = e;       // simpan error terakhir, lanjut percobaan berikutnya
            }
        }
        throw lastError; // seluruh percobaan gagal!
    };
}
```
Inilah prinsip yang sama dengan `new BufferedReader(new FileReader(...))` dan `@Retryable` / `@Cacheable` di Spring!

---

## 3. Pattern 3: **Builder** (Mencegah Telescoping Constructor & Validasi Terpusat!)

### Sebelum (Sulit Dibaca — Angka Apa `2, 50, false`?)
```java
PageQuery q = new PageQuery(2, 50, "createdAt", false);
```

### Sesudah (Fluent Builder — Jelas & Tervalidasi!)
```java
PageQuery q = PageQuery.builder()
    .page(2)
    .size(50)
    .sortBy("createdAt")
    .ascending(false)
    .build();
```
**Mekanismenya:** setiap setter (`page(int p)`, `size(int s)`, dst.) **memvalidasi nilai**, menyimpan ke field sementara di `Builder`, lalu **`return this;`** supaya pemanggilan bisa dirangkai dengan titik (`.`). Barulah `.build()` mengembalikan `new PageQuery(page, size, sortBy, ascending);` yang immutable!

---

## 4. 5 Prinsip SOLID (Pertanyaan Praktis Saat PR Review)
- **S (Single Responsibility):** Apakah file ini mengurus 1 hal saja (bukan hitung pajak + render PDF + kirim email sekaligus)?
- **O (Open/Closed):** Tambah fitur baru cukup tambah class baru, bukan edit `if-else` raksasa?
- **L (Liskov Substitution):** Subclass tetap mematuhi kontrak induknya (tidak melempar `UnsupportedOperationException`)?
- **I (Interface Segregation):** Interface tidak terlalu gemuk memaksa implement method kosong?
- **D (Dependency Inversion):** Service bergantung pada `interface` (abstraksi), disuntik lewat constructor?

---

## 5. Distributed Pattern: **Transactional Outbox** (Anti *Dual-Write*!)
Jangan menulis `orderRepo.save(order);` lalu `kafkaTemplate.send("order-paid", event);` dalam 1 method `@Transactional` — jika salah satu gagal, DB dan Kafka **tidak sinkron!**

**Solusi 2 Langkah:**
1. Dalam **1 transaksi DB lokal**: update tabel `orders` **DAN** insert baris baru ke `outbox_events(id, event_type, payload, status='PENDING')`.
2. Worker terpisah membaca `outbox_events` berstatus `PENDING` → publish ke Kafka → ubah status ke `SENT` (dengan consumer idempotent!).

---

## 6. Puzzle Coding: [BackendPatternPuzzle.java](../src/main/java/org/lamz/puzzles/m18_patterns/BackendPatternPuzzle.java)
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m18_patterns.BackendPatternPuzzleTest"`

| Tingkat | Bagian | Hint |
| :---: | :--- | :--- |
| 🟢 | `PaymentDispatcher` | <details><summary>💡 Hint</summary>Lihat implementasi lengkap di Bagian 1!</details> |
| 🟡 | `withRetry` | <details><summary>💡 Hint</summary>Lihat implementasi lengkap di Bagian 2!</details> |
| 🟢 | `PageQuery.Builder` | <details><summary>💡 Hint</summary>Validasi <code>page &gt;= 0</code> &amp; <code>size</code> di rentang <code>1..100</code>, simpan ke field, lalu <code>return this;</code>; di <code>build()</code> return <code>new PageQuery(page, size, sortBy, ascending);</code>.</details> |

---

## 7. Catatan Senior: Anti Over-Engineering (*Rule of Three*)
Jangan membuat 5 lapis factory/interface untuk fitur yang baru punya 1 implementasi! Tunggu sampai duplikasi nyata muncul 2–3 kali, baru refactor ke pattern yang pas.

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa menjelaskan 5 huruf SOLID dengan bahasa sendiri.
- **🥈 Silver:** Semua test `BackendPatternPuzzleTest` **hijau**!
- **🥇 Gold:** Bisa menjelaskan mekanisme Spring inject `List<PaymentStrategy>`, *Dual-Write Problem*, dan *Transactional Outbox*.

Lanjut ke **[19-bridge-ke-spring-boot.md](19-bridge-ke-spring-boot.md)** →
