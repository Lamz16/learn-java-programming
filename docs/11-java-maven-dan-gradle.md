# 11 — Apache Maven & Gradle (Workshop Build Tool & Debug Dependency)

> **Catatan Cara Baca:** Kamu mungkin bertanya: *"Kalau saya belajar Java pakai PZN yang pakai Maven (`pom.xml`), kenapa repo ini pakai Gradle (`build.gradle.kts`)?"* Karena di dunia kerja Indonesia kamu akan bertemu **keduanya**! Di modul ini kita bedah mekanisme keduanya baris demi baris supaya kamu nyaman di repo mana pun.

---

## 1. Apa yang Sebenarnya Terjadi Saat Build Tool Dijalankan?

Tanpa build tool, kamu harus mengunduh file `.jar` secara manual dari browser, memasukkannya ke folder `lib/`, lalu pusing mencari dependency turunan (*transitive*) yang dibutuhkan library itu.

Dengan **Maven** atau **Gradle**, kamu cukup menuliskan **3 identitas library (GAV)**:
- **`groupId`**: organisasi (`org.junit.jupiter`)
- **`artifactId`**: nama library (`junit-jupiter`)
- **`version`**: versi (`6.0.0`)

Build tool lalu mengunduh `.jar` (dan seluruh keturunannya!) dari **Maven Central** ke cache lokal (`~/.m2/repository` untuk Maven, `~/.gradle/caches` untuk Gradle).

### Struktur Folder Proyek Standar (Sama Persis!)
```text
my-backend/
├── src/main/java/        # Kode aplikasi produksi
├── src/main/resources/   # application.yml, logback-spring.xml, file SQL Flyway
├── src/test/java/        # Unit & integration test
├── src/test/resources/   # Konfigurasi & data test
├── pom.xml               # (Maven)  ATAU  build.gradle.kts + settings.gradle.kts (Gradle)
└── mvnw / mvnw.cmd       # (Maven)  ATAU  gradlew / gradlew.bat (Gradle Wrapper!)
```

---

## 2. Membaca `pom.xml` vs `build.gradle.kts` Baris demi Baris

**Contoh `pom.xml` (Apache Maven):**
```xml
<project>
    <groupId>org.lamz</groupId>
    <artifactId>learning-java</artifactId>
    <version>1.0-SNAPSHOT</version>

    <properties>
        <maven.compiler.release>21</maven.compiler.release>
    </properties>

    <!-- BOM: menyeragamkan versi seluruh library JUnit -->
    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.junit</groupId>
                <artifactId>junit-bom</artifactId>
                <version>6.0.0</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <dependencies>
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <scope>test</scope> <!-- hanya tersedia di src/test! -->
        </dependency>
    </dependencies>
</project>
```

**Padanannya di `build.gradle.kts` (yang ADA di repo ini!):**
```kotlin
plugins { id("java") }

group = "org.lamz"
version = "1.0-SNAPSHOT"

repositories { mavenCentral() }

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test { useJUnitPlatform() }
```

### Kamus Scope Dependency (Maven ↔ Gradle)
| Maven `<scope>` | Gradle | Kapan Masuk Classpath? | Contoh Nyata |
| :--- | :--- | :--- | :--- |
| `compile` | `implementation` | Compile + Runtime | Spring Web, Jackson |
| `runtime` | `runtimeOnly` | **Runtime saja** | PostgreSQL JDBC Driver (agar kode bisnis tak terikat `org.postgresql.*`!) |
| `provided` | `compileOnly` | Compile saja | Lombok, Servlet API |
| `test` | `testImplementation` | Test saja (`src/test`) | JUnit, Mockito, Testcontainers |

---

## 3. Memahami Lifecycle & Perintah Harian

```text
Maven:  clean  ->  validate  ->  compile  ->  test  ->  package (.jar)  ->  install (~/.m2)  ->  deploy
```
Menjalankan `mvn clean package` akan otomatis menghapus folder `target/`, meng-compile, menjalankan semua test, lalu menghasilkan file `.jar`!

| Tujuan | Maven | Gradle (Windows PowerShell) |
| :--- | :--- | :--- |
| Compile kode utama | `mvn compile` | `.\gradlew.bat compileJava` |
| Jalankan semua test | `mvn test` | `.\gradlew.bat test` |
| Jalankan 1 class test | `mvn test -Dtest=DasarPuzzleTest` | `.\gradlew.bat test --tests "*DasarPuzzleTest"` |
| Build JAR (skip test) | `mvn clean package -DskipTests` | `.\gradlew.bat clean bootJar -x test` |
| Cek pohon dependency | `mvn dependency:tree -Dverbose` | `.\gradlew.bat dependencies` |
| Lacak asal 1 library | `mvn dependency:tree -Dincludes=org.junit` | `.\gradlew.bat dependencyInsight --dependency junit-jupiter` |

---

## 4. Praktik Langsung: Lacak Dependency di Repo Ini!

Jalankan perintah ini di terminal workspace kamu:
```powershell
.\gradlew.bat dependencyInsight --dependency junit-jupiter --configuration testRuntimeClasspath
```
Perhatikan bagaimana Gradle menampilkan **siapa yang menarik versi `6.0.0`** (yakni `junit-bom:6.0.0`!).

---

## 5. Catatan Senior: Cara Mengatasi Insiden `NoSuchMethodError`
- **Gejala:** Hijau di IntelliJ, crash `NoSuchMethodError` begitu deploy ke server!
- **Penyebab:** *Transitive dependency conflict* — Library A menarik `jackson-core:2.13`, Spring Boot butuh `jackson-core:2.17`.
- **Langkah Perbaikan:**
  1. Jalankan `mvn dependency:tree -Dverbose` / `.\gradlew.bat dependencyInsight --dependency jackson-core --configuration runtimeClasspath`.
  2. Kunci versi via BOM (`<dependencyManagement>` / `platform(...)`) atau `<exclusions>` pada dependency bermasalah.
- **Selalu pakai wrapper (`./mvnw` / `.\gradlew.bat`)** supaya versi laptop developer = versi CI server!

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa membedakan `src/main` vs `src/test` dan menjalankan `compile`/`test`.
- **🥈 Silver:** Bisa membaca `pom.xml` & `build.gradle.kts` dan memetakan scope `compile`/`runtime`/`provided`/`test`.
- **🥇 Gold:** Bisa melacak dan menyelesaikan konflik transitive dependency dengan `dependency:tree` / `dependencyInsight`.

Lanjut ke **[12-java-unit-test.md](12-java-unit-test.md)** →
