# 01 — Java Dasar

> **Puzzle Coding**: [DasarPuzzle.java](../src/main/java/org/lamz/puzzles/m01_dasar/DasarPuzzle.java) · **Test**: [DasarPuzzleTest.java](../src/test/java/org/lamz/puzzles/m01_dasar/DasarPuzzleTest.java)

## 1. Tujuan & Relevansi Spring Boot
Di backend, error paling konyol sering datang dari dasar Java: integer overflow pada kalkulasi nominal/ID, `NullPointerException` karena unboxing wrapper class, salah memahami *pass-by-value*, atau `switch` yang lupa `break`. Menguasai fondasi ini membuat kode bisnis di Service layer aman dan terbaca jelas.

---

## 2. Konsep Inti (Ringkasan PZN + Java 21)

### A. JDK, JRE, JVM
- **JVM (Java Virtual Machine)**: Menjalankan bytecode (`.class`).
- **JRE (Java Runtime Environment)**: JVM + standard library untuk menjalankan aplikasi.
- **JDK (Java Development Kit)**: JRE + compiler (`javac`), debugger, dan tools development.
- *Write Once, Run Anywhere*: `.java` → `javac` → `.class` (bytecode) → dieksekusi JVM di Linux/Windows/macOS (termasuk container Docker di server produksi).

### B. Tipe Data Primitif vs Non-Primitif (Wrapper)
| Primitif | Default | Ukuran | Wrapper Class |
| :--- | :--- | :--- | :--- |
| `byte`, `short`, `int`, `long` | `0` | 8 / 16 / 32 / 64 bit | `Byte`, `Short`, `Integer`, `Long` |
| `float`, `double` | `0.0` | 32 / 64 bit | `Float`, `Double` |
| `boolean` | `false` | 1 bit (logis) | `Boolean` |
| `char` | `'\u0000'` | 16 bit | `Character` |

**Aturan backend**:
- Untuk ID database di Entity/DTO, pakai `Long` (wrapper) jika sebelum disimpan bisa `null`.
- **JANGAN** pakai `double`/`float` untuk uang/saldo! Pakai `BigDecimal` (dibahas di Modul 03) karena floating-point IEEE-754 tidak presisi (`0.1 + 0.2 != 0.3`).
- Hati-hati **auto-unboxing** dari `Integer null` ke `int` → langsung `NullPointerException`!

### C. Type Inference (`var`), Array, dan `switch` Expression (Java 14–21)
```java
var jumlahOrder = 10; // compiler mengunci tipe int (tetap static typing!)

// Modern switch expression (tidak butuh break, wajib exhaustive)
String labelStatus = switch (statusCode) {
    case 200, 201 -> "OK";
    case 400 -> "Bad Request";
    case 404 -> "Not Found";
    case 500 -> {
        logError();
        yield "Server Error";
    }
    default -> "Unknown";
};
```
- `var` hanya untuk variabel lokal yang langsung diinisialisasi. Tidak boleh untuk parameter method atau field class.

### D. Stack vs Heap & Java Itu Selalu *Pass-by-Value*!
- Variabel **primitif** dan **referensi objek** disimpan di **Stack** (per thread).
- **Objek sebenarnya** (`new User()`) disimpan di **Heap** (dipakai bersama antar thread).
- Java **SELALU** mengirim *salinan nilai* ke method:
  - Untuk primitif → salinan angkanya.
  - Untuk objek → salinan *reference/alamatnya* (sehingga mutasi field objek terlihat di luar, tapi *reassign* parameter `user = new User()` tidak mengubah variabel pemanggil!).

### E. Method Overloading, Varargs, dan Recursion
- **Overloading**: Nama method sama, daftar parameter berbeda (return type saja tidak cukup!).
- **Varargs**: `int sum(int... numbers)` harus di parameter paling akhir.
- **Recursion**: Harus punya *base case* yang pasti tercapai; jika terlalu dalam akan melempar `StackOverflowError`.

