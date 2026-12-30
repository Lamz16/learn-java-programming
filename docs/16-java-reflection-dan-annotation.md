# 16 — Java Reflection, Annotation & Dynamic Proxy

> **Puzzle Coding**: [MiniDiContainerPuzzle.java](../src/main/java/org/lamz/puzzles/m16_reflection/MiniDiContainerPuzzle.java) · **Test**: [MiniDiContainerPuzzleTest.java](../src/test/java/org/lamz/puzzles/m16_reflection/MiniDiContainerPuzzleTest.java)

## 1. Tujuan & Relevansi Spring Boot
**Inilah modul yang membuka seluruh "sihir hitam" Spring Boot!**
Pernah bertanya-tanya:
- Bagaimana Spring tahu class mana yang harus dibuatkan objeknya (`@Component`, `@Service`)?
- Bagaimana `@Autowired` atau constructor injection otomatis mengisi dependency?
- Bagaimana `@Transactional` bisa otomatis membuka/commit/rollback transaksi padahal tidak ada kode JDBC di dalam methodmu?
- Bagaimana Jackson mengubah JSON menjadi objek Java?

Jawabannya: **Reflection + Custom Annotation + Dynamic Proxy (AOP)**! Setelah menyelesaikan puzzle modul ini (membuat **Mini DI Container** sendiri!), Spring Boot tidak akan lagi terasa seperti sihir misterius!

---

## 2. Konsep Inti

### A. Membuat Custom Annotation
```java
@Retention(RetentionPolicy.RUNTIME) // WAJIB RUNTIME agar bisa dibaca Reflection!
@Target({ElementType.TYPE, ElementType.FIELD, ElementType.CONSTRUCTOR})
public @interface MyService {
    String value() default "";
}
```
3 jenis `@Retention`:
- `SOURCE`: Dibuang saat compile (mis. `@Override`, Lombok).
- `CLASS`: Masuk file `.class`, tidak terbaca di runtime.
- `RUNTIME`: Tetap ada saat aplikasi berjalan dan bisa dibaca lewat Reflection (dipakai Spring, Jackson, JPA, JUnit!).

### B. Reflection API (`java.lang.reflect`)
```java
Class<?> clazz = OrderService.class;

// Cek anotasi pada class
boolean isService = clazz.isAnnotationPresent(MyService.class);

// Membaca constructor, field, method
Constructor<?> ctor = clazz.getDeclaredConstructor(OrderRepository.class);
Object instance = ctor.newInstance(repoInstance);

// Mengakses field private (perlu setAccessible(true))
for (Field field : clazz.getDeclaredFields()) {
    if (field.isAnnotationPresent(MyInject.class)) {
        field.setAccessible(true);
        field.set(instance, resolveBean(field.getType()));
    }
}
```

### C. Bagaimana `@Transactional` Bekerja? (Proxy Pattern + AOP!)
```mermaid
flowchart LR
    C["OrderController"] --> P["Spring Proxy Wrapper<br/>(JDK Dynamic Proxy / CGLIB)"]
    P --> TX1["BEGIN Transaction"]
    TX1 --> R["OrderService ASLI"]
    R --> TX2["COMMIT (atau ROLLBACK jika RuntimeException)"]
```
**Ahaa moment!** Itulah kenapa **self-invocation** di Spring gagal:
```java
@Service
public class OrderService {
    public void outer() {
        this.inner(); // ❌ memanggil `this` (objek asli), MELEWATI Proxy! @Transactional tidak jalan!
    }

    @Transactional
    public void inner() { ... }
}
```

### D. JDK Dynamic Proxy (`java.lang.reflect.Proxy`)
Memungkinkan kita membungkus interface apa pun di runtime untuk menyisipkan logging, timing, security check, atau transaksi:
```java
OrderService proxy = (OrderService) Proxy.newProxyInstance(
    OrderService.class.getClassLoader(),
    new Class<?>[]{OrderService.class},
    (p, method, args) -> {
        long start = System.nanoTime();
        try {
            return method.invoke(realTarget, args);
        } finally {
            long ms = (System.nanoTime() - start) / 1_000_000;
            System.out.println(method.getName() + " selesai dalam " + ms + " ms");
        }
    }
);
```

