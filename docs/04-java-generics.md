# 04 — Java Generics & Hukum PECS

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥈 Junior → Mid Backend
- **Prasyarat:** Modul 01–03
- **Estimasi Waktu:** 3–4 jam
- **Puzzle Coding:** [GenericsPuzzle.java](../src/main/java/org/lamz/puzzles/m04_generics/GenericsPuzzle.java) · **Test:** [GenericsPuzzleTest.java](../src/test/java/org/lamz/puzzles/m04_generics/GenericsPuzzleTest.java)
- **Target Terukur:** Bisa merancang wrapper response API generik (`ApiResponse<T>`, `PageResponse<T>`), menerapkan **PECS** (`? extends` / `? super`), memahami *Type Erasure*, dan menangani deserialisasi JSON generik di Spring/Jackson.

---

## 🟢 Level 1 — Pemula (Kenapa Ada Generics?)

Tanpa Generics, sebuah `Box` menyimpan `Object`. Kamu bisa tidak sengaja menyelipkan `"halo"` ke kotak angka — tidak ada error compile, tapi aplikasi **crash `ClassCastException` di production**.
```java
public record ApiResponse<T>(boolean success, String message, T data) {
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, "OK", data);
    }
}

ApiResponse<String> res = ApiResponse.ok("BERHASIL");
String payload = res.data(); // aman dijamin compiler, tanpa casting manual!
```
Konvensi huruf: `T` (Type), `E` (Element), `K` (Key), `V` (Value), `R` (Return), `ID` (Identifier).

---

## 🟡 Level 2 — Menengah (Invariant, PECS & Bounded Type)

### 2.1 Invariant: Kenapa `List<Integer>` Bukan `List<Number>`?
Jika diizinkan, seseorang bisa menulis:
```java
List<Integer> ints = new ArrayList<>();
List<Number> nums = ints; // andai ini diizinkan...
nums.add(3.14);           // Double masuk ke List<Integer> -> KORUPSI TIPE!
```
Karena itu Java menjadikan Generics **invariant**. (Berbeda dengan array `Integer[]` yang *covariant* dan bisa meledak `ArrayStoreException` di runtime!)

### 2.2 Hukum PECS (*Producer Extends, Consumer Super*)
| Peran | Sintaks | Baca | Tulis (`add`) | Contoh Backend |
| :--- | :--- | :---: | :---: | :--- |
| **Producer** (kita baca datanya) | `List<? extends Number>` | ✅ `Number` | ❌ (kecuali `null`) | `sumNumbers(List<? extends Number>)` |
| **Consumer** (kita isi datanya) | `List<? super T>` | cuma `Object` | ✅ tipe `T` | `copyAll(src, List<? super T> dest)` |
| **Unbounded** | `List<?>` | cuma `Object` | ❌ | `isEmpty(List<?> list)` |

### 2.3 Bounded Type & Multiple Bounds
```java
public static <T extends Comparable<? super T>> Optional<T> findMax(List<T> items) { ... }

// Multiple bounds: class WAJIB ditulis sebelum interface!
public <T extends BaseEntity & Serializable> void audit(T entity) { ... }
```

### 2.4 Kemunculan di Spring Boot Harian
- `JpaRepository<OrderEntity, UUID>`
- `ResponseEntity<ApiResponse<PageResponse<OrderDto>>>`
- `Optional<T>.map(Function<? super T, ? extends R>)` → persis memakai PECS!

---

## 🔴 Level 3 — Lanjutan & Expert (*Type Erasure* & Realita Spring/Jackson)

Saat kompilasi ke `.class`, **Java menghapus parameter tipe generic** (`List<OrderDto>` → `List`). Dampak langsungnya di pekerjaan harian:

### 1. Deserialisasi JSON List di Spring `RestClient` / Jackson
```java
// ❌ JEBAKAN: Jackson tidak tahu isi List-nya! Ia akan mengembalikan List<LinkedHashMap>!
List<UserDto> users = restClient.get().uri("/users").retrieve().body(List.class);
UserDto first = users.getFirst(); // ClassCastException: LinkedHashMap cannot be cast to UserDto!

// ✅ BENAR: pakai ParameterizedTypeReference (anonymous subclass menyimpan metadata generic di bytecode!)
List<UserDto> users = restClient.get()
    .uri("/users")
    .retrieve()
    .body(new ParameterizedTypeReference<List<UserDto>>() {});
```
### 2. Raw Type & `@SuppressWarnings("unchecked")`
- **Raw type** (`List list = new ArrayList()`) mematikan seluruh proteksi generic → tolak di code review!
- Setiap `@SuppressWarnings("unchecked")` wajib di-scope **sesempit mungkin** (di 1 variabel/method) disertai komentar alasan kenapa aman!
### 3. Overload Collision
`void handle(List<String> a)` dan `void handle(List<Integer> a)` **gagal compile** karena setelah erasure keduanya punya signature identik: `handle(List)`.

---

## 🧩 Tantangan Puzzle Bertingkat

### A. Puzzle Teori
#### 🟢 Puzzle 4.1 — Mana yang Gagal Compile?
```java
List<? extends Number> nums = List.of(1, 2, 3);
Number n = nums.get(0); // (A)
nums.add(4);            // (B)
nums.add(null);         // (C)
```
<details><summary>✅ Kunci & Pembahasan</summary>Baris <strong>(B)</strong> gagal compile! <code>? extends</code> adalah Producer — aman dibaca, dilarang ditambah elemen baru.</details>

#### 🔴 Puzzle 4.2 — Insiden `LinkedHashMap cannot be cast to UserDto`
Dari mana biasanya error produksi ini muncul saat memanggil REST API service lain?
<details><summary>✅ Kunci & Pembahasan</summary>Karena <strong>Type Erasure</strong> saat deserialisasi memakai <code>List.class</code> atau <code>ApiResponse.class</code> mentah. Gunakan <code>ParameterizedTypeReference&lt;List&lt;UserDto&gt;&gt;</code> (Spring) atau <code>TypeReference</code> (Jackson)!</details>

---

### B. Puzzle Coding (TDD di [GenericsPuzzle.java](../src/main/java/org/lamz/puzzles/m04_generics/GenericsPuzzle.java))
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m04_generics.GenericsPuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟢 | `sumNumbers(List<? extends Number>)` | <details><summary>💡 Hint</summary>Loop <code>Number n : numbers</code>, jumlahkan <code>n.doubleValue()</code>.</details> |
| 🟢 | `copyAll(List<? extends T>, List<? super T>)` | <details><summary>💡 Hint</summary><code>destination.addAll(source);</code>.</details> |
| 🟡 | `ApiResult.map(Function)` | <details><summary>💡 Hint</summary>Jika <code>success</code> return <code>ApiResult.ok(mapper.apply(data))</code>; selain itu <code>ApiResult.fail(errorMessage)</code>.</details> |
| 🟡 | `findMax(List<T>)` | <details><summary>💡 Hint</summary>Jika kosong return <code>Optional.empty()</code>; simpan elemen pertama sebagai <code>max</code> lalu bandingkan <code>item.compareTo(max) &gt; 0</code>.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa memakai `ApiResult<T>`, `List<T>`, `Map<K, V>` tanpa raw type.
- **🥈 Silver:** Semua test di `GenericsPuzzleTest` **hijau** & hafal aturan **PECS**.
- **🥇 Gold:** Bisa mendiagnosis bug Jackson `LinkedHashMap cannot be cast to ...` dan paham penuh *Type Erasure*.

Lanjut ke **[05-java-collection.md](05-java-collection.md)** →
