# 02 — Java OOP (Object-Oriented Programming)

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥉 Fondasi Pemula → 🥈 Jembatan Backend
- **Prasyarat:** Modul 01 (Java Dasar — minimal Bronze)
- **Estimasi Waktu:** 4–5 jam
- **Puzzle Coding:** [OopPuzzle.java](../src/main/java/org/lamz/puzzles/m02_oop/OopPuzzle.java) · **Test:** [OopPuzzleTest.java](../src/test/java/org/lamz/puzzles/m02_oop/OopPuzzleTest.java)
- **Target Terukur:** Mampu membungkus aturan bisnis di dalam class (*encapsulation*), memakai `interface` untuk mengganti perilaku (*polymorphism*), membuat custom exception, dan meng-override `equals`/`hashCode` dengan benar.

---

## 🟢 Level 1 — Pemula (Analogi & Sintaks Lengkap)

### 1.1 Class & Object (Analogi Cetakan Kue)
- **Class:** Cetakan / blueprint (`BankAccount`).
- **Object (Instance):** Kue yang dibuat dari cetakan (`new BankAccount("ACC-1", ...)`).
- **Constructor:** Method khusus yang otomatis jalan saat `new ...` dipanggil — tempat kita **memvalidasi data awal** agar objek tidak pernah lahir dalam kondisi rusak!

### 1.2 Encapsulation (Brankas vs Dompet Terbuka)
**Masalah:** Kalau `account.balance` dibuat `public`, siapa pun bisa menulis `account.balance = -500_000;` dari mana saja!

**Solusi:** Jadikan field **`private`**, lalu hanya sediakan method yang menjaga aturan bisnis:
```java
public class BankAccount {
    private final String accountId; // final = tidak bisa diganti setelah dibuat
    private BigDecimal balance;     // private = tidak bisa diubah sembarangan dari luar

    public BankAccount(String accountId, BigDecimal initialBalance) {
        if (accountId == null || accountId.isBlank()) {
            throw new IllegalArgumentException("accountId wajib diisi");
        }
        if (initialBalance == null || initialBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("saldo awal tidak boleh negatif");
        }
        this.accountId = accountId;
        this.balance = initialBalance;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void deposit(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("nominal deposit harus > 0");
        }
        this.balance = this.balance.add(amount);
    }
}
```
*(Perhatikan: `BigDecimal` dipakai untuk uang! `a.compareTo(b)` menghasilkan `< 0` jika lebih kecil, `0` jika sama, `> 0` jika lebih besar. `a.add(b)` dan `a.subtract(b)` mengembalikan **objek baru** — wajib di-assign kembali ke `this.balance = ...`!)*

### 1.3 Access Modifier (Siapa Boleh Lihat?)
| Modifier | Class sendiri | Package sama | Subclass (beda pkg) | Dunia luar |
| :--- | :---: | :---: | :---: | :---: |
| `private` | ✅ | ❌ | ❌ | ❌ |
| *(kosong / package-private)* | ✅ | ✅ | ❌ | ❌ |
| `protected` | ✅ | ✅ | ✅ | ❌ |
| `public` | ✅ | ✅ | ✅ | ✅ |

### 1.4 Interface & Polymorphism (Analogi Colokan Listrik)
**Masalah:** Bagaimana agar class `CheckoutService` tidak perlu tahu apakah diskonnya persenan (`10%`) atau potongan tetap (`Rp50.000`)?

**Solusi:** Buat **kontrak (`interface`)**, lalu implementasi berbeda-beda:
```java
public interface DiscountPolicy {
    BigDecimal applyDiscount(BigDecimal price);
}

// Implementasi dengan lambda (karena DiscountPolicy hanya punya 1 method abstrak!)
DiscountPolicy sepuluhPersen = price -> price.subtract(price.multiply(new BigDecimal("0.10")));
// Atau class biasa:
class FlatDiscount implements DiscountPolicy {
    private final BigDecimal amount;
    FlatDiscount(BigDecimal amount) { this.amount = amount; }

    @Override
    public BigDecimal applyDiscount(BigDecimal price) {
        return price.subtract(amount).max(BigDecimal.ZERO); // tidak boleh negatif!
    }
}
```
Saat dipanggil `policy.applyDiscount(harga)`, Java otomatis menjalankan versi yang sesuai objek aslinya (**Polymorphism / Dynamic Dispatch**).

### 1.5 `abstract class` vs `interface`
- **`interface`:** Kontrak perilaku (Service, Repository, Strategy). Bisa `implements` banyak sekaligus.
- **`abstract class`:** Induk bersama untuk class yang sangat dekat (bisa menyimpan field/state dan constructor). Hanya boleh `extends` 1 class.

### 1.6 Custom Exception (Sinyal Error Bisnis)
```java
// Extend RuntimeException (unchecked — tidak memaksa try/catch di setiap pemanggil)
public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}
```
Melempar error: `throw new InsufficientBalanceException("Saldo tidak cukup");`.

---

## 🟡 Level 2 — Menengah (Kontrak Objek & Spring Boot)

### 2.1 `equals()`, `hashCode()`, dan `toString()`
Secara default, `obj1.equals(obj2)` hanya mengecek alamat memori (sama seperti `==`). Jika dua `SkuKey("SKU-1")` adalah **data yang sama**, kita wajib meng-override `equals()` **sekaligus** `hashCode()`:
```java
@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof SkuKey other)) return false; // Java 16+ pattern matching!
    return Objects.equals(this.code, other.code);
}

@Override
public int hashCode() {
    return Objects.hash(this.code);
}
```
**Hukum Emas:** Jika `a.equals(b)` adalah `true`, maka `a.hashCode() == b.hashCode()` **WAJIB** `true`!

