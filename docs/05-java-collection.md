# 05 — Java Collection Framework

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥈 Junior → Mid Backend
- **Prasyarat:** Modul 02 (`equals`/`hashCode`) & Modul 04 (Generics)
- **Estimasi Waktu:** 4–5 jam
- **Puzzle Coding:** [CollectionPuzzle.java](../src/main/java/org/lamz/puzzles/m05_collection/CollectionPuzzle.java) · **Test:** [CollectionPuzzleTest.java](../src/test/java/org/lamz/puzzles/m05_collection/CollectionPuzzleTest.java)
- **Target Terukur:** Memilih struktur data optimal sesuai Big-O, memakai method modern (`merge`, `computeIfAbsent`, `removeIf`, `getFirst`), membangun LRU Cache, serta menghindari memory leak & *O(n²)* CPU spike.

---

## 🟢 Level 1 — Pemula (4 Wadah Utama)

| Wadah | Implementasi Default | Ciri Utama | Contoh |
| :--- | :--- | :--- | :--- |
| **`List`** | `ArrayList` | Berurutan, boleh duplikat | Daftar item keranjang |
| **`Set`** | `HashSet` / `LinkedHashSet` | Unik (`Linked*` menjaga urutan) | Deduplikasi SKU |
| **`Deque`** | `ArrayDeque` | Stack (LIFO) & Queue (FIFO) | Parsing kurung, DFS/BFS |
| **`Map`** | `HashMap` / `LinkedHashMap` | Key → Value unik | Lookup userId → User |

```java
// Immutable factories (Java 9+, tolak null!)
List<String> roles = List.of("ADMIN", "STAFF");

// Deduplikasi sambil menjaga urutan masuk:
List<String> unik = List.copyOf(new LinkedHashSet<>(List.of("b", "a", "b", "c"))); // [b, a, c]

// Menghitung frekuensi dengan merge() — jauh lebih bersih daripada if(containsKey)!
Map<String, Integer> freq = new HashMap<>();
for (String word : words) {
    freq.merge(word, 1, Integer::sum);
}

// Grouping manual:
Map<String, List<Order>> byStatus = new HashMap<>();
for (Order o : orders) {
    byStatus.computeIfAbsent(o.status(), k -> new ArrayList<>()).add(o);
}

// Java 21 Sequenced Collections:
String first = unik.getFirst();
String last = unik.getLast();
```

---

## 🟡 Level 2 — Menengah (Big-O, Memory & LRU Cache)

| Struktur Data | Lookup / `contains` | Tambah | Kapan Dipilih? |
| :--- | :---: | :---: | :--- |
| `ArrayList` | `contains`: **O(n)** · `get(i)`: **O(1)** | O(1)* | Hampir selalu kalahkan `LinkedList` karena CPU cache locality! |
| `HashSet` / `HashMap` | **O(1)** rata-rata | O(1) | Lookup cepat; **key wajib immutable!** |
| `LinkedHashSet` / `LinkedHashMap` | **O(1)** rata-rata | O(1) | Jaga urutan masuk atau **access-order** (LRU Cache!) |
| `TreeSet` / `TreeMap` | **O(log n)** | O(log n) | Range lookup (`floorEntry` untuk tier diskon/pajak!) |
| `ArrayDeque` | `push`/`pop`: **O(1)** | O(1) | Lebih cepat dari class legacy `Stack` (yang `synchronized`) |
| `ConcurrentHashMap` | **O(1)** rata-rata | O(1) | Shared cache multithread (**tolak `null` key & value!**) |

### LRU Cache Bawaan JDK (`LinkedHashMap`)
```java
Map<String, Integer> lru = new LinkedHashMap<>(16, 0.75f, true) {
    @Override
    protected boolean removeEldestEntry(Map.Entry<String, Integer> eldest) {
        return size() > maxCapacity;
    }
};
```
*(Catatan produksi: `LinkedHashMap` **tidak thread-safe**! Jika dipakai bersama antar request Tomcat, bungkus dengan `Collections.synchronizedMap` / lock, atau gunakan library produksi seperti **Caffeine** yang mendukung TTL + max size + eviction modern `W-TinyLFU`!)*

---

## 🔴 Level 3 — Lanjutan & Expert (War Stories & Jebakan Produksi)

### 💀 War Story #1 — Endpoint Rekonsiliasi Timeout 60 Detik Karena `list.contains()`!
- **Gejala:** Job rekonsiliasi harian lancar saat transaksi 500 baris (0,2 detik). Saat Harbolnas (80.000 baris), CPU naik 100% dan job tidak selesai-selesai!
- **Root Cause:**
  ```java
  // ❌ O(n * m) = 80.000 × 80.000 = 6,4 MILIAR perbandingan!
  for (String txId : bankTxIds) {
      if (!internalTxIds.contains(txId)) { // internalTxIds adalah ArrayList!
          missing.add(txId);
      }
  }
  // ✅ O(n + m) = 160.000 operasi (~15 ms!)
  Set<String> internalSet = new HashSet<>(internalTxIds);
  for (String txId : bankTxIds) {
      if (!internalSet.contains(txId)) {
          missing.add(txId);
      }
  }
  ```

