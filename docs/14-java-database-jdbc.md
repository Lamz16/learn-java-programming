# 14 — Java Database (JDBC, Connection Pool & Transaksi)

> **Puzzle Coding**: [MiniConnectionAndTxPuzzle.java](../src/main/java/org/lamz/puzzles/m14_database/MiniConnectionAndTxPuzzle.java) · **Test**: [MiniConnectionAndTxPuzzleTest.java](../src/test/java/org/lamz/puzzles/m14_database/MiniConnectionAndTxPuzzleTest.java)

## 1. Tujuan & Relevansi Spring Boot
**Spring Data JPA & Hibernate hanyalah lapisan di atas JDBC!** Saat aplikasi mengalami:
- `HikariPool-1 - Connection is not available, request timed out after 30000ms`
- Data saldo dobel / hilang karena transaksi tidak atomic
- Celah SQL Injection
- Deadlock di tabel `orders` / `wallets`

Engineer yang paham JDBC, Connection Pool, dan Transaction Isolation akan menyelamatkan sistem dalam hitungan menit!

---

## 2. Alur Eksekusi JDBC & HikariCP

```mermaid
flowchart LR
    S["Service Layer<br/>(@Transactional)"] --> D["DataSource (HikariCP Pool)<br/>maxPoolSize = 10..20"]
    D --> C["Connection (Dipinjam sementara!)"]
    C --> P["PreparedStatement<br/>(? placeholder - anti SQLi)"]
    P --> R["ResultSet"]
    R --> Close["try-with-resources close()<br/>(Kembalikan ke pool, BUKAN putus TCP!)"]
```

### A. WAJIB `PreparedStatement` (Anti SQL Injection!)
```java
// BAHAYA BESAR: SQL Injection!
String badSql = "SELECT * FROM users WHERE email = '" + email + "'";

// BENAR: Parameterized query (query plan juga di-cache DB!)
String sql = "SELECT id, email, balance FROM users WHERE email = ?";
try (Connection conn = dataSource.getConnection();
     PreparedStatement ps = conn.prepareStatement(sql)) {
    ps.setString(1, email);
    try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
            return Optional.of(mapUser(rs));
        }
        return Optional.empty();
    }
}
```

### B. Connection Pool (HikariCP — Default Spring Boot)
- Membuka koneksi TCP + TLS + auth ke PostgreSQL itu **mahal** (~20–100 ms!).
- `HikariCP` menjaga kumpulan koneksi yang sudah siap pakai. Saat `conn.close()` dipanggil, koneksi **dikembalikan ke pool**, bukan ditutup!
- **JANGAN** menaruh panggilan HTTP ke pihak ketiga (Midtrans, WhatsApp API, S3) di dalam `@Transactional` / saat memegang koneksi DB! Jika API pihak ketiga timeout 10 detik, **semua koneksi di pool habis** dan seluruh aplikasi ikut down!

### C. Transaksi ACID & Pola Transfer Aman
```java
conn.setAutoCommit(false);
try {
    // 1. Debet pengirim (atomic guard di SQL: WHERE id = ? AND balance >= ?)
    // 2. Kredit penerima
    conn.commit();
} catch (Exception e) {
    conn.rollback();
    throw e;
} finally {
    conn.setAutoCommit(true); // penting sebelum kembali ke pool!
}
```

### D. Repository Pattern & Bridge ke Spring
- Pisahkan SQL dari Service dengan interface `UserRepository` (diimplementasikan `JdbcUserRepository` atau Spring Data `JpaRepository`).
- Saat memanggil `saveAll` untuk ribuan baris, gunakan **Batch Processing** (`ps.addBatch()` + `ps.executeBatch()`).
- Untuk mencegah **race condition saldo/stok** antar 2 request bersamaan:
  1. **Atomic Conditional Update**: `UPDATE wallets SET balance = balance - ? WHERE id = ? AND balance >= ?` lalu cek `rowsUpdated == 1`.
  2. **Optimistic Locking**: kolom `version` (`@Version` di JPA).
  3. **Pessimistic Locking**: `SELECT ... FOR UPDATE` (hati-hati deadlock — selalu kunci ID dengan urutan konsisten!).

