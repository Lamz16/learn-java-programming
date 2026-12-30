# 01 — Java Dasar

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥉 Fondasi Pemula → 🥈 Jembatan Siap Kerja
- **Prasyarat:** Tidak ada (mulai dari nol!)
- **Estimasi Waktu:** 3–4 jam (baca + praktik + puzzle)
- **Puzzle Coding:** [DasarPuzzle.java](../src/main/java/org/lamz/puzzles/m01_dasar/DasarPuzzle.java) · **Test:** [DasarPuzzleTest.java](../src/test/java/org/lamz/puzzles/m01_dasar/DasarPuzzleTest.java)
- **Target Terukur:** Memilih tipe data aman, menulis `switch` modern tanpa preview error, membandingkan objek wrapper secara null-safe, memakai varargs (`int...`), loop/rekursi, serta mencegah *integer overflow* & `NullPointerException`.

> **👴 Pesan Pembuka dari Senior:** Banyak junior mengira "Java Dasar" itu cuma buat ujian kuliah dan bisa di-skip biar cepat masuk Spring Boot. Salah besar. Dari puluhan insiden tengah malam yang pernah saya tangani selama bertahun-tahun, sebagian besar bug paling memalukan berasal dari sini: `Long == Long` yang lolos waktu testing lalu jebol di user ke-128, `int` overflow di kalkulasi poin loyalti, `double` yang bikin selisih Rp1 di rekonsiliasi bank, dan `Integer null` yang meledak `NullPointerException` saat di-unbox. Kuasai halaman ini sampai jadi refleks.

---

## 🟢 Level 1 — Pemula (Konsep & Contoh Lengkap Baris demi Baris)

### 1.1 Bagaimana Kode Java Berjalan di Laptop vs Server?
- **`.java` (Source code):** File teks yang kamu tulis di IntelliJ.
- **`javac` (Compiler):** Mengecek tipe data dan menerjemahkan `.java` menjadi **bytecode `.class`**.
- **JVM (Java Virtual Machine):** Mesin yang menjalankan `.class` di OS apa pun (Windows dev, Linux Docker prod).
- **JDK:** Paket lengkap developer (compiler + JVM + standard library).
- **Realita Produksi:** Di server kantor, kita tidak menjalankan IntelliJ — kita mengemas bytecode ke `.jar`, memasukkannya ke image Docker (mis. `eclipse-temurin:21-jre-alpine`), lalu dijalankan oleh `java -jar app.jar`.

### 1.2 Tipe Data Primitif vs Wrapper (Objek)
Bayangkan **primitif** (`int`) seperti angka langsung di atas kertas (selalu punya nilai, default `0`, tidak bisa `null`). Sedangkan **wrapper** (`Integer`) seperti **kotak** yang membungkus angka — kotaknya bisa berisi angka, atau bisa **kosong (`null`)**.

| Primitif (tidak bisa `null`) | Default | Ukuran & Rentang | Wrapper (bisa `null`) | Pemakaian Nyata di Backend |
| :--- | :---: | :--- | :--- | :--- |
| `byte` / `short` | `0` | 8 / 16 bit | `Byte` / `Short` | Payload biner, protokol rendah |
| `int` | `0` | 32 bit (±2,1 miliar) | `Integer` | `qty`, `page`, `size`, HTTP status code |
| `long` | `0L` | 64 bit (±9,2 × 10¹⁸) | `Long` | Primary key DB (`userId`, `orderId`), epoch ms |
| `double` / `float` | `0.0` | 64 / 32 bit IEEE-754 | `Double` / `Float` | Koordinat GPS, skor ML (**HARAM untuk uang!**) |
| `boolean` | `false` | 1 bit logis | `Boolean` | Flag `isActive`, `isEmailVerified` |
| `char` | `'\u0000'` | 16 bit UTF-16 | `Character` | Parsing 1 karakter |

```java
int quantity = 3;          // primitif: cepat, pasti punya nilai
Integer age = null;        // wrapper: boleh kosong (mis. user belum mengisi field opsional)
Long orderId = 1000L;      // huruf L wajib untuk literal long di luar rentang int
boolean isPaid = false;
String email = "budi@kantor.co.id"; // objek teks, bukan primitif
```

