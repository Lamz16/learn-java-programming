# 03 — Java Standard Classes

> **Puzzle Coding**: [StandardClassesPuzzle.java](../src/main/java/org/lamz/puzzles/m03_standard_classes/StandardClassesPuzzle.java) · **Test**: [StandardClassesPuzzleTest.java](../src/test/java/org/lamz/puzzles/m03_standard_classes/StandardClassesPuzzleTest.java)

## 1. Tujuan & Relevansi Spring Boot
Library bawaan JDK adalah tulang punggung kode backend sehari-hari:
- `BigDecimal` → harga, pajak, saldo, fee payment gateway (nol toleransi selisih 1 rupiah!).
- `Optional<T>` → return type `JpaRepository.findById()` agar aman dari `NullPointerException`.
- `StringBuilder` / `StringJoiner` → merangkai string di loop tanpa menghabiskan Heap.
- `UUID` → correlation ID, idempotency key, public entity ID (agar tidak membocorkan ID auto-increment).
- `Objects` → null-safe equality, hash, dan guard precondition.

---

## 2. Kelas Standar Paling Krusial

### A. `String` (Immutable) & `StringBuilder`
- `String` bersifat **immutable**. Setiap `s = s + "x"` di dalam loop membuat objek baru terus-menerus (`O(n²)` alokasi memory).
- Gunakan `StringBuilder` di dalam loop, dan `String.join(", ", list)` atau `Collectors.joining(",")` untuk menggabungkan koleksi.
- **String methods modern (Java 11–21)**: `isBlank()` (cek whitespace juga!), `strip()` (Unicode-aware dibanding `trim()`), `lines()`, `repeat()`, `formatted()`.
- **Text Blocks (Java 15+)**: `""" ... """` sangat enak untuk menulis SQL atau JSON fixture di unit test.

### B. `BigDecimal` untuk Finansial
```java
// SALAH: membawa ketidakpresisian binary floating point!
BigDecimal bad = new BigDecimal(0.1); // 0.100000000000000005551115123...

// BENAR: pakai String atau BigDecimal.valueOf(...)
BigDecimal a = new BigDecimal("0.1");
BigDecimal b = new BigDecimal("0.2");
BigDecimal sum = a.add(b); // 0.3

// Pembagian WAJIB sertakan scale + RoundingMode agar tidak ArithmeticException!
BigDecimal perUnit = new BigDecimal("100").divide(new BigDecimal("3"), 2, RoundingMode.HALF_UP); // 33.33
```
**PENTING**: `new BigDecimal("10.0").equals(new BigDecimal("10.00"))` bernilai **`false`** (karena beda scale!). Untuk perbandingan nilai matematis, **SELALU** gunakan `compareTo(...) == 0`!

### C. `Optional<T>` — Cara Benar vs Anti-Pattern
```java
// BURUK: sama saja seperti null-check manual
if (opt.isPresent()) { return opt.get(); }

// BAGUS: idiomatic functional style
String email = userRepo.findById(id)
    .map(User::email)
    .filter(e -> !e.isBlank())
    .orElseThrow(() -> new NotFoundException("User tidak ditemukan"));
```
- **Aturan Spring Boot**: Pakai `Optional` untuk **return type**, jangan sebagai parameter method atau field Entity/DTO (tidak `Serializable`!).
- Beda `orElse(ekspresi)` vs `orElseGet(() -> ekspresi)`: **`orElse(...)` SELALU mengevaluasi argumennya bahkan jika `Optional` tidak kosong!** Jika di dalamnya ada query DB atau call API, wajib pakai `orElseGet`!

### D. `Objects`, `UUID`, `Pattern` (Regex), `Random`, `System`
- `Objects.requireNonNull(arg, "arg tidak boleh null")` untuk fail-fast di constructor.
- `Objects.equals(a, b)` aman terhadap `null`.
- `Pattern.compile(...)` **MAHAL** → compile sekali sebagai `private static final Pattern` (thread-safe!), jangan panggil `String.matches(regex)` berulang kali di loop/endpoint ramai!
- `SecureRandom` untuk token/OTP/secret; **jangan** pakai `java.util.Random` untuk keamanan.
- `UUID.randomUUID()` untuk request ID / idempotency key.
- `Base64.getEncoder()` / `getUrlEncoder()` untuk encoding biner ke teks (ingat: Base64 adalah *encoding*, **bukan** enkripsi!).

---

## 3. Puzzle Pemahaman

### Puzzle 3.1 — Misteri `BigDecimal.equals`
```java
BigDecimal a = new BigDecimal("100.0");
BigDecimal b = new BigDecimal("100.00");
System.out.println(a.equals(b) + " | " + (a.compareTo(b) == 0));
```
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Output: `false | true`

`BigDecimal.equals()` membandingkan **nilai sekaligus scale** (`1` vs `2`). Di logika bisnis/pembayaran, selalu pakai `compareTo()` untuk mengecek apakah dua nominal sama!
</details>

### Puzzle 3.2 — Jebakan `Optional.orElse()`
```java
static String fallback() {
    System.out.println("DB DIPANGGIL!");
    return "DEFAULT";
}
String val = Optional.of("ADA").orElse(fallback());
System.out.println(val);
```
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Output:
```
DB DIPANGGIL!
ADA
```
Argumen `orElse(...)` dievaluasi *eagerly* di Java sebelum method `orElse` dipanggil! Gunakan `.orElseGet(StandardClassesPuzzle::fallback)` supaya `fallback()` bersifat *lazy*.
</details>

### Puzzle 3.3 — `String` Pool vs `new String`
```java
String s1 = "java";
String s2 = "ja" + "va";
String prefix = "ja";
String s3 = prefix + "va";
System.out.println((s1 == s2) + " | " + (s1 == s3) + " | " + s1.equals(s3));
```
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Output: `true | false | true`

`"ja" + "va"` dihitung saat compile-time (*constant folding*) dan masuk ke String Pool. `prefix + "va"` dihitung saat runtime sehingga menghasilkan objek `String` baru di Heap.
</details>

### Puzzle 3.4 — Tantangan Coding (TDD)
Buka [StandardClassesPuzzle.java](../src/main/java/org/lamz/puzzles/m03_standard_classes/StandardClassesPuzzle.java) dan jalankan:
```powershell
.\gradlew.bat test --tests "org.lamz.puzzles.m03_standard_classes.StandardClassesPuzzleTest"
```

---

## 4. Checklist Sebelum Lanjut
- [ ] Saya selalu memakai `BigDecimal` (konstruktor `String`) + `compareTo` + `RoundingMode` untuk uang.
- [ ] Saya selalu memakai `orElseGet()` untuk fallback yang mahal pada `Optional`.
- [ ] Saya tahu kenapa `Pattern` harus dijadikan konstanta `static final`.
- [ ] Semua test di `StandardClassesPuzzleTest` lulus 100%.

Lanjut ke **[04-java-generics.md](04-java-generics.md)** →
