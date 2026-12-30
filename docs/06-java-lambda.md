# 06 — Java Lambda & Functional Interface (Workshop Lengkap)

> **Catatan Cara Baca:** Di Modul 02 kamu sudah belajar membuat `interface` dan class yang `implements` interface itu. Di sini kita lihat **cara menulis perilaku itu dalam 1 baris** (Lambda), bagaimana cara kerjanya di balik layar, 5 interface bawaan JDK, method reference, dan cara menggabungkan beberapa fungsi seperti merangkai pipa!
>
> **Puzzle Coding:** [LambdaPuzzle.java](../src/main/java/org/lamz/puzzles/m06_lambda/LambdaPuzzle.java) · **Test:** [LambdaPuzzleTest.java](../src/test/java/org/lamz/puzzles/m06_lambda/LambdaPuzzleTest.java)

---

## 1. Evolusi dari Class Biasa → Anonymous Class → Lambda (Biar Tidak Bingung!)

Misal kita punya interface dengan **tepat 1 method abstrak** (*Functional Interface* / SAM — Single Abstract Method):
```java
@FunctionalInterface
public interface StringChecker {
    boolean check(String text);
}
```
Lihat 3 cara membuat objek `StringChecker`:
```java
// Cara 1: Class terpisah (panjang, butuh file/class baru)
class NotBlankChecker implements StringChecker {
    @Override
    public boolean check(String text) {
        return text != null && !text.isBlank();
    }
}
StringChecker c1 = new NotBlankChecker();

// Cara 2: Anonymous Inner Class (tanpa nama class, tapi masih verbose)
StringChecker c2 = new StringChecker() {
    @Override
    public boolean check(String text) {
        return text != null && !text.isBlank();
    }
};

// Cara 3: LAMBDA! (Java sudah tahu nama interface & method-nya — tulis parameter -> isi!)
StringChecker c3 = text -> text != null && !text.isBlank();

// Cara memanggil KETIGANYA sama persis:
System.out.println(c3.check("Halo")); // true
```

### Anatomi Sintaks Lambda
```java
// 0 parameter: wajib kurung kosong `()`
Supplier<String> s = () -> "default";

// 1 parameter: kurung boleh dihilangkan
Predicate<String> p = text -> text.length() >= 4;

// 2 parameter: wajib pakai kurung `(a, b)`
BiFunction<Integer, Integer, Integer> add = (a, b) -> a + b;

// Lebih dari 1 baris: wajib `{ ... }` dan `return` eksplisit!
Predicate<String> complex = text -> {
    if (text == null) return false;
    return text.strip().length() >= 4;
};
```

---

## 2. 5 Functional Interface Bawaan JDK (`java.util.function`)

Kamu hampir **tidak pernah** perlu membuat interface sendiri seperti `StringChecker`, karena JDK sudah menyediakannya:

| Interface | Menerima → Menghasilkan | Cara Memanggil | Contoh Nyata |
| :--- | :--- | :--- | :--- |
| **`Predicate<T>`** | `T` → `boolean` | `p.test(x)` | `s -> !s.isBlank()` (aturan filter/validasi) |
| **`Function<T, R>`** | `T` → `R` | `f.apply(x)` | `user -> user.getEmail()` (mapper data) |
| **`Consumer<T>`** | `T` → `void` (tidak return) | `c.accept(x)` | `msg -> System.out.println(msg)` (cetak/kirim) |
| **`Supplier<T>`** | *(tidak ada)* → `T` | `s.get()` | `() -> fetchFromDb()` (lazy fallback / retry) |
| **`UnaryOperator<T>`** | `T` → `T` (tipe sama) | `u.apply(x)` | `s -> s.strip()` (normalisasi teks) |

---

## 3. Method Reference (`::`) — Singkatan dari Lambda 1 Baris

Kalau lambda kamu **tidak melakukan apa pun selain memanggil 1 method yang sudah ada**, persingkat dengan `::`:

| Bentuk Lambda | Method Reference | Jenis |
| :--- | :--- | :--- |
| `s -> Integer.parseInt(s)` | `Integer::parseInt` | Static method |
| `s -> s.strip()` | `String::strip` | Instance method milik parameter |
| `x -> System.out.println(x)` | `System.out::println` | Instance method milik objek tertentu |
| `() -> new ArrayList<>()` | `ArrayList::new` | Constructor |