> **Kenapa `double` haram untuk uang?** Coba jalankan `System.out.println(0.1 + 0.2);` — hasilnya `0.30000000000000004`. Kalau itu dikalikan 1 juta transaksi/hari, laporan finance tidak akan pernah *balance*! Untuk uang/pajak/saldo **wajib `BigDecimal`** (Modul 03) atau integer dalam satuan terkecil (mis. sen / rupiah penuh dalam `long`).

### 1.3 Percabangan (`if / else if`) & Modern `switch` Expression
Di Java **tidak ada sintaks rentang `200..299`** di dalam `switch` (berbeda dengan Kotlin/Rust). Pilih alat yang sesuai:

```java
// Cara 1: if / else if — paling jelas untuk rentang angka yang tidak seragam
int age = 20;
String segment;
if (age < 0) {
    throw new IllegalArgumentException("age tidak boleh negatif: " + age);
} else if (age <= 12) {
    segment = "ANAK";
} else if (age <= 17) {
    segment = "REMAJA";
} else {
    segment = "DEWASA";
}

// Cara 2: switch expression modern (Java 14+ — tidak butuh break, tidak bisa fall-through!)
int statusCode = 201;
// Pembagian int memotong desimal: 200/100 = 2, 201/100 = 2, 299/100 = 2, 300/100 = 3
String category = switch (statusCode / 100) {
    case 2 -> "SUCCESS";
    case 4 -> "CLIENT_ERROR";
    case 5 -> "SERVER_ERROR";
    default -> "OTHER";
};
```

> **Catatan Compiler Java 21:** `when` guard di `switch` (`case Integer s when s >= 200`) hanya berlaku untuk **pattern/objek**, bukan primitif `int`. Kalau kamu menulis `switch (statusCode)` dengan `case Integer s when ...`, compiler menolak dengan `error: primitive patterns are a preview feature`. Jangan nyalakan `--enable-preview` di produksi — pakai `switch (statusCode / 100)` atau `if/else`!

### 1.4 Loop (`for`, `for-each`) & Manipulasi `String` Dasar
```java
int[] prices = {10_000, 25_000, 15_000}; // underscore bikin angka besar mudah dibaca!

// for klasik: dipakai saat butuh index i
for (int i = 0; i < prices.length; i++) {
    System.out.println("Item #" + (i + 1) + " = " + prices[i]);
}

// for-each: lebih bersih & anti off-by-one bug saat hanya butuh nilainya
int total = 0;
for (int price : prices) {
    total += price;
}
```

Method `String` harian:
- `s.isBlank()` → `true` untuk `""` **dan** `"   "` (selalu utamakan daripada `isEmpty()`).
- `s.strip()` → buang whitespace kiri/kanan (Unicode-aware).
- `s.toLowerCase(Locale.ROOT)` → *pro-tip senior!* Di server berbahasa Turki (`tr_TR`), `"I".toLowerCase()` berubah jadi huruf dotless `'ı'`, bukan `'i'`! Selalu tambahkan `Locale.ROOT` untuk normalisasi teknis (kode kupon, email, header).
- `new StringBuilder(s).reverse().toString()` → membalik urutan karakter.

### 1.5 Apa Itu `int... numbers`? (Varargs = *Variable Arguments*)
**Masalah:** Kita butuh method yang bisa dipanggil dengan 0 angka, 2 angka, atau 100 angka tanpa memaksa pemanggil menulis `new int[]{1, 2, 3}` setiap kali.

**Solusi:** Tanda titik tiga **`...`** (**varargs**):
```java
static int safeSum(int... numbers) {
    // Di dalam method, `numbers` berperilaku persis seperti array `int[]`!
    int total = 0;
    for (int number : numbers) {
        total = Math.addExact(total, number);
    }
    return total;
}

safeSum();               // 0  (numbers.length == 0)
safeSum(10_000);         // 10_000
safeSum(10, 20, 30, 40); // 100
```
**Aturan varargs:** Maksimal 1 parameter varargs per method, dan **wajib di posisi paling belakang** (`void audit(String event, int... ids)`).

### 1.6 Method, Overloading, Early Return & Rekursi
- **Overloading:** Nama method sama, daftar parameter berbeda (mengubah return type saja gagal compile).
- **Early Return (Guard Clause):** Validasi dulu di awal method agar tidak menumpuk `if` bersarang 5 tingkat!
- **Rekursi:** Wajib punya *base case*. Di backend nyata, rekursi paling sering dipakai untuk struktur **pohon** (kategori produk parent-child, struktur organisasi) — untuk hitung faktorial/sum sederhana di produksi, **loop iteratif** lebih aman dari `StackOverflowError`.

