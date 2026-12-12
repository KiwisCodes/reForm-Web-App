# AGENTS.md — AI Coding Agent Operating Manual (`reForm-Web-App`)

This document is the authoritative operating guide for AI coding agents, harnesses, and automated tools working in this repository. Follow every architectural invariant, playbook, and verification command below.

---

## 1. Project Snapshot & Stack

- **Backend (`backend/`)**: Java 21 (bytecode target), **Spring Boot 4.1.0**, **Spring Modulith 2.1.3**, Spring Security (stateless JWT), Spring Data JPA (Hibernate + PostgreSQL 15 JSONB), **Liquibase** (`ddl-auto: validate`), Redis 7 (Lettuce + Bucket4j), Spring WebSocket + WebFlux (`WebClient`), MapStruct, Lombok, Springdoc OpenAPI.
- **Frontend (`frontend/`)**: **Angular 21 LTS** (standalone, zoneless), TypeScript 5.9 (strict + `strictTemplates`), SCSS layered cascade (`@layer reset, base, theme, components, utilities`), Vitest, ESLint (`angular-eslint`), Prettier.
- **Infrastructure**: Docker Compose (`backend/docker-compose.yml`) running PostgreSQL 15 (`localhost:5432/reform_db`) and Redis 7 (`localhost:6379`).
- **Docs (`docs/`)**: Markdown specs, nested `planning/` hierarchy, auto-generated `docs/architecture/openapi.json`, and `/diagram-design` HTML diagrams.

---

## 2. Repository & Module Map

```text
reForm-Web-App/
├── .env.example                               # Local env var template (copy to .env; never commit .env)
├── .gitignore                                 # Ignores .env, .idea/, node_modules/, target/, logs/
├── AGENTS.md                                  # You are here
├── README.md                                  # Quick start & stack overview
├── scripts/
│   ├── start_dev_containers.sh                # up | down | reset | status | logs (Postgres + Redis)
│   └── run_all_tests.sh                       # Unified test runner script
├── docs/
│   ├── README.md                              # Docs index, traceability, & /diagram-design matrix
│   ├── MAINTENANCE_GUIDE.md                   # Pre-flight local setup checklist & troubleshooting
│   ├── PROGRAMMING_GUIDELINES.md              # Human developer handbook (clean code & branching)
│   ├── planning/                              # RM-000000 -> FEAT-000000 -> US-000000 -> TASK-000000 (+ INDEX.md & _templates/)
│   ├── analysis/                              # Detail analysis (+ TEMPLATE.md)
│   ├── architecture/                          # ADRs, design/interface templates, & openapi.json
│   ├── data-models/                           # Logical (LDM) & Physical (PDM) templates
│   ├── diagrams/                              # Self-contained .html (and optional .png/.svg) diagrams
│   └── knowledge/                             # Engineering guides (pth/, tdt/)
├── backend/
│   ├── pom.xml                                # Spring Boot 4.1, Modulith 2.1, Liquibase, springdoc plugin
│   ├── docker-compose.yml                     # Postgres 15 & Redis 7
│   └── src/
│       ├── main/java/com/reForm/backend/
│       │   ├── core/        (OPEN module)     # BaseEntity, JsonbConverter, AuthenticatedUser, exceptions, Bucket4j rate limit
│       │   ├── user/                          # Users, workspaces; exports user.port, user.dto
│       │   ├── form/                          # Forms, polymorphic AbstractBlock, AI profiles; exports form.port, form.dto
│       │   ├── submission/                    # Submission validation & queries; exports submission.port, submission.dto
│       │   ├── auth/                          # SecurityConfig, JWT, WorkspaceSecurity, FormSecurity; exports auth.port
│       │   ├── ai/                            # VoiceSyncWSHandler, real & @Profile("mock") adapters, agents, tools; exports ai.port, ai.event
│       │   └── config/                        # AsyncConfig, OpenApiConfig
│       ├── main/resources/
│       │   ├── application.yml                # Default config (ddl-auto: validate, Liquibase enabled)
│       │   ├── application-mock.yml           # Mock profile placeholder keys
│       │   ├── logback-spring.xml             # Per-session MDC logging
│       │   └── db/changelog/
│       │       ├── db.changelog-master.yaml   # Master changelog
│       │       └── changes/                   # Forward-only SQL migrations (001-initial-schema.sql, ...)
│       └── test/java/com/reForm/backend/
│           ├── ModuleArchitectureTests.java   # Spring Modulith boundary enforcement
│           ├── MockProfileContextTests.java   # Full Spring boot check under @ActiveProfiles("mock")
│           └── ...
└── frontend/
    ├── angular.json, package.json, proxy.conf.json
    ├── tsconfig.json                          # Path aliases: @app/*, @core/*, @shared/*, @features/*, @env/*
    ├── eslint.config.js                       # app-* component/directive selectors + template accessibility
    └── src/
        ├── environments/                      # apiBaseUrl: '/api', wsBaseUrl: '/ws'
        ├── styles/                            # _layers.scss, _reset.scss, _tokens.scss, _utilities.scss
        └── app/
            ├── app.config.ts, app.routes.ts
            ├── core/                          # Auth guard/interceptor, error interceptor, config, models, layout
            ├── shared/                        # Reusable UI components, directives, pipes, utils
            └── features/                      # Lazy routes: auth, workspace, form-builder, form-runner, submissions
```

