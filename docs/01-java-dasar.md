# 01 — Java Dasar (Workshop Lengkap: Dari Nol sampai Siap Masuk OOP)

> **Catatan Cara Baca Modul Ini:** Anggap kita baru pertama kali membuka IntelliJ. Semua mekanisme dasar Java dibangun **satu langkah demi satu langkah**: struktur file Java, variabel, tipe data, operator, percabangan, loop, array & varargs (`int...`), method, rekursi, hingga memori Stack vs Heap — lengkap dengan *trace* eksekusi baris demi baris sebelum masuk ke puzzle dan cerita insiden produksi!
>
> **Puzzle Coding:** [DasarPuzzle.java](../src/main/java/org/lamz/puzzles/m01_dasar/DasarPuzzle.java) · **Test:** [DasarPuzzleTest.java](../src/test/java/org/lamz/puzzles/m01_dasar/DasarPuzzleTest.java)

---

## Daftar Isi Alur Belajar
1. [Cara Membuat & Menjalankan Program Java Pertama](#1-cara-membuat--menjalankan-program-java-pertama)
2. [Variabel, Tipe Data Primitif vs Wrapper & Casting](#2-variabel-tipe-data-primitif-vs-wrapper--casting)
3. [Operator, Perbandingan & Jebakan Short-Circuit](#3-operator-perbandingan--jebakan-short-circuit)
4. [Percabangan (`if/else` & Modern `switch` Expression)](#4-percabangan-ifelse--modern-switch-expression)
5. [Loop (`for`, `for-each`, `while`, `break`, `continue`)](#5-loop-for-for-each-while-break-continue)
6. [Array, `String` Dasar & Varargs (`int... numbers`)](#6-array-string-dasar--varargs-int-numbers)
7. [Cara Membuat Method, Overloading & Rekursi (Dengan Trace!)](#7-cara-membuat-method-overloading--rekursi-dengan-trace)
8. [Memori Stack vs Heap, *Pass-by-Value* & `Objects.equals`](#8-memori-stack-vs-heap-pass-by-value--objectsequals)
9. [Warm-Up & Puzzle `DasarPuzzle.java` (Dengan Hint)](#9-warm-up--puzzle-dasarpuzzlejava)
10. [Catatan Senior: PR Review & War Stories](#10-catatan-senior-pr-review--war-stories)

---

## 1. Cara Membuat & Menjalankan Program Java Pertama

Setiap kode Java **harus** tinggal di dalam sebuah `class`, dan nama file `.java` wajib sama persis dengan nama `public class`-nya.

```java
// Nama file: HelloBackend.java
public class HelloBackend {
    // Titik awal eksekusi program Java selalu method `main`
    public static void main(String[] args) {
        System.out.println("Halo, Backend Java!");
    }
}
```
Apa yang terjadi di balik layar saat kamu klik tombol **Run**?
```text
HelloBackend.java  --[ javac (compiler) ]-->  HelloBackend.class (bytecode)  --[ JVM ]-->  "Halo, Backend Java!"
```
- **Compiler (`javac`)**: memeriksa apakah sintaks & tipe datamu valid sebelum program jalan (*compile-time*).
- **JVM**: menjalankan bytecode `.class` di Windows, Linux, atau container Docker (*runtime*).

---

## 2. Variabel, Tipe Data Primitif vs Wrapper & Casting

Variabel adalah **laci berlabel** di memori untuk menyimpan 1 nilai.

### 2.1 Primitif (Nilai Langsung) vs Wrapper (Objek / Bisa `null`)
```java
// PRIMITIF: selalu punya nilai, TIDAK bisa diisi null
int qty = 3;
long orderId = 100_000L;      // huruf L menandakan tipe long; `_` hanya pemisah visual
double gpsLat = -6.2088;      // desimal (JANGAN dipakai untuk uang!)
boolean isPaid = true;
char grade = 'A';             // 1 karakter memakai tanda petik tunggal

// WRAPPER: berupa objek "kotak" — boleh berisi angka, atau KOSONG (null)
Integer discountPercent = null;
Long userId = 500L;
Boolean isVip = false;
```
| Tipe Primitif | Ukuran | Rentangkira-kira | Wrapper | Dipakai Untuk |
| :--- | :---: | :--- | :--- | :--- |
| `byte` / `short` | 8 / 16 bit | -128..127 / -32k..32k | `Byte` / `Short` | Data biner kecil |
| `int` | 32 bit | ±2,1 miliar | `Integer` | Hitungan kecil, status HTTP, `page`, `qty` |
| `long` | 64 bit | ±9,2 × 10¹⁸ | `Long` | ID database (`userId`, `orderId`), timestamp |
| `float` / `double` | 32 / 64 bit | desimal IEEE-754 | `Float` / `Double` | Sains/koordinat (**bukan uang!**) |
| `boolean` | 1 bit logis | `true` / `false` | `Boolean` | Flag kondisi |

### 2.2 Konversi Tipe (Casting) & Bahaya Truncation / Overflow
```java
// Widening (kecil -> besar): OTOMATIS aman
int kecil = 100;
long besar = kecil;

// Narrowing (besar -> kecil): WAJIB tulis (int) — hati-hati data terpotong!
double pecahan = 9.99;
int bulat = (int) pecahan; // hasilnya 9 (bukan 10!)

// Pembagian int selalu memotong desimal!
System.out.println(5 / 2);       // 2
System.out.println(5 / 2.0);     // 2.5

// Integer Overflow diam-diam (tanpa error!):
System.out.println(Integer.MAX_VALUE + 1); // -2147483648!
// Solusi aman: melempar ArithmeticException jika melampaui batas int
System.out.println(Math.addExact(Integer.MAX_VALUE, 1)); // CRASH dengan ArithmeticException
```

### 2.3 `var` (Type Inference, Java 10+)
`var` bukan tipe dinamis seperti JavaScript — compiler tetap mengunci tipe pastinya saat compile!
```java
var count = 10;       // otomatis bertipe int (tidak bisa diubah jadi "sepuluh" nanti!)
var name = "Andika";  // otomatis bertipe String
```
Hanya boleh dipakai untuk variabel lokal yang langsung diberi nilai (tidak boleh untuk parameter atau field class).

---

## 3. Operator, Perbandingan & Jebakan Short-Circuit

```java
// Aritmatika: +, -, *, /, % (sisa bagi / modulo)
int sisa = 10 % 3; // 1 (sering dipakai untuk cek genap: n % 2 == 0)

// Perbandingan (hanya untuk PRIMITIF): ==, !=, <, <=, >, >=
boolean sama = (10 == 10); // true

// Logika: && (DAN), || (ATAU), ! (BUKAN)
boolean bolehMasuk = (umur >= 18) && isMember;
```
**Mekanisme *Short-Circuit*:**
- `a && b`: jika `a` sudah `false`, Java **TIDAK mengecek `b`** (pasti `false`!).
- `a || b`: jika `a` sudah `true`, Java **TIDAK mengecek `b`** (pasti `true`!).
Itulah sebabnya baris ini **aman dari `NullPointerException`**:
```java
if (text != null && !text.isBlank()) { // jika text null, !text.isBlank() tidak pernah dipanggil!
    System.out.println("Teks valid");
}
```

---

## 4. Percabangan (`if/else` & Modern `switch` Expression)

### 4.1 `if / else if / else` — Pilihan Utama untuk Rentang Bebas
```java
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
```

### 4.2 Modern `switch` Expression (Java 14+)
Tidak butuh `break;` dan langsung mengembalikan nilai!
```java
int statusCode = 201;
// Di Java TIDAK ada syntax range `200..299` di switch!
// Trik bersih untuk rentang kelipatan 100: bagi dengan 100!
// 199 / 100 = 1 | 200..299 / 100 = 2 | 400..499 / 100 = 4 | 500..599 / 100 = 5
String category = switch (statusCode / 100) {
    case 2 -> "SUCCESS";
    case 4 -> "CLIENT_ERROR";
    case 5 -> "SERVER_ERROR";
    default -> "OTHER";
};
```
*(Kalau suatu saat kamu butuh blok lebih dari 1 baris di dalam `case -> { ... }`, gunakan keyword **`yield nilai;`** untuk mengembalikan hasilnya.)*

> **Kenapa `case Integer s when ...` pada `int` error?** Di Java 21, *pattern matching* di `switch` hanya berlaku untuk **objek** (bukan primitif `int`). Kalau memakainya pada `int`, compiler menolak: `primitive patterns are a preview feature`. Jangan aktifkan `--enable-preview` di project kerja — pakai pembagian `statusCode / 100` atau `if/else`!

---

## 5. Loop (`for`, `for-each`, `while`, `break`, `continue`)

```java
// 1. for klasik: saat butuh nomor index (0, 1, 2, ...)
for (int i = 0; i < 3; i++) {
    System.out.println("Putaran index = " + i);
}

// 2. while: saat belum tahu pasti berapa kali mengulang (selama kondisi true)
int attempt = 0;
while (attempt < 3) {
    attempt++;
    if (attempt == 2) continue; // lewati sisa putaran ke-2, lanjut ke putaran ke-3
    System.out.println("Percobaan ke-" + attempt); // mencetak 1 dan 3
}

// 3. for-each: paling rapi untuk membaca isi array atau list dari awal sampai akhir
int[] scores = {80, 90, 75};
int total = 0;
for (int score : scores) {
    total += score;
}
System.out.println("Total = " + total); // 245
```
`break;` langsung **menghentikan seluruh loop**, sedangkan `continue;` hanya **melompati sisa 1 putaran saat ini**.

---

## 6. Array, `String` Dasar & Varargs (`int... numbers`)

### 6.1 Array — Wadah Berukuran Tetap (Index Mulai dari `0`!)
```java
int[] numbers = {10, 20, 30};
System.out.println(numbers[0]);      // 10 (elemen pertama!)
System.out.println(numbers.length);  // 3
// numbers[3] -> ArrayIndexOutOfBoundsException! (index valid hanya 0..length-1)
```

### 6.2 `int... numbers` (Varargs = *Variable Arguments*)
**Masalah:** Bagaimana kalau ingin memanggil method dengan jumlah angka yang berubah-ubah (`sum()`, `sum(5)`, `sum(1, 2, 3, 4)`) tanpa repot menulis `new int[]{1, 2, 3, 4}`?
```java
// Tanda `...` artinya: terima 0 atau lebih nilai `int`
public static int safeSum(int... numbers) {
    // Di DALAM method, `numbers` otomatis diperlakukan seperti array `int[]`!
    int total = 0;
    for (int number : numbers) {
        total = Math.addExact(total, number); // seperti total + number, tapi error jika overflow!
    }
    return total;
}

// Cara memanggilnya:
safeSum();            // numbers = {}       -> 0
safeSum(5);           // numbers = {5}      -> 5
safeSum(1, 2, 3, 4);  // numbers = {1,2,3,4}-> 10
```
**Aturan varargs:** Maksimal 1 parameter varargs per method, dan wajib di posisi **paling belakang**.

### 6.3 Manipulasi `String` Dasar & `StringBuilder`
```java
String raw = "  Kasur Ini Rusak  ";
boolean kosong = raw.isBlank();                 // false (true untuk "" atau "   ")
String tanpaSpasi = raw.replace(" ", "");       // "KasurIniRusak"
String hurufKecil = tanpaSpasi.toLowerCase(Locale.ROOT); // "kasurinirusak"
String dibalik = new StringBuilder(hurufKecil).reverse().toString(); // "kasurinirusak"
boolean isPalindrome = hurufKecil.equals(dibalik);       // true!
```
*(Ingat: `String` adalah objek — selalu bandingkan isinya memakai `.equals()`, **jangan** `==`!)*

---

## 7. Cara Membuat Method, Overloading & Rekursi (Dengan Trace!)

### Anatomi Method
```java
public static   long       factorial   (int n) {
// ^^^^^^^      ^^^^       ^^^^^^^^^    ^^^^^
// modifier     return     nama         parameter input
```
- Jika tidak mengembalikan nilai, return type ditulis **`void`**.
- **Guard Clause (Early Return):** validasi input di baris paling atas agar logika inti tidak tenggelam di dalam `if` bersarang!
- **Method Overloading:** dua method boleh bernama sama selama daftar parameternya berbeda: `add(int a, int b)` dan `add(double a, double b)`.

### Rekursi — Trace Eksekusi Langkah demi Langkah!
**Faktorial** (`n!`): `4! = 4 × 3 × 2 × 1 = 24`, dan `0! = 1`, `1! = 1`.
```java
public static long factorial(int n) {
    if (n < 0) {
        throw new IllegalArgumentException("n harus >= 0, diterima: " + n);
    }
    if (n <= 1) {
        return 1L; // BASE CASE: kondisi berhenti agar tidak infinite loop!
    }
    return n * factorial(n - 1); // memanggil diri sendiri dengan masalah lebih kecil
}
```
Trace `factorial(4)`:
```text
factorial(4) -> 4 * factorial(3)
             -> 4 * (3 * factorial(2))
             -> 4 * (3 * (2 * factorial(1)))
             -> 4 * (3 * (2 * 1))
             -> 4 * (3 * 2)
             -> 4 * 6
             -> 24
```
*(Bandingkan dengan versi **loop iteratif** — lebih hemat memori Stack dan tidak bisa `StackOverflowError` untuk `n` besar!)*

---

## 8. Memori Stack vs Heap, *Pass-by-Value* & `Objects.equals`

- **Stack (per thread):** menyimpan variabel primitif dan *alamat referensi* objek.
- **Heap (bersama):** menyimpan objek asli (`new StringBuilder(...)`, `Integer.valueOf(1000)`).
- **Java selalu *pass-by-value*:** mengirim primitif menyalin angkanya; mengirim objek menyalin *alamatnya*. Mengubah isi objek lewat method terlihat di luar, tapi meng-assign ulang parameter `sb = new StringBuilder("BARU")` tidak mengubah variabel pemanggil.

### Perbandingan Wrapper (`Integer`, `Long`) Secara Aman
```java
Integer a = 1000;
Integer b = 1000;
System.out.println(a == b);               // false! (bandingkan alamat memori, bukan nilai!)
System.out.println(a.equals(b));          // true   (tapi NPE jika a == null!)
System.out.println(Objects.equals(a, b)); // true   (null-safe!)
```
`Objects.equals(a, b)` di dalam JDK sesederhana: `return (a == b) || (a != null && a.equals(b));`.

---

## 9. Warm-Up & Puzzle `DasarPuzzle.java`

### Warm-Up 5 Menit (Sebelum Puzzle)
Coba tulis di `main` sementara lalu tebak outputnya:
1. Hitung `10 / 4` vs `10 / 4.0`.
2. Bandingkan `Integer x = 200; Integer y = 200;` memakai `==` vs `Objects.equals(x, y)`.
3. Panggil method `sum(int... nums)` dengan 0 argumen dan 4 argumen.

### Puzzle Coding: [DasarPuzzle.java](../src/main/java/org/lamz/puzzles/m01_dasar/DasarPuzzle.java)
| Tingkat | Method | Konsep yang Dilatih | Hint |
| :---: | :--- | :--- | :--- |
| 🟢 | `classifyHttpStatus(int)` | Modern `switch` + integer division | <details><summary>💡 Hint</summary><code>return switch (statusCode / 100) { case 2 -&gt; "SUCCESS"; ... };</code></details> |
| 🟢 | `areSameIntegerValue(Integer, Integer)` | Null-safe wrapper comparison | <details><summary>💡 Hint</summary><code>return Objects.equals(a, b);</code></details> |
| 🟡 | `safeSum(int... numbers)` | Varargs + anti overflow | <details><summary>💡 Hint</summary>Loop <code>for (int n : numbers) total = Math.addExact(total, n);</code></details> |
| 🟡 | `isPalindrome(String)` | Guard null/blank + `StringBuilder.reverse()` | <details><summary>💡 Hint</summary>Return <code>clean.equals(reversed);</code> langsung tanpa <code>if/else return true/false</code>.</details> |
| 🔴 | `factorial(int)` | Guard exception informatif + base case | <details><summary>💡 Hint</summary>Sertakan pesan di <code>IllegalArgumentException</code>; base case <code>n &lt;= 1</code> return <code>1L</code>.</details> |

---

## 10. Catatan Senior: PR Review & War Stories

### PR Code Review (`❌` vs `✅`)
```java
// ❌ Pesan exception kosong & if/else boolean redundan
if (age == null) throw new IllegalArgumentException();
if (age >= 18) return true; else return false;

// ✅ Jelas bagi on-call & ringkas
if (age == null || age < 0) throw new IllegalArgumentException("age harus >= 0: " + age);
return age >= 18;
```

### War Stories Nyata
1. **Bug User ID 128 (`Long != Long`):** Lolos QA selama 3 bulan (akun test ID `1..20` masih kena cache JVM `-128..127`), lalu memblokir semua user ID ≥ 128 di production! → **Selalu `Objects.equals()`**.
2. **Poin Loyalti Berputar Minus (`int` overflow):** Promo 10x cashback melewati `2_147_483_647` → saldo berubah jadi `-2 Miliar`! → Pakai `long` / `Math.addExact`.
3. **Auto-unboxing `Boolean null`:** `Boolean isVip = null; if (isVip)` → `NullPointerException`! → Pakai `Boolean.TRUE.equals(isVip)`.
4. **Locale Turki (`"I".toLowerCase()`):** Berubah jadi dotless `'ı'`! → Selalu pakai `Locale.ROOT` untuk normalisasi kode teknis.
5. **`Math.abs(Integer.MIN_VALUE)`** tetap bernilai **negatif** (`-2147483648`).

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa membuat `main`, variabel primitif/wrapper, `if/else`, `switch`, loop, array, varargs, dan method dasar.
- **🥈 Silver:** Semua test `DasarPuzzleTest` **hijau** + kode bersih (pesan exception jelas, tanpa `if/else return true/false`).
- **🥇 Gold:** Bisa menjelaskan *Stack vs Heap*, *pass-by-value*, caching `-128..127`, overflow, `Locale.ROOT`, dan `Boolean.TRUE.equals`.

Lanjut ke **[02-java-oop.md](02-java-oop.md)** →
