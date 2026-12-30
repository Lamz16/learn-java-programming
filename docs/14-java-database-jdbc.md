# 14 — Java Database (JDBC, HikariCP, Transaksi ACID & Locking)

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥇 Mid → Senior / Expert Backend
- **Prasyarat:** Modul 02 (Exception), 03 (`BigDecimal`/`Optional`), 09 (`try-with-resources`)
- **Estimasi Waktu:** 5–6 jam
- **Puzzle Coding:** [MiniConnectionAndTxPuzzle.java](../src/main/java/org/lamz/puzzles/m14_database/MiniConnectionAndTxPuzzle.java) · **Test:** [MiniConnectionAndTxPuzzleTest.java](../src/test/java/org/lamz/puzzles/m14_database/MiniConnectionAndTxPuzzleTest.java)
- **Target Terukur:** Paham JDBC & `PreparedStatement`, cara menghitung ukuran pool HikariCP dengan benar, ACID & isolation level, 3 strategi anti *Lost Update* (Atomic SQL, Optimistic, Pessimistic), serta diagnosa pool exhaustion.

---

## 🟢 Level 1 — Pemula (JDBC & Connection Pool)

**Spring Data JPA/Hibernate berjalan di atas JDBC.** Saat terjadi error database yang aneh, yang menyelamatkanmu selalu pemahaman JDBC + SQL!
- **`Connection`:** Jalur pinjaman sementara ke DB (diambil dari **HikariCP pool**; saat `conn.close()` dipanggil, koneksi **dikembalikan ke pool**, bukan diputus!).
- **`PreparedStatement`:** **Wajib mutlak** agar input user diperlakukan sebagai DATA, bukan kode SQL (anti SQL Injection!). Ingat: index `?` JDBC **mulai dari 1**, bukan 0!

```java
String sql = "SELECT id, email, balance FROM wallets WHERE user_id = ?";
try (Connection conn = dataSource.getConnection();
     PreparedStatement ps = conn.prepareStatement(sql)) {
    ps.setLong(1, userId); // index 1!
    try (ResultSet rs = ps.executeQuery()) {
        return rs.next() ? Optional.of(mapWallet(rs)) : Optional.empty();
    }
}
```

---

## 🟡 Level 2 — Menengah (Transaksi ACID & 3 Cara Mencegah *Lost Update*)

### Pola Transaksi Manual JDBC
```java
conn.setAutoCommit(false);
try {
    int updated = debitWallet(conn, fromId, amount);
    if (updated != 1) {
        throw new InsufficientBalanceException("Saldo tidak cukup");
    }
    creditWallet(conn, toId, amount);
    conn.commit();
} catch (Exception e) {
    conn.rollback();
    throw e;
} finally {
    conn.setAutoCommit(true); // wajib reset sebelum kembali ke pool!
}
```

### 3 Strategi Senior Mencegah *Double-Spend / Lost Update* Saldo & Stok
Jangan pernah menulis `SELECT balance` → `if (balance >= amt)` di Java → `UPDATE balance = newBalance` tanpa proteksi!

| Strategi | Contoh SQL / JPA | Cocok Untuk |
| :--- | :--- | :--- |
| **1. Atomic Conditional SQL** *(favorit senior!)* | `UPDATE wallets SET balance = balance - ? WHERE id = ? AND balance >= ?` lalu cek **`rowsUpdated == 1`** | Pengurangan saldo / stok flash sale (super cepat, minim lock!) |
| **2. Optimistic Locking** | `UPDATE orders SET status = 'PAID', version = version + 1 WHERE id = ? AND version = ?` (`@Version` di JPA) | Konflik jarang (edit profil, update status order) |
| **3. Pessimistic Locking** | `SELECT * FROM wallets WHERE id = ? FOR UPDATE` *(urutkan ID ascending jika > 1 baris!)* | Konflik sangat tinggi & butuh baca beberapa baris sekaligus |

### Transaction Isolation Level (Ringkasan PostgreSQL)
- **`READ COMMITTED`** *(default PostgreSQL)*: mencegah *dirty read*; masih bisa *non-repeatable read* bila query 2x dalam 1 transaksi.
- **`REPEATABLE READ`**: snapshot konsisten sepanjang transaksi; bisa melempar `serialization failure` yang wajib di-retry!
- **`SERIALIZABLE`**: paling ketat & lambat; jarang dipakai kecuali kasus akuntansi khusus dengan retry loop.

