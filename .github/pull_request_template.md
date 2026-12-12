<!--
  Keep this PR in Draft until EVERY applicable box below is checked locally!
  Title format: TASK-XXXXXX: <1-line imperative summary>
-->

## Summary & Traceability
- **Closes Task Issue:** Closes #<task-issue-number>
- **Planning Links:** `TASK-XXXXXX` | `US-XXXXXX` | `RM-XXXXXX`
- **Engineering / Design Docs Updated:** <!-- Link docs/analysis/, docs/architecture/, docs/data-models/, docs/diagrams/ or "N/A" -->
- **What Changed & Why:**
  - ...

---

## Pre-Review Local Checklist *(Complete Before Asking a Reviewer)*

### 1. Target Branch & Git Hygiene
- [ ] **Base / target branch is `main`** (PR merges into `main`; do **not** target another developer's branch unless splitting stacked PRs)
- [ ] **Branch name** follows `TASK-XXXXXX-<short-kebab-name>`, `(RM|US|SPRINT)-XXXXXX-<short-kebab-name>` (with optional `<prefix>/`), or `release/x.y.z[-stage.N]`, enforced locally via `git config core.hooksPath .githooks`
- [ ] **Synced with latest `main`** (`git fetch origin && git rebase origin/main`) with zero conflicts
- [ ] **Commit messages** use `TASK-XXXXXX: <imperative summary>` (or `RM-XXXXXX:` / `US-XXXXXX:` / `SPRINT-XXXXXX:` / `release/x.y.z:`) + concise bulleted body (`docs/PROGRAMMING_GUIDELINES.md` §7)

### 2. Local Self-Review (`git diff origin/main...HEAD`)
- [ ] Read every changed line in `git diff origin/main...HEAD`
- [ ] Removed all leftover debug statements (`System.out.println`, `console.log`), commented-out code, and unused imports
- [ ] Zero secrets, API keys, `.env`, or `.idea/` metadata included
- [ ] Scope is focused on 1 task (no unrelated refactors or formatting churn)

### 3. Architecture, Security & Code Standards *(Check if Applicable)*
- [ ] **Spring Modulith:** Zero cross-module `entity` / `repository` / `service` imports (`*.port`, `*.dto`, `*.event` only)
- [ ] **Database (Liquibase):** Added a new numbered `.sql` changeset with `--rollback` SQL (never edited an applied migration; `ddl-auto: validate` preserved)
- [ ] **Security & Logging:** Uses `@AuthenticationPrincipal AuthenticatedUser`, `@PreAuthorize`, `workspaceId` query scoping, and SLF4J `@Slf4j` without logging passwords/tokens/keys
- [ ] **Mock Parity:** Works with `SPRING_PROFILES_ACTIVE=mock` and zero external API keys
- [ ] **Frontend (Angular 21):** Standalone components (`app-`), zoneless Signals, `inject()`, `takeUntilDestroyed()`, no `any`, SCSS tokens (`_tokens.scss`), path aliases (`@core/*`, `@shared/*`, `@features/*`)

### 4. Local Tests, Static Checks & Code Coverage *(Must Pass Before Pushing)*
- [ ] **Backend (`./scripts/start_dev_containers.sh up && cd backend && ./mvnw test`):** All unit, `ModuleArchitectureTests`, `BackendApplicationTests`, and JaCoCo coverage checks pass
- [ ] **OpenAPI Spec (`cd backend && ./mvnw verify -DskipTests`):** Regenerated formatted `docs/architecture/openapi.json` *(required if any REST controller/DTO changed)*
- [ ] **Frontend (`cd frontend`):** `npm run typecheck`, `npm run lint`, `npm run format:check`, `npm run test:coverage`, and `npm run build` all pass

### 5. Local Smoke Test *(Run Live & Verify Behavior)*
- [ ] **Backend smoke test:** Started `cd backend && SPRING_PROFILES_ACTIVE=mock ./mvnw spring-boot:run` and tested changed endpoints via **Swagger UI** (`/swagger-ui.html`) or **Bruno**
- [ ] **DB check (if schema changed):** Inspected migrated tables, JSONB columns, and `databasechangelog` in **DBeaver** (and tested rollback SQL if risky)
- [ ] **Frontend smoke test (if UI changed):** Started `cd frontend && npm start` (`http://localhost:4200`) and verified UI + browser Console/Network tab manually

### 6. Documentation & GitHub Project Sync
- [ ] Claimed `TASK-XXXXXX` in `docs/planning/INDEX.md` and updated task breakdown doc + User Story AC links
- [ ] Updated `docs/architecture/`, `docs/data-models/`, `docs/analysis/`, or `/diagram-design` HTMLs in `docs/diagrams/` *(if behavior/schema/architecture changed)*
- [ ] Did **not** add this PR as a standalone row in **reForm Delivery Plan** (`Closes #<issue>` links it in `Linked pull requests` automatically)

---

## Verification Proof (Screenshots / Command Output / Bruno)
<!-- Paste test summary, curl/Bruno response, or UI screenshot before removing Draft status -->

## Notes / Questions for Reviewer
- ...
