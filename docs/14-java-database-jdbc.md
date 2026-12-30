# 14 — Java Database (JDBC, Connection Pool & Transaksi ACID)

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥇 Mid → Senior Backend
- **Prasyarat:** Modul 02 (Exception), Modul 03 (`BigDecimal`, `Optional`) & Modul 09 (`try-with-resources`)
- **Estimasi Waktu:** 4–5 jam
- **Puzzle Coding:** [MiniConnectionAndTxPuzzle.java](../src/main/java/org/lamz/puzzles/m14_database/MiniConnectionAndTxPuzzle.java) · **Test:** [MiniConnectionAndTxPuzzleTest.java](../src/test/java/org/lamz/puzzles/m14_database/MiniConnectionAndTxPuzzleTest.java)
- **Target Terukur:** Paham cara JDBC berbicara dengan database, bahaya SQL Injection, kenapa HikariCP (connection pool) tidak menutup TCP saat `close()`, dan bagaimana transaksi mencegah data saldo rusak (*rollback* otomatis saat gagal).

---

## 🟢 Level 1 — Pemula (Analogi Restoran & JDBC Dasar)

- **JDBC (`java.sql.*`):** Standar kabel penghubung dari kode Java ke database apa pun (PostgreSQL, MySQL, Oracle). **Spring Data JPA/Hibernate berjalan di atas JDBC!**
- **Connection Pool (HikariCP):** Membuka koneksi TCP + login ke database itu lambat (~20–100 ms). Jadi daripada membuat koneksi baru untuk setiap request, HikariCP menyiapkan "kolam" (mis. 10 koneksi siap pakai). Saat kode memanggil `conn.close()`, koneksi itu **hanya dikembalikan ke kolam** untuk dipinjam request berikutnya!

### WAJIB `PreparedStatement` (Anti SQL Injection!)
```java
// ❌ BAHAYA BESAR: SQL Injection!
String badSql = "SELECT * FROM users WHERE email = '" + email + "'";

// ✅ BENAR: tanda tanya (?) membuat input selalu diperlakukan sebagai DATA, bukan perintah SQL!
String sql = "SELECT id, email FROM users WHERE email = ?";
try (Connection conn = dataSource.getConnection();
     PreparedStatement ps = conn.prepareStatement(sql)) {
    ps.setString(1, email); // parameter ke-1 (index JDBC mulai dari 1, bukan 0!)
    try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
            return Optional.of(rs.getString("email"));
        }
        return Optional.empty();
    }
}
```

---

## 🟡 Level 2 — Menengah (Transaksi ACID & Pola Transfer)

Bayangkan **transfer Rp30.000 dari A ke B**:
1. Kurangi saldo A (`-30.000`)
2. Tambah saldo B (`+30.000`)

Kalau langkah ke-2 error (misal DB timeout), **uang A tidak boleh hilang!** Kedua langkah harus dibungkus **1 transaksi atomic** (*all or nothing*):
```java
conn.setAutoCommit(false); // mulai transaksi manual
try {
    debit(conn, fromId, amount);
    credit(conn, toId, amount);
    conn.commit();         // simpan kedua perubahan sekaligus!
} catch (Exception e) {
    conn.rollback();       // batalkan langkah 1 jika langkah 2 gagal!
    throw e;
} finally {
    conn.setAutoCommit(true); // kembalikan ke kondisi normal sebelum masuk pool
}
```
*(Di Spring Boot, ini yang dilakukan `@Transactional` secara otomatis — dibahas mekanisme proxy-nya di Modul 16!)*

---

## 🔴 Level 3 — Lanjutan & Expert (Insiden Produksi & Concurrency DB)