---

## 3. Jebakan Umum (Production Gotchas)

1. **Lupa `@Retention(RetentionPolicy.RUNTIME)`**: Default retention di Java adalah `CLASS`! Akibatnya `clazz.isAnnotationPresent(...)` selalu mengembalikan `false` tanpa error compile.
2. **Reflection itu relatif lambat & melewati type safety**: Jangan memanggil scan Reflection berulang-ulang di dalam hot loop request! Cache metadata (seperti yang dilakukan Spring saat startup!).
3. **Field Injection vs Constructor Injection**: Spring & tim senior sangat menyarankan **Constructor Injection** (`private final Repo repo;`) karena dependency wajib jelas, mudah di-unit-test tanpa Reflection/Spring context, dan mencegah `NullPointerException` / circular dependency tersembunyi!
4. **Java Module System (Java 17/21)**: `setAccessible(true)` pada class internal JDK (seperti `java.lang.String`) akan diblokir (`InaccessibleObjectException`).

---

## 4. Puzzle Pemahaman

### Puzzle 16.1 — Kenapa Anotasi Tidak Terbaca?
```java
@Target(ElementType.METHOD)
@interface AuditLog {} // Tidak ada @Retention!

// Saat runtime:
boolean found = MyService.class.getDeclaredMethod("pay").isAnnotationPresent(AuditLog.class);
System.out.println(found);
```
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Output: `false`!

Tanpa `@Retention(RetentionPolicy.RUNTIME)`, Java memakai default `RetentionPolicy.CLASS` sehingga anotasi tidak tersedia di Reflection saat runtime.
</details>

### Puzzle 16.2 — Misteri Self-Invocation `@Transactional`
Kenapa `outer()` yang memanggil `this.inner()` (`@Transactional`) di dalam class `@Service` yang sama **tidak membuka transaksi DB**?
<details>
<summary>Lihat Kunci & Pembahasan</summary>

Spring AOP membungkus bean di dalam sebuah **Proxy**. Panggilan dari luar (`controller.inner()`) melewati Proxy sehingga logika transaksi dijalankan. Panggilan dari dalam (`this.inner()`) langsung menuju objek target asli sehingga **melewati Proxy**! Solusi: pindahkan `inner()` ke bean service terpisah atau gunakan `TransactionTemplate`.
</details>

### Puzzle 16.3 — Tantangan Coding (TDD): Bangun **Mini Spring DI Container**!
Buka [MiniDiContainerPuzzle.java](../src/main/java/org/lamz/puzzles/m16_reflection/MiniDiContainerPuzzle.java) — kamu akan membuat Mini IoC/DI Container beneran yang mendukung:
- Registrasi class beranotasi `@MiniComponent`
- Singleton bean caching
- Resolusi dependency otomatis lewat **Constructor Injection** dan **`@MiniInject` field**
- Deteksi **circular dependency** (supaya tidak `StackOverflowError`!)
- Bonus: pembungkus **JDK Dynamic Proxy** untuk mengukur eksekusi method!
```powershell
.\gradlew.bat test --tests "org.lamz.puzzles.m16_reflection.MiniDiContainerPuzzleTest"
```

---

## 5. Checklist Sebelum Lanjut
- [ ] Saya paham kenapa `@Retention(RetentionPolicy.RUNTIME)` wajib untuk anotasi runtime.
- [ ] Saya bisa menjelaskan cara kerja IoC/DI Spring dan kenapa Constructor Injection lebih unggul dari Field Injection.
- [ ] Saya paham cara kerja AOP Proxy dan bug *self-invocation* pada `@Transactional`.
- [ ] Semua test di `MiniDiContainerPuzzleTest` lulus 100%.

Lanjut ke **[17-java-validation-dan-http-web.md](17-java-validation-dan-http-web.md)** →
