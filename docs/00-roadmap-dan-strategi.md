# 00 — Roadmap, Tangga Kompetensi & Strategi Menuju Senior Backend

Dokumen ini adalah **kompas utama** seluruh repository. Sebelum mulai membaca Modul 01, luangkan 5 menit di sini agar kamu tahu **posisi kamu sekarang**, **harus lulus kriteria apa di tiap tahap**, dan **bagaimana cara tidak cepat menyerah**.

---

## 1. Visualisasi Tangga Belajar (4 Tingkat Kompetensi)

```mermaid
flowchart TD
    T0["🥉 Tingkat 0 — Pemula (Modul 01–03)<br/>Sintaks Java, OOP Dasar, Tipe Data Aman, Null Safety"]
    T1["🥈 Tingkat 1 — Junior Backend (Modul 04–10)<br/>Generics, Collection, Lambda, Stream, Date/Time, IO, Record & Sealed"]
    T2["⚙️ Tingkat 2 — Engineering Readiness (Modul 11–13)<br/>Maven/Gradle, Unit Test (JUnit/Mockito), Logging SLF4J & i18n"]
    T3["🥇 Tingkat 3 — Mid → Senior / Expert (Modul 14–19)<br/>JDBC & Transaksi, Concurrency/Virtual Thread, Reflection/DI Proxy,<br/>Validation/HTTP, Design Patterns & Spring Boot Handover"]

    T0 --> T1 --> T2 --> T3
```

---

## 2. Dua Putaran Belajar (Metode Spiral — Rahasia Anti-Stuck!)

Jangan memaksa diri langsung menguasai bagian 🔴 **Level 3 (Expert)** di setiap modul pada percobaan pertama. Gunakan **2 putaran**:

- **Putaran 1 (Kecepatan & Pemahaman Utuh — Target 🥉 Bronze + 🥈 Silver):**
  - Baca semua bagian 🟢 **Level 1** & 🟡 **Level 2**, pahami contoh kodenya, dan selesaikan puzzle dasar sampai test hijau.
  - Sekilas baca bagian 🔴 **Level 3** cukup untuk "tahu bahwa jebakan itu ada".
- **Putaran 2 (Kedalaman Senior — Target 🥇 Gold):**
  - Setelah masuk codebase Spring Boot kantor dan mulai menemukan bug nyata, kembali ke bagian 🔴 **Level 3** di modul terkait (misalnya saat ketemu masalah *HikariCP pool habis* → buka Modul 14 Level 3; saat ketemu *@Transactional tidak rollback* → buka Modul 02 + 14 + 16 Level 3!).

---

## 3. Definisi Terukur: Kapan Kamu Boleh Lanjut Modul?

| Status | Arti Praktis | Kriteria |
| :---: | :--- | :--- |
| **🥉 Bronze** | **Paham Konsep Dasar** | Bisa membaca contoh kode di Level 1 tanpa bingung & menjawab minimal 1 puzzle teori |
| **🥈 Silver** | **Siap Pakai di Kerja** | Semua test puzzle coding di modul itu **hijau** + bisa menjelaskan ulang konsep utamanya dalam 3 kalimat tanpa lihat catatan |
| **🥇 Gold** | **Mindset Senior / Expert** | Mengerti trade-off, edge cases, performa/Big-O, & jebakan produksi di Level 3 serta kaitannya dengan Spring Boot |

> **Syarat lanjut ke modul berikutnya:** cukup capai **🥈 Silver** (atau minimal **🥉 Bronze** jika ingin lanjut cepat lalu balik lagi di akhir pekan).

---

## 4. Jadwal Belajar Realistis (12 Minggu, 1,5 Jam/Hari)

