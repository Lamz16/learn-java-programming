# Learning Java Roadmap — Dari Pemula Nol sampai Backend Spring Boot (Expert)

> Kurikulum terstruktur berbasis materi **Programmer Zaman Now (Eko Kurniawan Khannedy)** yang dirancang ulang dengan **Tangga Pembelajaran 4 Level (Pemula → Menengah → Lanjutan → Expert)**, contoh kode lengkap baris-demi-baris, **Hint bertahap**, dan puzzle **TDD Java 21 + JUnit 6**.

---

## Cara Kerja Tangga Pembelajaran (Supaya Tidak Pernah Mentok!)

Setiap modul (`01`–`19`) kini menggunakan **struktur yang sama persis**:

| Bagian | Simbol | Untuk Siapa? | Apa Isinya? |
| :--- | :---: | :--- | :--- |
| **Peta & Prasyarat** | 🧭 | Semua | Target terukur, estimasi waktu, & syarat modul sebelumnya |
| **Level 1 — Pemula** | 🟢 | Baru mulai Java | Analogi sederhana, masalah → sintaks → contoh kode utuh + output |
| **Level 2 — Menengah** | 🟡 | Paham sintaks dasar | Pola kerja harian backend, idiomatic Java 21 & kaitan ke Spring Boot |
| **Level 3 — Lanjutan / Expert** | 🔴 | Siap naik ke Senior | Cara kerja internal JVM/DB/thread, edge cases & jebakan produksi |
| **Tantangan Puzzle** | 🧩 | Praktik aktif | Puzzle teori + puzzle coding dengan **Hint bertahap** (bukan langsung jawaban!) |
| **Rubrik Kelulusan** | 📏 | Evaluasi diri | Checklist terukur: **Bronze** (Lulus Dasar) · **Silver** (Siap Pakai) · **Gold** (Senior/Expert) |

> **Aturan Emas Belajar:** Tidak ada istilah atau sintaks yang dipakai di puzzle sebelum **dijelaskan dan dicontohkan** di modul bacaannya. Kalau sebuah puzzle terasa sulit, buka **`<details>💡 Hint</details>`** dulu — jangan buru-buru buka solusi penuh!

---

## Peta Modul & Tracker Progres

Mulai dari panduan strategi & rubrik lengkap: **[00-roadmap-dan-strategi.md](docs/00-roadmap-dan-strategi.md)**

