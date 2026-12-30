# 14 — Java Database (Workshop Lengkap: JDBC, Connection Pool & Transaksi ACID)

> **Catatan Cara Baca:** Sebelum memakai Spring Data JPA / `@Transactional`, kamu **wajib** mengerti bagaimana Java sebenarnya berbicara dengan PostgreSQL/MySQL lewat JDBC, bagaimana HikariCP meminjamkan koneksi, dan bagaimana **transaksi atomic** mencegah uang hilang saat error terjadi di tengah jalan!
>
> **Puzzle Coding:** [MiniConnectionAndTxPuzzle.java](../src/main/java/org/lamz/puzzles/m14_database/MiniConnectionAndTxPuzzle.java) · **Test:** [MiniConnectionAndTxPuzzleTest.java](../src/test/java/org/lamz/puzzles/m14_database/MiniConnectionAndTxPuzzleTest.java)

---

## 1. 4 Komponen JDBC Langkah demi Langkah

1. **`DataSource` (HikariCP Pool):** "Pengelola kolam koneksi" — menyediakan koneksi siap pakai agar kita tidak membuka koneksi TCP baru (20–100 ms) di setiap HTTP request!
2. **`Connection`:** 1 jalur pinjaman ke database. Ketika `conn.close()` dipanggil di `try-with-resources`, **koneksi hanya dikembalikan ke pool**, bukan diputus!
3. **`PreparedStatement`:** Objek pembawa query SQL berparameter `?` (**wajib**, anti SQL Injection!).
4. **`ResultSet`:** Tabel hasil query yang dibaca baris demi baris lewat `while (rs.next())` atau `if (rs.next())`.

### Contoh Lengkap Query `SELECT` (Anti SQL Injection!)
```java
String sql = "SELECT id, email, balance FROM wallets WHERE user_id = ?";
try (Connection conn = dataSource.getConnection();            // 1. Pinjam koneksi dari pool
     PreparedStatement ps = conn.prepareStatement(sql)) {     // 2. Siapkan template SQL

    ps.setLong(1, userId); // 3. Isi `?` pertama (INGAT: index JDBC mulai dari 1, bukan 0!)

    try (ResultSet rs = ps.executeQuery()) {                  // 4. Jalankan SELECT
        if (rs.next()) {                                      // 5. Geser ke baris pertama jika ada
            return Optional.of(new WalletRow(
                rs.getLong("id"),
                rs.getString("email"),
                rs.getBigDecimal("balance")
            ));
        }
        return Optional.empty();
    }
} // 6. ResultSet, PreparedStatement, & Connection otomatis ditutup / dikembalikan ke pool!
```

### Contoh Lengkap `INSERT` / `UPDATE` + `executeUpdate()`
```java
String updateSql = "UPDATE wallets SET balance = balance - ? WHERE id = ? AND balance >= ?";
try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
    ps.setBigDecimal(1, amount);
    ps.setLong(2, fromWalletId);
    ps.setBigDecimal(3, amount);

    int rowsAffected = ps.executeUpdate(); // mengembalikan berapa baris yang berubah!
    if (rowsAffected != 1) {
        throw new IllegalStateException("Saldo tidak cukup atau wallet tidak ditemukan");
    }
}
```
*(Perhatikan betapa jeniusnya query itu! Pengecekan `balance >= ?` dan pengurangan `balance - ?` terjadi dalam **1 langkah atomic** di database — dua request bersamaan tidak bisa sama-sama lolos!)*

---

## 2. Bagaimana Transaksi ACID & Rollback Bekerja?

Secara default, JDBC berjalan dengan **`autoCommit = true`** (setiap 1 query langsung disimpan permanen!). Untuk transfer antar 2 akun, itu **berbahaya**: kalau `UPDATE` pengirim sukses lalu `UPDATE` penerima error, uang pengirim lenyap!

**Langkah Transaksi Manual:**
```java
conn.setAutoCommit(false); // 1. Mulai transaksi (tahan semua perubahan sementara!)
try {
    debit(conn, fromId, amount);     // langkah A
    credit(conn, toId, amount);      // langkah B
    conn.commit();                   // 2. Jika A & B sukses -> SIMPAN PERMANEN sekaligus!
} catch (Exception e) {
    conn.rollback();                 // 3. Jika salah satu gagal -> BATALKAN langkah A!
    throw e;
} finally {
    conn.setAutoCommit(true);        // 4. Wajib reset sebelum kembali ke pool!
}
```

