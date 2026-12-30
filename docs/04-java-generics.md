# 04 — Java Generics

> **Puzzle Coding**: [GenericsPuzzle.java](../src/main/java/org/lamz/puzzles/m04_generics/GenericsPuzzle.java) · **Test**: [GenericsPuzzleTest.java](../src/test/java/org/lamz/puzzles/m04_generics/GenericsPuzzleTest.java)

## 1. Tujuan & Relevansi Spring Boot
Lihat tanda tangan API yang paling sering dipakai di Spring Boot:
- `public interface JpaRepository<T, ID> extends ListCrudRepository<T, ID>`
- `ResponseEntity<ApiResponse<Page<OrderDto>>>`
- `public <T> List<T> copy(List<? extends T> src, List<? super T> dest)`

Kalau kamu belum paham Generics dan **PECS**, kamu akan terus bingung dengan error compiler *incompatible types* saat membuat helper/library/base class di project backend!

---

## 2. Konsep Inti

### A. Generic Class & Generic Method
```java
public record ApiResponse<T>(boolean success, String message, T data) {
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, "OK", data);
    }
}
```
Konvensi nama type parameter: `T` (Type), `E` (Element), `K` (Key), `V` (Value), `R` (Return), `ID` (Identifier).

### B. Invariant (Default di Java!)
Walaupun `String` adalah turunan dari `Object`:
- **`List<String>` BUKAN turunan dari `List<Object>`!** (Generic di Java bersifat **Invariant** demi keamanan tipe agar tidak ada `Integer` diselipkan ke `List<String>`).
- Berbeda dengan array (`String[]` *adalah* turunan `Object[]` → *covariant*, tapi bisa melempar `ArrayStoreException` saat runtime!).

### C. Wildcard & Hukum PECS (Producer Extends, Consumer Super)
```mermaid
flowchart LR
    P["Producer (hanya DIBACA)<br/>List&lt;? extends Number&gt;"] --> R["Baca sebagai Number<br/>❌ Tidak bisa add(...) kecuali null"]
    C["Consumer (hanya DITULIS)<br/>List&lt;? super Integer&gt;"] --> W["✅ Bisa add(Integer)<br/>Baca keluarnya cuma Object"]
```

- **Covariant (`? extends T`)**: Upper bounded wildcard. Aman untuk **mengambil/membaca** data sebagai `T`. Tidak bisa menambahkan elemen (kecuali `null`) karena compiler tidak tahu subtipe persisnya.
- **Contravariant (`? super T`)**: Lower bounded wildcard. Aman untuk **memasukkan/menulis** data bertipe `T`. Saat dibaca, hasilnya hanya dijamin `Object`.
- **Unbounded (`?`)**: `List<?>` ketika kamu tidak peduli tipenya sama sekali (misal cuma cek `list.size()`).

### D. Bounded Type Parameter & Multiple Bounds
```java
// Hanya boleh class yang extends Entity DAN implements Serializable
public <T extends BaseEntity & Serializable> void saveAudit(T entity) { ... }
```
(Jika ada class, wajib ditulis **paling depan** sebelum interface).

### E. Type Erasure (Fakta Penting Runtime!)
Generics hanya ada saat **compile-time**! Saat menjadi bytecode, `List<String>` dan `List<Integer>` sama-sama berubah menjadi `List` (raw type). Konsekuensinya:
1. Tidak bisa menulis `new T()` atau `new T[10]`.
2. Tidak bisa mengecek `if (obj instanceof List<String>)`.
3. Itulah kenapa di **Jackson / RestClient / Spring** kita butuh **`Class<T>`** atau **`ParameterizedTypeReference<List<UserDto>>`** saat deserialisasi JSON generic!

---

## 3. Jebakan Umum (Production Gotchas)

1. **Raw Type (`List list = new ArrayList()`)**: Mematikan pemeriksaan tipe compiler sehingga bug baru meledak sebagai `ClassCastException` di production!
2. **Mencoba overload method hanya beda generic**: `void process(List<String> a)` dan `void process(List<Integer> a)` akan **gagal compile** karena setelah *type erasure* keduanya punya signature sama: `process(List)`.
3. **Salah pakai `List<Number>` sebagai parameter util**: Tidak bisa menerima `List<Integer>` atau `List<BigDecimal>`. Gunakan `List<? extends Number>`!

---

## 4. Puzzle Pemahaman

### Puzzle 4.1 — Mana yang Gagal Compile?
```java
List<Integer> ints = List.of(1, 2, 3);
List<? extends Number> nums = ints;
Number n = nums.get(0); // (A)
nums.add(4);            // (B)
nums.add(null);         // (C)
```
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Baris **(B)** gagal compile!

`nums` bertipe `? extends Number` (bisa saja aslinya `List<Double>` atau `List<BigDecimal>`), sehingga compiler melarang menambahkan `Integer` agar tidak merusak tipe asli. Baris (A) dan (C) valid (`null` cocok dengan tipe referensi apa pun).
</details>

### Puzzle 4.2 — Kenapa Spring Butuh `ParameterizedTypeReference`?
```java
List<String> a = new ArrayList<>();
List<Integer> b = new ArrayList<>();
System.out.println(a.getClass() == b.getClass());
```
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Output: `true`!

Karena **Type Erasure**, di runtime keduanya sama-sama `java.util.ArrayList`. Informasi `<String>`/`<Integer>` sudah hilang, sehingga library JSON/HTTP seperti Jackson & Spring `RestClient` memerlukan trik subclass anonim (`new ParameterizedTypeReference<List<OrderDto>>() {}`) untuk menyimpan metadata tipe generic di bytecode.
</details>

### Puzzle 4.3 — Tantangan Coding (TDD)
Buka [GenericsPuzzle.java](../src/main/java/org/lamz/puzzles/m04_generics/GenericsPuzzle.java) — kamu akan membangun `ResultBox<T>`, util `sumNumbers` (covariant), `copyAll` (PECS lengkap!), dan `findMax` (bounded type `Comparable`).
```powershell
.\gradlew.bat test --tests "org.lamz.puzzles.m04_generics.GenericsPuzzleTest"
```

---

## 5. Checklist Sebelum Lanjut
- [ ] Saya paham kenapa `List<String>` bukan subtype dari `List<Object>`.
- [ ] Saya hafal & paham aturan **PECS** (`? extends` untuk membaca, `? super` untuk menulis).
- [ ] Saya bisa menjelaskan *Type Erasure* dan hubungannya dengan `ParameterizedTypeReference` di Spring.
- [ ] Semua test di `GenericsPuzzleTest` lulus 100%.

Lanjut ke **[05-java-collection.md](05-java-collection.md)** →
