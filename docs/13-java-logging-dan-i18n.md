# 13 — Java Logging (SLF4J/Logback), Observability & i18n

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** ⚙️ Engineering Readiness (Produksi & Debugging)
- **Prasyarat:** Modul 02 (Exception) & Modul 03 (Masking PII)
- **Estimasi Waktu:** 2 jam
- **Target Terukur:** Menulis log terstruktur (JSON + `traceId` via MDC) yang **aman** dari kebocoran secret, membedakan kapan memakai `DEBUG`/`INFO`/`WARN`/`ERROR`, serta memahami `Locale` + `ResourceBundle` (pondasi `MessageSource` Spring).

---

## 🟢 Level 1 — Pemula (SLF4J + Logback)

Di production, **log adalah satu-satunya rekaman CCTV** saat terjadi insiden. Jangan pernah memakai `System.out.println()`!
```java
private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

public Receipt charge(String orderId, BigDecimal amount) {
    log.info("charging order orderId={} amount={}", orderId, amount); // placeholder {}
    try {
        return gateway.charge(orderId, amount);
    } catch (GatewayException e) {
        // Exception `e` WAJIB di argumen TERAKHIR agar stack trace utuh tercatat!
        log.error("payment gateway failed orderId={}", orderId, e);
        throw e;
    }
}
```
- **`ERROR`:** Gagal & perlu tindakan manusia (trigger alert Slack/PagerDuty!).
- **`WARN`:** Anomali yang masih bisa dipulihkan (retry ke-2, fallback aktif, invalid token).
- **`INFO`:** Tonggak bisnis (startup, order dibayar, batch job selesai + ringkasan angka).
- **`DEBUG`:** Detail diagnostik (mati di production!).

---

## 🟡 Level 2 — Menengah (MDC Correlation ID, JSON Log & i18n)

### Structured Logging + MDC (`traceId`)
Di production modern, log dicetak dalam format **JSON** (Logstash Logback Encoder) agar Grafana Loki / Datadog / ELK bisa memfilter berdasarkan field `traceId`, `orderId`, `userId`!
```java
// Di Servlet Filter paling depan:
String traceId = Optional.ofNullable(request.getHeader("X-Trace-Id"))
    .filter(id -> !id.isBlank())
    .orElseGet(() -> UUID.randomUUID().toString());
MDC.put("traceId", traceId);
response.setHeader("X-Trace-Id", traceId); // balikin ke client/FE supaya gampang lapor bug!
try {
    filterChain.doFilter(request, response);
} finally {
    MDC.clear(); // WAJIB! Mencegah traceId bocor ke request user lain di thread pool Tomcat!
}
```
*(Inilah trik senior paling keren: saat QA melapor "API error!", kamu minta header `X-Trace-Id`, cari di Loki/Kibana, dan seluruh perjalanan request dari Gateway → Service A → Service B langsung muncul utuh!)*

### Internationalization (`Locale` & `ResourceBundle`)
```java
ResourceBundle bundle = ResourceBundle.getBundle("messages", Locale.of("id", "ID"));
String msg = MessageFormat.format(bundle.getString("order.insufficient"), 50_000, 20_000);
```
Di Spring Boot, dibungkus bean `MessageSource` yang membaca header HTTP `Accept-Language`.

---

## 🔴 Level 3 — Lanjutan & Expert (War Stories & Keamanan Log)

### 💀 War Story #1 — Token JWT & Password Bocor di Kibana Selama 8 Bulan!
- **Root Cause:** Developer menambahkan `@Slf4j` lalu `log.info("Incoming login request: {}", requestDto)` — sementara `requestDto` adalah `record LoginRequest(String email, String password)` yang `toString()`-nya mencetak password plaintext!
- **Aturan Besi Keamanan Log:**
  - **Haram mutlak:** password, PIN, OTP, JWT, API key, CVV, full card number (PAN), cookie `Authorization`.
  - **Masking:** nomor HP (`0812****7890`), email (`b***@example.com`), NIK.

### 💀 War Story #2 — Tagihan Logging Melonjak 5x & Alert Fatigue!
- **Root Cause:**
  1. Logging 1 error yang sama di Repository + Service + `@RestControllerAdvice` (**3 stack trace raksasa**!).
  2. Memakai `log.error(...)` untuk `404 Not Found` atau validasi user salah ketik → Slack alert bunyi 200 kali/hari sampai tim meng-mute channel alert dan melewatkan **insiden asli!**
- **Aturan Senior:**
  - **Log once at the boundary** (`@RestControllerAdvice`).
  - `4xx` (kesalahan client) → `WARN` atau `INFO` (jangan `ERROR`!). `5xx` (kesalahan sistem) → **`ERROR`**.
  - **Jangan** string concat `log.debug("x=" + heavy(obj))` — selalu pakai placeholder `{}`!

---

## 🧩 Tantangan Puzzle
#### 🟡 Puzzle 13.1 — Kapan `ERROR` vs `WARN`?
Endpoint login menerima password salah dari user (`401`). Log level apa yang tepat?
<details><summary>✅ Kunci & Pembahasan</summary><code>INFO</code> atau <code>WARN</code> (jika mencurigakan/brute force), <strong>BUKAN <code>ERROR</code></strong>! Password salah adalah perilaku normal dari user, bukan kerusakan sistem server.</details>

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bebas `System.out.println` dan hafal arti `DEBUG`/`INFO`/`WARN`/`ERROR`.
- **🥈 Silver:** Selalu pakai `{}`, taruh `e` di argumen terakhir, dan zero secret di log.
- **🥇 Gold:** Memasang `X-Trace-Id` + `MDC.clear()` di `finally`, menerapkan *log once at the boundary*, dan tidak memicu *alert fatigue* dari error `4xx`.

Lanjut ke **[14-java-database-jdbc.md](14-java-database-jdbc.md)** →
