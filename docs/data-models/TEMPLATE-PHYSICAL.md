# [PDM] <Domain / Module> Physical Data Model

> **Status:** `Draft` | `In Review` | `Active`
> **Stores Covered:** `PostgreSQL 15` / `Redis 7`
> **Linked Logical Model:** [Logical Data Model](./<module>-logical.md)
> **Source Entities:** `backend/src/main/java/com/reForm/backend/<module>/entity/`

---

## 1. Diagrams (`/diagram-design`)
- **Physical Database Schema Diagram:** [Physical Schema](../diagrams/<module>-pdm.html)
<!-- Optional if exported as image: ![Physical Schema](../diagrams/<module>-pdm.png) -->

---

## 2. PostgreSQL Tables

### Table: `<table_name>`
| Column | PostgreSQL Type | Nullable | Default / Constraint | Notes |
| :--- | :--- | :--- | :--- | :--- |
| `id` | `uuid` | `NO` | `PRIMARY KEY` | Generated in `BaseEntity` |
| `created_at` | `timestamp(6)` | `NO` | — | JPA `@PrePersist` |
| ... | `jsonb` | `YES` | — | Polymorphic JSON schema below |

- **Indexes:** `idx_... (col)` — reason (query pattern served)
- **Foreign Keys:** `fk_... REFERENCES ...` (intra-module only)

### JSONB Column Schemas (if applicable)
Document exact discriminated JSONB structure (e.g., `forms.blocks` using `"type"` + `"staticType"`, or `submission.answers` / `submission.transcript`).

## 3. Redis Key Space & TTLs (if applicable)
| Key Pattern | Redis Structure | TTL | Owner Service | Purpose |
| :--- | :--- | :--- | :--- | :--- |
| `rate-limit:{role}:{clientKey}` | Bucket4j CAS (`byte[]`) | `10m` after write | `RateLimitServiceImpl` | Token bucket rate limit |
| `sess:{sessionId}:...` | Hash / List / String | `...` | `SessionStateAgent` | Active session memory |

## 4. Migration, Performance & Backup Notes
- **Liquibase Changelog:** `backend/src/main/resources/db/changelog/changes/<NNN>-<slug>.sql` (registered in `db.changelog-master.yaml`); Hibernate runs with `ddl-auto: validate`
- Query hotspots, JSONB GIN index candidates, and volume growth expectations

---

## 5. Which `/diagram-design` Diagrams to Draw
Use [`/diagram-design`](https://github.com/cathrynlavery/diagram-design) and save `.html` files to `docs/diagrams/`:
- **Tables, SQL types, PK/FK, and indexes** -> **`database-schema`** (or **`er`**)

## 6. How to Ask for Review
1. Cross-check every column/index against the JPA `@Entity` / `@Table` annotations, Liquibase changelog (`db/changelog/changes/`), and Redis services.
2. Open a PR with title `docs(data-model): <module> physical model` and tag **Backend Owner** and **DBA / Infra Reviewer**:
   - *Do indexes cover our query patterns and workspace isolation filters (`workspace_id`)?*
   - *Are Liquibase changesets, JSONB schemas, and Redis TTLs safe and backward-compatible for existing data?*