---

## 4. Cara Menggabungkan Lambda (Chaining / Pipeline)

### 4.1 Menggabungkan `Predicate` dengan `.and()` / `.or()` / `.negate()`
```java
Predicate<String> notNull = s -> s != null;
Predicate<String> min4 = s -> s.length() >= 4;
Predicate<String> valid = notNull.and(min4); // dievaluasi berurutan (short-circuit!)

System.out.println(valid.test(null));   // false (min4 TIDAK dijalankan!)
System.out.println(valid.test("hi"));   // false
System.out.println(valid.test("java")); // true
```
Jika kamu punya `List<Predicate<T>> predicates`, gabungkan satu per satu mulai dari *identity* `t -> true`:
```java
Predicate<T> combined = t -> true;
for (Predicate<T> p : predicates) {
    combined = combined.and(p);
}
```

### 4.2 Menggabungkan `Function` dengan `.andThen()` vs `.compose()`
```java
Function<String, String> trim = String::strip;
Function<String, String> lower = String::toLowerCase;

Function<String, String> pipeline = trim.andThen(lower); // trim DULU, lalu lower!
System.out.println(pipeline.apply("  JAVA  ")); // "java"

// Jika punya List<Function<T, T>> steps:
Function<T, T> result = Function.identity(); // fungsi yang tidak mengubah apa-apa: x -> x
for (Function<T, T> step : steps) {
    result = result.andThen(step);
}
```
Bedakan:
- `plus2.andThen(times3).apply(5)` = `(5 + 2) * 3 = 21` (**kiri dulu!**)
- `plus2.compose(times3).apply(5)` = `(5 * 3) + 2 = 17` (**kanan dulu!**)

---

## 5. Aturan *Effectively Final* (Kenapa Variabel Luar Tidak Boleh Diubah?)

```java
int tax = 10;
Function<Integer, Integer> addTax = price -> price + tax; // ✅ boleh dibaca
// tax = 20; // ❌ ERROR COMPILE! Variabel luar yang dipakai lambda tidak boleh berubah nilainya!
```
Alasannya: lambda bisa saja dieksekusi belakangan (bahkan di thread berbeda!). Java menyalin nilai `tax` ke dalam lambda, sehingga melarang perubahan agar tidak membingungkan.

---

## 6. Puzzle Coding: [LambdaPuzzle.java](../src/main/java/org/lamz/puzzles/m06_lambda/LambdaPuzzle.java)
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m06_lambda.LambdaPuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟢 | `allOf(List<Predicate<T>>)` | <details><summary>💡 Hint</summary>Lihat loop <code>combined = combined.and(p)</code> di Bagian 4.1!</details> |
| 🟢 | `composePipeline(List<Function<T, T>>)` | <details><summary>💡 Hint</summary>Lihat loop <code>result = result.andThen(step)</code> di Bagian 4.2!</details> |
| 🟡 | `retry(int maxAttempts, Supplier<T>)` | <details><summary>💡 Hint</summary>Validasi <code>maxAttempts &gt;= 1</code>. Simpan <code>RuntimeException last = null;</code>. Loop <code>for (int i = 0; i &lt; maxAttempts; i++)</code>: <code>try { return action.get(); } catch (RuntimeException e) { last = e; }</code>. Setelah loop, <code>throw last;</code>.</details> |

---

## 7. Catatan Senior: Spring Boot & Jebakan
- Spring Security 6+ DSL (`http.authorizeHttpRequests(auth -> ...)`), `TransactionTemplate.execute(status -> ...)`, dan `RestClient` memakai lambda di mana-mana.
- **Jangan** menelan checked exception di dalam lambda (`catch (Exception e) { return null; }`).
- **Jangan** menulis lambda lebih dari 5–8 baris — ekstrak menjadi method bernama lalu panggil dengan `this::namaMethod` agar stack trace mudah dibaca!

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa mengubah anonymous class 1-method menjadi lambda dan membaca `::`.
- **🥈 Silver:** Semua test `LambdaPuzzleTest` **hijau** + hafal 5 interface `java.util.function`.
- **🥇 Gold:** Paham *effectively final*, beda `andThen` vs `compose`, `this` di lambda, dan bisa membaca Spring Security lambda DSL.

Lanjut ke **[07-java-stream.md](07-java-stream.md)** →
