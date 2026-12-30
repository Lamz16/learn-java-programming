# 21 — REST API Production, JPA/Hibernate Internals & SQL Tuning

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥇 Senior Field Manual (Inti Keseharian Backend!)
- **Prasyarat:** Modul 10 (`record`), 14 (JDBC & Locking), 20 (Spring Boot Core)
- **Puzzle Pendamping:** [ProductionReliabilityPuzzle.java](../src/main/java/org/lamz/puzzles/m20_production/ProductionReliabilityPuzzle.java) · **Test:** [ProductionReliabilityPuzzleTest.java](../src/test/java/org/lamz/puzzles/m20_production/ProductionReliabilityPuzzleTest.java)
- **Estimasi Waktu:** 5–6 jam
- **Target Terukur:** Merancang REST API tahan retry (*Idempotency-Key*, RFC 9457 `ProblemDetail`, **Cursor/Keyset Pagination**), memahami internal Hibernate (*dirty checking*, *N+1 query*, *LazyInitializationException*), menjalankan **Flyway zero-downtime migration**, dan membaca **`EXPLAIN ANALYZE`**.

---

## 1. Standar Error REST API: RFC 9457 `ProblemDetail` (`@RestControllerAdvice`)

Spring Boot 3+ mendukung standar `ProblemDetail` secara bawaan agar seluruh service punya format error seragam:
```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ProblemDetail handleBusiness(BusinessException ex) {
        log.warn("business rule rejected code={} msg={}", ex.getErrorCode(), ex.getMessage());
        var pd = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
        pd.setProperty("errorCode", ex.getErrorCode());
        pd.setProperty("traceId", MDC.get("traceId"));
        return pd;
    }

    @ExceptionHandler(Exception.class) // JARING PENGAMAN TERAKHIR: jangan bocorkan stack trace ke client!
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("unhandled exception", ex);
        var pd = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Terjadi gangguan sistem");
        pd.setProperty("traceId", MDC.get("traceId"));
        return pd;
    }
}
```

---

## 2. Idempotency-Key (Wajib untuk Endpoint Pembayaran / Order!)

**Masalah:** User menekan tombol **"Bayar"** di HP saat sinyal putus-nyambung. Request pertama sudah berhasil mendebet saldo, tapi response hilang di jalan → aplikasi mobile melakukan retry dengan `POST /transfer` yang sama → **saldo terdebet 2x!**

**Solusi Senior:**
1. Client mengirim header **`Idempotency-Key: <uuid>`** (unik per aksi tombol Bayar).
2. Buat tabel DB dengan **`UNIQUE(idempotency_key)`** + simpan `request_hash` (SHA-256 payload)!
3. Saat request masuk:
   - Key belum ada → proses & simpan `(key, request_hash, response)`.
   - Key sudah ada & `request_hash` **sama** → kembalikan **response yang sama** tanpa mendebet ulang!
   - Key sudah ada & `request_hash` **berbeda** → tolak dengan **`409 Conflict`** (client nakal/bug memakai ulang key untuk nominal berbeda!).

---

## 3. Pagination: `OFFSET` Lambat vs **Keyset / Cursor Pagination**!

```sql
-- ❌ OFFSET besar: PostgreSQL tetap membaca & membuang 500.000 baris pertama!
SELECT * FROM orders ORDER BY created_at DESC, id DESC LIMIT 20 OFFSET 500000;

-- ✅ Keyset / Cursor Pagination: langsung lompat via index dalam < 2 ms!
SELECT * FROM orders
WHERE (created_at, id) < (:lastCreatedAt, :lastId)
ORDER BY created_at DESC, id DESC
LIMIT 21; -- trik senior: ambil limit + 1 untuk tahu `hasNext` tanpa COUNT(*) mahal!
```
*(Gunakan `Slice<T>` atau Cursor response untuk feed/mobile/export besar; hindari `COUNT(*)` penuh di tabel puluhan juta baris!)*

---

## 4. Hibernate / JPA Internals yang Wajib Kamu Paham

### A. *Dirty Checking* (Kenapa Entity Berubah Tanpa Memanggil `save()`!)
Di dalam `@Transactional`, Hibernate menyimpan snapshot semua `@Entity` yang di-load (*Managed state*). Saat commit, Hibernate membandingkan snapshot vs nilai terbaru dan otomatis mengirim `UPDATE` jika ada perubahan!
- **Tip performa:** Untuk endpoint **hanya baca**, selalu tambahkan **`@Transactional(readOnly = true)`** → mematikan overhead snapshot dirty checking (+ memungkinkan routing ke DB read-replica!).

