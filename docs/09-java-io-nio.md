# 09 — Java IO & NIO (File, Stream, Resource Safety)

> **Puzzle Coding**: [IoNioPuzzle.java](../src/main/java/org/lamz/puzzles/m09_io_nio/IoNioPuzzle.java) · **Test**: [IoNioPuzzleTest.java](../src/test/java/org/lamz/puzzles/m09_io_nio/IoNioPuzzleTest.java)

## 1. Tujuan & Relevansi Spring Boot
Walaupun data utama backend ada di database, kamu pasti bertemu file I/O:
- Upload/download file (gambar, PDF invoice, export/import CSV besar).
- Membaca file konfigurasi atau template di classpath (`getResourceAsStream`).
- Mencegah **File Descriptor Leak** (*"Too many open files"* di container Linux!) dan **OutOfMemoryError** saat memproses file ratusan MB.

---

## 2. Konsep Inti

### A. Pakai `java.nio.file` (`Path` & `Files`), Bukan `java.io.File` Lama!
```java
Path file = Path.of("data", "report.csv");

// File kecil (aman muat di memory)
String content = Files.readString(file, StandardCharsets.UTF_8);
Files.writeString(file, "id,name\n1,Budi\n", StandardCharsets.UTF_8);

// File besar (streaming per baris — hemat memory & wajib try-with-resources!)
try (Stream<String> lines = Files.lines(file, StandardCharsets.UTF_8)) {
    long count = lines.skip(1).filter(l -> !l.isBlank()).count();
}
```

### B. `try-with-resources` (`AutoCloseable`)
Setiap resource yang membuka file handle, socket, atau koneksi database **WAJIB** dibuka di dalam `try (...)`. JVM otomatis memanggil `close()` meski terjadi exception (bahkan menjaga *suppressed exceptions* agar error asli tidak tertelan!).

### C. Byte Stream vs Character Stream
- **Byte (`InputStream` / `OutputStream`)**: untuk data biner (PDF, gambar, ZIP, HTTP body).
- **Character (`Reader` / `Writer`)**: untuk teks — **SELALU** tentukan `StandardCharsets.UTF_8` secara eksplisit! Jangan bergantung pada default charset OS (Windows ≠ Linux!).
- **Buffering**: Bungkus dengan `BufferedReader`/`BufferedInputStream` saat membaca bertahap agar tidak memanggil *syscall* OS setiap 1 byte.

### D. Keamanan File (Path Traversal!)
Saat menerima nama file dari request user (mis. `GET /files?name=../../etc/passwd`):
```java
Path baseDir = Path.of("/var/app/uploads").toRealPath();
Path target = baseDir.resolve(userFileName).normalize();
if (!target.startsWith(baseDir)) {
    throw new SecurityException("Path traversal terdeteksi!");
}
```
Ini adalah salah satu celah keamanan paling klasik di backend!

---

## 3. Jebakan Umum (Production Gotchas)

1. **`Files.lines()` / `Files.list()` tidak ditutup**: Kedua method ini mengembalikan `Stream` yang memegang **file descriptor OS**! Wajib di dalam `try-with-resources`.
2. **`Files.readAllBytes()` pada file upload 500 MB**: 4 user upload bersamaan = 2 GB Heap habis → server OOM killed! Gunakan streaming (`inputStream.transferTo(outputStream)`).
3. **Hardcode separator `\\` atau `/`**: Selalu pakai `Path.of(...)` / `base.resolve(...)` agar jalan mulus di Windows dev maupun Linux Docker prod.
4. **Melupakan Java Serialization (`ObjectInputStream`)**: Hindari Java native serialization karena lambat, rapuh saat class berubah, dan rawan kerentanan *deserialization RCE*! Gunakan **JSON (Jackson)** atau Protobuf untuk pertukaran data.

---

## 4. Puzzle Pemahaman

### Puzzle 9.1 — Siapa yang Berbahaya di `Files.lines()`?
```java
// Apa bug di kode ini jika dipanggil 10.000 kali per jam di server Linux?
public long countLines(Path path) throws IOException {
    return Files.lines(path).count();
}
```
<details>
<summary>Lihat Kunci & Pembahasan</summary>

**File Descriptor Leak!** `Files.lines()` mengembalikan `Stream<String>` yang membuka handle file OS dan tidak otomatis tertutup setelah `count()` selesai. Solusi: bungkus dengan `try (Stream<String> s = Files.lines(path, StandardCharsets.UTF_8)) { return s.count(); }`.
</details>

### Puzzle 9.2 — Jebakan Path Traversal
Jika `baseDir = Path.of("/uploads")` dan user mengirim `filename = "../secret.env"`, apa hasil `baseDir.resolve(filename).normalize()`?
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Hasilnya `/secret.env` — keluar dari `/uploads`! Selalu cek `if (!target.startsWith(baseDir))` (setelah `normalize()`) sebelum membaca atau menulis file dari input user.
</details>

### Puzzle 9.3 — Tantangan Coding (TDD)
Buka [IoNioPuzzle.java](../src/main/java/org/lamz/puzzles/m09_io_nio/IoNioPuzzle.java) — latihan membaca/parsing CSV streaming secara aman, menulis file UTF-8, dan mengamankan *path traversal*!
```powershell
.\gradlew.bat test --tests "org.lamz.puzzles.m09_io_nio.IoNioPuzzleTest"
```

---

## 5. Checklist Sebelum Lanjut
- [ ] Saya selalu memakai `Path`/`Files` + `StandardCharsets.UTF_8` + `try-with-resources`.
- [ ] Saya tahu cara mencegah *File Descriptor Leak*, *OOM* pada file besar, dan *Path Traversal*.
- [ ] Saya paham kenapa `Files.lines()` wajib ditutup eksplisit.
- [ ] Semua test di `IoNioPuzzleTest` lulus 100%.

Lanjut ke **[10-java-modern-records-sealed.md](10-java-modern-records-sealed.md)** →
