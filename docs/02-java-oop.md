# 02 — Java OOP (Workshop Lengkap: Membangun dari Nol sampai Paham Mekanismenya)

> **Catatan Cara Baca Modul Ini:** Kita tidak akan loncat ke definisi abstrak atau hafalan teori. Anggap kita sedang duduk berdua di depan IntelliJ — kita bangun konsep OOP **satu bata demi satu bata**, mulai dari *"cara bikin file & class pertama"*, *"apa yang terjadi di memori waktu `new` dipanggil"*, sampai *"kenapa kode OOP senior di Spring Boot bentuknya seperti itu"*.
>
> **Puzzle Coding:** [OopPuzzle.java](../src/main/java/org/lamz/puzzles/m02_oop/OopPuzzle.java) · **Test:** [OopPuzzleTest.java](../src/test/java/org/lamz/puzzles/m02_oop/OopPuzzleTest.java)

---

## Daftar Isi Alur Belajar
1. [Kenapa OOP Ada? (Masalah Tanpa OOP)](#1-kenapa-oop-ada-masalah-tanpa-oop)
2. [Cara Membuat Class, Field, Method & Object (`new`)](#2-cara-membuat-class-field-method--object-new)
3. [Constructor & Keyword `this` (Cara Lahirnya Sebuah Object)](#3-constructor--keyword-this-cara-lahirnya-sebuah-object)
4. [Encapsulation (Mengunci Data dengan `private` & Guard Logic)](#4-encapsulation-mengunci-data-dengan-private--guard-logic)
5. [Package, Access Modifier & `static` vs Non-`static`](#5-package-access-modifier--static-vs-non-static)
6. [Inheritance (`extends`), `super`, & Method Overriding (`@Override`)](#6-inheritance-extends-super--method-overriding-override)
7. [Polymorphism (Bagaimana 1 Tipe Berubah Perilaku saat Runtime)](#7-polymorphism-bagaimana-1-tipe-berubah-perilaku-saat-runtime)
8. [`abstract class` vs `interface` (Cara Membuat & Memilihnya)](#8-abstract-class-vs-interface-cara-membuat--memilihnya)
9. [Mini-Bekal `BigDecimal` (Dipakai di Puzzle Modul Ini)](#9-mini-bekal-bigdecimal-dipakai-di-puzzle-modul-ini)
10. [`equals()`, `hashCode()`, & `toString()` (Mekanisme Laci Hash)](#10-equals-hashcode--tostring-mekanisme-laci-hash)
11. [Exception Handling (`try`, `catch`, `finally`, `throw`, Custom Exception)](#11-exception-handling-try-catch-finally-throw-custom-exception)
12. [Bonus: Nested `static class` & `enum`](#12-bonus-nested-static-class--enum)
13. [Latihan Bertahap → Puzzle `OopPuzzle.java` (Dengan Hint)](#13-latihan-bertahap--puzzle-ooppuzzlejava)
14. [Catatan Senior: Kaitan Spring Boot & War Stories](#14-catatan-senior-kaitan-spring-boot--war-stories)

---

## 1. Kenapa OOP Ada? (Masalah Tanpa OOP)

Bayangkan kamu membuat aplikasi dompet digital hanya dengan variabel lepas:
```java
String nama1 = "Andi";
int saldo1 = 100_000;

String nama2 = "Budi";
int saldo2 = 50_000;
```
Kalau user ada 10.000 orang, kode jadi kacau: `nama1..nama10000`, `saldo1..saldo10000`. Lebih parah lagi, tidak ada yang mencegah kode lain menulis:
```java
saldo1 = -999_999; // saldo tiba-tiba minus tanpa dicek!
```

**OOP (Object-Oriented Programming)** memecahkan ini dengan **membungkus data + aturan yang boleh mengubah data itu ke dalam satu unit** bernama **Class**, lalu mencetak tiap user sebagai **Object**.

- **Class** = cetakan kue / formulir kosong (hanya 1 definisi).
- **Object** = kue hasil cetakan / formulir yang sudah diisi (bisa ribuan, masing-masing punya isi sendiri!).

---

## 2. Cara Membuat Class, Field, Method & Object (`new`)

### Langkah 1: Aturan Nama File
Di Java, kalau sebuah class berstatus `public`, **nama file wajib persis sama dengan nama class** (peka huruf besar/kecil):
- Nama class: `public class Wallet` → Nama file: **`Wallet.java`**
- Baris paling atas file selalu `package ...;` sesuai lokasi foldernya (mis. file di `src/main/java/org/lamz/belajar/Wallet.java` → baris 1: `package org.lamz.belajar;`).

### Langkah 2: Mengisi Cetakan Class (Field + Method)
```java
package org.lamz.belajar;

public class Wallet {
    // 1. FIELD (data yang dimiliki setiap Wallet)
    String ownerName;
    int balance;

    // 2. METHOD (aksi yang bisa dilakukan Wallet)
    void topUp(int amount) {
        balance = balance + amount;
        System.out.println(ownerName + " top up " + amount + ", saldo sekarang: " + balance);
    }
}
```

### Langkah 3: Mencetak Object dengan `new`
```java
public class Main {
    public static void main(String[] args) {
        // Mencetak 2 object terpisah dari 1 class Wallet
        Wallet dompetAndi = new Wallet();
        dompetAndi.ownerName = "Andi";
        dompetAndi.balance = 100_000;

        Wallet dompetBudi = new Wallet();
        dompetBudi.ownerName = "Budi";
        dompetBudi.balance = 50_000;

        dompetAndi.topUp(25_000);
        // Output: Andi top up 25000, saldo sekarang: 125000
        // dompetBudi.balance TETAP 50000 karena objek berbeda di memori!
    }
}
```

### Apa yang Terjadi di Memori Saat `Wallet dompetAndi = new Wallet();`?
1. **`new Wallet()`** menyuruh JVM memesan sebidang ruang di **Heap** untuk menyimpan field `ownerName` (awal `null`) dan `balance` (awal `0`).
2. JVM mengembalikan **alamat memori** ruang tersebut (misalnya `0x1A`).
3. Variabel **`dompetAndi`** di **Stack** menyimpan alamat `0x1A` (bukan objeknya langsung).
4. Ketika kamu menulis `dompetAndi.topUp(25_000)`, Java pergi ke alamat `0x1A`, lalu mengubah `balance` milik objek di `0x1A` saja — objek `dompetBudi` (mis. `0x2B`) sama sekali tidak tersentuh!

```text
   STACK                         HEAP
┌────────────────┐         ┌──────────────────────┐
│ dompetAndi ────┼────────►│ Wallet @0x1A         │
│   (0x1A)       │         │   ownerName = "Andi" │
├────────────────┤         │   balance   = 125000 │
│ dompetBudi ────┼────┐    └──────────────────────┘
│   (0x2B)       │    │    ┌──────────────────────┐
└────────────────┘    └───►│ Wallet @0x2B         │
                           │   ownerName = "Budi" │
                           │   balance   = 50000  │
                           └──────────────────────┘
```

---

## 3. Constructor & Keyword `this` (Cara Lahirnya Sebuah Object)

Lihat kelemahan `Wallet` di atas: seseorang bisa lupa mengisi `ownerName` sehingga nilainya `null`, lalu langsung memanggil `topUp()`. **Constructor** menyelesaikan itu: ia adalah **method khusus yang otomatis dijalankan tepat saat `new` dipanggil**.

### Aturan Membuat Constructor
1. Nama constructor **persis sama** dengan nama class.
2. **Tidak punya return type** (bahkan tidak boleh tulis `void`!).

```java
public class Wallet {
    String ownerName;
    int balance;

    // Constructor: wajib menerima ownerName dan initialBalance saat dibuat!
    public Wallet(String ownerName, int initialBalance) {
        if (ownerName == null || ownerName.isBlank()) {
            throw new IllegalArgumentException("ownerName tidak boleh kosong");
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("saldo awal tidak boleh negatif");
        }
        this.ownerName = ownerName;   // `this.ownerName` = FIELD milik object
        this.balance = initialBalance; // `ownerName` (tanpa this) = PARAMETER constructor
    }
}
```
### Kenapa Kita Butuh `this.`?
Karena nama parameter (`ownerName`) **sama persis** dengan nama field (`ownerName`). Jika kamu menulis `ownerName = ownerName;`, Java mengira kamu mengisi parameter ke dirinya sendiri — field tetap `null`! Dengan **`this.ownerName`**, kita menegaskan *"field `ownerName` milik objek yang sedang dibuat ini"*.

### Constructor Overloading & `this(...)`
Sebuah class boleh punya lebih dari 1 constructor (selama jumlah/tipe parameternya berbeda). Constructor satu bisa memanggil constructor lain dengan `this(...)` di **baris pertama**:
```java
public Wallet(String ownerName) {
    this(ownerName, 0); // panggil constructor utama dengan saldo awal 0
}
```
> **Catatan penting:** Kalau kamu **tidak** menulis constructor apa pun, Java otomatis membuatkan *default constructor* kosong `public Wallet() {}`. Begitu kamu menulis minimal 1 constructor sendiri, default constructor **hilang** — jadi `new Wallet()` tanpa argumen akan error compile!

---

## 4. Encapsulation (Mengunci Data dengan `private` & Guard Logic)

Sekarang `Wallet` kita masih punya 1 lubang besar: kode luar masih bisa menulis `dompetAndi.balance = -500_000;` kapan saja!

**Cara menutup lubangnya (3 langkah):**
1. Tambahkan **`private`** pada semua field (tidak bisa dibaca/diubah langsung dari luar class!).
2. Tambahkan **`final`** pada field yang **tidak boleh berubah** seumur hidup objek (seperti `accountId`).
3. Buka akses **seperlunya saja** lewat method yang menjaga aturan bisnis (*getter* untuk baca, *domain method* seperti `deposit`/`withdraw` untuk ubah — **bukan** asal membuat `setBalance`!).

```java
public class Wallet {
    private final String accountId; // tidak bisa diubah dari luar MAUPUN dalam setelah constructor
    private int balance;            // hanya bisa diubah oleh method di dalam Wallet

    public Wallet(String accountId, int initialBalance) {
        if (accountId == null || accountId.isBlank()) {
            throw new IllegalArgumentException("accountId wajib diisi");
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("saldo awal tidak boleh negatif");
        }
        this.accountId = accountId;
        this.balance = initialBalance;
    }

    // Getter: izin BACA saja
    public String getAccountId() {
        return accountId;
    }

    public int getBalance() {
        return balance;
    }

    // Domain method: izin UBAH dengan penjaga aturan!
    public void deposit(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("amount harus > 0");
        }
        this.balance += amount;
    }

    public void withdraw(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("amount harus > 0");
        }
        if (this.balance < amount) {
            throw new IllegalStateException("saldo tidak cukup");
        }
        this.balance -= amount;
    }
}
```
Sekarang tidak ada satu baris kode pun di seluruh project yang bisa membuat `balance` menjadi negatif! **Itulah inti Encapsulation.**

---

## 5. Package, Access Modifier & `static` vs Non-`static`

### 5.1 Access Modifier (4 Tingkat Izin Akses)
| Modifier | Class sendiri | Package yang sama | Subclass (beda pkg) | Semua package |
| :--- | :---: | :---: | :---: | :---: |
| `private` | ✅ | ❌ | ❌ | ❌ |
| *(tidak ditulis / package-private)* | ✅ | ✅ | ❌ | ❌ |
| `protected` | ✅ | ✅ | ✅ | ❌ |
| `public` | ✅ | ✅ | ✅ | ✅ |

**Prinsip aman:** Mulai dari `private`. Kalau test/helper di folder yang sama butuh akses, hilangkan modifier (*package-private*). Baru beri `public` bila memang dibutuhkan class dari package lain.

### 5.2 `static` vs Non-`static` (Milik Class vs Milik Object)
- **Non-`static` (instance):** Setiap object punya **salinannya sendiri**. Butuh `new Wallet()` dulu untuk memanggil `dompet.getBalance()`.
- **`static`:** Menempel di **class-nya** (cuma ada **1** untuk seluruh program). Dipanggil lewat nama class (`Math.addExact(1, 2)`, `Wallet.CURRENCY`) tanpa perlu `new`.

```java
public class Wallet {
    public static final String CURRENCY = "IDR"; // konstanta bersama (1 untuk semua)
    private static int totalWalletsCreated = 0;  // penghitung global milik class
    private int balance;                         // milik masing-masing object

    public Wallet(int initialBalance) {
        this.balance = initialBalance;
        totalWalletsCreated++;
    }

    public static int getTotalWalletsCreated() {
        // Method static TIDAK boleh mengakses `this.balance` karena tidak ada object tertentu!
        return totalWalletsCreated;
    }
}
```
> **Ingat:** Di server web multithread, jangan pernah menyimpan data milik user (mis. `static int currentUserBalance`) di field `static` — seluruh user yang mengakses website bersamaan akan saling menimpa!

---

## 6. Inheritance (`extends`), `super`, & Method Overriding (`@Override`)

**Kapan dipakai?** Saat ada hubungan nyata **"adalah sebuah"** (*is-a*). Contoh: `Manager` **adalah sebuah** `Employee`.

```java
// Class Induk (Superclass / Parent)
public class Employee {
    protected final String name;
    protected int baseSalary;

    public Employee(String name, int baseSalary) {
        this.name = name;
        this.baseSalary = baseSalary;
    }

    public int calculateSalary() {
        return baseSalary;
    }
}

// Class Anak (Subclass / Child) mewarisi field & method Employee
public class Manager extends Employee {
    private final int bonus;

    public Manager(String name, int baseSalary, int bonus) {
        super(name, baseSalary); // WAJIB baris pertama! Memanggil constructor Employee
        this.bonus = bonus;
    }

    // Method Overriding: menimpa perilaku method milik induk!
    @Override
    public int calculateSalary() {
        // Memanggil versi induk dengan super.calculateSalary(), lalu ditambah bonus!
        return super.calculateSalary() + bonus;
    }
}
```
**Aturan penting Inheritance:**
1. Di Java, 1 class hanya boleh `extends` **1** class induk (*single inheritance*).
2. Selalu tulis anotasi **`@Override`**! Kalau kamu salah ketik nama method (`calcualteSalary`), compiler langsung memberi error alih-alih diam-diam membuat method baru.
3. Saat `new Manager(...)` dijalankan, constructor **`Employee` berjalan dulu** (`super(...)`), baru sisa constructor `Manager`.
4. **`final` pada class** (`public final class String`) berarti class itu tidak boleh di-extend. **`final` pada method** berarti tidak boleh di-override.

---

## 7. Polymorphism (Bagaimana 1 Tipe Berubah Perilaku saat Runtime)

Polymorphism artinya *"satu bentuk, banyak perilaku"*. Dengan `Employee` dan `Manager` di atas, lihat kode ini:
```java
Employee e1 = new Employee("Andi", 5_000_000);
Employee e2 = new Manager("Budi", 8_000_000, 3_000_000); // Valid! Karena Manager ADALAH Employee!

List<Employee> staff = List.of(e1, e2);
for (Employee e : staff) {
    System.out.println(e.name + " -> " + e.calculateSalary());
}
```
**Output:**
```text
Andi -> 5000000
Budi -> 11000000   <-- Walaupun tipe variabelnya `Employee`, Java memanggil versi `Manager`!
```
**Mekanismenya (*Dynamic Dispatch*):**
- Saat **compile-time**, Java mengecek tipe variabel (`Employee`) → *"Apakah `Employee` punya method `calculateSalary()`? Ya, boleh compile!"*
- Saat **runtime**, Java melihat **objek asli di Heap** (`e2` menunjuk ke `Manager`) → menjalankan `Manager.calculateSalary()`!

### Pengecekan Tipe Asli & Casting Aman (`instanceof`)
```java
if (e instanceof Manager m) { // Java 16+ pattern matching: otomatis cek & cast!
    System.out.println("Ini manager: " + m.name);
}
```

> **Catat jebakan klasik:** Dynamic dispatch **hanya berlaku untuk instance method**, **BUKAN** untuk field atau `static` method! (Field & `static` selalu mengikuti tipe variabel saat compile-time).

---

## 8. `abstract class` vs `interface` (Cara Membuat & Memilihnya)

### 8.1 `abstract class` — Cetakan Setengah Jadi
Digunakan saat beberapa class anak **berbagi field/state dan logika dasar**, tetapi ada sebagian method yang **wajib diisi sendiri** oleh tiap anak.
- Tidak bisa di-`new` langsung (`new Shape()` → error compile!).

```java
public abstract class Shape {
    private final String color;

    protected Shape(String color) {
        this.color = color;
    }

    public String getColor() {
        return color;
    }

    // Method abstrak: TIDAK punya body `{}` — wajib di-override oleh subclass konkret!
    public abstract double area();
}

public class Rectangle extends Shape {
    private final double width;
    private final double height;

    public Rectangle(String color, double width, double height) {
        super(color);
        this.width = width;
        this.height = height;
    }

    @Override
    public double area() {
        return width * height;
    }
}
```

### 8.2 `interface` — Kontrak Murni (Yang Paling Sering Dipakai di Backend!)
`interface` hanya mendefinisikan **apa yang bisa dilakukan** (daftar tanda tangan method), **tanpa** menyimpan state/field instance.
- 1 class boleh `implements` **banyak** interface sekaligus (`class OrderService implements Serializable, Auditable`).
- Method di interface otomatis `public abstract` (jadi tidak perlu ditulis ulang).

**Contoh persis seperti `DiscountPolicy` di puzzle Modul 02!**

#### Langkah 1: Buat Interface (Kontrak)
```java
public interface DiscountPolicy {
    BigDecimal applyDiscount(BigDecimal price);
}
```

#### Langkah 2: Buat 2 Class Implementasi (`implements`)
```java
// Implementasi 1: Diskon persentase
public class PercentageDiscount implements DiscountPolicy {
    private final BigDecimal rate;

    public PercentageDiscount(BigDecimal rate) {
        this.rate = rate;
    }

    @Override
    public BigDecimal applyDiscount(BigDecimal price) {
        BigDecimal potongan = price.multiply(rate);
        return price.subtract(potongan).setScale(2, RoundingMode.HALF_UP);
    }
}

// Implementasi 2: Diskon nominal tetap
public class FlatDiscount implements DiscountPolicy {
    private final BigDecimal flatAmount;

    public FlatDiscount(BigDecimal flatAmount) {
        this.flatAmount = flatAmount;
    }

    @Override
    public BigDecimal applyDiscount(BigDecimal price) {
        return price.subtract(flatAmount).max(BigDecimal.ZERO);
    }
}
```

#### Langkah 3: Pakai Polymorphism Lewat Tipe Interface!
```java
DiscountPolicy promo = new PercentageDiscount(new BigDecimal("0.10"));
BigDecimal finalPrice = promo.applyDiscount(new BigDecimal("100000")); // 90000.00
```
*(**Preview Modul 06:** Karena `DiscountPolicy` hanya punya 1 method abstrak, di Java 8+ kamu juga bisa menyingkat pembuatan objeknya memakai **anonymous class** `new DiscountPolicy() { ... }` atau **lambda** `price -> ...` — tapi untuk pemula, membuat class `implements DiscountPolicy` biasa seperti di atas jauh lebih jelas!)*

### Perbandingan Singkat
| Pertanyaan | `abstract class` | `interface` |
| :--- | :---: | :---: |
| Bisa menyimpan field mutable? | ✅ | ❌ (hanya `public static final` konstanta) |
| Punya constructor? | ✅ | ❌ |
| Boleh mewarisi lebih dari 1? | ❌ (cuma 1 `extends`) | ✅ (banyak `implements`) |
| Dipakai untuk di Spring Boot? | Base class bersama sesekali | **Hampir selalu!** (`Service`, `Repository`, `Strategy`) |

---

## 9. Mini-Bekal `BigDecimal` (Dipakai di Puzzle Modul Ini)

Karena `OopPuzzle.java` memakai `BigDecimal` untuk uang (dibahas lebih dalam di Modul 03), ini **5 operasi dasar** yang langsung bisa kamu pakai:

```java
BigDecimal a = new BigDecimal("100000"); // selalu pakai String!
BigDecimal b = new BigDecimal("25000");

// 1. Tambah / Kurang / Kali (hasilnya objek BARU — wajib di-assign!)
BigDecimal tambah = a.add(b);              // 125000
BigDecimal kurang = a.subtract(b);         // 75000
BigDecimal kali   = a.multiply(new BigDecimal("0.10")); // 10000.00

// 2. Perbandingan (JANGAN pakai <, >, == pada BigDecimal!)
a.compareTo(b) > 0;                        // true  (a lebih besar dari b)
a.compareTo(BigDecimal.ZERO) < 0;          // false (cek negatif)
a.compareTo(BigDecimal.ZERO) <= 0;         // false (cek nol atau negatif)
a.compareTo(new BigDecimal("100000.00")) == 0; // true (sama secara nilai!)

// 3. Pembulatan 2 angka desimal (HALF_UP)
BigDecimal rapi = kali.setScale(2, RoundingMode.HALF_UP);

// 4. Batas minimum 0 (supaya tidak negatif)
BigDecimal minNol = new BigDecimal("-5000").max(BigDecimal.ZERO); // 0
```

---

## 10. `equals()`, `hashCode()`, & `toString()` (Mekanisme Laci Hash)

Setiap class di Java secara otomatis mewarisi **`java.lang.Object`**, yang memberi 3 method bawaan:
1. **`toString()`** → defaultnya cetak alamat jelek `SkuKey@7a81197d`. Override agar mudah dibaca di log!
2. **`equals(Object o)`** → defaultnya sama dengan `==` (cek alamat memori, **bukan isi data!**).
3. **`hashCode()`** → defaultnya angka integer unik per instance dari JVM.

### Kenapa Kalau Override `equals()`, Kita WAJIB Override `hashCode()`?
Bayangkan `HashSet` / `HashMap` seperti **lemari dengan 10 laci bernomor 0..9**.
- Saat kamu memanggil **`set.add(new SkuKey("SKU-1"))`**:
  1. `HashSet` memanggil `key.hashCode()` untuk menghitung **nomor laci** (misal dapat laci #3).
  2. Ia menaruh objek itu ke laci #3.
- Saat kamu memanggil **`set.contains(new SkuKey("SKU-1"))`**:
  1. `HashSet` memanggil `key.hashCode()` dari objek pencarian untuk tahu **harus membuka laci nomor berapa**!
  2. Kalau kamu **lupa override `hashCode()`**, objek baru itu mungkin menghasilkan nomor laci #7 (berbeda dari #3!).
  3. `HashSet` membuka laci #7 → **KOSONG!** → ia langsung menyerah dan mengembalikan **`false`**, **tanpa pernah memanggil `equals()`!**

### Resep Standar Menulis `equals()` & `hashCode()` (Bisa Dihafal & Dipakai Selamanya!)
```java
@Override
public boolean equals(Object o) {
    if (this == o) return true;                 // 1. Jika objek yang persis sama -> pasti true
    if (!(o instanceof SkuKey other)) return false; // 2. Jika null atau beda class -> false
    return Objects.equals(this.code, other.code);   // 3. Bandingkan field identitasnya!
}

@Override
public int hashCode() {
    return Objects.hash(this.code); // WAJIB pakai field yang SAMA dengan equals()!
}

@Override
public String toString() {
    return "SkuKey{code='" + code + "'}";
}
```
> **Di IntelliJ:** Tekan `Alt + Insert` → pilih **`equals() and hashCode()`** → IntelliJ bisa men-generate-nya otomatis! Tapi kamu wajib mengerti mekanisme laci hash di atas.

---

## 11. Exception Handling (`try`, `catch`, `finally`, `throw`, Custom Exception)

### 11.1 Bagaimana Alur Loncatan Exception?
```java
try {
    System.out.println("1. mulai");
    account.withdraw(new BigDecimal("999999")); // melempar exception!
    System.out.println("2. baris ini DILOMPATI karena baris atas error!");
} catch (InsufficientBalanceException e) {
    System.out.println("3. tertangkap! pesan: " + e.getMessage());
} finally {
    System.out.println("4. SELALU dijalankan (baik sukses maupun error!)");
}
```
Output:
```text
1. mulai
3. tertangkap! pesan: Saldo tidak cukup
4. SELALU dijalankan (baik sukses maupun error!)
```

### 11.2 Bedanya `throw` vs `throws`
- **`throw`** (di dalam body method) → **tindakan** melempar objek exception: `throw new IllegalArgumentException("kosong");`.
- **`throws`** (di tanda tangan method) → **deklarasi** bahwa method ini *mungkin* melempar checked exception (mis. `void read() throws IOException`).

### 11.3 Checked vs Unchecked Exception
- **Checked (`extends Exception`, mis. `IOException`, `SQLException`):** Compiler **memaksa** pemanggil membungkus dengan `try/catch` atau menambahkan `throws`.
- **Unchecked (`extends RuntimeException`, mis. `IllegalArgumentException`, `NullPointerException`, custom business exception):** Tidak dipaksa `try/catch` di tiap lapisan — bisa melompat rapi ke penangkap global (`@RestControllerAdvice` di Spring Boot).

### 11.4 Cara Membuat Custom Exception
```java
public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(String message) {
        super(message); // kirim pesan ke constructor RuntimeException agar getMessage() berfungsi!
    }

    // Optional constructor kedua jika membungkus error lain (simpan cause asli!)
    public InsufficientBalanceException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

---

## 12. Bonus: Nested `static class` & `enum`

### 12.1 Kenapa di `OopPuzzle.java` Tertulis `public static class BankAccount`?
Di Java, kita bisa menaruh satu class di dalam class lain (biasanya untuk mengelompokkan helper/DTO dalam 1 file puzzle). Menambahkan **`static`** artinya `BankAccount` **tidak butuh** objek `OopPuzzle` untuk dibuat — kamu bisa langsung menulis `new OopPuzzle.BankAccount(...)`.

### 12.2 `enum` — Daftar Pilihan Tetap (Jauh Lebih Aman dari String!)
Daripada memakai `String status = "PA1D";` (rawan salah ketik!), gunakan `enum`:
```java
public enum OrderStatus {
    PENDING("Menunggu Pembayaran"),
    PAID("Sudah Dibayar"),
    CANCELLED("Dibatalkan");

    private final String label;

    OrderStatus(String label) { // constructor enum selalu private
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

OrderStatus s = OrderStatus.PAID;
System.out.println(s.getLabel()); // Sudah Dibayar
```

---

## 13. Latihan Bertahap → Puzzle `OopPuzzle.java`

### Warm-Up (Ketik 5 Menit di Scratch / `main` — Opsional Tapi Sangat Disarankan!)
1. Buat class `Book` dengan `private final String title`, `private int stock`, constructor dengan validasi, `borrowBook()` (kurangi stock, error jika 0).
2. Buat `class Ebook extends Book` yang meng-override `borrowBook()` agar stock tidak berkurang.
3. Buat 2 objek lalu masukkan ke `List<Book>` dan panggil `borrowBook()` lewat loop.

### Puzzle Coding Utama: [OopPuzzle.java](../src/main/java/org/lamz/puzzles/m02_oop/OopPuzzle.java)
Jalankan test:
```powershell
.\gradlew.bat test --tests "org.lamz.puzzles.m02_oop.OopPuzzleTest"
```

| Tingkat | Bagian | Apa yang Dilatih | Hint |
| :---: | :--- | :--- | :--- |
| 🟢 | `BankAccount` constructor | `this.`, guard clause, `BigDecimal.compareTo` | <details><summary>💡 Hint</summary>Cek <code>accountId == null || accountId.isBlank()</code> dan <code>initialBalance == null || initialBalance.compareTo(BigDecimal.ZERO) &lt; 0</code> → lempar <code>IllegalArgumentException</code> dengan pesan jelas; lalu assign <code>this.accountId = accountId; this.balance = initialBalance;</code>.</details> |
| 🟢 | `BankAccount.deposit` | Validasi input & mutasi aman | <details><summary>💡 Hint</summary>Jika <code>amount == null || amount.compareTo(BigDecimal.ZERO) &lt;= 0</code> lempar <code>IllegalArgumentException</code>. Lalu <code>this.balance = this.balance.add(amount);</code>.</details> |
| 🟢 | `BankAccount.withdraw` | Custom exception `InsufficientBalanceException` | <details><summary>💡 Hint</summary>Validasi <code>amount</code> sama seperti <code>deposit</code>. Lalu jika <code>this.balance.compareTo(amount) &lt; 0</code> lempar <code>new InsufficientBalanceException("Saldo tidak cukup: " + balance)</code>. Selain itu <code>this.balance = this.balance.subtract(amount);</code>.</details> |
| 🟡 | `percentageDiscount(BigDecimal rate)` | Return object yang meng-implement `DiscountPolicy` | <details><summary>💡 Hint</summary>Bisa buat class biasa <code>class Pct implements DiscountPolicy</code> atau anonymous class <code>return new DiscountPolicy() { @Override public BigDecimal applyDiscount(BigDecimal price) { ... } };</code>. Rumus: <code>price.subtract(price.multiply(rate)).setScale(2, RoundingMode.HALF_UP)</code>.</details> |
| 🟡 | `flatDiscount(BigDecimal flatAmount)` | Return object yang meng-implement `DiscountPolicy` | <details><summary>💡 Hint</summary>Sama seperti di atas; rumusnya <code>price.subtract(flatAmount).max(BigDecimal.ZERO)</code>.</details> |
| 🟡 | `SkuKey.equals` & `hashCode` | Mekanisme laci hash (`Objects.equals`/`Objects.hash`) | <details><summary>💡 Hint</summary>Salin resep standar dari Bagian 10! (<code>code</code> sudah dinormalisasi di constructor <code>SkuKey</code>).</details> |

---

## 14. Catatan Senior: Kaitan Spring Boot & War Stories

Setelah kamu benar-benar nyaman dengan Bagian 1–13 di atas, ini alasan kenapa kerja kerasmu langsung terbayar di kantor:

1. **Pola Controller → Service → Repository** adalah murni **Composition + Interface + Polymorphism** (Bagian 4 & 8).
2. **`@Transactional` hanya rollback `RuntimeException` & `Error` secara default** — checked exception (seperti `IOException`) **tidak** memicu rollback kecuali diatur `rollbackFor = Exception.class`! (Bagian 11).
3. **War Story Lombok `@Data` pada `@Entity` JPA:** Menaruh `@Data` di class entity yang punya relasi `@OneToMany` ↔ `@ManyToOne` membuat `toString()` loop tak terbatas (`StackOverflowError`) dan `equals()`/`hashCode()` memakai `id` auto-increment yang berubah setelah `save()` (objek hilang dari `HashSet`, persis masalah laci hash di Bagian 10!).
4. **Jangan menelan exception** (`catch (Exception e) {}`) atau membuang *cause* asli (`throw new AppException("gagal")` tanpa `, e`).
5. **Composition > Inheritance:** Hindari membuat rantai `A extends B extends C extends D`. Di backend modern, biasanya cukup `extends` untuk custom exception dan `implements` untuk kontrak service/strategy.

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa membuat class dengan constructor, field `private`, getter, dan domain method dari nol tanpa melihat contoh.
- **🥈 Silver:** Semua test di `OopPuzzleTest` **hijau**, bisa membuat `implements DiscountPolicy` tanpa lambda, dan paham mekanisme laci hash `equals`/`hashCode`.
- **🥇 Gold:** Bisa menjelaskan dynamic dispatch (termasuk kenapa field/static tidak polymorphic), `try/catch/finally`, checked vs unchecked vs `@Transactional`, dan bahaya `@Data` Lombok di `@Entity` JPA.

Lanjut ke **[03-java-standard-classes.md](03-java-standard-classes.md)** →
