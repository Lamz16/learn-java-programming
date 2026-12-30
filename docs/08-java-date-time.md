# 08 — Java Date & Time (`java.time`)

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥈 Junior → Mid Backend
- **Prasyarat:** Modul 01–03
- **Estimasi Waktu:** 2–3 jam
- **Puzzle Coding:** [DateTimePuzzle.java](../src/main/java/org/lamz/puzzles/m08_datetime/DateTimePuzzle.java) · **Test:** [DateTimePuzzleTest.java](../src/test/java/org/lamz/puzzles/m08_datetime/DateTimePuzzleTest.java)
- **Target Terukur:** Bisa memilih kelas `java.time` yang tepat, mengonversi hari lokal (`Asia/Jakarta`) ke rentang UTC (`Instant`), dan membuat logic waktu mudah dites dengan `Clock`.

---

## 🟢 Level 1 — Pemula (Jangan Pakai `java.util.Date` Lagi!)

Dulu Java punya `Date`, `Calendar`, dan `SimpleDateFormat` yang membingungkan dan rawan bug. Di Java modern, **selalu gunakan `java.time`** (semua class-nya **immutable** dan **thread-safe**):

| Class | Menyimpan Apa? | Contoh | Dipakai Untuk |
| :--- | :--- | :--- | :--- |
| **`Instant`** | Titik waktu absolut UTC | `2026-12-30T02:30:00Z` | Audit `createdAt`, `updatedAt`, `expiredAt` |
| **`LocalDate`** | Tanggal saja | `2026-12-30` | Tanggal lahir, jatuh tempo invoice |
| **`LocalTime`** | Jam saja | `09:30:00` | Jam buka toko |
| **`LocalDateTime`** | Tanggal + jam (tanpa zona!) | `2026-12-30T09:30` | Hati-hati: ambigu kalau server UTC & user WIB! |
| **`ZonedDateTime`** | Tanggal + jam + zona IANA | `2026-12-30T09:30+07:00[Asia/Jakarta]` | Konversi waktu lokal ↔ UTC |
| **`Duration`** | Selisih jam/menit/detik | `Duration.ofMinutes(5)` | TTL OTP, timeout |
| **`Period`** | Selisih tahun/bulan/hari | `Period.ofDays(7)` | Masa langganan, umur |

### Contoh Dasar: Immutability!
```java
LocalDate hariIni = LocalDate.of(2026, 12, 30);
hariIni.plusDays(1); // ❌ TIDAK mengubah hariIni! (karena immutable!)
LocalDate besok = hariIni.plusDays(1); // ✅ wajib simpan return value-nya!
```

### Contoh Konversi Hari Jakarta (WIB, UTC+7) → UTC
```java
LocalDate tanggal = LocalDate.of(2026, 12, 30);
ZoneId jakarta = ZoneId.of("Asia/Jakarta");

Instant mulaiUtc = tanggal.atStartOfDay(jakarta).toInstant();               // 2026-12-29T17:00:00Z
Instant akhirUtc = tanggal.plusDays(1).atStartOfDay(jakarta).toInstant();   // 2026-12-30T17:00:00Z
```
*(Perhatikan betapa bersihnya `atStartOfDay(zone).toInstant()` — tidak perlu hitung manual `-7 jam`!)*

---

## 🟡 Level 2 — Menengah (Trik Senior: Inject `java.time.Clock`!)

**Masalah:** Kalau di service kamu menulis `Instant.now()`, unit test menjadi sulit karena waktu komputer terus berubah!

**Solusi:** Terima parameter **`Clock`** (di Spring Boot cukup daftarkan `@Bean Clock clock() { return Clock.systemUTC(); }`):
```java
public static boolean isExpired(Instant createdAt, Duration ttl, Clock clock) {
    Instant deadline = createdAt.plus(ttl);
    return Instant.now(clock).isAfter(deadline); // tepat di batas = belum expired!
}
```
Di unit test, kamu tinggal pakai **`Clock.fixed(...)`** — test 100% stabil selamanya tanpa `Thread.sleep()`!

---

## 🔴 Level 3 — Lanjutan & Expert (Jebakan Produksi)

1. **Server Docker UTC vs User WIB:** Query laporan "transaksi hari ini di Jakarta" memakai `00:00Z..24:00Z` akan meleset 7 jam! Selalu konversi lewat `atStartOfDay(zone).toInstant()` dengan interval setengah terbuka `[startInclusive, endExclusive)`.
2. **`SimpleDateFormat` Tidak Thread-Safe:** Jika ditaruh sebagai `static final` di Spring Singleton, tanggal antar user bisa saling tertimpa! Selalu pakai **`DateTimeFormatter`** (immutable & thread-safe).
3. **`plusMonths(1)` di Akhir Bulan:** `LocalDate.of(2026, 1, 31).plusMonths(1)` hasilnya **`2026-02-28`** (otomatis dipotong ke hari terakhir yang valid).

---

## 🧩 Tantangan Puzzle Bertingkat

### A. Puzzle Teori
#### 🟢 Puzzle 8.1 — Immutability Trap
`LocalDate d = LocalDate.of(2026, 12, 30); d.plusDays(5); System.out.println(d);` → output?
<details><summary>✅ Kunci & Pembahasan</summary><code>2026-12-30</code>! Semua class <code>java.time</code> immutable; wajib simpan return value-nya.</details>

---

### B. Puzzle Coding (TDD di [DateTimePuzzle.java](../src/main/java/org/lamz/puzzles/m08_datetime/DateTimePuzzle.java))

Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m08_datetime.DateTimePuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟢 | `localDayToUtcRange(LocalDate, ZoneId)` | <details><summary>💡 Hint</summary><code>start = date.atStartOfDay(zone).toInstant()</code>, <code>end = date.plusDays(1).atStartOfDay(zone).toInstant()</code>.</details> |
| 🟢 | `isExpired(Instant, Duration, Clock)` | <details><summary>💡 Hint</summary><code>return Instant.now(clock).isAfter(createdAt.plus(ttl));</code>.</details> |
| 🟡 | `countBusinessDays(LocalDate, LocalDate)` | <details><summary>💡 Hint</summary>Jika <code>start.isAfter(end)</code> return <code>0</code>. Loop dari <code>start</code> sampai <code>!cur.isAfter(end)</code> (atau pakai <code>start.datesUntil(end.plusDays(1))</code>), hitung yang <code>getDayOfWeek()</code> bukan <code>SATURDAY</code> / <code>SUNDAY</code>.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa memakai `LocalDate`, `Instant`, `Duration`, dan ingat sifat immutable `java.time`.
- **🥈 Silver:** Semua test di `DateTimePuzzleTest` **hijau** & paham pola `Clock` injection.
- **🥇 Gold:** Bisa menjelaskan masalah UTC vs WIB pada query laporan dan bahaya `SimpleDateFormat` di server multithread.

Lanjut ke **[09-java-io-nio.md](09-java-io-nio.md)** →
