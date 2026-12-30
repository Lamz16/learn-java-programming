# 16 — Java Reflection, Annotation & Dynamic Proxy (Workshop: Bikin Mini Spring Boot!)

> **Catatan Cara Baca:** Pernah bingung kenapa di Spring Boot kamu cukup menulis `@Service` lalu objeknya muncul sendiri dan `@Transactional` bisa membuka transaksi otomatis? Di modul ini kita **membongkar mesinnya secara langsung** — mulai dari cara membuat anotasi custom, cara mengintip class/constructor/field dengan Reflection, membangun **Mini Spring DI Container**, sampai membungkus interface dengan **JDK Dynamic Proxy**!
>
> **Puzzle Coding:** [MiniDiContainerPuzzle.java](../src/main/java/org/lamz/puzzles/m16_reflection/MiniDiContainerPuzzle.java) · **Test:** [MiniDiContainerPuzzleTest.java](../src/test/java/org/lamz/puzzles/m16_reflection/MiniDiContainerPuzzleTest.java)

---

## 1. Cara Membuat Custom Annotation (Stiker Metadata)

Anotasi dibuat dengan kata kunci **`@interface`**:
```java
@Retention(RetentionPolicy.RUNTIME) // WAJIB! Default = CLASS (hilang saat dibaca Reflection!)
@Target(ElementType.TYPE)           // hanya boleh ditempel di atas class/interface
public @interface MiniComponent {
}

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)          // hanya boleh ditempel di atas field
public @interface MiniInject {
}
```
3 pilihan `@Retention`: `SOURCE` (dibuang saat compile, mis. `@Override`), `CLASS` (default — tidak terbaca Reflection), **`RUNTIME`** (dibaca Spring, Jackson, JPA, JUnit!).

---

## 2. Reflection API Dasar (`Class<?>`, `Constructor`, `Field`, `Method`)

Setiap class di Java memiliki objek deskriptor bernama **`Class<?>`** (diperoleh dari `UserRepo.class` atau `obj.getClass()`):
```java
Class<?> type = UserRepo.class;

// 1. Cek apakah ada anotasi @MiniComponent
boolean isComponent = type.isAnnotationPresent(MiniComponent.class);

// 2. Ambil constructor & buat objek baru secara dinamis (setara `new UserRepo(...)`!)
Constructor<?> ctor = type.getDeclaredConstructors()[0];
Class<?>[] paramTypes = ctor.getParameterTypes(); // mis. [OrderRepository.class]
Object instance = ctor.newInstance(args);

// 3. Baca & isi field PRIVATE (mis. field beranotasi @MiniInject)
for (Field field : type.getDeclaredFields()) {
    if (field.isAnnotationPresent(MiniInject.class)) {
        field.setAccessible(true);                    // buka izin sementara ke field private!
        Object dependency = getBean(field.getType()); // cari/buat dependency-nya!
        field.set(instance, dependency);            // suntikkan ke objek `instance`!
    }
}
```

---

## 3. Walkthrough: Membangun **Mini Spring DI Container** Langkah demi Langkah!

Ikuti 5 langkah di dalam `getBean(Class<T> type)`:
1. **Cek cache singleton:**
   ```java
   if (singletons.containsKey(type)) {
       return type.cast(singletons.get(type)); // kembalikan objek yang sudah pernah dibuat!
   }
   ```
2. **Validasi `@MiniComponent`:**
   ```java
   if (!type.isAnnotationPresent(MiniComponent.class)) {
       throw new IllegalArgumentException(type.getName() + " bukan @MiniComponent");
   }
   ```
3. **Deteksi Circular Dependency (`CycleA` → `CycleB` → `CycleA`!):**
   ```java
   if (!creating.add(type)) { // Set.add() mengembalikan false jika `type` SUDAH sedang dibuat!
       throw new IllegalStateException("Circular dependency terdeteksi pada: " + type.getName());
   }
   ```
4. **Di dalam `try { ... } finally { creating.remove(type); }`:**
   - Ambil constructor (`type.getDeclaredConstructors()[0]`).
   - Loop `paramTypes` constructor → panggil `getBean(paramType)` secara rekursif untuk membuat argumen.
   - Buat objek: `Object instance = ctor.newInstance(args);`.
   - Loop `type.getDeclaredFields()` → untuk setiap field beranotasi `@MiniInject`, `setAccessible(true)` lalu `field.set(instance, getBean(field.getType()))`.
   - Simpan ke cache: `singletons.put(type, instance);`
   - Kembalikan `type.cast(instance)`.
