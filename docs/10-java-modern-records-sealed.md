# 10 — Modern Java (17–21): Record, Sealed Class & Pattern Matching (Workshop)

> **Catatan Cara Baca:** Fitur Java 17–21 membuat kode backend jauh lebih pendek dan **membiarkan compiler menangkap bug logika sebelum aplikasi dijalankan**. Kita bangun satu per satu: dari class DTO 40 baris → `record` 1 baris → *defensive copy* di compact constructor → `sealed interface` → exhaustive `switch` pattern matching!
>
> **Puzzle Coding:** [ModernJavaPuzzle.java](../src/main/java/org/lamz/puzzles/m10_modern/ModernJavaPuzzle.java) · **Test:** [ModernJavaPuzzleTest.java](../src/test/java/org/lamz/puzzles/m10_modern/ModernJavaPuzzleTest.java)

---

## 1. Dari Class DTO Panjang → `record` (Java 16+)

Dulu untuk membuat 1 DTO sederhana, kamu harus mengetik `private final` field, constructor, getter, `equals()`, `hashCode()`, dan `toString()` (~45 baris!).

Dengan **`record`**, compiler men-generate semuanya secara otomatis dari **1 baris**:
```java
public record UserDto(String name, String email) {}

// Cara membuat & membaca:
UserDto u = new UserDto("Andika", "andika@example.com");
System.out.println(u.name());  // "Andika" (accessor TIDAK memakai awalan `get`!)
System.out.println(u.email()); // "andika@example.com"
System.out.println(u);         // "UserDto[name=Andika, email=andika@example.com]"
// u.equals(new UserDto("Andika", "andika@example.com")) -> true!
```
- `record` otomatis `final` (tidak bisa di-`extends`) dan semua field-nya `private final`.

### Compact Constructor — Validasi & *Defensive Copy*!
Bagaimana jika `record` berisi `List<String> tags`?
```java
// ❌ JEBAKAN: pemanggil masih memegang referensi ke `mutable`!
List<String> mutable = new ArrayList<>(List.of("java"));
record BadArticle(String title, List<String> tags) {}
BadArticle bad = new BadArticle("Judul", mutable);
mutable.add("diubah-dari-luar");
System.out.println(bad.tags()); // [java, diubah-dari-luar] -> BOCOR!

// ✅ SOLUSI: tambahkan Compact Constructor (tanpa tanda kurung parameter!)
public record Article(String title, List<String> tags) {
    public Article {
        Objects.requireNonNull(title, "title wajib diisi");
        // List.copyOf membuat salinan IMMUTABLE!
        tags = List.copyOf(Objects.requireNonNull(tags, "tags wajib diisi"));
    }
}
```
Sekarang walaupun `mutable.add(...)` dipanggil sesudahnya, `article.tags()` tetap aman `["java"]`!

---

## 2. `sealed class` & `sealed interface` — Mengunci Daftar Subtype!

**Masalah:** Bayangkan hasil pembayaran `PaymentResult`. Kalau memakai `interface` biasa, file lain di mana pun bisa membuat `class Aneh implements PaymentResult` — sehingga fungsi yang memproses hasil pembayaran bisa **lupa menanganinya**.

**Solusi (`sealed` + `permits`):** Kita **mendaftar secara resmi** siapa saja yang boleh meng-implement:
```java
public sealed interface PaymentResult
    permits PaymentResult.Success, PaymentResult.Pending, PaymentResult.Failed {

    // Setiap subtype wajib salah satu: final, sealed, atau non-sealed.
    // (`record` otomatis bersifat final!)
    record Success(String txId, Instant paidAt) implements PaymentResult {}
    record Pending(String paymentCode) implements PaymentResult {}
    record Failed(String reason, boolean retryable) implements PaymentResult {}
}
```
Kalau ada yang mencoba membuat `record Hack() implements PaymentResult {}`, **compiler langsung menolak!**

---

