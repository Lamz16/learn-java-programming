# 19 — Bridge ke Spring Boot & Playbook Menggantikan Senior

> Selamat! Jika kamu sudah sampai di sini dan puzzle Modul 01–18 sudah hijau, kamu **sudah melewati fondasi yang membedakan "penghafal anotasi" dari "Backend Engineer sesungguhnya"**.

## 1. Peta Lengkap: Fondasi Java → Spring Boot Production

| Komponen Spring Boot | Konsep Java yang Sudah Kamu Kuasai |
| :--- | :--- |
| IoC Container & `@Service` / `@Bean` | Modul 02 (OOP), 16 (Reflection & Mini DI Container!), 18 (DI/DIP) |
| Constructor Injection | Modul 02 (OOP), 16 (Reflection), 12 (Unit Test tanpa container!) |
| `@RestController` & DTO | Modul 04 (Generics), 10 (`record` & `sealed`), 17 (HTTP/Servlet) |
| `@Valid` & `@RestControllerAdvice` | Modul 02 (Custom `RuntimeException`), 17 (Mini Annotation Validator!) |
| `@Transactional` & HikariCP | Modul 14 (JDBC, Pool, ACID, Lost Update), 16 (AOP Proxy & self-invocation!) |
| Spring Data JPA (`JpaRepository<T, ID>`) | Modul 04 (Generics), 03 (`Optional`), 05 (`equals`/`hashCode`), 14 (SQL/N+1) |
| `@Async`, `@Scheduled`, Virtual Threads | Modul 15 (`ExecutorService`, `CompletableFuture`, race condition, deadlock) |
| `SLF4J` + `Logback` + `MDC` | Modul 13 (Structured logging, correlation ID, masking secret) |
| `pom.xml` / `build.gradle.kts` Starters | Modul 11 (Dependency scope, BOM, transitive conflict debugging) |
| `@WebMvcTest`, `@DataJpaTest`, Mockito | Modul 12 (AAA, Test Doubles, Edge Cases, `Clock` injection) |
| Spring Security Filter Chain | Modul 06 (Lambda DSL), 17 (Servlet Filter, 401 vs 403) |

---

## 2. Arsitektur Feature Spring Boot yang Bersih (Blueprint Standar)

```
com.perusahaan.order/
├── controller/     # Thin HTTP layer: @Valid DTO, map ke HTTP status, ZERO business logic!
│   └── OrderController.java
├── dto/            # Java record untuk Request & Response (jangan expose @Entity JPA langsung!)
│   ├── CreateOrderRequest.java
│   └── OrderResponse.java
├── service/        # Orchestration & business rules, @Transactional ditaruh di sini
│   ├── OrderService.java
│   └── OrderPricePolicy.java
├── repository/     # Spring Data JpaRepository / JdbcClient
│   └── OrderRepository.java
├── entity/         # @Entity JPA (bukan record!), @Version untuk optimistic locking
│   └── OrderEntity.java
├── client/         # HTTP client keluar (RestClient/WebClient dengan timeout!)
│   └── PaymentGatewayClient.java
└── exception/      # Business RuntimeException + Global @RestControllerAdvice (ProblemDetail)
```

---

## 3. 10 Kebiasaan Senior yang Wajib Kamu Kuasai Sebelum Handover

1. **Jangan pernah expose `@Entity` langsung ke JSON response** (risiko kebocoran field sensitif, `LazyInitializationException`, dan infinite JSON recursion). Selalu map ke `record` DTO!
2. **Aktifkan `spring.jpa.open-in-view=false`** (mencegah query DB diam-diam di layer serialization HTTP dan connection pool exhaustion).
3. **Kenali dan basmi N+1 Query** di Hibernate (gunakan `JOIN FETCH`, `@EntityGraph`, atau query projection DTO).
4. **Selalu pakai migration tool** (Flyway / Liquibase) — **JANGAN** pakai `ddl-auto=update` di production!
5. **Pahami Idempotency**: Untuk endpoint pembayaran/order, gunakan `Idempotency-Key` + unique constraint DB agar double-click/retry jaringan tidak mendebet saldo 2 kali!
6. **Eksternal call (HTTP/Kafka/Email) di luar `@Transactional`**, atau gunakan pola **Transactional Outbox** jika butuh konsistensi event!
7. **Always set timeouts**: DB query timeout, Hikari connection timeout, HTTP client connect + read timeout!
8. **Graceful shutdown & health check** (`/actuator/health/liveness` & `/actuator/health/readiness`) di Kubernetes/Docker.
9. **Observability**: Correlation ID (`traceId`) di MDC, metrics error rate & latency p95/p99 (Micrometer/Prometheus).
10. **Tulis log yang aman & berguna**: Tidak ada token/password/PIN di log; log sekali di boundary dengan konteks (`orderId`, `userId`).

---

## 4. Checklist Handover dari Senior (Tanyakan Ini Sebelum Beliau Pergi!)

Bawa checklist ini saat sesi *knowledge transfer (KT)* dengan senior kamu:

### Arsitektur & Repo
- [ ] Diagram alur request dari Gateway → Service A → Service B → DB / Cache / Queue.
- [ ] Daftar semua repository, branch strategy, dan cara menjalankan project di local (Docker Compose / env vars).
- [ ] Daftar third-party integration (payment gateway, SMS/WA, S3, webhook callback) dan cara tes sandbox-nya.

### Database & Operasional
- [ ] Cara migrasi schema DB dijalankan (Flyway/Liquibase/manual?) dan aturan zero-downtime migration.
- [ ] Tabel paling besar/kritis, index penting, dan query yang pernah bikin insiden lambat.
- [ ] Job `@Scheduled` / cron / worker queue apa saja yang berjalan (terutama transaksi harian & rekonsiliasi!).

### Insiden & Security
- [ ] **Top 5 bug/insiden paling sering terjadi** selama 6–12 bulan terakhir dan runbook penanganannya.
- [ ] Lokasi dashboard monitoring, log (Kibana/Loki/Datadog), alerting, dan credential/secret manager (Vault/AWS Secrets).
- [ ] Proses CI/CD, deploy ke staging/prod, serta **cara rollback cepat** jika deploy gagal!

---

## 5. Proyek Mini Capstone (Penutup Roadmap Java → Spring Boot)

Setelah seluruh puzzle di repo ini selesai, bangun 1 mini-service **Wallet & Order API** memakai Spring Boot 3.x + Java 21 + PostgreSQL (Docker) + Flyway + JUnit/Testcontainers yang mencakup:
1. `POST /api/v1/wallets/transfer` dengan **Idempotency-Key**, validasi `@Valid` pada `record` DTO, dan **atomic balance update** (uji dengan 10 request konkuren sekaligus!).
2. Global `@RestControllerAdvice` mengembalikan RFC 9457 `ProblemDetail` + `traceId` dari MDC Filter.
3. Unit test service (`Clock` injected + Mockito/Fake) + 1 integration test DB nyata.
4. Actuator health check + Dockerfile multi-stage build.

Kalau kamu bisa membuat dan menjelaskan setiap baris mini-service tersebut, **kamu siap melangkah percaya diri menggantikan senior sebagai Backend Engineer Java Spring Boot!** 🚀
