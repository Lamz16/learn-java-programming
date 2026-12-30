# 22 — Spring Security, Resilience, Docker & On-Call Runbook Jam 02:00 Pagi

> **Catatan Cara Baca:** Modul penutup sekaligus **buku saku jaga on-call**: belajar membuat **`TokenBucketRateLimiter`** dari nol (matching puzzle!), memahami konfigurasi **Spring Security 6+**, 5 celah keamanan API paling fatal, Dockerfile produksi, dan **playbook triage jam 02:00 pagi**!

---

## 1. Walkthrough: Membangun **`TokenBucketRateLimiter`** (Cara Kerja Rate Limiting!)

Bayangkan sebuah **ember** yang mampu menampung maksimal `capacity` (mis. `2`) koin/token:
- Setiap request masuk butuh mengambil **1 koin**.
- Jika ember ada `>= 1` koin → kurangi 1, izinkan request (**`true`**, HTTP `200`).
- Jika ember kosong → tolak request (**`false`**, HTTP `429 Too Many Requests` + `Retry-After`).
- Setiap `refillInterval` berlalu (mis. 10 detik), ember **diisi ulang** (tidak pernah melebihi `capacity`!).

**Implementasi deterministik (pakai `Clock` — tanpa `Thread.sleep()`!):**
```java
public static final class TokenBucketRateLimiter {
    private final int capacity;
    private final Duration refillInterval;
    private final Clock clock;
    private int tokens;
    private Instant lastRefillAt;

    public TokenBucketRateLimiter(int capacity, Duration refillInterval, Clock clock) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity harus > 0: " + capacity);
        if (refillInterval == null || refillInterval.isZero() || refillInterval.isNegative()) {
            throw new IllegalArgumentException("refillInterval harus positif");
        }
        this.capacity = capacity;
        this.refillInterval = refillInterval;
        this.clock = Objects.requireNonNull(clock, "clock wajib diisi");
        this.tokens = capacity;             // mulai penuh!
        this.lastRefillAt = clock.instant();
    }

    public synchronized boolean tryAcquire() {
        refillIfDue();
        if (tokens > 0) {
            tokens--;
            return true;
        }
        return false;
    }

    private void refillIfDue() {
        Instant now = clock.instant();
        Duration elapsed = Duration.between(lastRefillAt, now);
        long intervalsPassed = elapsed.toNanos() / refillInterval.toNanos();
        if (intervalsPassed > 0) {
            tokens = (int) Math.min(capacity, (long) tokens + intervalsPassed);
            // Geser lastRefillAt sesuai kelipatan penuh agar sisa waktu tidak terbuang!
            lastRefillAt = lastRefillAt.plus(refillInterval.multipliedBy(intervalsPassed));
        }
    }
}
```
Trace test: `capacity = 2`, `refillInterval = 10s`:
- `t=0s`: ambil 1 (`tokens=1`, `true`) → ambil 2 (`tokens=0`, `true`) → ambil 3 (`false`!).
- `t=5s`: `5s / 10s = 0` interval → belum refill → `false`!
- `t=10s`: `10s / 10s = 1` interval → `tokens` naik jadi `1` → `tryAcquire()` = **`true`**, `tokens` jadi `0` → panggil lagi **`false`**!

*(Di produksi multi-pod Kubernetes, state bucket disimpan di **Redis** memakai library seperti Bucket4j atau Lua script atomic!)*

---

## 2. Spring Security 6+ Stateless JWT & 5 Celah API Paling Fatal

