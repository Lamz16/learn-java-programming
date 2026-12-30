# 19 — Bridge ke Spring Boot & Rencana Handover Senior (30-60-90 Hari)

> **👴 Pesan Senior Sebelum Pensiun:** Di titik ini, seluruh "sihir" Java Core sudah terbongkar. Di modul ini kita **merakit 1 fitur REST API Spring Boot lengkap dari nol sampai jalan** (supaya kamu melihat bagaimana Modul 01–18 menyatu!), lalu saya tinggalkan **rencana 30-60-90 hari** dan **daftar pertanyaan KT wajib** sebelum saya pensiun.

---

## 1. Melihat 1 Fitur Spring Boot Utuh (Dari Request Masuk sampai DB!)

```java
// 1. DTO (Modul 10 `record` + Modul 17 `@Valid`) — JANGAN expose @Entity langsung!
public record CreateOrderRequest(
    @NotBlank String sku,
    @Min(1) int qty
) {}

public record OrderResponse(Long id, String sku, int qty, String status, Instant createdAt) {}

// 2. Controller TIPIS (hanya HTTP, validasi, & status code — nol business logic!)
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) { // Constructor Injection (Modul 16)!
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest req) {
        OrderResponse created = orderService.createOrder(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}

// 3. Service (Aturan bisnis + batas @Transactional + Clock injection!)
@Service
public class OrderService {
    private final OrderRepository orderRepository; // Interface (Modul 02 & 18 DIP)
    private final Clock clock;                     // Anti-flaky test (Modul 08)

    public OrderService(OrderRepository orderRepository, Clock clock) {
        this.orderRepository = orderRepository;
        this.clock = clock;
    }

    @Transactional // AOP Proxy (Modul 16) + ACID (Modul 14)
    public OrderResponse createOrder(CreateOrderRequest req) {
        OrderEntity entity = new OrderEntity(req.sku().strip(), req.qty(), "PENDING", Instant.now(clock));
        OrderEntity saved = orderRepository.save(entity);
        return new OrderResponse(saved.getId(), saved.getSku(), saved.getQty(), saved.getStatus(), saved.getCreatedAt());
    }
}

// 4. Repository (Generics Modul 04 + Spring Data JPA)
public interface OrderRepository extends JpaRepository<OrderEntity, Long> {
    List<OrderEntity> findByStatusOrderByCreatedAtDesc(String status);
}
```
Lihat bagaimana **semua 18 modul sebelumnya langsung menyatu** dalam ~40 baris kode kantor yang nyata!

---

## 2. Rencana Pengambilalihan 30–60–90 Hari

### Hari 1–30: *Read, Run, Trace, Small Safe PRs*
- [ ] Jalankan seluruh service utama di laptop lokal (Docker Compose PostgreSQL/Redis/Kafka) dan jalankan test suite-nya.
- [ ] Trace 1 request kritis (mis. `POST /checkout`) dari Gateway → Controller → Service → DB → Webhook/Queue.
- [ ] Selesaikan 3–5 tiket kecil (tambah validasi, perbaiki bug kecil + regression test, rapikan log).
- [ ] Shadowing minimal 1x deploy staging/prod & 1x sesi debugging log/Grafana bersama senior.

### Hari 31–60: *Own Features End-to-End & Shadow On-Call*
- [ ] Kerjakan 1 fitur utuh: desain API → migrasi Flyway → kode → unit + integration test → deploy → pantau metrik.
- [ ] Kuasai top 5 insiden & runbook di [Modul 22](22-security-resilience-dan-oncall-runbook.md).
- [ ] Ikut *shadow on-call* bersama senior.

### Hari 61–90: *Full Ownership*
- [ ] Pimpin 1 deployment penuh + verifikasi 4 Golden Signals (`latency p95/p99`, `traffic`, `5xx`, `HikariCP pending`).
- [ ] Tutup minimal 1 utang teknis (N+1 query, missing index, missing HTTP timeout, atau regression test).

---

## 3. Pertanyaan Wajib Saat Sesi Knowledge Transfer (KT)
- [ ] Mana 3 endpoint paling kritis terhadap uang/revenue?
- [ ] Di mana *source of truth* saldo/order/stok & apakah ada job rekonsiliasi harian?
- [ ] Integrasi eksternal mana yang paling sering lemot/down, dan bagaimana fallback-nya?
- [ ] Bagian kode mana yang "sensitif / jangan diubah sembarangan" dan kenapa?
- [ ] Di mana seluruh secret/Vault, Grafana, Loki/Kibana, PagerDuty, & **pastikan akses kamu aktif sebelum hari terakhir senior!**
- [ ] Bagaimana **prosedur rollback cepat** jika deploy bermasalah (image Docker & migrasi Flyway)?
- [ ] Siapa PIC eskalasi (vendor payment, DevOps/SRE, DBA, Product Owner)?

---

## 4. Lanjut ke 3 Field Manual Produksi
- **[20 — Spring Boot Core, Konfigurasi & Lifecycle](20-spring-boot-core-dan-konfigurasi.md)**
- **[21 — REST API, JPA/Hibernate Internals & SQL Tuning](21-rest-api-jpa-hibernate-dan-sql.md)**
- **[22 — Spring Security, Resilience & On-Call Runbook](22-security-resilience-dan-oncall-runbook.md)**