---

## 3. Jebakan Umum (Production Gotchas)

1. **Lupa menutup `ResultSet`/`Statement`/`Connection`**: HikariCP connection leak! Setelah 10 request (default `maximumPoolSize=10`), aplikasi *freeze* total!
2. **Menangkap exception di dalam `@Transactional` tanpa rethrow**: Spring tidak melihat exception → transaksi tetap di-**COMMIT** meski separuh data gagal!
3. **Self-invocation `@Transactional` di Spring**: `this.methodB()` tidak melewati Proxy Spring sehingga `@Transactional` di `methodB()` diabaikan begitu saja! (Dibahas lebih dalam di Modul 16).
4. **Salah memakai `SELECT` lalu `UPDATE` tanpa lock (Lost Update)**: Dua request membaca saldo `100.000` bersamaan, keduanya mengurangi `80.000`, dan saldo akhir tertulis `20.000` padahal seharusnya satu gagal!

---

## 4. Puzzle Pemahaman

### Puzzle 14.1 — Celah SQL Injection
Jika ada kode `"SELECT * FROM users WHERE username = '" + input + "' AND password = '" + pwd + "'"`, input apa yang bisa dimasukkan hacker ke `username` agar login tanpa tahu password?
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Misalnya `admin' --` (atau `' OR '1'='1' --`). Query berubah menjadi `SELECT * FROM users WHERE username = 'admin' --' AND password = ...` sehingga seluruh pengecekan password berubah menjadi komentar SQL! Solusi mutlak: **selalu** gunakan `PreparedStatement` dengan placeholder `?`.
</details>

### Puzzle 14.2 — Misteri Connection Pool Habis
Aplikasi Spring Boot punya `hikari.maximum-pool-size=10`. Endpoint `POST /checkout` memakai `@Transactional` dan di tengah methodnya memanggil REST API kurir yang lambat (rata-rata 5 detik). Saat ada 15 user checkout bersamaan, apa yang terjadi pada endpoint ringan `GET /health` atau `GET /products`?
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Seluruh 10 koneksi DB sedang *dikunci* menunggu HTTP kurir selama 5 detik! Request ke-11 dst (termasuk `GET /products` yang sebenarnya cuma butuh 2 ms!) harus mengantre sampai timeout 30 detik lalu gagal dengan `Connection is not available`! **Solusi**: Keluarkan panggilan HTTP ke luar batas `@Transactional`!
</details>

### Puzzle 14.3 — Tantangan Coding (TDD)
Buka [MiniConnectionAndTxPuzzle.java](../src/main/java/org/lamz/puzzles/m14_database/MiniConnectionAndTxPuzzle.java) — kamu akan membangun simulasi **mini Connection Pool** (`borrow`/`release` dengan batas max & leak prevention) dan **atomic Transaction Transfer** (rollback otomatis saat gagal di tengah jalan)!
```powershell
.\gradlew.bat test --tests "org.lamz.puzzles.m14_database.MiniConnectionAndTxPuzzleTest"
```

---

## 5. Checklist Sebelum Lanjut
- [ ] Saya paham beda `Statement` vs `PreparedStatement` dan kenapa HikariCP tidak menutup TCP saat `close()`.
- [ ] Saya tahu kenapa external HTTP call haram diletakkan di dalam transaksi DB.
- [ ] Saya paham cara mencegah *Lost Update* pada saldo/stok (atomic SQL update / optimistic / pessimistic lock).
- [ ] Semua test di `MiniConnectionAndTxPuzzleTest` lulus 100%.

Lanjut ke **[15-java-thread-dan-concurrency.md](15-java-thread-dan-concurrency.md)** →
