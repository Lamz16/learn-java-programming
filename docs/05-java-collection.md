# 05 — Java Collection Framework

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥈 Junior Backend
- **Prasyarat:** Modul 02 (`equals`/`hashCode`) & Modul 04 (Generics)
- **Estimasi Waktu:** 4–5 jam
- **Puzzle Coding:** [CollectionPuzzle.java](../src/main/java/org/lamz/puzzles/m05_collection/CollectionPuzzle.java) · **Test:** [CollectionPuzzleTest.java](../src/test/java/org/lamz/puzzles/m05_collection/CollectionPuzzleTest.java)
- **Target Terukur:** Bisa memilih struktur data yang tepat (`List`, `Set`, `Deque`, `Map`), menggunakan method modern Java 8–21, dan memahami kompleksitas performa (`O(1)` vs `O(n)`).

---

## 🟢 Level 1 — Pemula (4 Wadah Utama & Kapan Dipakai)

Bayangkan struktur data seperti alat penyimpanan di rumah:

| Wadah | Analogi | Ciri Utama | Contoh Deklarasi |
| :--- | :--- | :--- | :--- |
| **`List`** (`ArrayList`) | Daftar belanja bernomor | Berurutan, **boleh duplikat** | `List<String> list = new ArrayList<>();` |
| **`Set`** (`HashSet` / `LinkedHashSet`) | Kartu tamu unik | **Tidak boleh duplikat**! | `Set<String> set = new LinkedHashSet<>();` |
| **`Deque`** (`ArrayDeque`) | Tumpukan piring (LIFO) / antrean kasir (FIFO) | `push`/`pop` (stack) atau `addLast`/`removeFirst` (queue) | `Deque<Character> stack = new ArrayDeque<>();` |
| **`Map`** (`HashMap` / `LinkedHashMap`) | Kamus kata → arti | Pasangan **Key → Value**, key unik | `Map<String, Integer> map = new HashMap<>();` |

### Contoh Praktis Harian
```java
// 1. Membuat list/set/map immutable secara instan (Java 9+)
List<String> immutable = List.of("a", "b", "c"); // tidak bisa ditambah/dihapus, tidak boleh null!

// 2. Menghapus duplikat sambil menjaga urutan masuk: LinkedHashSet!
List<String> unik = List.copyOf(new LinkedHashSet<>(List.of("b", "a", "b", "c")));
// Hasil: ["b", "a", "c"] (dan List.copyOf membuatnya unmodifiable!)

// 3. Menghitung frekuensi dengan map.merge() (super bersih!)
Map<String, Integer> freq = new HashMap<>();
for (String w : List.of("java", "spring", "java")) {
    freq.merge(w, 1, Integer::sum); // jika belum ada -> 1; jika sudah ada -> nilai lama + 1!
}
// Hasil: {java=2, spring=1}

// 4. Java 21 Sequenced Collections
String pertama = unik.getFirst();
String terakhir = unik.getLast();
```

### Contoh `ArrayDeque` sebagai Stack (Untuk Puzzle Kurung Seimbang!)
```java
Deque<Character> stack = new ArrayDeque<>();
stack.push('(');           // taruh di paling atas
char atas = stack.pop();   // ambil & hapus yang paling atas ('(')
boolean kosong = stack.isEmpty();
```

---

## 🟡 Level 2 — Menengah (Big-O & `LinkedHashMap` untuk LRU Cache)

| Struktur Data | Cek Keanggotaan / `get` | Tambah | Kapan Dipilih? |
| :--- | :---: | :---: | :--- |
| `ArrayList` | `contains`: **O(n)** · `get(i)`: **O(1)** | O(1)* | Daftar umum, iterasi cepat |
| `HashSet` / `HashMap` | **O(1)** rata-rata | O(1) | Lookup cepat berdasarkan key |
| `LinkedHashSet` / `LinkedHashMap` | **O(1)** rata-rata | O(1) | Sama seperti Hash*, tapi **jaga urutan**! |
| `TreeSet` / `TreeMap` | **O(log n)** | O(log n) | Selalu terurut (bisa `floorEntry()`) |
| `ConcurrentHashMap` | **O(1)** rata-rata | O(1) | Cache yang diakses banyak thread sekaligus |

