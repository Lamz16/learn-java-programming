# Learning Java Roadmap — Dari Nol sampai Siap Backend Spring Boot

> Disusun berdasarkan kurikulum lengkap **Programmer Zaman Now (Eko Kurniawan Khannedy)** yang dimodularisasi dengan **Java 21**, **puzzle interaktif (TDD)**, dan fokus **siap menjadi Backend Engineer (Spring Boot)** untuk menggantikan peran senior.

Project ini menggunakan **Gradle Kotlin DSL** (`build.gradle.kts`), **Java 21**, dan **JUnit 6** (sudah terkonfigurasi di repo ini).

---

## Peta Belajar Cepat

Mulai dari dokumen strategi utama: [00-roadmap-dan-strategi.md](docs/00-roadmap-dan-strategi.md)

| Fase | Modul | Materi Bacaan | Puzzle Coding | Test Runner | Status |
| :--- | :--- | :--- | :--- | :--- | :---: |
| **Fase 1: Fondasi Inti** | 01 | [Java Dasar](docs/01-java-dasar.md) | [DasarPuzzle.java](src/main/java/org/lamz/puzzles/m01_dasar/DasarPuzzle.java) | [DasarPuzzleTest.java](src/test/java/org/lamz/puzzles/m01_dasar/DasarPuzzleTest.java) | [ ] |
| | 02 | [Java OOP](docs/02-java-oop.md) | [OopPuzzle.java](src/main/java/org/lamz/puzzles/m02_oop/OopPuzzle.java) | [OopPuzzleTest.java](src/test/java/org/lamz/puzzles/m02_oop/OopPuzzleTest.java) | [ ] |
| | 03 | [Java Standard Classes](docs/03-java-standard-classes.md) | [StandardClassesPuzzle.java](src/main/java/org/lamz/puzzles/m03_standard_classes/StandardClassesPuzzle.java) | [StandardClassesPuzzleTest.java](src/test/java/org/lamz/puzzles/m03_standard_classes/StandardClassesPuzzleTest.java) | [ ] |
| **Fase 2: Data & Functional** | 04 | [Java Generics](docs/04-java-generics.md) | [GenericsPuzzle.java](src/main/java/org/lamz/puzzles/m04_generics/GenericsPuzzle.java) | [GenericsPuzzleTest.java](src/test/java/org/lamz/puzzles/m04_generics/GenericsPuzzleTest.java) | [ ] |
| | 05 | [Java Collection](docs/05-java-collection.md) | [CollectionPuzzle.java](src/main/java/org/lamz/puzzles/m05_collection/CollectionPuzzle.java) | [CollectionPuzzleTest.java](src/test/java/org/lamz/puzzles/m05_collection/CollectionPuzzleTest.java) | [ ] |
| | 06 | [Java Lambda](docs/06-java-lambda.md) | [LambdaPuzzle.java](src/main/java/org/lamz/puzzles/m06_lambda/LambdaPuzzle.java) | [LambdaPuzzleTest.java](src/test/java/org/lamz/puzzles/m06_lambda/LambdaPuzzleTest.java) | [ ] |
| | 07 | [Java Stream](docs/07-java-stream.md) | [StreamPuzzle.java](src/main/java/org/lamz/puzzles/m07_stream/StreamPuzzle.java) | [StreamPuzzleTest.java](src/test/java/org/lamz/puzzles/m07_stream/StreamPuzzleTest.java) | [ ] |
| | 08 | [Java Date & Time](docs/08-java-date-time.md) | [DateTimePuzzle.java](src/main/java/org/lamz/puzzles/m08_datetime/DateTimePuzzle.java) | [DateTimePuzzleTest.java](src/test/java/org/lamz/puzzles/m08_datetime/DateTimePuzzleTest.java) | [ ] |
| | 09 | [Java IO & NIO](docs/09-java-io-nio.md) | [IoNioPuzzle.java](src/main/java/org/lamz/puzzles/m09_io_nio/IoNioPuzzle.java) | [IoNioPuzzleTest.java](src/test/java/org/lamz/puzzles/m09_io_nio/IoNioPuzzleTest.java) | [ ] |
| | 10 | [Modern Java: Record, Sealed Class & Pattern Matching](docs/10-java-modern-records-sealed.md) | [ModernJavaPuzzle.java](src/main/java/org/lamz/puzzles/m10_modern/ModernJavaPuzzle.java) | [ModernJavaPuzzleTest.java](src/test/java/org/lamz/puzzles/m10_modern/ModernJavaPuzzleTest.java) | [ ] |
| **Fase 3: Tooling & Quality** | 11 | [Java Apache Maven & Perbandingan Gradle](docs/11-java-maven-dan-gradle.md) | *(Latihan CLI & konfigurasi)* | — | [ ] |
| | 12 | [Java Unit Test (JUnit & Mockito)](docs/12-java-unit-test.md) | [OrderPriceCalculator.java](src/main/java/org/lamz/puzzles/m12_unittest/OrderPriceCalculator.java) | [OrderPriceCalculatorTest.java](src/test/java/org/lamz/puzzles/m12_unittest/OrderPriceCalculatorTest.java) | [ ] |
| | 13 | [Java Logging (SLF4J/Logback) & i18n](docs/13-java-logging-dan-i18n.md) | *(Latihan desain log & pesan)* | — | [ ] |
| **Fase 4: Jantung Backend** | 14 | [Java Database (JDBC, Pool & Transaksi)](docs/14-java-database-jdbc.md) | [MiniConnectionAndTxPuzzle.java](src/main/java/org/lamz/puzzles/m14_database/MiniConnectionAndTxPuzzle.java) | [MiniConnectionAndTxPuzzleTest.java](src/test/java/org/lamz/puzzles/m14_database/MiniConnectionAndTxPuzzleTest.java) | [ ] |
| | 15 | [Java Thread, Concurrency & Virtual Threads](docs/15-java-thread-dan-concurrency.md) | [ConcurrencyPuzzle.java](src/main/java/org/lamz/puzzles/m15_thread/ConcurrencyPuzzle.java) | [ConcurrencyPuzzleTest.java](src/test/java/org/lamz/puzzles/m15_thread/ConcurrencyPuzzleTest.java) | [ ] |
| | 16 | [Java Reflection & Annotation](docs/16-java-reflection-dan-annotation.md) | [MiniDiContainerPuzzle.java](src/main/java/org/lamz/puzzles/m16_reflection/MiniDiContainerPuzzle.java) | [MiniDiContainerPuzzleTest.java](src/test/java/org/lamz/puzzles/m16_reflection/MiniDiContainerPuzzleTest.java) | [ ] |
| | 17 | [Java Validation, HTTP Client & Web Servlet](docs/17-java-validation-dan-http-web.md) | [MiniValidationPuzzle.java](src/main/java/org/lamz/puzzles/m17_validation_http/MiniValidationPuzzle.java) | [MiniValidationPuzzleTest.java](src/test/java/org/lamz/puzzles/m17_validation_http/MiniValidationPuzzleTest.java) | [ ] |
| **Fase 5: Mindset Senior** | 18 | [Design Pattern, SOLID & Clean Architecture](docs/18-java-design-pattern-dan-solid.md) | [BackendPatternPuzzle.java](src/main/java/org/lamz/puzzles/m18_patterns/BackendPatternPuzzle.java) | [BackendPatternPuzzleTest.java](src/test/java/org/lamz/puzzles/m18_patterns/BackendPatternPuzzleTest.java) | [ ] |
| | 19 | [Bridge ke Spring Boot & Checklist Handover Senior](docs/19-bridge-ke-spring-boot.md) | *(Mini Blueprint & Handover)* | — | [ ] |

