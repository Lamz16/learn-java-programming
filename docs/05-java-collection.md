# 05 — Java Collection

> **Puzzle Coding**: [CollectionPuzzle.java](../src/main/java/org/lamz/puzzles/m05_collection/CollectionPuzzle.java) · **Test**: [CollectionPuzzleTest.java](../src/test/java/org/lamz/puzzles/m05_collection/CollectionPuzzleTest.java)

## 1. Tujuan & Relevansi Spring Boot
Salah pilih struktur data adalah penyebab umum API lambat di production (CPU 100% saat data ribuan/jutaan baris):
- Mencari data berulang dengan `list.contains()` di dalam loop → `O(n²)` → ganti dengan `HashSet` / `HashMap` → `O(n)`.
- Menggunakan `HashMap` di shared static cache tanpa thread-safety → korupsi data → ganti dengan `ConcurrentHashMap`.
- Mengembalikan `List` internal mutable langsung dari domain object → caller tidak sengaja mengubah state!

---

## 2. Peta Hierarki & Kapan Memilih Apa

```mermaid
flowchart TD
    I["Iterable"] --> C["Collection"]
    C --> L["List (Ordered, Boleh Duplikat)<br/>ArrayList, LinkedList"]
    C --> S["Set (Unik)<br/>HashSet, LinkedHashSet, TreeSet"]
    C --> Q["Queue / Deque (FIFO/LIFO)<br/>ArrayDeque, PriorityQueue"]
    M["Map (Key → Value, terpisah dari Collection)<br/>HashMap, LinkedHashMap, TreeMap, ConcurrentHashMap"]
```

| Kebutuhan | Pilihan Terbaik | Lookup / Add | Catatan Penting |
| :--- | :--- | :---: | :--- |
| List umum, akses index cepat | `ArrayList` | `get`: O(1) | Hampir selalu menang dibanding `LinkedList` karena CPU cache locality! |
| Cek keanggotaan unik cepat | `HashSet` | O(1) | Tidak menjamin urutan |
| Unik + jaga urutan masuk | `LinkedHashSet` | O(1) | Bagus untuk deduplikasi sambil jaga urutan asli |
| Unik + selalu terurut | `TreeSet` | O(log n) | Butuh `Comparable` atau `Comparator` |
| Queue / Stack | `ArrayDeque` | O(1) | **Lebih cepat** dari class legacy `Stack` & `LinkedList` |
| Key-Value cepat | `HashMap` | O(1) | Key wajib punya `equals`/`hashCode` konsisten & immutable! |
| Key-Value jaga urutan / LRU cache | `LinkedHashMap` | O(1) | Mendukung *access-order* untuk bikin LRU Cache |
| Key-Value thread-safe | `ConcurrentHashMap` | O(1) | Tidak menerima `null` key maupun `null` value! |

### Method Modern Wajib Hafal (Java 8–21)
- **Immutable factories**: `List.of(...)`, `Set.of(...)`, `Map.of(...)`, `List.copyOf(...)` (tidak menerima `null`, langsung lempar `UnsupportedOperationException` jika diubah!).
- **Map superpowers**:
  - `map.getOrDefault(key, 0)`
  - `map.merge(key, 1, Integer::sum)` → super bersih untuk counting/frekuensi!
  - `map.computeIfAbsent(key, k -> new ArrayList<>()).add(val)` → super bersih untuk grouping!
- **Sequenced Collections (Java 21)**: `list.getFirst()`, `list.getLast()`, `list.reversed()` — jauh lebih bersih daripada `list.get(list.size() - 1)`!

---

## 3. Jebakan Umum (Production Gotchas)

1. **`ConcurrentModificationException`**: Menghapus elemen dari `ArrayList` saat diiterasi dengan `for-each`. Gunakan `list.removeIf(item -> ...)` atau `Iterator.remove()`.
2. **`Arrays.asList(...)` vs `List.of(...)`**:
   - `Arrays.asList` berukuran tetap (*fixed-size*), `set()` boleh, `add()/remove()` lempar `UnsupportedOperationException`, *boleh* `null`.
   - `List.of` benar-benar *immutable*, **tidak boleh** `null`.
3. **Mutable object sebagai key `HashMap`**: Jika field yang dipakai di `hashCode()` berubah setelah dimasukkan ke `HashMap`, entry tersebut menjadi **"hantu"** — tidak bisa di-`get()` maupun di-`remove()`!
4. **Hati-hati `subList()`**: `subList` hanyalah *view* dari list asli; perubahan di `subList` ikut mengubah list asli dan menyimpan referensi ke seluruh array besar (bisa memicu memory leak!).

---

## 4. Puzzle Pemahaman

### Puzzle 5.1 — Hantu di Dalam `HashMap`
```java
class Key {
    String id;
    Key(String id) { this.id = id; }
    public boolean equals(Object o) { return o instanceof Key k && Objects.equals(id, k.id); }
    public int hashCode() { return Objects.hash(id); }
}
Map<Key, String> map = new HashMap<>();
Key k = new Key("A");
map.put(k, "Rahasia");
k.id = "B";
System.out.println(map.get(k) + " | " + map.get(new Key("A")) + " | size=" + map.size());
```
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Output: `null | null | size=1`

Entry tersimpan di bucket hash `"A"`. Saat mencari `k`, hash barunya adalah `"B"` (bucket salah). Saat mencari `new Key("A")`, bucket benar tapi `equals()` membandingkan `"B".equals("A")` = `false`. Data masih ada di map (`size=1`), tapi tidak terjangkau! **Selalu pakai key immutable (`String`, `Long`, `UUID`, `record`).**
</details>

### Puzzle 5.2 — `TreeSet` & `compareTo` vs `equals`
Jika sebuah `Comparator` mengembalikan `0` untuk dua objek berbeda (misal dua user dengan umur sama saat mengurutkan berdasarkan umur saja), apa yang terjadi ketika keduanya dimasukkan ke `TreeSet`?
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Objek kedua **dianggap duplikat dan tidak dimasukkan!** `TreeSet`/`TreeMap` menentukan kesamaan berdasarkan `compareTo`/`Comparator == 0`, bukan `equals()`. Selalu tambahkan *tie-breaker* unik (misal `.thenComparing(User::id)`).
</details>

### Puzzle 5.3 — Tantangan Coding (TDD)
Buka [CollectionPuzzle.java](../src/main/java/org/lamz/puzzles/m05_collection/CollectionPuzzle.java) — termasuk membuat **LRU Cache sederhana** pakai `LinkedHashMap` (trik favorit interview backend senior!).
```powershell
.\gradlew.bat test --tests "org.lamz.puzzles.m05_collection.CollectionPuzzleTest"
```

---

## 5. Checklist Sebelum Lanjut
- [ ] Saya bisa memilih antara `ArrayList`, `HashSet`, `LinkedHashSet`, `TreeSet`, `ArrayDeque`, `HashMap`, dan `ConcurrentHashMap`.
- [ ] Saya terbiasa memakai `computeIfAbsent`, `merge`, `removeIf`, dan Java 21 `getFirst`/`getLast`.
- [ ] Saya paham bahaya key mutable di `HashMap` dan `ConcurrentModificationException`.
- [ ] Semua test di `CollectionPuzzleTest` lulus 100%.

Lanjut ke **[06-java-lambda.md](06-java-lambda.md)** →
