# 13 — Java Logging (SLF4J/Logback) & Internationalization (i18n)

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** ⚙️ Engineering Readiness (Observability)
- **Prasyarat:** Modul 02 (Exception) & Modul 03 (String masking)
- **Estimasi Waktu:** 1,5–2 jam
- **Latihan:** Audit contoh log & rancang pesan multi-bahasa
- **Target Terukur:** Bisa menulis log produksi yang aman & informatif memakai SLF4J/Logback + MDC (`traceId`), serta paham dasar `Locale` & `ResourceBundle`.

---

## 🟢 Level 1 — Pemula (Kenapa Dilarang `System.out.println`?)

Di server produksi jam 02:00 pagi, kamu tidak bisa memasang debugger — **log adalah satu-satunya matamu!**
`System.out.println()` tidak punya waktu, level error, nama thread, maupun kemampuan dikirim ke ELK/Grafana Loki.

Di Spring Boot, default-nya adalah **SLF4J** (API) + **Logback** (mesin pencetak):
```java
private static final Logger log = LoggerFactory.getLogger(OrderService.class);

public void createOrder(String orderId, BigDecimal amount) {
    // Gunakan placeholder {} (bukan concat "+"!)
    log.info("Membuat order orderId={} amount={}", orderId, amount);
    try {
        charge(orderId, amount);
    } catch (PaymentException e) {
        // Taruh `e` di argumen TERAKHIR supaya stack trace ikut tercatat!
        log.error("Pembayaran gagal orderId={}", orderId, e);
        throw e;
    }
}
```
5 Level Log (dari paling rinci ke paling genting): **`TRACE` → `DEBUG` → `INFO` → `WARN` → `ERROR`**.

---

## 🟡 Level 2 — Menengah (`MDC` Correlation ID & i18n)

### MDC (Mapped Diagnostic Context) — Lacak 1 Request di Tengah 100 User!
```java
MDC.put("traceId", incomingTraceId); // tempelkan ID request ke thread saat ini
try {
    filterChain.doFilter(request, response);
} finally {
    MDC.clear(); // WAJIB! Karena thread Tomcat dipakai ulang untuk request user lain!
}
```

### Internationalization (`Locale` & `ResourceBundle`)
Untuk pesan error multi-bahasa (`messages_id.properties`, `messages_en.properties`):
```java
Locale idLocale = Locale.of("id", "ID"); // Java 19+ (menggantikan new Locale)
ResourceBundle bundle = ResourceBundle.getBundle("messages", idLocale);
String msg = MessageFormat.format(bundle.getString("order.insufficient"), 50000, 20000);
```
*(Di Spring Boot, ini menjadi bean `MessageSource` yang membaca header HTTP `Accept-Language`!)*

---

## 🔴 Level 3 — Lanjutan & Expert (Keamanan & Anti-Pattern)

1. **Data Haram di Log:** Password, PIN, OTP, JWT token, API Key, CVV kartu kredit. Masking nomor HP/email!
2. **Parameterized `{}` vs Concat `+`:** `log.debug("Data: " + heavyToJson(x))` **TETAP menjalankan `heavyToJson`** meski level `DEBUG` dimatikan di production!
3. **Lupa `MDC.clear()` di `finally`:** `traceId` milik User A akan bocor ke log request User B karena Tomcat memakai *thread pool*!
4. **Log Once at the Boundary:** Jangan `log.error` + `throw e` di Repository, Service, *dan* Controller sekaligus — itu menghasilkan 3 stack trace kembar untuk 1 error!

---

## 🧩 Tantangan Puzzle

#### 🟢 Puzzle 13.1 — Pilih Baris Log yang Benar
Mana yang lebih baik untuk production jika level log aktif adalah `INFO`?
- (A) `log.debug("Payload: " + toJson(order));`
- (B) `log.debug("Payload: {}", order);`
<details><summary>✅ Kunci & Pembahasan</summary><strong>(B)</strong>. Pada (A), <code>toJson(order)</code> tetap menghabiskan CPU/memory walau log tidak dicetak.</details>

#### 🟡 Puzzle 13.2 — Audit Keamanan Log
Tentukan mana yang berbahaya di: `log.info("Login email={} password={} token={}", email, pwd, jwt);`
<details><summary>✅ Kunci & Pembahasan</summary><code>password</code> dan <code>token</code> <strong>HARAM</strong> dicatat di log! Email juga sebaiknya di-masking sesuai kebijakan privasi.</details>

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Tidak memakai `System.out.println` dan hafal level `DEBUG`/`INFO`/`WARN`/`ERROR`.
- **🥈 Silver:** Selalu pakai placeholder `{}` dan exception di argumen terakhir, serta tahu data yang dilarang masuk log.
- **🥇 Gold:** Paham peran `MDC` + wajib `MDC.clear()` di `finally`, dan prinsip *log once at the boundary*.

Lanjut ke **[14-java-database-jdbc.md](14-java-database-jdbc.md)** →
