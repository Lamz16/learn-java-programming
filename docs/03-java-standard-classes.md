# 03 — Java Standard Classes (Workshop Lengkap: Alat Bawaan JDK Sehari-hari)

> **Catatan Cara Baca:** Setelah bisa bikin class & object (Modul 02), di modul ini kita belajar **memakai senjata bawaan JDK** secara benar dari dasar sampai trik produksi: `String`/`StringBuilder`/`StringJoiner`, `BigDecimal`, `Optional`, `Objects`, `UUID`, Regex (`Pattern`), `Base64`, dan `SecureRandom`.
>
> **Puzzle Coding:** [StandardClassesPuzzle.java](../src/main/java/org/lamz/puzzles/m03_standard_classes/StandardClassesPuzzle.java) · **Test:** [StandardClassesPuzzleTest.java](../src/test/java/org/lamz/puzzles/m03_standard_classes/StandardClassesPuzzleTest.java)

---

## 1. `String`, `StringBuilder`, & `StringJoiner` (Mekanisme Pengolahan Teks)

### Kenapa `String` Tidak Pernah Berubah (*Immutable*)?
```java
String s = "Halo";
s = s + " Dunia";
```
Baris ke-2 **tidak mengedit** `"Halo"`. JVM membuat **objek String baru** `"Halo Dunia"` lalu mengarahkan variabel `s` ke objek baru itu. Di dalam loop 10.000 kali, `+` menciptakan ~10.000 objek sampah sementara!

### Cara Membuat & Memakai `StringBuilder` (Mutable — Cepat!)
```java
StringBuilder sb = new StringBuilder();
for (int i = 1; i <= 5; i++) {
    sb.append(i).append("-");
}
String hasil = sb.toString(); // "1-2-3-4-5-"
```

### Cara Membuat & Memakai `StringJoiner` (Rapi untuk Pemisah!)
Kalau kamu ingin menggabungkan item dengan `", "` **tanpa koma nyangkut di ujung belakang**:
```java
StringJoiner joiner = new StringJoiner(", "); // delimiter = ", "
joiner.add("java");
joiner.add("spring");
joiner.add("boot");
System.out.println(joiner.toString()); // "java, spring, boot" (tidak ada koma di akhir!)
```

### Method `String` Wajib Hafal (Dengan Contoh & Output!)
```java
String s = "  081234567890  ";
String clean = s.strip();               // "081234567890" (buang spasi kiri/kanan)
clean.length();                         // 12
clean.substring(0, 4);                  // "0812" (mulai index 0, berhenti SEBELUM index 4!)
clean.substring(clean.length() - 4);    // "7890" (4 karakter terakhir!)
"*".repeat(4);                          // "****" (Java 11+)
"   ".isBlank();                        // true (beda dengan "".isEmpty()!)
"Hello %s, total=%d".formatted("Budi", 3); // "Hello Budi, total=3" (Java 15+)
```

---

## 2. `BigDecimal` — Cara Lengkap Menghitung Uang Tanpa Selisih!

### Langkah 1: Cara Membuat `BigDecimal` (Jangan Salah Konstruktor!)
```java
BigDecimal salah = new BigDecimal(0.1);   // ❌ 0.100000000000000005551115123...
BigDecimal benar = new BigDecimal("0.1"); // ✅ tepat 0.1!
BigDecimal dariLong = BigDecimal.valueOf(50_000L); // ✅ tepat 50000
```

