# 01 — Java Dasar

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥉 Fondasi Pemula
- **Prasyarat:** Tidak ada (bisa dimulai dari nol!)
- **Estimasi Waktu:** 3–4 jam (baca + coba contoh + puzzle)
- **Puzzle Coding:** [DasarPuzzle.java](../src/main/java/org/lamz/puzzles/m01_dasar/DasarPuzzle.java) · **Test:** [DasarPuzzleTest.java](../src/test/java/org/lamz/puzzles/m01_dasar/DasarPuzzleTest.java)
- **Target Terukur:** Setelah modul ini, kamu mampu memilih tipe data yang aman, menulis `switch` modern, memahami perbandingan objek `Integer` tanpa jebakan, memakai varargs (`int...`), loop, dan mencegah integer overflow.

---

## 🟢 Level 1 — Pemula (Konsep & Contoh Lengkap Baris demi Baris)

### 1.1 Bagaimana Kode Java Berjalan? (Analogi Dapur)
- **`.java` (Resep):** File kode yang kamu tulis.
- **`javac` (Compiler):** Menerjemahkan resep menjadi `.class` (bytecode).
- **JVM (Java Virtual Machine):** Koki yang menjalankan `.class` di OS mana pun (Windows, Linux, Docker).
- **JDK:** Paket lengkap untuk developer (Compiler + JVM + library standar).

### 1.2 Tipe Data Primitif vs Wrapper (Objek)
Bayangkan **primitif** (`int`) seperti angka langsung di atas kertas (selalu punya nilai, default `0`, tidak bisa `null`). Sedangkan **wrapper** (`Integer`) seperti **kotak** yang membungkus angka — kotaknya bisa berisi angka, atau bisa **kosong (`null`)**.

| Primitif (tidak bisa `null`) | Default | Ukuran | Wrapper (bisa `null`) | Contoh Pemakaian |
| :--- | :---: | :---: | :--- | :--- |
| `byte` / `short` | `0` | 8 / 16 bit | `Byte` / `Short` | Data biner kecil |
| `int` | `0` | 32 bit (±2,1 miliar) | `Integer` | Jumlah item, umur, status HTTP |
| `long` | `0L` | 64 bit | `Long` | ID database (`userId`, `orderId`) |
| `double` / `float` | `0.0` | 64 / 32 bit | `Double` / `Float` | Sains/grafik (**JANGAN untuk uang!**) |
| `boolean` | `false` | 1 bit logis | `Boolean` | Flag `isActive`, `isPaid` |
| `char` | `'\u0000'` | 16 bit | `Character` | 1 karakter `'A'` |

```java
int jumlah = 5;          // primitif: cepat, pasti punya nilai
Integer umur = null;     // wrapper: boleh kosong (misal user belum mengisi umur di form)
Long orderId = 1000L;    // huruf L menandakan angka bertipe long
boolean aktif = true;
String nama = "Andika";  // String bukan primitif, tapi objek teks
```

> **Perhatian:** `double` tidak akurat untuk uang (`0.1 + 0.2` hasilnya `0.30000000000000004`!). Untuk harga/saldo nanti kita pakai `BigDecimal` di Modul 03.

### 1.3 Percabangan (`if / else if`) & Modern `switch` Expression
Di Java **tidak ada sintaks rentang `200..299`** di dalam `switch` (berbeda dengan Kotlin/Rust). Cara paling jelas untuk rentang di Java adalah `if / else if`, atau trik pembagian integer jika kelipatannya rapi:

```java
// Cara 1: if / else if (paling umum untuk rentang angka bebas)
int age = 20;
String kategori;
if (age <= 12) {
    kategori = "ANAK";
} else if (age <= 17) {
    kategori = "REMAJA";
} else {
    kategori = "DEWASA";
}

// Cara 2: switch expression modern (Java 14+ — tidak butuh `break`!)
int statusCode = 201;
// Pembagian int memotong koma: 200/100 = 2, 201/100 = 2, 299/100 = 2!
String statusLabel = switch (statusCode / 100) {
    case 2 -> "SUCCESS";
    case 4 -> "CLIENT_ERROR";
    case 5 -> "SERVER_ERROR";
    default -> "OTHER";
};
System.out.println(statusLabel); // Output: SUCCESS
```

