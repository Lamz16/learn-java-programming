# 00 — Roadmap, Tangga Kompetensi & Strategi Menuju Senior Backend

Dokumen ini adalah **kompas utama** seluruh repository — dirancang langsung dari sudut pandang seorang **Senior Backend Engineer yang menyiapkan penerusnya** agar siap menggantikan peran produksi secara tenang, terukur, dan bebas panik.

---

## 1. Visualisasi Tangga Belajar (5 Tingkat Kompetensi)

```mermaid
flowchart TD
    T0["🥉 Tingkat 0 — Pemula (Modul 01–03)<br/>Sintaks Java, OOP Dasar, BigDecimal, Optional, Null Safety"]
    T1["🥈 Tingkat 1 — Junior Backend (Modul 04–10)<br/>Generics, Collection, Lambda, Stream, Date/Time, IO, Record & Sealed"]
    T2["⚙️ Tingkat 2 — Engineering Readiness (Modul 11–13)<br/>Maven/Gradle, JUnit/Testcontainers, Logging SLF4J/MDC & i18n"]
    T3["🥇 Tingkat 3 — Mid → Senior Java (Modul 14–19)<br/>JDBC/HikariCP/ACID, Concurrency/Virtual Thread, Reflection/AOP Proxy,<br/>Validation/HTTP, Strategy/Outbox & Plan 30-60-90 Hari"]
    T4["🛡️ Tingkat 4 — Production Field Manuals (Modul 20–22)<br/>Spring Boot Core/Config, REST + JPA/Hibernate + SQL Tuning,<br/>Spring Security + Resilience + On-Call Runbook 02:00 Pagi"]

    T0 --> T1 --> T2 --> T3 --> T4
```

---

## 2. Dua Putaran Belajar (Metode Spiral — Anti-Stuck!)

Jangan memaksa diri langsung menghafal seluruh bagian 🔴 **Level 3 (War Stories & Expert)** pada putaran pertama:
- **Putaran 1 (Target 🥉 Bronze + 🥈 Silver):** Baca 🟢 Level 1 & 🟡 Level 2, pahami contoh kode, selesaikan semua puzzle sampai hijau. Baca sekilas 🔴 Level 3 supaya kamu *tahu jebakan itu ada*.
- **Putaran 2 (Target 🥇 Gold):** Saat masuk codebase kantor dan ketemu masalah nyata (mis. N+1 query, HikariCP pool penuh, `@Transactional` tidak rollback, `Long == Long`), buka ulang 🔴 Level 3 dan Field Manual `20`–`22` sebagai buku saku harian!

---

## 3. Definisi Terukur Kelulusan Modul

| Status | Arti Praktis | Kriteria |
| :---: | :--- | :--- |
| **🥉 Bronze** | **Paham Konsep** | Bisa membaca contoh kode Level 1 tanpa bingung & menjawab minimal 1 puzzle teori |
| **🥈 Silver** | **Siap Pakai Kerja** | Semua test puzzle coding **hijau** + kode bersih lolos standar PR Review senior + bisa menjelaskan ulang dalam 3 kalimat |
| **🥇 Gold** | **Mindset Senior / On-Call Ready** | Paham war stories, trade-off, edge cases, performa/Big-O, serta cara diagnosa di production |

---

## 4. Jadwal Belajar Realistis (14 Minggu, 1,5 Jam/Hari)

| Minggu | Target Modul | Bukti Pencapaian Terukur (Milestone) |
| :---: | :--- | :--- |
| **1–3** | 01–03 (Fondasi Java) | `DasarPuzzleTest`, `OopPuzzleTest`, `StandardClassesPuzzleTest` hijau; aman `Objects.equals`, `BigDecimal`, `Optional` |
| **4–7** | 04–10 (Data, Functional & Modern Java) | `Generics` s/d `ModernJava` hijau; paham PECS, LRU Cache, `flatMap`/`groupingBy`, WIB↔UTC, Path Traversal, `sealed`/`record` |
| **8** | 11–13 (Tooling, Testing & Logging) | Paham `dependencyInsight`, selesaikan bug hunt `OrderPriceCalculator`, paham `MDC` & masking secret |
| **9** | 14 (Database JDBC, Pool & Locking) | `MiniConnectionAndTxPuzzleTest` hijau; paham TX-1 → HTTP → TX-2 & anti *Lost Update* |
| **10** | 15 (Thread, Concurrency & Virtual Thread) | `ConcurrencyPuzzleTest` hijau; paham deadlock-free lock ordering, bounded executor, & `jcmd Thread.print` |
| **11** | 16–17 (Reflection, Proxy, Validation & HTTP) | **Berhasil membangun Mini Spring DI Container & Mini `@Valid` Validator sendiri!** |
| **12** | 18–19 (Patterns, Outbox & Handover KT) | `BackendPatternPuzzleTest` hijau; jadwal sesi KT bersama senior memakai checklist Modul 19 |
| **13** | 20–21 (Spring Boot Core, JPA & SQL Tuning) | `ProductionReliabilityPuzzleTest` (`IdempotencyGuard` + `KeysetPaginator`) hijau; paham N+1, Flyway Expand-Contract, `EXPLAIN ANALYZE` |
| **14** | 22 + Capstone Mini Wallet API | `TokenBucketRateLimiter` hijau; paham BOLA/IDOR, Docker `-XX:MaxRAMPercentage=75.0`, dan siap *shadow on-call*! |

---

## 5. Git & PR Hygiene (Kebiasaan Harian Senior)
Sambil mengerjakan puzzle di repo ini, latih kebiasaan commit & PR profesional:
- **Scope commit akurat:** Jika mengubah kode puzzle Modul 01, pakai `feat(m01): implement DasarPuzzle solutions` (bukan `docs(...)` dan pastikan nomor modulnya cocok!).
- **Pesan exception selalu punya konteks:** `throw new IllegalArgumentException("n harus >= 0: " + n);` — jangan `throw new IllegalArgumentException();` kosong.
- **Jangan commit perubahan `.idea/*` tak relevan** ke repository tim.
- **Sederhanakan boolean return:** `return reversed.equals(cleanText);` daripada `if (...) return true; else return false;`.

> Siap melanjutkan? Cek hasil review singkat di Modul 01 atau langsung lompat ke **[02-java-oop.md](02-java-oop.md)**!
