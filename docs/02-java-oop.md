# 02 — Java OOP (Object-Oriented Programming)

> **Puzzle Coding**: [OopPuzzle.java](../src/main/java/org/lamz/puzzles/m02_oop/OopPuzzle.java) · **Test**: [OopPuzzleTest.java](../src/test/java/org/lamz/puzzles/m02_oop/OopPuzzleTest.java)

## 1. Tujuan & Relevansi Spring Boot
Spring Boot berdiri di atas OOP yang bersih:
- `@RestController` memanggil interface `PaymentService` (bukan implementasi langsung) → **Abstraction & Polymorphism**.
- `PaymentService` punya banyak implementasi (`QrisPayment`, `VirtualAccountPayment`) → **Open/Closed Principle**.
- `User` entity menjaga invariants datanya lewat encapsulation → mencegah state korup.
- Custom business exception (`InsufficientBalanceException`) → ditangkap oleh `@RestControllerAdvice`.

---

## 2. Konsep Inti

### A. 4 Pilar OOP
1. **Encapsulation**: Field `private`, akses terkontrol lewat method yang menjaga aturan bisnis (bukan asal getter/setter untuk semua field!).
2. **Inheritance**: `extends` untuk relasi *is-a* (`AdminUser extends User`). Hindari hierarchy dalam; lebih sering pakai **Composition** (*has-a*).
3. **Polymorphism**: Satu tipe referensi (superclass/interface) dapat menunjuk ke berbagai implementasi objek saat runtime (*dynamic dispatch*).
4. **Abstraction**: Menyembunyikan detail implementasi lewat `abstract class` dan `interface`.

### B. `abstract class` vs `interface`
| Kriteria | `abstract class` | `interface` |
| :--- | :--- | :--- |
| Multiple inheritance | Hanya boleh `extends` 1 class | Bisa `implements` banyak interface |
| Field | Bisa punya state (mutable field) | Hanya `public static final` (konstanta) |
| Constructor | Punya constructor | Tidak punya |
| Kapan dipakai? | Berbagi *state* & template logic antar turunan dekat | Kontrak perilaku (Service, Repository, Strategy) |

> Di Java 8+, `interface` bisa punya `default`, `static`, dan (Java 9+) `private` method.

### C. Access Modifier
| Modifier | Class sendiri | Package sama | Subclass (beda pkg) | Dunia luar |
| :--- | :---: | :---: | :---: | :---: |
| `private` | ✅ | ❌ | ❌ | ❌ |
| *(default / package-private)* | ✅ | ✅ | ❌ | ❌ |
| `protected` | ✅ | ✅ | ✅ | ❌ |
| `public` | ✅ | ✅ | ✅ | ✅ |

**Tip senior**: Gunakan visibility **sesempit mungkin**! Test di package yang sama tetap bisa mengakses method package-private tanpa membuka ke publik.

### D. `equals()`, `hashCode()`, dan `toString()` (WAJIB!)
Kontrak emas Java:
- Jika `a.equals(b)` adalah `true`, maka `a.hashCode() == b.hashCode()` **WAJIB** `true`.
- Jika lupa override `hashCode()` saat override `equals()`, objekmu akan **hilang** di `HashSet`/`HashMap`!
- Jangan masukkan field mutable atau relasi lazy Hibernate ke `toString()`/`equals()`/`hashCode()` (bisa memicu `StackOverflowError` atau query N+1!).

### E. Exception Hierarchy
```mermaid
flowchart TD
    T["Throwable"] --> E["Exception (Checked)"]
    T --> Err["Error (Fatal: OOM, StackOverflow)"]
    E --> RE["RuntimeException (Unchecked)"]
    E --> CE["IOException, SQLException"]
    RE --> NPE["NullPointerException, IllegalArgumentException, Custom Business Exception"]
```
- **Di Spring Boot modern**: Mayoritas custom business exception meng-extend `RuntimeException` karena **`@Transactional` secara default hanya rollback untuk `RuntimeException` dan `Error`!** (Checked exception tidak memicu rollback kecuali diatur `rollbackFor = ...`).
- **Jangan pernah menelan exception** (`catch (Exception e) {}`). Minimal log atau wrap dengan *cause* asli (`new AppException("msg", e)`).