## 3. Pattern Matching for `switch`, Record Pattern & `when` Guard (Java 21)

Di Java 21, `switch` tidak lagi cuma mencocokkan angka/String — ia bisa **mencocokkan tipe sekaligus membongkar isi field `record`** (*deconstruction*):

```java
public static String describe(PaymentResult result) {
    return switch (result) {
        // Bongkar field txId dan paidAt langsung dari Success!
        case PaymentResult.Success(var txId, var paidAt) ->
            "PAID:" + txId;

        // Bongkar field paymentCode dari Pending!
        case PaymentResult.Pending(var paymentCode) ->
            "WAITING:" + paymentCode;

        // Tambah syarat `when retryable` (diuji lebih dulu!)
        case PaymentResult.Failed(var reason, var retryable) when retryable ->
            "RETRY:" + reason;

        // Kasus Failed yang tidak retryable (retryable == false)
        case PaymentResult.Failed(var reason, var retryable) ->
            "FAILED:" + reason;

        // Perhatikan: TIDAK ADA `default`!
        // Compiler membuktikan SEMUA kemungkinan sudah tertangani (Exhaustive)!
    };
}
```
**Kekuatan supernya:** 6 bulan lagi tim menambah `record Refunded(String id) implements PaymentResult {}`. Karena tidak ada `default`, **compiler langsung menandai error di setiap `switch` di seluruh repo** yang belum menangani `Refunded`!

### `instanceof` Record Pattern (Untuk 1 Kondisi Saja)
```java
public static boolean shouldRetry(PaymentResult result) {
    // Otomatis cek tipe Failed, bongkar field `retryable`, dan uji nilainya!
    return result instanceof PaymentResult.Failed(var reason, var retryable) && retryable;
}
```

---

## 4. Text Blocks (Java 15+) — JSON & SQL Bersih
```java
String sql = """
    SELECT id, email
    FROM users
    WHERE status = 'ACTIVE'
    """;
```

---

## 5. Puzzle Coding: [ModernJavaPuzzle.java](../src/main/java/org/lamz/puzzles/m10_modern/ModernJavaPuzzle.java)
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m10_modern.ModernJavaPuzzleTest"`

| Tingkat | Bagian | Hint |
| :---: | :--- | :--- |
| 🟢 | `Article` compact constructor | <details><summary>💡 Hint</summary>Lihat contoh di Bagian 1 (<code>tags = List.copyOf(Objects.requireNonNull(tags));</code>).</details> |
| 🟡 | `describe(PaymentResult)` | <details><summary>💡 Hint</summary>Lihat implementasi exhaustive <code>switch</code> di Bagian 3 (tanpa <code>default</code>!).</details> |
| 🟢 | `shouldRetry(PaymentResult)` | <details><summary>💡 Hint</summary>Lihat 1 baris <code>instanceof</code> record pattern di Bagian 3!</details> |

---

## 6. Catatan Senior: Kapan Jangan Pakai `record`
1. **Jangan pakai `record` untuk `@Entity` JPA** (Hibernate butuh no-arg constructor & mutability). Pakai `record` untuk DTO, Event, Value Object, & Projection!
2. **Waspadai `record` berisi password/token:** `toString()` otomatis akan mencetak isinya ke log! Override `toString()` menjadi `"***"` atau bungkus dengan tipe khusus.
3. **Jangan tambahkan `default`** pada `switch` dari `sealed` type — itu mematikan pengamanan compile-time!

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa membuat `record` dan compact constructor validasi.
- **🥈 Silver:** Semua test `ModernJavaPuzzleTest` **hijau** termasuk defensive copy & exhaustive `switch`.
- **🥇 Gold:** Paham batas `record` vs `@Entity` JPA, *Sum Types* tanpa `default`, dan risiko secret di `record.toString()`.

Lanjut ke **[11-java-maven-dan-gradle.md](11-java-maven-dan-gradle.md)** →
