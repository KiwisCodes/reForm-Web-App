# reForm — AI-Powered Conversational Form Engine & Co-Builder

![Java 21](https://img.shields.io/badge/Java-21-orange.svg?style=flat-square&logo=openjdk)
![Spring Boot 4](https://img.shields.io/badge/Spring_Boot-4.1-6DB33F.svg?style=flat-square&logo=springboot)
![Spring Modulith](https://img.shields.io/badge/Spring_Modulith-2.1-6DB33F.svg?style=flat-square&logo=spring)
![Angular 21](https://img.shields.io/badge/Angular-21-DD0031.svg?style=flat-square&logo=angular)
![PostgreSQL 15](https://img.shields.io/badge/PostgreSQL-15-4169E1.svg?style=flat-square&logo=postgresql)
![Redis 7](https://img.shields.io/badge/Redis-7-DC382D.svg?style=flat-square&logo=redis)

**reForm** is an omni-modal form platform that combines static form blocks with real-time conversational AI form filling and voice-driven form building over WebSockets.

---

## 4-Mode Architecture

| Mode | Name | Interface | Pipeline |
| :--- | :--- | :--- | :--- |
| **Mode 1** | **Static Form Engine** | Standard Web UI | Schema-driven form rendering and REST submission validation |
| **Mode 2** | **Chat Assistant (Copilot)** | Text Drawer | Stateless Gemini Flash REST reasoning with tool calls |
| **Mode 3** | **Cascaded Voice Agent** | Voice I/O | Deepgram STT -> Gemini Flash REST -> Cartesia TTS (with barge-in) |
| **Mode 4** | **Native Gemini Live Agent** | Bidirectional Audio (16kHz PCM) | Direct WebSocket proxy to Gemini Multimodal Live API with tool calling |

---

## Modular Monolith Structure (Backend)

The Spring Boot backend is structured as a **Spring Modulith** modular monolith under `com.reForm.backend`, with module boundaries verified automatically in `ModuleArchitectureTests`:

- `core` (`OPEN` shared kernel): `BaseEntity`, `JsonbConverter`, `AuthenticatedUser`, domain exceptions, `PasswordEncoderConfig`, and Redis caching (`RedisCacheConfig`).
- `user`: User accounts, workspaces, and auth/access ports (`IUserService`, `IWorkspaceService`, `IUserAuthPort`, `IWorkspaceAccessPort`).
- `form`: Form builder, public rendering, block schema polymorphism (`StaticBlock`, `ConversationalBlock`), dormant AI profile baseline (`FormAiAgentProfile`, `IFormAiPort` — see [`docs/architecture/dormant-form-ai-profile.md`](docs/architecture/dormant-form-ai-profile.md)), and ports (`IFormBuilderService`, `IFormRenderingService`, `IFormQueryPort`, `IFormAccessPort`, `IFormAiPort`).
- `submission`: Form submission validation, AI transcript storage (`JSONB`), and creator submission queries (`ISubmissionProcessor`).
- `auth`: JWT authentication, Spring Security filter chain, `WorkspaceSecurity`, and `FormSecurity`.

*(Real-time `ai/` adapters/tools and Bucket4j rate limiting were intentionally removed so they can be designed cleanly from `docs/` before rebuilding.)*

---

## Technology Stack

### Backend
- **Runtime & Framework**: Java 21 (bytecode target), Spring Boot 4.1.0, Spring Modulith 2.1.3
- **Web & Realtime**: Spring Web MVC, Spring WebSocket, Spring WebFlux (`WebClient`)
- **Security**: Spring Security, JWT (`jjwt`)
- **Database & Cache**: PostgreSQL 15 (Spring Data JPA + JSONB, Liquibase migrations), Redis 7 (Lettuce + Bucket4j)
- **Mapping & Docs**: MapStruct, Lombok, Springdoc OpenAPI (`/swagger-ui.html`)

### Frontend
- **Framework**: Angular 21 LTS (standalone, zoneless, `@angular/core`, `@angular/router`, `@angular/forms`)
- **Language**: TypeScript 5.9 (`strict: true`, `strictTemplates: true`)
- **Styling**: SCSS with layered CSS (`_layers.scss`, `_tokens.scss`, `_reset.scss`, `_utilities.scss`)
- **Dev Proxy**: `proxy.conf.json` forwarding `/api` and `/ws` to `http://localhost:8080`
- **Testing & Tooling**: Vitest (`@angular/build:unit-test`), ESLint (`angular-eslint`), Prettier

---

## Prerequisites

- **Java**: JDK 21+
- **Node.js**: Node 20+ and npm 10+
- **Docker**: Docker Desktop / Docker Compose (for local PostgreSQL & Redis)

---

## Quick Start

### 1. Start Dev Containers (PostgreSQL & Redis)
```bash
./scripts/start_dev_containers.sh up
```
Useful container commands:
- `./scripts/start_dev_containers.sh status` — check container health
- `./scripts/start_dev_containers.sh logs` — tail Postgres & Redis logs
- `./scripts/start_dev_containers.sh down` — stop containers (keeps volumes)
- `./scripts/start_dev_containers.sh reset` — stop containers and wipe volumes

Default local endpoints:
- PostgreSQL: `localhost:5432` (`reform_db`, user `postgres`, password `password`)
- Redis: `localhost:6379`

Database schema migrations are managed by **Liquibase** (`backend/src/main/resources/db/changelog/db.changelog-master.yaml`) with `spring.jpa.hibernate.ddl-auto: validate` — migrations run automatically on backend startup. *(If you have an older local DB created before Liquibase, run `./scripts/start_dev_containers.sh reset && ./scripts/start_dev_containers.sh up`.)*

### 2. Environment Variables & Backend Startup

Copy [`.env.example`](.env.example) to `.env` if you want a local env file (`.env` is gitignored — never commit real keys):
```bash
cp .env.example .env
```

#### Option A: Mock Mode (No API Keys Required)
Runs simulated REST and WebSocket AI/voice adapters (`MockGeminiFlashRestService`, `MockGeminiLiveVoiceAdapter`, `MockCascadedVoiceAdapter`):
```bash
cd backend
SPRING_PROFILES_ACTIVE=mock ./mvnw spring-boot:run
```

#### Option B: Live AI Mode (With Real API Keys)
```bash
cd backend
export GEMINI_API_KEY="your-google-gemini-api-key"
export DEEPGRAM_API_KEY="your-deepgram-api-key"   # needed for Mode 3 STT
export CARTESIA_API_KEY="your-cartesia-api-key"   # needed for Mode 3 TTS
export JWT_SECRET_KEY="your-base64url-256bit-secret"

./mvnw spring-boot:run
```
- HTTP API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- WebSocket endpoint: `ws://localhost:8080/ws/v1/voice`

*(Note: `app.cors.allowed-origins` defaults to `http://localhost:3000`; set `CORS_ALLOWED_ORIGINS=http://localhost:4200` when running Angular dev server on port `4200`.)*

### 3. Run the Frontend
```bash
cd frontend
npm install
npm start
```
The Angular dev server starts at `http://localhost:4200` and proxies `/api` and `/ws` requests to `http://localhost:8080` via `proxy.conf.json`.

---

## Repository Structure

```text
reForm-Web-App/
├── .env.example                # Local env vars template (copy to .env; never commit .env)
├── .gitignore                  # Ignores .env, .idea/, node_modules/, target/, logs/
├── AGENTS.md                   # Operating manual for AI coding agents & harnesses
├── README.md
├── docs/
│   ├── README.md               # Docs index, traceability, & /diagram-design conventions
│   ├── MAINTENANCE_GUIDE.md    # Pre-flight setup checklist (containers, migrations, env) & troubleshooting
│   ├── PROGRAMMING_GUIDELINES.md # Developer handbook (clean code, branching, rules, testing)
│   ├── planning/               # Nested Sprint -> RM -> Feature -> User Story -> tasks/ + templates
│   ├── analysis/               # Detail analysis docs + TEMPLATE.md
│   ├── architecture/           # ADRs, design/interface templates, & auto-generated openapi.json
│   ├── data-models/            # Logical (LDM) & Physical (PDM) templates
│   ├── diagrams/               # HTML/SVG/PNG visuals generated with /diagram-design
│   └── knowledge/              # Personal dev study notes per developer (pth/, tdt/ — NOT official specs)
├── scripts/
│   ├── start_dev_containers.sh # Start/stop PostgreSQL & Redis dev containers
│   └── run_all_tests.sh        # Unified test runner script
├── backend/
│   ├── docker-compose.yml      # PostgreSQL 15 & Redis 7 services
│   ├── pom.xml                 # Spring Boot 4.1 + Spring Modulith 2.1
│   └── src/
│       ├── main/java/com/reForm/backend/
│       │   ├── auth/           # Security config, JWT, workspace/form access checks
│       │   ├── config/         # Async & OpenAPI configuration
│       │   ├── core/           # Shared kernel (BaseEntity, exceptions, PasswordEncoder, Redis cache)
│       │   ├── form/           # Form authoring, block model, dormant FormAi* profiles/port
│       │   ├── submission/     # Submission processing & workspace queries
│       │   └── user/           # User & workspace management
│       └── main/resources/
│           ├── application.yml
│           ├── application-mock.yml
│           ├── logback-spring.xml
│           └── db/changelog/   # Liquibase master & versioned SQL migrations
└── frontend/                   # Angular 21 LTS web application
    ├── angular.json
    ├── package.json
    ├── proxy.conf.json         # Dev proxy (/api & /ws -> localhost:8080)
    └── src/
        ├── environments/       # Prod & dev environment configs
        ├── styles/             # Layered SCSS tokens, reset, utilities
        └── app/
            ├── app.config.ts   # Root providers (router, HttpClient, interceptors)
            ├── app.routes.ts   # Top-level lazy feature routes
            ├── core/           # Auth guards/interceptors, HTTP error handling, config, models
            ├── shared/         # Reusable components, directives, pipes, utils
            └── features/       # Lazy-loaded feature modules:
                ├── auth/
                ├── workspace/
                ├── form-builder/
                ├── form-runner/
                └── submissions/
```

---

## Testing & Verification

### Backend Tests
Run the Spring Modulith boundary verification, mock profile tests, and unit/context tests:
```bash
cd backend
./mvnw test
```
Key architectural & boot checks:
- `ModuleArchitectureTests`: verifies `ApplicationModules.of(BackendApplication.class).verify()` (no cycles, no cross-module entity/repository leaks).
- `BackendApplicationTests`: verifies full Spring Boot context, Liquibase migrations, and Hibernate `ddl-auto: validate` against PostgreSQL & Redis.

### Frontend Checks & Tests
```bash
cd frontend
npm test            # Vitest unit tests
npm run lint        # ESLint across TypeScript & HTML templates
npm run typecheck   # Strict TypeScript check
npm run build       # Production build check
```

---

## Documentation & Diagramming (`/diagram-design`)

- **[`docs/MAINTENANCE_GUIDE.md`](docs/MAINTENANCE_GUIDE.md)** — Pre-flight checklist before clicking Run (dev containers, Liquibase migrations, `mock`/live profiles, IDE setup, troubleshooting)
- **[`docs/PROGRAMMING_GUIDELINES.md`](docs/PROGRAMMING_GUIDELINES.md)** — Engineering handbook for human developers (clean code, branching strategy, modular monolith/DDD do's & don'ts, Angular 21, testing)
- **[`AGENTS.md`](AGENTS.md)** — Operating manual for AI coding agents and automated harnesses (module map, invariants, per-feature playbooks, scripts, hard guardrails)

All project documentation lives as Markdown under [`docs/`](docs/README.md) with starter templates in every folder:
- **[`docs/planning/`](docs/planning/README.md)** — Nested `Sprint -> Roadmap Item -> Feature -> User Story -> tasks/` folders + `_templates/`
- **`docs/analysis/`** — Detail analysis ([`TEMPLATE.md`](docs/analysis/TEMPLATE.md))
- **`docs/architecture/`** — Architecture designs ([`TEMPLATE-DESIGN.md`](docs/architecture/TEMPLATE-DESIGN.md)), ADRs ([`TEMPLATE-ADR.md`](docs/architecture/TEMPLATE-ADR.md)), external interfaces ([`TEMPLATE-EXTERNAL-INTERFACE.md`](docs/architecture/TEMPLATE-EXTERNAL-INTERFACE.md)), and auto-generated [`openapi.json`](docs/architecture/openapi.json)
- **`docs/data-models/`** — Logical ([`TEMPLATE-LOGICAL.md`](docs/data-models/TEMPLATE-LOGICAL.md)) & Physical ([`TEMPLATE-PHYSICAL.md`](docs/data-models/TEMPLATE-PHYSICAL.md)) data model templates
- **[`docs/diagrams/`](docs/diagrams/README.md)** — Interactive `.html` diagrams (and optional `.png`/`.svg` exports) linked from Markdown docs
- **`docs/knowledge/`** — Personal study notes per developer (`pth/`, `tdt/`; not official project specs or architecture docs)

### Auto-Generating `openapi.json`
`docs/architecture/openapi.json` is automatically generated by `springdoc-openapi-maven-plugin` during Maven `verify` (booting the app in `mock` profile on port `18080`, fetching `/v3/api-docs`, and stopping cleanly):
```bash
cd backend
./mvnw verify
```

### Installing & Using `/diagram-design` (Required for Diagrams)
Everyone contributing to this repo should install and use the **`diagram-design`** skill:
- **Skill Repo:** https://github.com/cathrynlavery/diagram-design
- **Usage:** Invoke **`/diagram-design`** in your AI IDE/CLI, save the generated `.html` (and any `.png`/`.svg` export) in `docs/diagrams/`, and link/embed it in the matching Markdown doc (see [`docs/README.md`](docs/README.md) for which diagram type fits each doc).
