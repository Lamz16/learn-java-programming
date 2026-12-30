# 11 — Apache Maven & Perbandingan Gradle

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** ⚙️ Engineering Readiness
- **Prasyarat:** Modul 01–03
- **Estimasi Waktu:** 2 jam
- **Latihan:** CLI & inspeksi dependency di repo ini (`build.gradle.kts`)
- **Target Terukur:** Menguasai koordinat GAV, lifecycle Maven/Gradle, scope dependency, multi-module repo, serta mampu mendiagnosis **dependency conflict** & supply-chain security scan.

---

## 🟢 Level 1 — Pemula (Apa yang Dilakukan Build Tool?)

Build tool otomatis mengunduh library (beserta transitive dependency-nya), meng-compile `.java` → `.class`, menjalankan test, dan memaketkan menjadi `.jar` siap jalan di Docker.

**Struktur Standar (identik di Maven & Gradle):** `src/main/java`, `src/main/resources`, `src/test/java`, `src/test/resources`.

| Tujuan | Maven (`mvn` / `./mvnw`) | Gradle (`.\gradlew.bat`) |
| :--- | :--- | :--- |
| Compile | `mvn compile` | `.\gradlew.bat compileJava` |
| Run semua test | `mvn test` | `.\gradlew.bat test` |
| Run 1 class test | `mvn test -Dtest=OrderTest` | `.\gradlew.bat test --tests "*OrderTest"` |
| Build JAR (skip test) | `mvn clean package -DskipTests` | `.\gradlew.bat clean bootJar -x test` |
| Lacak pohon dependency | `mvn dependency:tree -Dverbose` | `.\gradlew.bat dependencies` |
| Cari asal 1 versi lib | `mvn dependency:tree -Dincludes=com.fasterxml.jackson.core` | `.\gradlew.bat dependencyInsight --dependency jackson-core` |

---

## 🟡 Level 2 — Menengah (Scope, BOM & Multi-Module)

| Maven Scope | Gradle Configuration | Pemakaian Nyata |
| :--- | :--- | :--- |
| `compile` | `implementation` | Spring Web, domain library |
| `runtime` | `runtimeOnly` | PostgreSQL JDBC driver (cegah kode terikat vendor!) |
| `provided` | `compileOnly` | Lombok, Servlet API |
| `test` | `testImplementation` | JUnit, Mockito, AssertJ, Testcontainers |
| `<dependencyManagement>` | `platform(...)` (BOM) | Kunci versi seragam lintas seluruh module |

```mermaid
flowchart LR
    V["validate"] --> C["compile"] --> T["test"] --> P["package (JAR)"] --> I["install (~/.m2)"] --> D["deploy (Nexus/Artifactory)"]
```
*(Selalu gunakan **Wrapper `./mvnw` atau `./gradlew`**, jangan mengandalkan `mvn` global agar versi laptop dev = versi CI server!)*

---

## 🔴 Level 3 — Lanjutan & Expert (War Stories Build & CI/CD)

### 💀 War Story #1 — `NoSuchMethodError` Hanya di Production!
- **Gejala:** Compile & unit test hijau di laptop; saat deploy ke staging aplikasi langsung crash `java.lang.NoSuchMethodError: com.fasterxml.jackson.databind.ObjectMapper...`!
- **Root Cause:** Library pihak ketiga (mis. SDK payment lama) menarik `jackson-core:2.13` sementara Spring Boot butuh `jackson-core:2.17`. Karena perbedaan aturan resolusi transitive dependency, versi lama masuk ke fat JAR.
- **Playbook Diagnosa:**
  1. Jalankan `mvn dependency:tree -Dverbose` (Maven) atau `.\gradlew.bat dependencyInsight --dependency jackson-core --configuration runtimeClasspath` (Gradle).
  2. Kunci versi lewat BOM (`<dependencyManagement>` / `platform(...)`) atau `<exclusions>` pada SDK nakal tersebut.
  3. Tambahkan plugin **Enforcer** (Maven) atau `resolutionStrategy.failOnVersionConflict()` bila diperlukan untuk mencegah terulang!

### Checklist Build Produksi Senior
1. **Jangan hardcode versi starter Spring Boot:** Biarkan `spring-boot-starter-parent` / Spring Boot BOM mengatur kompatibilitas seluruh ecosystem.
2. **Jangan skip test permanen di CI (`-DskipTests`):** Hanya untuk build darurat atau layer caching Docker yang test-nya sudah jalan di stage sebelumnya!
3. **Cache dependency di CI/CD** (`~/.m2/repository` atau `~/.gradle/caches`) agar build 30 detik, bukan 6 menit!
4. **Update keamanan rutin:** Pantau CVE library (Jackson, Log4j, Spring Security, Netty) lewat Dependabot/Renovate/Trivy!

---

## 🧩 Latihan Praktis
Jalankan di PowerShell repo ini dan catat dari mana versi `junit-jupiter` berasal:
```powershell
.\gradlew.bat dependencyInsight --dependency junit-jupiter --configuration testRuntimeClasspath
```

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Paham struktur proyek & perintah `compile` / `test`.
- **🥈 Silver:** Bisa memetakan scope Maven ↔ Gradle dan memahami BOM.
- **🥇 Gold:** Bisa mendiagnosis dan memperbaiki `NoSuchMethodError` akibat transitive dependency conflict.

Lanjut ke **[12-java-unit-test.md](12-java-unit-test.md)** →