### Trik Interview Senior: LRU Cache dengan `LinkedHashMap`
**LRU (Least Recently Used):** Jika cache penuh, hapus item yang **paling lama tidak dipakai**.
`LinkedHashMap` sudah punya fitur ini bawaan JDK! Cukup buat subclass dengan `accessOrder = true`:
```java
Map<String, Integer> lru = new LinkedHashMap<>(16, 0.75f, true) { // true = urutkan berdasarkan akses terakhir!
    @Override
    protected boolean removeEldestEntry(Map.Entry<String, Integer> eldest) {
        return size() > maxCapacity; // otomatis buang entry tertua jika melebihi batas!
    }
};
```
*(Parameter `16` = kapasitas awal default, `0.75f` = load factor standar, `true` = `accessOrder`!)*

---

## 🔴 Level 3 — Lanjutan & Expert (Jebakan Produksi)

1. **`ConcurrentModificationException`:** Menghapus item dari `ArrayList` di dalam `for-each`. Gunakan **`list.removeIf(item -> kondisi)`** atau `Iterator.remove()`.
2. **Key Mutable di `HashMap`:** Kalau field yang dipakai di `hashCode()` berubah setelah `map.put(k, v)`, entry itu jadi **"hantu"** — tidak bisa di-`get()` maupun di-`remove()`! Selalu pakai key immutable (`String`, `Long`, `UUID`, `record`).
3. **`Arrays.asList` vs `List.of`:** `Arrays.asList` fixed-size (boleh `set()`, boleh `null`); `List.of` benar-benar immutable (tolak `null`).
4. **Hati-hati `list.contains()` di dalam loop:** Kompleksitasnya menjadi `O(n²)` — pada 100.000 baris bisa membuat endpoint API hang beberapa detik! Pindahkan data pembanding ke `HashSet` agar jadi `O(n)`.
5. **`TreeSet` menentukan duplikat dari `compareTo() == 0`**, bukan `equals()`! Tambahkan tie-breaker unik (`thenComparing(User::id)`).

---

## 🧩 Tantangan Puzzle Bertingkat

### A. Puzzle Teori
#### 🟡 Puzzle 5.1 — Hantu di `HashMap`
Sebuah `Key` mutable dimasukkan dengan `id = "A"`, lalu `k.id` diubah menjadi `"B"`. Apa hasil `map.get(k)` dan `map.size()`?
<details><summary>💡 Hint</summary>Hash bucket saat <code>put</code> berbeda dengan hash bucket saat <code>get</code>.</details>
<details><summary>✅ Kunci & Pembahasan</summary><code>map.get(k) == null</code>, tapi <code>map.size() == 1</code>! Data terperangkap di bucket lama.</details>

---

### B. Puzzle Coding (TDD di [CollectionPuzzle.java](../src/main/java/org/lamz/puzzles/m05_collection/CollectionPuzzle.java))

Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m05_collection.CollectionPuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟢 | `deduplicatePreserveOrder(List<T>)` | <details><summary>💡 Hint</summary><code>return List.copyOf(new LinkedHashSet&lt;&gt;(items));</code> — satu baris elegan!</details> |
| 🟢 | `countWordFrequency(List<String>)` | <details><summary>💡 Hint</summary>Skip null/blank, ubah ke <code>word.strip().toLowerCase()</code>, lalu panggil <code>map.merge(key, 1, Integer::sum)</code>.</details> |
| 🟡 | `isBalancedBrackets(String)` | <details><summary>💡 Hint</summary>Pakai <code>Deque&lt;Character&gt; stack = new ArrayDeque&lt;&gt;()</code>. Kurung buka → <code>push</code>; kurung tutup → pastikan stack tidak kosong & pasangan <code>pop()</code> cocok. Di akhir pastikan <code>stack.isEmpty()</code>!</details> |
| 🔴 | `createLruCache(int maxCapacity)` | <details><summary>💡 Hint</summary>Kembalikan anonymous subclass <code>new LinkedHashMap&lt;K, V&gt;(16, 0.75f, true)</code> dan override <code>removeEldestEntry</code> mengembalikan <code>size() &gt; maxCapacity</code>.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa memilih `ArrayList`, `HashSet`, `LinkedHashSet`, dan `HashMap` untuk kasus sehari-hari.
- **🥈 Silver:** Semua test di `CollectionPuzzleTest` **hijau**, termasuk `ArrayDeque` stack & LRU Cache!
- **🥇 Gold:** Bisa menjelaskan kompleksitas Big-O tiap koleksi, bahaya key mutable di `HashMap`, dan kapan memakai `ConcurrentHashMap`.

Lanjut ke **[06-java-lambda.md](06-java-lambda.md)** →
