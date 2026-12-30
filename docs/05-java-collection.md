# 05 — Java Collection Framework (Workshop Lengkap: Cara Kerja & Pemakaian)

> **Catatan Cara Baca:** Array biasa ukurannya mati — tidak bisa ditambah atau dihapus. **Collection Framework** adalah kumpulan struktur data siap pakai di Java (`List`, `Set`, `Deque`, `Map`). Kita pelajari **cara membuat, menambah, membaca, menghapus, mengiterasi**, dan *kenapa* tiap struktur data punya kecepatan berbeda!
>
> **Puzzle Coding:** [CollectionPuzzle.java](../src/main/java/org/lamz/puzzles/m05_collection/CollectionPuzzle.java) · **Test:** [CollectionPuzzleTest.java](../src/test/java/org/lamz/puzzles/m05_collection/CollectionPuzzleTest.java)

---

## 1. `List` (`ArrayList`) — Daftar Berurutan yang Boleh Duplikat

```java
// Cara membuat (selalu tulis interface `List` di kiri, implementasi `ArrayList` di kanan!)
List<String> names = new ArrayList<>();

// CRUD dasar:
names.add("Andi");          // [Andi]
names.add("Budi");          // [Andi, Budi]
names.add("Andi");          // [Andi, Budi, Andi] (duplikat boleh!)
names.get(0);               // "Andi"
names.set(1, "Cici");       // ubah index 1 -> [Andi, Cici, Andi]
names.remove("Andi");       // hapus kemunculan pertama -> [Cici, Andi]
names.size();               // 2
names.contains("Cici");     // true (tapi lambat O(n) jika list besar!)

// Java 21 Sequenced methods:
String first = names.getFirst();
String last = names.getLast();

// Membuat List IMMUTABLE secara cepat (Java 9+ — tidak bisa add/remove & tolak null!)
List<String> fixed = List.of("a", "b", "c");
List<String> salinanImmutable = List.copyOf(names);
```
**Bagaimana `ArrayList` bekerja di dalam?** Di balik layar ia memakai array biasa (kapasitas awal 10). Ketika penuh, JVM membuat array baru **1,5× lebih besar** dan menyalin isinya — itulah kenapa `get(index)` super cepat (`O(1)`).

**Hati-hati menghapus saat looping!**
```java
// ❌ CRASH ConcurrentModificationException!
for (String s : names) {
    if (s.startsWith("A")) names.remove(s);
}
// ✅ BENAR: pakai removeIf!
names.removeIf(s -> s.startsWith("A"));
```

---

## 2. `Set` (`HashSet`, `LinkedHashSet`, `TreeSet`) — Kumpulan Unik Tanpa Duplikat

```java
// 1. HashSet: unik, urutan ACAK, lookup O(1) super cepat!
Set<String> hash = new HashSet<>();
hash.add("b"); hash.add("a"); hash.add("b");
System.out.println(hash.size()); // 2 ("b" kedua otomatis diabaikan!)

// 2. LinkedHashSet: unik + MENJAGA URUTAN MASUK!
Set<String> linked = new LinkedHashSet<>(List.of("b", "a", "b", "c", "a"));
System.out.println(linked); // [b, a, c]

// Mengubah kembali ke List immutable:
List<String> uniqueList = List.copyOf(linked); // [b, a, c]

// 3. TreeSet: unik + SELALU TERURUT (memakai Comparable / Comparator, O(log n))
Set<Integer> sorted = new TreeSet<>(List.of(30, 10, 20));
System.out.println(sorted); // [10, 20, 30]
```
*(Ingat Modul 02: objek buatan sendiri yang masuk `HashSet`/`LinkedHashSet` wajib meng-override `equals()` & `hashCode()`!)*

---

## 3. `Deque` (`ArrayDeque`) — Stack (LIFO) & Queue (FIFO)

