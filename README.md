<h1 align="center">
  🏠 Nestify
</h1>

<h4 align="center">Ev arkadaşlarının hayatını kolaylaştıran tam kapsamlı ev yönetim platformu.</h4>

<p align="center">
  <a href="https://nestify.hamdiyecicek.tech" target="_blank">
    <img src="https://img.shields.io/badge/Canlı%20Demo-nestify.hamdiyecicek.tech-6D28D9?style=for-the-badge&logo=vercel&logoColor=white" alt="Canlı Demo">
  </a>
  &nbsp;
  <img src="https://img.shields.io/badge/Spring%20Boot-4.1.0-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot">
  &nbsp;
  <img src="https://img.shields.io/badge/PostgreSQL-16-336791?style=for-the-badge&logo=postgresql&logoColor=white" alt="PostgreSQL">
  &nbsp;
  <img src="https://img.shields.io/badge/Redis-7-DC382D?style=for-the-badge&logo=redis&logoColor=white" alt="Redis">
  &nbsp;
  <img src="https://img.shields.io/badge/Flyway-Migrations-CC0200?style=for-the-badge&logo=flyway&logoColor=white" alt="Flyway">
  &nbsp;
  <img src="https://img.shields.io/badge/React-19-61DAFB?style=for-the-badge&logo=react&logoColor=black" alt="React">
  &nbsp;
  <img src="https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white" alt="Docker">
</p>

<p align="center">
  <a href="#-hakkında">Hakkında</a> •
  <a href="#-özellikler">Özellikler</a> •
  <a href="#-teknoloji-yığını">Teknoloji Yığını</a> •
  <a href="#-mimari">Mimari</a> •
  <a href="#-başlarken">Başlarken</a> •
  <a href="#-api-dokümantasyonu">API Dökümanı</a> •
  <a href="#-testler">Testler</a> •
  <a href="#-cicd-pipeline">CI/CD</a>
</p>

---

## 🎯 Hakkında

**Nestify**, birlikte ev paylaşan kişiler için geliştirilmiş, üretim (production) standartlarına uygun bir full-stack web uygulamasıdır. Ortak giderlerden etkinlik takvimine, ev ihtiyaçlarından rol tabanlı üye yönetimine kadar her şeyi tek bir temiz arayüzde yönetmenizi sağlar.

> **Neden bu projeyi yaptım:** Tutorial projelerinin ötesine geçmek; katmanlı mimari, merkezi hata yönetimi, IDOR koruması, Redis önbellekleme, Flyway şema versiyonlama, birim testler ve otomatik CI/CD pipeline'ına kadar gerçek dünyaya ait bir uygulamayı uçtan uca tasarlayıp canlıya alabildiğimi göstermek istedim.

