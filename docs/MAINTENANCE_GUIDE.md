# reForm Maintenance & Local Pre-Flight Setup Guide

Use this checklist **before** clicking Run in your IDE, running migrations, or writing code—and as your reference for keeping local dev and production healthy.

> **Related Docs:**
> - [`PROGRAMMING_GUIDELINES.md`](./PROGRAMMING_GUIDELINES.md) — Coding standards, branching strategy, clean code, and testing rules
> - [`AGENTS.md`](../AGENTS.md) — AI coding agent operating manual

---

## 1. Prerequisites & Core Tooling (One-Time Machine Setup)

Our team develops and ships with **IntelliJ IDEA**, **Git + GitHub**, **GitHub Actions** (CI/CD), **Docker**, **DBeaver**, and **Bruno**. Verify these are installed and configured before cloning or running:

| Tool | Required Version | Check Command / Access | Notes |
| :--- | :--- | :--- | :--- |
| **IntelliJ IDEA** | Community or Ultimate (recent) | GUI app | Primary IDE for Java/Spring Boot backend (and full-stack work) |
| **Java JDK** | `21+` (bytecode target `21`) | `java -version` | Set IntelliJ Project SDK & Maven Runner to JDK 21+ |
| **Docker / Compose** | Docker Desktop or Colima | `docker --version && docker compose version` | Needed for local PostgreSQL 15 & Redis 7 containers |
| **Node.js & npm** | Node `20+`, npm `10+` | `node -v && npm -v` | Matches `frontend/package.json` (`npm@10.9.7`) |
| **Git & GitHub** | Git 2.x + GitHub repo access | `git --version && git config -l` | Branching, Pull Requests, and code reviews on GitHub |
| **GitHub Actions** | Enabled on GitHub repo | `.github/workflows/` | Automated CI checks on PRs & pushes to `main` |
| **DBeaver** | Community Edition | GUI app | Inspect PostgreSQL `reform_db`, JSONB payloads, and Liquibase `databasechangelog` |
| **Bruno** | Latest desktop / CLI | `bru --version` (optional) | Local API client (import `docs/architecture/openapi.json` to test endpoints) |
| **`/diagram-design` Skill** | Latest | See [diagram-design](https://github.com/cathrynlavery/diagram-design) | Required before editing/adding diagrams in `docs/diagrams/` |

### IntelliJ IDEA Setup (Do This Before Clicking Run)
1. **Open the repo & load Maven:** Import `backend/pom.xml` as a Maven project and verify *Project Structure -> SDK* and *Maven -> Runner -> JRE* use **JDK 21+**.
2. **Enable Annotation Processing** (*Settings -> Build, Execution, Deployment -> Compiler -> Annotation Processors -> Enable annotation processing*). Both **Lombok** and **MapStruct** (`lombok-mapstruct-binding`) fail silently or break builds if disabled.
3. **Configure the `BackendApplication` Run Configuration:** Set **Active profiles** to `mock` when developing locally without API keys (or add env vars `GEMINI_API_KEY`, `DEEPGRAM_API_KEY`, `CARTESIA_API_KEY` for live mode).
4. **Ignore local IDE theme/workspace files:** Never commit personal `.idea/` files (e.g., `workspace.xml`, `material_theme_project_new.xml`).
5. **Frontend tooling:** Enable ESLint and Prettier in IntelliJ (or VS Code) so `frontend/eslint.config.js` (`app-*` selectors & template accessibility) and `.prettierrc` format on save.

### Git & GitHub Workflow Setup
1. Set your identity once (`git config --global user.name "..."`, `git config --global user.email "..."`).
2. Install **GitHub CLI (`gh`)** (macOS: `brew install gh`) and authenticate with `repo`, `workflow`, and `project` scopes (`workflow` is required to push `.github/workflows/` changes; `project` lets you manage **reForm Delivery Plan** from the terminal):
   ```bash
   gh auth login --web -h github.com -p https -s repo,workflow,project,read:org
   gh auth setup-git
   gh auth status
   ```
3. Enable the shared Git branch-name hook once per clone (blocks pushes from badly named branches like `fix/...`):
   ```bash
   git config core.hooksPath .githooks
   ```
4. Always pull `main` cleanly (`git switch main && git pull --ff-only`) and create a `TASK-XXXXXX` branch before making changes (see [`PROGRAMMING_GUIDELINES.md` §7](./PROGRAMMING_GUIDELINES.md)).
5. When **Protect main branch** is enabled in GitHub Rulesets, all changes go through a Pull Request and pass **GitHub Actions** CI checks before merge.

---

## 2. Pre-Flight Checklist (Before Clicking Run or Making Any Changes)

Run through these steps **in order** whenever you pull `main`, switch branches, or start a fresh local session:

### Step 1: Start Dev Containers (PostgreSQL 15 & Redis 7)
Hibernate uses `ddl-auto: validate` and Bucket4j connects to Redis on startup—**the backend will NOT start unless Postgres (`:5432`) and Redis (`:6379`) are up.**

```bash
./scripts/start_dev_containers.sh up
./scripts/start_dev_containers.sh status
```

- Check that both `reform-postgres` and `reform-redis` report `healthy`.
- **Upgrading from an older DB (or dirty schema)?** Wipe and recreate volumes cleanly before running:
  ```bash
  ./scripts/start_dev_containers.sh reset
  ./scripts/start_dev_containers.sh up
  ```

### Step 2: Check Database Migrations (Liquibase)
- Migrations live in `backend/src/main/resources/db/changelog/db.changelog-master.yaml` (`changes/001-initial-schema.sql`, ...).
- **Liquibase runs automatically on backend startup**, followed by Hibernate `ddl-auto: validate`.
- If you pulled someone else's branch with a new migration, just start the backend (or reset containers if your local DB diverged manually).

### Step 3: Copy `.env.example` & Pick Your Backend Profile
- Copy [`.env.example`](../.env.example) to `.env` in the repo root (`.env` is gitignored — never commit real credentials):
  ```bash
  cp .env.example .env
  ```
- **Option A — Default Local Dev (No API Keys Required):**
  - Since the `ai` runtime module was removed to be planned from docs first, the backend boots cleanly with zero external API keys under either the default profile or `mock` (`application-mock.yml`):
    ```bash
    cd backend
    ./mvnw spring-boot:run
    # Or explicitly with mock profile:
    SPRING_PROFILES_ACTIVE=mock ./mvnw spring-boot:run
    ```
  - In **IntelliJ Run Configuration**, optionally set **Active profiles** to `mock` (and keep `JWT_SECRET_KEY` / DB vars defaulted or set via `.env`).
- **Option B — Custom Local Secrets (`.env` / Exported Vars):**
  - Export `JWT_SECRET_KEY` or custom DB/CORS overrides from `.env` before clicking Run or Debug:
    ```bash
    export JWT_SECRET_KEY="your-base64url-256bit-secret"
    export CORS_ALLOWED_ORIGINS="http://localhost:4200"
    ```

### Step 4: Install Frontend Dependencies & Use the Dev Proxy
```bash
cd frontend
npm install
npm start
```
- Always access the Angular app at **`http://localhost:4200`**.
- `frontend/proxy.conf.json` automatically proxies `/api` and `/ws` to `http://localhost:8080` so browser requests avoid cross-origin blocks.
- *(Note: `SecurityConfig.corsConfigurationSource()` currently lists `http://localhost:3000` for direct cross-origin calls; if calling `:8080` directly from another origin without the Angular proxy, update CORS config accordingly.)*

### Step 5: Verify Baseline Health Before Coding
Confirm the workspace builds and passes boundary checks **before** you change a single line:
```bash
# Backend architecture & Liquibase context smoke check
cd backend
./mvnw test -Dtest=ModuleArchitectureTests,BackendApplicationTests

# Frontend typecheck, lint & unit tests
cd ../frontend
npm run typecheck && npm run lint && npm test
```
*(When the backend is running locally, verify Swagger UI opens in your browser at `http://localhost:8080/swagger-ui.html`. For IntelliJ debugging checkpoints and log-level guidelines, see [`PROGRAMMING_GUIDELINES.md` §3 & §6](./PROGRAMMING_GUIDELINES.md).)*

### Step 6: Set Up DBeaver & Bruno (Inspect DB & Test APIs)
Before developing features or debugging endpoints, have **DBeaver** and **Bruno** ready so you can see database state and test APIs directly:

#### DBeaver (PostgreSQL Inspection)
Once `./scripts/start_dev_containers.sh up` is running, create/verify a PostgreSQL connection in DBeaver:
- **Host:** `localhost` | **Port:** `5432`
- **Database:** `reform_db`
- **Username:** `postgres` | **Password:** `password` *(from `backend/docker-compose.yml`)*

What to check in DBeaver:
- **`databasechangelog` & `databasechangeloglock`**: Confirm Liquibase applied `001-initial-schema.sql` (and check for stuck locks if a startup crashed mid-migration).
- **`forms` & `form_ai_agent_profiles`**: Verify seeded sample forms (`FormAiDataInitializer`) and inspect `blocks` JSONB payloads.
- **`submission` / `users` / `workspaces` / `workspace_members`**: Verify multi-tenant `workspace_id` ownership and `answers` / `transcript` JSONB rows.
- **Rule:** Never manually `ALTER` tables or edit `databasechangelog` in DBeaver for permanent changes—write a new Liquibase `.sql` file instead.

#### Bruno (API Testing via OpenAPI)
1. **Import the live spec:** In Bruno, choose **Import Collection -> OpenAPI V3** and select `docs/architecture/openapi.json` *(or regenerate it first with `cd backend && ./mvnw verify -DskipTests`)*.
2. **Create a `local` environment** in Bruno with variables:
   - `baseUrl` = `http://localhost:8080`
   - `token` = *(populated from login)*
   - `workspaceId` = *(workspace UUID)*
   - `formId` = *(form UUID)*
3. **Standard test sequence** (once backend is running on `:8080`):
   - `POST /api/v1/users/register` -> create a dev user
   - `POST /api/v1/auth/login` -> copy `accessToken` into `token` (Bearer Auth)
   - `POST /api/v1/workspaces` -> copy returned `id` into `workspaceId`
   - `GET` / `POST /api/v1/form` (pass header `X-Workspace-Id: {{workspaceId}}`)
   - Public endpoints (`/api/v1/f/{slug}`, `/api/v1/submissions/{slug}`) require no JWT.
4. *(Note: Bruno tests HTTP/REST endpoints; for WebSocket streaming `ws://localhost:8080/ws/v1/voice`, use the Angular UI or a WebSocket client like `websocat` / `wscat`. You can also browse endpoints quickly at `http://localhost:8080/swagger-ui.html`.)*

---

## 3. Ongoing Maintenance Tasks

### Database Schema Maintenance (Liquibase)
1. **Never edit an already-committed/applied SQL migration file** (Liquibase tracks MD5 checksums in `databasechangelog` and will refuse to boot).
2. Always add a new sequentially numbered file under `backend/src/main/resources/db/changelog/changes/` (e.g., `002-add-credit-ledger.sql`) with **both** the forward SQL ("up") and explicit `--rollback` SQL ("down"):
   ```sql
   --liquibase formatted sql

   --changeset <your-name>:<002-short-id>
   ALTER TABLE workspaces ADD COLUMN credits INT NOT NULL DEFAULT 0;
   --rollback ALTER TABLE workspaces DROP COLUMN credits;
   ```
   - Use `--rollback empty` only if a data backfill cannot be automatically reversed.
   - **Production rule (Expand-and-Contract):** Dropping columns/tables in production destroys live data. For breaking production changes, prefer a forward-fix migration (`003-fix-...sql`) or **Expand -> Migrate -> Contract** across separate releases.
3. Include the file in `backend/src/main/resources/db/changelog/db.changelog-master.yaml`.
4. Verify locally against a fresh container (`./scripts/start_dev_containers.sh reset && ./scripts/start_dev_containers.sh up` + `cd backend && ./mvnw test -Dtest=BackendApplicationTests`).

### Regenerating OpenAPI (`docs/architecture/openapi.json`)
Whenever you add or modify any `@RestController` or request/response DTO:
```bash
cd backend
./mvnw verify -DskipTests
```
This boots the backend in `mock` profile on port `18080`, generates `docs/architecture/openapi.json`, and stops cleanly. **Never hand-edit `openapi.json`.**

### CI/CD Maintenance (GitHub, Projects & Rulesets)
- **CI Workflow (`.github/workflows/ci.yml`):** Automatically runs on `push` to `main`, `pull_request` targeting `main`, and manual `workflow_dispatch`:
  - **Branch Name Gate (`Branch Name Convention`):** Runs on `pull_request` to enforce `(TASK|US|RM|SPRINT)-XXXXXX-<short-kebab-name>` (with optional `<prefix>/`) or `release/x.y.z[-stage.N]`.
  - **Backend (`Backend (Spring Boot + Modulith + Liquibase)`):** Postgres 15 & Redis 7 service containers + `./mvnw test` (`ModuleArchitectureTests`, `BackendApplicationTests`, Liquibase + `ddl-auto: validate`, and JaCoCo coverage report/check) + uploads `backend-jacoco-coverage`.
  - **Frontend (`Frontend (Angular 21 Typecheck, Lint, Test, Build)`):** Node 22 + `npm ci`, `typecheck`, `lint`, `format:check`, `test:coverage` (Vitest V8), `build` + uploads `frontend-vitest-coverage`.
- **`main` Branch Ruleset (`Protect main branch` — Active / Production-Enforced):** Configured in **Settings -> Rules -> Rulesets** to:
  - Block direct pushes (`pull_request` required), branch deletion, and force-pushes.
  - Require **1 approving review** (with `dismiss_stale_reviews_on_push` and `required_review_thread_resolution` enabled).
  - Allow only **Squash** or **Rebase** PR merges into `main` (no merge commits) and require branches to be up-to-date (`strict_required_status_checks_policy`).
  - Auto-delete remote head branches after PR merge (`delete_branch_on_merge: true`).
  - Require all 3 CI status checks above to pass.
- **GitHub Project Maintenance (`reForm Delivery Plan`):** Team Leads configure built-in board automations (**Project `...` -> Workflows**) so closed Issues and merged PRs move automatically to **Done**, and verify new team members have repository + project write access.
- **Workflow / Check Renames:** If you ever rename a job in `.github/workflows/ci.yml`, Team Leads must also update the required check name inside **Settings -> Rules -> Rulesets -> Protect main branch** (otherwise PRs will wait forever on the old check name).

### Cutting a Release (Tagging & Version Bumps)
Do **not** bump version numbers on everyday `TASK-XXXXXX` PRs. Only bump versions when cutting a release milestone (`0.0.2`, `0.1.0-alpha.1`, `0.2.0-beta.1`, `1.0.0-rc.1`, `1.0.0`; see [`PROGRAMMING_GUIDELINES.md` §10](./PROGRAMMING_GUIDELINES.md#10-versioning--release-strategy-semver--release-stages)):
1. **Verify release readiness on clean `main`:**
   - Backend tests pass (`./scripts/start_dev_containers.sh up && cd backend && ./mvnw test`), including `ModuleArchitectureTests` and `BackendApplicationTests`.
   - Frontend checks pass (`cd frontend && npm run typecheck && npm run lint && npm test && npm run build`).
   - Liquibase SQL migrations include `--rollback` statements, and OpenAPI is up to date (`cd backend && ./mvnw verify -DskipTests`).
2. **Sync versions in both manifests:**
   - Update `<version>` in `backend/pom.xml` (e.g., `0.1.0-alpha.1`) and `"version"` in `frontend/package.json` (`0.1.0-alpha.1`).
3. **Commit, tag, and publish on GitHub:**
   ```bash
   git commit -m "chore(release): v0.1.0-alpha.1"
   git tag -a v0.1.0-alpha.1 -m "Release v0.1.0-alpha.1"
   git push origin main --follow-tags
   gh release create v0.1.0-alpha.1 --prerelease --generate-notes
   ```
   *(Drop `--prerelease` for `v1.0.0` GA and subsequent stable `1.x.y` releases.)*

### Managing Dependencies
- **Backend (`backend/pom.xml`)**: Keep Spring Boot `4.1.0` and Spring Modulith `2.1.3` aligned. After dependency bumps, run `./mvnw clean test -Dtest=ModuleArchitectureTests,BackendApplicationTests`.
- **Frontend (`frontend/package.json`)**: Commit `package-lock.json` whenever dependencies change, and run `npm run build` + `npm test`.

### Logs & Cleanups
- Per-session WebSocket/AI logs are written by `logback-spring.xml` to `logs/sessions/<sessionId>.log` (and `logs/sessions/system.log`).
- Periodically prune old local log files or Docker volumes if disk space grows:
  ```bash
  rm -rf logs/sessions/*.log
  ./scripts/start_dev_containers.sh reset
  ```

---

## 4. Common Local Issues & Fixes

| Symptom | Root Cause | Fix |
| :--- | :--- | :--- |
| `Connection refused: localhost:5432` or `6379` | Docker containers aren't running | Run `./scripts/start_dev_containers.sh up` |
| Docker fails binding port `5432` | Native macOS Postgres (`brew services`) already using `5432` | Stop local Postgres (`brew services stop postgresql@15`) or check `lsof -i :5432` |
| Liquibase checksum / `ValidationFailedException` | Local DB has leftover schema or edited changeset | `./scripts/start_dev_containers.sh reset && ./scripts/start_dev_containers.sh up` |
| Hibernate `Schema-validation: missing table/column` | Entity changed without matching Liquibase SQL migration | Add a new numbered Liquibase `.sql` file matching the JPA column/type/constraint |
| `./mvnw verify` fails to bind `:18080` | Previous `spring-boot:start` didn't stop | Find and kill leftover Java process on `18080` (`lsof -i :18080`) |
| `ModuleArchitectureTests` fails | Cross-module import of `entity`, `repository`, or `service`, or a cycle | Route calls through `*.port` + `*.dto` or Spring events (`AGENTS.md` §4) |
| Frontend requests get `401` / `404` on `/api` | Backend not running on `:8080` or Angular opened without `npm start` proxy | Start backend on `:8080` and run `cd frontend && npm start` (`:4200`) |
| MapStruct `*MapperImpl` not found in IDE | Annotation processing disabled or stale target | Enable annotation processing in IDE and run `cd backend && ./mvnw clean compile` |

---

## 5. Production Maintenance Rules

- **Never enable `mock` profile in staging/production** (`SPRING_PROFILES_ACTIVE` must not include `mock`).
- **Rotate and inject secrets via environment/secret manager**, never commit `JWT_SECRET_KEY`, `GEMINI_API_KEY`, `DEEPGRAM_API_KEY`, `CARTESIA_API_KEY`, or DB passwords.
- **Database backups before risky migrations:** Take a snapshot before running `DROP`/`ALTER` migrations; prefer additive, backward-compatible (**expand-and-contract**) migrations so zero-downtime rolling deploys don't break running app instances.
- **Monitor Redis & HikariCP:** Watch Redis memory/eviction (rate limits + active session state) and Postgres connection pool saturation.
