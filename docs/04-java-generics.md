# 04 — Java Generics (Workshop Lengkap: Dari `Object` ke PECS & Type Erasure)

> **Catatan Cara Baca:** Generics sering dianggap "sulit" karena orang langsung disuguhi `? extends` dan `? super` tanpa paham masalah awalnya. Di sini kita mulai dari **membuat kotak tanpa Generics**, melihat error-nya meledak, lalu membangun Generic Class, Generic Method, Wildcard PECS, hingga memahami kenapa Jackson/Spring butuh `ParameterizedTypeReference`.
>
> **Puzzle Coding:** [GenericsPuzzle.java](../src/main/java/org/lamz/puzzles/m04_generics/GenericsPuzzle.java) · **Test:** [GenericsPuzzleTest.java](../src/test/java/org/lamz/puzzles/m04_generics/GenericsPuzzleTest.java)

---

## 1. Masalah Sebelum Generics (Kenapa Kita Membutuhkannya?)

Bayangkan kamu membuat class pembungkus data memakai `Object` (karena semua class adalah turunan `Object`):
```java
public class RawBox {
    private final Object value;
    public RawBox(Object value) { this.value = value; }
    public Object getValue() { return value; }
}

RawBox kotak = new RawBox("Andika");
// Saat mengambil, WAJIB cast manual — dan compiler TIDAK BISA mengecek kebenarannya!
Integer angka = (Integer) kotak.getValue(); // Compile SUKSES, tapi CRASH ClassCastException saat jalan!
```

## 2. Cara Membuat Generic Class `<T>` (Parameter Tipe!)

Kita ganti `Object` menjadi **placeholder tipe bernama `T`** (huruf bebas, konvensinya: `T` = Type, `E` = Element, `K` = Key, `V` = Value, `R` = Return):
```java
public class Box<T> {
    private final T value;

    public Box(T value) {
        this.value = value;
    }

    public T getValue() {
        return value;
    }
}

// Saat dipakai, kamu isi placeholder T dengan tipe nyata:
Box<String> kotakNama = new Box<>("Andika");
String nama = kotakNama.getValue();   // TIDAK perlu cast (String)!
// Integer x = kotakNama.getValue();  // LANGSUNG error di IntelliJ (sebelum aplikasi jalan!)

Box<Integer> kotakUmur = new Box<>(25);
Integer umur = kotakUmur.getValue();  // tipe otomatis Integer!
```
**Penting:** Generics hanya menerima **tipe objek (reference)**, tidak bisa primitif (`Box<int>` ❌ → pakai `Box<Integer>` ✅).

## 3. Cara Membuat Generic Method (Menaruh `<T>` Sebelum Return Type)

Class biasa (tidak generik) pun boleh punya 1 method generik. Letakkan `<T>` **tepat sebelum return type**:
```java
public class Helper {
    // <T> = deklarasi bahwa method ini memakai placeholder T
    public static <T> T pickFirst(List<T> list) {
        return list.get(0);
    }
}

String s = Helper.pickFirst(List.of("a", "b")); // Java menebak T = String otomatis!
Integer n = Helper.pickFirst(List.of(1, 2));    // Java menebak T = Integer otomatis!
```

### Contoh Nyata Backend: `ApiResult<T>` dengan Method `map()`
Bayangkan API kamu mengembalikan `ApiResult<String>` berisi `"42"`, lalu ingin diubah menjadi `ApiResult<Integer>` berisi `42` (tanpa mengubah status `success`/`errorMessage`):
```java
public <R> ApiResult<R> map(Function<? super T, ? extends R> mapper) {
    if (this.success) {
        return ApiResult.ok(mapper.apply(this.data)); // ubah T -> R!
    }
    return ApiResult.fail(this.errorMessage); // teruskan pesan error sebagai ApiResult<R>
}
```
*(Jangan takut melihat `Function<? super T, ? extends R>` — anggap saja "fungsi yang menerima `T` dan mengembalikan `R`", persis sama dengan `Function<T, R>`, hanya lebih fleksibel!)*

---

## 4. Invariant — Kenapa `List<Integer>` BUKAN Turunan `List<Number>`?

Banyak pemula kaget ketika menulis ini:
```java
static double sumWrong(List<Number> numbers) {
    double total = 0;
    for (Number n : numbers) total += n.doubleValue();
    return total;
}

List<Integer> ints = List.of(1, 2, 3);
sumWrong(ints); // ❌ ERROR COMPILE: List<Integer> cannot be converted to List<Number>!
```
**Alasannya masuk akal!** Seandainya compiler mengizinkan `List<Number> alias = ints;`, seseorang bisa menulis `alias.add(3.14);` (memasukkan `Double` ke dalam `List<Integer>` asli!). Untuk melindungi kita, Generics di Java dibuat **Invariant** (`List<A>` dan `List<B>` tidak ada hubungan induk-anak meski `A` turunan `B`).

---

## 5. Cara Memecahkannya: Wildcard `? extends` & `? super` (Hukum PECS)

