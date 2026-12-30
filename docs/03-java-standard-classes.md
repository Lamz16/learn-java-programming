# 03 — Java Standard Classes

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥉 Fondasi Pemula → 🥈 Backend Essential
- **Prasyarat:** Modul 01 & 02
- **Estimasi Waktu:** 3–4 jam
- **Puzzle Coding:** [StandardClassesPuzzle.java](../src/main/java/org/lamz/puzzles/m03_standard_classes/StandardClassesPuzzle.java) · **Test:** [StandardClassesPuzzleTest.java](../src/test/java/org/lamz/puzzles/m03_standard_classes/StandardClassesPuzzleTest.java)
- **Target Terukur:** Bisa mengolah teks secara efisien (`StringBuilder`/`StringJoiner`), menghitung uang dengan akurat (`BigDecimal`), menangani nilai kosong secara elegan (`Optional`), dan menyamarkan data sensitif untuk log.

---

## 🟢 Level 1 — Pemula (Alat Bawaan JDK yang Dipakai Setiap Hari)

### 1.1 `String` Bersifat Immutable & Kenapa Ada `StringBuilder`
Setiap kali kamu menulis `s = s + "a"` di dalam loop, Java membuat objek `String` baru berulang kali (boros memori!). Solusinya: pakai **`StringBuilder`** (atau **`StringJoiner`** untuk menggabungkan teks dengan pemisah):

```java
// Menggabungkan list dengan pemisah ", "
StringJoiner joiner = new StringJoiner(", ");
joiner.add("java");
joiner.add("spring");
joiner.add("boot");
System.out.println(joiner.toString()); // Output: java, spring, boot
```
Method `String` penting lainnya:
- `s.strip()` → buang spasi di kiri & kanan (lebih modern & Unicode-aware dari `trim()`).
- `s.isBlank()` → `true` jika `""` atau hanya spasi.
- `s.substring(0, 4)` → ambil indeks 0, 1, 2, 3 (indeks akhir *eksklusif*).
- `"*".repeat(4)` → menghasilkan `"****"` (Java 11+!).

### 1.2 `BigDecimal` — Wajib untuk Uang & Harga!
Jangan pernah menghitung uang dengan `double` karena `0.1 + 0.2 == 0.30000000000000004`!
```java
// BENAR: gunakan konstruktor String!
BigDecimal harga = new BigDecimal("100");
BigDecimal perOrang = harga.divide(new BigDecimal("3"), 2, RoundingMode.HALF_UP);
System.out.println(perOrang); // Output: 33.33

// Cara membandingkan nilai uang: selalu pakai compareTo!
BigDecimal a = new BigDecimal("100.0");
BigDecimal b = new BigDecimal("100.00");
System.out.println(a.equals(b));           // false (karena beda jumlah nol di belakang koma!)
System.out.println(a.compareTo(b) == 0);   // true  (secara nilai matematis sama!)
```
*(Kalau tidak memberi `scale` dan `RoundingMode` saat membagi `100 / 3`, `BigDecimal` langsung melempar `ArithmeticException: Non-terminating decimal expansion`!)*

### 1.3 `Optional<T>` — Kotak yang Bisa Isi atau Kosong
**Masalah:** Return value `null` sering membuat pemanggil lupa ngecek dan terkena `NullPointerException`.

**Solusi:** `Optional<T>` memaksa pemanggil sadar bahwa data bisa tidak ada:
```java
Optional<String> hasil = Optional.ofNullable(cariUser()); // aman walau cariUser() return null

// Ambil isi atau fallback default:
String nama = hasil.orElse("Guest");

// Ambil isi atau jalankan fungsi fallback HANYA jika kosong (LAZY!):
String namaLazy = hasil.orElseGet(() -> ambilDariDatabase());

// Ambil isi atau lempar exception bisnis:
String wajibAda = hasil.orElseThrow(() -> new IllegalStateException("User tidak ditemukan"));
```

### 1.4 `Objects`, `UUID`, `Base64`
- `Objects.requireNonNull(obj, "tidak boleh null")` → gagal cepat di constructor.
- `Objects.equals(a, b)` → perbandingan null-safe.
- `UUID.randomUUID().toString()` → membuat ID unik acak (dipakai untuk `traceId` / `idempotencyKey`).
- `Base64.getEncoder()` → **encoding** biner ke teks (ingat: Base64 BUKAN enkripsi!).

---

## 🟡 Level 2 — Menengah (Idiomatic Style & Spring Boot)

