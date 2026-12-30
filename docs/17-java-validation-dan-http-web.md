# 17 — Java Validation, HTTP Client & Konsep Web Servlet

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥇 Mid → Senior Backend
- **Prasyarat:** Modul 10 (`record`) & Modul 16 (Reflection & Annotation)
- **Estimasi Waktu:** 3–4 jam
- **Puzzle Coding:** [MiniValidationPuzzle.java](../src/main/java/org/lamz/puzzles/m17_validation_http/MiniValidationPuzzle.java) · **Test:** [MiniValidationPuzzleTest.java](../src/test/java/org/lamz/puzzles/m17_validation_http/MiniValidationPuzzleTest.java)
- **Target Terukur:** Paham cara kerja `@Valid` (membangun validator refleksi sendiri!), menulis panggilan HTTP antar service yang tahan gangguan (reuse client, timeout, retry hanya untuk operasi idempotent!), serta memahami alur Servlet Filter → `DispatcherServlet` → Interceptor → Controller.

---

## 🟢 Level 1 — Pemula (Validasi API & Kontrak Status HTTP)

```java
public record RegisterRequest(
    @NotBlank(message = "nama wajib diisi") @Size(max = 100) String name,
    @NotBlank @Email @Size(max = 254) String email,
    @Min(18) int age
) {}

@PostMapping("/api/v1/auth/register")
public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest req) { ... }
```
**Jangan lupa `@Valid` pada nested list/object!** (Mis. `@Valid List<OrderItemDto> items` — tanpa `@Valid`, anotasi di dalam `OrderItemDto` **tidak dijalankan!**).

### Peta Status HTTP Produksi
| Kode | Arti | Kapan Dipakai |
| :---: | :--- | :--- |
| `200` / `201` / `204` | OK / Created / No Content | GET/PUT / POST buat resource (sertakan `Location` header!) / DELETE |
| `400` | Bad Request | Validasi format input gagal (`@Valid`), JSON rusak |
| **`401`** | Unauthorized | Belum login / JWT hilang, invalid, atau expired |
| **`403`** | Forbidden | Sudah login, **tapi role/ownership tidak diizinkan** |
| `404` | Not Found | Resource tidak ada (atau disembunyikan demi anti-enumeration) |
| `409` | Conflict | Duplicate email/SKU, optimistic lock bentrok, `Idempotency-Key` dipakai beda payload |
| `422` | Unprocessable Entity | Format JSON benar, tapi **aturan bisnis gagal** (mis. saldo kurang) |
| `429` | Too Many Requests | Terkena rate limit (sertakan header `Retry-After`) |
| `500` / `502` / `503` / `504` | Server / Gateway Errors | Bug internal / upstream error / overload / upstream timeout |

---

## 🟡 Level 2 — Menengah (`java.net.http.HttpClient` & Alur Servlet)

```java
// 1 instance HttpClient sebagai @Bean singleton (connection pooling internal!)
private final HttpClient client = HttpClient.newBuilder()
    .connectTimeout(Duration.ofSeconds(3))
    .build();

HttpRequest req = HttpRequest.newBuilder()
    .uri(URI.create(baseUrl + "/v1/rates"))
    .timeout(Duration.ofSeconds(5))
    .header("Accept", "application/json")
    .header("X-Trace-Id", MDC.get("traceId")) // teruskan traceId ke service sebelah!
    .GET()
    .build();
```
*(Di Spring Boot 3.2+, gunakan **`RestClient`** yang mendukung configurator connect/read timeout bersih dan Fluent API!)*

```mermaid
flowchart LR
    REQ["HTTP Request"] --> F1["Filter (MDC / Logging / CORS)"]
    F1 --> F2["Spring Security Filter Chain"]
    F2 --> DS["DispatcherServlet"]
    DS --> IC["HandlerInterceptor"]
    IC --> CTRL["@RestController (@Valid DTO)"]
```
- **Filter:** level Servlet (bahkan berjalan untuk request yang tidak cocok route/404).
- **Interceptor:** level Spring MVC (bisa membaca method & anotasi `@RestController`).

---

## 🔴 Level 3 — Lanjutan & Expert (War Stories API & Keamanan)

### 💀 War Story #1 — *Cascading Failure* Menjatuhkan 4 Microservice Sekaligus!
- **Gejala:** Service Notifikasi lambat (CPU tinggi), tapi 10 menit kemudian Service Order, Checkout, dan Login ikut `503 Service Unavailable`!
- **Root Cause:** `RestTemplate` / `HttpClient` di Service Order **tidak mengatur read timeout**. Semua 200 worker thread Tomcat menggantung menunggu balasan Service Notifikasi → seluruh aplikasi berhenti melayani user!
- **Fix:** **No unbounded timeouts!** Connect timeout 2–3s, read timeout 3–5s, plus **Circuit Breaker** (Resilience4j) dan *fallback* non-kritis!

### 💀 War Story #2 — Retry Membabi Buta Bikin Tagihan Dobel!
- **Aturan Besi Retry:**
  - `GET`, `PUT`, `DELETE` → umumnya aman di-retry (*idempotent*).
  - `POST` (mis. charge kartu / transfer saldo!) → **HARAM di-retry** kecuali endpoint downstream mendukung **`Idempotency-Key`**!
  - Wajib pakai **Exponential Backoff + Jitter** (jangan retry 0 ms serentak saat server downstream baru pulih → *thundering herd*!).

### Keamanan Webhook Callback (Midtrans/Xendit/Payment Gateway)
Endpoint webhook bersifat publik → **WAJIB** memverifikasi **HMAC/signature header** memakai **`MessageDigest.isEqual`** (*constant-time comparison*, anti timing attack!), simpan event ID unik (idempotent!), dan segera balas `200 OK`!

---

## 🧩 Tantangan Puzzle Bertingkat
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m17_validation_http.MiniValidationPuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟡 | `validate(Object target)` | <details><summary>💡 Hint</summary>Loop semua <code>Field</code> via Reflection → <code>setAccessible(true)</code> → cek <code>@Required</code>, <code>@MinVal</code>, <code>@MaxLength</code> dengan <code>if</code> terpisah (jangan <code>else if</code>!) agar seluruh violation terkumpul.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Hafal HTTP status code (`200/201/400/401/403/404/409/422/429/5xx`) & `@Valid`.
- **🥈 Silver:** Semua test di `MiniValidationPuzzleTest` **hijau** + paham nested `@Valid`.
- **🥇 Gold:** Paham *cascading failure*, retry idempotency + exponential backoff + jitter, verifikasi signature webhook, dan penerusan `X-Trace-Id`.

Lanjut ke **[18-java-design-pattern-dan-solid.md](18-java-design-pattern-dan-solid.md)** →