### 1.7 `var` (Type Inference, Java 10+)
Gunakan `var` saat tipe sudah jelas di sisi kanan (`var users = new ArrayList<User>();`), **hindari** saat menyembunyikan tipe penting bagi pembaca PR (`var x = service.process();` — ini bikin reviewer harus bolak-balik buka definisi method!).

---

## 🟡 Level 2 — Menengah (Memori JVM, PR Review & Praktik Kantor)

### 2.1 Stack vs Heap & *Pass-by-Value*
- **Stack (per thread):** Variabel lokal primitif dan *referensi/alamat* objek. Bersih otomatis begitu method selesai.
- **Heap (dibagi seluruh thread):** Objek aktual (`new Order()`, `new StringBuilder()`). Dibersihkan oleh **Garbage Collector (GC)**.
- **Java SELALU *pass-by-value*:** Mengirim objek menyalin *alamatnya*. Mengubah isi field objek (`order.setStatus(PAID)`) terlihat di pemanggil; mengarahkan ulang parameter (`order = new Order()`) **tidak** mengubah variabel pemanggil.

### 2.2 Perbandingan Wrapper (`Objects.equals`) & Unboxing Trap
```java
Long idA = 500L;
Long idB = 500L;
System.out.println(idA == idB);               // false!
System.out.println(Objects.equals(idA, idB)); // true (null-safe!)

// JEBAKAN AUTO-UNBOXING NPE:
Boolean isVip = null; // mis. kolom DB nullable
if (isVip) {          // JVM diam-diam memanggil isVip.booleanValue() -> NullPointerException!
    applyDiscount();
}
// BENAR:
if (Boolean.TRUE.equals(isVip)) {
    applyDiscount();
}
```

### 2.3 Senior PR Code Review: `❌ Ditolak` vs `✅ Di-approve`
```java
// ❌ PR Junior — susah dibaca, pesan exception kosong, & boolean redundancy
public static boolean isAdult(Integer age) {
    if (age == null) {
        throw new IllegalArgumentException(); // pesan kosong! On-call bingung nilai mana yg salah
    }
    if (age >= 18) {
        return true;
    } else {
        return false;
    }
}

// ✅ Versi yang Di-approve Senior — fail-fast, informatif, ringkas
public static boolean isAdult(Integer age) {
    if (age == null || age < 0) {
        throw new IllegalArgumentException("age harus >= 0, diterima: " + age);
    }
    return age >= 18;
}
```

---

## 🔴 Level 3 — Lanjutan & Expert (War Stories & Jebakan Produksi)

### 💀 War Story #1 — "Bug ID 128" yang Lolos QA 3 Bulan!
- **Gejala:** Setelah peluncuran fitur *Edit Alamat Pengiriman*, QA menguji dengan 20 akun tes (ID `1..20`) → semua lulus. 3 bulan kemudian, user baru mulai mengeluh muncul `403 Forbidden: Bukan pemilik alamat!` secara acak!
- **Root Cause:** Di Service layer tertulis:
  ```java
  if (address.getUserId() != currentUser.getId()) { // Long != Long!
      throw new ForbiddenException("Bukan pemilik alamat");
  }
  ```
  JVM meng-cache `Long.valueOf()` untuk `-128..127`. Begitu user ke-128 mendaftar, dua objek `Long(128)` dari DB dan JWT berada di alamat memori berbeda → `!=` menjadi `true` → **semua user dengan ID ≥ 128 diblokir!**
- **Fix:** `if (!Objects.equals(address.getUserId(), currentUser.getId()))`.
- **Pencegahan:** Aktifkan rule linter/static analysis (ErrorProne / SpotBugs / SonarQube `ReferenceEquality`) di pipeline CI!

### 💀 War Story #2 — Poin Loyalti Berubah Jadi Minus `2 Miliar`
- **Gejala:** Saat promo *10x Cashback*, akun reseller sultan mendadak punya saldo poin `-2.147.482.148`!
- **Root Cause:** Kolom poin memakai `int`. Total poin melewati `Integer.MAX_VALUE` (`2_147_483_647`) dan berputar (*silent wrap-around*) jadi negatif tanpa exception!
- **Fix:** Gunakan `long` untuk counter besar & `Math.addExact` / `Math.multiplyExact` saat aritmatika sensitif.