---

## 🔴 Level 3 — Lanjutan & Expert (War Stories & Rumus HikariCP)

### 💀 War Story #1 — `HikariPool-1 - Connection is not available, request timed out after 30000ms`!
- **Gejala:** Saat vendor kurir/payment sedang lemot (latensi naik dari 200 ms jadi 8 detik), **SELURUH aplikasi mati total** — bahkan `GET /products` dan `/login` ikut timeout 500!
- **Root Cause:** `@Transactional` membungkus panggilan HTTP `restClient.post()` ke vendor kurir! 15 request checkout bersamaan langsung menahan seluruh `maximumPoolSize=10` koneksi HikariCP selama 8 detik.
- **Fix Arsitektur (Pola Wajib!):**
  1. **TX-1 (Pendek, < 10 ms):** Validasi + simpan `Order(status = PENDING)` + `COMMIT`.
  2. **Di LUAR transaksi:** Panggil HTTP payment/kurir (dengan timeout 3–5 dtk!).
  3. **TX-2 (Pendek, < 10 ms):** Simpan hasil (`PAID` / `FAILED`) + event outbox + `COMMIT`.
  *(Tambahkan juga job rekonsiliasi jika aplikasi crash di antara langkah 2 dan 3!)*

### 💀 War Story #2 — Senior Salah Set `maximum-pool-size = 200`!
- **Mitos:** *"Biar kuat banyak user, set koneksi pool 200!"*
- **Fakta:** Terlalu banyak koneksi justru **melambatkan PostgreSQL** karena CPU *context switching* dan contention disk/lock!
- **Rumus Awal HikariCP:** `connections = (core_count * 2) + effective_spindle_count` (biasanya **10–20** untuk PostgreSQL SSD per service instance; ingat kalikan dengan jumlah pod Kubernetes: 10 pod × 10 = **100 koneksi ke DB**! Pantau `max_connections` DB atau pasang **PgBouncer**!).

### Konfigurasi HikariCP Produksi yang Sehat (`application.yml`)
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
      connection-timeout: 5000      # fail fast 5 detik (jangan 30 detik!)
      idle-timeout: 300000          # 5 menit
      max-lifetime: 1800000         # 30 menit (selalu < timeout firewall/DB!)
      leak-detection-threshold: 10000 # warning log bila 1 koneksi ditahan > 10 detik!
```

### Query Diagnosa Koneksi & Lock Macet di PostgreSQL (Simpan untuk On-Call!)
```sql
SELECT pid, state, wait_event_type, now() - query_start AS duration, query
FROM pg_stat_activity
WHERE state != 'idle'
ORDER BY duration DESC
LIMIT 15;
```

---

## 🧩 Tantangan Puzzle Bertingkat
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m14_database.MiniConnectionAndTxPuzzleTest"`

| Tingkat | Bagian | Hint |
| :---: | :--- | :--- |
| 🟢 | `MiniConnectionPool.borrow/release` | <details><summary>💡 Hint</summary>Cek <code>activeCount &gt;= maxPoolSize</code> → <code>IllegalStateException</code>; increment saat borrow, decrement (jika <code>&gt; 0</code>) saat release.</details> |
| 🟡 | `transferAtomic(...)` | <details><summary>💡 Hint</summary>Validasi input & saldo, simpan <code>oldFrom</code>, debet pengirim, lalu jalankan hook + kredit penerima di dalam <code>try/catch</code> — bila gagal kembalikan <code>ledger.put(fromId, oldFrom)</code> lalu rethrow!</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Paham `PreparedStatement` (index 1), anti SQLi, dan fungsi connection pool.
- **🥈 Silver:** Semua test di `MiniConnectionAndTxPuzzleTest` **hijau** + paham 3 strategi anti *Lost Update*.
- **🥇 Gold:** Bisa menerapkan pola TX-1 → HTTP Call → TX-2, mengatur `leak-detection-threshold`, tahu rumus ukuran pool HikariCP, dan membaca `pg_stat_activity`.

Lanjut ke **[15-java-thread-dan-concurrency.md](15-java-thread-dan-concurrency.md)** →