### 💀 War Story #2 — OOMKilled Pelan-Pelan Karena Cache `HashMap` Tanpa Batas!
- **Gejala:** Container service restart otomatis (`OOMKilled` exit code `137`) setiap 2 hari!
- **Root Cause:** Senior lama menyimpan `private final Map<String, UserProfile> cache = new ConcurrentHashMap<>();` tanpa **max size** dan tanpa **TTL eviction**! Seiring jutaan user lewat, Heap membengkak sampai mati.
- **Solusi:** Jangan pernah buat unbounded in-memory cache! Gunakan **Caffeine** (bounded + TTL) atau **Redis** untuk multi-instance deployment.

### Jebakan Koleksi Klasik Lainnya
1. **`ConcurrentModificationException`:** Menghapus elemen `ArrayList` di dalam `for-each` → pakai `list.removeIf(...)`!
2. **Mutable Key di `HashMap`:** Mengubah field yang ikut `hashCode()` setelah `put()` membuat entry menjadi *"hantu"* (`size() == 1`, tapi `get()` mengembalikan `null`).
3. **`subList()` menahan seluruh array raksasa:** `subList` hanyalah *view* — kalau menyimpan potongan 10 item dari list 1 juta item, 1 juta item tidak bisa di-GC! Salin dengan `new ArrayList<>(big.subList(0, 10))`.
4. **`TreeSet` / `TreeMap` menganggap sama jika `compareTo() == 0`**, bukan `equals()`! Tambahkan tie-breaker unik (`.thenComparing(User::id)`).

---

## 🧩 Tantangan Puzzle Bertingkat

### A. Puzzle Teori
#### 🟡 Puzzle 5.1 — Hantu di `HashMap`
`Key k = new Key("A"); map.put(k, "V"); k.id = "B";` → `map.get(k)` dan `map.size()`?
<details><summary>✅ Kunci & Pembahasan</summary><code>null</code> dan <code>1</code>! Hash bucket lama ≠ baru; entry terperangkap selamanya.</details>

#### 🔴 Puzzle 5.2 — Kenapa `subList` Bisa Bikin Memory Leak?
Sebuah service mengambil `bigList.subList(0, 5)` dari 1 juta objek untuk disimpan di cache jangka panjang. Apa bahayanya?
<details><summary>✅ Kunci & Pembahasan</summary><code>subList</code> tetap memegang referensi ke backing array 1 juta elemen milik <code>bigList</code> sehingga GC tidak bisa membersihkannya! Solusi: <code>List.copyOf(bigList.subList(0, 5))</code>.</details>

---

### B. Puzzle Coding (TDD di [CollectionPuzzle.java](../src/main/java/org/lamz/puzzles/m05_collection/CollectionPuzzle.java))
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m05_collection.CollectionPuzzleTest"`

| Tingkat | Method | Hint |
| :---: | :--- | :--- |
| 🟢 | `deduplicatePreserveOrder` | <details><summary>💡 Hint</summary><code>List.copyOf(new LinkedHashSet&lt;&gt;(items))</code>.</details> |
| 🟢 | `countWordFrequency` | <details><summary>💡 Hint</summary>Skip null/blank, lowercase `Locale.ROOT`, lalu <code>map.merge(key, 1, Integer::sum)</code>.</details> |
| 🟡 | `isBalancedBrackets` | <details><summary>💡 Hint</summary><code>Deque&lt;Character&gt; stack = new ArrayDeque&lt;&gt;()</code>; push kurung buka, pop & cocokkan kurung tutup; akhir harus <code>stack.isEmpty()</code>.</details> |
| 🔴 | `createLruCache` | <details><summary>💡 Hint</summary><code>new LinkedHashMap&lt;K, V&gt;(16, 0.75f, true)</code> + override <code>removeEldestEntry</code> return <code>size() &gt; maxCapacity</code>.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa memilih `ArrayList`, `HashSet`, `LinkedHashSet`, `HashMap`, dan `ArrayDeque`.
- **🥈 Silver:** Semua test di `CollectionPuzzleTest` **hijau** termasuk LRU Cache.
- **🥇 Gold:** Bisa menangkap bug `O(n²)` `ArrayList.contains()`, unbounded `ConcurrentHashMap` OOM leak, `subList` memory retention, dan kapan pindah ke Caffeine/Redis.

Lanjut ke **[06-java-lambda.md](06-java-lambda.md)** →