---

## 3. Essential Commands & Scripts

Run from the repository root unless noted:

```bash
# 1. Start / manage local Postgres 15 & Redis 7 containers
./scripts/start_dev_containers.sh up          # Start and wait for healthchecks
./scripts/start_dev_containers.sh status      # Check container status
./scripts/start_dev_containers.sh down        # Stop (keep volumes)
./scripts/start_dev_containers.sh reset       # Stop & wipe DB/Redis volumes

# 2. Backend — run locally WITHOUT API keys (mock AI & voice adapters)
cd backend && SPRING_PROFILES_ACTIVE=mock ./mvnw spring-boot:run

# 3. Backend — run tests (always run ModuleArchitectureTests after structural changes)
cd backend && ./mvnw test
cd backend && ./mvnw test -Dtest=ModuleArchitectureTests,MockProfileContextTests,MockAiAdaptersTest

# 4. Backend — regenerate docs/architecture/openapi.json automatically (boots mock profile on :18080)
cd backend && ./mvnw verify -DskipTests
# Or full verify with tests:
cd backend && ./mvnw verify

# 5. Frontend — dev server & verification
cd frontend && npm install
cd frontend && npm start                      # http://localhost:4200 (proxies /api & /ws -> :8080)
cd frontend && npm test                       # Vitest unit tests (single run)
cd frontend && npm run lint                   # ESLint (TS + HTML accessibility)
cd frontend && npm run typecheck              # Strict tsc --noEmit
cd frontend && npm run build                  # Production build check
```

