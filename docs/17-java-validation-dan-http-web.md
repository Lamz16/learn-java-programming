# 17 — Java Validation, HTTP Client & Konsep Web Servlet

> **Puzzle Coding**: [MiniValidationPuzzle.java](../src/main/java/org/lamz/puzzles/m17_validation_http/MiniValidationPuzzle.java) · **Test**: [MiniValidationPuzzleTest.java](../src/test/java/org/lamz/puzzles/m17_validation_http/MiniValidationPuzzleTest.java)

## 1. Tujuan & Relevansi Spring Boot
Di dunia REST API Spring Boot, hampir setiap endpoint punya siklus:
1. HTTP Request masuk ke **Servlet Container (Tomcat)** → melewati **Filter Chain** (CORS, Auth, Trace ID).
2. **`DispatcherServlet`** merutekan ke `@RestController`.
3. JSON diubah menjadi DTO (`record`) → divalidasi dengan **Jakarta Bean Validation** (`@Valid`, `@NotBlank`, `@Min`, `@Email`).
4. Service kadang memanggil API microservice lain memakai **HTTP Client** (dengan timeout!).

---

## 2. Java Validation (Jakarta Bean Validation Concepts)

Di Spring Boot, cukup tambahkan `spring-boot-starter-validation`:
```java
public record RegisterRequest(
    @NotBlank(message = "nama wajib diisi") String name,
    @NotBlank @Email String email,
    @Size(min = 8, max = 72) String password
) {}

@PostMapping("/register")
public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest req) { ... }
```
Di balik layar, Hibernate Validator menggunakan **Reflection** (Modul 16!) untuk membaca anotasi pada field/getter, lalu mengumpulkan semua pelanggaran (*violations*) menjadi objek `Map<field, message>` — yang biasanya diformat menjadi response `400 Bad Request` di `@RestControllerAdvice`!

**Catatan Penting**:
- Validasi di Controller (`@Valid`) = validasi *format input API*.
- Validasi di Domain/Service = validasi *aturan bisnis* (misal "saldo cukup", "email belum terdaftar", "status order masih PENDING").

---

## 3. Java Modern HTTP Client (`java.net.http.HttpClient`, Java 11+)

Pengganti `HttpURLConnection` yang kuno. Mendukung HTTP/2, sync & async (`CompletableFuture`), dan sudah jadi basis di banyak client modern (termasuk `RestClient` Spring):
```java
private final HttpClient client = HttpClient.newBuilder()
    .connectTimeout(Duration.ofSeconds(3)) // WAJIB set connect timeout!
    .build();

HttpRequest req = HttpRequest.newBuilder()
    .uri(URI.create("https://api.example.com/v1/rates"))
    .timeout(Duration.ofSeconds(5)) // WAJIB set request timeout!
    .header("Accept", "application/json")
    .GET()
    .build();

HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
```
**Aturan Senior**:
- **Reuse** 1 instance `HttpClient` (thread-safe & punya connection pool internal), jangan buat baru setiap request!
- **SELALU** set `connectTimeout` dan request `timeout`! Tanpa timeout, server pihak ketiga yang macet akan menggantung thread Tomcat selamanya (*cascading failure*).

---

## 4. Arsitektur Servlet & Filter Chain (Di Balik Spring MVC)

```mermaid
flowchart LR
    REQ["HTTP Request"] --> F1["Filter 1 (TraceId / MDC)"]
    F1 --> F2["Filter 2 (Spring Security)"]
    F2 --> DS["DispatcherServlet"]
    DS --> IC["HandlerInterceptor"]
    IC --> CTRL["@RestController"]
```
- **Servlet Filter** berada di level Jakarta Servlet (sebelum masuk Spring MVC) → cocok untuk `MDC` logging, CORS, dan Spring Security.
- **HandlerInterceptor** berada di level Spring MVC (punya akses ke handler method / anotasi controller).
- **HTTP Status Code wajib akurat**:
  - `200 OK`, `201 Created`, `204 No Content`
  - `400 Bad Request` (validasi gagal), `401 Unauthorized` (belum login/token invalid), `403 Forbidden` (login tapi tidak punya akses), `404 Not Found`, `409 Conflict` (duplicate data / optimistic lock), `422 Unprocessable Entity` (business rule gagal), `429 Too Many Requests`
  - `500 Internal Server Error`, `502/503/504` (masalah upstream/gateway)

---

## 5. Puzzle Pemahaman

### Puzzle 17.1 — `401` vs `403`
User sudah mengirim JWT token yang **valid & belum expired**, tapi mencoba mengakses endpoint `DELETE /admin/users/5` padahal rolenya hanya `CUSTOMER`. Status HTTP mana yang benar?
<details>
<summary>Lihat Kunci & Pembahasan</summary>

**`403 Forbidden`!**
- `401 Unauthorized` = *Authentication* gagal (siapa kamu? belum login / token salah/expired).
- `403 Forbidden` = *Authorization* gagal (saya tahu siapa kamu, tapi kamu tidak punya izin!).
</details>

### Puzzle 17.2 — Bahaya Membuat `HttpClient` di Dalam Method Request
Apa akibatnya jika sebuah endpoint membuat `HttpClient.newHttpClient()` baru setiap kali ada request masuk, dan tidak mengatur timeout?
<details>
<summary>Lihat Kunci & Pembahasan</summary>

1. Tidak ada *connection reuse* (TCP/TLS handshake ulang terus → lambat & boros CPU/socket/file descriptor!).
2. Tanpa timeout, jika upstream hang, thread worker Tomcat ikut hang sampai seluruh server mati (*thread exhaustion*).
</details>

### Puzzle 17.3 — Tantangan Coding (TDD)
Buka [MiniValidationPuzzle.java](../src/main/java/org/lamz/puzzles/m17_validation_http/MiniValidationPuzzle.java) — kamu akan membuat **Mini Annotation Validator** sendiri berbasis Reflection (`@MinVal`, `@MaxLength`, `@Required`) yang mengembalikan daftar `ValidationError(field, message)` persis seperti cara kerja `@Valid` di Spring Boot!
```powershell
.\gradlew.bat test --tests "org.lamz.puzzles.m17_validation_http.MiniValidationPuzzleTest"
```

---

## 6. Checklist Sebelum Lanjut
- [ ] Saya paham gimana `@Valid` bekerja menggunakan Reflection untuk mengumpulkan semua error field sekaligus.
- [ ] Saya selalu mengatur `connectTimeout` dan request `timeout` pada HTTP client serta me-reuse instance-nya.
- [ ] Saya paham bedanya Filter vs Interceptor, dan kapan pakai `400`, `401`, `403`, `404`, `409`, `429`.
- [ ] Semua test di `MiniValidationPuzzleTest` lulus 100%.

Lanjut ke **[18-java-design-pattern-dan-solid.md](18-java-design-pattern-dan-solid.md)** →
