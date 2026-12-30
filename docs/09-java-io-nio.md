# 09 — Java IO & NIO (File, Streaming & Keamanan Path)

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥈 Junior → Mid Backend
- **Prasyarat:** Modul 02 (Exception) & Modul 07 (Stream)
- **Estimasi Waktu:** 2–3 jam
- **Puzzle Coding:** [IoNioPuzzle.java](../src/main/java/org/lamz/puzzles/m09_io_nio/IoNioPuzzle.java) · **Test:** [IoNioPuzzleTest.java](../src/test/java/org/lamz/puzzles/m09_io_nio/IoNioPuzzleTest.java)
- **Target Terukur:** Bisa membaca/menulis file secara aman dengan `Path`/`Files` + `UTF-8` + `try-with-resources`, memproses CSV streaming, dan mencegah serangan *Path Traversal*.

---

## 🟢 Level 1 — Pemula (`Path`, `Files`, & `try-with-resources`)

Di Java modern, pakai **`java.nio.file.Path`** dan **`Files`** (bukan `java.io.File` lama):
```java
Path file = Path.of("data", "halo.txt");

// Pastikan folder induknya ada dulu sebelum menulis!
if (file.getParent() != null) {
    Files.createDirectories(file.getParent());
}
Files.writeString(file, "Halo Java!", StandardCharsets.UTF_8);

// Membaca file kecil sekaligus
String isi = Files.readString(file, StandardCharsets.UTF_8);
```
*(Selalu tulis `StandardCharsets.UTF_8` secara eksplisit agar tidak berubah-ubah antara laptop Windows dan server Linux!)*

### Apa Itu `try-with-resources`?
Setiap file/koneksi yang dibuka **harus ditutup**. Kalau lupa menutup, OS bisa kehabisan jatah file (*"Too many open files"*). Dengan `try (...)`, Java **otomatis menutupnya** walaupun terjadi error:
```java
// Membaca file besar per baris (hemat memory!)
try (Stream<String> lines = Files.lines(csvPath, StandardCharsets.UTF_8)) {
    return lines
        .skip(1)                       // lewati header
        .filter(l -> !l.isBlank())     // lewati baris kosong
        .map(line -> line.split(","))  // pecah kolom CSV
        .map(cols -> new CsvUser(cols[0].strip(), cols[1].strip(), cols[2].strip()))
        .toList();
}
```

---

## 🟡 Level 2 — Menengah (Byte vs Char & Keamanan Upload)

- **Byte (`InputStream`/`OutputStream`):** data biner (gambar, PDF, ZIP). Untuk menyalin tanpa makan RAM besar: `input.transferTo(output)`.
- **Char (`Reader`/`Writer`):** teks (CSV, JSON, log).
- **Celah *Path Traversal*:** Jika endpoint menerima `filename = "../../etc/passwd"` dari user:
  ```java
  Path normalizedBase = baseDir.toAbsolutePath().normalize();
  Path target = normalizedBase.resolve(userFileName).normalize();
  if (!target.startsWith(normalizedBase)) {
      throw new SecurityException("Path traversal terdeteksi!");
  }
  ```

---

## 🔴 Level 3 — Lanjutan & Expert (Jebakan Produksi)

1. **`Files.lines()` tanpa `try-with-resources`:** Membuka file descriptor OS yang tidak pernah tertutup setelah `count()`/`toList()` selesai → crash *"Too many open files"* di Linux!
2. **`Files.readAllBytes()` pada upload ratusan MB:** Beberapa user upload bersamaan → OutOfMemoryError (OOM Killed di Kubernetes!). Wajib streaming!
3. **Hindari Java Native Serialization (`ObjectInputStream`):** Lambat, rapuh saat class berubah, dan berisiko celah keamanan RCE. Pakai **JSON (Jackson)** atau Protobuf!

---

## 🧩 Tantangan Puzzle Bertingkat

### A. Puzzle Teori
#### 🟡 Puzzle 9.1 — Bug Tersembunyi di `Files.lines()`
`public long countLines(Path p) throws IOException { return Files.lines(p).count(); }` — apa risikonya di server?
<details><summary>✅ Kunci & Pembahasan</summary><strong>File Descriptor Leak!</strong> Wajib dibungkus <code>try (Stream&lt;String&gt; lines = Files.lines(p, StandardCharsets.UTF_8)) { return lines.count(); }</code>.</details>

---

### B. Puzzle Coding (TDD di [IoNioPuzzle.java](../src/main/java/org/lamz/puzzles/m09_io_nio/IoNioPuzzle.java))

Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m09_io_nio.IoNioPuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟡 | `resolveSafePath(Path, String)` | <details><summary>💡 Hint</summary><code>base = baseDir.toAbsolutePath().normalize()</code>, <code>target = base.resolve(userFileName).normalize()</code>. Jika <code>!target.startsWith(base)</code> lempar <code>SecurityException</code>.</details> |
| 🟢 | `readUsersCsv(Path)` | <details><summary>💡 Hint</summary>Lihat contoh lengkap <code>try (Stream&lt;String&gt; lines = Files.lines(...))</code> di Level 1 di atas!</details> |
| 🟢 | `writeUtf8CreatingParents(Path, String)` | <details><summary>💡 Hint</summary>Cek <code>if (targetPath.getParent() != null) Files.createDirectories(targetPath.getParent());</code> lalu <code>Files.writeString(targetPath, content, StandardCharsets.UTF_8);</code>.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa membaca/menulis file teks UTF-8 dengan `Files` dan membuat parent directory otomatis.
- **🥈 Silver:** Semua test di `IoNioPuzzleTest` **hijau** termasuk proteksi *Path Traversal*.
- **🥇 Gold:** Paham bahaya *file descriptor leak*, OOM saat file besar, dan kenapa native Java serialization dihindari.

Lanjut ke **[10-java-modern-records-sealed.md](10-java-modern-records-sealed.md)** →
