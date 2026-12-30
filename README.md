# Learning Java Roadmap — Dari Pemula Nol sampai Siap Gantikan Senior Backend (Spring Boot)

> Kurikulum terstruktur berbasis materi **Programmer Zaman Now (Eko Kurniawan Khannedy)** + **Handover Field Manual Produksi dari Senior Backend Engineer** dengan **Tangga Pembelajaran 4 Level (Pemula → Menengah → Lanjutan → Expert/On-Call)**, war stories nyata, PR review (`❌ vs ✅`), **Hint bertahap**, dan puzzle **TDD Java 21 + JUnit 6**.

---

## Cara Kerja Tangga Pembelajaran

Setiap modul (`01`–`19`) memakai struktur yang konsisten, dilanjutkan 3 Field Manual Produksi (`20`–`22`):

| Bagian | Simbol | Untuk Siapa? | Apa Isinya? |
| :--- | :---: | :--- | :--- |
| **Peta & Prasyarat** | 🧭 | Semua | Target terukur, estimasi waktu, & syarat modul sebelumnya |
| **Level 1 — Pemula** | 🟢 | Baru mulai Java | Analogi sederhana, masalah → sintaks → contoh kode utuh |
| **Level 2 — Menengah** | 🟡 | Siap pakai harian | Pola kerja backend, PR Code Review (`❌ vs ✅`) & kaitan Spring Boot |
| **Level 3 — Lanjutan / Expert** | 🔴 | Siap jaga produksi | **War Stories insiden nyata**, internal JVM/DB/AOP, & pencegahan |
| **Tantangan Puzzle** | 🧩 | Praktik aktif | Puzzle teori + puzzle coding dengan **Hint bertahap** |
| **Rubrik Kelulusan** | 📏 | Evaluasi diri | **Bronze 🥉** (Dasar) · **Silver 🥈** (Siap Kerja) · **Gold 🥇** (Senior/Expert) |

---

## Peta Modul & Tracker Progres

Mulai dari panduan strategi & rubrik lengkap: **[00-roadmap-dan-strategi.md](docs/00-roadmap-dan-strategi.md)**