### Mekanisme Simulasi Mini Pool & Atomic Transfer (Untuk Puzzle!)
Di [MiniConnectionAndTxPuzzle.java](../src/main/java/org/lamz/puzzles/m14_database/MiniConnectionAndTxPuzzle.java):
1. **`MiniConnectionPool`:**
   - Menyimpan angka `activeCount` dan batas `maxPoolSize`.
   - `borrow()`: jika `activeCount >= maxPoolSize`, lempar `IllegalStateException("Pool exhausted")`. Kalau masih ada slot, `activeCount++` dan `return new PooledConnection(this);`.
   - `release(conn)`: kurangi `activeCount--` (jika `> 0`). Perhatikan `PooledConnection.close()` sudah memakai flag `closed` supaya memanggil `close()` dua kali tidak mengurangi `activeCount` dua kali!
2. **`transferAtomic(ledger, fromId, toId, amount, afterDebitHook)`:**
   - Validasi: `fromId` & `toId` ada di `ledger`, `amount != null && amount.compareTo(BigDecimal.ZERO) > 0`.
   - Simpan snapshot saldo lama pengirim: `BigDecimal oldFrom = ledger.get(fromId);`.
   - Cek saldo: jika `oldFrom.compareTo(amount) < 0` → lempar `IllegalStateException("Saldo tidak cukup")`.
   - **Langkah A (debit):** `ledger.put(fromId, oldFrom.subtract(amount));`.
   - **Langkah B (di dalam `try`):** jalankan `afterDebitHook.run();` lalu kredit penerima `ledger.put(toId, ledger.get(toId).add(amount));`.
   - **`catch (RuntimeException e)`:** **ROLLBACK!** Kembalikan `ledger.put(fromId, oldFrom);` lalu **`throw e;`**.

---

## 3. 3 Strategi Anti *Lost Update* & Isolation Levels

| Strategi | Bentuk SQL | Kapan Dipakai? |
| :--- | :--- | :--- |
| **Atomic Conditional Update** | `UPDATE wallets SET balance = balance - ? WHERE id = ? AND balance >= ?` | Pengurangan saldo / stok flash sale |
| **Optimistic Locking** | `UPDATE orders SET status='PAID', version=version+1 WHERE id=? AND version=?` | Konflik jarang (`@Version` di JPA) |
| **Pessimistic Locking** | `SELECT * FROM wallets WHERE id=? FOR UPDATE` (urutkan ID ascending!) | Konflik sangat tinggi & banyak baris |

**PostgreSQL default isolation:** `READ COMMITTED` (mencegah *dirty read*; hati-hati masih bisa baca nilai berbeda jika `SELECT` dua kali dalam 1 transaksi).

---

## 4. Puzzle Coding: [MiniConnectionAndTxPuzzle.java](../src/main/java/org/lamz/puzzles/m14_database/MiniConnectionAndTxPuzzle.java)
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m14_database.MiniConnectionAndTxPuzzleTest"`

| Tingkat | Bagian | Hint |
| :---: | :--- | :--- |
| 🟢 | `MiniConnectionPool.borrow()` & `release()` | <details><summary>💡 Hint</summary>Ikuti langkah 1 pada Bagian 2! Pastikan <code>borrow</code> dan <code>release</code> sudah <code>synchronized</code>.</details> |
| 🟡 | `transferAtomic(...)` | <details><summary>💡 Hint</summary>Ikuti langkah 2 pada Bagian 2! (Hati-hati bila <code>fromId.equals(toId)</code> — boleh return setelah validasi!).</details> |

---

## 5. Catatan Senior: War Stories, HikariCP & Query On-Call
1. **HTTP call di dalam `@Transactional` = seluruh app mati:** Pisahkan menjadi **TX-1 (simpan PENDING) → HTTP Call (luar TX, dengan timeout!) → TX-2 (simpan hasil)**.
2. **Rumus awal HikariCP:** `(core_count * 2) + spindle` (biasanya **10–20** per instance; kalikan jumlah pod Kubernetes vs `max_connections` DB!). Set `leak-detection-threshold: 10000` dan `connection-timeout: 5000`.
3. **Query diagnosa lock/koneksi macet di PostgreSQL:**
   ```sql
   SELECT pid, state, wait_event_type, now() - query_start AS duration, query
   FROM pg_stat_activity WHERE state != 'idle' ORDER BY duration DESC LIMIT 15;
   ```

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa menulis `PreparedStatement` + `ResultSet` di dalam `try-with-resources` (index mulai dari 1).
- **🥈 Silver:** Semua test `MiniConnectionAndTxPuzzleTest` **hijau** & paham `commit`/`rollback`.
- **🥇 Gold:** Menguasai pola TX-1 → HTTP → TX-2, 3 strategi anti *Lost Update*, rumus HikariCP, dan `pg_stat_activity`.

Lanjut ke **[15-java-thread-dan-concurrency.md](15-java-thread-dan-concurrency.md)** →
