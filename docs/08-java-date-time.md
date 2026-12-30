# 08 — Java Date & Time (`java.time`) (Workshop Lengkap)

> **Catatan Cara Baca:** Bug tanggal/waktu hampir selalu muncul saat aplikasi naik dari laptop (WIB, UTC+7) ke server Docker (UTC+0). Kita belajar cara membuat, menghitung, memformat, mengonversi zona waktu, dan menguji waktu secara deterministik memakai `Clock`!
>
> **Puzzle Coding:** [DateTimePuzzle.java](../src/main/java/org/lamz/puzzles/m08_datetime/DateTimePuzzle.java) · **Test:** [DateTimePuzzleTest.java](../src/test/java/org/lamz/puzzles/m08_datetime/DateTimePuzzleTest.java)

---

## 1. Memilih Class `java.time` (Jangan Pernah Pakai `java.util.Date` Lagi!)

| Situasi Nyata | Class yang Dipakai | Contoh Isi |
| :--- | :--- | :--- |
| Timestamp audit (`createdAt`, `paidAt`, OTP) | **`Instant`** (selalu UTC) | `2026-12-30T02:30:00Z` |
| Tanggal lahir, jatuh tempo, libur | **`LocalDate`** | `2026-12-30` |
| Jam buka toko | **`LocalTime`** | `09:30:00` |
| Jadwal tanpa konteks zona | **`LocalDateTime`** *(hati-hati!)* | `2026-12-30T09:30:00` |
| Waktu lengkap dengan zona IANA | **`ZonedDateTime`** | `2026-12-30T09:30+07:00[Asia/Jakarta]` |
| JSON REST API ISO-8601 | **`OffsetDateTime`** | `2026-12-30T09:30+07:00` |
| Lama waktu (menit/detik/jam) | **`Duration`** | `Duration.ofMinutes(5)` |
| Lama kalender (hari/bulan/tahun) | **`Period`** | `Period.ofMonths(1)` |

---

## 2. Cara Membuat, Mengubah, & Memformat Tanggal (Semuanya *Immutable*!)

```java
// 1. Membuat tanggal & waktu
LocalDate tanggal = LocalDate.of(2026, 12, 30);
LocalDate hariIni = LocalDate.now();
Instant sekarangUtc = Instant.now();
Instant dariTeks = Instant.parse("2026-01-01T10:00:00Z");

// 2. Mengubah (WAJIB simpan return value karena IMMUTABLE!)
tanggal.plusDays(1);                  // ❌ tidak mengubah `tanggal`!
LocalDate besok = tanggal.plusDays(1); // ✅ 2026-12-31
LocalDate bulanDepan = LocalDate.of(2026, 1, 31).plusMonths(1); // 2026-02-28 (di-clamp otomatis!)

// 3. Memformat & Parsing (DateTimeFormatter AMAN multithread!)
DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
String teks = tanggal.format(fmt);          // "30/12/2026"
LocalDate parsed = LocalDate.parse("30/12/2026", fmt);

// 4. Membandingkan
tanggal.isBefore(besok);  // true
tanggal.isAfter(besok);   // false
```

---

## 3. Cara Mengonversi "Hari di Jakarta (WIB)" → Rentang UTC (`Instant`)

Bayangkan server Docker berjalan di **UTC**. User di Jakarta bertanya: *"Berapa total transaksi tanggal `2026-12-30`?"*
- Jam `00:00:00` WIB tanggal 30 Desember sebenarnya adalah jam **`17:00:00Z` tanggal 29 Desember** di UTC!
- Jam `00:00:00` WIB tanggal 31 Desember adalah jam **`17:00:00Z` tanggal 30 Desember** di UTC!

**Cara menulisnya di Java (tanpa hitung `-7` manual!):**
```java
ZoneId wib = ZoneId.of("Asia/Jakarta");
LocalDate date = LocalDate.of(2026, 12, 30);

Instant startUtc = date.atStartOfDay(wib).toInstant();             // 2026-12-29T17:00:00Z (inklusif >=)
Instant endUtc   = date.plusDays(1).atStartOfDay(wib).toInstant(); // 2026-12-30T17:00:00Z (eksklusif <)
```
Di SQL kamu query memakai interval setengah-terbuka: **`WHERE created_at >= :startUtc AND created_at < :endUtc`** — tidak ada transaksi `23:59:59.500` yang terlewat!

---

## 4. Cara Mengiterasi Hari Kerja (`DayOfWeek`)

```java
LocalDate cursor = startInclusive;
long businessDays = 0;
while (!cursor.isAfter(endInclusive)) {
    DayOfWeek day = cursor.getDayOfWeek();
    if (day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY) {
        businessDays++;
    }
    cursor = cursor.plusDays(1); // jangan lupa assign!
}
```
*(Alternatif Java 9+ yang super rapi: `startInclusive.datesUntil(endInclusive.plusDays(1)).filter(...).count()`.)*

---

## 5. Cara Kerja `Clock` Injection (Rahasia Unit Test Anti-Flaky!)

Daripada menulis `Instant.now()` langsung (yang membuat hasil test berbeda tiap detik), terima parameter **`Clock`**:
```java
public static boolean isExpired(Instant createdAt, Duration ttl, Clock clock) {
    Instant deadline = createdAt.plus(ttl);
    Instant now = Instant.now(clock); // di prod pakai Clock.systemUTC(); di test pakai Clock.fixed(...)!
    return now.isAfter(deadline);     // tepat di deadline -> belum expired!
}
```
- `createdAt = 10:00:00`, `ttl = 5 menit` → `deadline = 10:05:00`.
- `now = 10:05:00` → `isAfter` = `false` (masih berlaku!).
- `now = 10:05:01` → `isAfter` = `true` (sudah kadaluwarsa!).

---

## 6. Puzzle Coding: [DateTimePuzzle.java](../src/main/java/org/lamz/puzzles/m08_datetime/DateTimePuzzle.java)
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m08_datetime.DateTimePuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟢 | `localDayToUtcRange` | <details><summary>💡 Hint</summary>Lihat Bagian 3!</details> |
| 🟢 | `isExpired` | <details><summary>💡 Hint</summary>Lihat Bagian 5!</details> |
| 🟡 | `countBusinessDays` | <details><summary>💡 Hint</summary>Jika <code>start.isAfter(end)</code> return <code>0</code>; gunakan loop atau <code>datesUntil</code> di Bagian 4!</details> |

---

## 7. Catatan Senior: War Stories
1. **Laporan keuangan selisih 7 jam:** Server UTC menjalankan `DATE(created_at) = '2026-12-30'`, transaksi 00:00–06:59 WIB jatuh ke tanggal kemarin! Selalu simpan `TIMESTAMPTZ` / `Instant` dan konversi batas hari eksplisit.
2. **`SimpleDateFormat` static = tanggal invoice tertukar antar user!** Ganti dengan `DateTimeFormatter`.
3. **Jalankan JVM produksi dengan `-Duser.timezone=UTC`.**

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa membuat, menambah, membandingkan, dan memformat `LocalDate` & `Instant`.
- **🥈 Silver:** Semua test `DateTimePuzzleTest` **hijau** & paham `Clock` injection.
- **🥇 Gold:** Paham bug UTC vs WIB, interval setengah-terbuka, dan bahaya `SimpleDateFormat`.

Lanjut ke **[09-java-io-nio.md](09-java-io-nio.md)** →