### Langkah 2: Aritmatika Dasar (Ingat: Immutable!)
```java
BigDecimal harga = new BigDecimal("100");
BigDecimal tambah = harga.add(new BigDecimal("25"));      // 125
BigDecimal kurang = harga.subtract(new BigDecimal("30")); // 70
BigDecimal kali   = harga.multiply(new BigDecimal("3"));  // 300

// Pembagian: WAJIB beri scale (jumlah angka di belakang koma) + RoundingMode!
BigDecimal bagiError = harga.divide(new BigDecimal("3")); // ❌ ArithmeticException: 33.333333...
BigDecimal bagiAman  = harga.divide(new BigDecimal("3"), 2, RoundingMode.HALF_UP); // ✅ 33.33!
```
**Kapan memakai `RoundingMode`?**
- `HALF_UP`: `0.5` selalu naik ke atas (standar struk belanja/invoice di Indonesia).
- `HALF_EVEN` (*banker's rounding*): `2.5 -> 2`, `3.5 -> 4` (mengurangi bias saat menjumlahkan jutaan transaksi bank).

### Langkah 3: Membandingkan Dua `BigDecimal`
```java
BigDecimal x = new BigDecimal("100.0");
BigDecimal y = new BigDecimal("100.00");

x.equals(y);           // ❌ FALSE! (karena scale 1 != scale 2)
x.compareTo(y) == 0;   // ✅ TRUE!  (nilai matematis sama!)
x.compareTo(y) < 0;    // x lebih kecil dari y
x.compareTo(y) > 0;    // x lebih besar dari y
```

---

## 3. `Optional<T>` — Cara Kerja & Cara Memakainya Langkah demi Langkah

**Masalah:** Method `findUserById(99L)` bisa tidak menemukan user dan mengembalikan `null`. Pemanggil sering lupa mengecek `if (user != null)` → **`NullPointerException`!**

### Langkah 1: Cara Membungkus Nilai ke `Optional`
```java
Optional<String> ada = Optional.of("Budi");           // crash NPE jika diisi null!
Optional<String> kosong = Optional.empty();           // pasti kosong
Optional<String> aman = Optional.ofNullable(rawName); // paling aman: null -> empty, non-null -> of
```

### Langkah 2: Cara Mengambil Nilainya (Dari Buruk → Idiomatik!)
```java
// ❌ JANGAN: sama saja seperti tidak pakai Optional (crash NoSuchElementException jika kosong!)
String bahaya = aman.get();

// ⚠️ Boleh, tapi verbose (tidak memanfaatkan kekuatan Optional):
String biasa;
if (aman.isPresent()) {
    biasa = aman.get();
} else {
    biasa = "Guest";
}

// ✅ TERBAIK 1: Fallback nilai statis (murah!)
String nama1 = aman.orElse("Guest");

// ✅ TERBAIK 2: Fallback hasil pemanggilan method/DB/API (WAJIB LAZY pakai orElseGet!)
// (Tulis `() -> ...` artinya: kode ini BARU dijalankan jika Optional benar-benar kosong!)
String nama2 = aman.orElseGet(() -> ambilDariDatabase());

// ✅ TERBAIK 3: Jika kosong, langsung lempar exception bisnis
String nama3 = aman.orElseThrow(() -> new IllegalStateException("User tidak ada"));

// ✅ CHAINING: ubah isinya HANYA jika ada
String hasil = Optional.ofNullable("  budi  ")
    .map(String::strip)           // "budi"
    .filter(n -> !n.isBlank())    // tetap "budi"
    .map(String::toUpperCase)     // "BUDI"
    .orElse("UNKNOWN");
```

---

## 4. `Objects`, `UUID`, `Pattern` (Regex), `Base64`, & `SecureRandom`

```java
// 1. Objects: guard null-check gagal cepat di constructor
this.email = Objects.requireNonNull(email, "email wajib diisi");
boolean same = Objects.equals(a, b); // null-safe!

// 2. UUID: membuat ID acak unik (untuk requestId, traceId, public order ID)
String idempotencyKey = UUID.randomUUID().toString();

// 3. Pattern (Regex): COMPILE SEKALI sebagai static final (thread-safe!)
private static final Pattern PHONE_PATTERN = Pattern.compile("^08\\d{8,12}$");
boolean validHp = PHONE_PATTERN.matcher("081234567890").matches();

// 4. Base64: mengubah byte[] menjadi teks aman dikirim (BUKAN enkripsi — siapa pun bisa decode!)
String encoded = Base64.getUrlEncoder().withoutPadding().encodeToString("halo".getBytes(StandardCharsets.UTF_8));

// 5. SecureRandom: WAJIB untuk OTP / token keamanan (jangan pakai java.util.Random!)
SecureRandom secureRandom = new SecureRandom();
int otp = 100_000 + secureRandom.nextInt(900_000); // 6 digit acak aman: 100000..999999
```

---

## 5. Warm-Up & Puzzle `StandardClassesPuzzle.java`

### Warm-Up 5 Menit
1. Uji `new BigDecimal(0.1)` vs `new BigDecimal("0.1")` di console.
2. Masking `"081234567890"` dengan `substring` + `repeat` secara manual di kertas:
   - Panjang = `12`. 4 awal = `"0812"`, 4 akhir = `"7890"`, jumlah bintang tengah = `12 - 8 = 4` → `"0812****7890"`.

### Puzzle Coding: [StandardClassesPuzzle.java](../src/main/java/org/lamz/puzzles/m03_standard_classes/StandardClassesPuzzle.java)
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m03_standard_classes.StandardClassesPuzzleTest"`

| Tingkat | Method | Hint Langkah demi Langkah |
| :---: | :--- | :--- |
| 🟢 | `splitBill(BigDecimal, int)` | <details><summary>💡 Hint</summary>Validasi <code>total == null || parts &lt;= 0</code> → lempar <code>IllegalArgumentException</code>. Return <code>total.divide(BigDecimal.valueOf(parts), 2, RoundingMode.HALF_UP)</code>.</details> |
| 🟢 | `isSameMoney(BigDecimal, BigDecimal)` | <details><summary>💡 Hint</summary><code>if (a == b) return true;</code> (menangani null-null). <code>if (a == null || b == null) return false;</code>. Return <code>a.compareTo(b) == 0;</code>.</details> |
| 🟡 | `resolveWithLazyFallback(Optional, Supplier)` | <details><summary>💡 Hint</summary>Satu baris: <code>return maybeValue.orElseGet(fallback);</code> (JANGAN <code>orElse(fallback.get())</code>!).</details> |
| 🟡 | `maskPhoneForLog(String)` | <details><summary>💡 Hint</summary>Jika <code>phone == null || phone.isBlank()</code> → <code>""</code>. <code>clean = phone.strip();</code>. Jika <code>clean.length() &lt;= 8</code> → <code>"****"</code>. Selain itu: <code>clean.substring(0, 4) + "*".repeat(clean.length() - 8) + clean.substring(clean.length() - 4)</code>.</details> |
| 🟢 | `joinNonBlank(List<String>)` | <details><summary>💡 Hint</summary>Buat <code>StringJoiner joiner = new StringJoiner(", ");</code>, loop setiap <code>s</code>, jika non-null &amp; non-blank lakukan <code>joiner.add(s.strip());</code>, return <code>joiner.toString();</code>.</details> |

---

## 6. Catatan Senior: Spring Boot & War Stories

1. **`orElse()` Eager Bug:** `cache.find(key).orElse(externalApi.fetch(key))` **TETAP memanggil API eksternal** walau cache HIT — latency & tagihan API meledak 10x! Wajib pakai **`orElseGet()`**.
2. **Regex ReDoS:** Nested quantifier seperti `^([a-z]+)*$` membuat 1 request aneh mengunci CPU 100%! Selalu batasi panjang input sebelum regex.
3. **Sisa Pembulatan Split Bill:** Membagi `100` ke `3` orang (`33.33 × 3 = 99.99`) menyisakan `0.01`! Di sistem finansial nyata, sisa itu wajib dialokasikan ke baris terakhir / akun adjustment agar `sum == total`.
4. **Jangan Simpan `Optional` sebagai Field Entity/DTO:** Tidak `Serializable` & memperumit serialisasi JSON. Pakai hanya sebagai **return type**!

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa memakai `StringJoiner`, `StringBuilder`, `BigDecimal.divide` dengan `RoundingMode`, dan `Optional.orElse`.
- **🥈 Silver:** Semua test `StandardClassesPuzzleTest` **hijau**, paham beda `equals` vs `compareTo` di `BigDecimal`, dan `orElse` vs `orElseGet`.
- **🥇 Gold:** Bisa menjelaskan sisa pembulatan finansial, ReDoS, `SecureRandom`, dan aturan `Optional` di Spring Boot.

Lanjut ke **[04-java-generics.md](04-java-generics.md)** →
