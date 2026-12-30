# 11 — Java Apache Maven & Perbandingan Gradle

> *Modul ini berfokus pada pemahaman build tool & latihan CLI. Repo ini memakai **Gradle Kotlin DSL** (`build.gradle.kts`), namun kurikulum PZN memakai **Apache Maven** (`pom.xml`). Kamu WAJIB paham keduanya karena codebase kantor bisa memakai salah satunya!*

## 1. Tujuan & Relevansi Spring Boot
Di project Spring Boot nyata, senior sering harus:
- Mengatasi **dependency version conflict** (mis. dua library menarik versi Jackson berbeda → `NoSuchMethodError`!).
- Mengatur **multi-module project** (`common`, `domain`, `api`, `worker`).
- Mengelola **BOM (Bill of Materials)** seperti `spring-boot-starter-parent`.
- Mengoptimalkan build CI/CD (`mvn -DskipTests package` vs `./gradlew build`).

---

## 2. Anatomi & Lifecycle Apache Maven (`pom.xml`)

### Struktur Standar Proyek (Sama di Maven & Gradle!)
```
src/
├── main/java/        # Source code produksi
├── main/resources/   # application.yml, logback-spring.xml, migration SQL
├── test/java/        # Unit & integration test
└── test/resources/   # application-test.yml, fixture data
```

### Koordinat Dependency (GAV)
- `groupId` (`org.springframework.boot`)
- `artifactId` (`spring-boot-starter-web`)
- `version` (`3.x.x`)

### Maven Dependency Scopes vs Gradle Configurations
| Maven Scope | Gradle Equivalent | Dipakai Untuk |
| :--- | :--- | :--- |
| `compile` (default) | `implementation` | Library yang dipakai kode utama & runtime |
| `runtime` | `runtimeOnly` | Driver DB (PostgreSQL JDBC), platform launcher |
| `provided` | `compileOnly` | Lombok, Servlet API (disediakan container) |
| `test` | `testImplementation` | JUnit, Mockito, AssertJ, Testcontainers |
| *(dependencyManagement)* | `platform(...)` (BOM) | Mengunci versi seragam tanpa langsung menambahkan jar |

### Maven Build Lifecycle (Berurutan!)
```mermaid
flowchart LR
    V["validate"] --> C["compile"] --> T["test"] --> P["package (JAR/WAR)"] --> I["install (~/.m2)"] --> D["deploy (Registry)"]
```
*(Perintah `mvn clean package` akan menjalankan `clean`, lalu `validate` → `compile` → `test` → `package`).*

### Perintah Harian Maven ↔ Gradle
| Tujuan | Maven (`mvn` / `./mvnw`) | Gradle (`./gradlew`) |
| :--- | :--- | :--- |
| Compile kode utama | `mvn compile` | `./gradlew.bat compileJava` |
| Jalankan semua test | `mvn test` | `./gradlew.bat test` |
| Jalankan 1 class test | `mvn test -Dtest=OrderTest` | `./gradlew.bat test --tests "*OrderTest"` |
| Build JAR (skip test) | `mvn clean package -DskipTests` | `./gradlew.bat clean bootJar -x test` |
| Cek pohon dependency (debug conflict!) | `mvn dependency:tree` | `./gradlew.bat dependencies` |

---

## 3. Contoh `pom.xml` vs `build.gradle.kts`

**Maven (`pom.xml`)**:
```xml
<dependencies>
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>6.0.0</version>
        <scope>test</scope>
    </dependency>
</dependencies>
```

**Gradle Kotlin DSL (`build.gradle.kts` di repo ini!)**:
```kotlin
dependencies {
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
```

### Multi-Module Architecture (Pola Umum di Perusahaan)
- Root `pom.xml` (`<packaging>pom</packaging>`) atau `settings.gradle.kts` (`include("common", "api")`).
- Versi dependency dipusatkan di `<dependencyManagement>` (Maven) atau `gradle/libs.versions.toml` Version Catalog (Gradle).

---

## 4. Jebakan Umum (Production Gotchas)

1. **Transitive Dependency Conflict**: Library A butuh `jackson-core:2.18`, Library B butuh `jackson-core:2.14`. Akibatnya muncul `NoClassDefFoundError` atau `NoSuchMethodError` di runtime!
   - **Cara debug**: Jalankan `mvn dependency:tree` atau `./gradlew dependencies --configuration runtimeClasspath`.
   - **Solusi**: Gunakan `<dependencyManagement>` (Maven) / `platform` BOM (Gradle) atau `<exclusions>`.
2. **Tidak pakai Wrapper (`mvnw` / `gradlew`)**: Versi build tool beda antara laptop dev dan CI server → build "jalan di laptopku tapi gagal di Jenkins/GitHub Actions"!
3. **Hardcode `<version>` di Spring Boot Starters**: Kalau sudah pakai `spring-boot-starter-parent` / Spring Boot BOM, biarkan versi dikelola oleh BOM agar semua library kompatibel!

---

## 5. Puzzle & Latihan Praktis

### Puzzle 11.1 — Diagnosa Error `NoSuchMethodError`
Saat deploy ke staging, aplikasi langsung crash dengan `java.lang.NoSuchMethodError: 'void com.example.Lib.newMethod()'`, padahal saat compile di IDE tidak ada error. Apa kemungkinan penyebab terbesar dan perintah apa yang kamu jalankan pertama kali?
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Kemungkinan besar ada **konflik versi transitive dependency** (saat compile atau di IDE terbaca versi baru, tetapi di classpath runtime yang terpilih adalah versi lama!). Jalankan `mvn dependency:tree -Dverbose` (Maven) atau `./gradlew.bat dependencyInsight --dependency <nama-lib>` (Gradle) untuk menemukan siapa yang menarik versi lama, lalu seragamkan lewat BOM/`dependencyManagement`/`exclusions`.
</details>

### Puzzle 11.2 — Kenapa `runtimeOnly` untuk PostgreSQL Driver?
Kenapa JDBC driver PostgreSQL sebaiknya memakai scope `runtime` / `runtimeOnly`, bukan `compile` / `implementation`?
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Karena kode bisnis dan repository kita seharusnya hanya bergantung pada **abstraksi standar `java.sql.*` (JDBC)** atau JPA, bukan class internal driver PostgreSQL (`org.postgresql.*`). Dengan `runtimeOnly`, compiler menjaga agar tidak ada kode yang secara tidak sengaja terikat langsung ke vendor database tertentu!
</details>

### Latihan CLI di Repo Ini
Coba jalankan perintah ini di terminal workspace kamu:
```powershell
.\gradlew.bat compileJava compileTestJava
.\gradlew.bat dependencies --configuration testRuntimeClasspath
```

---

## 6. Checklist Sebelum Lanjut
- [ ] Saya paham struktur standar `src/main/java`, `src/main/resources`, `src/test/java`.
- [ ] Saya bisa memetakan scope Maven (`compile`/`runtime`/`provided`/`test`) ke Gradle.
- [ ] Saya tahu cara melacak konflik versi transitive dependency.

Lanjut ke **[12-java-unit-test.md](12-java-unit-test.md)** →