> **Known pre-existing test note:** `SessionContextServiceToolDeclarationTest.testEndSessionToolDeclaration` has a pre-existing mismatch (it checks `"name"` on top-level entries while `SessionContextService.buildToolDeclarations` returns Gemini's `{"functionDeclarations": [...]}` wrapper). Do not mask or skip it; mention it accurately if running the full `./mvnw test` suite, unless explicitly asked to fix it.

---

## 4. Non-Negotiable Architectural Invariants

1. **Spring Modulith Boundaries (`ModuleArchitectureTests`)**
   - `core` is `@ApplicationModule(type = OPEN)`. It must NEVER import from `ai`, `auth`, `form`, `submission`, or `user`.
   - Domain modules (`user`, `form`, `submission`, `auth`, `ai`) expose **only** packages annotated with `@NamedInterface` (`port`, `dto`, `event`).
   - **Never** import another module's `repository`, `entity`, `service`, `controller`, or `mapper`. Always communicate via `*.port` interfaces, `*.dto` records, or Spring events.
   - **Zero circular dependencies.** Current DAG direction:
     - `user -> core`
     - `form -> core`
     - `submission -> core, form`
     - `auth -> core, user, form`
     - `ai -> core, auth, form`
2. **Liquibase + `ddl-auto: validate`**
   - Hibernate does NOT create or alter tables (`spring.jpa.hibernate.ddl-auto: validate`).
   - Every schema change MUST include a new numbered SQL changeset in `backend/src/main/resources/db/changelog/changes/` included from `db.changelog-master.yaml`.
   - **Never** modify an already-applied changeset file; add a new forward migration instead.
3. **Keyless `mock` Profile Parity**
   - Every external paid/API-key dependency (Gemini, Deepgram, Cartesia, future Stripe/webhooks) MUST have a `@Profile("!mock")` real implementation and a `@Profile("mock")` fake implementation behind a `port` interface so `SPRING_PROFILES_ACTIVE=mock` and `MockProfileContextTests` work with zero secrets.
4. **Jackson 3 vs. Jackson 2 Annotations (Spring Boot 4 Trap)**
   - Spring Boot 4 uses **Jackson 3** (`tools.jackson.databind.ObjectMapper`, `tools.jackson.databind.JsonNode`, `tools.jackson.databind.annotation.JsonDeserialize`).
   - Structural annotations (`@JsonTypeInfo`, `@JsonSubTypes`, `@JsonIgnoreProperties`) still come from `com.fasterxml.jackson.annotation.*`.
   - `spring.jackson.property-naming-strategy: LOWER_CAMEL_CASE` is explicitly configured in `application.yml` to prevent Jackson 3 snake_case drift.
5. **Security & Multi-Tenancy**
   - Extract authenticated user ID via `@AuthenticationPrincipal AuthenticatedUser` (`com.reForm.backend.core.security.AuthenticatedUser`), NEVER via `@RequestParam` or `auth.service.CustomerUserDetails`.
   - Enforce access with `@PreAuthorize("@workspaceSecurity...")` or `@PreAuthorize("@formSecurity...")`, and always scope form/submission queries by `workspaceId`.
6. **Non-Blocking Real-Time WebSockets**
   - Wrap outbound/inbound WebSocket writes with `WebSocketSessionUtils.wrapSafeSession(...)`.
   - Never run slow PostgreSQL queries or blocking HTTP calls on the live audio frame thread — publish Spring events consumed by `@Async` listeners (`LayoutAgent`, `SessionStateAgent`).

---

## 5. Feature-Type Playbooks

### Playbook A: Adding or Updating Data Models
1. **Plan & Document**: Update/create Logical & Physical docs in `docs/data-models/` (using `TEMPLATE-LOGICAL.md` & `TEMPLATE-PHYSICAL.md`) if introducing tables or major schema changes.
2. **Write Liquibase Migration**:
   - Create `backend/src/main/resources/db/changelog/changes/<NNN>-<short-description>.sql` starting with `--liquibase formatted sql` and `--changeset <author>:<id>`.
   - Register it in `backend/src/main/resources/db/changelog/db.changelog-master.yaml`.
   - Keep foreign keys **intra-module only**; cross-module links store bare `UUID` columns (e.g., `form_id`, `workspace_id`).
3. **Update JPA Entity**:
   - Extend `BaseEntity` (`id`, `createdAt`, `lastModifiedDate`, `version`).
   - Use `FetchType.LAZY` on `@ManyToOne`/`@OneToMany`/`@ManyToMany`; avoid `CascadeType.ALL` across independent aggregates.
   - Prefer domain methods (`form.publish()`) over exposing raw state mutations across services.
4. **Update Mapper, DTOs & Ports**:
   - Update MapStruct mappers and immutable `record` DTOs in `<module>.dto`.
   - If another module needs read/write access, add a method on `<module>.port` returning a DTO — never expose the entity or repository.
5. **Verify**:
   - Run `cd backend && ./mvnw test -Dtest=BackendApplicationTests,ModuleArchitectureTests` to verify Liquibase + `ddl-auto: validate` + Modulith boundaries.
   - If testing against an existing dirty local DB, reset with `./scripts/start_dev_containers.sh reset && ./scripts/start_dev_containers.sh up`.

### Playbook B: Working with Controllers & APIs
1. **Keep Controllers Thin**: No business logic or `Repository` injection in `@RestController`. Delegate to `<module>.port` service interfaces.
2. **Validate & Secure**:
   - Annotate request bodies with `@Valid` and Jakarta validation constraints on DTO records.
   - Protect routes with `@PreAuthorize` (`@workspaceSecurity` / `@formSecurity`) unless intentionally public (and check `SecurityConfig.java` `requestMatchers`).
   - Use `@AuthenticationPrincipal AuthenticatedUser currentUser` for caller identity.
3. **Respect Module Ownership**:
   - A route URL does not dictate which module owns the controller (e.g., `GET /api/v1/form/{formId}/submissions` lives in `submission.controller.FormSubmissionQueryController` to prevent a `form -> submission` cycle).
4. **Regenerate OpenAPI**:
   - Run `cd backend && ./mvnw verify -DskipTests` to auto-update `docs/architecture/openapi.json`.
   - For WebSocket or 3rd-party contracts, document frame schemas in `docs/architecture/` using `TEMPLATE-EXTERNAL-INTERFACE.md`.

### Playbook C: Working with Frontend (Angular 21)
1. **Follow Folder & Alias Rules**:
   - Place singletons (auth, HTTP interceptors, env config, base API models) in `@core/*`.
   - Place reusable dumb UI components/pipes/directives in `@shared/*`.
   - Place domain screens and lazy routes in `@features/<domain>/*` (`auth`, `workspace`, `form-builder`, `form-runner`, `submissions`).
   - Use path aliases (`@core/`, `@shared/`, `@features/`, `@env/`) rather than deep relative `../../../` imports.
2. **Angular 21 Modern Patterns**:
   - All components are **standalone** (no `NgModules`). Use prefix `app-` (`kebab-case`) for components and `app` (`camelCase`) for directives (`eslint.config.js`).
   - App is **zoneless**: use Signals (`signal()`, `computed()`, `input()`, `output()`, `effect()`) for reactive state instead of relying on Zone.js dirty-checking.
   - Use `inject()` for dependency injection and `takeUntilDestroyed()` for RxJS subscriptions.
   - Never use `any`; satisfy `strict: true`, `noImplicitOverride`, `noPropertyAccessFromIndexSignature`, and `strictTemplates`.
3. **Styling & HTTP**:
   - Use SCSS tokens from `src/styles/_tokens.scss` and respect `@layer reset, base, theme, components, utilities`.
   - Call relative `/api/...` and `/ws/...` using `APP_ENVIRONMENT` (`@core/config/app-environment`), proxied in dev via `proxy.conf.json`.
4. **Verify**:
   - Run `cd frontend && npm run typecheck && npm run lint && npm test && npm run build`.

### Playbook D: Working with AI Tools, Voice Adapters & Agents
1. **New AI Tool**: Implement `IToolCallHandler` in `ai/tool/handler/<category>/`, annotate `@Component` (auto-discovered by `ToolCallRegistry`), register its schema in `SessionContextService.buildToolDeclarations`, and call other modules only via `IFormAiPort` / ports.
2. **New Voice/LLM Provider**: Implement `ISttProviderStrategy`, `ITtsProviderStrategy`, `IAiModelProviderStrategy`, or `IAiVoiceAdapter`, and ensure `@Profile("mock")` keeps working without API keys.
3. **Async Side Effects**: Emit immutable `record` events in `ai/event/` handled by `@Async @EventListener`.

### Playbook E: Writing Code, Running Tests & Verification
1. Write fast unit tests first (Mockito in `backend/src/test`, Vitest in `frontend/src/**/*.spec.ts`).
2. Always run `ModuleArchitectureTests` after adding/moving classes, packages, or imports.
3. Run `MockProfileContextTests` after changing Spring bean wiring, `@Profile`, or `application*.yml`.
4. Run `./mvnw verify -DskipTests` after changing REST controllers or DTOs to refresh `docs/architecture/openapi.json`.
5. Run `npm run typecheck && npm run lint && npm test && npm run build` for any frontend change.

### Playbook F: Documentation & Diagrams (`/diagram-design`)
- Follow the templates in `docs/planning/_templates/`, `docs/analysis/`, `docs/architecture/`, and `docs/data-models/`.
- Claim and increment isolated 6-digit IDs (`RM-000000`, `FEAT-000000`, `US-000000`, `TASK-000000`) in `docs/planning/INDEX.md`, and format commits as `TASK-XXXXXX: <1-line summary>` with a concise bulleted body.
- All diagrams must be created using the **`/diagram-design`** skill ([cathrynlavery/diagram-design](https://github.com/cathrynlavery/diagram-design)), saved in `docs/diagrams/` as `.html` (plus optional `.png`/`.svg`), and linked from the relevant Markdown doc.

---

## 6. Hard Guardrails — Things Agents Must NEVER Do

- **NEVER** import `repository`, `entity`, or internal `service` classes across Spring Modulith module boundaries.
- **NEVER** change `spring.jpa.hibernate.ddl-auto` back to `create-drop` or `update` to dodge writing a Liquibase migration.
- **NEVER** edit or delete an existing applied Liquibase SQL file — always append a new numbered migration.
- **NEVER** commit API keys, JWT secrets, or `.env` credentials, and never log tokens/passwords.
- **NEVER** hand-edit `docs/architecture/openapi.json` — regenerate it with `./mvnw verify`.
- **NEVER** weaken, comment out, `@Disabled`, or delete tests/assertions to make a build green.
- **NEVER** break `SPRING_PROFILES_ACTIVE=mock` startup by adding an unmocked mandatory external API client.
- **NEVER** trust a user ID or role supplied in a request body/query param when `AuthenticatedUser` is available.
- **NEVER** run `git push --force`, `rm -rf` on source/volumes, or destructive DB operations without explicit user confirmation.
