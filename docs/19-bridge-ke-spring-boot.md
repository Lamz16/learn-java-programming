# 19 — Bridge ke Spring Boot & Rencana Handover Senior (30-60-90 Hari)

> **👴 Surat dari Senior Sebelum Pensiun:** Kalau kamu sudah menuntaskan Modul 01–18, kamu **bukan lagi pemula**. Sekarang saatnya menerjemahkan seluruh fondasi Java tadi ke dunia nyata Spring Boot dan mengambil alih kemudi secara sistematis — **jangan pernah mencoba hafal semua codebase sekaligus di minggu pertama!**

## 🧭 Peta Modul & Lanjutan Wajib
Setelah modul ini, lanjutkan ke **3 Field Manual Produksi** yang saya tinggalkan khusus untuk menjaga sistem tetap hidup:
- **[20 — Spring Boot Core, Konfigurasi & Bean Lifecycle](20-spring-boot-core-dan-konfigurasi.md)**
- **[21 — REST API Production, JPA/Hibernate Internals & SQL Tuning](21-rest-api-jpa-hibernate-dan-sql.md)**
- **[22 — Spring Security, Resilience & On-Call Runbook Jam 02:00 Pagi](22-security-resilience-dan-oncall-runbook.md)**

---

## 1. Peta Lengkap: Fondasi Java → Spring Boot Production

| Fitur Spring Boot | Kamu Sudah Menguasainya di... |
| :--- | :--- |
| IoC Container, `@Service`, `@Bean`, Constructor Injection | Modul 02, 16 (Mini DI Container!), 18 |
| `@RestController` & `record` DTO | Modul 04 (Generics), 10 (`record`/`sealed`), 17 |
| `@Valid` & `@RestControllerAdvice` (`ProblemDetail`) | Modul 02 (`RuntimeException`), 17 (Mini Validator!) |
| `@Transactional` & HikariCP | Modul 14 (JDBC, Pool, ACID, Lost Update), 16 (AOP Proxy!) |
| Spring Data JPA (`JpaRepository<T, ID>`) | Modul 04, 03 (`Optional`), 05 (`equals`/`hashCode`), 21 |
| `@Async`, `@Scheduled`, Virtual Threads | Modul 15 (ThreadPool, `CompletableFuture`, Lock Ordering) |
| SLF4J + Logback + MDC `traceId` | Modul 13 (Structured JSON log & PII masking) |
| Starters, BOM, dependency conflict | Modul 11 (Maven & Gradle) |
| `@WebMvcTest`, `@DataJpaTest` + Testcontainers | Modul 12 (AAA, Regression Test, `Clock` injection) |
| Spring Security Filter Chain & JWT/RBAC | Modul 06 (Lambda DSL), 17 (Servlet Filter), 22 |

---

## 2. Rencana Pengambilan Alih 30–60–90 Hari (Supaya Percaya Diri & Aman!)

### Hari 1–30: *Read, Run, Trace, Small Safe PRs*
- [ ] Berhasil menjalankan **semua service utama** di laptop lokal (Docker Compose PostgreSQL/Redis/Kafka) dan menjalankan test suite-nya.
- [ ] Ikuti perjalanan **1 request kritis** (mis. `POST /checkout` atau `POST /transfer`) dari API Gateway → Controller → Service → DB → Webhook/Queue.
- [ ] Ambil **3–5 tiket kecil** (bugfix kecil, tambah validasi, tambah unit test, refactor pesan error) untuk membiasakan diri dengan PR review & CI/CD.
- [ ] Duduk bersama senior (*shadowing*) saat minimal 1x deploy ke staging & production + 1x sesi debugging log/Grafana.

### Hari 31–60: *Own Features End-to-End & Shadow On-Call*
- [ ] Kerjakan **1 fitur utuh** dari desain API, migrasi Flyway, kode Service/Repository, unit + integration test, hingga deploy & monitoring setelah rilis!
- [ ] Pelajari **top 5 insiden tersering** & runbook di [Modul 22](22-security-resilience-dan-oncall-runbook.md).
- [ ] Jadi *on-call shadow* (ikut baca alert dan menyusun hipotesis bersama senior).

### Hari 61–90: *Full Ownership*
- [ ] Pimpin 1 deployment penuh + verifikasi dashboard metrik (`error rate`, `p95 latency`, `HikariCP active`).
- [ ] Lakukan minimal 1 perbaikan *reliability / performance* (mis. basmi 1 N+1 query, tambah index DB, pasang timeout yang hilang, atau tambah regression test).
- [ ] Update dokumentasi arsitektur & runbook agar penerus berikutnya nanti tidak bingung!

---

## 3. Daftar Pertanyaan Wajib Saat Sesi Knowledge Transfer (KT) dengan Senior!

### A. Arsitektur, Data & Integrasi
- [ ] Mana **3 endpoint paling kritis untuk uang/revenue** (yang kalau down 5 menit langsung bikin heboh)?
- [ ] Di mana *source of truth* untuk saldo/order/stok? Apakah ada job rekonsiliasi harian?
- [ ] Integrasi eksternal apa saja yang sering lemot/down, dan bagaimana fallback/retry-nya?
- [ ] Apakah ada **bagian kode "berbahaya / jangan disentuh tanpa hati-hati"**? Kenapa?

### B. Operasional, Secret & Emergency
- [ ] Di mana semua credential/secret disimpan (Vault/AWS Secrets/GitLab CI vars)? **Pastikan akses kamu sudah aktif & teruji sebelum hari terakhir senior!**
- [ ] Bagaimana **prosedur rollback** jika deploy production bermasalah? (Rollback image Docker? Bagaimana dengan migrasi DB Flyway?)
- [ ] Mana dashboard Grafana/Datadog, log Loki/Kibana, alerting Slack/PagerDuty, dan query PostgreSQL favorit senior?
- [ ] Siapa kontak PIC (vendor payment, DevOps/SRE, DBA, Product Owner) untuk eskalasi cepat?

---

## 4. Proyek Capstone Terakhir: Mini Wallet & Order API (Spring Boot 3.x + Java 21)
Sebelum masuk on-call penuh, bangun 1 mini-service yang menggabungkan seluruh modul:
1. `POST /api/v1/wallets/transfer` → `@Valid` `record` DTO + **`Idempotency-Key`** + atomic balance update SQL (uji 10 request konkuren!) + Flyway migration.
2. Global `@RestControllerAdvice` mengembalikan RFC 9457 **`ProblemDetail`** + `X-Trace-Id` dari MDC Filter.
3. Minimal 3 unit test (`Clock` injected) + 1 integration test **Testcontainers PostgreSQL**.
4. `/actuator/health/liveness` & `readiness` + `Dockerfile` multi-stage build.

Lanjut ke **[20-spring-boot-core-dan-konfigurasi.md](20-spring-boot-core-dan-konfigurasi.md)** →
