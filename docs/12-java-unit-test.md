# 12 — Java Unit Test (JUnit & Mockito)

> **Puzzle Coding**: [OrderPriceCalculator.java](../src/main/java/org/lamz/puzzles/m12_unittest/OrderPriceCalculator.java) · **Test**: [OrderPriceCalculatorTest.java](../src/test/java/org/lamz/puzzles/m12_unittest/OrderPriceCalculatorTest.java)

## 1. Tujuan & Relevansi Spring Boot
Alasan nomor 1 junior takut mengubah kode legacy milik senior adalah: *"Kalau saya ubah ini, apakah fitur lain ikut rusak?"*.
**Unit test adalah jaring pengamanmu!** Dengan test yang baik, kamu bisa refactoring dan fix bug produksi dengan percaya diri tinggi.

---

## 2. Konsep Inti JUnit Jupiter (5/6)

### A. Pola AAA (Arrange – Act – Assert)
```java
@Test
@DisplayName("Harus memberi diskon 10% untuk member VIP saat total >= 100.000")
void shouldApplyVipDiscount() {
    // Arrange (siapkan data & dependency)
    var calculator = new OrderPriceCalculator();

    // Act (panggil method yang diuji)
    BigDecimal total = calculator.calculateTotal(new BigDecimal("200000"), true, null);

    // Assert (verifikasi hasil)
    assertEquals(0, new BigDecimal("180000").compareTo(total));
}
```

### B. Anotasi & Fitur Penting
- `@Test`, `@DisplayName`, `@Disabled` (jangan dibiarkan lama!)
- `@BeforeEach`, `@AfterEach`, `@BeforeAll`, `@AfterAll`
- `@Nested` → mengelompokkan skenario test (`WhenVip`, `WhenGuest`) agar laporan test sangat rapi!
- `@ParameterizedTest` + `@CsvSource` / `@ValueSource` → menguji banyak edge case tanpa copy-paste method!
- `assertThrows(IllegalArgumentException.class, () -> ...)` → memverifikasi jalur error/exception!
- `assertAll(...)` → menjalankan semua assertion sekaligus agar tidak berhenti di kegagalan pertama.

### C. Konsep Mocking & Test Doubles (Mockito)
Di aplikasi Spring Boot, sebuah `OrderService` bergantung pada `OrderRepository` dan `PaymentClient`. Saat **Unit Test**, kita **tidak** menyalakan database asli atau menembak Midtrans asli — kita mengganti dependency-nya dengan **Mock/Stub**:

| Test Double | Fungsi |
| :--- | :--- |
| **Stub** | Mengembalikan nilai palsu terprogram (`when(repo.findById(1L)).thenReturn(Optional.of(order))`) |
| **Mock** | Stub + memverifikasi interaksi (`verify(emailClient, times(1)).send(...)`) |
| **Fake** | Implementasi ringan in-memory (mis. `InMemoryOrderRepository` pakai `HashMap`) — **sering lebih bersih daripada mock berlebihan!** |

*(Catatan: Untuk pure unit test di repo ini, kita mempraktikkan Stub/Fake & JUnit tanpa dependency tambahan. Di Spring Boot nanti tinggal tambahkan Mockito via `spring-boot-starter-test`!).*

### D. Piramida Testing Backend Spring Boot
```mermaid
flowchart TD
    E2E["E2E / Contract Test (Sedikit, Lambat)"]
    INT["Integration Test (Sedang)<br/>@DataJpaTest + Testcontainers PostgreSQL, @WebMvcTest"]
    UNIT["Unit Test (Banyak, Super Cepat &lt; 10ms)<br/>Service & Domain Logic murni tanpa Spring Context!"]
    UNIT --> INT --> E2E
```

---

## 3. Jebakan Umum (Production Gotchas)

1. **Test bergantung pada urutan eksekusi atau `static` mutable state**: Test lulus jika dijalankan sendiri, tapi gagal saat dijalankan bareng CI! Setiap test harus **terisolasi (independent)**.
2. **Memakai `Thread.sleep()` atau `Instant.now()` di test**: Bikin test lambat & *flaky* (kadang lulus kadang gagal). Selalu inject `Clock`!
3. **Over-mocking**: Mem-mock setiap method hingga test hanya menguji implementasi baris demi baris, bukan *perilaku bisnis*. Begitu refactor kecil, 20 test langsung merah padahal fitur benar!
4. **Hanya menguji Happy Path**: Bug produksi selalu tinggal di **edge cases**: `null`, string kosong, list kosong, angka `0` / negatif, nilai batas (`>=` vs `>`), duplicate request!

---

## 4. Puzzle Pemahaman

### Puzzle 12.1 — Kenapa Assertion Ini Menipu?
```java
assertEquals(new BigDecimal("100.0"), new BigDecimal("100.00"));
```
Apa yang terjadi?
<details>
<summary>Lihat Kunci & Pembahasan</summary>

**FAIL!** Karena `BigDecimal.equals()` mengecek `scale` juga (`1` vs `2`). Gunakan `assertEquals(0, expected.compareTo(actual))` (atau `assertThat(actual).isEqualByComparingTo(expected)` jika pakai AssertJ!).
</details>

### Puzzle 12.2 — Test yang *False Positive*
Apa bahaya dari menulis test seperti ini:
```java
@Test
void testWithdrawThrows() {
    try {
        account.withdraw(new BigDecimal("999999"));
    } catch (InsufficientBalanceException e) {
        assertTrue(e.getMessage().contains("saldo"));
    }
}
```
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Jika suatu saat bug membuat `withdraw()` **tidak melempar exception sama sekali**, test di atas tetap **HIJAU (false positive!)** karena blok `catch` tidak pernah dimasuki! Selalu gunakan `var ex = assertThrows(InsufficientBalanceException.class, () -> account.withdraw(...));`.
</details>

### Puzzle 12.3 — Tantangan Coding (TDD Terbalik!)
Di modul ini, [OrderPriceCalculator.java](../src/main/java/org/lamz/puzzles/m12_unittest/OrderPriceCalculator.java) **sudah ada** — tapi mengandung **bug tersembunyi** dan belum punya test lengkap! Tugasmu di [OrderPriceCalculatorTest.java](../src/test/java/org/lamz/puzzles/m12_unittest/OrderPriceCalculatorTest.java) adalah menulis unit test untuk menemukan semua bug-nya, lalu memperbaikinya!
```powershell
.\gradlew.bat test --tests "org.lamz.puzzles.m12_unittest.OrderPriceCalculatorTest"
```

---

## 5. Checklist Sebelum Lanjut
- [ ] Saya selalu menulis test dengan struktur AAA (Arrange–Act–Assert).
- [ ] Saya paham kapan memakai `@ParameterizedTest`, `@Nested`, dan `assertThrows`.
- [ ] Saya terbiasa menguji edge cases (batas, nol, negatif, null, kosong).
- [ ] Semua test di `OrderPriceCalculatorTest` lulus 100%.

Lanjut ke **[13-java-logging-dan-i18n.md](13-java-logging-dan-i18n.md)** →
