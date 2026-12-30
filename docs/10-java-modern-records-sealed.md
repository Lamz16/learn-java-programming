# 10 — Modern Java (17–21): Record, Sealed Class & Pattern Matching

> **Puzzle Coding**: [ModernJavaPuzzle.java](../src/main/java/org/lamz/puzzles/m10_modern/ModernJavaPuzzle.java) · **Test**: [ModernJavaPuzzleTest.java](../src/test/java/org/lamz/puzzles/m10_modern/ModernJavaPuzzleTest.java)

## 1. Tujuan & Relevansi Spring Boot
Java 21 LTS mengubah wajah kode backend Spring Boot — jauh lebih ringkas, aman dari bug, dan *self-documenting*:
- **`record`**: Pengganti DTO boilerplate (tidak perlu Lombok `@Value` / `@Data` untuk DTO immutable!).
- **`sealed interface` / `sealed class`**: Mengunci semua kemungkinan subtype (state transaksi, hasil pembayaran, domain event).
- **Pattern Matching for `switch` + Record Patterns**: Compiler memverifikasi secara otomatis bahwa **semua kasus sudah ditangani** (*exhaustiveness checking* — tidak butuh `default` yang menyembunyikan bug!).

---

## 2. Fitur Modern Wajib Dikuasai

### A. `record` (Data Carrier Immutable)
```java
public record CreateOrderRequest(String userId, BigDecimal amount) {
    // Compact Constructor untuk validasi invariant!
    public CreateOrderRequest {
        Objects.requireNonNull(userId, "userId wajib diisi");
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount harus > 0");
        }
        userId = userId.strip(); // normalisasi langsung sebelum field di-assign
    }
}
```
- Otomatis menghasilkan: constructor, accessor (`userId()`, bukan `getUserId()`), `equals()`, `hashCode()`, dan `toString()`.
- Bersifat `final` dan *shallowly immutable* (kalau ada field `List`, lakukan defensive copy `List.copyOf(items)` di compact constructor!).
- **Catatan JPA/Hibernate**: Jangan pakai `record` untuk `@Entity` JPA (Hibernate butuh no-arg constructor & proxy mutable). Pakai `record` untuk **DTO Request/Response, Value Object, Event, dan Projection Query**!

### B. `sealed class` & `sealed interface`
Membatasi secara eksplisit siapa saja yang boleh meng-`extends` atau `implements`:
```java
public sealed interface PaymentResult
    permits PaymentResult.Success, PaymentResult.Pending, PaymentResult.Failed {

    record Success(String txId, Instant paidAt) implements PaymentResult {}
    record Pending(String qrCode) implements PaymentResult {}
    record Failed(String reason, boolean retryable) implements PaymentResult {}
}
```
Setiap subtype yang diizinkan (`permits`) wajib memiliki salah satu modifier: `final`, `sealed`, atau `non-sealed` (`record` otomatis `final`).

### C. Pattern Matching for `switch`, `when` Guard & Record Patterns (Java 21)
```java
String format(PaymentResult result) {
    return switch (result) {
        case PaymentResult.Success(var txId, var paidAt) ->
            "LUNAS: " + txId + " pada " + paidAt;
        case PaymentResult.Pending(var qr) ->
            "MENUNGGU PEMBAYARAN: " + qr;
        case PaymentResult.Failed(var reason, var retryable) when retryable ->
            "GAGAL SEMENTARA (coba lagi): " + reason;
        case PaymentResult.Failed(var reason, var retryable) ->
            "GAGAL PERMANEN: " + reason;
        // Tidak butuh default! Jika nanti ada subtype baru (mis. Refunded),
        // compiler LANGSUNG error di semua switch yang belum menanganinya!
    };
}
```
*(Inilah konsep Algebraic Data Types / Sum Types di Java 21 — fitur kesayangan backend senior untuk menghilangkan status ilegal dan bug lupa `if-else`!)*

### D. `instanceof` Pattern Matching & Text Blocks
```java
if (obj instanceof String s && !s.isBlank()) {
    return s.strip(); // tidak perlu cast manual (String) obj!
}
```

---

## 3. Jebakan Umum

1. **Menambah `default` pada `switch` dari `sealed interface`**: Ini menghilangkan kekuatan utama `sealed`! Tanpa `default`, compiler akan mengingatkanmu setiap kali ada subtype baru ditambahkan.
2. **`List` mutable di dalam `record`**: `record Order(List<String> items) {}` tetap bisa dimodifikasi dari luar lewat list aslinya kalau kamu lupa `items = List.copyOf(items);` di compact constructor.
3. **`switch` terhadap `null`**: Secara default `switch (x)` melempar `NullPointerException` jika `x == null`, kecuali kamu tambahkan `case null -> ...`.

---

## 4. Puzzle Pemahaman

### Puzzle 10.1 — Apakah `record` Ini Benar-Benar Immutable?
```java
record TagBag(List<String> tags) {}

List<String> raw = new ArrayList<>(List.of("java"));
TagBag bag = new TagBag(raw);
raw.add("spring");
System.out.println(bag.tags());
```
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Output: `[java, spring]`!

`record` hanya menjamin *reference* `tags` tidak bisa di-reassign (*shallow immutability*). Jika kamu ingin *deep/defensive immutability*, tambahkan compact constructor: `public TagBag { tags = List.copyOf(tags); }`.
</details>

### Puzzle 10.2 — Kenapa `switch` Sealed Tanpa `default` Jauh Lebih Aman?
Jika besok tim menambah `record Refunded(String refundId) implements PaymentResult {}` ke `PaymentResult`, apa yang terjadi saat compile?
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Compiler akan **gagal compile** di setiap ekspresi `switch (result)` yang belum menangani `Refunded`! Bug "lupa update logic refund di salah satu service" tertangkap sebelum kode bahkan bisa di-merge!
</details>

### Puzzle 10.3 — Tantangan Coding (TDD)
Buka [ModernJavaPuzzle.java](../src/main/java/org/lamz/puzzles/m10_modern/ModernJavaPuzzle.java) — modeling `PaymentResult` (`sealed interface` + `record`), compact constructor dengan defensive copy, dan `switch` pattern matching dengan `when` guard!
```powershell
.\gradlew.bat test --tests "org.lamz.puzzles.m10_modern.ModernJavaPuzzleTest"
```

---

## 5. Checklist Sebelum Lanjut
- [ ] Saya tahu kapan pakai `record` (DTO/VO/Event) dan kapan jangan (`@Entity` JPA).
- [ ] Saya bisa memakai `sealed interface` + exhaustive `switch` pattern matching tanpa `default`.
- [ ] Saya selalu melakukan defensive copy untuk koleksi di dalam compact constructor `record`.
- [ ] Semua test di `ModernJavaPuzzleTest` lulus 100%.

Lanjut ke **[11-java-maven-dan-gradle.md](11-java-maven-dan-gradle.md)** →
