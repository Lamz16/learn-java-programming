# 18 — Design Patterns, SOLID & Clean Backend Architecture

> **Puzzle Coding**: [BackendPatternPuzzle.java](../src/main/java/org/lamz/puzzles/m18_patterns/BackendPatternPuzzle.java) · **Test**: [BackendPatternPuzzleTest.java](../src/test/java/org/lamz/puzzles/m18_patterns/BackendPatternPuzzleTest.java)

## 1. Tujuan & Relevansi Spring Boot
Mengapa codebase senior enak ditambah fiturnya tanpa merusak fitur lama? Jawabannya bukan "hafal 23 pola Gang of Four", melainkan tahu **5–6 pattern inti + prinsip SOLID** yang dipakai setiap hari di backend Spring Boot!

---

## 2. Prinsip SOLID (Versi Praktis Backend)

| Prinsip | Arti Sederhana | Contoh Nyata di Spring Boot |
| :--- | :--- | :--- |
| **S — Single Responsibility** | 1 class punya 1 alasan untuk berubah | Jangan taruh validasi HTTP, hitung pajak, query SQL, dan kirim email dalam 1 class `OrderGodService`! |
| **O — Open/Closed** | Tambah fitur baru tanpa mengedit `if-else` raksasa yang lama | Tambah payment gateway baru (`GoPay`) cukup tambah class baru yang `implements PaymentProcessor`! |
| **L — Liskov Substitution** | Subtype tidak boleh melanggar ekspektasi kontrak supertype | Jangan override method di subclass lalu melempar `UnsupportedOperationException`! |
| **I — Interface Segregation** | Pecah interface besar menjadi kecil & spesifik | Pisahkan `OrderReader` & `OrderWriter` bila beberapa client hanya butuh baca |
| **D — Dependency Inversion** | Layer tinggi bergantung pada abstraksi (`interface`), bukan implementasi konkret | `OrderService` bergantung pada `PaymentGateway` interface, disuntik lewat constructor oleh Spring |

---

## 3. 6 Design Pattern Paling Sering Dipakai di Spring Boot

| Pattern | Masalah yang Diselesaikan | Contoh di Spring / Backend |
| :--- | :--- | :--- |
| **Strategy** | Menghilangkan `if-else` / `switch` panjang per tipe bisnis | `Map<PaymentMethod, PaymentHandler>` (otomatis di-inject Spring: `List<PaymentHandler>`)! |
| **Factory** | Memusatkan logika pembuatan objek / memilih strategy | `ParserFactory.forContentType("text/csv")` |
| **Builder** | Membuat objek kompleks dengan banyak field opsional tanpa telescoping constructor | `UriComponentsBuilder`, `HttpRequest.newBuilder()`, `ResponseEntity.ok()` |
| **Decorator / Proxy** | Menambah perilaku (cache, retry, logging, transaksi) tanpa mengubah class asli | `@Transactional`, `@Cacheable`, `@Retryable`, `BufferedInputStream` |
| **Template Method** | Menjaga kerangka alur yang tetap, variasi langkah di callback/subclass | `JdbcTemplate`, `TransactionTemplate`, `RestTemplate` |
| **Repository** | Memisahkan domain/business logic dari detail SQL/ORM | `JpaRepository`, `OrderRepository` |

### Trik Senior: Strategy Pattern Tanpa `if-else` di Spring Boot!
```java
@Service
public class PaymentOrchestrator {
    private final Map<String, PaymentStrategy> strategies;

    // Spring otomatis menyuntik SEMUA bean PaymentStrategy!
    public PaymentOrchestrator(List<PaymentStrategy> list) {
        this.strategies = list.stream()
            .collect(Collectors.toUnmodifiableMap(PaymentStrategy::code, Function.identity()));
    }

    public Receipt pay(String methodCode, BigDecimal amount) {
        PaymentStrategy strategy = Optional.ofNullable(strategies.get(methodCode))
            .orElseThrow(() -> new UnsupportedPaymentException(methodCode));
        return strategy.charge(amount);
    }
}
```
Besok ada payment method baru? Buat 1 class `@Component` baru — **`PaymentOrchestrator` tidak perlu disentuh satu baris pun!**

---

## 4. Jebakan Over-Engineering
- **YAGNI (You Aren't Gonna Need It)**: Jangan bikin `AbstractOrderFactoryProviderBeanImpl` untuk fitur yang cuma punya 1 implementasi sederhana!
- Pattern hadir untuk **memecahkan rasa sakit nyata** (kode sulit dites atau sering bentrok saat diubah), bukan untuk pamer kerumitan.

---

## 5. Puzzle Pemahaman

### Puzzle 18.1 — Pelanggaran SOLID Apa?
Sebuah class `InvoiceService` memiliki method `calculateTotal()`, `saveToPostgres()`, `renderPdf()`, dan `sendSmtpEmail()`. Jika format PDF berubah, file yang sama ikut diedit dan berisiko merusak kalkulasi pajak. Prinsip mana yang dilanggar?
<details>
<summary>Lihat Kunci & Pembahasan</summary>

**Single Responsibility Principle (SRP)** — satu class memiliki 4 alasan berbeda untuk berubah! Pecah menjadi `InvoiceCalculator`, `InvoiceRepository`, `InvoicePdfRenderer`, dan `EmailNotifier`.
</details>

### Puzzle 18.2 — Tantangan Coding (TDD)
Buka [BackendPatternPuzzle.java](../src/main/java/org/lamz/puzzles/m18_patterns/BackendPatternPuzzle.java) — kamu akan membangun **PaymentDispatcher** memakai Strategy + Registry (tanpa `if-else`), **RetryDecorator** (membungkus call yang flaky dengan retry terbatas!), dan **QueryBuilder** immutable (Builder Pattern)!
```powershell
.\gradlew.bat test --tests "org.lamz.puzzles.m18_patterns.BackendPatternPuzzleTest"
```

---

## 6. Checklist Sebelum Lanjut
- [ ] Saya bisa menjelaskan 5 prinsip SOLID dengan contoh backend nyata.
- [ ] Saya bisa menerapkan Strategy + Registry (eliminasi `if-else`), Builder, Proxy/Decorator, dan Repository.
- [ ] Saya paham kapan **tidak** perlu over-engineering.
- [ ] Semua test di `BackendPatternPuzzleTest` lulus 100%.

Lanjut ke **[19-bridge-ke-spring-boot.md](19-bridge-ke-spring-boot.md)** →
