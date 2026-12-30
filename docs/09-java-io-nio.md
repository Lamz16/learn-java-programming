# 09 — Java IO & NIO (File, Streaming & Keamanan Path)

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥈 Junior → Mid Backend
- **Prasyarat:** Modul 02 (Exception) & Modul 07 (Stream)
- **Estimasi Waktu:** 2–3 jam
- **Puzzle Coding:** [IoNioPuzzle.java](../src/main/java/org/lamz/puzzles/m09_io_nio/IoNioPuzzle.java) · **Test:** [IoNioPuzzleTest.java](../src/test/java/org/lamz/puzzles/m09_io_nio/IoNioPuzzleTest.java)
- **Target Terukur:** Menulis/membaca file dengan `Path`/`Files` + `UTF-8` + `try-with-resources`, streaming file besar tanpa OOM, dan mengamankan endpoint file dari *Path Traversal* & *arbitrary upload*.

---

## 🟢 Level 1 — Pemula (`Path`, `Files` & `try-with-resources`)

```java
// Membuat parent directory & menulis UTF-8 eksplisit (Windows dev = Linux prod!)
if (targetPath.getParent() != null) {
    Files.createDirectories(targetPath.getParent());
}
Files.writeString(targetPath, content, StandardCharsets.UTF_8);

// Membaca CSV secara streaming (aman untuk file ratusan MB) + WAJIB try-with-resources!
try (Stream<String> lines = Files.lines(csvPath, StandardCharsets.UTF_8)) {
    return lines
        .skip(1)
        .filter(l -> !l.isBlank())
        .map(l -> l.split(",", -1)) // -1 menjaga kolom kosong di ujung!
        .map(cols -> new CsvUser(cols[0].strip(), cols[1].strip(), cols[2].strip()))
        .toList();
}
```

---

## 🟡 Level 2 — Menengah (Keamanan Upload & Streaming ke S3/Storage)

- **Path Traversal Defense:**
  ```java
  Path base = baseDir.toAbsolutePath().normalize();
  Path target = base.resolve(userFileName).normalize();
  if (!target.startsWith(base)) {
      throw new SecurityException("Path traversal terdeteksi: " + userFileName);
  }
  ```
- **Realita Produksi (Kubernetes / Multi-Replica):** Jangan simpan file upload user permanen di disk lokal container! Saat pod restart atau di-scale ke 3 replica, file akan hilang/tidak ditemukan replica lain. Upload ke **Object Storage (S3 / MinIO / GCS)** dengan nama file **UUID acak** (jangan pakai nama file asli dari user!) dan validasi ukuran + MIME/magic bytes.
- **CSV Injection (Excel Formula):** Saat export CSV dari input user yang dimulai `=`, `+`, `-`, `@` (mis. `=CMD|' /C calc'!A0`), prefix atau escape agar tidak dieksekusi saat admin membukanya di Excel!

---

## 🔴 Level 3 — Lanjutan & Expert (War Stories)

### 💀 War Story #1 — `java.io.IOException: Too many open files` Setelah 6 Jam Running!
- **Gejala:** Awalnya normal. Setelah 6 jam traffic stabil, seluruh API (bahkan yang tidak membaca file!) ikut crash karena tidak bisa membuka socket HTTP/DB baru!
- **Root Cause:** Ada util yang memanggil `Files.lines(path).count()` dan `Files.list(dir).toList()` **tanpa `try-with-resources`**! Di Linux, batas *file descriptor* (`ulimit -n`) habis dimakan handle file yang bocor — dan socket TCP DB juga memakai file descriptor!
- **Fix:** **Semua** `Stream` dari `Files.lines`/`Files.list`/`Files.walk`, serta semua `InputStream`/`OutputStream`/`Reader`/`Writer`, **WAJIB** di dalam `try (...)`.

### 💀 War Story #2 — Upload 400 MB Mematikan Pod Production
- **Root Cause:** `byte[] data = file.getBytes();` diikuti 3 user upload bersamaan = >1,2 GB Heap habis → `OOMKilled`.
- **Fix:** Batasi ukuran upload (`spring.servlet.multipart.max-file-size`) dan gunakan streaming (`input.transferTo(output)`).

### Kenapa Java Native Serialization (`ObjectInputStream`) Dilarang?
Lambat, rapuh saat struktur class berubah, dan menjadi sumber utama kerentanan **Remote Code Execution (RCE)** di dunia Java. Gunakan **JSON (Jackson)** atau Protobuf!

---

## 🧩 Tantangan Puzzle Bertingkat
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m09_io_nio.IoNioPuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟡 | `resolveSafePath` | <details><summary>💡 Hint</summary>Normalize kedua path; lempar <code>SecurityException</code> bila <code>!target.startsWith(base)</code>.</details> |
| 🟢 | `readUsersCsv` | <details><summary>💡 Hint</summary>Lihat contoh <code>try (Stream&lt;String&gt; lines = Files.lines(...))</code> di Level 1.</details> |
| 🟢 | `writeUtf8CreatingParents` | <details><summary>💡 Hint</summary><code>if (targetPath.getParent() != null) Files.createDirectories(...);</code> lalu <code>Files.writeString(..., UTF_8);</code>.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa baca/tulis file UTF-8 dengan `Path`/`Files` + `try-with-resources`.
- **🥈 Silver:** Semua test di `IoNioPuzzleTest` **hijau** termasuk proteksi Path Traversal.
- **🥇 Gold:** Bisa menjelaskan *file descriptor leak* yang melumpuhkan socket DB, arsitektur upload S3/MinIO untuk multi-pod, dan CSV formula injection.

Lanjut ke **[10-java-modern-records-sealed.md](10-java-modern-records-sealed.md)** →