### Checklist Edge Case Wajib dari Senior
1. **`null` pada parameter `String`/Wrapper** → cek di baris pertama (guard clause).
2. **`"   "` (whitespace saja)** → gunakan `isBlank()`.
3. **Batas `0`, `-1`, `Integer.MAX_VALUE`, `Integer.MIN_VALUE`** → ingat `Math.abs(Integer.MIN_VALUE)` tetap **negatif**!
4. **Integer division truncation:** `int pct = (diskon / harga) * 100;` hampir selalu menghasilkan `0`! Kalikan dulu atau pakai `BigDecimal`.
5. **Locale bug:** Selalu gunakan `toLowerCase(Locale.ROOT)` / `toUpperCase(Locale.ROOT)` untuk identifier/kode!

---

## 🧩 Tantangan Puzzle Bertingkat

### A. Puzzle Teori
#### 🟢 Puzzle 1.1 — Short-Circuit
```java
int i = 0;
boolean a = false && (++i > 0);
boolean b = true || (++i > 0);
System.out.println(a + ", " + b + ", i=" + i);
```
<details><summary>💡 Hint</summary>Apakah sisi kanan <code>&&</code> dijalankan jika sisi kiri sudah <code>false</code>?</details>
<details><summary>✅ Kunci & Pembahasan</summary><code>false, true, i=0</code>. Operator <code>&&</code> dan <code>||</code> bersifat short-circuit — itu sebabnya <code>if (user != null && user.isActive())</code> aman dari NPE.</details>

#### 🟡 Puzzle 1.2 — Misteri `Long == Long`
```java
Long a = 127L, b = 127L, c = 128L, d = 128L;
System.out.println((a == b) + ", " + (c == d) + ", " + Objects.equals(c, d));
```
<details><summary>✅ Kunci & Pembahasan</summary><code>true, false, true</code>. Cache wrapper hanya mencakup <code>-128..127</code>.</details>

#### 🔴 Puzzle 1.3 — `Math.abs(Integer.MIN_VALUE)` & `Boolean null`
Apa yang terjadi jika kamu menjalankan `Math.abs(Integer.MIN_VALUE)`?
<details><summary>✅ Kunci & Pembahasan</summary>Hasilnya tetap <strong><code>-2147483648</code> (negatif!)</strong> karena <code>+2147483648</code> tidak muat di <code>int</code> (maks <code>2147483647</code>)! Jika butuh absolut aman, pakai <code>Math.absExact</code> (Java 15+) atau cast ke <code>long</code> dulu.</details>

---

### B. Puzzle Coding (TDD di [DasarPuzzle.java](../src/main/java/org/lamz/puzzles/m01_dasar/DasarPuzzle.java))
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m01_dasar.DasarPuzzleTest"`

| Tingkat | Method | Fokus Senior Review | Hint |
| :---: | :--- | :--- | :--- |
| 🟢 | `classifyHttpStatus(int)` | Langsung `return switch (...)` | <details><summary>💡 Hint</summary>Bagi <code>statusCode / 100</code> (2, 4, 5, default).</details> |
| 🟢 | `areSameIntegerValue(Integer, Integer)` | Null-safe & bebas cache trap | <details><summary>💡 Hint</summary><code>Objects.equals(a, b)</code>.</details> |
| 🟡 | `safeSum(int... numbers)` | Anti overflow diam-diam | <details><summary>💡 Hint</summary>Loop <code>for (int n : numbers) total = Math.addExact(total, n);</code>.</details> |
| 🟡 | `isPalindrome(String)` | Guard null/blank, hindari `if/else return true/false` | <details><summary>💡 Hint</summary><code>return clean.equals(reversed);</code>.</details> |
| 🔴 | `factorial(int)` | Pesan exception jelas + tahu batas `20!` | <details><summary>💡 Hint</summary><code>if (n &lt; 0) throw new IllegalArgumentException("n harus &gt;= 0: " + n);</code>.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa membaca & menulis `switch`, `if/else`, loop, varargs (`int...`), dan method dasar.
- **🥈 Silver:** Semua test di `DasarPuzzleTest` **hijau** + kode sudah lolos standar PR Review senior (pesan exception jelas, tanpa `if (cond) return true else return false`).
- **🥇 Gold:** Bisa menceritakan ulang War Story `Long == 128`, silent overflow `int`, auto-unboxing `Boolean null`, dan `Locale.ROOT`.

Lanjut ke **[02-java-oop.md](02-java-oop.md)** →
