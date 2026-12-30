# 04 — Java Generics & Hukum PECS

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥈 Junior Backend
- **Prasyarat:** Modul 01–03 (terutama OOP, Interface, `Optional`, `Function`)
- **Estimasi Waktu:** 3–4 jam
- **Puzzle Coding:** [GenericsPuzzle.java](../src/main/java/org/lamz/puzzles/m04_generics/GenericsPuzzle.java) · **Test:** [GenericsPuzzleTest.java](../src/test/java/org/lamz/puzzles/m04_generics/GenericsPuzzleTest.java)
- **Target Terukur:** Bisa membaca dan menulis class/method generik (`ApiResponse<T>`), memahami mengapa `List<Integer>` bukan turunan `List<Number>`, dan menerapkan **PECS** (`? extends` / `? super`).

---

## 🟢 Level 1 — Pemula (Kenapa Ada Generics?)

**Masalah:** Tanpa Generics, sebuah `Box` menyimpan `Object`. Kamu bisa tidak sengaja memasukkan `String` ke kotak berisi angka, dan error baru meledak saat aplikasi dijalankan (`ClassCastException`)!

**Solusi:** Beri "label tipe" `<T>` yang dicek oleh compiler:
```java
public class Box<T> {
    private final T value;
    public Box(T value) { this.value = value; }
    public T getValue() { return value; }
}

Box<String> nama = new Box<>("Andika"); // aman! compiler menjamin isinya String
String s = nama.getValue();             // tidak perlu casting (String) manual!
```
**Generic Method** (label `<T>` ditaruh sebelum return type):
```java
public static <T> T getFirst(List<T> list) {
    return list.getFirst();
}
```
Konvensi huruf: `T` (Type), `E` (Element), `K` (Key), `V` (Value), `R` (Return), `ID` (Identifier).

---

## 🟡 Level 2 — Menengah (Invariant, Wildcard & Hukum PECS)

### 2.1 Invariant (Hal yang Paling Sering Bikin Bingung!)
Walaupun `Integer` adalah turunan dari `Number`, **`List<Integer>` BUKAN turunan dari `List<Number>`!**
Alasannya: jika diperbolehkan, seseorang bisa menyelipkan `Double` ke dalam `List<Integer>` lewat referensi `List<Number>`.

### 2.2 Solusinya: Wildcard `? extends` dan `? super` (Hukum PECS!)
Ingat singkatan **PECS = Producer Extends, Consumer Super**:

| Peran Parameter | Sintaks | Bisa Baca? | Bisa Tambah (`add`)? | Contoh |
| :--- | :--- | :---: | :---: | :--- |
| **Producer** (sumber data yang kita **baca**) | `List<? extends Number>` | ✅ sebagai `Number` | ❌ (kecuali `null`) | `sumNumbers(List<? extends Number>)` |
| **Consumer** (wadah tujuan yang kita **tulis**) | `List<? super T>` | cuma sebagai `Object` | ✅ objek bertipe `T` | `copyAll(src, List<? super T> dest)` |
| **Unbounded** (tidak peduli tipe) | `List<?>` | cuma sebagai `Object` | ❌ | `int size(List<?> list)` |

```java
// Menerima List<Integer>, List<Double>, List<BigDecimal>, semuanya!
public static double sumNumbers(List<? extends Number> numbers) {
    double total = 0;
    for (Number n : numbers) {
        total += n.doubleValue();
    }
    return total;
}
```

### 2.3 Bounded Type Parameter (`<T extends ...>`)
Membatasi `T` agar punya kemampuan tertentu — contohnya `Comparable` supaya kita bisa membandingkan `a.compareTo(b) > 0`:
```java
public static <T extends Comparable<? super T>> Optional<T> findMax(List<T> items) { ... }
```

