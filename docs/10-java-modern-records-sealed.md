# 10 — Modern Java (17–21): Record, Sealed Class & Pattern Matching

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥈 Mid Backend (Java 21 LTS Idioms)
- **Prasyarat:** Modul 01 (Switch), 02 (OOP/Interface) & 05 (Immutable `List.copyOf`)
- **Estimasi Waktu:** 3 jam
- **Puzzle Coding:** [ModernJavaPuzzle.java](../src/main/java/org/lamz/puzzles/m10_modern/ModernJavaPuzzle.java) · **Test:** [ModernJavaPuzzleTest.java](../src/test/java/org/lamz/puzzles/m10_modern/ModernJavaPuzzleTest.java)
- **Target Terukur:** Bisa memakai `record` untuk DTO aman, `sealed interface` untuk memodelkan state tertutup, dan `switch` pattern matching *exhaustive* (tanpa `default`).

---

## 🟢 Level 1 — Pemula (`record` = DTO Tanpa Boilerplate!)

**Masalah:** Dulu membuat 1 class DTO sederhana butuh 50 baris (field, constructor, getter, `equals`, `hashCode`, `toString`).

**Solusi (`record`, Java 16+):** Cukup **1 baris**!
```java
public record UserDto(String name, String email) {}

var user = new UserDto("Andika", "andika@example.com");
System.out.println(user.name()); // accessor tanpa prefix "get"! Output: Andika
System.out.println(user);        // UserDto[name=Andika, email=andika@example.com]
```

### Compact Constructor (Validasi & Defensive Copy!)
`record` bisa diberi constructor singkat tanpa daftar parameter untuk memvalidasi atau menyalin `List` agar benar-benar immutable:
```java
public record Article(String title, List<String> tags) {
    public Article {
        Objects.requireNonNull(title, "title wajib diisi");
        tags = List.copyOf(Objects.requireNonNull(tags, "tags wajib diisi")); // defensive copy!
    }
}
```
*(Kalau tidak pakai `List.copyOf(tags)`, orang luar masih bisa memodifikasi list asli yang tadi dikirim ke constructor!)*

---

## 🟡 Level 2 — Menengah (`sealed interface` & Exhaustive `switch` Java 21)

**Masalah:** Sebuah hasil pembayaran hanya boleh punya 3 kemungkinan: `Success`, `Pending`, atau `Failed`. Jika memakai `interface` biasa, siapa pun bisa menambah class baru dan kamu bisa **lupa menanganinya** di `if-else`!

**Solusi (`sealed` + `permits`):** Kita **mengunci** daftar subtype yang boleh ada:
```java
public sealed interface PaymentResult
    permits PaymentResult.Success, PaymentResult.Pending, PaymentResult.Failed {

    record Success(String txId, Instant paidAt) implements PaymentResult {}
    record Pending(String paymentCode) implements PaymentResult {}
    record Failed(String reason, boolean retryable) implements PaymentResult {}
}
```
Lalu di Java 21 kita bisa membongkar isinya langsung di `switch` (**Record Pattern + `when` guard**):
```java
String describe(PaymentResult result) {
    return switch (result) {
        case PaymentResult.Success(var txId, var paidAt) -> "PAID:" + txId;
        case PaymentResult.Pending(var code) -> "WAITING:" + code;
        case PaymentResult.Failed(var reason, var retryable) when retryable -> "RETRY:" + reason;
        case PaymentResult.Failed(var reason, var retryable) -> "FAILED:" + reason;
        // TANPA default! Compiler menjamin SEMUA kemungkinan sudah ditangani!
    };
}
```
Atau pengecekan cepat 1 kondisi memakai `instanceof` record pattern:
```java
boolean retry = result instanceof PaymentResult.Failed(var reason, var retryable) && retryable;
```

---

## 🔴 Level 3 — Lanjutan & Expert (Kapan Pakai & Jebakan)

1. **Jangan Pakai `record` untuk `@Entity` JPA!** Hibernate butuh no-arg constructor dan proxy mutable. Pakai `record` untuk **DTO Request/Response, Value Object, Domain Event, dan Query Projection**.
2. **Jangan Tambahkan `default` pada `switch` dari `sealed` Type!** Kalau tim menambah subtype baru `Refunded`, compiler **langsung memberi error** di semua `switch` yang lupa meng-handle `Refunded` — bug tertangkap sebelum masuk produksi!
3. **`switch` terhadap `null`:** Tanpa `case null -> ...`, `switch (null)` melempar `NullPointerException`.

---

## 🧩 Tantangan Puzzle Bertingkat

### A. Puzzle Teori
#### 🟡 Puzzle 10.1 — Apakah `record TagBag(List<String> tags) {}` Aman?
Jika pemanggil menyimpan referensi ke `ArrayList` asli lalu memanggil `raw.add("baru")`, apakah `bag.tags()` ikut berubah?
<details><summary>✅ Kunci & Pembahasan</summary><strong>Ya, ikut berubah!</strong> <code>record</code> hanya bersifat <em>shallow immutable</em>. Solusi: tambahkan compact constructor <code>tags = List.copyOf(tags);</code>.</details>

---

### B. Puzzle Coding (TDD di [ModernJavaPuzzle.java](../src/main/java/org/lamz/puzzles/m10_modern/ModernJavaPuzzle.java))

Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m10_modern.ModernJavaPuzzleTest"`

| Tingkat | Bagian | Hint |
| :---: | :--- | :--- |
| 🟢 | `Article` compact constructor | <details><summary>💡 Hint</summary>Tambahkan <code>public Article { tags = List.copyOf(Objects.requireNonNull(tags)); }</code> di dalam body record <code>Article</code>.</details> |
| 🟡 | `describe(PaymentResult)` | <details><summary>💡 Hint</summary>Lihat contoh exhaustive <code>switch</code> di Level 2 — perhatikan tidak butuh <code>default</code>!</details> |
| 🟢 | `shouldRetry(PaymentResult)` | <details><summary>💡 Hint</summary>Satu baris: <code>return result instanceof PaymentResult.Failed(var reason, var retryable) &amp;&amp; retryable;</code>.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa membuat `record` sederhana dan memanggil accessor-nya.
- **🥈 Silver:** Semua test di `ModernJavaPuzzleTest` **hijau** termasuk defensive copy & exhaustive `switch`.
- **🥇 Gold:** Bisa menjelaskan kenapa `record` tidak cocok untuk `@Entity` JPA dan manfaat *Sum Types* (`sealed`) tanpa `default`.

Lanjut ke **[11-java-maven-dan-gradle.md](11-java-maven-dan-gradle.md)** →
