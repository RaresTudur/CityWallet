---
name: spring-from-mmd
description: Generate Spring Boot database classes (JPA entities, Spring Data repositories, Flyway SQL migration) by reading a Mermaid ERD (.mmd) file. Trigger this skill whenever the user asks to generate entities, generate classes from the diagram, scaffold the database layer, regenerate from the ERD, or says anything like "generate from mmd", "create the entities", "generate the DB classes", "scaffold from the diagram". Also trigger when the user modifies citywallet_erd.mmd and wants the code updated to match.
---

# Generate Spring DB Classes from Mermaid ERD

Read the `.mmd` file, parse it completely, then generate all three layers in order:
**JPA entities → Spring Data repositories → Flyway migration SQL.**

Always read the actual `.mmd` file from disk — never work from memory or assumptions about its content.

---

## Step 1 — Parse the ERD

Read the `.mmd` file. Extract two lists:

**Entities** — for each, capture:
- Name (e.g. `APP_USER`)
- Fields: `(fieldName, mmdType, constraint)` where constraint is `PK`, `FK`, or empty

**Relationships** — for each line after the entity blocks, capture:
- Left entity, symbol, right entity, label
- Symbols: `||--||` = OneToOne · `||--o{` = OneToMany · `}o--o{` = ManyToMany · `||--o|` = OneToOne optional

---

## Step 2 — Apply these mappings before generating anything

**Naming:**

| ERD name (e.g.) | Java class | Table name |
|-----------------|-----------|------------|
| `APP_USER`      | `AppUser` | `app_user` |
| `TAG_EVENIMENT` | `TagEveniment` | `tag_eveniment` |
| Any `SNAKE_CASE` | `PascalCase` | `snake_case` |

ERD field `snake_case` → Java `camelCase` · SQL column stays `snake_case`.

**Types:**

| MMD      | Java type       | SQL type (PostgreSQL) |
|----------|-----------------|-----------------------|
| `uuid`   | `UUID`          | `UUID`                |
| `string` | `String`        | `VARCHAR(255)`        |
| `decimal`| `BigDecimal`    | `NUMERIC(19,4)`       |
| `timestamp` | `LocalDateTime` | `TIMESTAMP`        |
| `date`   | `LocalDate`     | `DATE`                |
| `int`    | `Integer`       | `INTEGER`             |

**FK fields in the ERD are not scalar fields** — they become JPA relationship annotations (see Step 3).
Do not generate a plain `UUID` field for a FK column; the column is implied by `@JoinColumn`.

---

## Step 3 — Generate JPA entities

**Package:** `com.citywallet.citywallet.domain`
**Path:** `src/main/java/com/citywallet/citywallet/domain/`

Template for every entity:

```java
package com.citywallet.citywallet.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
// add only the imports actually used

@Entity
@Table(name = "table_name")
@Getter
@Setter
public class ClassName {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    // scalar fields here (@Column for each)

    // relationship fields here (see rules below)
}
```

**Relationship rules — which side gets what:**

The entity whose ERD entry has the `FK` column is the **owning side** and gets `@JoinColumn`.
The other entity is the **inverse side** and gets `mappedBy`.

```java
// Owning side (has the FK column in DB):
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "other_id", nullable = false)
private OtherEntity otherEntity;

// Inverse side (no FK column):
@OneToMany(mappedBy = "thisEntity", cascade = CascadeType.ALL, orphanRemoval = true)
private List<OtherEntity> otherEntities = new ArrayList<>();

// OneToOne — owning side (has FK):
@OneToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "other_id", unique = true, nullable = false)
private OtherEntity otherEntity;

// OneToOne — inverse side:
@OneToOne(mappedBy = "thisEntity", fetch = FetchType.LAZY)
private OtherEntity otherEntity;

// ManyToMany — owning side:
@ManyToMany
@JoinTable(
    name = "join_table_name",
    joinColumns = @JoinColumn(name = "this_id"),
    inverseJoinColumns = @JoinColumn(name = "other_id")
)
private List<OtherEntity> others = new ArrayList<>();

// ManyToMany — inverse side:
@ManyToMany(mappedBy = "fieldNameOnOwningSide")
private List<ThisEntity> these = new ArrayList<>();
```

Optional FK (`||--o|` in ERD) → `@JoinColumn` without `nullable = false`.

---

## Step 4 — Generate Spring Data repositories

**Package:** `com.citywallet.citywallet.repository`
**Path:** `src/main/java/com/citywallet/citywallet/repository/`

One interface per entity. Add one or two domain-relevant finder methods based on what FK relationships exist (e.g. `findByAppUserId`, `findByWalletId`). Keep it minimal — repositories grow as features need them.

```java
package com.citywallet.citywallet.repository;

import com.citywallet.citywallet.domain.ClassName;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ClassNameRepository extends JpaRepository<ClassName, UUID> {
    // example: List<Tranzactie> findByWalletIdOrderByCreatedAtDesc(UUID walletId);
}
```

---

## Step 5 — Generate Flyway migration

**Path:** `src/main/resources/db/migration/V1__init_schema.sql`

If `V1__init_schema.sql` already exists, check whether it matches the current ERD. If it does, skip. If the ERD changed, create `V2__<short_description>.sql` for the delta — never edit a Vx file that has already run.

Generate `CREATE TABLE` statements in dependency order (no-FK tables first):

```sql
CREATE TABLE table_name (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    -- scalar columns
    -- FK columns: other_id UUID [NOT NULL] REFERENCES other_table(id),
    -- unique constraints for OneToOne FKs
);
```

For ManyToMany, generate the join table:
```sql
CREATE TABLE join_table (
    left_id  UUID NOT NULL REFERENCES left_table(id),
    right_id UUID NOT NULL REFERENCES right_table(id),
    PRIMARY KEY (left_id, right_id)
);
```

---

## Step 6 — Report what was generated

After writing all files, print a summary:

```
Generated:
  domain/          EntityA.java, EntityB.java, ...
  repository/      EntityARepository.java, ...
  db/migration/    V1__init_schema.sql  (or V2__... if updating)

Compile check: run ./gradlew compileJava to verify.
```

If any relationship was ambiguous (e.g. unclear which side owns the FK), state the assumption made so the user can correct it.
