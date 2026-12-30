# 16 — Java Reflection, Annotation & Dynamic Proxy (Rahasia Spring Boot!)

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥇 Senior / Expert Backend
- **Prasyarat:** Modul 02 (OOP), Modul 04 (Generics) & Modul 05 (Map/Set)
- **Estimasi Waktu:** 4–5 jam
- **Puzzle Coding:** [MiniDiContainerPuzzle.java](../src/main/java/org/lamz/puzzles/m16_reflection/MiniDiContainerPuzzle.java) · **Test:** [MiniDiContainerPuzzleTest.java](../src/test/java/org/lamz/puzzles/m16_reflection/MiniDiContainerPuzzleTest.java)
- **Target Terukur:** Membongkar seluruh "sihir" Spring Boot (`@Service`, `@Autowired`, `@Transactional`) dengan **membangun Mini Spring DI Container & Proxy sendiri!**

---

## 🟢 Level 1 — Pemula (Apa Itu Annotation & Reflection?)

- **Annotation (`@Nama`):** "Stiker label" yang ditempel di atas class, field, atau method (contoh: `@Service`, `@MiniInject`). Stiker ini tidak menjalankan kode sendiri — ia harus **dibaca** oleh framework!
- **Reflection (`java.lang.reflect`):** Kemampuan Java untuk **mengintip dan mengoperasikan dirinya sendiri saat runtime** — mengecek anotasi, melihat daftar field `private`, memanggil constructor, dan membuat objek secara dinamis!

### Wajib `@Retention(RetentionPolicy.RUNTIME)`!
```java
@Retention(RetentionPolicy.RUNTIME) // WAJIB! Default-nya CLASS sehingga tidak terbaca saat runtime!
@Target(ElementType.TYPE)           // hanya boleh ditempel di class/interface
public @interface MiniComponent {
}
```
Cara mengecek & membuat objek lewat Reflection:
```java
if (clazz.isAnnotationPresent(MiniComponent.class)) {
    Constructor<?> ctor = clazz.getDeclaredConstructors()[0];
    // Buat semua argumen parameter constructor secara rekursif!
    Class<?>[] paramTypes = ctor.getParameterTypes();
    Object[] args = new Object[paramTypes.length];
    for (int i = 0; i < paramTypes.length; i++) {
        args[i] = getBean(paramTypes[i]);
    }
    Object instance = ctor.newInstance(args);
}
```

### Field Injection dengan `setAccessible(true)`
```java
for (Field field : clazz.getDeclaredFields()) {
    if (field.isAnnotationPresent(MiniInject.class)) {
        field.setAccessible(true); // buka akses sementara ke field private!
        field.set(instance, getBean(field.getType()));
    }
}
```

---

## 🟡 Level 2 — Menengah (Singleton, Circular Dependency & Dynamic Proxy!)

1. **Singleton Caching:** Simpan objek yang sudah dibuat di `Map<Class<?>, Object> singletons`. Pemanggilan `getBean(UserRepo.class)` ke-2 mengembalikan instance **yang persis sama**.
2. **Circular Dependency Detection:** Jika `A` butuh `B`, dan `B` butuh `A`, tanpa penjaga akan terjadi `StackOverflowError`! Simpan `Set<Class<?>> creating`:
   - Sebelum membuat `type`: jika `creating.contains(type)` → lempar `IllegalStateException("Circular dependency!")`!
   - Tambahkan `creating.add(type)` → buat objek → **hapus `creating.remove(type)` di blok `finally`**.
3. **JDK Dynamic Proxy (Rahasia `@Transactional` & Spring AOP!):**
```java
@SuppressWarnings("unchecked")
public static <T> T wrapWithCallCounter(Class<T> iface, T target, AtomicInteger counter) {
    return (T) Proxy.newProxyInstance(
        iface.getClassLoader(),
        new Class<?>[]{iface},
        (proxy, method, args) -> {
            counter.incrementAndGet();     // sisipkan logika sebelum method asli!
            return method.invoke(target, args);
        }
    );
}
```

---

## 🔴 Level 3 — Lanjutan & Expert (Misteri Spring Boot Terbongkar!)

```mermaid
flowchart LR
    C["Controller"] --> P["Spring Proxy"] --> TX["BEGIN Transaction"] --> S["Service ASLI"] --> CM["COMMIT / ROLLBACK"]
```
- **Kenapa *self-invocation* `@Transactional` gagal?** Jika di `OrderService` kamu memanggil `this.metodeTransactional()`, kamu memanggil **objek asli secara langsung**, melewati Proxy! Akibatnya transaksi **tidak pernah dibuka**!
- **Kenapa Constructor Injection lebih baik daripada `@Autowired` Field Injection?** Dependency eksplisit (`private final`), tidak bisa lupa diinisialisasi saat unit test murni tanpa Spring, dan bebas `NullPointerException` tersembunyi.
- **Performa:** Scan Reflection mahal — lakukan sekali saat startup dan cache hasilnya (jangan di dalam loop request!).

---

## 🧩 Tantangan Puzzle Bertingkat

### A. Puzzle Teori
#### 🟢 Puzzle 16.1 — Lupa `@Retention`
Jika `@interface AuditLog {}` ditulis tanpa `@Retention(RetentionPolicy.RUNTIME)`, apa hasil `method.isAnnotationPresent(AuditLog.class)` saat runtime?
<details><summary>✅ Kunci & Pembahasan</summary><code>false</code>! Default retention adalah <code>CLASS</code> sehingga tidak tersedia untuk Reflection saat runtime.</details>

---

### B. Puzzle Coding (TDD di [MiniDiContainerPuzzle.java](../src/main/java/org/lamz/puzzles/m16_reflection/MiniDiContainerPuzzle.java))

Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m16_reflection.MiniDiContainerPuzzleTest"`

| Tingkat | Bagian | Hint |
| :---: | :--- | :--- |
| 🟡 | `MiniApplicationContext.getBean(Class<T>)` | <details><summary>💡 Hint</summary>1. Cek <code>if (singletons.containsKey(type)) return type.cast(singletons.get(type));</code><br/>2. Cek <code>@MiniComponent</code> (tidak ada → <code>IllegalArgumentException</code>).<br/>3. Cek <code>creating.add(type)</code> (jika <code>false</code> → <code>IllegalStateException</code>!).<br/>4. Di dalam <code>try { ... } finally { creating.remove(type); }</code>: buat instance lewat constructor (resolve parameter via <code>getBean</code>), lalu inject field beranotasi <code>@MiniInject</code>, lalu simpan ke <code>singletons</code>.</details> |
| 🟡 | `wrapWithCallCounter(...)` | <details><summary>💡 Hint</summary>Lihat contoh lengkap <code>Proxy.newProxyInstance</code> di Level 2 di atas!</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Paham fungsi `@Retention(RetentionPolicy.RUNTIME)` dan dasar membaca anotasi via Reflection.
- **🥈 Silver:** Semua test di `MiniDiContainerPuzzleTest` **hijau** — selamat, kamu baru saja membuat *Mini Spring Boot* sendiri!
- **🥇 Gold:** Bisa menjelaskan bug *self-invocation* pada `@Transactional` dan keunggulan Constructor Injection atas Field Injection.

Lanjut ke **[17-java-validation-dan-http-web.md](17-java-validation-dan-http-web.md)** →
