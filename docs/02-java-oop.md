# 02 — Java OOP (Object-Oriented Programming)

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥉 Fondasi Pemula → 🥈 Jembatan Backend
- **Prasyarat:** Modul 01 (Java Dasar)
- **Estimasi Waktu:** 4–5 jam
- **Puzzle Coding:** [OopPuzzle.java](../src/main/java/org/lamz/puzzles/m02_oop/OopPuzzle.java) · **Test:** [OopPuzzleTest.java](../src/test/java/org/lamz/puzzles/m02_oop/OopPuzzleTest.java)
- **Target Terukur:** Merancang domain object ter-encapsulasi (*rich domain model*), memakai `interface` untuk polymorphism, mendesain hierarki custom `RuntimeException` untuk REST API, dan mengimplementasikan kontrak `equals`/`hashCode` tanpa bug Hibernate.

> **👴 Pesan Pembuka dari Senior:** Di kantor, perbedaan antara kode "spaghetti" dan kode yang masih enak dirawat 5 tahun lagi ada di OOP. Junior biasanya bikin *anemic model* (semua field punya `get/set` terbuka, lalu validasi tersebar di 14 file service). Senior mengunci aturan bisnis **di dalam objeknya sendiri** sehingga state ilegal tidak mungkin terjadi!

---

## 🟢 Level 1 — Pemula (Analogi & Sintaks Lengkap)

### 1.1 Class, Object, Constructor & Encapsulation
Bayangkan `BankAccount` seperti **brankas ATM**, bukan dompet terbuka: kamu tidak boleh mengubah angka saldo sesuka hati (`account.balance = -500_000`), kamu hanya boleh memanggil operasi sah (`deposit` / `withdraw`) yang mengecek aturannya dulu.

```java
public class BankAccount {
    private final String accountId; // final = tidak bisa berubah sejak lahir
    private BigDecimal balance;     // private = tidak ada setter publik!

    public BankAccount(String accountId, BigDecimal initialBalance) {
        if (accountId == null || accountId.isBlank()) {
            throw new IllegalArgumentException("accountId wajib diisi");
        }
        if (initialBalance == null || initialBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("saldo awal tidak boleh negatif: " + initialBalance);
        }
        this.accountId = accountId;
        this.balance = initialBalance;
    }

    public BigDecimal getBalance() { return balance; }

    public void withdraw(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("nominal tarik harus > 0: " + amount);
        }
        if (balance.compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Saldo tidak cukup. Tersedia: " + balance);
        }
        this.balance = this.balance.subtract(amount); // BigDecimal immutable!
    }
}
```

### 1.2 Access Modifier (Prinsip *Least Privilege*)
| Modifier | Class sendiri | Package sama | Subclass (beda pkg) | Publik |
| :--- | :---: | :---: | :---: | :---: |
| `private` | ✅ | ❌ | ❌ | ❌ |
| *(package-private)* | ✅ | ✅ | ❌ | ❌ |
| `protected` | ✅ | ✅ | ✅ | ❌ |
| `public` | ✅ | ✅ | ✅ | ✅ |

**Kebiasaan kantor:** Mulai dari **`private`**, naikkan ke *package-private* (test di package yang sama tetap bisa mengakses!), baru `public` kalau memang dipakai lintas module.

### 1.3 `interface` vs `abstract class` & Polymorphism
- **`interface`:** Kontrak perilaku (`PaymentGateway`, `DiscountPolicy`, `OrderRepository`). 1 class bisa `implements` banyak interface. Bisa punya `default`/`static`/`private` method (Java 9+).
- **`abstract class`:** Induk bersama untuk keluarga class yang berbagi **state/field mutable** dan *template method*. Hanya boleh `extends` 1 class.
- **Polymorphism (Dynamic Dispatch):** Service memanggil `discountPolicy.applyDiscount(price)` — tidak peduli implementasinya `PercentageDiscount` atau `FlatDiscount`, Java otomatis memanggil versi objek aslinya saat runtime.

