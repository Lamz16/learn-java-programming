# 12 — Java Unit Test (Workshop Lengkap: JUnit, Mockito & Testcontainers)

> **Catatan Cara Baca:** Banyak pemula mengira testing itu kerjaan tim QA. Di dunia backend profesional, **engineer yang menulis kode wajib membuktikan kodenya bekerja dengan test otomatis!** Kita pelajari cara menulis test dari baris pertama, cara membaca laporan merah JUnit, cara memalsukan dependency (Stub/Mock/Fake), dan cara berburu 3 bug nyata di `OrderPriceCalculator`.
>
> **Puzzle Coding (Bug Hunt!):** [OrderPriceCalculator.java](../src/main/java/org/lamz/puzzles/m12_unittest/OrderPriceCalculator.java) · **Test:** [OrderPriceCalculatorTest.java](../src/test/java/org/lamz/puzzles/m12_unittest/OrderPriceCalculatorTest.java)

---

## 1. Bagaimana Cara Menulis 1 Unit Test dari Nol? (Pola AAA)

File test diletakkan di `src/test/java/...` dengan **package yang sama** dengan class yang diuji. Contoh untuk menguji `OrderPriceCalculator`:

```java
package org.lamz.puzzles.m12_unittest;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderPriceCalculatorTest {

    @Test // menandakan method ini adalah 1 skenario test yang bisa dijalankan JUnit!
    @DisplayName("Guest tanpa kupon membayar harga penuh")
    void shouldChargeFullPriceForGuest() {
        // 1. ARRANGE — siapkan objek & input
        OrderPriceCalculator calculator = new OrderPriceCalculator();
        BigDecimal subtotal = new BigDecimal("50000");

        // 2. ACT — jalankan 1 aksi yang ingin diuji
        BigDecimal actual = calculator.calculateTotal(subtotal, false, null);

        // 3. ASSERT — bandingkan ekspektasi vs hasil asli
        assertEquals(0, new BigDecimal("50000.00").compareTo(actual));
    }
}
```

### Assertion JUnit yang Paling Sering Dipakai
```java
assertEquals(expected, actual);                                   // cek sama persis (hati-hati BigDecimal!)
assertEquals(0, expected.compareTo(actual));                      // cek nilai BigDecimal tanpa peduli scale!
assertTrue(kondisi); / assertFalse(kondisi);                      // cek boolean
assertSame(obj1, obj2);                                           // cek alamat memori sama (singleton!)
assertThrows(IllegalArgumentException.class, () -> callMethod()); // WAJIB untuk menguji jalur error!
```

### Menguji Banyak Input Sekaligus (`@ParameterizedTest`)
Daripada copy-paste 3 method test yang sama hanya beda huruf besar/kecil kupon:
```java
@ParameterizedTest
@ValueSource(strings = {"HEMAT20K", "hemat20k", " HeMaT20k "})
void shouldApplyCouponCaseInsensitively(String coupon) {
    BigDecimal total = calculator.calculateTotal(new BigDecimal("50000"), false, coupon);
    assertEquals(0, new BigDecimal("30000.00").compareTo(total));
}
```

### Siklus Hidup Test (`@BeforeEach`, `@AfterEach`, `@Nested`)
- `@BeforeEach`: dijalankan **sebelum setiap** `@Test` (memastikan tiap test mulai dari keadaan bersih/terisolasi!).
- `@Nested`: mengelompokkan skenario (`WhenVip`, `WhenGuest`) agar laporan test mudah dibaca.

---

## 2. Bagaimana Menguji Service yang Butuh Database / API Luar?

Bayangkan `OrderService` membutuhkan `OrderRepository` (PostgreSQL) dan `EmailClient` (SMTP). Saat **Unit Test**, kita **tidak** menyalakan DB asli — kita menggantinya dengan **Test Double**:

| Jenis | Cara Kerja | Contoh (Mockito / Manual) |
| :--- | :--- | :--- |
| **Fake** | Implementasi ringan in-memory (mis. `HashMap` repository) | Sangat cepat, tidak rapuh saat refactor! |
| **Stub** | Memberi jawaban tetap saat dipanggil | `when(repo.findById(1L)).thenReturn(Optional.of(order))` |
| **Mock** | Stub + mencatat apakah method benar-benar dipanggil | `verify(emailClient, times(1)).send(any())` |

### Piramida Testing di Spring Boot (Mana yang Harus Dipakai?)
```text
        /\        E2E Test (sedikit, lambat)
       /  \       @SpringBootTest (alur kritis saja)
      /----\      @WebMvcTest (HTTP, JSON, @Valid) & @DataJpaTest + Testcontainers PostgreSQL!
     /      \     Pure Unit Test (< 10 ms, TANPA Spring Context!) — jumlah TERBANYAK!
    ----------
```
> **Pro-tip senior:** Untuk menguji query repository SQL/JPA, **pakai Testcontainers (`postgres:16-alpine`)**, jangan H2 in-memory! Dialek SQL H2 berbeda dengan PostgreSQL sehingga bug lolos ke produksi.

---

## 3. Praktik Nyata: Bug Hunt di [OrderPriceCalculator.java](../src/main/java/org/lamz/puzzles/m12_unittest/OrderPriceCalculator.java)!

Jalankan test sekarang:
```powershell
.\gradlew.bat test --tests "org.lamz.puzzles.m12_unittest.OrderPriceCalculatorTest"
```
**Langkah kerja seperti engineer profesional:**
1. Jalankan test → **lihat mana yang MERAH (FAIL)** dan baca pesan `expected <...> but was <...>`!
2. Buka [OrderPriceCalculator.java](../src/main/java/org/lamz/puzzles/m12_unittest/OrderPriceCalculator.java) dan bandingkan baris per baris dengan 5 aturan bisnis di Javadoc-nya!
3. Perbaiki **1 bug**, jalankan ulang, ulangi sampai **semua 5 skenario HIJAU**!

<details><summary>💡 Hint Bug 1–3 (buka jika sudah mencoba membaca pesan error!)</summary>
1. <code>subtotal.compareTo(VIP_THRESHOLD) &gt; 0</code> melewatkan kasus <code>subtotal == 100.000</code>! Ganti jadi <code>&gt;= 0</code>.<br/>
2. <code>"HEMAT20K".equals(couponCode)</code> gagal untuk <code>"hemat20k"</code> dan <code>" HeMaT20k "</code>! Cek <code>couponCode != null &amp;&amp; "HEMAT20K".equalsIgnoreCase(couponCode.strip())</code>.<br/>
3. Jika kupon > subtotal, hasil jadi minus! Tambahkan <code>total = total.max(BigDecimal.ZERO);</code> sebelum <code>setScale</code>.
</details>

---

## 4. Catatan Senior: Workflow Bugfix & Jebakan Test
1. **Regression Test First:** Saat ada bug produksi, **tulis test merah dulu** yang mereproduksi bug tersebut → baru perbaiki kode sampai hijau!
2. **Jangan `try/catch` tanpa `assertThrows`:** Jika exception berhenti dilempar, test jadi *false positive* (tetap hijau!).
3. **Hindari `Thread.sleep()` & `Instant.now()`** (inject `Clock`!).
4. **Hindari over-mocking** — uji *perilaku/hasil bisnis*, bukan urutan panggilan baris internal.

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa menulis `@Test` pola AAA, membaca error JUnit, dan memakai `assertThrows`.
- **🥈 Silver:** Ke-3 bug `OrderPriceCalculator` diperbaiki sampai seluruh test hijau!
- **🥇 Gold:** Paham Stub/Mock/Fake, Testcontainers PostgreSQL vs H2, dan workflow *regression test first*.

Lanjut ke **[13-java-logging-dan-i18n.md](13-java-logging-dan-i18n.md)** →
