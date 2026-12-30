# 06 — Java Lambda & Functional Interface

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥈 Junior Backend
- **Prasyarat:** Modul 02 (Interface) & Modul 04 (Generics)
- **Estimasi Waktu:** 2–3 jam
- **Puzzle Coding:** [LambdaPuzzle.java](../src/main/java/org/lamz/puzzles/m06_lambda/LambdaPuzzle.java) · **Test:** [LambdaPuzzleTest.java](../src/test/java/org/lamz/puzzles/m06_lambda/LambdaPuzzleTest.java)
- **Target Terukur:** Menguasai 5 functional interface bawaan JDK, 4 bentuk method reference, komposisi fungsi (`and`, `andThen`, `compose`), serta menghindari bug *checked exception* & *side-effect* di lambda produksi.

---

## 🟢 Level 1 — Pemula (Analogi Resep Mini)

Lambda adalah **potongan logika ringkas** yang bisa dikirim sebagai parameter ke method lain:
```java
// Dulu (verbose anonymous class):
Predicate<Integer> isAdultOld = new Predicate<>() {
    @Override public boolean test(Integer age) { return age >= 18; }
};
// Sekarang (lambda):
Predicate<Integer> isAdult = age -> age >= 18;
```

### 5 Functional Interface Wajib Hafal (`java.util.function`)
| Interface | Input → Output | Method | Pemakaian Nyata |
| :--- | :--- | :--- | :--- |
| **`Predicate<T>`** | `T -> boolean` | `test(t)` | Rule validasi, filter order |
| **`Function<T, R>`** | `T -> R` | `apply(t)` | Mapper Entity → DTO |
| **`Consumer<T>`** | `T -> void` | `accept(t)` | Audit log, publish event |
| **`Supplier<T>`** | `() -> T` | `get()` | Lazy fallback (`orElseGet`), factory |
| **`UnaryOperator<T>`** | `T -> T` | `apply(t)` | Normalisasi teks, chaining transformasi |

### 4 Bentuk Method Reference
- Static: `Integer::parseInt`
- Instance dari parameter: `String::strip`
- Instance dari objek tertentu: `this::toResponseDto`
- Constructor: `ArrayList::new`

---

## 🟡 Level 2 — Menengah (Komposisi & Spring Boot DSL)

```java
Predicate<String> nonBlank = s -> s != null && !s.isBlank();
Predicate<String> min4 = s -> s.length() >= 4;
Predicate<String> usernameValid = nonBlank.and(min4);

Function<String, String> normalize = ((Function<String, String>) String::strip)
    .andThen(s -> s.toLowerCase(Locale.ROOT));
```
Di Spring Boot, lambda ada di mana-mana:
- **Spring Security 6+ DSL:** `http.authorizeHttpRequests(auth -> auth.requestMatchers("/api/public/**").permitAll().anyRequest().authenticated())`
- **`TransactionTemplate`:** `txTemplate.execute(status -> walletRepo.transfer(...))`
- **Spring `RestClient`:** `.onStatus(HttpStatusCode::isError, (req, res) -> ...)`

---

## 🔴 Level 3 — Lanjutan & Expert (Jebakan Produksi & PR Review)

### Senior PR Code Review: Checked Exception & Side-Effect
```java
// ❌ PR Junior — menelan checked exception jadi null & memutasi variabel luar!
List<String> parsed = new ArrayList<>();
rawJsons.forEach(json -> {
    try {
        parsed.add(mapper.readValue(json, OrderDto.class).id());
    } catch (Exception e) {
        // diam-diam ditelan! Data hilang tanpa jejak!
    }
});

// ✅ Versi Di-approve Senior — ekstrak ke method jelas & gagal cepat / tangani eksplisit
List<String> parsed = rawJsons.stream()
    .map(this::parseOrderIdOrThrow)
    .toList();
```
**Jebakan Klasik Lain:**
1. **`andThen` vs `compose`:** `f.andThen(g)` = `g(f(x))` (`f` dulu); `f.compose(g)` = `f(g(x))` (`g` dulu).
2. ***Effectively Final*:** Variabel lokal luar tidak boleh dimutasi di dalam lambda. (Hati-hati trik `int[] sum = {0}` atau `AtomicInteger` di dalam `stream().forEach` — ini merusak keterbacaan & bahaya di parallel stream!).
3. **`this` di Lambda:** Merujuk ke class luar (*enclosing class*), bukan objek lambda.
4. **Stack Trace Lambda:** Lambda 20 baris menghasilkan stack trace jelek (`lambda$process$3`). Ekstrak ke named method lalu panggil dengan `this::methodName`!

---

## 🧩 Tantangan Puzzle Bertingkat

### A. Puzzle Teori
#### 🟡 Puzzle 6.1 — `andThen` vs `compose`
`Function<Integer, Integer> plus2 = x -> x + 2, times3 = x -> x * 3;` → `plus2.andThen(times3).apply(5)` vs `plus2.compose(times3).apply(5)`?
<details><summary>✅ Kunci & Pembahasan</summary><code>21</code> (<code>(5+2)*3</code>) vs <code>17</code> (<code>(5*3)+2</code>).</details>

---

### B. Puzzle Coding (TDD di [LambdaPuzzle.java](../src/main/java/org/lamz/puzzles/m06_lambda/LambdaPuzzle.java))
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m06_lambda.LambdaPuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟢 | `allOf(List<Predicate<T>>)` | <details><summary>💡 Hint</summary>Mulai dari <code>t -&gt; true</code>, gabungkan dengan <code>result = result.and(p)</code>.</details> |
| 🟢 | `composePipeline(List<Function<T, T>>)` | <details><summary>💡 Hint</summary>Mulai dari <code>Function.identity()</code>, rangkai dengan <code>result = result.andThen(step)</code>.</details> |
| 🟡 | `retry(int, Supplier<T>)` | <details><summary>💡 Hint</summary>Validasi <code>maxAttempts &gt;= 1</code>, loop <code>try { return action.get(); } catch (RuntimeException e) { last = e; }</code>, lempar <code>last</code> di akhir.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa menulis lambda & memakai 5 functional interface dasar.
- **🥈 Silver:** Semua test di `LambdaPuzzleTest` **hijau** + paham method reference.
- **🥇 Gold:** Bisa membaca Spring Security lambda DSL tanpa bingung, paham *effectively final*, dan selalu mengekstrak lambda panjang ke named method.

Lanjut ke **[07-java-stream.md](07-java-stream.md)** →
