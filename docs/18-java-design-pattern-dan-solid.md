# 18 — Design Patterns, SOLID & Arsitektur Backend Nyata

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥇 Senior / Expert Backend
- **Prasyarat:** Modul 02 (OOP), 05 (Map), 06 (Lambda), 16 (DI/Proxy)
- **Estimasi Waktu:** 3–4 jam
- **Puzzle Coding:** [BackendPatternPuzzle.java](../src/main/java/org/lamz/puzzles/m18_patterns/BackendPatternPuzzle.java) · **Test:** [BackendPatternPuzzleTest.java](../src/test/java/org/lamz/puzzles/m18_patterns/BackendPatternPuzzleTest.java)
- **Target Terukur:** Bisa mempraktikkan 5 prinsip SOLID tanpa over-engineering, menghapus `if-else` raksasa lewat **Strategy + Registry**, menerapkan **Decorator/Builder**, dan memahami arsitektur **Transactional Outbox**.

---

## 🟢 Level 1 — Pemula (SOLID Versi Kantor)

| Huruf | Prinsip | Pertanyaan Saat PR Review |
| :---: | :--- | :--- |
| **S** | Single Responsibility | *"Apakah file ini punya lebih dari 1 alasan untuk diedit (mis. ubah format PDF sekaligus hitung pajak)?"* |
| **O** | Open/Closed | *"Kalau besok ada payment method ke-7, harus edit `if-else` lama atau cukup tambah 1 class baru?"* |
| **L** | Liskov Substitution | *"Apakah subclass melanggar janji interface induknya (mis. melempar `UnsupportedOperationException`)?"* |
| **I** | Interface Segregation | *"Apakah class dipaksa meng-implement 5 method yang tidak pernah dipakainya?"* |
| **D** | Dependency Inversion | *"Apakah Service bergantung pada interface `PaymentGateway` atau class konkret `MidtransClient`?"* |

---

## 🟡 Level 2 — Menengah (Pattern Harian Spring Boot)

### 1. Strategy + Registry (Eliminasi `if-else` Payment / Notifikasi / Ekspor)
```java
@Service
public class PaymentDispatcher {
    private final Map<String, PaymentStrategy> strategies;

    // Spring otomatis menyuntik seluruh @Component yang implements PaymentStrategy!
    public PaymentDispatcher(List<PaymentStrategy> list) {
        this.strategies = list.stream()
            .collect(Collectors.toUnmodifiableMap(PaymentStrategy::code, Function.identity()));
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
### 2. Decorator (Retry / Logging / Caching Tanpa Ubah Kode Inti)
### 3. Builder (Objek Banyak Field Opsional + Validasi Invariant)
### 4. Template Method (`JdbcTemplate`, `TransactionTemplate`)
### 5. Proxy / AOP (`@Transactional`, `@Cacheable`, `@Retryable`)

---

## 🔴 Level 3 — Lanjutan & Expert (Distributed Pattern: **Transactional Outbox**)

**Masalah Klasik Microservices (*Dual-Write Problem*):**
```java
@Transactional
public void payOrder(Order order) {
    order.markPaid();
    orderRepo.save(order);          // 1. Sukses masuk PostgreSQL
    kafkaTemplate.send("paid", ...);// 2. Kafka down -> rollback? Atau DB gagal commit setelah Kafka terkirim!
}
```
Dua sistem berbeda (PostgreSQL & Kafka/RabbitMQ) **tidak bisa di-commit bersama** dengan transaksi lokal biasa!

**Solusi Senior — Transactional Outbox Pattern:**
1. Dalam **1 transaksi DB lokal**: simpan perubahan `orders` **DAN** sisipkan baris ke tabel **`outbox_events(id, aggregate_id, event_type, payload, status='PENDING')`**.
2. Worker terpisah (`@Scheduled` atau **Debezium CDC**) membaca `outbox_events` yang `PENDING` → publish ke Kafka → tandai `SENT` (dengan consumer yang *idempotent*!).
**Hasil:** Dijamin **at-least-once delivery**, nol event hilang, nol "ghost event" saat rollback!

### Anti-Pattern: Over-Engineering (*Pattern Fever*)
Jangan membuat `AbstractPaymentFactoryManagerProviderImpl` untuk fitur yang baru punya 1 implementasi! **Rule of Three:** baru abstraksikan setelah melihat duplikasi nyata ke-2 atau ke-3 kalinya.

---

## 🧩 Tantangan Puzzle Bertingkat
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m18_patterns.BackendPatternPuzzleTest"`

| Tingkat | Bagian | Hint |
| :---: | :--- | :--- |
| 🟢 | `PaymentDispatcher` | <details><summary>💡 Hint</summary><code>Collectors.toUnmodifiableMap(PaymentStrategy::code, Function.identity())</code> + lookup tanpa <code>if-else</code>.</details> |
| 🟡 | `withRetry(int, Supplier<T>)` | <details><summary>💡 Hint</summary>Validasi <code>maxAttempts &gt;= 1</code>, kembalikan lambda yang mencoba ulang hingga sukses atau melempar exception terakhir.</details> |
| 🟢 | `PageQuery.Builder` | <details><summary>💡 Hint</summary>Validasi <code>page &gt;= 0</code> &amp; <code>1 &lt;= size &lt;= 100</code>, kembalikan <code>this</code>, lalu <code>new PageQuery(...)</code> di <code>build()</code>.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Paham 5 huruf SOLID dengan contoh backend nyata.
- **🥈 Silver:** Semua test di `BackendPatternPuzzleTest` **hijau**!
- **🥇 Gold:** Bisa menjelaskan *Dual-Write Problem*, pola *Transactional Outbox*, dan *Rule of Three* (anti over-engineering).

Lanjut ke **[19-bridge-ke-spring-boot.md](19-bridge-ke-spring-boot.md)** →
