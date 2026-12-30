# 20 — Spring Boot Core, Konfigurasi & Bean Lifecycle (Workshop Produksi)

> **Catatan Cara Baca:** Di modul ini kita bedah **bagaimana Spring Boot menyala dari baris `main()` sampai siap melayani traffic**, cara menulis config yang *fail-fast* (langsung gagal saat startup kalau env var kurang!), membedakan profile `dev/staging/prod`, serta konfigurasi produksi siap pakai.

---

## 1. Dari `main()` sampai Server Tomcat Menyala (5 Langkah)

```java
@SpringBootApplication              // = @Configuration + @EnableAutoConfiguration + @ComponentScan
@ConfigurationPropertiesScan        // otomatis mendaftarkan record @ConfigurationProperties
public class OrderApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderApplication.class, args);
    }
}
```
Apa yang terjadi saat dijalankan?
1. Membaca `application.yml` → `application-{profile}.yml` → env vars OS/K8s → CLI args (prioritas meningkat!).
2. **Component Scan** ke package `OrderApplication` **dan seluruh sub-package di bawahnya** (itulah sebabnya `OrderApplication` wajib di root package!).
3. Menjalankan **Auto-Configuration** (cek `@ConditionalOnClass`, `@ConditionalOnMissingBean`, `@ConditionalOnProperty`). Jalankan dengan `--debug` untuk melihat alasan sebuah bean aktif atau dilewati!
4. Membuat bean singleton (Constructor Injection!) lalu menjalankan `@PostConstruct` / `ApplicationRunner`.
5. Membuka port Tomcat (`server.port: 8080`) dan mulai menerima HTTP request.

---

## 2. Cara Membuat Konfigurasi Type-Safe (`@ConfigurationProperties`)

Daripada menyebar `@Value("${app.payment.api-key}")` di 8 file berbeda (rawan typo & baru error saat method dipanggil):

**Langkah 1 — Buat `record` tervalidasi:**
```java
@Validated
@ConfigurationProperties(prefix = "app.payment")
public record PaymentProperties(
    @NotBlank String baseUrl,
    @NotBlank String apiKey,
    @DurationMin(seconds = 1) Duration connectTimeout,
    @DurationMin(seconds = 1) Duration readTimeout
) {}
```

**Langkah 2 — Isi di `application.yml` (relaxed binding: `base-url` ↔ `baseUrl` ↔ env `APP_PAYMENT_BASE_URL`!):**
```yaml
app:
  payment:
    base-url: ${PAYMENT_BASE_URL:https://sandbox.example.com}
    api-key: ${PAYMENT_API_KEY}        # WAJIB diset dari env/Secret Manager!
    connect-timeout: 3s
    read-timeout: 5s
```

**Langkah 3 — Suntik lewat constructor seperti bean biasa:**
```java
@Service
public class PaymentClient {
    private final PaymentProperties props;

    public PaymentClient(PaymentProperties props) {
        this.props = props;
    }
}
```
Kalau ops lupa mengisi `PAYMENT_API_KEY` di Kubernetes, aplikasi **langsung menolak start dengan pesan jelas**!

---

## 3. Cara Mengaktifkan Profile Lokal vs Production
- **Lokal (`application-dev.yml`):** boleh nyalakan `DEBUG` log & `spring.jpa.show-sql: true`.
- **Produksi (`application-prod.yml`):** jalankan dengan `SPRING_PROFILES_ACTIVE=prod` — pastikan `open-in-view: false`, `ddl-auto: validate`, `shutdown: graceful`, dan Actuator terbatas!

### Template `application.yml` Produksi Siap Pakai
```yaml
spring:
  application:
    name: order-service
  threads:
    virtual:
      enabled: true                  # Java 21 Virtual Threads
  lifecycle:
    timeout-per-shutdown-phase: 25s  # K8s terminationGracePeriodSeconds harus > 25s (mis. 30s)!
  datasource:
    url: ${DB_URL}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    hikari:
      maximum-pool-size: ${DB_POOL_SIZE:10}
      connection-timeout: 5000
      leak-detection-threshold: 10000
  jpa:
    open-in-view: false
    hibernate:
      ddl-auto: validate             # WAJIB validate! Perubahan skema hanya via Flyway!
  flyway:
    enabled: true

server:
  port: 8080
  shutdown: graceful                 # selesaikan request yang sedang berjalan sebelum pod mati!
  tomcat:
    connection-timeout: 5s

management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus  # HARAM expose `env`, `heapdump`, `beans` ke publik!
  endpoint:
    health:
      probes:
        enabled: true                # /actuator/health/liveness & /readiness
```

---

## 4. Bean Scope (Kenapa Default Selalu `singleton`?)
- **`singleton` (default):** 1 instance untuk seluruh aplikasi → **wajib stateless!**
- **`prototype`:** instance baru setiap kali diminta (jarang dipakai di web backend).
- **`request` / `session`:** 1 instance per HTTP request/session (biasanya cukup pakai variabel lokal atau `MDC`).

---

## 5. Catatan Senior: 3 War Stories Konfigurasi
1. **Deploy memutus transaksi user:** `server.shutdown` masih `immediate` → selalu aktifkan `graceful`!
2. **Secret bocor lewat `/actuator/env` / `/actuator/heapdump`:** Jangan pernah set `exposure.include: "*"`!
3. **`@SpringBootApplication` salah taruh package:** Letakkan di root package (`com.kantor.order`), bukan di `com.kantor.order.config`.

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa membaca urutan prioritas `application.yml` vs profile vs env var.
- **🥈 Silver:** Bisa membuat `@ConfigurationProperties` `record` + `@Validated` dan menggunakan `--debug`.
- **🥇 Gold:** Paham `graceful shutdown`, keamanan `/actuator`, `open-in-view: false`, dan `ddl-auto: validate`.

Lanjut ke **[21-rest-api-jpa-hibernate-dan-sql.md](21-rest-api-jpa-hibernate-dan-sql.md)** →