### B. **N+1 Query Problem** (Pembunuh Performa #1 di Spring Data JPA!)
- **Gejala:** Endpoint `GET /orders` (20 order) menjalankan **1 query** ambil orders + **20 query** terpisah ambil `order.getItems()` = **21 round-trip ke DB!** (Di 1.000 order = **1.001 query!**).
- **Deteksi:** Aktifkan di local/dev: `spring.jpa.properties.hibernate.generate_statistics=true` (atau library `datasource-proxy` / QuickPerf di test!).
- **3 Solusi:**
  1. **`JOIN FETCH` JPQL:** `SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items WHERE o.userId = :uid`
  2. **`@EntityGraph(attributePaths = "items")`**
  3. **DTO Projection Query** (paling cepat & hemat RAM untuk read-only list!)
- *(Hati-hati `JOIN FETCH` + pagination `Pageable`: Hibernate bisa melakukan pagination **di memory JVM** — warning `HHH90003004: firstResult/maxResults specified with collection fetch`! Solusi: ambil ID page dulu, lalu fetch detail dengan `WHERE o.id IN (:ids)`!)*

### C. `LazyInitializationException`
Muncul saat kode mencoba mengakses relasi `LAZY` **di luar** `@Transactional` (mis. di Controller saat map ke DTO).
- **❌ Solusi buruk:** Menyalakan `spring.jpa.open-in-view=true` atau mengubah semua `@OneToMany` menjadi `FetchType.EAGER`.
- **✅ Solusi benar:** Map Entity → `record` DTO **di dalam Service** memakai query yang memang mengambil relasi yang dibutuhkan (`JOIN FETCH` / DTO projection)!

---

## 5. Flyway Zero-Downtime Migration (*Expand & Contract*)

**Dilarang keras** `ddl-auto=update` di production! Gunakan file SQL berurutan: `V1__init.sql`, `V2__add_idempotency_key.sql`.

**Aturan PostgreSQL saat tabel sudah jutaan baris:**
- **Jangan pernah `rename` / `drop` kolom dalam 1 rilis** saat pod lama masih berjalan (rolling update → pod lama langsung crash `column does not exist`!).
- Pakai pola **Expand → Migrate → Contract**:
  1. Rilis 1: Tambah kolom baru (nullable!).
  2. Rilis 2: Tulis ke kolom lama + baru, backfill data lama bertahap.
  3. Rilis 3: Baca dari kolom baru.
  4. Rilis 4: Baru hapus kolom lama!
- **Tambahkan index di tabel besar** memakai **`CREATE INDEX CONCURRENTLY`** (di luar transaksi Flyway) agar tabel produksi **tidak terkunci (lock write)** selama pembuatan index!

---

## 6. SQL Indexing & Membaca `EXPLAIN ANALYZE`

```sql
EXPLAIN (ANALYZE, BUFFERS)
SELECT id, total FROM orders WHERE user_id = 42 AND status = 'PAID' ORDER BY created_at DESC LIMIT 20;
```
Tanda bahaya yang langsung dicari senior:
- **`Seq Scan`** pada tabel ratusan ribu baris (tidak ada index!).
- **`actual time`** jauh besar atau **`Buffers: shared read`** tinggi.
- **Composite Index Rule (*Leftmost Prefix*):** Index `(user_id, status, created_at DESC)` melayani query `WHERE user_id = ?`, `WHERE user_id = ? AND status = ?`, dan `ORDER BY created_at DESC`, tetapi **tidak optimal** untuk query `WHERE status = ?` saja tanpa `user_id`!

---

## 7. Checklist Kesiapan Modul 21
- [ ] Semua error API memakai format konsisten `ProblemDetail` + `traceId`, tanpa membocorkan stack trace.
- [ ] Endpoint finansial mendukung `Idempotency-Key` + `UNIQUE` DB + `request_hash`.
- [ ] Selesaikan puzzle `IdempotencyGuard` dan `KeysetPaginator` di [ProductionReliabilityPuzzle.java](../src/main/java/org/lamz/puzzles/m20_production/ProductionReliabilityPuzzle.java)!
- [ ] Bisa menjelaskan & membasmi N+1 query, `HHH90003004`, dan `LazyInitializationException`.
- [ ] Paham *Expand & Contract* Flyway dan `CREATE INDEX CONCURRENTLY` di PostgreSQL.

Lanjut ke **[22-security-resilience-dan-oncall-runbook.md](22-security-resilience-dan-oncall-runbook.md)** →