### 5.1 Covariant: `List<? extends Number>` (*Producer* — Hanya Baca!)
Artinya: *"terima `List` berisi **apa saja** asalkan tipenya `Number` atau **turunannya** (`Integer`, `Double`, `BigDecimal`)"*.
```java
public static double sumNumbers(List<? extends Number> numbers) {
    double total = 0;
    for (Number n : numbers) {     // ✅ AMAN dibaca sebagai Number!
        total += n.doubleValue();
    }
    // numbers.add(10);            // ❌ DILARANG compiler! Bisa jadi aslinya List<Double>
    return total;
}

sumNumbers(List.of(1, 2, 3));                        // ✅ List<Integer>
sumNumbers(List.of(new BigDecimal("1.5")));          // ✅ List<BigDecimal>
```

### 5.2 Contravariant: `List<? super T>` (*Consumer* — Hanya Tulis!)
Artinya: *"terima `List` berisi `T` atau **induknya** (mis. jika `T = Integer`, boleh `List<Integer>`, `List<Number>`, atau `List<Object>`)"*.
```java
// Salin data dari `source` (dibaca -> extends) ke `destination` (ditulis -> super)!
public static <T> void copyAll(List<? extends T> source, List<? super T> destination) {
    for (T item : source) {
        destination.add(item); // ✅ AMAN karena destination pasti bisa menampung T!
    }
}

List<Integer> ints = List.of(10, 20);
List<Number> nums = new ArrayList<>();
copyAll(ints, nums); // ✅ T = Integer; ints cocok `? extends Integer`, nums cocok `? super Integer`!
```
**Hafalan Emas — PECS:**
- **P**roducer → **`extends`** (sumber yang kita *baca*)
- **C**onsumer → **`super`** (tujuan yang kita *tulis*)

---

## 6. Bounded Type Parameter (`<T extends Comparable<...>>`)

Bagaimana kalau kita mau mencari elemen terbesar (`findMax`) dari `List<T>`? Tanpa batas, compiler tidak tahu apakah `T` bisa dibandingkan dengan `>` atau `compareTo`. Kita tambahkan **syarat (`extends`)** pada `T`:
```java
public static <T extends Comparable<? super T>> Optional<T> findMax(List<T> items) {
    if (items.isEmpty()) {
        return Optional.empty();
    }
    T max = items.get(0);
    for (int i = 1; i < items.size(); i++) {
        T current = items.get(i);
        if (current.compareTo(max) > 0) { // AMAN karena T dijamin implements Comparable!
            max = current;
        }
    }
    return Optional.of(max);
}
```
*(Perhatikan: walaupun `Comparable` adalah interface, di dalam `<T extends ...>` Java tetap memakai kata kunci **`extends`**, bukan `implements`!)*

---

## 7. Mekanisme Runtime: *Type Erasure* (Kenapa Ada `ParameterizedTypeReference`?)

Setelah compiler memastikan tipe datamu aman, Java **menghapus** `<String>` / `<Integer>` dari bytecode `.class`:
- `List<String>` → menjadi `List`
- `List<Integer>` → menjadi `List`

Itulah sebabnya:
1. `new ArrayList<String>().getClass() == new ArrayList<Integer>().getClass()` bernilai **`true`**.
2. Tidak boleh menulis `new T()`, `new T[10]`, atau `if (obj instanceof List<String>)`.
3. Tidak boleh membuat 2 overload `void f(List<String> a)` dan `void f(List<Integer> a)` (bentrok setelah erasure!).

---

## 8. Warm-Up & Puzzle `GenericsPuzzle.java`

### Puzzle Coding: [GenericsPuzzle.java](../src/main/java/org/lamz/puzzles/m04_generics/GenericsPuzzle.java)
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m04_generics.GenericsPuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟢 | `sumNumbers(List<? extends Number>)` | <details><summary>💡 Hint</summary>Lihat contoh lengkap di Bagian 5.1!</details> |
| 🟢 | `copyAll(List<? extends T>, List<? super T>)` | <details><summary>💡 Hint</summary>Lihat contoh lengkap di Bagian 5.2 (atau cukup <code>destination.addAll(source);</code>).</details> |
| 🟡 | `ApiResult.map(Function)` | <details><summary>💡 Hint</summary>Lihat contoh lengkap di Bagian 3!</details> |
| 🟡 | `findMax(List<T>)` | <details><summary>💡 Hint</summary>Lihat contoh lengkap di Bagian 6!</details> |

---

## 9. Catatan Senior: Spring Boot & Jackson

- `JpaRepository<User, Long>`, `ResponseEntity<ApiResponse<Page<UserDto>>>` adalah penggunaan harian Generics.
- **War Story `LinkedHashMap cannot be cast to UserDto`:** Memanggil `restClient.get()...body(List.class)` menghilangkan tipe generic karena *Type Erasure* sehingga Jackson mengembalikan `List<LinkedHashMap>`! Selalu pakai **`new ParameterizedTypeReference<List<UserDto>>() {}`** (Spring) atau **`new TypeReference<>() {}`** (Jackson).
- Tolak *raw type* (`List list = new ArrayList()`) di PR review!

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa membuat `Box<T>` dan method `<T> T pickFirst(List<T>)` tanpa raw type.
- **🥈 Silver:** Semua test `GenericsPuzzleTest` **hijau** & bisa menjelaskan alasan `List<Integer>` bukan subtype `List<Number>`.
- **🥇 Gold:** Menguasai PECS, *bounded type*, *Type Erasure*, dan solusi `ParameterizedTypeReference` di Spring/Jackson.

Lanjut ke **[05-java-collection.md](05-java-collection.md)** →
