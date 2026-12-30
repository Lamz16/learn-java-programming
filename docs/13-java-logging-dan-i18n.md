# 13 — Java Logging (SLF4J/Logback) & Internationalization (i18n)

> *Modul ini adalah pelengkap wajib dari kurikulum Programmer Zaman Now untuk kesiapan produksi & observability Spring Boot.*

## 1. Tujuan & Relevansi Spring Boot
Ketika terjadi insiden di server jam 02:00 pagi, kamu **tidak bisa** memasang debugger ke production — satu-satunya matamu adalah **LOG**!
- Spring Boot secara default menggunakan **SLF4J** (facade/API) + **Logback** (implementasi).
- Banyak tim global/multi-bahasa juga memakai **`Locale` + `ResourceBundle`** (`messages_id.properties`, `messages_en.properties`) untuk pesan error validasi API!

---

## 2. Java Logging (SLF4J + Logback)

### A. Jangan Pernah Pakai `System.out.println()` di Production!
- Tidak punya timestamp, level (`INFO`/`ERROR`), nama thread, atau nama class.
- Tidak bisa diarahkan ke JSON / ELK / Grafana Loki atau dirotasi ukurannya.
- Bersifat `synchronized` → bisa jadi bottleneck di traffic tinggi!

### B. Cara Menulis Log yang Benar (SLF4J)
```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    public void createOrder(String orderId, String userId, BigDecimal amount) {
        // BENAR: parameterized placeholder {} (tidak melakukan string concat jika level dimatikan!)
        log.info("Membuat order orderId={} userId={} amount={}", orderId, userId, amount);

        try {
            processPayment(orderId, amount);
        } catch (PaymentException e) {
            // BENAR: pass exception `e` sebagai argumen TERAKHIR supaya stack trace tercatat!
            log.error("Gagal memproses pembayaran orderId={}", orderId, e);
            throw e;
        }
    }
}
```

### C. Hierarki Log Level
`TRACE` → `DEBUG` → `INFO` → `WARN` → `ERROR`
- **`ERROR`**: Sistem/transaksi gagal dan butuh perhatian engineer (timeout DB, exception tak terduga).
- **`WARN`**: Kondisi tidak normal tapi bisa dipulihkan (retry ke-2, fallback aktif, input mencurigakan).
- **`INFO`**: Event bisnis penting (app startup, order berhasil dibuat, batch job selesai).
- **`DEBUG`**: Detail teknis untuk troubleshooting (hanya aktif di local/dev!).

### D. MDC (Mapped Diagnostic Context) — Senjata Rahasia Senior!
Di server backend, 100 request berjalan bersamaan. Tanpa **correlation ID / traceId**, log mereka bercampur aduk!
```java
// Di Servlet Filter (awal request):
MDC.put("traceId", incomingTraceId);
try {
    filterChain.doFilter(request, response);
} finally {
    MDC.clear(); // WAJIB! Karena thread Tomcat dipakai ulang (thread pool)!
}
```
Setiap log di request itu otomatis memuat `traceId=abc-123` sehingga mudah di-trace di Grafana Loki / Datadog / Kibana.

---

## 3. Keamanan Log (WAJIB!)
**JANGAN PERNAH** mencatat ke log:
- Password, token JWT, API Key, OTP, PIN, nomor kartu kredit (CVV/PAN).
- Data pribadi sensitif (KTP, email/HP mentah jika kebijakan perusahaan melarang) → lakukan masking (`0812****7890`).
- Jangan log seluruh request body secara mentah di endpoint login/payment!

---

## 4. Internationalization (i18n)

- **`Locale`**: `Locale.of("id", "ID")` (Java 19+; menggantikan `new Locale(...)` yang deprecated), `Locale.US`.
- **`ResourceBundle`**: Membaca file `messages.properties`, `messages_id_ID.properties`, `messages_en_US.properties` dengan mekanisme fallback otomatis.
- **`MessageFormat`**: Format pesan berparameter:
  ```properties
  # messages_id.properties
  order.insufficient_balance=Saldo tidak cukup. Dibutuhkan {0}, tersedia {1}.
  ```
- **`NumberFormat.getCurrencyInstance(Locale.of("id", "ID"))`**: Format `Rp150.000,00` sesuai lokal user.
- Di Spring Boot, konsep ini dibungkus langsung oleh bean **`MessageSource`** yang membaca header HTTP `Accept-Language`!

---

## 5. Puzzle Pemahaman

### Puzzle 13.1 — Kenapa Parameterized Log `{}` Lebih Baik?
```java
// (A)
log.debug("Payload: " + expensiveToJson(order));
// (B)
log.debug("Payload: {}", order);
```
Jika di production level log diatur ke `INFO`, apa bedanya (A) dan (B)?
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Pada **(A)**, `expensiveToJson(order)` dan penggabungan String **TETAP DIEKSEKUSI** di CPU/Heap walaupun log `DEBUG` tidak pernah dicetak! Pada **(B)**, SLF4J mengecek level dulu dan baru memanggil `toString()` bila `DEBUG` aktif.
</details>

### Puzzle 13.2 — Bug `MDC` di Thread Pool Tomcat
Apa akibatnya jika di Filter lupa memanggil `MDC.clear()` di blok `finally`?
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Karena Tomcat menggunakan **thread pool** (thread dipakai ulang untuk request user lain), `traceId` atau `userId` milik **User A** bisa **bocor dan tercetak di log request User B**! Ini bikin investigasi insiden jadi kacau balau.
</details>

### Puzzle 13.3 — Double Logging Anti-Pattern
Mengapa menaruh `log.error("...", e); throw e;` di Repository, lalu `log.error("...", e); throw e;` lagi di Service, lalu di `@RestControllerAdvice` lagi dianggap buruk?
<details>
<summary>Lihat Kunci & Pembahasan</summary>

1 error yang sama akan mencetak **3 stack trace raksasa** di sistem log (boros storage/biaya & bikin dashboard alert bising). Prinsip senior: **Log once at the boundary** (biarkan error naik ke Global Exception Handler untuk dicatat sekali dengan konteks lengkap, kecuali layer tengah benar-benar menelan/memulihkan error tersebut).
</details>

---

## 6. Checklist Sebelum Lanjut
- [ ] Saya selalu memakai SLF4J dengan placeholder `{}` dan exception di argumen terakhir.
- [ ] Saya mengerti fungsi `MDC` dan wajib `MDC.clear()` di `finally`.
- [ ] Saya tahu data apa yang **haram** masuk ke log produksi.
- [ ] Saya paham cara kerja `Locale` & `ResourceBundle` (pondasi `MessageSource` Spring Boot).

Lanjut ke **[14-java-database-jdbc.md](14-java-database-jdbc.md)** →
