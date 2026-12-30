# 10 — Modern Java (17–21): Record, Sealed Class & Pattern Matching

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥈 Mid Backend (Java 21 LTS Idioms)
- **Prasyarat:** Modul 01 (`switch`), 02 (OOP), 05 (`List.copyOf`)
- **Estimasi Waktu:** 3 jam
- **Puzzle Coding:** [ModernJavaPuzzle.java](../src/main/java/org/lamz/puzzles/m10_modern/ModernJavaPuzzle.java) · **Test:** [ModernJavaPuzzleTest.java](../src/test/java/org/lamz/puzzles/m10_modern/ModernJavaPuzzleTest.java)
- **Target Terukur:** Mengganti DTO boilerplate dengan `record` immutable, memodelkan hasil/state bisnis tertutup dengan `sealed interface`, dan membiarkan compiler menjaga kelengkapan logika via exhaustive `switch`.

---

## 🟢 Level 1 — Pemula (`record` = DTO Bersih Tanpa Lombok!)

```java
public record CreateOrderRequest(String userId, BigDecimal amount, List<String> itemSkus) {
    // Compact constructor: validasi & defensive copy sebelum field disimpan!
    public CreateOrderRequest {
        Objects.requireNonNull(userId, "userId wajib diisi");
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount harus > 0: " + amount);
        }
        userId = userId.strip();
        itemSkus = List.copyOf(Objects.requireNonNull(itemSkus, "itemSkus wajib diisi"));
    }
}
```
- Accessor tanpa `get`: `req.userId()`, bukan `req.getUserId()`.
- Otomatis punya `equals()`, `hashCode()`, dan `toString()` yang benar.
- Jackson (Spring Boot 3+) mendukung serialisasi/deserialisasi `record` langsung tanpa konfigurasi tambahan!

---

## 🟡 Level 2 — Menengah (`sealed interface` + Exhaustive `switch` Java 21)

**Kasus Nyata Payment Gateway:** Hasil charge hanya boleh 3 status — tidak boleh ada `String status` bebas yang bisa typo `"SUCCES"`!
```java
public sealed interface PaymentResult
    permits PaymentResult.Success, PaymentResult.Pending, PaymentResult.Failed {

    record Success(String txId, Instant paidAt) implements PaymentResult {}
    record Pending(String paymentCode) implements PaymentResult {}
    record Failed(String reason, boolean retryable) implements PaymentResult {}
}

String handleResult(PaymentResult result) {
    return switch (result) {
        case PaymentResult.Success(var txId, var paidAt) -> "PAID:" + txId;
        case PaymentResult.Pending(var code) -> "WAITING:" + code;
        case PaymentResult.Failed(var reason, var retryable) when retryable -> "RETRY:" + reason;
        case PaymentResult.Failed(var reason, var retryable) -> "FAILED:" + reason;
        // TANPA `default`! Compiler memeriksa SEMUA subtype secara ketat!
    };
}
```
Atau pengecekan 1 baris dengan `instanceof` record pattern:
```java
boolean retry = result instanceof PaymentResult.Failed(var reason, var retryable) && retryable;
```

---

## 🔴 Level 3 — Lanjutan & Expert (Keputusan Desain Senior)

1. **Jangan Pakai `record` untuk `@Entity` JPA!** Hibernate butuh no-arg constructor, mutability, dan subclass proxy untuk lazy loading. Pakai `record` untuk **DTO Request/Response, Command/Query, Domain Event, Value Object, dan JPA Query Projection** (`SELECT new com.app.OrderSummary(o.id, o.total) FROM Order o`)!
2. **Kenapa `default` di `switch (sealedType)` Adalah Anti-Pattern?** 6 bulan lagi junior menambah `record Refunded(...) implements PaymentResult {}`. Tanpa `default`, **compiler langsung memaksa** seluruh 7 service yang memproses `PaymentResult` untuk meng-handle `Refunded` sebelum kode bisa di-compile! Dengan `default`, `Refunded` akan diam-diam jatuh ke fallback salah di production!
3. **Waspadai `record` + Secret:** Jangan taruh password/token mentah di `record` biasa — **`toString()` otomatis akan mencetak seluruh fieldnya ke log!** Override `toString()` untuk mengembalikan `"***"` atau gunakan wrapper `SecretString`.

---

## 🧩 Tantangan Puzzle Bertingkat
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m10_modern.ModernJavaPuzzleTest"`

| Tingkat | Bagian | Hint |
| :---: | :--- | :--- |
| 🟢 | `Article` compact constructor | <details><summary>💡 Hint</summary><code>public Article { tags = List.copyOf(Objects.requireNonNull(tags)); }</code>.</details> |
| 🟡 | `describe(PaymentResult)` | <details><summary>💡 Hint</summary>Exhaustive <code>switch</code> tanpa <code>default</code> dengan record pattern + <code>when retryable</code>.</details> |
| 🟢 | `shouldRetry(PaymentResult)` | <details><summary>💡 Hint</summary><code>result instanceof PaymentResult.Failed(var reason, var retryable) &amp;&amp; retryable</code>.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa membuat `record` dan memanggil accessor-nya.
- **🥈 Silver:** Semua test di `ModernJavaPuzzleTest` **hijau** (termasuk defensive copy & exhaustive `switch`).
- **🥇 Gold:** Tahu batas `record` vs `@Entity` JPA, bahaya `toString()` pada `record` berisi secret, dan nilai bisnis *Sum Types* tanpa `default`.

Lanjut ke **[11-java-maven-dan-gradle.md](11-java-maven-dan-gradle.md)** →
