# 03 — Java Standard Classes

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥉 Fondasi Pemula → 🥈 Backend Essential
- **Prasyarat:** Modul 01 & 02
- **Estimasi Waktu:** 3–4 jam
- **Puzzle Coding:** [StandardClassesPuzzle.java](../src/main/java/org/lamz/puzzles/m03_standard_classes/StandardClassesPuzzle.java) · **Test:** [StandardClassesPuzzleTest.java](../src/test/java/org/lamz/puzzles/m03_standard_classes/StandardClassesPuzzleTest.java)
- **Target Terukur:** Mengolah teks secara efisien (`StringBuilder`/`StringJoiner`), menghitung uang dengan akurat (`BigDecimal` + `RoundingMode`), memakai `Optional` secara idiomatik (anti `orElse` eager trap), menyamarkan PII di log, serta memilih `SecureRandom` & `Pattern` thread-safe.

---

## 🟢 Level 1 — Pemula (Alat Bawaan JDK Sehari-hari)

### 1.1 `String` Immutable, `StringBuilder` & `StringJoiner`
`String` di Java **tidak pernah bisa diubah isinya**. Setiap `s = s + "x"` di dalam loop membuat objek baru terus-menerus (`O(n²)` alokasi memory).
```java
// Menggabungkan teks non-blank dengan pemisah ", "
StringJoiner joiner = new StringJoiner(", ");
for (String item : items) {
    if (item != null && !item.isBlank()) {
        joiner.add(item.strip());
    }
}
String result = joiner.toString();
```
Helper `String` Java 11–21 yang wajib hafal: `isBlank()`, `strip()`, `repeat(n)`, `lines()`, `formatted(...)`, dan Text Blocks `"""..."""`.