1. **`HikariPool-1 - Connection is not available`:** Biasanya karena (a) **connection leak** lupa `try-with-resources`, atau (b) **panggilan HTTP eksternal (Midtrans/kurir/S3) ditaruh di dalam `@Transactional`!** 10 request lambat = seluruh 10 koneksi pool dikunci = **endpoint ringan lain ikut down!**
2. **Menangkap exception di dalam `@Transactional` tanpa rethrow:** Spring tidak tahu ada error → transaksi tetap di-**COMMIT** separuh jalan!
3. **Lost Update (Race Condition Saldo/Stok):** Jangan `SELECT balance` → hitung di Java → `UPDATE balance = nilaiBaru` tanpa proteksi! Gunakan:
   - **Atomic Conditional SQL:** `UPDATE wallets SET balance = balance - ? WHERE id = ? AND balance >= ?` lalu cek `rowsUpdated == 1`.
   - **Optimistic Locking:** kolom `version` (`@Version` di JPA).
   - **Pessimistic Locking:** `SELECT ... FOR UPDATE` (kunci ID dengan urutan konsisten agar bebas deadlock).

---

## 🧩 Tantangan Puzzle Bertingkat

### A. Puzzle Teori
#### 🟢 Puzzle 14.1 — Celah SQL Injection
Jika ada `"SELECT * FROM users WHERE user = '" + u + "' AND pass = '" + p + "'"`, apa input `u` agar login lolos tanpa password?
<details><summary>✅ Kunci & Pembahasan</summary><code>admin' --</code> (bagian pengecekan password setelah <code>--</code> menjadi komentar SQL!). Solusi mutlak: selalu pakai <code>PreparedStatement</code>.</details>

#### 🔴 Puzzle 14.2 — Kenapa `GET /products` Ikut Timeout?
`hikari.maximum-pool-size=10`. Endpoint `POST /checkout` memakai `@Transactional` dan memanggil API kurir yang lambat (5 detik). Saat 15 user checkout bersamaan, apa yang terjadi pada `GET /products`?
<details><summary>✅ Kunci & Pembahasan</summary>Semua 10 koneksi DB sedang tertahan menunggu API kurir! Request lain (termasuk <code>GET /products</code>) mengantre sampai timeout 30 detik. <strong>Keluarkan HTTP call dari batas transaksi!</strong></details>

---

### B. Puzzle Coding (TDD di [MiniConnectionAndTxPuzzle.java](../src/main/java/org/lamz/puzzles/m14_database/MiniConnectionAndTxPuzzle.java))

Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m14_database.MiniConnectionAndTxPuzzleTest"`

| Tingkat | Bagian | Hint |
| :---: | :--- | :--- |
| 🟢 | `MiniConnectionPool.borrow()` & `release()` | <details><summary>💡 Hint</summary>Di <code>borrow()</code>: jika <code>activeCount &gt;= maxPoolSize</code> lempar <code>IllegalStateException</code>; selain itu <code>activeCount++</code> dan kembalikan <code>new PooledConnection(this)</code>. Di <code>release()</code>: jika <code>activeCount &gt; 0</code> lakukan <code>activeCount--</code>.</details> |
| 🟡 | `transferAtomic(...)` | <details><summary>💡 Hint</summary>1. Validasi <code>fromId</code>/<code>toId</code> ada di <code>ledger</code> &amp; <code>amount &gt; 0</code>.<br/>2. Simpan <code>oldFrom = ledger.get(fromId)</code>; jika <code>oldFrom.compareTo(amount) &lt; 0</code> lempar <code>IllegalStateException</code>.<br/>3. Kurangi saldo pengirim di <code>ledger</code>.<br/>4. Di dalam <code>try { afterDebitHook.run(); ledger.put(toId, ledger.get(toId).add(amount)); } catch (RuntimeException e) { ledger.put(fromId, oldFrom); throw e; }</code>!</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Paham `PreparedStatement` (index mulai dari 1), anti SQL Injection, dan fungsi connection pool.
- **🥈 Silver:** Semua test di `MiniConnectionAndTxPuzzleTest` **hijau**.
- **🥇 Gold:** Bisa mendiagnosis *HikariCP exhaustion*, *Lost Update*, dan bahaya HTTP call di dalam `@Transactional`.

Lanjut ke **[15-java-thread-dan-concurrency.md](15-java-thread-dan-concurrency.md)** →
