# 21 — REST API Production, JPA/Hibernate Internals & SQL Tuning (Workshop)

> **Catatan Cara Baca:** Di modul ini kita **membangun mekanisme keandalan produksi langkah demi langkah** (sesuai puzzle [ProductionReliabilityPuzzle.java](../src/main/java/org/lamz/puzzles/m20_production/ProductionReliabilityPuzzle.java)!), ditambah cara nyata mendeteksi/membasmi **N+1 Query** Hibernate, **Flyway zero-downtime migration**, dan membaca **`EXPLAIN ANALYZE`**.
>
> **Puzzle Coding:** [ProductionReliabilityPuzzle.java](../src/main/java/org/lamz/puzzles/m20_production/ProductionReliabilityPuzzle.java) · **Test:** [ProductionReliabilityPuzzleTest.java](../src/test/java/org/lamz/puzzles/m20_production/ProductionReliabilityPuzzleTest.java)

---

## 1. Error Handling Seragam: RFC 9457 `ProblemDetail` (`@RestControllerAdvice`)

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ProblemDetail handleBusiness(BusinessException ex) {
        log.warn("business error code={} msg={}", ex.getErrorCode(), ex.getMessage());
        var pd = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
        pd.setProperty("errorCode", ex.getErrorCode());
        pd.setProperty("traceId", MDC.get("traceId"));
        return pd;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("unhandled exception", ex); // JANGAN bocorkan stack trace ke JSON client!
        var pd = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Terjadi gangguan sistem");
        pd.setProperty("traceId", MDC.get("traceId"));
        return pd;
    }
}
```

---

## 2. Walkthrough: Membangun **`IdempotencyGuard`** (Anti Double-Charge!)

**Masalah:** Client menekan "Bayar", server memproses sukses, jaringan putus sebelum response sampai → client retry dengan `Idempotency-Key` yang sama!

**Mekanisme langkah demi langkah (persis isi puzzle!):**
1. Buat `private record Entry<T>(String payloadHash, T response) {}` dan `private final Map<String, Entry<T>> store = new HashMap<>();`.
2. Validasi `key` dan `payloadHash` tidak null/blank (lempar `IllegalArgumentException`!).
3. Cek apakah `store.containsKey(key)`:
   - **Sudah ada & `existing.payloadHash().equals(payloadHash)`** → **kembalikan `existing.response()`** (TANPA memanggil `action.get()` lagi!).
   - **Sudah ada & `payloadHash` BERBEDA** → **lempar `new IdempotencyConflictException(...)`** (di Spring API dipetakan ke **`409 Conflict`**!).
4. Belum ada → jalankan `T result = action.get();`, simpan `store.put(key, new Entry<>(payloadHash, result));`, lalu return `result`!

*(Di produksi nyata, `Map` diganti tabel PostgreSQL dengan **`UNIQUE(idempotency_key)`** agar aman lintas banyak pod Kubernetes!)*

---

## 3. Walkthrough: Membangun **`KeysetPaginator`** (Pagination Cepat Tanpa `OFFSET`!)

**Kenapa `OFFSET 500000` lambat?** PostgreSQL tetap membaca & membuang 500.000 baris pertama setiap halaman diminta!

**Mekanisme Cursor Pagination (`limit + 1` trick — tanpa `COUNT(*)`!):**
1. Validasi `limit >= 1`.
2. Urutkan `allRows` berdasarkan `id` **descending** (`Comparator.comparingLong(OrderRow::id).reversed()`).
3. Jika `afterCursorId != null`, filter hanya baris dengan **`row.id() < afterCursorId`**.
4. Ambil maksimal **`limit + 1`** baris!
5. Cek ukuran hasil:
   - Jika `fetched.size() > limit`: ada halaman berikutnya! Potong jadi **`fetched.subList(0, limit)`** (`List.copyOf(...)`), set `hasNext = true`, dan `nextCursorId = items.getLast().id()`.
   - Jika `fetched.size() <= limit`: ini halaman terakhir! `hasNext = false`, `nextCursorId = null`.

SQL aslinya di PostgreSQL (super cepat < 2 ms dengan index `(created_at DESC, id DESC)`):
```sql
SELECT * FROM orders
WHERE (created_at, id) < (:lastCreatedAt, :lastId)
ORDER BY created_at DESC, id DESC
LIMIT :limitPlusOne;
```

---

## 4. JPA / Hibernate Internals (Cara Mengenali & Memperbaiki Bugnya!)

### A. *Dirty Checking*
Di dalam `@Transactional`, Hibernate membandingkan snapshot `@Entity` saat di-load vs saat commit lalu otomatis menjalankan `UPDATE` tanpa memanggil `save()`. Untuk endpoint baca saja, pakai **`@Transactional(readOnly = true)`** agar snapshot dimatikan!

### B. **N+1 Query Problem** — Cara Deteksi & 3 Perbaikan
- **Masalah:** Mengambil 20 order (1 query) lalu loop `order.getItems()` (20 query terpisah) = **21 query!**
- **Deteksi:** Set `spring.jpa.properties.hibernate.generate_statistics=true` di dev atau pakai test counter query.
- **3 Perbaikan:**
  1. `SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items WHERE o.userId = :uid`
  2. `@EntityGraph(attributePaths = "items")`
  3. **DTO Projection Query** (`SELECT new ...OrderSummaryDto(o.id, o.total) FROM Order o ...`) — paling hemat RAM!
- **Jebakan `HHH90003004`:** Jangan gabungkan `JOIN FETCH` koleksi (`@OneToMany`) langsung dengan `Pageable`! Hibernate akan menarik semua baris ke RAM untuk di-paginate. **Solusi:** Query 1 ambil `List<Long> pageIds` (ter-paginate di SQL), Query 2 ambil detail `WHERE o.id IN (:pageIds)`!

### C. `LazyInitializationException`
Terjadi saat akses relasi `LAZY` di luar `@Transactional` (mis. di Controller). **Jangan** nyalakan `open-in-view=true` atau `FetchType.EAGER` — map Entity → `record` DTO **di dalam Service** dengan query yang lengkap!

---

## 5. Flyway Zero-Downtime & Membaca `EXPLAIN ANALYZE`

- **Flyway *Expand → Migrate → Contract*:** Jangan rename/drop kolom dalam 1 rilis! Tambah kolom baru nullable (Rilis 1) → dual-write + backfill (Rilis 2) → baca kolom baru (Rilis 3) → hapus kolom lama (Rilis 4).
- **Index di tabel besar PostgreSQL:** Pakai **`CREATE INDEX CONCURRENTLY`** agar tidak mengunci operasi `INSERT`/`UPDATE` produksi!
- **`EXPLAIN (ANALYZE, BUFFERS)`:** Waspadai **`Seq Scan`** pada tabel besar. Ingat aturan **Leftmost Prefix** pada composite index `(user_id, status, created_at DESC)`.

---

## 6. Puzzle Coding (Bagian Modul 21): [ProductionReliabilityPuzzle.java](../src/main/java/org/lamz/puzzles/m20_production/ProductionReliabilityPuzzle.java)
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m20_production.ProductionReliabilityPuzzleTest"`

| Tingkat | Bagian | Hint |
| :---: | :--- | :--- |
| 🟡 | `IdempotencyGuard.execute` | <details><summary>💡 Hint</summary>Ikuti 4 langkah di Bagian 2!</details> |
| 🟡 | `paginateDescending` | <details><summary>💡 Hint</summary>Ikuti 5 langkah di Bagian 3!</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Paham `ProblemDetail`, `Idempotency-Key`, dan kenapa `OFFSET` besar lambat.
- **🥈 Silver:** Test `IdempotencyGuard` & `KeysetPaginator` **hijau**, serta paham cara membasmi N+1 query.
- **🥇 Gold:** Menguasai `HHH90003004`, *Expand & Contract* Flyway, `CREATE INDEX CONCURRENTLY`, dan `EXPLAIN (ANALYZE, BUFFERS)`.

Lanjut ke **[22-security-resilience-dan-oncall-runbook.md](22-security-resilience-dan-oncall-runbook.md)** →