---

## Cara Menggunakan Repo Ini

1. **Baca modul Markdown** di `docs/` secara berurutan (setiap modul punya penjelasan konsep, contoh kode, jebakan produksi, dan kaitannya dengan Spring Boot).
2. **Pecahkan puzzle teori / tebak output / debug bug** langsung di bagian bawah tiap dokumen (jawaban tersembunyi di `<details>`).
3. **Pecahkan puzzle coding dengan TDD**:
   - Buka file puzzle di `src/main/java/org/lamz/puzzles/...`
   - Implementasikan method yang masih `throw new UnsupportedOperationException("TODO: ...")`
   - Jalankan test modul tersebut di terminal atau langsung klik tombol Run hijau di IntelliJ IDEA:

```powershell
# Windows PowerShell - test 1 modul saja
.\gradlew.bat test --tests "org.lamz.puzzles.m01_dasar.DasarPuzzleTest"

# Cek kompilasi seluruh proyek tanpa menjalankan test yang masih TODO
.\gradlew.bat compileJava compileTestJava
```

4. **Centang `[x]`** pada tabel di atas setelah semua test modul tersebut hijau dan checklist di akhir modul terpenuhi.
5. **Tips Penting**: Jangan langsung loncat ke Spring Boot sebelum **Generics (04)**, **Collection (05)**, **Stream (07)**, **Database/Transaction (14)**, **Concurrency (15)**, dan **Reflection/Annotation (16)** matang. Di situlah rahasia kenapa "sihir" Spring Boot terasa masuk akal!