Bayangkan **`ArrayDeque`** seperti pipa yang bisa dimasuki/dikeluarkan dari kedua ujung:
- **Sebagai Stack (tumpukan piring — *Last In, First Out*):**
  ```java
  Deque<Character> stack = new ArrayDeque<>();
  stack.push('(');           // taruh di atas
  stack.push('[');           // taruh di atas lagi -> isi: ['[', '(']
  char top = stack.pop();    // ambil & hapus dari atas -> '['
  boolean empty = stack.isEmpty(); // false
  ```
- **Sebagai Queue (antrean kasir — *First In, First Out*):**
  ```java
  Deque<String> queue = new ArrayDeque<>();
  queue.addLast("User1");
  queue.addLast("User2");
  String dilayani = queue.removeFirst(); // "User1"
  ```

### Walkthrough: Cara Kerja Validasi Kurung Seimbang (`isBalancedBrackets`)
Uji string `"{[()]}"`:
1. Baca `'{'` (kurung buka) → `push('{')` → stack: `['{']`
2. Baca `'['` → `push('[')` → stack: `['[', '{']`
3. Baca `'('` → `push('(')` → stack: `['(', '[', '{']`
4. Baca `')'` (kurung tutup) → `pop()` dapat `'('` → **COCOK!**
5. Baca `']'` → `pop()` dapat `'['` → **COCOK!**
6. Baca `'}'` → `pop()` dapat `'{'` → **COCOK!**
7. Selesai: apakah `stack.isEmpty()`? **`true` → VALID!**

Kalau ketemu `")"` saat stack kosong → langsung `return false`. Kalau di akhir masih ada `'('` tersisa → `stack.isEmpty()` bernilai `false` → tidak valid!

---

## 4. `Map` (`HashMap`, `LinkedHashMap`, `TreeMap`) — Kamus Key → Value

```java
Map<String, Integer> stock = new HashMap<>();

// Menambah / menimpa nilai
stock.put("SKU-1", 10);
stock.put("SKU-2", 5);
stock.put("SKU-1", 12);         // key sama -> menimpa nilai lama!

// Membaca dengan aman (tanpa null jika key tidak ada!)
int qty = stock.getOrDefault("SKU-999", 0); // 0

// Looping seluruh isi Map:
for (Map.Entry<String, Integer> entry : stock.entrySet()) {
    System.out.println(entry.getKey() + " -> " + entry.getValue());
}

// Method sakti Java 8+: merge() untuk menghitung frekuensi!
Map<String, Integer> freq = new HashMap<>();
for (String word : List.of("java", "spring", "java")) {
    // Jika "java" belum ada -> simpan 1; jika sudah ada -> tambah (nilaiLama + 1)!
    freq.merge(word, 1, Integer::sum);
}
// Hasil: {java=2, spring=1}

// Grouping manual: computeIfAbsent()
Map<String, List<String>> group = new HashMap<>();
group.computeIfAbsent("BOOK", k -> new ArrayList<>()).add("Clean Code");
```

---

## 5. Cara Membuat LRU Cache dengan `LinkedHashMap` (Dibedah Baris demi Baris!)

**Apa itu LRU Cache (*Least Recently Used*)?** Cache berkapasitas terbatas (mis. maks `2` item). Saat penuh dan ada item ke-3 masuk, item yang **paling lama tidak dipakai** otomatis dibuang!

`LinkedHashMap` punya constructor khusus dengan 3 parameter:
`new LinkedHashMap<>(initialCapacity, loadFactor, accessOrder)`
- `16`: jumlah laci awal (standar Java)
- `0.75f`: kapan map diperluas (standar Java: 75% penuh)
- **`true`**: **`accessOrder = true`**! Setiap kali kamu memanggil `get(key)` atau `put(key, val)`, entry tersebut otomatis **dipindahkan ke urutan paling belakang (paling baru dipakai)**! Entry paling depan otomatis menjadi yang **paling tua (LRU)**!

