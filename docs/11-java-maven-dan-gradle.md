# 11 — Apache Maven & Perbandingan Gradle

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** ⚙️ Engineering Readiness
- **Prasyarat:** Modul 01–03
- **Estimasi Waktu:** 2 jam
- **Latihan:** CLI & inspeksi dependency di repo ini (`build.gradle.kts`)
- **Target Terukur:** Paham cara kerja build tool Java (Maven `pom.xml` & Gradle `build.gradle.kts`), dependency scopes, lifecycle, dan cara melacak konflik versi library.

---

## 🟢 Level 1 — Pemula (Kenapa Butuh Maven/Gradle?)

**Masalah:** Tanpa build tool, kamu harus mengunduh file `.jar` satu per satu dari internet (dan semua `.jar` yang dibutuhkan oleh `.jar` tersebut!).

**Solusi:** Cukup tulis **nama + versi library** di `pom.xml` (Maven) atau `build.gradle.kts` (Gradle), maka build tool otomatis mengunduh, meng-compile, menjalankan test, dan membungkus aplikasi menjadi 1 file `.jar` siap deploy!

### Struktur Folder Standar (Sama di Maven & Gradle!)
```text
src/
├── main/java/        # Kode aplikasi utama
├── main/resources/   # application.yml, logback-spring.xml, file SQL
├── test/java/        # Unit & integration test
└── test/resources/   # Konfigurasi & data fixture test
```

### 3 Koordinat Wajib Library (GAV)
- **`groupId`**: organisasi (`org.springframework.boot`)
- **`artifactId`**: nama library (`spring-boot-starter-web`)
- **`version`**: versi (`3.x.x`)

### Perintah Harian Maven ↔ Gradle
| Tujuan | Maven (`mvn` / `./mvnw`) | Gradle (`./gradlew.bat`) |
| :--- | :--- | :--- |
| Compile kode | `mvn compile` | `.\gradlew.bat compileJava` |
| Jalankan semua test | `mvn test` | `.\gradlew.bat test` |
| Jalankan 1 class test | `mvn test -Dtest=OrderTest` | `.\gradlew.bat test --tests "*OrderTest"` |
| Build JAR (skip test) | `mvn clean package -DskipTests` | `.\gradlew.bat clean bootJar -x test` |
| Lihat pohon dependency | `mvn dependency:tree` | `.\gradlew.bat dependencies` |

---

## 🟡 Level 2 — Menengah (Scope & BOM)

| Maven Scope | Gradle Configuration | Dipakai Untuk |
| :--- | :--- | :--- |
| `compile` | `implementation` | Library kode utama & runtime |
| `runtime` | `runtimeOnly` | JDBC driver PostgreSQL, test launcher |
| `provided` | `compileOnly` | Lombok, Servlet API (disediakan server) |
| `test` | `testImplementation` | JUnit, Mockito, AssertJ, Testcontainers |
| `<dependencyManagement>` | `platform(...)` (BOM) | Mengunci versi seragam tanpa langsung menambahkan jar |

### Maven Build Lifecycle (Berurutan!)
```mermaid
flowchart LR
    V["validate"] --> C["compile"] --> T["test"] --> P["package (JAR/WAR)"] --> I["install (~/.m2)"] --> D["deploy (Registry)"]
```
*(Menjalankan `mvn package` otomatis menjalankan `validate` → `compile` → `test` → `package`.)*

---

## 🔴 Level 3 — Lanjutan & Expert (Debug Version Conflict!)

1. **`NoSuchMethodError` / `NoClassDefFoundError` saat Deploy:** Sering terjadi karena dua library menarik versi `jackson-core` yang berbeda (*transitive dependency conflict*).
   - **Cara lacak:** `mvn dependency:tree -Dverbose` atau `.\gradlew.bat dependencyInsight --dependency jackson-core`.
   - **Solusi:** Kunci versinya di `<dependencyManagement>` (Maven) atau `platform(...)` / constraint (Gradle), atau pakai `<exclusions>`.
2. **Wajib Pakai Wrapper (`mvnw` / `gradlew`):** Agar laptop developer dan server CI memakai versi build tool yang persis sama!
3. **Kenapa JDBC Driver Pakai `runtimeOnly`?** Supaya kode bisnis kita tidak sengaja meng-import class vendor spesifik (`org.postgresql.*`) dan tetap bergantung pada standar `java.sql.*` / JPA!

---

## 🧩 Tantangan & Latihan Praktis

#### 🟢 Latihan CLI
Jalankan perintah berikut di terminal project ini dan cari versi `junit-jupiter` yang dipakai:
```powershell
.\gradlew.bat dependencies --configuration testRuntimeClasspath
```

#### 🟡 Puzzle 11.1 — Kenapa Build di Laptop Hijau tapi Crash `NoSuchMethodError` di Server?
<details><summary>✅ Kunci & Pembahasan</summary>Terjadi <strong>konflik versi transitive dependency</strong> (library lama ikut terbawa dan menang saat runtime classpath disusun). Lacak memakai <code>mvn dependency:tree</code> atau <code>gradlew dependencyInsight</code>, lalu kunci versi dengan BOM/<code>dependencyManagement</code>.</details>

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Paham struktur `src/main` vs `src/test` dan perintah `compile` / `test`.
- **🥈 Silver:** Bisa memetakan scope Maven (`compile`/`runtime`/`provided`/`test`) ke Gradle.
- **🥇 Gold:** Bisa melacak dan memperbaiki konflik versi transitive dependency di project nyata.

Lanjut ke **[12-java-unit-test.md](12-java-unit-test.md)** →
