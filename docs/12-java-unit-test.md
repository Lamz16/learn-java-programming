# 12 — Java Unit Test (JUnit, Mockito & Testcontainers)

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** ⚙️ Engineering Readiness
- **Prasyarat:** Modul 01–03
- **Estimasi Waktu:** 3–4 jam
- **Puzzle Coding (Bug Hunt!):** [OrderPriceCalculator.java](../src/main/java/org/lamz/puzzles/m12_unittest/OrderPriceCalculator.java) · **Test:** [OrderPriceCalculatorTest.java](../src/test/java/org/lamz/puzzles/m12_unittest/OrderPriceCalculatorTest.java)
- **Target Terukur:** Bisa menulis unit test pola AAA, `@ParameterizedTest`, `assertThrows`, memilih antara Mock/Stub/Fake/Integration Test (Testcontainers), serta membuktikan bugfix lewat **regression test**.

---

## 🟢 Level 1 — Pemula (Pola AAA & JUnit Jupiter)

Unit test adalah **jaring pengaman** saat kamu harus mengubah kode warisan senior tanpa takut merusak fitur lain!
```java
@Test
@DisplayName("VIP tepat di batas 100.000 tetap mendapat diskon 10%")
void shouldApplyVipDiscountAtExactThreshold() {
    // Arrange
    var calculator = new OrderPriceCalculator();
    // Act
    BigDecimal total = calculator.calculateTotal(new BigDecimal("100000"), true, null);
    // Assert (BigDecimal: selalu compareTo!)
    assertEquals(0, new BigDecimal("90000.00").compareTo(total));
}
```
Fitur wajib: `@DisplayName`, `@Nested` (kelompok skenario), `@ParameterizedTest` + `@ValueSource`/`@CsvSource`, `assertThrows(...)`, `assertAll(...)`.

---

## 🟡 Level 2 — Menengah (Test Doubles & Strategi Testing Spring Boot)

| Jenis Test | Annotation Spring Boot | Apa yang Diuji? | Kecepatan |
| :--- | :--- | :--- | :---: |
| **Pure Unit Test** | *(tanpa Spring!)* | Business logic Service/Domain pakai Mockito / Fake + `Clock.fixed` | ~5 ms |
| **Web Slice Test** | `@WebMvcTest(OrderController.class)` | Routing, `@Valid`, JSON serialization, HTTP status, Security | ~1–2 dtk |
| **Repository Test** | `@DataJpaTest` + **Testcontainers PostgreSQL** | Query SQL/JPQL asli, constraint DB, Flyway migration! | ~5–10 dtk |
| **Full Integration** | `@SpringBootTest` | End-to-end bean wiring (batasi hanya untuk critical happy path!) | ~10–20 dtk |

**Pro-Tip Senior:** Jangan menguji query PostgreSQL memakai **H2 in-memory**! Dialek SQL, `JSONB`, locking `FOR UPDATE`, dan `ON CONFLICT` H2 berbeda dengan PostgreSQL — bug lolos di CI lalu meledak di production! Gunakan **Testcontainers** (`postgres:16-alpine`).

---

## 🔴 Level 3 — Lanjutan & Expert (Kebiasaan Bugfix & Anti-Pattern)

### Aturan Emas Saat Menangani Bug Produksi (*Regression Test First!*)
1. **Reproduksi bug dulu sebagai test merah (FAIL)** — bukti kamu benar-benar mengerti akar masalahnya!
2. Perbaiki kode sampai test tersebut **hijau (PASS)**.
3. Bug yang sama **tidak akan pernah berani balik lagi** selamanya!

### Senior PR Code Review: Test *False Positive* & *Over-Mocking*
- **❌ `try { svc.pay(); } catch (AppException e) { assertEquals(..., e.getMessage()); }`** → jika suatu saat `pay()` lupa melempar exception, test ini **tetap hijau!** Wajib pakai **`var ex = assertThrows(AppException.class, () -> svc.pay());`**.
- **❌ Over-mocking:** Memverifikasi `verify(repo, times(1)).findById(...)` + `verify(mapper, times(1)).toDto(...)` + 8 baris `verify` internal membuat test langsung merah setiap refactor kecil padahal perilaku bisnis benar! Uji **hasil & kontrak luar** (state DB / return value / event published).
- **❌ `Thread.sleep(2000)` / `Instant.now()`** → sumber *flaky test* yang bikin tim mulai mengabaikan CI merah! Inject `Clock` atau gunakan library **Awaitility** untuk test async.

---

## 🧩 Tantangan Puzzle (Bug Hunt!)
Jalankan: `.\gradlew.bat test --tests "org.lamz.puzzles.m12_unittest.OrderPriceCalculatorTest"`
Temukan dan perbaiki **3 bug** di [OrderPriceCalculator.java](../src/main/java/org/lamz/puzzles/m12_unittest/OrderPriceCalculator.java) sampai seluruh test hijau!
<details><summary>💡 Hint Bug 1–3</summary>1. Batas VIP: <code>&gt; 0</code> vs <code>&gt;= 0</code>.<br/>2. Kupon: null-safe, <code>strip()</code>, dan <code>equalsIgnoreCase</code>.<br/>3. Floor nilai minimum: <code>total.max(BigDecimal.ZERO)</code>.</details>

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa menulis `@Test` pola AAA & memakai `assertThrows`.
- **🥈 Silver:** Ke-3 bug `OrderPriceCalculator` diperbaiki & semua test hijau!
- **🥇 Gold:** Paham strategi piramida testing Spring Boot (`@WebMvcTest`, `@DataJpaTest` + Testcontainers PostgreSQL, bukan H2) dan workflow *regression test first*.

Lanjut ke **[13-java-logging-dan-i18n.md](13-java-logging-dan-i18n.md)** →