---

## 3. Jebakan Umum (Production Gotchas)

1. **Integer Overflow diam-diam**: `Integer.MAX_VALUE + 1` tidak melempar error, melainkan berputar jadi `-2147483648`! Gunakan `Math.addExact(a, b)` atau tipe `long` jika berisiko besar.
2. **Integer Caching (`-128` sampai `127`)**: `Integer a = 127; Integer b = 127; a == b` bernilai `true`, tapi untuk `128` bernilai `false`! **Selalu** bandingkan wrapper class dengan `.equals()` atau `Objects.equals(a, b)`.
3. **Division truncation**: `5 / 2` hasilnya `2` (bukan `2.5`). Cast salah satu ke `double` jika butuh pecahan.
4. **Loop label & nested loop**: Hindari nested loop `O(n²)` pada data besar dari DB; di Modul 05 kita akan pakai `Map`/`Set` supaya jadi `O(n)`.

---

## 4. Puzzle Pemahaman (Tebak Output & Debug!)

### Puzzle 1.1 — Misteri `Integer ==`
```java
Integer a = 100;
Integer b = 100;
Integer c = 200;
Integer d = 200;
System.out.println((a == b) + ", " + (c == d) + ", " + c.equals(d));
```
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Output: `true, false, true`

JVM melakukan caching untuk `Integer.valueOf()` pada rentang `-128` sampai `127`. Jadi `a` dan `b` menunjuk objek yang sama, sedangkan `c` dan `d` adalah dua objek berbeda di Heap. Selalu pakai `.equals()` untuk objek wrapper!
</details>

### Puzzle 1.2 — Jebakan Pass-by-Value
```java
static void ubah(int x, StringBuilder sb, StringBuilder reassign) {
    x = 99;
    sb.append("!");
    reassign = new StringBuilder("BARU");
}
// Dipanggil dengan:
int num = 10;
StringBuilder s1 = new StringBuilder("Halo");
StringBuilder s2 = new StringBuilder("Lama");
ubah(num, s1, s2);
System.out.println(num + " | " + s1 + " | " + s2);
```
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Output: `10 | Halo! | Lama`

Java selalu *pass-by-value*: `x` hanya salinan primitif, `sb` salinan reference yang memodifikasi objek yang sama di Heap, dan `reassign = new ...` hanya mengarahkan ulang variabel lokal `reassign`, bukan `s2` milik caller.
</details>

### Puzzle 1.3 — Precedence & Short-Circuit
```java
int i = 0;
boolean res = false && (++i > 0);
boolean res2 = true || (++i > 0);
System.out.println(res + ", " + res2 + ", i=" + i);
```
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Output: `false, true, i=0`

Operator `&&` dan `||` bersifat *short-circuit*: jika sisi kiri sudah menentukan hasil (`false && ...` atau `true || ...`), sisi kanan **tidak pernah dieksekusi**. Ini penting saat menulis guard null-check seperti `if (user != null && user.isActive())`.
</details>

### Puzzle 1.4 — Tantangan Coding (TDD)
Buka [DasarPuzzle.java](../src/main/java/org/lamz/puzzles/m01_dasar/DasarPuzzle.java) dan selesaikan semua `TODO` sampai seluruh test hijau:
```powershell
.\gradlew.bat test --tests "org.lamz.puzzles.m01_dasar.DasarPuzzleTest"
```

---

## 5. Checklist Sebelum Lanjut
- [ ] Saya bisa menjelaskan bedanya Stack vs Heap dan kenapa Java itu *pass-by-value*.
- [ ] Saya tidak pernah membandingkan `Integer`/`Long`/`String` menggunakan `==`.
- [ ] Saya paham kapan `switch` expression dipakai dan bahaya integer overflow.
- [ ] Semua test di `DasarPuzzleTest` lulus 100%.

Lanjut ke **[02-java-oop.md](02-java-oop.md)** →