### 1.4 Custom Exception Hierarchy
```java
// Unchecked base exception dengan error code stabil untuk frontend/mobile!
public abstract class BusinessException extends RuntimeException {
    private final String errorCode;

    protected BusinessException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() { return errorCode; }
}

public class InsufficientBalanceException extends BusinessException {
    public InsufficientBalanceException(String message) {
        super("WALLET_INSUFFICIENT_BALANCE", message);
    }
}
```
> Di Spring Boot, `@RestControllerAdvice` menangkap `BusinessException` lalu mengubahnya jadi JSON konsisten (`422 Unprocessable Entity` + `errorCode`) — frontend cukup membaca `errorCode` (stabil), bukan mem-parsing string pesan bahasa Indonesia!

---

## 🟡 Level 2 — Menengah (Kontrak Objek & PR Review)

### 2.1 `equals()`, `hashCode()` & `toString()`
Kontrak emas: **jika `a.equals(b)` adalah `true`, maka `a.hashCode() == b.hashCode()` WAJIB `true`.**
```java
@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof SkuKey other)) return false;
    return Objects.equals(this.code, other.code);
}

@Override
public int hashCode() {
    return Objects.hash(this.code);
}
```

### 2.2 Senior PR Code Review: `❌ Ditolak` vs `✅ Di-approve`
```java
// ❌ PR Junior — menelan exception & kehilangan cause asli!
try {
    paymentGateway.charge(order);
} catch (Exception e) {
    throw new RuntimeException("Payment gagal"); // stack trace asli HILANG!
}

// ✅ Versi Di-approve Senior — tangkap spesifik & pertahankan root cause `e`!
try {
    paymentGateway.charge(order);
} catch (GatewayTimeoutException e) {
    throw new PaymentPendingException("Menunggu konfirmasi gateway untuk order " + order.getId(), e);
}
```

### 2.3 Exception Hierarchy & Spring `@Transactional`
```mermaid
flowchart TD
    T["Throwable"] --> E["Exception (Checked: IOException, SQLException)"]
    T --> Err["Error (Fatal: OOM, StackOverflow)"]
    E --> RE["RuntimeException (Unchecked — DEFAULT rollback @Transactional!)"]
```
- **WAJIB INGAT:** `@Transactional` Spring secara default **TIDAK melakukan rollback** untuk checked exception (seperti `IOException` atau `SQLException`) kecuali ditulis `@Transactional(rollbackFor = Exception.class)`!

---

## 🔴 Level 3 — Lanjutan & Expert (War Stories & Jebakan Produksi)

### 💀 War Story #1 — `@Entity` JPA + Lombok `@Data` = Outage Memory & N+1!
- **Gejala:** Endpoint `GET /api/orders` tiba-tiba melempar `StackOverflowError` dan log dipenuhi ratusan query SQL berulang saat men-serialize JSON atau memasukkan entity ke `HashSet`!
- **Root Cause:** Developer menaruh `@Data` (Lombok) di class `@Entity Order` dan `@Entity OrderItem` yang saling berelasi (`@OneToMany` ↔ `@ManyToOne`).
  1. `Order.toString()` memanggil `items.toString()` → memanggil `OrderItem.toString()` → memanggil `Order.toString()` → **infinite recursion `StackOverflowError`!**
  2. `equals()`/`hashCode()` menyertakan field mutable/auto-generated `id` → sebelum `save()`, `id == null`; setelah `save()`, `id == 42` → **`hashCode` berubah setelah masuk `HashSet` → objek hilang!**
- **Fix:** **Jangan pernah pakai `@Data` di `@Entity` JPA!** Tulis `equals`/`hashCode` berbasis *business key immutable* (mis. `UUID code`) atau pola Hibernate proxy-safe (`if (this == o) ...`), dan jangan pernah menyertakan koleksi lazy di `toString()`!

### 💀 War Story #2 — Silent Data Corruption Karena `catch (Exception e) {}`
- **Gejala:** Transaksi berhasil, webhook payment ter-update, tapi email & stok tidak sinkron selama seminggu tanpa 1 pun alert di Grafana!
- **Root Cause:** Ada `catch (Exception e) { log.warn("skip"); }` yang menelan error validasi & DB constraint di dalam blok `@Transactional`.
- **Aturan Besi:** Tidak boleh ada *empty catch*. Kalau benar-benar *best-effort* (mis. kirim notif opsional), minimal log dengan konteks + increment metric counter!

