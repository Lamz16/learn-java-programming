# 06 — Java Lambda & Functional Interface

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥈 Junior Backend
- **Prasyarat:** Modul 02 (Interface) & Modul 04 (Generics)
- **Estimasi Waktu:** 2–3 jam
- **Puzzle Coding:** [LambdaPuzzle.java](../src/main/java/org/lamz/puzzles/m06_lambda/LambdaPuzzle.java) · **Test:** [LambdaPuzzleTest.java](../src/test/java/org/lamz/puzzles/m06_lambda/LambdaPuzzleTest.java)
- **Target Terukur:** Memahami cara membaca/menulis ekspresi lambda, 5 functional interface bawaan JDK, method reference, dan menggabungkan fungsi dengan `.and()` / `.andThen()`.

---

## 🟢 Level 1 — Pemula (Analogi Resep Mini yang Bisa Dikirim sebagai Parameter)

**Masalah:** Dulu di Java, untuk mengirim 1 baris logika ke method lain (misalnya "cek apakah umur ≥ 18"), kita harus menulis *anonymous class* panjang seperti ini:
```java
Predicate<Integer> dewasaLama = new Predicate<Integer>() {
    @Override
    public boolean test(Integer age) {
        return age >= 18;
    }
};
```
**Solusi (Lambda):** Cukup tulis **input `->` logika**:
```java
Predicate<Integer> dewasa = age -> age >= 18;
System.out.println(dewasa.test(20)); // Output: true
```

### 5 Functional Interface Wajib Hafal (`java.util.function`)
| Interface | Input → Output | Method | Analogi / Contoh |
| :--- | :--- | :--- | :--- |
| **`Predicate<T>`** | `T -> boolean` | `test(t)` | Penjaga pintu (ya/tidak): `s -> !s.isBlank()` |
| **`Function<T, R>`** | `T -> R` | `apply(t)` | Mesin pengubah: `User -> UserDto` |
| **`Consumer<T>`** | `T -> void` | `accept(t)` | Pencetak/pengirim: `msg -> log.info(msg)` |
| **`Supplier<T>`** | `() -> T` | `get()` | Pabrik pembuat: `() -> "default"` |
| **`UnaryOperator<T>`** | `T -> T` | `apply(t)` | Pengubah tipe sama: `s -> s.strip()` |

### Method Reference (Singkatan Elegan dari Lambda)
Jika lambda hanya meneruskan parameter ke 1 method yang sudah ada:
- `s -> Integer.parseInt(s)` ↔ **`Integer::parseInt`** (static method)
- `s -> s.toLowerCase()` ↔ **`String::toLowerCase`** (method milik objek parameter)
- `x -> System.out.println(x)` ↔ **`System.out::println`** (method milik objek tertentu)
- `() -> new ArrayList<>()` ↔ **`ArrayList::new`** (constructor)

---

## 🟡 Level 2 — Menengah (Komposisi & Spring Boot)

### Menggabungkan Aturan Tanpa Membuat `if` Panjang
```java
// 1. Menggabungkan Predicate dengan AND
Predicate<String> tidakKosong = s -> s != null && !s.isBlank();
Predicate<String> min4 = s -> s.length() >= 4;
Predicate<String> valid = tidakKosong.and(min4);
System.out.println(valid.test("java")); // true

// 2. Menggabungkan Function berurutan dengan andThen
Function<String, String> bersihkan = String::strip;
Function<String, String> kecilkan = String::toLowerCase;
Function<String, String> pipeline = bersihkan.andThen(kecilkan); // bersihkan dulu, baru kecilkan!
System.out.println(pipeline.apply("  Halo  ")); // "halo"
```
**Spring Boot:** `HttpSecurity` DSL (`http.csrf(csrf -> ...)`), `TransactionTemplate.execute(status -> ...)`, dan `RestClient` semuanya memakai lambda!

---

## 🔴 Level 3 — Lanjutan & Expert (Jebakan Produksi)

1. ***Effectively Final*:** Variabel lokal dari luar lambda tidak boleh diubah nilainya di dalam atau di luar lambda (demi keamanan memori antar Stack & Heap saat lambda dijalankan di thread lain).
2. **`andThen` vs `compose`:** `f.andThen(g)` = `g(f(x))` (`f` dulu); `f.compose(g)` = `f(g(x))` (`g` dulu).
3. **`this` di Lambda vs Anonymous Class:** Di dalam lambda, `this` menunjuk ke **class luar** tempat lambda ditulis (bukan objek lambda!).
4. **Checked Exception di Lambda:** `Function<T, R>` tidak mengizinkan `throws IOException`. Jangan menelan exception (`return null`) — ekstrak ke method terpisah atau bungkus ke unchecked exception dengan *cause* asli.
5. **Terlalu Panjang:** Lambda lebih dari 5–8 baris wajib diekstrak ke method bernama supaya stack trace & pembacaan kode tetap bersih.

---

## 🧩 Tantangan Puzzle Bertingkat

### A. Puzzle Teori
#### 🟡 Puzzle 6.1 — `andThen` vs `compose`
```java
Function<Integer, Integer> plus2 = x -> x + 2;
Function<Integer, Integer> times3 = x -> x * 3;
System.out.println(plus2.andThen(times3).apply(5) + " | " + plus2.compose(times3).apply(5));
```
<details><summary>💡 Hint</summary><code>andThen</code> menjalankan fungsi kiri dulu; <code>compose</code> menjalankan fungsi kanan dulu.</details>
<details><summary>✅ Kunci & Pembahasan</summary>Output: <code>21 | 17</code> → <code>(5 + 2) * 3 = 21</code> dan <code>(5 * 3) + 2 = 17</code>.</details>

---

### B. Puzzle Coding (TDD di [LambdaPuzzle.java](../src/main/java/org/lamz/puzzles/m06_lambda/LambdaPuzzle.java))

Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m06_lambda.LambdaPuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟢 | `allOf(List<Predicate<T>>)` | <details><summary>💡 Hint</summary>Mulai dari <code>Predicate&lt;T&gt; result = t -&gt; true;</code>, lalu loop <code>result = result.and(p);</code> (atau pakai <code>stream().reduce(...)</code>).</details> |
| 🟢 | `composePipeline(List<Function<T, T>>)` | <details><summary>💡 Hint</summary>Mulai dari <code>Function.identity()</code>, lalu loop <code>result = result.andThen(step);</code>.</details> |
| 🟡 | `retry(int maxAttempts, Supplier<T>)` | <details><summary>💡 Hint</summary>Loop <code>for (int i = 0; i &lt; maxAttempts; i++)</code> dengan <code>try { return action.get(); } catch (RuntimeException e) { lastError = e; }</code>. Setelah loop selesai, <code>throw lastError;</code>.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa menulis lambda sederhana & paham beda `Predicate`, `Function`, `Consumer`, dan `Supplier`.
- **🥈 Silver:** Semua test di `LambdaPuzzleTest` **hijau** & bisa memakai Method Reference (`Class::method`).
- **🥇 Gold:** Memahami *effectively final*, beda `andThen` vs `compose`, serta bahaya side-effect & checked exception di lambda.

Lanjut ke **[07-java-stream.md](07-java-stream.md)** →
