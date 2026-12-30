# 17 — Java Validation, HTTP Client & Konsep Web Servlet (Workshop Lengkap)

> **Catatan Cara Baca:** Setelah mengerti Reflection di Modul 16, di sini kamu langsung melihat **penggunaan nyatanya**: membangun **validator anotasi `@Valid` versi sendiri**, memakai **`HttpClient` Java 21** untuk menembak API lain dengan timeout yang benar, serta memahami jalur lengkap 1 HTTP request dari Tomcat → Filter → `DispatcherServlet` → Controller!
>
> **Puzzle Coding:** [MiniValidationPuzzle.java](../src/main/java/org/lamz/puzzles/m17_validation_http/MiniValidationPuzzle.java) · **Test:** [MiniValidationPuzzleTest.java](../src/test/java/org/lamz/puzzles/m17_validation_http/MiniValidationPuzzleTest.java)

---

## 1. Cara Kerja `@Valid` di Balik Layar (Membangun `validate(Object target)`)

Saat Spring Boot menerima `@Valid @RequestBody RegisterDto dto`, Hibernate Validator menjalankan mekanisme persis seperti ini:

```java
public static List<ValidationError> validate(Object target) {
    List<ValidationError> errors = new ArrayList<>();
    for (Field field : target.getClass().getDeclaredFields()) {
        field.setAccessible(true);
        Object value;
        try {
            value = field.get(target); // ambil nilai field pada objek `target` (bekerja pada record juga!)
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Gagal membaca field: " + field.getName(), e);
        }

        // Penting: pakai `if` terpisah (BUKAN `else if`) agar SEMUA pelanggaran terkumpul sekaligus!
        if (field.isAnnotationPresent(Required.class)) {
            Required ann = field.getAnnotation(Required.class);
            if (value == null || (value instanceof String s && s.isBlank())) {
                errors.add(new ValidationError(field.getName(), ann.message()));
            }
        }
        if (field.isAnnotationPresent(MinVal.class) && value instanceof Number n) {
            MinVal ann = field.getAnnotation(MinVal.class);
            if (n.longValue() < ann.value()) {
                errors.add(new ValidationError(field.getName(), ann.message()));
            }
        }
        if (field.isAnnotationPresent(MaxLength.class) && value instanceof String s) {
            MaxLength ann = field.getAnnotation(MaxLength.class);
            if (s.length() > ann.value()) {
                errors.add(new ValidationError(field.getName(), ann.message()));
            }
        }
    }
    return errors;
}
```
> **Di Spring Boot asli:** cukup tambahkan `spring-boot-starter-validation` dan pasang `@NotBlank`, `@Email`, `@Size`, `@Min`, `@Valid` (jangan lupa `@Valid` di nested DTO/list!).

---

## 2. Cara Memakai `java.net.http.HttpClient` (Java 11–21) dengan Benar

```java
// 1. Buat SATU instance (reuse sebagai @Bean singleton — thread-safe & punya connection pool!)
HttpClient client = HttpClient.newBuilder()
    .connectTimeout(Duration.ofSeconds(3)) // batas waktu koneksi TCP/TLS
    .build();

// 2. Bangun request (GET) — WAJIB pasang timeout per request!
HttpRequest getReq = HttpRequest.newBuilder()
    .uri(URI.create("https://api.example.com/v1/rates"))
    .timeout(Duration.ofSeconds(5))
    .header("Accept", "application/json")
    .GET()
    .build();

// 3. Atau POST dengan JSON body:
HttpRequest postReq = HttpRequest.newBuilder()
    .uri(URI.create("https://api.example.com/v1/orders"))
    .timeout(Duration.ofSeconds(5))
    .header("Content-Type", "application/json")
    .POST(HttpRequest.BodyPublishers.ofString("{\"sku\":\"BOOK-1\"}", StandardCharsets.UTF_8))
    .build();

// 4. Kirim sync (atau sendAsync untuk CompletableFuture!)
HttpResponse<String> response = client.send(getReq, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
int status = response.statusCode();
String body = response.body();
```
*(Di Spring Boot 3.2+, kamu juga akan memakai **`RestClient`** yang membungkus API HTTP secara lebih ergonomis.)*

---

## 3. Perjalanan 1 HTTP Request di Servlet / Spring MVC

```text
HTTP Request
   │
   ▼
[Servlet Filter]           --> Berjalan SEBELUM Spring MVC (MDC traceId, CORS, Security!)
   │
   ▼
[DispatcherServlet]        --> "Resepsionis pusat" yang mencari Controller tujuan sesuai URL & HTTP method
   │
   ▼
[HandlerInterceptor]       --> Hook sebelum/sesudah Controller (bisa lihat anotasi method!)
   │
   ▼
[@RestController]          --> Deserialisasi JSON (Jackson) -> Validasi (@Valid) -> panggil Service!
```

### Kamus Status HTTP Produksi
| Status | Arti Praktis |
| :---: | :--- |
| `200` / `201` / `204` | OK / Created (`POST` buat baru) / No Content (`DELETE`) |
| `400` | Bad Request (validasi format `@Valid` gagal / JSON rusak) |
| **`401`** | Unauthorized (belum login / JWT invalid atau expired) |
| **`403`** | Forbidden (sudah login, tapi role/kepemilikan ditolak!) |
| `404` | Not Found |
| `409` | Conflict (duplikat unik, optimistic lock, `Idempotency-Key` beda payload) |
| `422` | Unprocessable Entity (format valid, aturan bisnis gagal — mis. saldo kurang) |
| `429` | Too Many Requests (rate limit) |
| `500` / `502` / `503` / `504` | Error internal / gateway / overload / upstream timeout |

---

## 4. Puzzle Coding: [MiniValidationPuzzle.java](../src/main/java/org/lamz/puzzles/m17_validation_http/MiniValidationPuzzle.java)
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m17_validation_http.MiniValidationPuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟡 | `validate(Object target)` | <details><summary>💡 Hint</summary>Ikuti walkthrough lengkap di Bagian 1!</details> |

---

## 5. Catatan Senior: War Stories & Keamanan HTTP
1. ***Cascading failure* tanpa timeout:** 1 service lambat menyandera seluruh 200 thread Tomcat service pemanggil! Wajib connect + read timeout + Circuit Breaker.
2. **Jangan retry `POST` pembayaran** kecuali mendukung `Idempotency-Key`! Retry wajib *exponential backoff + jitter*.
3. **Verifikasi signature webhook** (Midtrans/Xendit) memakai `MessageDigest.isEqual(...)` (*constant-time comparison*) agar kebal *timing attack*.

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Hafal HTTP status code utama dan bisa memakai `@Valid` pada DTO.
- **🥈 Silver:** Semua test `MiniValidationPuzzleTest` **hijau** + bisa mengirim HTTP GET/POST dengan timeout.
- **🥇 Gold:** Paham Filter vs Interceptor, *cascading failure*, aturan retry idempotent, dan verifikasi signature webhook.

Lanjut ke **[18-java-design-pattern-dan-solid.md](18-java-design-pattern-dan-solid.md)** →
