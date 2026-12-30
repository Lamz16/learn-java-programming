# 19 — Bridge ke Spring Boot & Playbook Menggantikan Senior

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥇 Senior / Production Readiness
- **Prasyarat:** Minimal 🥈 Silver di Modul 01–18
- **Target Terukur:** Bisa membaca arsitektur project Spring Boot kantor tanpa bingung, memimpin sesi *knowledge transfer (KT)* dengan senior, dan membangun 1 mini-service siap produksi.

---

## 1. Peta Lengkap: Semua Fondasi Java → Spring Boot Production

| Fitur Spring Boot | Kamu Sudah Belajar di... |
| :--- | :--- |
| IoC Container, `@Service`, `@Bean`, Constructor Injection | Modul 02 (OOP), 16 (Mini DI Container!), 18 (DIP) |
| `@RestController` & Request/Response DTO | Modul 04 (Generics), 10 (`record` & `sealed`), 17 (HTTP/Servlet) |
| `@Valid` & `@RestControllerAdvice` (`ProblemDetail`) | Modul 02 (`RuntimeException`), 17 (Mini Annotation Validator!) |
| `@Transactional` & HikariCP | Modul 14 (JDBC, Pool, ACID, Lost Update), 16 (AOP Proxy!) |
| Spring Data JPA (`JpaRepository<T, ID>`) | Modul 04 (Generics), 03 (`Optional`), 05 (`equals`/`hashCode`) |
| `@Async`, `@Scheduled`, Virtual Threads | Modul 15 (`ExecutorService`, `CompletableFuture`, race/deadlock) |
| SLF4J + Logback + MDC `traceId` | Modul 13 (Structured logging & security masking) |
| Starters, BOM, conflict debugging | Modul 11 (Maven & Gradle) |
| `@WebMvcTest`, `@DataJpaTest`, Mockito | Modul 12 (AAA, Test Doubles, `Clock` injection) |
| Spring Security Filter Chain | Modul 06 (Lambda DSL), 17 (Servlet Filter, 401 vs 403) |

---

## 2. Blueprint Struktur Folder Spring Boot yang Bersih

```text
com.perusahaan.order/
├── controller/     # Tipis! Hanya @Valid DTO, panggil Service, kembalikan ResponseEntity
├── dto/            # Java `record` (JANGAN expose @Entity JPA langsung ke JSON!)
├── service/        # Aturan bisnis & orkestrasi, @Transactional ditaruh di sini
├── repository/     # JpaRepository / JdbcClient
├── entity/         # @Entity JPA (bukan record!), @Version untuk optimistic locking
├── client/         # HTTP client ke layanan luar (WAJIB timeout!)
└── exception/      # Business RuntimeException + Global @RestControllerAdvice
```

---

## 3. 10 Kebiasaan Wajib Senior Backend

1. **Jangan pernah expose `@Entity` langsung ke JSON** (cegah bocor field sensitif, `LazyInitializationException`, dan loop JSON).
2. **Set `spring.jpa.open-in-view=false`** agar query DB tidak diam-diam berjalan saat serialisasi JSON.
3. **Kenali & basmi N+1 Query** (`JOIN FETCH`, `@EntityGraph`, atau DTO projection).
4. **Selalu pakai Flyway/Liquibase** — dilarang `ddl-auto=update` di production!
5. **Terapkan Idempotency** (`Idempotency-Key` + unique constraint DB) pada endpoint transfer/order.
6. **Keluarkan HTTP/Kafka/Email call dari `@Transactional`** (atau pakai *Transactional Outbox*).
7. **Set timeout di semua tempat:** DB query, Hikari connection, HTTP connect + read timeout.
8. **Health check & graceful shutdown** (`/actuator/health/liveness` & `readiness`).
9. **Observability:** `traceId` di MDC, latency p95/p99 & error rate (Micrometer/Prometheus).
10. **Log aman & hemat:** zero secret/password/token di log; *log once at the boundary*.

---

## 4. Checklist Handover dari Senior (Bawa Saat Sesi KT!)

### Arsitektur & Repo
- [ ] Diagram alur request: Gateway → Service → DB / Cache / Queue.
- [ ] Daftar repo, branching strategy, dan cara run lokal (Docker Compose / env vars).
- [ ] Daftar integrasi pihak ketiga (payment, WA/SMS, S3, webhook) + akun sandbox.

### Database & Operasional
- [ ] Mekanisme migrasi schema (Flyway/Liquibase) dan aturan zero-downtime migration.
- [ ] Tabel terbesar/paling kritis, index penting, dan query yang pernah bikin insiden lambat.
- [ ] Daftar `@Scheduled` / cron / worker rekonsiliasi harian.

### Insiden & Deploy
- [ ] **Top 5 insiden paling sering terjadi** 6–12 bulan terakhir + runbook solusinya.
- [ ] Lokasi log, dashboard monitoring, alerting, dan secret manager.
- [ ] Alur CI/CD, deploy staging/prod, dan **prosedur rollback cepat** jika rilis bermasalah!

---

## 5. Capstone Terukur: Mini Wallet & Order API (Spring Boot 3.x + Java 21)

Tanda kamu **benar-benar lulus 🥇 Gold** dan siap menggantikan senior:
1. Buat `POST /api/v1/wallets/transfer` dengan `Idempotency-Key`, `@Valid` `record` DTO, dan **atomic balance update** (uji dengan 10 request konkuren!).
2. Tambahkan Filter `traceId` (MDC + `MDC.clear()`) dan `@RestControllerAdvice` (`ProblemDetail`).
3. Tambahkan minimal 3 unit test service (`Clock` injected) + 1 integration test DB nyata (Testcontainers PostgreSQL + Flyway).
4. Tambahkan `/actuator/health` dan `Dockerfile` multi-stage build.

---

## 📏 Rubrik Kelulusan Akhir
- **🥉 Bronze:** Bisa menjelaskan alur request Spring Boot dari HTTP sampai Database.
- **🥈 Silver:** Sudah menyelesaikan checklist KT dengan senior & berani memperbaiki bug kecil di repo kantor dengan unit test.
- **🥇 Gold:** Berhasil menyelesaikan Capstone Mini Wallet API & mandiri memegang fitur end-to-end di production!