### 1.2 `BigDecimal` — Hukum Wajib untuk Uang & Saldo
```java
// ❌ SALAH: mewarisi error floating-point biner!
BigDecimal bad = new BigDecimal(0.1); // 0.100000000000000005551115123...

// ✅ BENAR: konstruktor String atau BigDecimal.valueOf(...)
BigDecimal subtotal = new BigDecimal("100");
BigDecimal perPerson = subtotal.divide(new BigDecimal("3"), 2, RoundingMode.HALF_UP); // 33.33

// ✅ SELALU bandingkan nilai uang dengan compareTo!
new BigDecimal("100.0").equals(new BigDecimal("100.00"));         // false (beda scale!)
new BigDecimal("100.0").compareTo(new BigDecimal("100.00")) == 0; // true!
```
**Kebijakan pembulatan finansial:**
- `RoundingMode.HALF_UP` — paling umum di invoice/e-commerce Indonesia.
- `RoundingMode.HALF_EVEN` (*banker's rounding*) — mengurangi bias kumulatif pada jutaan perhitungan bunga/rekonsiliasi bank. *(Tanyakan kebijakan finance perusahaanmu!)*

### 1.3 `Optional<T>` — Pengganti Return `null`
```java
Optional<String> maybeEmail = userRepo.findEmailById(userId);

// Cara yang BENAR (declarative chaining):
String email = maybeEmail
    .map(String::strip)
    .filter(e -> !e.isBlank())
    .orElseThrow(() -> new NotFoundException("Email user tidak ditemukan: " + userId));
```

### 1.4 `Objects`, `UUID`, `Base64`, `SecureRandom`
- `Objects.requireNonNull(arg, "arg wajib diisi")` → *fail-fast* di constructor.
- `UUID.randomUUID().toString()` → public ID, `traceId`, `idempotencyKey`.
- `Base64.getUrlEncoder().withoutPadding()` → encoding aman untuk URL (ingat: Base64 adalah **encoding, BUKAN enkripsi!**).
- `SecureRandom` → wajib untuk OTP, reset password token, API secret! **Jangan** pakai `java.util.Random` (bisa ditebak dari seed waktu!).

---

## 🟡 Level 2 — Menengah (PR Review & Standar Spring Boot)

### Senior PR Code Review: `Optional` & `Pattern`
```java
// ❌ PR Junior — memanggil .get() tanpa cek, plus orElse() eager, plus regex compile tiap request!
public String getDisplayName(Long userId) {
    Optional<User> opt = userRepo.findById(userId);
    String name = opt.map(User::getName).orElse(fetchDefaultFromRemoteApi()); // SELALU nembak API!
    if (name.matches("^[a-zA-Z ]+$")) { // regex di-compile ulang tiap request!
        return name;
    }
    return "Guest";
}

// ✅ Versi Di-approve Senior
private static final Pattern ALPHA_SPACE = Pattern.compile("^[a-zA-Z ]+$"); // thread-safe!

public String getDisplayName(Long userId) {
    String name = userRepo.findById(userId)
        .map(User::getName)
        .orElseGet(this::fetchDefaultFromRemoteApi); // LAZY: hanya dipanggil jika kosong!
    return ALPHA_SPACE.matcher(name).matches() ? name : "Guest";
}
```
**Aturan Spring Boot untuk `Optional`:** Hanya sebagai **return type** method! Jangan jadikan field `@Entity`/DTO atau parameter method (tidak `Serializable` & memperumit API).

---

## 🔴 Level 3 — Lanjutan & Expert (War Stories & Jebakan Produksi)

### 💀 War Story #1 — Lonjakan Latensi & Tagihan API Pihak Ketiga Karena `orElse()`!
- **Gejala:** Setiap request checkout membutuhkan tambahan ~120 ms dan bill panggilan layanan eksternal naik 10x lipat, padahal 95% data user **sudah ada di Redis cache**!
- **Root Cause:** `cache.find(key).orElse(externalClient.fetch(key))` — di Java, argumen method dievaluasi **sebelum** `orElse()` berjalan! Jadi walau cache HIT, `externalClient.fetch(key)` tetap dieksekusi 100% setiap request!
- **Fix:** Ganti ke `.orElseGet(() -> externalClient.fetch(key))` → latency turun drastis dan bill turun 95%.

### 💀 War Story #2 — Regex Catastrophic Backtracking (*ReDoS*) Membuat CPU 100%!
- **Gejala:** 1 HTTP request dengan email aneh (`"a".repeat(40) + "!"`) membuat 1 CPU core terkunci 100% selama beberapa menit!
- **Root Cause:** Regex nested quantifier seperti `^([a-zA-Z0-9]+)*@example.com$` memicu *exponential backtracking* (`O(2ⁿ)`).
- **Fix:** Hindari nested quantifier `(a+)+`, batasi panjang input (`@Size(max = 254)`) sebelum menjalankan regex, dan gunakan Jakarta `@Email` / parser standar!

### 💀 War Story #3 — Selisih 1 Rupiah pada Split Bill
Saat membagi `Rp100.000` ke 3 orang (`33.333,33` × 3 = `99.999,99`), ada **sisa `Rp0,01`!** Dalam sistem finansial nyata, **sisa pembulatan wajib dialokasikan ke baris terakhir (atau akun *rounding adjustment*)**, bukan dibuang diam-diam — supaya `sum(parts) == total` tetap terjaga!

---

## 🧩 Tantangan Puzzle Bertingkat

### A. Puzzle Teori
#### 🟢 Puzzle 3.1 — `BigDecimal.equals` vs `compareTo`
`new BigDecimal("50.0").equals(new BigDecimal("50.00"))` vs `.compareTo(...) == 0`?
<details><summary>✅ Kunci & Pembahasan</summary><code>false</code> dan <code>true</code>. <code>equals</code> mengecek scale; <code>compareTo</code> membandingkan nilai matematis.</details>

#### 🟡 Puzzle 3.2 — `Optional.orElse()` Eager Evaluation
`Optional.of("HIT").orElse(callDb())` — apakah `callDb()` dipanggil?
<details><summary>✅ Kunci & Pembahasan</summary><strong>YA!</strong> Argumen selalu dievaluasi sebelum method berjalan. Wajib gunakan <code>orElseGet(this::callDb)</code>.</details>

---

### B. Puzzle Coding (TDD di [StandardClassesPuzzle.java](../src/main/java/org/lamz/puzzles/m03_standard_classes/StandardClassesPuzzle.java))
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m03_standard_classes.StandardClassesPuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟢 | `splitBill(BigDecimal, int)` | <details><summary>💡 Hint</summary>Validasi <code>total == null || parts &lt;= 0</code> → <code>divide(BigDecimal.valueOf(parts), 2, RoundingMode.HALF_UP)</code>.</details> |
| 🟢 | `isSameMoney(BigDecimal, BigDecimal)` | <details><summary>💡 Hint</summary><code>if (a == b) return true; if (a == null || b == null) return false; return a.compareTo(b) == 0;</code>.</details> |
| 🟡 | `resolveWithLazyFallback(Optional, Supplier)` | <details><summary>💡 Hint</summary><code>maybeValue.orElseGet(fallback)</code>.</details> |
| 🟡 | `maskPhoneForLog(String)` | <details><summary>💡 Hint</summary>Null/blank → <code>""</code>; panjang ≤ 8 → <code>"****"</code>; selain itu 4 awal + <code>"*".repeat(len - 8)</code> + 4 akhir.</details> |
| 🟢 | `joinNonBlank(List<String>)` | <details><summary>💡 Hint</summary><code>StringJoiner(", ")</code>, skip null/blank, <code>add(s.strip())</code>.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa memakai `StringJoiner`/`StringBuilder`, `BigDecimal.divide` dengan `RoundingMode`, dan `Optional`.
- **🥈 Silver:** Semua test di `StandardClassesPuzzleTest` **hijau** & tidak pernah memakai `orElse()` untuk operasi mahal.
- **🥇 Gold:** Bisa menjelaskan sisa pembulatan split bill, ReDoS pada regex, `SecureRandom`, dan masking PII untuk kepatuhan audit.

Lanjut ke **[04-java-generics.md](04-java-generics.md)** →