Lalu kita override 1 method bawaannya: **`removeEldestEntry`**:
```java
public static <K, V> Map<K, V> createLruCache(int maxCapacity) {
    return new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
            return size() > maxCapacity; // otomatis hapus entry terdepan jika ukuran melebihi batas!
        }
    };
}
```
Trace (`maxCapacity = 2`):
1. `put("A", 1)` → urutan: `[A]`
2. `put("B", 2)` → urutan: `[A, B]`
3. `get("A")` → karena `accessOrder = true`, `A` pindah ke belakang → urutan: **`[B, A]`** (`B` jadi tertua!)
4. `put("C", 3)` → ukuran jadi `3 > 2` → `B` terhapus! → hasil: **`[A, C]`**!

---

## 6. Perbandingan Kompleksitas (Big-O) — Panduan Memilih!

| Struktur Data | `contains` / `get(key)` | `add` / `put` | Urutan |
| :--- | :---: | :---: | :--- |
| `ArrayList` | `contains`: **O(n)** · `get(i)`: **O(1)** | O(1)* | Sesuai index |
| `HashSet` / `HashMap` | **O(1)** rata-rata | O(1) | Acak |
| `LinkedHashSet` / `LinkedHashMap` | **O(1)** rata-rata | O(1) | Urutan masuk / akses |
| `TreeSet` / `TreeMap` | **O(log n)** | **O(log n)** | Terurut otomatis |
| `ConcurrentHashMap` | **O(1)** rata-rata | O(1) | Acak (thread-safe, tolak `null`!) |

---

## 7. Puzzle Coding: [CollectionPuzzle.java](../src/main/java/org/lamz/puzzles/m05_collection/CollectionPuzzle.java)
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m05_collection.CollectionPuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟢 | `deduplicatePreserveOrder` | <details><summary>💡 Hint</summary><code>return List.copyOf(new LinkedHashSet&lt;&gt;(items));</code></details> |
| 🟢 | `countWordFrequency` | <details><summary>💡 Hint</summary>Skip null/blank, lowercase <code>Locale.ROOT</code>, lalu <code>freq.merge(key, 1, Integer::sum)</code>.</details> |
| 🟡 | `isBalancedBrackets` | <details><summary>💡 Hint</summary>Ikuti walkthrough Bagian 3! Pakai <code>ArrayDeque&lt;Character&gt;</code>; helper cek pasangan <code>( )</code>, <code>{ }</code>, <code>[ ]</code>.</details> |
| 🔴 | `createLruCache` | <details><summary>💡 Hint</summary>Lihat implementasi lengkap di Bagian 5!</details> |

---

## 8. Catatan Senior: War Stories
1. **`ArrayList.contains()` di dalam loop:** `80.000 × 80.000` perbandingan membuat job rekonsiliasi hang! Pindahkan ke `HashSet` → `O(n)` (~15 ms!).
2. **Unbounded `ConcurrentHashMap` Cache → `OOMKilled`!** Jangan pernah bikin cache tanpa max size & TTL — di produksi gunakan **Caffeine** atau **Redis**.
3. **Mutable key di `HashMap`:** Mengubah field yang dipakai `hashCode()` setelah `put()` membuat entry menjadi *"hantu"*!
4. **`subList()` menahan seluruh array besar:** Salin dengan `new ArrayList<>(list.subList(...))` bila disimpan jangka panjang.

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa CRUD `ArrayList`, `HashSet`, `LinkedHashSet`, dan `HashMap` + iterasi `for-each`/`entrySet`.
- **🥈 Silver:** Semua test `CollectionPuzzleTest` **hijau**, paham `ArrayDeque` stack & `LinkedHashMap` LRU Cache.
- **🥇 Gold:** Bisa memilih koleksi berdasarkan Big-O & menjelaskan bahaya `O(n²)`, unbounded cache, mutable key, dan `subList` leak.

Lanjut ke **[06-java-lambda.md](06-java-lambda.md)** →