*(Catatan Java 21: `when` guard di `switch` hanya berlaku untuk **pattern / objek** seperti `Integer`, bukan primitif `int`. Jika ingin memakainya, bungkus dengan `switch (Integer.valueOf(statusCode))` — kalau tidak, compiler akan menolak dengan pesan `primitive patterns are a preview feature`.)*

### 1.4 Loop (`for`, `for-each`) & String Dasar
```java
int[] angka = {10, 20, 30};

// for klasik (saat butuh index i)
for (int i = 0; i < angka.length; i++) {
    System.out.println("index " + i + " = " + angka[i]);
}

// for-each (lebih bersih saat hanya butuh nilainya)
int total = 0;
for (int n : angka) {
    total += n;
}
System.out.println(total); // Output: 60
```

Method `String` yang sering dipakai pemula:
- `text.isBlank()` → `true` jika kosong `""` atau cuma spasi `"   "` (lebih aman dari `isEmpty()`!).
- `text.toLowerCase()` → ubah semua huruf jadi huruf kecil.
- `text.replace(" ", "")` → hapus semua spasi.
- `new StringBuilder(text).reverse().toString()` → membalik urutan teks!

### 1.5 Apa Itu `int... numbers`? (Varargs = *Variable Arguments*)
**Masalah:** Bagaimana kalau kita mau membuat method penjumlahan yang bisa dipanggil dengan 0 angka, 2 angka, atau 10 angka sekaligus tanpa repot menulis `new int[]{1, 2, 3}`?

**Solusi Java:** Gunakan tanda titik tiga **`...`** (**varargs**):
```java
// Cara mendefinisikan:
static int jumlahkan(int... numbers) {
    // Di dalam method, `numbers` otomatis bertipe seperti array `int[]`!
    int total = 0;
    for (int n : numbers) {
        total += n;
    }
    return total;
}

// Cara memanggil (bebas berapa pun jumlah angkanya!):
jumlahkan();                // -> 0  (numbers.length == 0)
jumlahkan(5);               // -> 5  (numbers.length == 1)
jumlahkan(1, 2, 3, 4, 5);   // -> 15 (numbers.length == 5)
```
**Aturan varargs:** Hanya boleh ada **1** parameter varargs dalam satu method, dan wajib ditaruh **paling akhir** (contoh benar: `void log(String judul, int... angka)`).

### 1.6 Method, Overloading & Rekursi Sederhana
- **Overloading:** Nama method sama, parameter berbeda: `add(int a, int b)` dan `add(double a, double b)`.
- **Rekursi:** Method memanggil dirinya sendiri untuk memecah masalah besar menjadi masalah lebih kecil — **WAJIB** punya *base case* (kondisi berhenti)!
```java
// Faktorial: 5! = 5 * 4 * 3 * 2 * 1 = 120, dan 0! = 1
static long factorial(int n) {
    if (n <= 1) return 1L;          // base case (berhenti di sini!)
    return n * factorial(n - 1);    // langkah rekursif
}
```

### 1.7 `var` (Type Inference, Java 10+)
```java
var harga = 15000;    // compiler otomatis mengunci tipenya menjadi int (bukan dynamic!)
var nama = "Budi";    // otomatis bertipe String
```
`var` hanya boleh dipakai untuk **variabel lokal** yang langsung diberi nilai (tidak boleh untuk parameter method atau field class).

---

## 🟡 Level 2 — Menengah (Cara Kerja Memori & Praktik Aman)

### 2.1 Stack vs Heap & Java Selalu *Pass-by-Value*
- **Stack (per thread):** menyimpan variabel primitif dan *referensi/alamat* objek.
- **Heap (bersama semua thread):** menyimpan objek sebenarnya (`new StringBuilder()`, `new User()`).
- Saat mengirim argumen ke method, Java selalu mengirim **salinan nilai**:
  - Primitif → salinan angkanya (perubahan di method tidak mengubah variabel asli).
  - Objek → salinan alamatnya (mengubah *isi* objek terlihat di luar, tapi meng-assign ulang parameter `obj = new ...` tidak mengubah variabel pemanggil).

