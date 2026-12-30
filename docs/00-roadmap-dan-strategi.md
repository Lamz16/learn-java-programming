# 00 — Roadmap Lengkap & Strategi Menggantikan Senior Backend

## 1. Visualisasi Alur Belajar (Dependency Graph)

```mermaid
flowchart TD
    F1["Fase 1: Fondasi Inti<br/>01 Dasar → 02 OOP → 03 Standard Classes"]
    F2["Fase 2: Data & Functional<br/>04 Generics → 05 Collection → 06 Lambda → 07 Stream"]
    F2B["Fase 2B: Utility Modern<br/>08 Date/Time → 09 IO/NIO → 10 Record & Sealed Class"]
    F3["Fase 3: Tooling & Quality<br/>11 Maven/Gradle → 12 Unit Test → 13 Logging & i18n"]
    F4["Fase 4: Jantung Backend<br/>14 Database/JDBC → 15 Thread/Virtual Thread<br/>16 Reflection & Annotation → 17 Validation & HTTP"]
    F5["Fase 5: Mindset Senior<br/>18 Design Pattern & SOLID → 19 Bridge ke Spring Boot"]

    F1 --> F2
    F2 --> F2B
    F2B --> F3
    F3 --> F4
    F4 --> F5
```

---

## 2. Estimasi Timeline Belajar Realistis (10–12 Minggu)

Asumsi: **1,5 – 2 jam per hari** (fokus baca + langsung ngoding puzzle, bukan cuma nonton video!).

| Minggu | Fase & Modul | Target Akhir Minggu |
| :---: | :--- | :--- |
| **1** | 01 Java Dasar, 02 Java OOP | Paham stack/heap, pass-by-value, encapsulation, polymorphism, interface vs abstract class |
| **2** | 03 Standard Classes, 04 Generics | Paham `String` immutability, `BigDecimal`, `equals`/`hashCode`, invariant/covariant/contravariant generics |
| **3** | 05 Collection, 06 Lambda | Bisa pilih `List`/`Set`/`Map` dengan tepat (kompleksitas Big-O), mahir `Predicate`/`Function`/`Consumer`/`Supplier` |
| **4** | 07 Stream, 08 Date & Time | Mahir pipeline data declarative (`map`, `filter`, `flatMap`, `groupingBy`), anti-bug timezone (`Instant` vs `LocalDateTime`) |
| **5** | 09 IO/NIO, 10 Record & Sealed Class | Aman resource management (`try-with-resources`), mahir DTO pakai `record`, state modeling pakai `sealed interface` |
| **6** | 11 Maven/Gradle, 12 Unit Test, 13 Logging & i18n | Paham dependency lifecycle, bisa tulis unit test rapi dengan pola AAA + Mockito, paham SLF4J/Logback & MDC |
| **7** | 14 Database (JDBC, Pool & Transaksi) | Paham `PreparedStatement`, HikariCP, ACID, isolation level, kenapa `try/catch` bisa merusak rollback |
| **8** | 15 Thread, Concurrency & Virtual Threads | Paham race condition, deadlock, `CompletableFuture`, `ThreadPoolExecutor`, Virtual Thread Java 21 |
| **9** | 16 Reflection & Annotation, 17 Validation & HTTP | **Bisa bikin Mini DI Container sendiri!** Paham gimana Spring `@Autowired`, `@RestController`, `@Valid` bekerja |
| **10** | 18 Design Pattern & SOLID, 19 Bridge Spring Boot | Bisa membaca codebase Spring Boot senior tanpa kebingungan, siap ambil alih fitur & bugfixing |

---

## 3. Kenapa Modul Ini Penting untuk Spring Boot?

Banyak junior langsung belajar Spring Boot tanpa menguasai fondasi Java. Akibatnya mereka hanya "hafal anotasi" tapi panik saat muncul error produksi. Ini pemetaannya:

| Materi Java (PZN) | "Sihir" Spring Boot di Baliknya |
| :--- | :--- |
| **OOP & Interface** | Controller → Service → Repository decoupling & Dependency Inversion |
| **Generics** | `JpaRepository<User, Long>`, `ResponseEntity<T>`, `Page<T>`, `Optional<T>` |
| **Collection & `hashCode`/`equals`** | Entity Hibernate di `Set`/`Map`, caching, pencegahan bug duplicate/lazy loading |
| **Lambda & Stream** | Transformasi Entity → DTO, aggregasi data di memory, reactive/functional API |
| **Date & Time** | Audit timestamp (`createdAt`), scheduling, konsistensi UTC di database vs API |
| **Record & Sealed Class** | Request/Response DTO bersih & immutable, modeling hasil transaksi (`Success` / `Failed`) |
| **Maven & Gradle** | `pom.xml` / `build.gradle.kts`, starter dependencies, version conflict, multi-module |
| **Unit Test & Mockito** | `@ExtendWith(MockitoExtension.class)`, `@WebMvcTest`, `@DataJpaTest`, `@SpringBootTest` |
| **Logging (SLF4J + Logback)** | Structured logging, trace ID/MDC di microservices, log level per environment |
| **JDBC & Transaction** | `@Transactional`, HikariCP connection pool exhaustion, SQL injection prevention |
| **Thread & Concurrency** | Tomcat request thread pool, `@Async`, `@Scheduled`, race condition di saldo/stok |
| **Reflection & Annotation** | **Seluruh inti Spring!** Component scan, DI (`@Autowired`), AOP (`@Transactional`), Jackson |
| **Validation & Servlet/HTTP** | `@Valid` / `@NotBlank`, Filter & Interceptor, `DispatcherServlet`, REST client (`RestClient`/`WebClient`) |
| **Design Pattern & SOLID** | Strategy payment gateway, Builder DTO/response, Factory parser, Proxy pattern (AOP) |

---

## 4. Metode Belajar Efektif (Supaya Cepat Naik Level ke Senior)

1. **Jangan sekadar hafal sintaks**: Selalu tanya *"Apa yang terjadi di memory/thread/database?"* dan *"Bagaimana ini bisa gagal di production?"*
2. **Aturan 30/70**: 30% baca modul / nonton PZN, 70% kerjakan puzzle & ketik ulang kasus nyata.
3. **Gunakan "Rubber Duck Debugging"**: Setelah menyelesaikan tiap modul, coba jelaskan konsep utamanya dalam 3 kalimat tanpa lihat catatan.
4. **Catat "Kamus Codebase Senior"**: Sambil belajar repo ini, buka juga repo kerjaan kantor (read-only). Setiap ketemu anotasi/pattern yang dipakai senior (mis. `@Transactional(readOnly = true)`, `CompletableFuture`, `BigDecimal.RoundingMode`), cocokkan ke modul di sini!
5. **Waspadai jebakan Java 21 vs versi lama**: Materi PZN klasik ditulis sejak era Java 8–17. Di roadmap ini kita sudah memperbarui contoh ke idiom **Java 21 LTS** (misalnya `var`, `record`, `sealed`, `switch` expression, `Virtual Thread`).

---

## 5. Urutan Materi Tambahan (Di Luar Daftar Utama PZN)

Jika kamu sudah selesai sampai Modul 19, lanjutkan secara praktis dengan urutan ini:
1. **Spring Framework Core & Spring Boot** (IoC, Bean Lifecycle, Configuration, Auto-Config, Profiles)
2. **Spring Web MVC & REST API Best Practice** (Global `@RestControllerAdvice`, RFC 9457 ProblemDetail, Pagination, Idempotency)
3. **Spring Data JPA & Hibernate Internals** (N+1 Problem, FetchType, Entity Lifecycle, Dirty Checking, Optimistic/Pessimistic Locking)
4. **Database Migration** (Flyway / Liquibase) & SQL Indexing (`EXPLAIN ANALYZE`)
5. **Spring Security** (Filter Chain, JWT / OAuth2, RBAC, CORS/CSRF)
6. **Observability & Operasional** (Actuator, Micrometer, Prometheus/Grafana, OpenTelemetry tracing, Docker, CI/CD)

> Siap mulai? Buka **[01-java-dasar.md](01-java-dasar.md)**!