### 2.2 Exception Hierarchy & Relevansi Spring Boot
```mermaid
flowchart TD
    T["Throwable"] --> E["Exception (Checked: IOException, SQLException)"]
    T --> Err["Error (Fatal: OutOfMemoryError, StackOverflowError)"]
    E --> RE["RuntimeException (Unchecked: Custom Business Exception)"]
```
- Di Spring Boot, **`@Transactional` secara default hanya me-rollback untuk `RuntimeException` dan `Error`!** Itulah sebabnya hampir semua custom business exception meng-extend `RuntimeException`.
- `@RestControllerAdvice` menangkap exception dari Service dan mengubahnya jadi JSON HTTP error (`400`, `404`, `422`, dll).

---

## 🔴 Level 3 — Lanjutan & Expert (Jebakan Produksi)

1. **Field Hiding vs Method Overriding:** Hanya *instance method* yang polymorphic saat runtime; **field** dan **`static` method** ditentukan tipe referensi saat compile-time!
2. **Override `equals` tanpa `hashCode`:** Objek "hilang" di `HashSet`/`HashMap` (karena masuk ke *bucket* hash berbeda!).
3. **Menaruh `return` di blok `finally`:** Akan menimpa nilai return asli dan **menelan exception** dari blok `try`!
4. **Composition > Inheritance:** Hindari hierarki `extends` lebih dari 2 level. Lebih baik menyuntik dependency lewat field `private final`.
5. **Hibernate Entity & `toString`/`equals`:** Jangan masukkan relasi `@OneToMany` lazy ke `toString()` atau `equals()` — bisa memicu `LazyInitializationException`, query N+1, atau `StackOverflowError`!

---

## 🧩 Tantangan Puzzle Bertingkat

### A. Puzzle Teori
#### 🟢 Puzzle 2.1 — Bug `equals()` Tanpa `hashCode()`
```java
class Product {
    final String sku;
    Product(String sku) { this.sku = sku; }
    @Override public boolean equals(Object o) { return o instanceof Product p && sku.equals(p.sku); }
    // hashCode TIDAK di-override!
}
Set<Product> cart = new HashSet<>();
cart.add(new Product("SKU-1"));
System.out.println(cart.contains(new Product("SKU-1")));
```
<details><summary>💡 Hint</summary>Struktur data berbasis <em>Hash</em> selalu mengecek method apa dulu sebelum memanggil <code>equals()</code>?</details>
<details><summary>✅ Kunci & Pembahasan</summary>Output: <code>false</code>! Karena <code>hashCode()</code> masih warisan <code>Object</code> (berbeda antar instance), <code>HashSet</code> mencarinya di bucket yang salah.</details>

#### 🟡 Puzzle 2.2 — Field vs Method Polymorphism
```java
class Parent { String label = "P"; String getLabel() { return "PM"; } static String info() { return "PS"; } }
class Child extends Parent { String label = "C"; @Override String getLabel() { return "CM"; } static String info() { return "CS"; } }
Parent p = new Child();
System.out.println(p.label + " | " + p.getLabel() + " | " + p.info());
```
<details><summary>💡 Hint</summary>Hanya <em>instance method</em> yang memakai dynamic dispatch saat runtime.</details>
<details><summary>✅ Kunci & Pembahasan</summary>Output: <code>P | CM | PS</code>. Field dan static method ditentukan tipe referensi (<code>Parent</code>).</details>

#### 🔴 Puzzle 2.3 — Jebakan `finally`
Apa return value dari `try { return 1; } finally { return 2; }`?
<details><summary>✅ Kunci & Pembahasan</summary><code>2</code>. Jangan pernah menulis <code>return</code> di dalam <code>finally</code> karena akan menimpa return/exception asli dari blok <code>try</code>.</details>

---

### B. Puzzle Coding (TDD di [OopPuzzle.java](../src/main/java/org/lamz/puzzles/m02_oop/OopPuzzle.java))

Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m02_oop.OopPuzzleTest"`

| Tingkat | Bagian | Hint |
| :---: | :--- | :--- |
| 🟢 | `BankAccount` constructor, `deposit`, `withdraw` | <details><summary>💡 Hint</summary>Validasi <code>accountId</code> tidak null/blank; gunakan <code>compareTo(BigDecimal.ZERO)</code> untuk cek negatif/nol; lempar <code>InsufficientBalanceException</code> jika <code>balance.compareTo(amount) &lt; 0</code>.</details> |
| 🟡 | `percentageDiscount` & `flatDiscount` | <details><summary>💡 Hint</summary>Kembalikan lambda <code>price -&gt; ...</code>. Untuk diskon persen: <code>price.subtract(price.multiply(rate)).setScale(2, RoundingMode.HALF_UP)</code>. Untuk flat: <code>price.subtract(flatAmount).max(BigDecimal.ZERO)</code>.</details> |
| 🟡 | `SkuKey.equals` & `hashCode` | <details><summary>💡 Hint</summary>Di constructor, <code>code</code> sudah di-<code>strip().toUpperCase()</code>. Gunakan <code>if (!(o instanceof SkuKey other)) return false;</code> lalu <code>Objects.equals(code, other.code)</code> dan <code>Objects.hash(code)</code>.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa membuat class ter-encapsulasi (`private` field + validasi constructor) & melempar custom `RuntimeException`.
- **🥈 Silver:** Semua test di `OopPuzzleTest` **hijau** & paham `interface` polymorphism serta `equals`/`hashCode`.
- **🥇 Gold:** Bisa menjelaskan kenapa Spring `@Transactional` hanya rollback `RuntimeException` secara default dan bahaya `equals`/`toString` di Entity JPA.

Lanjut ke **[03-java-standard-classes.md](03-java-standard-classes.md)** →