### 2.4 Relevansi ke Spring Boot
- `JpaRepository<User, Long>` → `T = User`, `ID = Long`.
- `ResponseEntity<ApiResponse<UserDto>>` → nested generic untuk kontrak REST API.
- `Optional<T>.map(Function<? super T, ? extends R>)` → persis memakai PECS!

---

## 🔴 Level 3 — Lanjutan & Expert (*Type Erasure*)

Saat kode dikompilasi ke bytecode `.class`, **Java menghapus informasi generic** (`List<String>` dan `List<Integer>` sama-sama berubah menjadi `List`!). Efeknya:
1. Tidak bisa menulis `new T()` atau `if (obj instanceof List<String>)`.
2. Tidak bisa membuat dua overload `void foo(List<String> a)` dan `void foo(List<Integer> a)` (signature bytecode identik!).
3. **Solusi di Spring & Jackson:** Itulah alasan Spring `RestClient` memakai **`new ParameterizedTypeReference<List<UserDto>>() {}`** (membuat subclass anonim agar metadata tipe generic tetap tersimpan di bytecode!).

---

## 🧩 Tantangan Puzzle Bertingkat

### A. Puzzle Teori
#### 🟢 Puzzle 4.1 — Mana yang Gagal Compile?
```java
List<Integer> ints = List.of(1, 2, 3);
List<? extends Number> nums = ints;
Number n = nums.get(0); // (A)
nums.add(4);            // (B)
nums.add(null);         // (C)
```
<details><summary>💡 Hint</summary><code>nums</code> bertipe <em>Producer</em> (<code>? extends</code>). Bolehkah kita menambahkan elemen baru?</details>
<details><summary>✅ Kunci & Pembahasan</summary>Baris <strong>(B)</strong> gagal compile! Karena compiler tidak tahu apakah list aslinya <code>List&lt;Integer&gt;</code> atau <code>List&lt;Double&gt;</code>.</details>

#### 🔴 Puzzle 4.2 — Type Erasure
`new ArrayList<String>().getClass() == new ArrayList<Integer>().getClass()` → `true` atau `false`?
<details><summary>✅ Kunci & Pembahasan</summary><code>true</code>! Karena <em>Type Erasure</em>, saat runtime keduanya sama-sama <code>java.util.ArrayList</code>.</details>

---

### B. Puzzle Coding (TDD di [GenericsPuzzle.java](../src/main/java/org/lamz/puzzles/m04_generics/GenericsPuzzle.java))

Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m04_generics.GenericsPuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟢 | `sumNumbers(List<? extends Number>)` | <details><summary>💡 Hint</summary>Loop <code>for (Number n : numbers)</code> lalu jumlahkan <code>n.doubleValue()</code>.</details> |
| 🟢 | `copyAll(List<? extends T>, List<? super T>)` | <details><summary>💡 Hint</summary>Satu loop: <code>destination.addAll(source);</code> atau <code>for (T item : source) destination.add(item);</code>.</details> |
| 🟡 | `ApiResult.map(Function)` | <details><summary>💡 Hint</summary>Jika <code>success</code> return <code>ApiResult.ok(mapper.apply(data))</code>; jika tidak return <code>ApiResult.fail(errorMessage)</code>.</details> |
| 🟡 | `findMax(List<T>)` | <details><summary>💡 Hint</summary>Jika <code>items.isEmpty()</code> return <code>Optional.empty()</code>. Simpan <code>T max = items.getFirst();</code> lalu bandingkan <code>item.compareTo(max) &gt; 0</code>.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa membaca dan menggunakan `ApiResult<T>`, `List<T>`, dan `Map<K, V>` tanpa raw type.
- **🥈 Silver:** Semua test di `GenericsPuzzleTest` **hijau** & hafal prinsip **PECS**.
- **🥇 Gold:** Bisa menjelaskan *Type Erasure* dan kenapa Jackson/Spring butuh `ParameterizedTypeReference`.

Lanjut ke **[05-java-collection.md](05-java-collection.md)** →