| Fase | # | Modul Bacaan | Puzzle Coding | Test Runner | 🥉 | 🥈 | 🥇 |
| :--- | :---: | :--- | :--- | :--- | :---: | :---: | :---: |
| **1. Fondasi Pemula** | 01 | [Java Dasar](docs/01-java-dasar.md) | [DasarPuzzle.java](src/main/java/org/lamz/puzzles/m01_dasar/DasarPuzzle.java) | [DasarPuzzleTest.java](src/test/java/org/lamz/puzzles/m01_dasar/DasarPuzzleTest.java) | [x] | [x] | [ ] |
| | 02 | [Java OOP](docs/02-java-oop.md) | [OopPuzzle.java](src/main/java/org/lamz/puzzles/m02_oop/OopPuzzle.java) | [OopPuzzleTest.java](src/test/java/org/lamz/puzzles/m02_oop/OopPuzzleTest.java) | [ ] | [ ] | [ ] |
| | 03 | [Java Standard Classes](docs/03-java-standard-classes.md) | [StandardClassesPuzzle.java](src/main/java/org/lamz/puzzles/m03_standard_classes/StandardClassesPuzzle.java) | [StandardClassesPuzzleTest.java](src/test/java/org/lamz/puzzles/m03_standard_classes/StandardClassesPuzzleTest.java) | [ ] | [ ] | [ ] |
| **2. Data & Functional** | 04 | [Java Generics](docs/04-java-generics.md) | [GenericsPuzzle.java](src/main/java/org/lamz/puzzles/m04_generics/GenericsPuzzle.java) | [GenericsPuzzleTest.java](src/test/java/org/lamz/puzzles/m04_generics/GenericsPuzzleTest.java) | [ ] | [ ] | [ ] |
| | 05 | [Java Collection](docs/05-java-collection.md) | [CollectionPuzzle.java](src/main/java/org/lamz/puzzles/m05_collection/CollectionPuzzle.java) | [CollectionPuzzleTest.java](src/test/java/org/lamz/puzzles/m05_collection/CollectionPuzzleTest.java) | [ ] | [ ] | [ ] |
| | 06 | [Java Lambda](docs/06-java-lambda.md) | [LambdaPuzzle.java](src/main/java/org/lamz/puzzles/m06_lambda/LambdaPuzzle.java) | [LambdaPuzzleTest.java](src/test/java/org/lamz/puzzles/m06_lambda/LambdaPuzzleTest.java) | [ ] | [ ] | [ ] |
| | 07 | [Java Stream API](docs/07-java-stream.md) | [StreamPuzzle.java](src/main/java/org/lamz/puzzles/m07_stream/StreamPuzzle.java) | [StreamPuzzleTest.java](src/test/java/org/lamz/puzzles/m07_stream/StreamPuzzleTest.java) | [ ] | [ ] | [ ] |
| **3. Utility Modern** | 08 | [Java Date & Time](docs/08-java-date-time.md) | [DateTimePuzzle.java](src/main/java/org/lamz/puzzles/m08_datetime/DateTimePuzzle.java) | [DateTimePuzzleTest.java](src/test/java/org/lamz/puzzles/m08_datetime/DateTimePuzzleTest.java) | [ ] | [ ] | [ ] |
| | 09 | [Java IO & NIO](docs/09-java-io-nio.md) | [IoNioPuzzle.java](src/main/java/org/lamz/puzzles/m09_io_nio/IoNioPuzzle.java) | [IoNioPuzzleTest.java](src/test/java/org/lamz/puzzles/m09_io_nio/IoNioPuzzleTest.java) | [ ] | [ ] | [ ] |
| | 10 | [Modern Java: Record & Sealed Class](docs/10-java-modern-records-sealed.md) | [ModernJavaPuzzle.java](src/main/java/org/lamz/puzzles/m10_modern/ModernJavaPuzzle.java) | [ModernJavaPuzzleTest.java](src/test/java/org/lamz/puzzles/m10_modern/ModernJavaPuzzleTest.java) | [ ] | [ ] | [ ] |
| **4. Tooling & Quality** | 11 | [Apache Maven & Gradle](docs/11-java-maven-dan-gradle.md) | *(Latihan CLI & dependencyInsight)* | — | [ ] | [ ] | [ ] |
| | 12 | [Java Unit Test (JUnit, Mockito & Testcontainers)](docs/12-java-unit-test.md) | [OrderPriceCalculator.java](src/main/java/org/lamz/puzzles/m12_unittest/OrderPriceCalculator.java) | [OrderPriceCalculatorTest.java](src/test/java/org/lamz/puzzles/m12_unittest/OrderPriceCalculatorTest.java) | [ ] | [ ] | [ ] |
| | 13 | [Logging (SLF4J/Logback), MDC & i18n](docs/13-java-logging-dan-i18n.md) | *(Audit log & masking)* | — | [ ] | [ ] | [ ] |
| **5. Jantung Backend** | 14 | [Database (JDBC, HikariCP, ACID & Locking)](docs/14-java-database-jdbc.md) | [MiniConnectionAndTxPuzzle.java](src/main/java/org/lamz/puzzles/m14_database/MiniConnectionAndTxPuzzle.java) | [MiniConnectionAndTxPuzzleTest.java](src/test/java/org/lamz/puzzles/m14_database/MiniConnectionAndTxPuzzleTest.java) | [ ] | [ ] | [ ] |
| | 15 | [Thread, Concurrency & Virtual Threads](docs/15-java-thread-dan-concurrency.md) | [ConcurrencyPuzzle.java](src/main/java/org/lamz/puzzles/m15_thread/ConcurrencyPuzzle.java) | [ConcurrencyPuzzleTest.java](src/test/java/org/lamz/puzzles/m15_thread/ConcurrencyPuzzleTest.java) | [ ] | [ ] | [ ] |
| | 16 | [Reflection, Annotation & Dynamic Proxy](docs/16-java-reflection-dan-annotation.md) | [MiniDiContainerPuzzle.java](src/main/java/org/lamz/puzzles/m16_reflection/MiniDiContainerPuzzle.java) | [MiniDiContainerPuzzleTest.java](src/test/java/org/lamz/puzzles/m16_reflection/MiniDiContainerPuzzleTest.java) | [ ] | [ ] | [ ] |
| | 17 | [Validation, HTTP Client & Servlet](docs/17-java-validation-dan-http-web.md) | [MiniValidationPuzzle.java](src/main/java/org/lamz/puzzles/m17_validation_http/MiniValidationPuzzle.java) | [MiniValidationPuzzleTest.java](src/test/java/org/lamz/puzzles/m17_validation_http/MiniValidationPuzzleTest.java) | [ ] | [ ] | [ ] |
| **6. Mindset Senior** | 18 | [Design Patterns, SOLID & Outbox](docs/18-java-design-pattern-dan-solid.md) | [BackendPatternPuzzle.java](src/main/java/org/lamz/puzzles/m18_patterns/BackendPatternPuzzle.java) | [BackendPatternPuzzleTest.java](src/test/java/org/lamz/puzzles/m18_patterns/BackendPatternPuzzleTest.java) | [ ] | [ ] | [ ] |
| | 19 | [Bridge ke Spring Boot & Plan 30-60-90 Hari](docs/19-bridge-ke-spring-boot.md) | *(Checklist KT & Capstone)* | — | [ ] | [ ] | [ ] |
| **7. Field Manual Produksi** | 20 | [Spring Boot Core, Config & Lifecycle](docs/20-spring-boot-core-dan-konfigurasi.md) | *(Template `application.yml`)* | — | [ ] | [ ] | [ ] |
| | 21 | [REST API, JPA/Hibernate & SQL Tuning](docs/21-rest-api-jpa-hibernate-dan-sql.md) | [ProductionReliabilityPuzzle.java](src/main/java/org/lamz/puzzles/m20_production/ProductionReliabilityPuzzle.java) | [ProductionReliabilityPuzzleTest.java](src/test/java/org/lamz/puzzles/m20_production/ProductionReliabilityPuzzleTest.java) | [ ] | [ ] | [ ] |
| | 22 | [Spring Security, Resilience & On-Call Runbook](docs/22-security-resilience-dan-oncall-runbook.md) | *(Termasuk `TokenBucketRateLimiter`)* | [ProductionReliabilityPuzzleTest.java](src/test/java/org/lamz/puzzles/m20_production/ProductionReliabilityPuzzleTest.java) | [ ] | [ ] | [ ] |

---

## Cara Menjalankan Test Satu Modul di PowerShell

```powershell
# Test seluruh method di 1 modul
.\gradlew.bat test --tests "org.lamz.puzzles.m02_oop.OopPuzzleTest"

# Test 1 method saja (super cepat saat belajar bertahap!)
.\gradlew.bat test --tests "org.lamz.puzzles.m02_oop.OopPuzzleTest.shouldProtectBankAccountInvariants"
```

> **Tip untuk pemula:** Di IntelliJ IDEA cukup klik **segitiga hijau ▶️** di sebelah kiri `@Test`.
