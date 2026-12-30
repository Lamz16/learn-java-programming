# 16 — Java Reflection, Annotation & Dynamic Proxy (Rahasia Spring Boot!)

## 🧭 Peta Modul & Prasyarat
- **Tingkat:** 🥇 Senior / Expert Backend
- **Prasyarat:** Modul 02 (OOP), 04 (Generics), 05 (Map/Set)
- **Estimasi Waktu:** 4–5 jam
- **Puzzle Coding:** [MiniDiContainerPuzzle.java](../src/main/java/org/lamz/puzzles/m16_reflection/MiniDiContainerPuzzle.java) · **Test:** [MiniDiContainerPuzzleTest.java](../src/test/java/org/lamz/puzzles/m16_reflection/MiniDiContainerPuzzleTest.java)
- **Target Terukur:** Membongkar mekanisme internal Spring IoC (`@Component`, `@Autowired`, Constructor Injection), Circular Dependency, dan **AOP Proxy** (`@Transactional`, `@Cacheable`, `@Async`, `@PreAuthorize`).

---

## 🟢 Level 1 — Pemula (Annotation + Reflection)

- **Annotation:** Label metadata di atas class/field/method. Wajib `@Retention(RetentionPolicy.RUNTIME)` agar terbaca saat aplikasi berjalan (default-nya `CLASS`!).
- **Reflection (`java.lang.reflect`):** Membaca class, field, constructor, dan membuat objek secara dinamis saat runtime.
```java
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface MiniComponent {}

// Membaca constructor & membuat instance:
Constructor<?> ctor = type.getDeclaredConstructors()[0];
Object[] args = Arrays.stream(ctor.getParameterTypes())
    .map(this::getBean) // resolve dependency secara rekursif!
    .toArray();
Object instance = ctor.newInstance(args);
```

---

## 🟡 Level 2 — Menengah (Singleton, Circular Dependency & JDK Dynamic Proxy)

- **Singleton Cache:** Simpan instance di `Map<Class<?>, Object> singletons`.
- **Circular Dependency Guard:** Simpan `Set<Class<?>> creating`; jika `type` sudah ada di `creating`, langsung lempar `IllegalStateException("Circular dependency: " + type.getSimpleName())`. **Selalu** `creating.remove(type)` di blok `finally`!
- **JDK Dynamic Proxy:** Membungkus interface di runtime (inilah cara Spring AOP menyisipkan logging, retry, security, dan transaksi!):
```java
@SuppressWarnings("unchecked")
public static <T> T wrapWithCallCounter(Class<T> iface, T target, AtomicInteger counter) {
    return (T) Proxy.newProxyInstance(
        iface.getClassLoader(),
        new Class<?>[]{iface},
        (proxy, method, args) -> {
            counter.incrementAndGet();
            return method.invoke(target, args);
        }
    );
}
```
*(Perhatikan perbedaan penting: **JDK Dynamic Proxy** hanya bisa membungkus **interface**, sedangkan **CGLIB** — default Spring Boot modern — membuat **subclass** dari class konkret sehingga method `private` atau `final` **TIDAK bisa di-proxy**!)*

---

## 🔴 Level 3 — Lanjutan & Expert (4 "Misteri" Spring AOP yang Paling Sering Bikin Insiden!)

```mermaid
flowchart LR
    CTRL["OrderController"] --> P["Spring Proxy (CGLIB)"] --> TX["BEGIN TX"] --> SVC["OrderService ASLI"] --> END["COMMIT / ROLLBACK"]
```

1. **Self-Invocation Trap:** `this.saveWithTx()` di dalam class yang sama **melewati Proxy** → `@Transactional`, `@Async`, `@Cacheable`, dan `@Retryable` **semuanya diam-diam TIDAK JALAN!** Solusi: pindahkan ke bean terpisah (`OrderPersistenceService`) atau pakai `TransactionTemplate`.
2. **Method `private` / `final` dengan `@Transactional`:** CGLIB tidak bisa meng-override method `private` atau `final` → anotasi diabaikan tanpa error runtime!
3. **`@Transactional` + Checked Exception:** Default-nya hanya rollback `RuntimeException`/`Error`.
4. **Constructor Injection vs Field Injection (`@Autowired`):** Di PR kantor, **tolak `@Autowired` pada field!** Gunakan `private final` + constructor injection karena: (a) immutable, (b) dependency eksplisit & anti *God Class* (kalau constructor sudah 10 parameter, itu tanda class terlalu gemuk!), (c) unit test tanpa Spring context super mudah (`new OrderService(fakeRepo)`).

### Kenapa *Reflection Heavy* di Hot Path Itu Berbahaya?
Scan class & `getDeclaredFields()` jauh lebih lambat dari pemanggilan biasa dan menghambat optimasi JIT. Spring melakukannya **sekali saat startup** lalu meng-cache metadata. Di Java 17/21, `setAccessible(true)` ke class internal JDK (`java.lang.*`) juga diblokir oleh Module System (`InaccessibleObjectException`).

---

## 🧩 Tantangan Puzzle Bertingkat
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m16_reflection.MiniDiContainerPuzzleTest"`

| Tingkat | Bagian | Hint |
| :---: | :--- | :--- |
| 🟡 | `MiniApplicationContext.getBean` | <details><summary>💡 Hint</summary>1. Cek cache <code>singletons</code> → 2. Cek <code>@MiniComponent</code> → 3. <code>if (!creating.add(type)) throw IllegalStateException</code> → 4. <code>try/finally</code> buat instance via constructor + inject <code>@MiniInject</code> fields + simpan ke <code>singletons</code>.</details> |
| 🟡 | `wrapWithCallCounter` | <details><summary>💡 Hint</summary>Lihat contoh <code>Proxy.newProxyInstance</code> di Level 2.</details> |

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Paham `@Retention(RetentionPolicy.RUNTIME)` dan dasar Reflection.
- **🥈 Silver:** Semua test di `MiniDiContainerPuzzleTest` **hijau** (Mini Spring DI Container buatanmu sendiri!).
- **🥇 Gold:** Bisa menjelaskan JDK Proxy vs CGLIB, self-invocation trap, dan kenapa `@Transactional` di method `private`/`final` diam-diam gagal.

Lanjut ke **[17-java-validation-dan-http-web.md](17-java-validation-dan-http-web.md)** →