### 2.2 Cara Aman Membandingkan Wrapper (`Objects.equals`)
`Integer` adalah objek! Operator `==` membandingkan alamat memori, bukan angka.
```java
import java.util.Objects;

Integer a = 1000;
Integer b = 1000;
System.out.println(a == b);               // false! (alamat memori berbeda)
System.out.println(a.equals(b));          // true  (tapi error NullPointerException jika a == null!)
System.out.println(Objects.equals(a, b)); // true  (AMAN walaupun a atau b bernilai null!)
```
Di belakang layar, `Objects.equals(a, b)` berarti: `(a == b) || (a != null && a.equals(b))`.

### 2.3 Mencegah Integer Overflow Diam-Diam (`Math.addExact`)
Di Java, `int` maksimal hanya `2_147_483_647` (`Integer.MAX_VALUE`). Kalau kamu tambahkan `1`:
```java
int bad = Integer.MAX_VALUE + 1;
System.out.println(bad); // -2147483648 (BERPUTAR JADI MINUS tanpa error!)

// Solusi aman: melempar ArithmeticException jika overflow!
int safe = Math.addExact(Integer.MAX_VALUE, 1);
```

### 2.4 Relevansi ke Spring Boot
- Di kode kantor, kamu akan sangat sering melihat `Objects.equals(order.getUserId(), currentUser.getId())` untuk membandingkan `Long` ID dari database.
- Auto-unboxing `Integer null` ke `int` adalah salah satu penyebab `NullPointerException` paling sering di Controller/Service!

---

## 🔴 Level 3 — Lanjutan & Expert (Edge Cases & Jebakan Produksi)

1. **Integer Caching (`-128..127`):** JVM meng-cache objek `Integer` dari `-128` sampai `127`. Akibatnya bug `userId == otherId` **lolos saat testing lokal** (ID `1..10`), lalu **diam-diam rusak di production** setelah jumlah user melewati `127`!
2. **Division Truncation & Modulo Negatif:** `5 / 2` hasilnya `2` (bukan `2.5`). Dan di Java `-5 % 2` hasilnya `-1` (bukan `1`!).
3. **Short-Circuit Guard:** `if (user != null && user.isActive())` aman karena jika kiri `false`, kanan tidak pernah dijalankan. Hati-hati jangan tertukar dengan `&` tunggal (tidak short-circuit!).
4. **Overflow pada Faktorial:** `21!` melebihi batas `long` (`Long.MAX_VALUE`). Untuk angka sangat besar, gunakan `BigInteger`.
5. **StackOverflowError pada Rekursi Dalam:** Setiap pemanggilan rekursi memakan 1 *stack frame*. Jika kedalaman puluhan ribu (misal data pohon sangat dalam dari DB), ubah ke loop iteratif!

---

## 🧩 Tantangan Puzzle Bertingkat

### A. Puzzle Teori (Tebak Output Sebelum Buka Kunci!)

#### 🟢 Puzzle 1.1 — Short-Circuit
```java
int i = 0;
boolean a = false && (++i > 0);
boolean b = true || (++i > 0);
System.out.println(a + ", " + b + ", i=" + i);
```
<details>
<summary>💡 Hint</summary>
Jika sisi kiri dari <code>&&</code> sudah <code>false</code>, apakah Java perlu mengecek sisi kanan?
</details>
<details>
<summary>✅ Kunci & Pembahasan</summary>
Output: <code>false, true, i=0</code>. Operator <code>&&</code> dan <code>||</code> bersifat <em>short-circuit</em> sehingga <code>++i</code> tidak pernah dieksekusi!
</details>

