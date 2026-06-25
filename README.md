# CityWallet

CityWallet este o aplicație web care centralizează într-un singur loc interacțiunile digitale ale unui cetățean cu serviciile urbane. Prin intermediul unui wallet digital, utilizatorii pot gestiona abonamente de transport, bilete la evenimente și bonuri de reciclare SGR fără să folosească aplicații separate pentru fiecare serviciu.

---

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4.0.5 |
| Build | Gradle 9.4.1 |
| Web | Spring MVC + Thymeleaf (server-side rendering) |
| Persistence | Spring Data JPA + Flyway |
| Security | Spring Security 7 — form login, BCrypt, remember-me, CSRF |
| Dev DB | PostgreSQL 16 (local) |
| Test DB | H2 in-memory (PostgreSQL compatibility mode) |
| Coverage | JaCoCo (≥ 70% service-layer line coverage enforced) |

---

## Entity-relationship diagram

```mermaid
erDiagram
  APP_USER ||--|| WALLET : "are"
  WALLET ||--o{ CARD : "contine"
  CARD ||--o{ TRANZACTIE : "genereaza"
  APP_USER ||--o{ ABONAMENT : "detine"
  APP_USER ||--o{ BILET : "cumpara"
  APP_USER ||--o{ CHITANTA_SGR : "colecteaza"
  EVENIMENT ||--o{ BILET : "are"
  EVENIMENT }o--o{ TAG_EVENIMENT : "etichetat cu"
  TRANZACTIE ||--o| ABONAMENT : "plateste"
  TRANZACTIE ||--o| BILET : "plateste"
  TRANZACTIE ||--o| CHITANTA_SGR : "crediteaza"
```

Relationship summary:
- `APP_USER ↔ WALLET` — `@OneToOne`; every user has exactly one wallet.
- `WALLET → CARD` — `@OneToMany`; a wallet may hold multiple typed cards.
- `CARD → TRANZACTIE` — `@OneToMany`; each payment is recorded as a transaction.
- `APP_USER → ABONAMENT/BILET/CHITANTA_SGR` — `@OneToMany`; user owns their purchases.
- `EVENIMENT ↔ TAG_EVENIMENT` — `@ManyToMany`; events can carry multiple tags.
- `TRANZACTIE →o ABONAMENT/BILET/CHITANTA_SGR` — optional `@OneToOne`; one transaction pays for exactly one item.

---

## Layer architecture

```
domain/       ← JPA entities — DB mapping only, no logic
dto/          ← Request/Response records — what enters/exits controllers
repository/   ← Spring Data interfaces — CRUD only
service/      ← ALL business logic; @Transactional lives here
controller/   ← HTTP routing + Thymeleaf; calls service, ~5 lines per method
exception/    ← Custom exceptions + @ControllerAdvice global handler
config/       ← SecurityFilterChain, DataInitializer, AuthModelAdvice
```

JPA entities never leave the service layer — controllers receive and return DTOs.

---

## Local setup

### Prerequisites
- Java 25 (`java -version`)
- PostgreSQL 16 running locally
- Gradle wrapper included (`./gradlew`)

### Database

```sql
CREATE DATABASE citywallet_dev;
CREATE USER citywallet WITH PASSWORD 'citywallet';
GRANT ALL PRIVILEGES ON DATABASE citywallet_dev TO citywallet;
```

### Run

```bash
./gradlew bootRun          # starts at http://localhost:8080
./gradlew test             # runs all tests + JaCoCo report
./gradlew build            # compile + test + JAR
```

The app starts with the `dev` Spring profile. On first boot, `DataInitializer` seeds:

| Email | Password | Role |
|---|---|---|
| `admin@citywallet.com` | `admin123` | ADMIN |
| `user@citywallet.com` | `user123` | USER |

The `user@citywallet.com` account also gets demo data:
- **Card PAYMENT** — 1000 RON, number `4111 1111 1111 1111`, expiry 12/2028
- **Card STB** — 200 RON
- **Abonament BUS** — expirat (acum 30 zile)
- **Abonament TRAM** — activ (valabil încă 25 zile)

Six sample events are seeded, each tagged with one or more of: `Concert`, `Stand-up`, `Film`, `Gratuit`, `Festival`, `Muzică`.

### Test coverage

Tests run against H2 in-memory (`@ActiveProfiles("test")`). After `./gradlew test`, the JaCoCo HTML report is at:

```
build/reports/jacoco/test/html/index.html
```

Current service-layer line coverage: **73%** (threshold enforced: 70%).