# 20 — Spring Boot Core, Konfigurasi & Bean Lifecycle

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥇 Senior Field Manual (Wajib untuk Harian Kantor)
- **Prasyarat:** Modul 11 (Maven/Gradle), 16 (Reflection & Proxy), 19 (Bridge)
- **Estimasi Waktu:** 3–4 jam
- **Target Terukur:** Paham cara Spring Boot melakukan *auto-configuration*, memvalidasi config dengan `@ConfigurationProperties`, memisahkan profile `dev/staging/prod`, mengelola secret secara aman, dan mengaktifkan *graceful shutdown* agar deploy tidak memutus transaksi user.

> **👴 Pesan Senior:** 40% insiden pasca-deploy di Spring Boot bukan disebabkan logika bisnis, melainkan **salah konfigurasi environment variable**, `spring.profiles.active` keliru, atau server dimatikan mendadak saat transaksi masih berjalan di tengah!

---

## 1. Bagaimana Spring Boot "Menyala" (Tanpa Sihir!)

Saat `SpringApplication.run(App.class, args)` dipanggil:
1. Membaca `application.yml` + `application-{profile}.yml` + environment variables (`ENV` menimpa YAML!).
2. Melakukan **Component Scan** dari package class `@SpringBootApplication` ke sub-package di bawahnya (memakai Reflection — Modul 16!).
3. Menjalankan **Auto-Configuration** (`@ConditionalOnClass`, `@ConditionalOnMissingBean`, `@ConditionalOnProperty`).
   - *Trik debugging saat bingung kenapa sebuah bean aktif/tidak:* jalankan dengan flag **`--debug`** untuk mencetak **`CONDITIONS EVALUATION REPORT`**!
4. Menginstansiasi & menyuntik bean singleton (Constructor Injection!) lalu menjalankan hook `@PostConstruct` / `ApplicationRunner`.
5. Membuka port Tomcat (`server.port`) dan siap menerima traffic.

### Urutan Prioritas Konfigurasi (Yang Bawah Menang!)
1. `application.yml` (default umum di repo)
2. `application-{profile}.yml` (mis. `application-prod.yml`)
3. Environment variable OS / Kubernetes (`SPRING_DATASOURCE_URL`, `APP_PAYMENT_TIMEOUT_MS`)
4. Command-line args (`--server.port=8081`)

> **Konvensi Relaxed Binding:** `app.payment.base-url` di YAML otomatis dipetakan ke env var **`APP_PAYMENT_BASE_URL`**.

---

## 2. Jangan Pakai `@Value` Tersebar! Pakai `@ConfigurationProperties` + `@Validated`

```java
// ✅ STANDAR SENIOR: type-safe, tervalidasi SAAT STARTUP (fail fast!), mudah di-mock di test!
@Validated
@ConfigurationProperties(prefix = "app.payment")
public record PaymentProperties(
    @NotBlank String baseUrl,
    @NotBlank String apiKey,
    @DurationMin(seconds = 1) Duration connectTimeout,
    @DurationMin(seconds = 1) Duration readTimeout
) {}
```
Aktifkan di `@SpringBootApplication` atau `@Configuration` dengan **`@ConfigurationPropertiesScan`**.
- **Kenapa lebih baik daripada `@Value("${app.payment.api-key}")`?** Jika ops lupa mengisi `APP_PAYMENT_API_KEY` di Kubernetes, aplikasi **langsung menolak start dengan pesan jelas**, bukan crash jam 3 pagi saat user pertama kali bayar!

---

## 3. Template `application.yml` Produksi yang Sehat

```yaml
spring:
  application:
    name: order-service
  threads:
    virtual:
      enabled: true               # Java 21 Virtual Threads!
  lifecycle:
    timeout-per-shutdown-phase: 25s
  datasource:
    url: ${DB_URL}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}      # WAJIB dari env/Secret Manager, HARAM di-commit ke Git!
    hikari:
      maximum-pool-size: ${DB_POOL_SIZE:10}
      connection-timeout: 5000
      leak-detection-threshold: 10000
  jpa:
    open-in-view: false           # WAJIB false! Cegah query DB diam-diam saat JSON serialize
    hibernate:
      ddl-auto: validate          # WAJIB validate di prod! Migrasi pakai Flyway!
  flyway:
    enabled: true

server:
  port: 8080
  shutdown: graceful              # Selesaikan request yang sedang jalan sebelum pod mati!
  tomcat:
    connection-timeout: 5s

management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus   # JANGAN expose `env`, `heapdump`, `beans` ke publik!
  endpoint:
    health:
      probes:
        enabled: true             # aktifkan /actuator/health/liveness & /readiness
```

---

## 4. 💀 War Stories Konfigurasi Spring Boot

### War Story #1 — Pod Restart Memutus Ratusan Transaksi Setiap Kali Deploy!
- **Root Cause:** `server.shutdown` masih default `immediate`! Begitu Kubernetes mengirim `SIGTERM`, Tomcat langsung membunuh thread request yang sedang memproses pembayaran.
- **Fix:** Set `server.shutdown: graceful` + `spring.lifecycle.timeout-per-shutdown-phase: 25s` dan pastikan Kubernetes `terminationGracePeriodSeconds: 30` (> 25s!).

### War Story #2 — Secret & Config Bocor Lewat `/actuator/env`!
- **Root Cause:** Developer menyetel `management.endpoints.web.exposure.include: "*"` saat debugging lalu lupa menghapusnya di production. Siapa pun dari internet bisa mengunduh heap dump (`heapdump`) & environment app!
- **Fix:** Hanya expose `health,info,prometheus` (dan idealnya di port internal `management.server.port: 9090` yang tidak dibuka ke Ingress publik!).

### War Story #3 — `@SpringBootApplication` Gagal Menemukan `@Service`
- **Root Cause:** `Application.java` ada di `com.kantor.order.app`, sementara `OrderService` ada di `com.kantor.order.service` (saudara, bukan sub-package!).
- **Fix:** Selalu taruh class `@SpringBootApplication` di **root package** (`com.kantor.order`).

---

## 5. Checklist Kesiapan Modul 20
- [ ] Saya selalu memakai `@ConfigurationProperties` (`record` + `@Validated`) daripada `@Value` tersebar.
- [ ] Saya tahu cara debugging auto-config memakai `--debug`.
- [ ] Saya tidak pernah menaruh secret di Git atau meng-expose `/actuator/*` ke publik.
- [ ] `open-in-view: false`, `ddl-auto: validate`, dan `shutdown: graceful` selalu aktif di production.

Lanjut ke **[21-rest-api-jpa-hibernate-dan-sql.md](21-rest-api-jpa-hibernate-dan-sql.md)** →
