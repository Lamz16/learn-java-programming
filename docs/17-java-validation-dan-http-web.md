# 17 — Java Validation, HTTP Client & Konsep Web Servlet

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥇 Mid → Senior Backend
- **Prasyarat:** Modul 10 (`record`) & Modul 16 (Reflection & Annotation)
- **Estimasi Waktu:** 3 jam
- **Puzzle Coding:** [MiniValidationPuzzle.java](../src/main/java/org/lamz/puzzles/m17_validation_http/MiniValidationPuzzle.java) · **Test:** [MiniValidationPuzzleTest.java](../src/test/java/org/lamz/puzzles/m17_validation_http/MiniValidationPuzzleTest.java)
- **Target Terukur:** Paham cara kerja `@Valid` di balik layar (membangun validator sendiri!), cara memakai `HttpClient` Java modern dengan timeout, dan alur Servlet Filter → `DispatcherServlet` → Controller.

---

## 🟢 Level 1 — Pemula (Validasi API & HTTP Status Code)

Di REST API Spring Boot, input user **tidak pernah boleh dipercaya mentah-mentah**:
```java
public record RegisterRequest(
    @NotBlank(message = "nama wajib diisi") String name,
    @Email String email,
    @Min(18) int age
) {}

@PostMapping("/register")
public ResponseEntity<UserDto> register(@Valid @RequestBody RegisterRequest req) { ... }
```
Di balik layar, `@Valid` (Hibernate Validator) memakai **Reflection** (Modul 16!) untuk memeriksa setiap field dan **mengumpulkan semua error sekaligus** (tidak berhenti di error pertama!) menjadi response HTTP `400 Bad Request`.

### HTTP Status Code Wajib Hafal
- **2xx (Sukses):** `200 OK`, `201 Created`, `204 No Content`
- **4xx (Salah di Client):** `400 Bad Request` (validasi gagal), **`401 Unauthorized`** (belum login/token salah), **`403 Forbidden`** (sudah login tapi tidak punya izin!), `404 Not Found`, `409 Conflict` (duplicate data), `429 Too Many Requests`
- **5xx (Salah di Server):** `500 Internal Server Error`, `502/503/504` (masalah upstream/gateway)

---

## 🟡 Level 2 — Menengah (`java.net.http.HttpClient` & Alur Servlet)

```java
// Reuse 1 instance HttpClient (thread-safe!) — JANGAN bikin baru tiap request!
private final HttpClient client = HttpClient.newBuilder()
    .connectTimeout(Duration.ofSeconds(3)) // WAJIB!
    .build();

HttpRequest req = HttpRequest.newBuilder()
    .uri(URI.create("https://api.example.com/v1/rates"))
    .timeout(Duration.ofSeconds(5))        // WAJIB!
    .GET()
    .build();
```

### Perjalanan 1 HTTP Request di Spring Boot
```mermaid
flowchart LR
    REQ["HTTP Request"] --> F1["Servlet Filter (MDC / TraceId)"]
    F1 --> F2["Security Filter Chain"]
    F2 --> DS["DispatcherServlet"]
    DS --> IC["HandlerInterceptor"]
    IC --> CTRL["@RestController"]
```
- **Filter:** level Servlet (sebelum Spring MVC) — cocok untuk MDC, CORS, Security.
- **Interceptor:** level Spring MVC (bisa melihat anotasi handler Controller).

---

## 🔴 Level 3 — Lanjutan & Expert (Jebakan Produksi)

1. **`HttpClient` tanpa Timeout:** Jika server pihak ketiga hang, thread Tomcat ikut hang selamanya (*cascading failure*).
2. **Validasi Format vs Aturan Bisnis:** `@NotBlank`/`@Min` untuk format input API di Controller; aturan "saldo cukup" atau "email belum terdaftar" tetap di **Service/Domain layer**!
3. **Membaca Field Reflection pada `record`:** `target.getClass().getDeclaredFields()` tetap bisa membaca komponen `record` dengan `field.setAccessible(true)` dan `field.get(target)`.

---

## 🧩 Tantangan Puzzle Bertingkat

### A. Puzzle Teori
#### 🟢 Puzzle 17.1 — `401` vs `403`
User mengirim JWT valid milik role `CUSTOMER`, tapi memanggil `DELETE /admin/users/5`. Status HTTP yang benar?
<details><summary>✅ Kunci & Pembahasan</summary><strong><code>403 Forbidden</code>!</strong> <code>401</code> = belum terautentikasi (siapa kamu?), <code>403</code> = sudah terautentikasi tapi tidak punya hak akses.</details>

---

### B. Puzzle Coding (TDD di [MiniValidationPuzzle.java](../src/main/java/org/lamz/puzzles/m17_validation_http/MiniValidationPuzzle.java))

Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m17_validation_http.MiniValidationPuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟡 | `validate(Object target)` | <details><summary>💡 Hint</summary>Loop <code>for (Field field : target.getClass().getDeclaredFields())</code> → <code>field.setAccessible(true);</code> → <code>Object val = field.get(target);</code>. Cek ketiga anotasi secara <strong>terpisah</strong> (pakai <code>if</code>, bukan <code>else if</code>!) agar semua pelanggaran terkumpul. Bungkus <code>IllegalAccessException</code> ke <code>RuntimeException</code>.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Hafal HTTP status code utama (`200/201/400/401/403/404/409/429/500`).
- **🥈 Silver:** Semua test di `MiniValidationPuzzleTest` **hijau**!
- **🥇 Gold:** Paham beda Filter vs Interceptor dan kenapa `HttpClient` wajib di-reuse + punya timeout.

Lanjut ke **[18-java-design-pattern-dan-solid.md](18-java-design-pattern-dan-solid.md)** →