| Minggu | Target Modul | Bukti Pencapaian Terukur (Milestone) |
| :---: | :--- | :--- |
| **1** | 01 Java Dasar | Bisa menulis `switch`, loop, array/varargs, `Objects.equals`, `Math.addExact` + `DasarPuzzleTest` hijau |
| **2** | 02 Java OOP | Bisa membuat class ter-encapsulasi, `interface` polymorphism, custom exception, dan `equals`/`hashCode` benar |
| **3** | 03 Standard Classes | Aman pakai `BigDecimal` untuk uang, `Optional.orElseGet`, `StringBuilder`, dan masking log |
| **4** | 04 Generics, 05 Collection | Paham PECS (`? extends`/`? super`), pilih `List`/`Set`/`Map` sesuai Big-O, bikin LRU Cache sendiri |
| **5** | 06 Lambda, 07 Stream | Bisa membuat pipeline `filter`/`map`/`flatMap`/`groupingBy` tanpa loop bersarang rumit |
| **6** | 08 Date/Time, 09 IO/NIO | Bisa konversi WIB ↔ UTC, pakai `Clock` di test, baca CSV streaming aman & cegah *Path Traversal* |
| **7** | 10 Record & Sealed Class | Mampu memodelkan DTO pakai `record` dan state bisnis pakai `sealed interface` + `switch` exhaustive |
| **8** | 11 Maven/Gradle, 12 Unit Test, 13 Logging | Paham lifecycle build & dependency tree, menulis unit test pola AAA, menemukan 3 bug `OrderPriceCalculator`, paham MDC |
| **9** | 14 Database (JDBC & Tx) | Memahami `PreparedStatement`, HikariCP, rollback transaksi, dan pencegahan *lost update* |
| **10** | 15 Thread & Virtual Thread | Paham race condition, deadlock, `ReentrantLock` ordering, `CompletableFuture`, dan Virtual Thread Java 21 |
| **11** | 16 Reflection & Proxy, 17 Validation & HTTP | **Berhasil membuat Mini Spring DI Container & Mini `@Valid` Validator sendiri!** |
| **12** | 18 Design Patterns & SOLID, 19 Bridge Spring Boot | Mampu refactor `if-else` ke Strategy Pattern & menyelesaikan checklist handover bersama senior |

---

## 5. Peta Lengkap: Materi Java → "Sihir" Spring Boot

| Modul Java | Muncul di Spring Boot Sebagai... |
| :--- | :--- |
| 01 Dasar & 02 OOP | Service logic, encapsulation domain, `@RestControllerAdvice` (`RuntimeException`) |
| 03 Standard Classes | `BigDecimal` nominal transaksi, `Optional` dari `findById`, `UUID` request ID |
| 04 Generics | `JpaRepository<Entity, ID>`, `ResponseEntity<T>`, `Page<T>` |
| 05 Collection | Cache in-memory, `Set`/`Map` di Hibernate Entity, dedup data |
| 06 Lambda & 07 Stream | Security DSL, `TransactionTemplate`, mapping Entity → DTO |
| 08 Date/Time & 09 IO | Audit `createdAt` (UTC), scheduler, export/import CSV, file upload aman |
| 10 Record & Sealed | DTO Request/Response immutable, modeling hasil transaksi/payment |
| 11 Maven/Gradle | `pom.xml`/`build.gradle.kts`, starter dependencies, debug version conflict |
| 12 Unit Test | JUnit, Mockito, `@WebMvcTest`, `@DataJpaTest`, Testcontainers |
| 13 Logging & i18n | SLF4J/Logback, `traceId` di MDC, `MessageSource` (`Accept-Language`) |
| 14 Database / JDBC | `@Transactional`, HikariCP connection pool, anti SQL injection, locking |
| 15 Thread / Concurrency | Tomcat multithread request handling, `@Async`, `@Scheduled`, Virtual Threads |
| 16 Reflection & Proxy | Component scan, `@Autowired`, AOP proxy (`@Transactional`), Jackson |
| 17 Validation & HTTP | `@Valid`, Filter Chain, `DispatcherServlet`, `RestClient` + timeout |
| 18 Patterns & SOLID | Strategy `List<PaymentHandler>`, Builder, Decorator/Proxy, Repository |

---

## 6. Kebiasaan Wajib Saat Membaca Modul

1. **Ketik sendiri, jangan copy-paste!** Tangan yang mengetik sintaks Java jauh lebih cepat hafal daripada mata yang membaca.
2. **Gunakan Hint bertahap:** Di setiap puzzle ada bagian `💡 Hint`. Baca Hint 1 dulu, coba lagi 5 menit, baru buka Hint 2 jika masih mentok.
3. **Bandingkan dengan kode kantor (read-only):** Setiap selesai 1 modul, cari 1 file di repo kantor yang memakai konsep tersebut. Di situlah teori berubah jadi pengalaman nyata!
4. **Catat istilah asing:** Jika ada satu baris kode atau sintaks yang terasa asing (seperti `int...` atau `Objects.equals`), tanyakan — jangan dilewati!

> Siap mendaki tangga pertama? Buka **[01-java-dasar.md](01-java-dasar.md)**!
