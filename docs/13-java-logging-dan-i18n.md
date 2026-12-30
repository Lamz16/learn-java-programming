# 13 — Java Logging (SLF4J/Logback), MDC & i18n (Workshop Lengkap)

> **Catatan Cara Baca:** Ketika kode sudah jalan di server Docker, kamu tidak bisa menaruh breakpoint IntelliJ di sana. Di modul ini kita belajar **cara memasang, menulis, memformat, dan mengamankan log** dengan SLF4J/Logback + `MDC` (`traceId`), ditambah mekanisme pesan multi-bahasa (`Locale` + `ResourceBundle`).

---

## 1. Kenapa Bukan `System.out.println()`, Melainkan SLF4J + Logback?

Spring Boot memakai pasangan:
- **SLF4J** = interface / kontrak logger (`Logger`, `LoggerFactory`).
- **Logback** = mesin pencetak di balik layar (bisa mencetak ke console, file berotasi, atau JSON untuk Loki/ELK!).

### Cara Membuat & Memakai Logger Langkah demi Langkah
```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class OrderService {
    // 1 instance static final per class — otomatis mencatat nama class & thread!
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    public void createOrder(String orderId, String userId, BigDecimal amount) {
        // ✅ Gunakan `{}` sebagai placeholder (diisi berurutan oleh argumen berikutnya!)
        log.info("Creating order orderId={} userId={} amount={}", orderId, userId, amount);

        try {
            processPayment(orderId, amount);
        } catch (PaymentException e) {
            // ✅ Taruh objek exception `e` di argumen PALING TERAKHIR (tanpa `{}`)!
            // Logback otomatis mencetak seluruh stack trace!
            log.error("Payment failed orderId={} userId={}", orderId, userId, e);
            throw e;
        }
    }
}
```
Contoh output log di console:
```text
2026-12-30T06:20:01.123Z  INFO [http-nio-8080-exec-3] c.k.order.OrderService : Creating order orderId=ORD-9 userId=42 amount=150000
```

### Kapan Memakai Masing-Masing Level?
`TRACE` → `DEBUG` → `INFO` → `WARN` → `ERROR`
- **`DEBUG`:** detail step internal (biasanya **dimatikan** di production agar disk tidak meledak!).
- **`INFO`:** event bisnis penting (server start, order dibuat, batch selesai + jumlah baris).
- **`WARN`:** hal tidak normal tapi masih pulih (retry ke-2, password salah dari user, fallback cache).
- **`ERROR`:** **kerusakan sistem yang butuh perhatian engineer!** (DB timeout, null bug, upstream mati).

---

## 2. Cara Kerja `MDC` (Melacak 1 Request di Tengah 100 User Bersamaan!)

Saat 100 user memanggil API bersamaan, log mereka bercampur aduk. **MDC (Mapped Diagnostic Context)** adalah semacam "stempel `traceId`" yang menempel sementara di thread saat ini:
```java
// Di Servlet Filter paling depan (sebelum masuk Controller):
String traceId = request.getHeader("X-Trace-Id");
if (traceId == null || traceId.isBlank()) {
    traceId = UUID.randomUUID().toString();
}
MDC.put("traceId", traceId);
response.setHeader("X-Trace-Id", traceId); // dikirim balik ke frontend untuk pelaporan bug!
try {
    filterChain.doFilter(request, response); // semua log di Service/Repo otomatis punya traceId!
} finally {
    MDC.clear(); // WAJIB! Tanpa ini, traceId User A bocor ke request User B!
}
```
**Hasilnya:** Cukup ketik `traceId=abc-123` di Kibana/Grafana Loki → seluruh perjalanan 1 request muncul rapi berurutan!

---

## 3. Internationalization (i18n): `Locale`, `ResourceBundle` & `MessageFormat`

**Langkah 1:** Buat 2 file teks di `src/main/resources/`:
```properties
# messages_id_ID.properties
order.insufficient=Saldo tidak cukup. Dibutuhkan {0}, tersedia {1}.

# messages_en_US.properties
order.insufficient=Insufficient balance. Required {0}, available {1}.
```
**Langkah 2:** Baca sesuai bahasa user:
```java
Locale locale = Locale.of("id", "ID"); // Java 19+ (menggantikan new Locale yang deprecated)
ResourceBundle bundle = ResourceBundle.getBundle("messages", locale);
String text = MessageFormat.format(bundle.getString("order.insufficient"), 50_000, 20_000);
// Hasil: "Saldo tidak cukup. Dibutuhkan 50,000, tersedia 20,000."
```
*(Di Spring Boot, ini dibungkus otomatis oleh bean **`MessageSource`** yang membaca header HTTP `Accept-Language`!)*

---

## 4. Latihan Desain Log (Mandiri 5 Menit)
Audit 3 baris log ini dan perbaiki:
1. `System.out.println("Error bayar: " + e.getMessage());`
2. `log.info("Login request={}", new LoginRequest(email, password));`
3. `log.debug("Payload: " + expensiveToJson(order));`

<details><summary>✅ Kunci Audit</summary>
1. Pakai <code>log.error("Payment failed orderId={}", orderId, e);</code> (bukan System.out, &amp; sertakan <code>e</code> agar stack trace tercatat).<br/>
2. <strong>Bahaya kebocoran secret!</strong> Jangan log object <code>LoginRequest</code> yang mengandung password — log hanya field aman (<code>email</code> yang di-masking).<br/>
3. Pakai placeholder <code>log.debug("Payload: {}", order);</code> agar serialisasi tidak berjalan saat level <code>DEBUG</code> mati.
</details>

---

## 5. Catatan Senior: War Stories
1. **Password & JWT bocor di Kibana** gara-gara `log.info("req={}", dto)`.
2. **Alert fatigue** gara-gara memakai `log.error(...)` untuk `401`/`404` biasa — gunakan `INFO`/`WARN` untuk `4xx`, simpan `ERROR` untuk `5xx` & insiden nyata!
3. **Double/triple logging:** *Log once at the boundary* (`@RestControllerAdvice`), jangan `log.error` + `throw e` di tiap layer!

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Tidak memakai `System.out.println`, hafal level log, dan paham `ResourceBundle`.
- **🥈 Silver:** Selalu pakai `{}` + exception di argumen terakhir + bebas kebocoran secret.
- **🥇 Gold:** Paham `MDC` + wajib `MDC.clear()` di `finally`, JSON structured logging, dan prinsip *log once at the boundary*.

Lanjut ke **[14-java-database-jdbc.md](14-java-database-jdbc.md)** →