**Canlı Demo → [nestify.hamdiyecicek.tech](https://nestify.hamdiyecicek.tech)**

---

## ✨ Özellikler

| Alan | Ne Yapar |
|------|----------|
| 🏠 **Ev Yönetimi** | Ev oluşturma, benzersiz davet kodu üretme, sadece üye olunan evleri listeleme ve güncelleme |
| 👥 **Üye Sistemi** | Üye davet etme/çıkarma, `ADMIN` / `MEMBER` rolü atama, son admin koruma kuralı |
| 🔑 **Davet Kodları** | `HOUSE-XXXXXX` formatında paylaşılabilir kodlarla anında eve katılım |
| 📅 **Etkinlik Takvimi** | Renkli kategorilerle tam CRUD destekli ev takvimi |
| 🛒 **Ev İhtiyaçları** | `PENDING` / `COMPLETED` statüsüyle ortak alışveriş ve görev listesi takibi |
| 💳 **İşlemler (Bütçe)** | Kategorili gelir/gider kaydı ve takibi |
| 🔐 **Güvenlik & IDOR Koruması** | Stateless JWT kimlik doğrulama, BCrypt parola şifreleme, Spring Security, `@AuthenticationPrincipal` tabanlı IDOR koruması, CORS yapılandırması |
| 🛡️ **Merkezi Hata Yönetimi** | `@RestControllerAdvice` (`GlobalExceptionHandler`), özel exception hiyerarşisi (`400`, `401`, `403`, `404`, `409`, `500`) ve standart `ApiErrorResponseDto` |
| ⚡ **Önbellekleme (Caching)** | Redis ile kullanıcı bazlı ev listesi önbellekleme (`@Cacheable` / `@CacheEvict`, 10 dk TTL, JSON serileştirme) |
| 🗄️ **Veritabanı Migration** | Flyway ile versiyonlu şema yönetimi (`V1__init_schema.sql`), foreign key indeksleri ve Hibernate `ddl-auto=validate` |
| 📖 **API Dokümantasyonu** | SpringDoc OpenAPI ile etkileşimli Swagger UI |

---

## 🛠 Teknoloji Yığını

### Backend
| Teknoloji | Versiyon | Amaç |
|-----------|----------|------|
| Java | 17 | Programlama dili |
| Spring Boot | 4.1.0 | Uygulama çatısı |
| Spring Security | — | Kimlik doğrulama ve yetkilendirme |
| JJWT (Java JWT) | 0.13.0 | Stateless JWT token üretimi ve doğrulaması |
| Spring Data JPA & Hibernate | 7.4.5 | ORM, `JOIN FETCH` sorgu optimizasyonu, `@Transactional` yönetimi |
| PostgreSQL | 16 | İlişkisel veritabanı |
| Flyway | — | Veritabanı şema versiyonlama (`ddl-auto=validate`) |
| Redis & Spring Cache | 7 | Dağıtık önbellekleme (`@Cacheable`, `@CacheEvict`) |
| Lombok | — | Tekrarlayan kod azaltma ve `@Slf4j` loglama |
| SpringDoc OpenAPI | 2.5.0 | Swagger UI / API dökümanı |
| JUnit 5 + Mockito | — | İzole birim testleri (46 test) |

### Frontend
| Teknoloji | Versiyon | Amaç |
|-----------|----------|------|
| React | 19 | UI kütüphanesi |
| Vite | 8 | Build aracı ve geliştirme sunucusu |
| React Router | 7 | İstemci taraflı yönlendirme |
| Axios | 1.19 | HTTP istemcisi ve JWT interceptor |
| Vanilla CSS | — | Stil (framework şişkinliği yok) |

### Altyapı
| Teknoloji | Amaç |
|-----------|------|
| Docker + Docker Compose | Konteynerize yerel geliştirme ortamı (PostgreSQL + Redis + Backend + Frontend) |
| GitHub Actions | CI/CD pipeline (değişiklik tespiti → test → Docker build → GHCR → VPS deploy) |
| GHCR (GitHub Container Registry) | Docker imaj depolama |
| VPS (SSH deploy) | Üretim sunucusu (`nestify-net` Docker ağı) |

---

## 🏗 Mimari

Backend, sorumlulukların net biçimde ayrıldığı katmanlı bir mimari üzerine inşa edilmiştir:

```
src/main/
├── java/com/nestify/
│   ├── api/              # REST Controller'lar (HTTP katmanı)
│   ├── business/         # Servis arayüzleri + implementasyonlar (Manager deseni, @Transactional, @Cacheable/@CacheEvict)
│   ├── dataAccess/       # Spring Data JPA Repository'leri (JOIN FETCH sorguları)
│   ├── dataTransferObject/
│   │   ├── request/      # @Valid doğrulamalı gelen istek DTO'ları
│   │   └── response/     # Giden yanıt DTO'ları ve standart ApiErrorResponseDto
│   ├── entities/         # JPA Entity sınıfları ve enum'lar
│   ├── mapper/           # Entity ↔ DTO dönüşümleri
│   ├── helpers/          # Ortak yardımcı servisler (getUserOrThrow, getHouseOrThrow…)
│   ├── policies/         # İş kuralı doğrulayıcılar (rol kontrolleri, IDOR ve üyelik güvenceleri)
│   └── core/
│       ├── SecurityConfig.java, JwtService.java, JwtAuthenticationFilter.java, UserPrincipal.java
│       ├── RedisCacheConfig.java   # TTL ve JSON serileştirme yapılandırması
│       └── exception/              # GlobalExceptionHandler (@RestControllerAdvice) ve özel Exception sınıfları
└── resources/
    └── db/migration/
        └── V1__init_schema.sql     # Flyway başlangıç şeması ve FK indeksleri
```

### Temel Tasarım Kararları

- **Merkezi Hata Yönetimi (`@RestControllerAdvice`)** — Tüm iş kuralı, yetki, çakışma ve validasyon hataları `ResourceNotFoundException` (`404`), `ForbiddenOperationException` (`403`), `DuplicateResourceException` (`409`), `BusinessRuleException` (`400`) ve `UnauthorizedException` (`401`) üzerinden yakalanarak tek tip `ApiErrorResponseDto` JSON formatında dönülür.
- **Policy Nesneleri & IDOR Koruması** — *"Sadece ADMIN üye çıkarabilir"*, *"Son admin evden ayrılamaz"* ve sahiplik/üyelik kontrolleri ayrı `*Policy` sınıflarında tutulur; tüm uç noktalarda kimlik bilgisi yalnızca JWT'den (`@AuthenticationPrincipal`) okunur.
- **Redis Önbellekleme (Cache-Aside)** — Kullanıcının ev listesi (`getHouses`) `userHouses::userId` anahtarıyla 10 dk TTL ile Redis'te önbelleklenir; ev/üyelik değişikliklerinde `@CacheEvict` ile tutarlılık korunur.
- **Flyway & `ddl-auto=validate`** — Üretimde veri kaybı riskini önlemek için şema değişiklikleri Flyway SQL migration'ları ile versiyonlanır; Hibernate açılışta şemayı yalnızca doğrular.
- **Helper Servisler & DTO Deseni** — Controller'lar entity'leri hiçbir zaman doğrudan dışarı açmaz; tekrarlayan `findById / orElseThrow` kalıpları `*ServiceHelper` sınıflarında merkezileştirilmiştir.

---

## 🚀 Başlarken

### Gereksinimler
- Docker & Docker Compose

### Docker Compose ile Çalıştır (Önerilen)

```bash
git clone https://github.com/hamdiyekaya/nestify.git
cd nestify

# Tüm servisleri başlat (PostgreSQL + Redis + Backend + Frontend)
docker compose up --build
```

| Servis | URL |
|--------|-----|
| Frontend | http://localhost |
| Backend API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| PostgreSQL | localhost:5432 |
| Redis | localhost:6379 |

### Yerel Geliştirme Ortamı

**Backend:**
```bash
# Java 17, çalışan PostgreSQL ve Redis gerektirir
./mvnw spring-boot:run
```

**Frontend:**
```bash
cd frontend
npm install
npm run dev      # http://localhost:5173 adresinde başlar
```

---

## 📖 API Dokümantasyonu

Etkileşimli Swagger UI şu adreste mevcuttur:

```
http://localhost:8080/swagger-ui.html
```

Temel endpoint grupları:

| Endpoint | Metot | Açıklama |
|----------|-------|----------|
| `/api/v1/auth/login` | `POST` | Kullanıcı girişi (JWT Access Token döner) |
| `/api/v1/users` | `POST` | Yeni kullanıcı kaydı |
| `/api/v1/users` | `GET` | Sayfalamalı ve sıralamalı kullanıcı listesi |
| `/api/v1/houses` | `GET / POST` | Kullanıcının evlerini listeleme (Redis önbellekli) ve yeni ev oluşturma |
| `/api/v1/houses/{id}` | `GET / PUT / DELETE` | Ev detay, güncelleme ve silme (Üyelik/Admin ve IDOR korumalı) |
| `/api/v1/houses/{houseId}/members` | `GET / POST` | Ev üyelerini listeleme ve yeni üye ekleme |
| `/api/v1/houses/{houseId}/members/join` | `POST` | Davet koduyla eve katılma |
| `/api/v1/houses/{houseId}/members/{userId}` | `DELETE` | Evden üye çıkarma (Yetki ve son admin kontrollü) |
| `/api/v1/houses/{houseId}/members/{userId}/role` | `PATCH` | Üye rolünü değiştirme (`ADMIN` / `MEMBER`) |
| `/api/v1/houses/{houseId}/events` | `GET / POST` | Eve ait etkinlikleri listeleme ve oluşturma |
| `/api/v1/houses/{houseId}/events/{eventId}` | `PUT / DELETE` | Etkinlik güncelleme ve silme (IDOR korumalı) |
| `/api/v1/houses/{houseId}/event-categories` | `GET / POST` | Renkli etkinlik kategorileri yönetimi |
| `/api/v1/houses/{houseId}/house-needs` | `GET / POST` | Ortak alışveriş ve ihtiyaç listesi takibi |
| `/api/v1/houses/{houseId}/transactions` | `GET / POST` | Gelir / gider işlemleri ve bütçe takibi |

---

## 🧪 Testler

Birim testler, iş kurallarını ve servis katmanı akışlarını tam bağımlılık izolasyonuyla kapsayan **JUnit 5** ve **Mockito** kullanılarak yazılmıştır (**46 birim testi**):

```bash
./mvnw test
```

Test kapsamı:
- **`HouseManagerTest` (24 test)** — Ev oluşturma, listeleme, IDOR korumalı detay/üye sorgulama, güncelleme, silme, davet koduyla katılım, üye ekleme/çıkarma ve rol değiştirme akışları (`verify`, `verifyNoInteractions`, `doThrow`).
- **`HousePolicyTest` (19 test)** — Admin yetki kontrolü, üyelik ve çakışma doğrulamaları, son admin kısıtı, kendi kendini çıkarma (`self-removal`) ve ev silme iş kuralları.
- **`UserServiceTest` (3 test)** — Kullanıcı kaydı ve ID ile sorgulama izolasyon testleri.

---

## 🔄 CI/CD Pipeline

Proje, `main` branch'ine her push'ta tetiklenen tam otomatik bir GitHub Actions pipeline'ına sahiptir:

```
main'e push
     │
     ├── değişiklik-tespiti       ← Akıllı: yalnızca değişen tarafı yeniden derler
     │       ├── backend?  ──── backend-derle  (mvn test → Docker build → GHCR push)
     │       └── frontend? ──── frontend-derle (Docker build → GHCR push)
     │
     └── deploy                   ← VPS'e SSH bağlantısı, yeni imajları çek, konteynerleri yeniden başlat
```

**Pipeline öne çıkan özellikler:**
- 🔍 **Değişiklik tespiti** — `dorny/paths-filter` sayesinde yalnızca frontend değiştiyse backend imajı yeniden derlenmez; tersi de geçerlidir.
- ✅ **Her deploy'dan önce testler çalışır** — Registry'ye imaj yayınlanmadan önce `mvn test` (46 test) başarıyla geçmek zorundadır.
- 🐳 **GHCR'a imaj yayını** — Docker imajları GitHub Container Registry'de depolanır.
- 🔒 **VPS Docker Ağı** — PostgreSQL (`nestify-db`), Redis (`nestify-redis`), Backend ve Frontend izole `nestify-net` ağı üzerinde çalışır.

---

## 📬 İletişim

**Hamdiye Çiçek** — [nestify.hamdiyecicek.tech](https://nestify.hamdiyecicek.tech)

> *Bu proje; katmanlı mimari, güvenlik (JWT & IDOR), merkezi hata yönetimi, Redis önbellekleme, Flyway migration, birim testleri ve otomatik CI/CD süreçleriyle gerçek dünyaya ait backend/full-stack mühendislik becerilerimi sergilemek amacıyla geliştirilmiştir.*