```java
@Bean
SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http
        .csrf(csrf -> csrf.disable()) // aman HANYA untuk API stateless Bearer JWT (bukan cookie session!)
        .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/actuator/health/**", "/api/v1/auth/**").permitAll()
            .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
            .anyRequest().authenticated()
        )
        .oauth2ResourceServer(oauth -> oauth.jwt(Customizer.withDefaults()))
        .build();
}
```
**Checklist Keamanan Wajib di Setiap PR:**
1. **BOLA / IDOR (OWASP API #1):** Pastikan bukan cuma *sudah login*, tapi **pemilik datanya benar** (`findByIdAndUserId(orderId, currentUserId)`!).
2. **Mass Assignment:** Jangan bind `@RequestBody` langsung ke `@Entity` — selalu pakai `record` DTO.
3. **Password Hashing:** Wajib **BCrypt** / **Argon2** (`PasswordEncoder`), haram MD5/SHA-256 polos.
4. **JWT:** Validasi `exp`, `iss`, `aud`, **algoritma eksplisit**, access token pendek (~15 menit) + refresh token rotation.
5. **CORS:** Haram kombinasi `allowedOrigins("*")` + `allowCredentials(true)`.

---

## 3. Resilience Stack & Docker Multi-Stage Produksi

**Lapisan pertahanan:** Timeouts (connect 2–3s, read 3–5s) → Rate Limiter → Retry (hanya idempotent, backoff + jitter) → Circuit Breaker (Resilience4j) → Bulkhead → Transactional Outbox.

```dockerfile
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app
COPY . .
RUN ./gradlew bootJar -x test --no-daemon

FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S app && adduser -S app -G app
USER app
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-Duser.timezone=UTC", "-jar", "app.jar"]
```

**4 Golden Signals di Grafana:** `Latency (p95/p99)`, `Traffic (RPS)`, `Errors (5xx rate)`, `Saturation (CPU, Heap/GC, hikaricp_connections_pending > 0)`.

---

## 4. 🚨 On-Call Runbook Jam 02:00 Pagi (*Stop the Bleeding First!*)

| Gejala / Alert | Triage 5 Menit Pertama | Mitigasi Cepat |
| :--- | :--- | :--- |
| **`5xx` melonjak tepat pasca deploy** | Bandingkan waktu mulai alert vs timestamp deploy CI/CD + cek log `X-Trace-Id` | **Rollback image Docker segera!** Investigasi belakangan di staging. |
| **`HikariPool - Connection is not available`** | Cek `hikaricp_connections_active`, `pending`, dan **`pg_stat_activity`** | Temukan query macet / `idle in transaction`; cek apakah ada HTTP call lambat di dalam `@Transactional`. |
| **Pod `OOMKilled` (exit code `137`)** | Cek grafik Heap vs limit container + job/export besar saat kejadian | Cek `-XX:MaxRAMPercentage=75.0`, cari `findAll()`, unbounded `Map` cache, atau byte array file besar. |
| **CPU 100% & Latency Tinggi** | Cek endpoint teratas + `EXPLAIN ANALYZE` + `jcmd <PID> Thread.print` | Cari `Seq Scan`, regex ReDoS, loop `O(n²)`, atau GC thrashing. |
| **Saldo Terdebet 2x** | Cek tabel `idempotency_keys` & `wallet_ledger` | **Jangan edit saldo manual!** Buat *reversal ledger entry* baru + post-mortem + regression test! |

**Post-Mortem Blameless (1 halaman pasca-insiden):** Ringkasan & dampak → Timeline → Root Cause (*5 Whys*) → Action Items (regression test, timeout/index/alert, PIC & deadline).

---

## 5. Puzzle Coding (Bagian Modul 22): [ProductionReliabilityPuzzle.java](../src/main/java/org/lamz/puzzles/m20_production/ProductionReliabilityPuzzle.java)
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m20_production.ProductionReliabilityPuzzleTest"`

| Tingkat | Bagian | Hint |
| :---: | :--- | :--- |
| 🟡 | `TokenBucketRateLimiter` | <details><summary>💡 Hint</summary>Lihat walkthrough lengkap &amp; trace di Bagian 1!</details> |

---

## 👴 Penutup dari Senior
> Kamu sekarang punya **peta lengkap dari `public static void main` sampai jaga on-call jam 02:00 pagi**. Kerjakan puzzle-nya satu per satu, jangan lewatkan warm-up, selalu tulis pesan error & test yang jelas, dan catat setiap insiden nyata sebagai pelajaran permanen.
>
> Sistem ini sekarang di tanganmu. Jaga baik-baik! 🚀
