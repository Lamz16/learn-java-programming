# 22 — Spring Security, Resilience & On-Call Runbook Jam 02:00 Pagi

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥇 Senior / Expert Field Manual (Pegangan Jaga On-Call!)
- **Prasyarat:** Modul 13 (Logging/MDC), 14 (DB), 15 (Threads), 17 (HTTP), 20–21
- **Puzzle Pendamping:** [ProductionReliabilityPuzzle.java](../src/main/java/org/lamz/puzzles/m20_production/ProductionReliabilityPuzzle.java) (`TokenBucketRateLimiter`)
- **Estimasi Waktu:** 4 jam + **simpan sebagai buku saku saat jaga on-call!**

---

## 1. Spring Security & 5 Celah Keamanan API Paling Sering Terjadi

### Template `SecurityFilterChain` Stateless JWT (Spring Security 6+)
```java
@Bean
SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http
        .csrf(csrf -> csrf.disable()) // aman HANYA untuk API stateless berbasis Bearer JWT (bukan cookie session!)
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

### 5 Celah Wajib Audit di Setiap PR!
1. **BOLA / IDOR (OWASP API #1 — Paling Sering Terjadi!):** Endpoint `GET /api/v1/orders/{orderId}` mengecek user sudah login (`@Authenticated`), tapi **lupa mengecek `order.userId == currentUser.id`!** User A tinggal mengganti ID di URL untuk membaca order User B!
   - **Fix:** Selalu filter kepemilikan di query repository: `findByIdAndUserId(orderId, currentUserId)`.
2. **Mass Assignment:** Meng-bind `@RequestBody OrderEntity` langsung ke DB sehingga user bisa mengirim JSON `{"role":"ADMIN"}` atau `{"price":1}`! **Selalu pakai `record` DTO** yang hanya berisi field yang diizinkan.
3. **Password Hashing:** Wajib **BCrypt** atau **Argon2** (`PasswordEncoder`). **Haram** MD5 / SHA-1 / SHA-256 polos!
4. **JWT Traps:** Selalu validasi `exp`, `iss`, `aud`, **algoritma eksplisit** (tolak `alg: none`!), simpan secret di Vault/KMS (bukan di Git), dan masa berlaku access token pendek (15 menit) + refresh token rotation.
5. **CORS:** Jangan kombinasi `allowedOrigins("*")` + `allowCredentials(true)`. Daftarkan origin frontend secara eksplisit!

---

## 2. Distributed Resilience (Agar 1 Service Mati Tidak Menyeret Semua!)

| Pertahanan | Tujuan | Standar Praktis |
| :--- | :--- | :--- |
| **Timeouts** | Cegah thread menggantung selamanya | Connect 2–3s, Read 3–5s, DB query timeout 5–10s |
| **Rate Limiting** | Lindungi API dari bot/spike traffic | Token Bucket per user/IP (Redis / Bucket4j) → balas `429` + `Retry-After` |
| **Retry** | Pulihkan gangguan jaringan sesaat | Hanya untuk **idempotent**, maks 2–3x, **exponential backoff + jitter** |
| **Circuit Breaker** | Berhenti memukul upstream yang sedang down | Resilience4j (trip saat error rate > 50%) → fail fast / fallback |
| **Bulkhead** | Isolasi pool agar 1 partner lambat tak memakan semua thread | Executor/semaphore terpisah per partner eksternal |
| **Transactional Outbox** | Pastikan event DB ↔ Kafka tidak pernah hilang | Simpan event di tabel DB dalam transaksi yang sama (Modul 18!) |

---

## 3. Docker Multi-Stage & Metrik Penting di Grafana

```dockerfile
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app
COPY . .
RUN ./gradlew bootJar -x test --no-daemon

FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S app && adduser -S app -G app
USER app                                          # JANGAN jalankan sebagai root!
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-Duser.timezone=UTC", "-jar", "app.jar"]
```
*(Perhatikan **`-XX:MaxRAMPercentage=75.0`**! Tanpa ini atau dengan `-Xmx` terlalu besar, JVM mengabaikan sisa memori non-heap seperti Metaspace/thread stack/direct buffer dan pod kena `OOMKilled`!)*

**4 Golden Signals wajib dipantau di Grafana:**
1. **Latency** (`p95`, `p99` — jangan hanya rata-rata!)
2. **Traffic** (RPS per endpoint)
3. **Errors** (`5xx` rate — pisahkan dari `4xx`!)
4. **Saturation** (CPU, Heap/GC pause, **`hikaricp_connections_pending` > 0** = bahaya!)

---

## 4. 🚨 Real On-Call Runbook Jam 02:00 Pagi (Simpan & Cetak!)

**Aturan Pertama Saat Alert Bunyi:** *Stop the bleeding first, investigate root cause second!*

| Gejala / Alert | Langkah Triage 5 Menit Pertama | Tindakan Cepat / Mitigasi |
| :--- | :--- | :--- |
| **Spike `5xx` tepat setelah deploy** | Cek waktu mulai error vs timestamp rilis CI/CD + `X-Trace-Id` log terbaru | **Rollback image Docker immediately!** Jangan debug live di prod sambil user gagal bayar. |
| **`HikariPool - Connection is not available`** | Cek `hikaricp_connections_active`, `pending`, dan query **`pg_stat_activity`** | Cari transaksi `idle in transaction` atau query macet; jika darurat & terkonfirmasi non-destruktif, terminate PID blocking (`pg_terminate_backend`) & cek apakah ada HTTP call lambat di dalam `@Transactional`. |
| **Pod `OOMKilled` (Exit Code 137)** | Cek grafik Heap vs container memory limit + apakah ada job/export/upload besar saat kejadian | Naikkan memory limit sementara agar service stabil, cek `-XX:MaxRAMPercentage=75.0`, cari `findAll()`, unbounded `Map` cache, atau byte array file besar. |
| **CPU 100% & Latency Melonjak** | Cek endpoint teratas di Grafana + `EXPLAIN ANALYZE` query + ambil `jcmd <PID> Thread.print` | Cari `Seq Scan` DB, regex ReDoS, infinite loop, GC thrashing, atau `ArrayList.contains()` O(n²). |
| **Webhook Payment Banjir / Duplikat** | Cek apakah status order tetap konsisten (idempotency aktif?) | Aktifkan rate limit sementara di gateway, pastikan endpoint membalas `200 OK` cepat & proses async via queue/outbox. |
| **User Komplain Saldo Terdebet 2x** | Cek tabel `idempotency_keys` & `wallet_ledger` untuk `orderId`/`userId` tersebut | **Jangan edit angka saldo manual tanpa jejak!** Buat *reversal/refund ledger entry* baru + tulis post-mortem + regression test! |

### Template Post-Mortem (Blameless!)
Setelah insiden selesai, selalu tulis 1 halaman singkat:
1. **Ringkasan & Dampak** (jam mulai–selesai, berapa user/transaksi terdampak)
2. **Timeline** (alert masuk → aksi → pulih)
3. **Root Cause (5 Whys)**
4. **Action Items** (regression test, alert baru, timeout/index/config fix, PIC & deadline!)

---

## 👴 Pesan Penutup dari Senior
> Kamu tidak harus tahu segalanya hari ini. Tidak ada engineer senior yang tidak pernah bikin bug di production — bedanya, senior yang baik **memasang jaring pengaman** (validasi, timeout, transaksi atomic, idempotency, unit test, log terstruktur, rollback cepat), **tenang saat jam 02:00 pagi**, dan **memastikan bug yang sama tidak pernah terjadi dua kali**.
>
> Sistem ini sekarang di tanganmu. Jaga baik-baik! 🚀