### F. `static`, `final`, `enum`, Inner Class
- `final` pada class = tidak bisa di-extend. `final` pada method = tidak bisa di-override. `final` pada variable = tidak bisa di-reassign (objek di dalamnya tetap bisa bermutasi jika kelasnya mutable!).
- `static` = milik class, bukan instance. **Awas**: field `static` mutable di server multithread bisa bikin race condition!
- `enum` di Java adalah class penuh (bisa punya field, constructor, dan method abstrak per konstanta).

---

## 3. Jebakan Umum (Production Gotchas)

1. **Field Hiding vs Method Overriding**: Method di-resolve berdasarkan *tipe objek asli* (runtime), tetapi **field** dan **static method** di-resolve berdasarkan *tipe referensi* (compile-time).
2. **Memanggil overridable method di dalam constructor**: Field subclass belum diinisialisasi saat constructor superclass berjalan → nilai `null`/`0` misterius!
3. **Anemic vs Guarded Mutation**: Jika `account.setBalance(-5000)` terbuka bebas, validasi saldo jadi tersebar di mana-mana. Lebih baik buat `account.withdraw(amount)` yang memvalidasi langsung di dalam class.

---

## 4. Puzzle Pemahaman

### Puzzle 2.1 — Field vs Method Polymorphism
```java
class Parent {
    String label = "PARENT";
    String getLabel() { return "PARENT_METHOD"; }
    static String info() { return "PARENT_STATIC"; }
}
class Child extends Parent {
    String label = "CHILD";
    @Override String getLabel() { return "CHILD_METHOD"; }
    static String info() { return "CHILD_STATIC"; }
}

Parent p = new Child();
System.out.println(p.label + " | " + p.getLabel() + " | " + p.info());
```
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Output: `PARENT | CHILD_METHOD | PARENT_STATIC`

Di Java hanya *instance method* yang bersifat polymorphic (dynamic dispatch). Field dan `static method` ditentukan oleh tipe referensi saat compile-time (`Parent`).
</details>

### Puzzle 2.2 — Bug `equals()` Tanpa `hashCode()`
```java
class Product {
    final String sku;
    Product(String sku) { this.sku = sku; }
    @Override
    public boolean equals(Object o) {
        return o instanceof Product p && sku.equals(p.sku);
    }
    // hashCode TIDAK di-override!
}

Set<Product> cart = new HashSet<>();
cart.add(new Product("SKU-1"));
System.out.println(cart.contains(new Product("SKU-1")));
```
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Output: `false`!

`HashSet` mengecek bucket berdasarkan `hashCode()` terlebih dahulu. Karena `hashCode()` masih warisan `Object` (berbasis alamat/identity), dua instance `new Product("SKU-1")` masuk ke bucket berbeda sehingga `contains` mengembalikan `false`.
</details>

### Puzzle 2.3 — Jebakan `finally` dengan `return`
```java
static int mystery() {
    try {
        return 1;
    } finally {
        return 2;
    }
}
```
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Output: `2`.

Jangan pernah menaruh `return` (atau melempar exception baru sembarangan) di dalam blok `finally` karena ia akan menimpa nilai return atau menelan exception asli dari blok `try`/`catch`!
</details>

### Puzzle 2.4 — Tantangan Coding (TDD)
Buka [OopPuzzle.java](../src/main/java/org/lamz/puzzles/m02_oop/OopPuzzle.java) dan implementasikan class domain `BankAccount` (encapsulation + validasi exception), polymorphism `DiscountPolicy`, dan `SkuKey` (`equals`/`hashCode` benar):
```powershell
.\gradlew.bat test --tests "org.lamz.puzzles.m02_oop.OopPuzzleTest"
```

---

## 5. Checklist Sebelum Lanjut
- [ ] Saya paham beda `abstract class` vs `interface` dan kapan pakai Composition.
- [ ] Saya selalu meng-override `hashCode()` setiap kali meng-override `equals()`.
- [ ] Saya paham kenapa `@Transactional` di Spring default-nya hanya rollback `RuntimeException`.
- [ ] Semua test di `OopPuzzleTest` lulus 100%.

Lanjut ke **[03-java-standard-classes.md](03-java-standard-classes.md)** →