### Jebakan OOP Klasik Lainnya
1. **Memanggil method overridable dari constructor:** Field subclass belum terinisialisasi saat constructor superclass berjalan → nilai `null`/`0` misterius!
2. **Field Hiding vs Method Overriding:** Hanya instance method yang polymorphic saat runtime; **field** dan **`static` method** ikut tipe referensi compile-time!
3. **`return` di dalam `finally`:** Menimpa return value dan **menghapus exception asli** dari `try`/`catch`!
4. **Composition > Inheritance:** Jangan `class VipOrderService extends BaseOrderService extends AbstractService`. Suntik helper lewat constructor (`private final DiscountPolicy`).

---

## 🧩 Tantangan Puzzle Bertingkat

### A. Puzzle Teori
#### 🟢 Puzzle 2.1 — Bug `equals()` Tanpa `hashCode()`
`Set<Product> cart = new HashSet<>(); cart.add(new Product("SKU-1")); cart.contains(new Product("SKU-1"));` (hanya `equals` yang di-override). Output?
<details><summary>✅ Kunci & Pembahasan</summary><code>false</code>! <code>HashSet</code> mengecek bucket <code>hashCode()</code> dulu sebelum <code>equals()</code>.</details>

#### 🟡 Puzzle 2.2 — Field vs Method Polymorphism
`Parent p = new Child();` — mana yang memanggil versi `Child`: `p.field`, `p.instanceMethod()`, atau `p.staticMethod()`?
<details><summary>✅ Kunci & Pembahasan</summary>Hanya <strong><code>p.instanceMethod()</code></strong>! Field dan static method ditentukan tipe referensi (<code>Parent</code>).</details>

#### 🔴 Puzzle 2.3 — Spring `@Transactional` + Checked Exception
Sebuah method `@Transactional` menyimpan `Order` lalu melempar `new IOException("upload gagal")`. Apakah baris `Order` di database di-rollback?
<details><summary>✅ Kunci & Pembahasan</summary><strong>TIDAK!</strong> Default Spring hanya rollback untuk <code>RuntimeException</code> dan <code>Error</code>. Gunakan unchecked exception atau <code>@Transactional(rollbackFor = Exception.class)</code>.</details>

---

### B. Puzzle Coding (TDD di [OopPuzzle.java](../src/main/java/org/lamz/puzzles/m02_oop/OopPuzzle.java))
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m02_oop.OopPuzzleTest"`

| Tingkat | Bagian | Hint |
| :---: | :--- | :--- |
| 🟢 | `BankAccount` (`deposit`, `withdraw`) | <details><summary>💡 Hint</summary>Validasi di constructor & setiap method memakai <code>compareTo(BigDecimal.ZERO)</code>; lempar <code>InsufficientBalanceException</code> jika saldo kurang.</details> |
| 🟡 | `percentageDiscount` & `flatDiscount` | <details><summary>💡 Hint</summary>Return lambda <code>price -&gt; ...</code>. Persen: <code>price.subtract(price.multiply(rate)).setScale(2, RoundingMode.HALF_UP)</code>. Flat: <code>price.subtract(flatAmount).max(BigDecimal.ZERO)</code>.</details> |
| 🟡 | `SkuKey.equals` & `hashCode` | <details><summary>💡 Hint</summary>Gunakan <code>o instanceof SkuKey other</code> + <code>Objects.equals</code> + <code>Objects.hash</code>.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa membuat class ter-encapsulasi (`private` field + guard constructor) & custom `RuntimeException`.
- **🥈 Silver:** Semua test di `OopPuzzleTest` **hijau** & selalu menjaga pasangan `equals`/`hashCode`.
- **🥇 Gold:** Bisa menjelaskan kenapa `@Data` Lombok berbahaya di `@Entity` JPA, kenapa `cause` exception wajib disimpan, dan aturan rollback `@Transactional` untuk checked vs unchecked exception.

Lanjut ke **[03-java-standard-classes.md](03-java-standard-classes.md)** →
