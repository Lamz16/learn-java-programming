# 06 — Java Lambda & Functional Interface

> **Puzzle Coding**: [LambdaPuzzle.java](../src/main/java/org/lamz/puzzles/m06_lambda/LambdaPuzzle.java) · **Test**: [LambdaPuzzleTest.java](../src/test/java/org/lamz/puzzles/m06_lambda/LambdaPuzzleTest.java)

## 1. Tujuan & Relevansi Spring Boot
Lambda adalah pondasi gaya penulisan modern di Java & Spring Boot:
- Spring Security Filter Chain & `HttpSecurity` DSL memakai lambda (`http.authorizeHttpRequests(auth -> ...)`).
- Spring `TransactionTemplate.execute(status -> ...)` dan `RestClient`.
- Callback, validation rules yang bisa digabung-gabung (`Predicate.and().or().negate()`), serta strategi bisnis ringan tanpa membuat puluhan class kecil.

---

## 2. Konsep Inti

### A. Functional Interface (`@FunctionalInterface`)
Interface yang memiliki **tepat satu** abstract method (SAM — Single Abstract Method). Boleh punya banyak `default`/`static` method.

### B. 5 Functional Interface Bawaan (`java.util.function`) Wajib Hafal
| Interface | Input → Output | Method | Contoh Penggunaan Backend |
| :--- | :--- | :--- | :--- |
| `Predicate<T>` | `T -> boolean` | `test(t)` | Filter order aktif, rule validasi |
| `Function<T, R>` | `T -> R` | `apply(t)` | Mapper Entity → DTO |
| `Consumer<T>` | `T -> void` | `accept(t)` | Logging, kirim notifikasi |
| `Supplier<T>` | `() -> T` | `get()` | Lazy fallback (`orElseGet`), factory |
| `UnaryOperator<T>` / `BinaryOperator<T>` | `T -> T` / `(T, T) -> T` | `apply(...)` | Normalisasi string, reduksi total harga |

*(Ada juga varian 2 parameter seperti `BiFunction<T, U, R>`, `BiConsumer<T, U>`, `BiPredicate<T, U>`, dan varian primitif seperti `IntPredicate` untuk menghindari boxing).*

### C. Method Reference (4 Jenis)
1. Static method: `Integer::parseInt` ↔ `s -> Integer.parseInt(s)`
2. Instance method dari objek tertentu: `System.out::println` ↔ `x -> System.out.println(x)`
3. Instance method dari tipe parameter: `String::toUpperCase` ↔ `s -> s.toUpperCase()`
4. Constructor reference: `ArrayList::new` ↔ `() -> new ArrayList<>()`

### D. Komposisi Fungsi (Pipeline Tanpa Class Baru!)
```java
Predicate<String> tidakKosong = s -> s != null && !s.isBlank();
Predicate<String> minimalTiga = s -> s.length() >= 3;
Predicate<String> usernameValid = tidakKosong.and(minimalTiga);

Function<String, String> trim = String::strip;
Function<String, String> lower = String::toLowerCase;
Function<String, String> normalize = trim.andThen(lower); // trim dulu, baru lower
```
Bedakan `andThen` vs `compose`:
- `f.andThen(g)` = `g(f(x))` (`f` dulu, lalu `g`).
- `f.compose(g)` = `f(g(x))` (`g` dulu, lalu `f`).

### E. Variable Capture & *Effectively Final*
Lambda boleh membaca variabel lokal di luar scope-nya **asalkan variabel tersebut tidak pernah diubah** (*effectively final*). Alasannya terkait keamanan thread & lifetime Stack vs Heap (variabel lokal di Stack bisa sudah hilang saat lambda dijalankan di thread lain).

---

## 3. Jebakan Umum (Production Gotchas)

1. **Checked exception di dalam lambda**: `Function<T, R>` tidak punya `throws Exception`. Jangan bungkus `catch (Exception e) { return null; }`! Buat helper wrapper yang mengubah ke unchecked exception dengan *cause* asli, atau pakai method biasa yang lebih jelas.
2. **Side-effect tersembunyi di lambda**: Memodifikasi variabel/list di luar lambda (mis. via `AtomicInteger` atau array 1 elemen `int[] sum = {0}`) membuat kode sulit dibaca dan rentan bug jika dieksekusi paralel.
3. **Lambda terlalu panjang (> 5–8 baris)**: Ekstrak ke named method lalu panggil dengan method reference supaya stack trace dan pembacaan kode jauh lebih jernih!

---

## 4. Puzzle Pemahaman

### Puzzle 6.1 — `andThen` vs `compose`
```java
Function<Integer, Integer> tambah2 = x -> x + 2;
Function<Integer, Integer> kali3 = x -> x * 3;
System.out.println(tambah2.andThen(kali3).apply(5) + " | " + tambah2.compose(kali3).apply(5));
```
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Output: `21 | 17`

- `tambah2.andThen(kali3).apply(5)` = `(5 + 2) * 3 = 21`
- `tambah2.compose(kali3).apply(5)` = `(5 * 3) + 2 = 17`
</details>

### Puzzle 6.2 — `this` di Dalam Lambda vs Anonymous Inner Class
Jika kamu menulis `this` di dalam sebuah lambda vs di dalam anonymous inner class, merujuk ke apakah `this` tersebut?
<details>
<summary>Lihat Kunci & Pembahasan</summary>

- Di **Anonymous Inner Class**: `this` merujuk ke instance anonymous class itu sendiri.
- Di **Lambda**: `this` merujuk ke instance **enclosing class** (class tempat lambda itu ditulis), karena lambda bukan objek kelas baru dengan scope terpisah.
</details>

### Puzzle 6.3 — Tantangan Coding (TDD)
Buka [LambdaPuzzle.java](../src/main/java/org/lamz/puzzles/m06_lambda/LambdaPuzzle.java) untuk melatih komposisi `Predicate`, `Function`, `lazyLog` dengan `Supplier`, dan retry sederhana!
```powershell
.\gradlew.bat test --tests "org.lamz.puzzles.m06_lambda.LambdaPuzzleTest"
```

---

## 5. Checklist Sebelum Lanjut
- [ ] Saya hafal beda `Predicate`, `Function`, `Consumer`, `Supplier`, `UnaryOperator`.
- [ ] Saya bisa membaca & menulis 4 bentuk Method Reference.
- [ ] Saya paham kenapa variabel lokal di dalam lambda wajib *effectively final*.
- [ ] Semua test di `LambdaPuzzleTest` lulus 100%.

Lanjut ke **[07-java-stream.md](07-java-stream.md)** →
