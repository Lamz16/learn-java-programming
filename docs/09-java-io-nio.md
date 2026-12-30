# 09 — Java IO & NIO (Workshop Lengkap: File, Streaming & Keamanan)

> **Catatan Cara Baca:** Kita belajar cara memanipulasi path/folder secara lintas-OS (Windows ↔ Linux Docker), membaca & menulis teks dengan UTF-8, **kenapa `try-with-resources` menyelamatkan server dari crash**, streaming CSV besar tanpa memakan RAM, serta mengamankan endpoint file dari hacker (*Path Traversal*).
>
> **Puzzle Coding:** [IoNioPuzzle.java](../src/main/java/org/lamz/puzzles/m09_io_nio/IoNioPuzzle.java) · **Test:** [IoNioPuzzleTest.java](../src/test/java/org/lamz/puzzles/m09_io_nio/IoNioPuzzleTest.java)

---

## 1. Membuat & Menggabungkan `Path` (Bukan Hardcode `\\` atau `/`!)

```java
// Otomatis memakai separator OS yang benar (`\` di Windows, `/` di Linux)!
Path folder = Path.of("data", "exports");
Path file = folder.resolve("users.csv"); // data/exports/users.csv

// Helper penting pada Path:
Path parent = file.getParent();          // data/exports
Path abs = file.toAbsolutePath();        // /.../data/exports/users.csv
Path rapi = Path.of("/a/b/../c").normalize(); // /a/c (merapikan `.` dan `..`!)
boolean exists = Files.exists(file);
```

---

## 2. Cara Menulis & Membaca File Teks (Selalu Tentukan `UTF_8`!)

```java
// MENULIS (membuat folder induk otomatis jika belum ada!)
Path parent = targetPath.getParent();
if (parent != null) {
    Files.createDirectories(parent); // tidak error walaupun folder sudah ada!
}
Files.writeString(targetPath, "id,name,email\n1,Budi,budi@example.com\n", StandardCharsets.UTF_8);

// MEMBACA file kecil (< beberapa MB) sekaligus:
String content = Files.readString(targetPath, StandardCharsets.UTF_8);
```
*(Kenapa wajib `StandardCharsets.UTF_8`? Tanpa itu, Windows dev memakai charset berbeda dengan Linux Docker prod sehingga karakter emoji/nama beraksen bisa rusak!)*

---

## 3. Cara Kerja `try-with-resources` & Streaming CSV Besar

Saat program membuka file, OS meminjamkan 1 **"tiket file" (*file descriptor*)**. Jatah tiket ini terbatas!
- Tanpa menutup (`close()`), server Linux lama-lama kehabisan tiket dan crash **`Too many open files`**!
- **`try (Resource r = ...)`** menjamin Java memanggil `r.close()` **secara otomatis** saat blok `try` selesai — baik normal maupun terkena exception!

### Walkthrough Parsing CSV Baris demi Baris (Hemat RAM!)
```java
public static List<CsvUser> readUsersCsv(Path csvPath) throws IOException {
    // Files.lines membuka file handle OS -> WAJIB di dalam try (...)!
    try (Stream<String> lines = Files.lines(csvPath, StandardCharsets.UTF_8)) {
        return lines
            .skip(1)                            // lewati baris header: id,name,email
            .filter(line -> !line.isBlank())    // abaikan baris kosong di tengah/akhir file
            .map(line -> line.split(",", -1))   // -1 = jangan buang kolom kosong di ujung!
            .map(cols -> new CsvUser(cols[0].strip(), cols[1].strip(), cols[2].strip()))
            .toList();
    } // <-- di sini file handle OTOMATIS ditutup oleh JVM!
}
```
Untuk data **biner** (gambar, PDF, ZIP), gunakan `InputStream` / `OutputStream` + buffering (`inputStream.transferTo(outputStream)`), bukan `Files.readString`.

---

## 4. Mencegah Serangan *Path Traversal* (Langkah demi Langkah!)

Bayangkan endpoint download: `GET /download?file=../../etc/passwd`.
Jika kamu langsung menulis `Files.readString(baseDir.resolve(userFileName))`, hacker bisa membaca file rahasia server!

**Cara memblokirnya (3 baris wajib):**
```java
public static Path resolveSafePath(Path baseDir, String userFileName) {
    // 1. Ubah baseDir ke path absolut yang rapi (tanpa `..`)
    Path normalizedBase = baseDir.toAbsolutePath().normalize();
    // 2. Gabungkan dengan nama file dari user lalu rapikan juga `..`-nya
    Path resolved = normalizedBase.resolve(userFileName).normalize();
    // 3. Pastikan hasil akhir MASIH berada di dalam folder baseDir!
    if (!resolved.startsWith(normalizedBase)) {
        throw new SecurityException("Path traversal terdeteksi: " + userFileName);
    }
    return resolved;
}
```
Trace serangan:
- `base` = `/tmp/uploads`
- `userFileName` = `../secret.env`
- `resolved` = `/tmp/uploads/../secret.env` → setelah `normalize()` menjadi **`/tmp/secret.env`**
- `resolved.startsWith("/tmp/uploads")` → **`false`** → langsung diblokir `SecurityException`!

---

## 5. Puzzle Coding: [IoNioPuzzle.java](../src/main/java/org/lamz/puzzles/m09_io_nio/IoNioPuzzle.java)
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m09_io_nio.IoNioPuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟡 | `resolveSafePath` | <details><summary>💡 Hint</summary>Lihat 3 baris wajib di Bagian 4!</details> |
| 🟢 | `readUsersCsv` | <details><summary>💡 Hint</summary>Lihat implementasi lengkap di Bagian 3!</details> |
| 🟢 | `writeUtf8CreatingParents` | <details><summary>💡 Hint</summary>Lihat Bagian 2!</details> |

---

## 6. Catatan Senior: Produksi & Keamanan
1. **`Files.lines()` tanpa `try-with-resources`** menyebabkan *file descriptor leak* — socket database ikut gagal terbuka!
2. **Upload multi-pod Kubernetes:** Jangan simpan file user permanen di disk lokal container; upload ke **S3 / MinIO / GCS** memakai nama file **UUID acak**, bukan nama asli dari user.
3. **CSV Injection:** Nilai berawalan `=`, `+`, `-`, `@` harus di-escape saat export CSV untuk admin.
4. **Haram `ObjectInputStream`** (native Java serialization) karena risiko RCE — pakai JSON (Jackson) / Protobuf.

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa baca/tulis file UTF-8 dengan `Path`/`Files` dan `createDirectories`.
- **🥈 Silver:** Semua test `IoNioPuzzleTest` **hijau** + paham `try-with-resources` & Path Traversal.
- **🥇 Gold:** Bisa menjelaskan *file descriptor leak*, streaming vs `readAllBytes()`, arsitektur upload S3/MinIO, dan CSV injection.

Lanjut ke **[10-java-modern-records-sealed.md](10-java-modern-records-sealed.md)** →