| Fase | # | Modul Bacaan | Puzzle Coding | Test Runner | Bronze 🥉 | Silver 🥈 | Gold 🥇 |
| :--- | :---: | :--- | :--- | :--- | :---: | :---: | :---: |
| **1. Fondasi Pemula** | 01 | [Java Dasar](docs/01-java-dasar.md) | [DasarPuzzle.java](src/main/java/org/lamz/puzzles/m01_dasar/DasarPuzzle.java) | [DasarPuzzleTest.java](src/test/java/org/lamz/puzzles/m01_dasar/DasarPuzzleTest.java) | [ ] | [ ] | [ ] |
| | 02 | [Java OOP](docs/02-java-oop.md) | [OopPuzzle.java](src/main/java/org/lamz/puzzles/m02_oop/OopPuzzle.java) | [OopPuzzleTest.java](src/test/java/org/lamz/puzzles/m02_oop/OopPuzzleTest.java) | [ ] | [ ] | [ ] |
| | 03 | [Java Standard Classes](docs/03-java-standard-classes.md) | [StandardClassesPuzzle.java](src/main/java/org/lamz/puzzles/m03_standard_classes/StandardClassesPuzzle.java) | [StandardClassesPuzzleTest.java](src/test/java/org/lamz/puzzles/m03_standard_classes/StandardClassesPuzzleTest.java) | [ ] | [ ] | [ ] |
| **2. Data & Functional** | 04 | [Java Generics](docs/04-java-generics.md) | [GenericsPuzzle.java](src/main/java/org/lamz/puzzles/m04_generics/GenericsPuzzle.java) | [GenericsPuzzleTest.java](src/test/java/org/lamz/puzzles/m04_generics/GenericsPuzzleTest.java) | [ ] | [ ] | [ ] |
| | 05 | [Java Collection](docs/05-java-collection.md) | [CollectionPuzzle.java](src/main/java/org/lamz/puzzles/m05_collection/CollectionPuzzle.java) | [CollectionPuzzleTest.java](src/test/java/org/lamz/puzzles/m05_collection/CollectionPuzzleTest.java) | [ ] | [ ] | [ ] |
| | 06 | [Java Lambda](docs/06-java-lambda.md) | [LambdaPuzzle.java](src/main/java/org/lamz/puzzles/m06_lambda/LambdaPuzzle.java) | [LambdaPuzzleTest.java](src/test/java/org/lamz/puzzles/m06_lambda/LambdaPuzzleTest.java) | [ ] | [ ] | [ ] |
| | 07 | [Java Stream API](docs/07-java-stream.md) | [StreamPuzzle.java](src/main/java/org/lamz/puzzles/m07_stream/StreamPuzzle.java) | [StreamPuzzleTest.java](src/test/java/org/lamz/puzzles/m07_stream/StreamPuzzleTest.java) | [ ] | [ ] | [ ] |
| **3. Utility Modern** | 08 | [Java Date & Time](docs/08-java-date-time.md) | [DateTimePuzzle.java](src/main/java/org/lamz/puzzles/m08_datetime/DateTimePuzzle.java) | [DateTimePuzzleTest.java](src/test/java/org/lamz/puzzles/m08_datetime/DateTimePuzzleTest.java) | [ ] | [ ] | [ ] |
| | 09 | [Java IO & NIO](docs/09-java-io-nio.md) | [IoNioPuzzle.java](src/main/java/org/lamz/puzzles/m09_io_nio/IoNioPuzzle.java) | [IoNioPuzzleTest.java](src/test/java/org/lamz/puzzles/m09_io_nio/IoNioPuzzleTest.java) | [ ] | [ ] | [ ] |
| | 10 | [Modern Java: Record & Sealed Class](docs/10-java-modern-records-sealed.md) | [ModernJavaPuzzle.java](src/main/java/org/lamz/puzzles/m10_modern/ModernJavaPuzzle.java) | [ModernJavaPuzzleTest.java](src/test/java/org/lamz/puzzles/m10_modern/ModernJavaPuzzleTest.java) | [ ] | [ ] | [ ] |
| **4. Tooling & Quality** | 11 | [Apache Maven & Gradle](docs/11-java-maven-dan-gradle.md) | *(Latihan CLI & dependency tree)* | — | [ ] | [ ] | [ ] |
| | 12 | [Java Unit Test (JUnit & Mockito)](docs/12-java-unit-test.md) | [OrderPriceCalculator.java](src/main/java/org/lamz/puzzles/m12_unittest/OrderPriceCalculator.java) | [OrderPriceCalculatorTest.java](src/test/java/org/lamz/puzzles/m12_unittest/OrderPriceCalculatorTest.java) | [ ] | [ ] | [ ] |
| | 13 | [Logging (SLF4J/Logback) & i18n](docs/13-java-logging-dan-i18n.md) | *(Latihan desain log & pesan)* | — | [ ] | [ ] | [ ] |
| **5. Jantung Backend** | 14 | [Database (JDBC, Pool & Transaksi)](docs/14-java-database-jdbc.md) | [MiniConnectionAndTxPuzzle.java](src/main/java/org/lamz/puzzles/m14_database/MiniConnectionAndTxPuzzle.java) | [MiniConnectionAndTxPuzzleTest.java](src/test/java/org/lamz/puzzles/m14_database/MiniConnectionAndTxPuzzleTest.java) | [ ] | [ ] | [ ] |
| | 15 | [Thread, Concurrency & Virtual Threads](docs/15-java-thread-dan-concurrency.md) | [ConcurrencyPuzzle.java](src/main/java/org/lamz/puzzles/m15_thread/ConcurrencyPuzzle.java) | [ConcurrencyPuzzleTest.java](src/test/java/org/lamz/puzzles/m15_thread/ConcurrencyPuzzleTest.java) | [ ] | [ ] | [ ] |
| | 16 | [Reflection, Annotation & Proxy](docs/16-java-reflection-dan-annotation.md) | [MiniDiContainerPuzzle.java](src/main/java/org/lamz/puzzles/m16_reflection/MiniDiContainerPuzzle.java) | [MiniDiContainerPuzzleTest.java](src/test/java/org/lamz/puzzles/m16_reflection/MiniDiContainerPuzzleTest.java) | [ ] | [ ] | [ ] |
| | 17 | [Validation, HTTP Client & Servlet](docs/17-java-validation-dan-http-web.md) | [MiniValidationPuzzle.java](src/main/java/org/lamz/puzzles/m17_validation_http/MiniValidationPuzzle.java) | [MiniValidationPuzzleTest.java](src/test/java/org/lamz/puzzles/m17_validation_http/MiniValidationPuzzleTest.java) | [ ] | [ ] | [ ] |
| **6. Mindset Senior** | 18 | [Design Patterns & SOLID](docs/18-java-design-pattern-dan-solid.md) | [BackendPatternPuzzle.java](src/main/java/org/lamz/puzzles/m18_patterns/BackendPatternPuzzle.java) | [BackendPatternPuzzleTest.java](src/test/java/org/lamz/puzzles/m18_patterns/BackendPatternPuzzleTest.java) | [ ] | [ ] | [ ] |
| | 19 | [Bridge ke Spring Boot & Handover Senior](docs/19-bridge-ke-spring-boot.md) | *(Capstone Mini Wallet API)* | — | [ ] | [ ] | [ ] |

---

## Cara Menjalankan Test Satu Modul di PowerShell

```powershell
# Contoh menjalankan test Modul 01
.\gradlew.bat test --tests "org.lamz.puzzles.m01_dasar.DasarPuzzleTest"

# Atau jalankan 1 method test saja (sangat cepat saat belajar satu-satu!)
.\gradlew.bat test --tests "org.lamz.puzzles.m01_dasar.DasarPuzzleTest.shouldClassifyHttpStatus"
```

> **Tip untuk pemula:** Di IntelliJ IDEA, kamu cukup klik **ikon segitiga hijau ▶️** di sebelah kiri nama method `@Test` — tidak wajib mengetik perintah terminal setiap kali!
