# 12 — Java Unit Test (JUnit & Konsep Mockito)

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** ⚙️ Engineering Readiness
- **Prasyarat:** Modul 01–03
- **Estimasi Waktu:** 3 jam
- **Puzzle Coding (Bug Hunt!):** [OrderPriceCalculator.java](../src/main/java/org/lamz/puzzles/m12_unittest/OrderPriceCalculator.java) · **Test:** [OrderPriceCalculatorTest.java](../src/test/java/org/lamz/puzzles/m12_unittest/OrderPriceCalculatorTest.java)
- **Target Terukur:** Bisa menulis unit test rapi berpola AAA (`Arrange–Act–Assert`), memakai `@ParameterizedTest` & `assertThrows`, serta memahami peran Mock/Stub/Fake.

---

## 🟢 Level 1 — Pemula (Kenapa Unit Test Bikin Kamu Berani Ubah Kode Senior?)

Tanpa unit test, setiap kali memperbaiki 1 bug kamu takut merusak 5 fitur lain. **Unit test** adalah robot pengecek otomatis yang memverifikasi logika bisnismu dalam hitungan milidetik!

### Pola Emas AAA (Arrange – Act – Assert)
```java
@Test
@DisplayName("Guest membayar harga penuh tanpa diskon")
void shouldChargeFullPriceForGuest() {
    // 1. Arrange (siapkan bahan)
    var calculator = new OrderPriceCalculator();

    // 2. Act (jalankan method yang diuji)
    BigDecimal total = calculator.calculateTotal(new BigDecimal("50000"), false, null);

    // 3. Assert (pastikan hasilnya sesuai harapan!)
    assertEquals(0, new BigDecimal("50000.00").compareTo(total));
}
```

### Fitur JUnit Jupiter Wajib Tahu
- `@Test`, `@DisplayName("...")` → nama test jelas terbaca seperti dokumentasi.
- `assertThrows(IllegalArgumentException.class, () -> ...)` → membuktikan error benar-benar dilempar!
- `@ParameterizedTest` + `@ValueSource(strings = {"HEMAT20K", "hemat20k", " HeMaT20k "})` → menguji banyak input sekaligus tanpa copy-paste method!
- `@BeforeEach` / `@AfterEach` → setup & cleanup tiap test agar saling terisolasi.

---

## 🟡 Level 2 — Menengah (Test Doubles / Mockito & Piramida Testing)

Saat menguji `OrderService` yang bergantung pada `OrderRepository` (DB) dan `EmailClient` (SMTP), kita **tidak** memanggil DB/email asli di Unit Test:
- **Stub:** mengembalikan data palsu (`when(repo.findById(1L)).thenReturn(Optional.of(order))`).
- **Mock:** stub + cek apakah method dipanggil (`verify(emailClient, times(1)).send(...)`).
- **Fake:** versi ringan in-memory (mis. `HashMap` repository) — sangat cepat & tidak rapuh!

```mermaid
flowchart TD
    E2E["E2E Test (Sedikit, Lambat)"]
    INT["Integration Test (Sedang)<br/>@DataJpaTest + Testcontainers PostgreSQL, @WebMvcTest"]
    UNIT["Unit Test (Banyak, Super Cepat &lt; 10ms)<br/>Logic murni tanpa menyalakan Spring Context!"]
    UNIT --> INT --> E2E
```

---

## 🔴 Level 3 — Lanjutan & Expert (Anti-Pattern Unit Test)

1. **Test *False Positive* (`try/catch` tanpa `assertThrows`):** Jika suatu hari bug membuat exception **tidak dilempar**, blok `catch` terlewati dan test tetap hijau! Selalu pakai **`assertThrows`**.
2. **`assertEquals` pada `BigDecimal`:** `100.0` vs `100.00` akan **FAIL** karena beda `scale`! Gunakan `compareTo(...) == 0`.
3. **Flaky Test:** Hindari `Thread.sleep()` dan `Instant.now()` (gunakan `Clock` injection!).
4. **Over-mocking:** Jangan mem-mock detail internal baris demi baris — uji **perilaku bisnis** (input → output/efek), agar test tidak gampang patah saat refactor!

---

## 🧩 Tantangan Puzzle Bertingkat

### Bug Hunt di [OrderPriceCalculator.java](../src/main/java/org/lamz/puzzles/m12_unittest/OrderPriceCalculator.java)!
Kali ini file test **[OrderPriceCalculatorTest.java](../src/test/java/org/lamz/puzzles/m12_unittest/OrderPriceCalculatorTest.java)** sudah ada, tetapi `OrderPriceCalculator` mengandung **3 bug tersembunyi**!

Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m12_unittest.OrderPriceCalculatorTest"`

<details>
<summary>💡 Hint Bug 1–3</summary>
1. Cek tanda perbandingan VIP threshold: <code>&gt; 0</code> vs <code>&gt;= 0</code>!<br/>
2. Cek kode kupon: apakah sudah null-safe, di-<code>strip()</code>, dan <code>equalsIgnoreCase(...)</code>?<br/>
3. Cek batas bawah total: gunakan <code>total.max(BigDecimal.ZERO)</code> sebelum <code>setScale</code>!
</details>

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa menulis `@Test` dengan pola AAA dan membaca output kegagalan JUnit.
- **🥈 Silver:** Berhasil menemukan & memperbaiki ke-3 bug di `OrderPriceCalculator` sampai semua test hijau!
- **🥇 Gold:** Paham beda Stub/Mock/Fake, piramida testing Spring Boot, dan cara menghindari *false positive* & *flaky test*.

Lanjut ke **[13-java-logging-dan-i18n.md](13-java-logging-dan-i18n.md)** →