- **Chaining `Optional`:** `userRepo.findById(id).map(User::email).filter(e -> !e.isBlank()).orElseThrow(...)`.
- **Aturan `Optional` di Spring Boot:** Gunakan sebagai **return type** saja (seperti `JpaRepository.findById`). Jangan pakai `Optional` sebagai field `@Entity`, field DTO, atau parameter method!
- **Regex (`Pattern`):** `String.matches(regex)` meng-compile regex ulang setiap kali dipanggil. Simpan sebagai konstanta `private static final Pattern EMAIL_PATTERN = Pattern.compile(...);` (thread-safe!).
- **`SecureRandom`:** Untuk OTP / token keamanan, **selalu** pakai `SecureRandom`, bukan `java.util.Random` (bisa ditebak!).

---

## 🔴 Level 3 — Lanjutan & Expert (Jebakan Produksi)

1. **`orElse(mahal())` vs `orElseGet(() -> mahal())`:** Di Java, argumen method selalu dievaluasi **sebelum** method dipanggil! Jadi `Optional.of("ADA").orElse(queryDb())` **TETAP menjalankan `queryDb()`!** Wajib pakai `orElseGet`.
2. **String Pool & Constant Folding:** `"ja" + "va"` dihitung saat compile (masuk String Pool), sedangkan `var p = "ja"; p + "va"` dibuat di Heap saat runtime.
3. **Logging Data Sensitif:** Nomor HP, email, KTP, token JWT, dan password **wajib di-masking** sebelum dicatat di log agar lolos audit keamanan (UU PDP / ISO 27001 / PCI-DSS).

---

## 🧩 Tantangan Puzzle Bertingkat

### A. Puzzle Teori
#### 🟢 Puzzle 3.1 — `BigDecimal.equals` vs `compareTo`
```java
BigDecimal a = new BigDecimal("50.0");
BigDecimal b = new BigDecimal("50.00");
System.out.println(a.equals(b) + " | " + (a.compareTo(b) == 0));
```
<details><summary>✅ Kunci & Pembahasan</summary>Output: <code>false | true</code>. <code>equals()</code> mengecek scale juga (1 vs 2), sedangkan <code>compareTo()</code> hanya membandingkan nilai angka.</details>

#### 🟡 Puzzle 3.2 — Jebakan `Optional.orElse()`
```java
static String db() { System.out.println("QUERY!"); return "FALLBACK"; }
String r = Optional.of("CACHE").orElse(db());
System.out.println(r);
```
<details><summary>💡 Hint</summary>Kapan Java mengevaluasi argumen <code>db()</code> di dalam <code>orElse(db())</code>?</details>
<details><summary>✅ Kunci & Pembahasan</summary>Mencetak <code>QUERY!</code> lalu <code>CACHE</code>! Gunakan <code>orElseGet(() -&gt; db())</code> agar <code>db()</code> tidak dipanggil saat Optional ada isinya.</details>

---

### B. Puzzle Coding (TDD di [StandardClassesPuzzle.java](../src/main/java/org/lamz/puzzles/m03_standard_classes/StandardClassesPuzzle.java))

Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m03_standard_classes.StandardClassesPuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟢 | `splitBill(BigDecimal, int)` | <details><summary>💡 Hint</summary>Validasi <code>total == null || parts &lt;= 0</code> → <code>total.divide(BigDecimal.valueOf(parts), 2, RoundingMode.HALF_UP)</code>.</details> |
| 🟢 | `isSameMoney(BigDecimal, BigDecimal)` | <details><summary>💡 Hint</summary>Jika <code>a == b</code> return <code>true</code> (menangani null-null); jika salah satu null return <code>false</code>; selain itu <code>a.compareTo(b) == 0</code>.</details> |
| 🟡 | `resolveWithLazyFallback(Optional, Supplier)` | <details><summary>💡 Hint</summary>Satu baris: <code>maybeValue.orElseGet(fallback)</code>!</details> |
| 🟡 | `maskPhoneForLog(String)` | <details><summary>💡 Hint</summary>Trim/strip dulu. Jika null/blank → <code>""</code>. Jika <code>len &lt;= 8</code> → <code>"****"</code>. Selain itu: <code>clean.substring(0, 4) + "*".repeat(len - 8) + clean.substring(len - 4)</code>.</details> |
| 🟢 | `joinNonBlank(List<String>)` | <details><summary>💡 Hint</summary>Pakai <code>StringJoiner(", ")</code> di dalam loop, skip jika <code>s == null || s.isBlank()</code>, tambahkan <code>s.strip()</code>.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa memakai `StringJoiner`/`StringBuilder`, `strip()`, `isBlank()`, dan `BigDecimal.divide` dengan `RoundingMode`.
- **🥈 Silver:** Semua test di `StandardClassesPuzzleTest` **hijau** & paham beda `orElse` vs `orElseGet`.
- **🥇 Gold:** Bisa menjelaskan bahaya `new BigDecimal(double)`, kenapa `Pattern` harus `static final`, dan aturan masking log produksi.

Lanjut ke **[04-java-generics.md](04-java-generics.md)** →