5. **Bungkus checked exception reflection** (`ReflectiveOperationException`) ke `RuntimeException` dengan menyertakan *cause* asli (`e`)!

**Trace saat `ctx.getBean(FieldInjectedController.class)` dipanggil:**
1. Belum di `singletons`, ada `@MiniComponent`, masuk `creating`.
2. Pakai no-arg constructor → buat `FieldInjectedController`.
3. Temukan `@MiniInject GreetingService` → panggil `getBean(GreetingService.class)`.
4. `GreetingService` punya constructor berparameter `UserRepo` → panggil `getBean(UserRepo.class)`.
5. `UserRepo` dibuat → disimpan ke `singletons` → disuntik ke `GreetingService` → disimpan ke `singletons` → disuntik ke field `greetingService` milik `FieldInjectedController` → selesai!

**Trace saat `ctx.getBean(CycleA.class)` dipanggil:**
`creating.add(CycleA)` → resolve `CycleB` → `creating.add(CycleB)` → resolve `CycleA` → `creating.add(CycleA)` mengembalikan **`false`!** → langsung melempar **`IllegalStateException`** (bukan `StackOverflowError`!).

---

## 4. Cara Membuat **JDK Dynamic Proxy** (Rahasia `@Transactional` & AOP!)

Proxy adalah **"objek penjaga"** yang berdiri di depan objek asli. Setiap pemanggilan method melewati penjaga ini dulu:
```java
@SuppressWarnings("unchecked")
public static <T> T wrapWithCallCounter(Class<T> interfaceType, T target, AtomicInteger counter) {
    return (T) Proxy.newProxyInstance(
        interfaceType.getClassLoader(),
        new Class<?>[]{interfaceType},
        (proxy, method, args) -> {
            counter.incrementAndGet();          // kode "sebelum" (di Spring: BEGIN TRANSACTION / LOG!)
            return method.invoke(target, args); // teruskan ke objek asli!
        }
    );
}
```
*(**JDK Dynamic Proxy** hanya bekerja pada **interface**. Di Spring Boot modern, default AOP memakai **CGLIB** yang membuat **subclass** dari class konkret!)*

---

## 5. Puzzle Coding: [MiniDiContainerPuzzle.java](../src/main/java/org/lamz/puzzles/m16_reflection/MiniDiContainerPuzzle.java)
Jalankan test: `.\gradlew.bat test --tests "org.lamz.puzzles.m16_reflection.MiniDiContainerPuzzleTest"`

| Tingkat | Bagian | Hint |
| :---: | :--- | :--- |
| 🟡 | `MiniApplicationContext.getBean` | <details><summary>💡 Hint</summary>Ikuti 5 langkah lengkap di Bagian 3!</details> |
| 🟡 | `wrapWithCallCounter` | <details><summary>💡 Hint</summary>Lihat implementasi lengkap di Bagian 4!</details> |

---

## 6. Catatan Senior: 4 "Misteri" Spring Boot yang Kini Jelas 100%
1. **Self-invocation `@Transactional` / `@Async` / `@Cacheable` gagal:** `this.inner()` memanggil objek asli, **melewati Proxy!** Pindahkan ke bean terpisah atau pakai `TransactionTemplate`.
2. **Method `private` / `final` dengan `@Transactional` diabaikan diam-diam** karena CGLIB tidak bisa meng-override-nya!
3. **Constructor Injection > `@Autowired` Field Injection:** dependency `private final`, immutable, & gampang di-unit-test tanpa Spring!
4. **Reflection mahal di hot path:** lakukan sekali saat startup dan cache metadata (seperti `singletons` di atas!).

---

## 📏 Rubrik Penilaian Mandiri
- **🥉 Bronze:** Bisa membuat custom annotation `@Retention(RetentionPolicy.RUNTIME)` dan membaca anotasi via Reflection.
- **🥈 Silver:** Semua test `MiniDiContainerPuzzleTest` **hijau** (Mini Spring DI Container buatanmu sendiri!).
- **🥇 Gold:** Bisa menjelaskan JDK Proxy vs CGLIB, self-invocation trap, dan kenapa method `private`/`final` tak bisa di-proxy.

Lanjut ke **[17-java-validation-dan-http-web.md](17-java-validation-dan-http-web.md)** →