#### 🟡 Puzzle 1.2 — Misteri `Integer ==`
```java
Integer a = 100;
Integer b = 100;
Integer c = 200;
Integer d = 200;
System.out.println((a == b) + ", " + (c == d) + ", " + Objects.equals(c, d));
```
<details>
<summary>💡 Hint</summary>
Ingat rentang cache JVM untuk <code>Integer.valueOf()</code>: <code>-128..127</code>.
</details>
<details>
<summary>✅ Kunci & Pembahasan</summary>
Output: <code>true, false, true</code>. <code>a</code> dan <code>b</code> menunjuk objek cache yang sama; <code>c</code> dan <code>d</code> dua objek berbeda. Selalu gunakan <code>Objects.equals()</code>!
</details>

#### 🔴 Puzzle 1.3 — Pass-by-Value Trap
```java
static void ubah(int x, StringBuilder sb, StringBuilder reassign) {
    x = 99;
    sb.append("!");
    reassign = new StringBuilder("BARU");
}
int num = 10;
StringBuilder s1 = new StringBuilder("Halo");
StringBuilder s2 = new StringBuilder("Lama");
ubah(num, s1, s2);
System.out.println(num + " | " + s1 + " | " + s2);
```
<details>
<summary>💡 Hint</summary>
Bedakan memodifikasi <em>isi</em> objek di Heap (<code>sb.append</code>) vs mengarahkan ulang variabel lokal (<code>reassign = new ...</code>).
</details>
<details>
<summary>✅ Kunci & Pembahasan</summary>
Output: <code>10 | Halo! | Lama</code>. Java selalu <em>pass-by-value</em>; reassign parameter lokal tidak pernah mengubah variabel milik caller.
</details>

---

### B. Puzzle Coding (TDD di [DasarPuzzle.java](../src/main/java/org/lamz/puzzles/m01_dasar/DasarPuzzle.java))

Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m01_dasar.DasarPuzzleTest"`

| Tingkat | Method | Tujuan | Hint |
| :---: | :--- | :--- | :--- |
| 🟢 | `classifyHttpStatus(int)` | Kembalikan kategori HTTP status dengan `switch` expression | <details><summary>💡 Hint</summary>Bagi <code>statusCode / 100</code> (case 2, 4, 5, default), atau bungkus <code>Integer.valueOf(statusCode)</code> jika ingin pakai <code>when</code> guard.</details> |
| 🟢 | `areSameIntegerValue(Integer, Integer)` | Bandingkan 2 `Integer` secara null-safe | <details><summary>💡 Hint</summary>Gunakan <code>Objects.equals(a, b)</code>.</details> |
| 🟡 | `safeSum(int... numbers)` | Jumlahkan varargs dengan aman dari overflow | <details><summary>💡 Hint</summary>Loop <code>for (int n : numbers)</code> lalu update <code>total = Math.addExact(total, n);</code>.</details> |
| 🟡 | `isPalindrome(String)` | Abaikan spasi & huruf besar/kecil; `null`/blank → `false` | <details><summary>💡 Hint</summary>Cek <code>if (text == null || text.isBlank()) return false;</code> → bersihkan dengan <code>replace(" ", "").toLowerCase()</code> → bandingkan dengan <code>new StringBuilder(clean).reverse().toString()</code>.</details> |
| 🔴 | `factorial(int)` | Hitung `n!`, tolak `n < 0` | <details><summary>💡 Hint</summary>Lempar <code>IllegalArgumentException</code> jika <code>n &lt; 0</code>. Base case: <code>n &lt;= 1</code> kembalikan <code>1L</code>.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Memahami primitif vs wrapper, `if/else` vs `switch`, loop, dan `int... numbers` (varargs) + minimal 2 test lulus.
- **🥈 Silver:** Seluruh 5 test di `DasarPuzzleTest` **hijau** & bisa menjelaskan kenapa `Objects.equals` wajib dipakai untuk `Integer`/`Long`.
- **🥇 Gold:** Bisa menjelaskan *Stack vs Heap*, *pass-by-value*, integer caching `-128..127`, *integer overflow*, dan kenapa `double` tidak boleh dipakai untuk uang.

Lanjut ke **[02-java-oop.md](02-java-oop.md)** →
