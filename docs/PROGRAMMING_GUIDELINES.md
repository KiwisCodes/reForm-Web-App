# reForm Programming Guidelines (Junior -> Senior Handbook)

This guide covers the engineering rules, clean code practices, architecture standards, testing habits, and production lessons used across **reForm** (Spring Boot 4 + Spring Modulith backend, Angular 21 frontend).

> **Related Guides:**
> - [`MAINTENANCE_GUIDE.md`](./MAINTENANCE_GUIDE.md) — **Read this first before clicking Run** (dev containers, Liquibase, `mock` profile, troubleshooting)
> - [`AGENTS.md`](../AGENTS.md) — Operating manual for AI coding agents/harnesses

---

## 1. The Senior Engineering Mindset

The biggest gap between junior and senior engineers is rarely syntax—it is **how you manage complexity and risk**:

1. **Read before you write:** Inspect the module's `port/`, `dto/`, existing services, and tests before creating a new class. Reuse existing patterns instead of inventing a third way to do the same thing.
2. **Design boundaries first, code second:** Ask *"Which module owns this data?"* and *"What is the public contract?"* before writing SQL or controllers.
3. **Make illegal states impossible:** Use Java `record`s, enums, Bean Validation (`@Valid`), non-null checks, and strict TypeScript instead of hoping callers pass valid inputs.
4. **Optimize for the next reader (often future-you):** Boring, obvious code beats clever one-liners every time.
5. **Keep PRs small and cohesive:** One clear purpose per PR (e.g., 1 task breakdown or 1 refactor). Mixing a bug fix, a rename, and a schema change makes reviews slow and bugs easy to miss.
6. **Delete dead code:** Don't leave commented-out methods or old implementations "just in case"—Git history already keeps them.

---

## 2. Modular Monolith & DDD Rules (Backend)

Our backend is a **Spring Modulith** modular monolith (`core`, `user`, `form`, `submission`, `auth`, `ai`).

### Rule 1: Vertical Slices, Never Global Technical Buckets
Each domain owns its own `controller`, `service`, `repository`, `entity`, `mapper`, `port`, and `dto`. Never move all DTOs or all repositories into one global package.

### Rule 2: Talk Across Modules Only Through Ports, DTOs, or Events
- **Good:** `submission` calls `IFormQueryPort.verifyFormInWorkspace(formId, workspaceId)` and receives `FormSubmissionDto`.
- **Bad:** `submission` injects `FormRepository` and reads the `Form` JPA entity directly.
- **Why:** If `form` refactors its table or blocks structure, only `form` changes. `ModuleArchitectureTests` enforces this automatically on every test run.

### Rule 3: Zero Circular Dependencies
If Module A depends on Module B, Module B must **never** depend on Module A.
- *Real example in this repo:* `GET /api/v1/form/{formId}/submissions` lives in `submission.controller.FormSubmissionQueryController` instead of `form.controller.BuilderController`. The URL stays `/api/v1/form/{formId}/submissions`, while dependencies stay strictly one-way (`submission -> form`).

### Rule 4: Keep Controllers Thin & Move Rules Into the Domain
- **Controller job:** Parse HTTP/path/headers, validate DTOs (`@Valid`), check auth (`@PreAuthorize`), call a `port`, return `ResponseEntity`. Zero business logic, zero `Repository` imports.
- **Domain/Entity job (DDD direction):** Prefer explicit domain methods over scattered setters:
  ```java
  // Avoid (anemic — any caller can put the entity in an invalid state)
  form.setStatus(FormStatus.PUBLISHED);

  // Prefer (domain invariant protected in one place)
  form.publish(); // validates title/blocks/current status before transitioning
  ```

---

## 3. Clean Code: Do's and Don'ts (Java / Spring Boot)

### Dependency Injection & Immutability
- **DO** use constructor injection (`private final` fields + `@RequiredArgsConstructor`). It makes dependencies explicit and unit testing trivial without Spring.
- **DON'T** use field injection (`@Autowired private Foo foo;`).
- **DO** use Java `record` for DTOs, events, and value objects (`FormSubmissionDto`, `SessionEndedEvent`).
- **DON'T** return JPA `@Entity` objects directly from controllers—always map to a DTO (prevents accidental lazy-loading crashes, password hash leaks, and coupling your API contract to DB tables).

### Control Flow & Readability
- **DO** use guard clauses (early returns) to keep indentation shallow:
  ```java
  // Good
  if (formId == null) {
      return;
  }
  if (!isAuthorized) {
      throw new ResourceNotAccessedException("Not allowed");
  }
  process(formId);

  // Bad (arrow anti-pattern)
  if (formId != null) {
      if (isAuthorized) {
          process(formId);
      }
  }
  ```
- **DO** keep methods focused on one level of abstraction (if a method needs 5 numbered comment blocks to explain what it does, extract private helper methods with clear names).
- **DON'T** catch `Exception` and silently swallow it (`catch (Exception ignored) {}`) unless truly intentional and documented—at minimum log the context and failure reason.
- **DON'T** call `Optional.get()` without checking—use `.orElseThrow(...)`, `.map(...)`, or `.orElse(...)`. Never use `Optional` as a field type or method parameter.

### JPA, Hibernate & Database Migrations (Liquibase)
- **DO** write a new Liquibase SQL file under `backend/src/main/resources/db/changelog/changes/` for every schema change and register it in `db.changelog-master.yaml`.
- **DO** include explicit `--rollback` statements ("down" SQL, or `--rollback empty` when intentionally irreversible) in every Liquibase Formatted SQL changeset — Liquibase cannot auto-infer rollbacks from raw SQL. For breaking changes in production, use **Expand-and-Contract** / forward-fix migrations (`003-...sql`) so rolling back code never wipes live data.
- **DON'T** ever edit an already-applied Liquibase migration file (checksums will fail on existing environments). Always add a new forward changeset.
- **DON'T** switch `spring.jpa.hibernate.ddl-auto` back to `update` or `create-drop`—`validate` catches entity-vs-DB mismatches early before production.
- **DO** default JPA relationships to `FetchType.LAZY` and watch for **N+1 queries** (use `@EntityGraph` or `JOIN FETCH` when you intentionally need children, as in `WorkspaceRepository`).
- **DON'T** put `CascadeType.ALL` on relationships to independent entities (e.g., deleting a `Workspace` must never delete `User` rows).
- **DO** mark read-only service methods `@Transactional(readOnly = true)` (skips dirty checking, better performance).
- **DON'T** hold a `@Transactional` DB transaction open while making external HTTP/AI calls (Gemini/Deepgram/Cartesia)—an external slowdown will exhaust the HikariCP database connection pool!

### Security & Multi-Tenancy
- **DO** get the caller's identity from `@AuthenticationPrincipal AuthenticatedUser currentUser` (`core.security.AuthenticatedUser`).
- **DON'T** accept `userId` or `role` from query params or request bodies for authorization.
- **DO** always scope queries by `workspaceId` (e.g., `findByIdAndWorkspaceId(formId, workspaceId)`) to prevent Insecure Direct Object Reference (IDOR) bugs across tenants.
- **DON'T** ever log API keys, JWT tokens, passwords, or raw sensitive PII.
- **DO** keep `@Profile("mock")` parity whenever adding external integrations so anyone can develop and test locally without secrets.

### Logging Strategy (`@Slf4j` + Logback)
Our backend uses **SLF4J** (`@Slf4j` from Lombok) as the logging API in Java code, backed by **Logback** ([`logback-spring.xml`](../backend/src/main/resources/logback-spring.xml)) as the engine writing to `CONSOLE` and rotating/sifting file appenders (`logs/sessions/${sessionId}.log`, defaulting to `logs/sessions/system.log`):

| Level | When to Use | Example in `reForm` |
| :--- | :--- | :--- |
| **`ERROR`** | Unexpected system failures that need attention (`500`, broken DB/Redis, unhandled async error). **Always** pass the `Exception` as the last argument so the stack trace is logged. | `log.error("Failed persisting submission for formId={}", formId, ex);` |
| **`WARN`** | Recoverable issues, invalid client behavior, rejected access, or degraded fallback. | `log.warn("Rejected submission on draft formId={}", formId);` |
| **`INFO`** | High-value business lifecycle milestones only (startup, registration, form published, submission saved). **Never** log `INFO` inside loops or per audio frame. | `log.info("Published formId={} in workspaceId={}", formId, workspaceId);` |
| **`DEBUG`** | Developer diagnostics helpful when reproducing bugs (cache hits/misses, branch decisions, parsed IDs). Hidden under root `INFO` until enabled per package. | `log.debug("Loaded {} blocks for formId={}", blocks.size(), formId);` |
| **`TRACE`** | Very noisy step-by-step internals or payload dumps. Local troubleshooting only; never enable broadly in production. | `log.trace("Parsed block payload keys={}", keys);` |

**Logging Rules (Do's & Don'ts):**
- **DO** use parameterized `{}` placeholders (`log.info("User {} updated", userId)`) — **never** concatenate strings (`+`) and **never** use `System.out.println`.
- **DO** include correlation IDs (`workspaceId`, `formId`, `submissionId`, or `MDC.put("sessionId", ...)` cleaned up in a `finally` block).
- **DON'T** log full request DTOs that contain secrets/passwords (e.g., never pass `UserRegisterRequestDto`, JWT strings, or API keys into `log.info`).
- **DON'T** log and rethrow the exact same exception at multiple layers (creates duplicate stack traces — log at the boundary/handler or where handled).

### Real-Time WebSockets & Concurrency
- **DO** wrap `WebSocketSession` with `WebSocketSessionUtils.wrapSafeSession(...)` because Tomcat throws if two threads write to the same socket simultaneously.
- **DO** offload heavy work (DB writes, layout mutations, post-session evaluation) via Spring events + `@Async` (`AsyncConfig`) so audio streaming stays low-latency.
- **DO** be aware of Spring Boot 4's **Jackson 3** split: `ObjectMapper` / `JsonNode` are in `tools.jackson.databind.*`, while `@JsonTypeInfo` / `@JsonIgnoreProperties` remain in `com.fasterxml.jackson.annotation.*`.

---

## 4. Clean Code: Do's and Don'ts (Angular 21 Frontend)

- **DO** build **standalone components** only (no `NgModules`), using `app-` (`kebab-case`) for component selectors and `app` (`camelCase`) for attribute directives (enforced by `eslint.config.js`).
- **DO** embrace **zoneless reactivity with Signals** (`signal()`, `computed()`, `input()`, `output()`, `effect()`) instead of mutating plain fields and hoping change detection fires.
- **DO** use `inject()` for DI and `takeUntilDestroyed()` whenever subscribing to an `Observable` in a component/service to prevent memory leaks.
- **DO** separate **smart (container) components** (route-level, talk to services/stores) from **dumb (presentational) components** (`input()` in, `output()` out, easy to reuse and unit test in `@shared/`).
- **DO** use TypeScript path aliases (`@core/*`, `@shared/*`, `@features/*`, `@env/*`) instead of `../../../` imports.
- **DON'T** use `any` or silence TypeScript errors with `@ts-ignore`—our `tsconfig.json` enforces `strict: true`, `noImplicitOverride`, `noPropertyAccessFromIndexSignature`, and `strictTemplates: true`.
- **DON'T** hardcode `http://localhost:8080` in services—use `APP_ENVIRONMENT` (`/api`, `/ws`) which `proxy.conf.json` routes in local dev.
- **DO** style with SCSS design tokens from `src/styles/_tokens.scss` and respect `@layer reset, base, theme, components, utilities;` instead of scattering `!important` or inline styles.
- **DO** respect template accessibility rules (`angular-eslint` `templateAccessibility` is enabled—buttons need accessible labels, interactive elements shouldn't be clickable `<div>`s).

---

## 5. Things Juniors Often Learn the Hard Way (Senior Checklist)

1. **Idempotency matters:** WebSockets reconnect, browsers double-click submit, webhooks retry. Design mutations so repeating the same event/request doesn't corrupt state or double-charge credits.
2. **Timeouts & bounds everywhere:** Every outbound HTTP call, WebSocket send, Redis key, and thread pool queue needs an explicit timeout or TTL—unbounded maps/queues cause `OutOfMemoryError` in production.
3. **Structured, correlated logs:** Always include identifiers (`sessionId` via MDC, `formId`, `workspaceId`) in log messages—logs without IDs are useless when 500 users are online at once.
4. **Backward compatibility:** In production, old frontend tabs stay open while new backend versions deploy. Add new JSON fields/columns before removing old ones (expand-and-contract pattern).
5. **Measure before optimizing:** Write clean, simple code first; use SQL query plans (`EXPLAIN ANALYZE`), slow-query logs, and metrics before adding complex caching (caching introduces stale-data bugs!).
6. **Error messages have two audiences:** Return safe, clear, actionable messages to clients (no stack traces or SQL leaks); log full technical details + stack traces on the server.

---

## 6. Testing Strategy, Test Types & IntelliJ Debugging

### Types of Tests in `reForm`

These map directly to the **How to Test** column in User Story Acceptance Criteria:

| Test Type | What It Tests | Speed & Scope | Tools & Examples in `reForm` |
| :--- | :--- | :--- | :--- |
| **`Unit Test`** | Isolated service/component logic, edge cases, validation errors with mocked collaborators (`Mockito`) | Fastest (ms), no Docker/HTTP | `SubmissionProcessorTest`, `AsyncConfigTest`, `frontend/src/**/*.spec.ts` (`Vitest`) |
| **`Integration Test`** | Full Spring context, Liquibase + Postgres (`ddl-auto: validate`), Redis cache, `@PreAuthorize`, HTTP serialization (`MockMvc`) | Medium (s), requires Postgres & Redis | `BackendApplicationTests` (`@SpringBootTest` + Liquibase) |
| **`Architecture / Static Check`** | Spring Modulith boundaries (no cycles/leaks), strict TypeScript, template accessibility ESLint, bundle build, OpenAPI spec generation | Fast–Medium | `ModuleArchitectureTests`, `npm run typecheck`, `npm run lint`, `npm run build`, `./mvnw verify -DskipTests` |
| **`Contract / API Test`** | HTTP endpoints, status codes, headers (`X-Workspace-Id`), and JSON schemas match [`openapi.json`](./architecture/openapi.json) | Fast–Medium | Bruno collections (`MAINTENANCE_GUIDE.md`), Swagger UI (`/swagger-ui.html`) |
| **`E2E Test`** | Full user journey across running Angular UI -> Spring Boot API -> Postgres/Redis | Slowest, end-to-end | Browser E2E suite (Playwright / full-stack flows once UI pages exist) |
| **`Manual Test`** | Visual layout, keyboard/screen-reader usability, Swagger/Bruno smoke tests, DBeaver SQL inspection | Human verification | Browser DevTools + Swagger UI + Bruno + DBeaver (record steps in PR) |

### Good Test Habits
- Test **behavior & contracts** (inputs -> outputs / side effects), not private method call order.
- Always test **failure paths** (`401`/`403`, missing required fields, draft-form submission rejection, wrong workspace), not just happy paths.
- Never `@Disabled`, delete, or weaken a failing assertion just to make CI green — fix the root cause (code or outdated test expectation).

### How to Run Tests Locally

```bash
# 1. Start local Postgres 15 & Redis 7 dev containers (required for Integration / verify runs)
./scripts/start_dev_containers.sh up

# 2. Run backend tests
cd backend
./mvnw test                                                           # Full backend suite (Unit + Architecture + Integration)
./mvnw test -Dtest=ModuleArchitectureTests                            # Spring Modulith boundary check only
./mvnw test -Dtest=BackendApplicationTests                            # Spring Boot + Liquibase + ddl-auto: validate
./mvnw test -Dtest=SubmissionProcessorTest                            # Single test class
./mvnw test -Dtest=SubmissionProcessorTest#shouldThrowWhenDraft        # Single test method

# 3. Verify & auto-regenerate docs/architecture/openapi.json
./mvnw verify -DskipTests

# 4. Run frontend checks & tests
cd ../frontend
npm run typecheck      # Strict TypeScript check
npm run lint           # ESLint (TS + HTML accessibility)
npm test               # Vitest unit tests (single run)
npm run test:watch     # Vitest interactive watch mode
npm run build          # Production bundle check
```

*(You can also run any single backend test class or method directly inside **IntelliJ IDEA** by clicking the green ▶ arrow in the editor gutter next to the class/method name.)*

### How to Debug in IntelliJ IDEA (Breakpoints & Checkpoints)

Instead of sprinkling `System.out.println` across files and forgetting to delete them, use IntelliJ's debugger:

1. **Start in Debug Mode:**
   - Click the **Bug icon (🐞)** next to `BackendApplication` (to debug live HTTP/Swagger/Bruno requests) or right-click a JUnit test's gutter icon -> **Debug 'SubmissionProcessorTest'**.
2. **Line Breakpoints (Pause & Inspect):**
   - Click the left gutter next to a line (red dot 🔴) where you want execution to pause.
   - When execution hits that line, inspect **Variables** (exact runtime DTOs/entities), **Threads & Variables call stack** (how you got there), and **Watches** (pinned expressions).
3. **Conditional Breakpoints (Avoid Stopping on Noise):**
   - Right-click any red dot 🔴 -> enter a boolean **Condition** (e.g., `formId.toString().equals("11111111-1111-1111-1111-111111111111")` or `answers == null`). Execution only pauses when that condition is true.
4. **Logpoints / Tracepoints (Non-Suspending Checkpoints):**
   - **`Shift + Click`** the gutter (or right-click a breakpoint -> uncheck **Suspend** -> check **Evaluate and log**).
   - IntelliJ prints your expression to the Debug Console every time execution passes that line **without pausing the thread** and **without editing any source file**! Great for loops, caches, or WebSocket/async handlers.
5. **Exception Breakpoints (Catch Crashes at the Exact Throw Line):**
   - Open **Run -> View Breakpoints (`Cmd+Shift+F8`)** -> click **`+` -> Java Exception Breakpoints** -> pick e.g. `ResourceNotAccessedException` or `NullPointerException`. IntelliJ freezes right when the exception is thrown, even inside library code.
6. **Interactive Inspection & Stepping Controls:**
   - **Evaluate Expression (`Opt+F8` / `Alt+F8`):** Run arbitrary Java expressions (`form.getBlocks().size()`, `userRepository.findById(id)`) while paused at a checkpoint to verify assumptions live.
   - **Stepping:** `F8` (**Step Over** current line), `F7` (**Step Into** method call), `Shift+F8` (**Step Out** back to caller), `F9` (**Resume** until next checkpoint).
7. **Frontend (Angular) Debugging:**
   - Run `cd frontend && npm start`, open Chrome/Edge DevTools (`F12`): use **Sources** breakpoints on TypeScript components, **Network** tab (`Fetch/XHR`) to inspect `/api/...` calls proxied to `:8080`, and **Console** for client errors.

---

## 7. Git Branching Strategy & How to Use Git (Junior -> Senior)

### Production Branching Strategy (Trunk / GitHub Flow)
In modern production teams, `main` is **always protected, green, and deployable**—every change goes through a short-lived branch + Pull Request:

1. **Never commit directly to `main`** (protect `main` with PR reviews + CI checks).
2. **Branch from an up-to-date `main`:**
   ```bash
   git switch main && git pull --ff-only
   git switch -c TASK-000012-voice-timeout
   ```
3. **Keep branches short-lived (1–3 days max):** Big features sit behind feature flags or `@Profile`, merged in small vertical slices (`US-XXXXXX` / `TASK-XXXXXX`) rather than long-lived branches that cause merge hell.
4. **Update from `main` cleanly before opening a PR:** Rebase or merge `main` into your branch locally and re-run tests (`git fetch origin && git rebase origin/main`).
5. **Squash-merge (or rebase-merge) into `main` & delete the branch** immediately after merge (`delete_branch_on_merge` handles remote cleanup automatically).
6. **Hotfixes (`hotfix/TASK-XXXXXX-...` or `TASK-XXXXXX-...`):** Urgent production fixes branch directly from `main` (or the deployed release tag), get expedited review, deploy, and are immediately merged back to `main`.

### Branch Naming Convention
Always claim your 6-digit ID from [`docs/planning/INDEX.md`](./planning/INDEX.md) (starting at `000000`) and name your branch directly after what you are working on:

| Work Type | Branch Format | Examples | Commit Header Format |
| :--- | :--- | :--- | :--- |
| **Implementation Task (`TASK`)** *(default)* | `TASK-XXXXXX-<short-kebab-name>` *(optional `<prefix>/` allowed)* | `TASK-000010-add-pr-template`, `feature/TASK-000001-voice-timeout`, `bugfix/TASK-000002-draft-check` | `TASK-000010: <imperative summary>` |
| **Editing a User Story (`US`)** *(no task yet)* | `US-XXXXXX-<short-kebab-name>` *(or `docs/US-XXXXXX-...`)* | `US-000004-user-ownership`, `docs/US-000004-refine-ac` | `US-000004: <imperative summary>` |
| **Editing a Roadmap Item (`RM`)** *(no task yet)* | `RM-XXXXXX-<short-kebab-name>` *(or `docs/RM-XXXXXX-...`)* | `RM-000001-baseline-arch-docs`, `docs/RM-000002-auth-scope` | `RM-000001: <imperative summary>` |
| **Editing a Sprint (`SPRINT`)** *(no task yet)* | `SPRINT-XXXXXX-<short-kebab-name>` *(or `docs/SPRINT-XXXXXX-...`)* | `SPRINT-000002-voice-mvp`, `docs/SPRINT-000001-exit-criteria` | `SPRINT-000002: <imperative summary>` |
| **Cutting a Release (`release/`)** | `release/<x.y.z[-stage.N]>` | `release/0.0.2`, `release/0.1.0-alpha.1`, `release/1.0.0` | `release/0.1.0-alpha.1: Bump manifests for alpha` |

- **Optional prefixes (if you prefer explicit categorization on `TASK`/`US`/`RM`/`SPRINT`):** `feature/`, `bugfix/`, `hotfix/`, `refactor/`, `docs/`, `chore/`, `test/`.
- **Why support `RM` / `US` / `SPRINT` branches too?** When refining User Stories, writing an `RM` design link, or updating Sprint scope before `TASK-XXXXXX` breakdowns exist, devs shouldn't have to invent a dummy task just to pass branch checks — use the exact `RM-XXXXXX`, `US-XXXXXX`, or `SPRINT-XXXXXX` ID you are editing!

> **Automatic Branch-Name Enforcement:**
> - **Local:** Run `git config core.hooksPath .githooks` once per clone so [`.githooks/pre-push`](../.githooks/pre-push) rejects non-matching branches (e.g., `fix/...`, `wip`) before `git push`.
> - **GitHub PR Gate:** The **`Branch Name Convention`** job in [`.github/workflows/ci.yml`](../.github/workflows/ci.yml) validates PR branch names server-side too.

### Commit Message Standard

Every commit message has **two parts**: a 1-line header starting with the planning/release ID (`TASK-XXXXXX:`, or `US-XXXXXX:` / `RM-XXXXXX:` / `SPRINT-XXXXXX:` / `release/x.y.z:`), and a short bulleted body listing the changes.

```text
TASK-XXXXXX: <1-line imperative summary of what this commit does>

- <Concise change 1>
- <Concise change 2>
- <Optional: why / migration or verification note>
```

#### Rules for a Good Commit Message
1. **Header (`<ID>: <summary>` — 1 line, <= 72 chars):**
   - Start with the exact 6-digit ID from [`docs/planning/INDEX.md`](./planning/INDEX.md) (`TASK-000001:`, `US-000004:`, `RM-000001:`, `SPRINT-000002:`) or `release/x.y.z:` for release cuts.
   - Use **imperative verb mood** (*"Add"*, *"Fix"*, *"Refactor"*, *"Remove"* — completes *"If applied, this commit will..."*), **not** past tense (*"Added"*) or vague nouns (*"Updates"*).
   - No trailing period.
2. **Blank line** between the header and body (required by `git log --oneline`, GitHub, and Git tools).
3. **Body (simple, concise, bulleted list):**
   - List **what changed** in short, scannable bullets (group by area/module, don't dump file paths line-by-line).
   - Explain **why** when it isn't obvious from the diff (e.g., *"breaks form <-> submission cycle"*).
   - Note **operational impact** if any: new Liquibase changeset, updated `openapi.json`, new env var, or breaking API change.
4. **Keep commits atomic:** One task or cohesive logical step per commit. Don't mix unrelated features so `git revert` and `git bisect` stay clean.

#### Good vs. Bad Examples
```text
# BAD — useless in git log / git blame / incident debugging
fix stuff
wip
changes

# GOOD — scannable in 2 seconds
TASK-000001: Enforce workspace isolation on submission queries

- Route submission queries through IFormQueryPort.verifyFormInWorkspace
- Remove FormRepository injection from SubmissionProcessorImpl
- Add unit test covering workspace mismatch 404
```

---

### Common Git Commands (Junior -> Senior Cheat Sheet)

| Level | Command | What It Does |
| :--- | :--- | :--- |
| **Daily** | `git status` | Show current branch, staged, unstaged, and untracked files |
| **Daily** | `git switch <branch>` / `git switch -c <branch>` | Switch branch / create & switch to new branch (modern replacement for `checkout`) |
| **Daily** | `git diff` / `git diff --staged` | Inspect unstaged changes / inspect exactly what will be committed |
| **Daily** | `git add -p` | Stage changes chunk-by-chunk (prevents accidental debug code in commits) |
| **Daily** | `git commit -m "feat(scope): summary"` | Record staged snapshot locally |
| **Daily** | `git pull --ff-only` | Pull remote updates only if clean fast-forward (prevents accidental merge bubbles) |
| **Daily** | `git push -u origin HEAD` | Push current branch and set upstream tracking |
| **Intermediate** | `git log --oneline --graph --decorate -n 15` | Visualize recent commit history & branch pointers |
| **Intermediate** | `git restore <file>` / `git restore --staged <file>` | Discard unstaged edits in working tree / unstage a file safely |
| **Intermediate** | `git stash push -u -m "wip: ..."` / `git stash pop` | Temporarily shelve dirty changes (including untracked files) and restore later |
| **Intermediate** | `git fetch origin && git rebase origin/main` | Replay your branch commits cleanly on top of latest `main` |
| **Senior** | `git push --force-with-lease` | Safely force-push your own rebased feature branch (fails if someone else pushed) |
| **Senior** | `git reset --soft HEAD~1` | Undo last local commit while keeping all changes staged |
| **Senior** | `git revert <sha>` | Create a *new* commit that safely undoes a pushed commit on shared branches |
| **Senior** | `git cherry-pick <sha>` | Copy one specific commit from another branch onto your current branch |
| **Senior** | `git rebase -i origin/main` | Squash/reword/reorder messy local WIP commits before PR review |
| **Senior** | `git reflog` | View local `HEAD` movement history to recover lost commits/resets |
| **Senior** | `git bisect start` | Binary-search commit history to find which commit introduced a bug |

---

### Happy Scenarios (Everyday Workflows)

#### H1. Starting a New Feature or Bugfix
```bash
git switch main
git pull --ff-only
git switch -c TASK-000012-voice-timeout
```

#### H2. Staging Cleanly (Avoiding Accidental `System.out` / `.DS_Store` / Unrelated Edits)
```bash
git status
git diff                      # Read every line you changed
git add -p                    # Interactively approve each hunk (y/n/s)
git diff --staged             # Final check before committing
git commit -m "TASK-000012: Enforce voice idle timeout"
git push -u origin HEAD
```

#### H3. Syncing Your Branch with `main` Before Opening a PR
```bash
git fetch origin
git rebase origin/main
# Re-run tests after rebasing!
cd backend && ./mvnw test -Dtest=ModuleArchitectureTests,BackendApplicationTests
# If you already pushed this branch earlier, update remote safely:
git push --force-with-lease
```

#### H4. Cleaning Up Messy Local Commits Before Review
If you made 4 `"wip"` commits locally and haven't shared the branch:
```bash
git rebase -i origin/main
# Mark the first commit 'pick' and subsequent ones 'squash' (or 'fixup')
```

#### H5. Pulling Only One Fix from Another Branch
```bash
git log other-branch --oneline -n 10   # Find the commit SHA
git cherry-pick <commit-sha>
```

#### H6. Pausing Work Mid-Task for an Urgent Fix
```bash
git stash push -u -m "wip: form builder validation"
git switch main && git pull --ff-only
git switch -c hotfix/TASK-000013-null-slug
# ... fix, test, commit, push ...
git switch TASK-000012-voice-timeout
git stash pop
```

---

### Bad Scenarios & How to Recover (Errors, Conflicts & Mistakes)

#### B1. Merge or Rebase Conflict (`CONFLICT (content): Merge conflict in ...`)
**When it happens:** Both your branch and `main` edited the same lines of a file.
```text
<<<<<<< HEAD (or origin/main during rebase)
... incoming/current code ...
=======
... your code ...
>>>>>>> TASK-000012-voice-timeout
```
**How to fix:**
1. Open each conflicted file (`git status` lists them under `Unmerged paths`).
2. Decide which code to keep (often a combination of both!), delete all `<<<<<<<`, `=======`, `>>>>>>>` markers.
3. **Re-run tests/build** so you don't commit broken code.
4. Continue:
   ```bash
   git add <resolved-files>
   git rebase --continue    # if rebasing
   # OR: git commit         # if merging
   ```
- **Panic button (want to go back to before the conflict started?):**
  ```bash
  git rebase --abort       # or: git merge --abort
  ```

#### B2. Accidentally Coded or Committed Directly on `main`
- **Case A — Changes NOT committed yet:**
  ```bash
  git switch -c TASK-000040-my-fix        # Carries uncommitted changes to new branch!
  ```
- **Case B — Already committed locally on `main` (NOT pushed):**
  ```bash
  git branch TASK-000040-my-fix           # Save your commits on a new branch
  git reset --hard origin/main            # Reset local main back to match origin/main
  git switch TASK-000040-my-fix           # Continue working on your branch
  ```

#### B3. Typo in Last Commit Message or Forgot One File
- If **not pushed** (or on your own private feature branch):
  ```bash
  git add forgotten-file.java
  git commit --amend -m "feat(form): exact corrected message"
  # If already pushed to your own feature branch:
  git push --force-with-lease
  ```
- **Never** amend commits that are already on `main` or shared with teammates.

#### B4. Accidentally Staged or Committed a Secret / `.env` / Wrong File
- **Staged only (not committed yet):**
  ```bash
  git restore --staged path/to/secret-file
  ```
- **Committed locally (not pushed):**
  ```bash
  git reset --soft HEAD~1                 # Undo commit, keep changes staged
  git restore --staged path/to/secret-file
  # Re-commit without the secret
  ```
- **Already pushed a real API key / JWT secret:**
  > **CRITICAL:** Rewriting Git history does **not** un-leak a pushed secret! **Revoke and rotate the key immediately** in Google AI Studio / Deepgram / Cartesia / AWS / DB, then remove it from code.

#### B5. Undoing a Bad Commit Already Merged/Pushed to `main`
**Never** `git reset` and force-push `main`. Use `git revert`, which adds a clean inverse commit:
```bash
git switch main && git pull --ff-only
git switch -c fix/revert-broken-migration
git revert <bad-commit-sha>
git push -u origin HEAD   # Open PR to merge the revert
```

#### B6. Push Rejected (`! [rejected] ... non-fast-forward` / `fetch first`)
- **If you did NOT rebase** (teammates pushed to the same branch, or GitHub has commits you don't):
  ```bash
  git pull --rebase origin <branch>
  git push
  ```
- **If you intentionally rebased your own feature branch** onto `origin/main`:
  ```bash
  git push --force-with-lease   # Checks remote didn't change unexpectedly before updating
  ```

#### B7. Detached `HEAD` (`HEAD detached at a1b2c3d`)
Happens when you check out a commit SHA or tag directly instead of a branch.
- **If you haven't committed:** `git switch main`
- **If you made commits while detached:** save them immediately before switching!
  ```bash
  git switch -c feature/rescue-detached-work
  ```

#### B8. "I Ran `git reset --hard` or Deleted a Branch and Lost My Commits!"
Git keeps local snapshots for ~30+ days in the **reflog**:
```bash
git reflog -n 20                # Find the SHA before your mistake (e.g. HEAD@{2})
git switch -c rescue-lost-work <sha>
```

#### B9. Finding Which Commit Broke a Passing Test (`git bisect`)
When a test passes on an old commit (`v1.0` or `<good-sha>`) and fails today (`HEAD`):
```bash
git bisect start
git bisect bad HEAD
git bisect good <known-good-sha>
# Git checks out the middle commit; run your test, then tell Git:
git bisect good   # or: git bisect bad
# Repeat until Git prints the exact offending commit, then exit:
git bisect reset
```

### Tracing, Forensics & Niche Senior Git Commands

Senior engineers don't guess why weird code exists—they trace its exact history in seconds:

| Command | Superpower |
| :--- | :--- |
| `git blame -w -L 40,65 <file>` | Show who last touched lines 40–65 and in which commit (`-w` ignores formatting/whitespace noise) |
| `git blame -C -C <file>` | Detect lines that were **moved or copied from another file** (doesn't stop at a refactor commit!) |
| `git show <sha>` | Inspect the full commit message, author, and diff of a commit found via `blame` or `log` |
| `git log -S "<text>" -p` | **Pickaxe search:** find the exact commit that added or deleted a specific string/symbol |
| `git log -G "<regex>" -p` | Find commits whose diff lines match a regex (even if total occurrences didn't change) |
| `git log -L :methodName:<file>` | Trace the complete change history of **one specific method/function** |
| `git log --follow -p -- <file>` | Follow a file's history across renames/moves (e.g., moving a file between modules) |
| `git grep -n "<text>" <sha>` | Search code as it existed in an older commit/tag without checking it out |
| `git diff origin/main...HEAD` | Triple-dot diff: show **only** what your branch changed since branching from `main` |
| `git worktree add ../wt-hotfix main` | Check out a second branch in a separate folder simultaneously (zero stashing!) |
| `git clean -fdn` / `git clean -fd` | Preview (`-n`) and delete untracked leftover files (`-fd`) cleanly |

---

### Tracing & Power-User Scenarios (`T1`–`T6`)

#### T1. "Why Does This Weird `if` Check Exist?" (`git blame` + `git show`)
Before deleting code that looks useless, trace why it was added:
```bash
git blame -w -L 40,70 backend/src/main/java/com/reForm/backend/submission/service/SubmissionProcessorImpl.java
# Suppose line 55 shows commit 8f3a12c:
git show 8f3a12c
```
Often you'll discover a bug-fix commit message explaining an edge case you would otherwise re-introduce. *(Tip: add `-C -C` to see past file moves/copies.)*

#### T2. "Who Removed This Method / Changed `ddl-auto`?" (`git log -S` Pickaxe)
```bash
git log -S "ddl-auto" -p
# Or search by regex across diffs:
git log -G "FormRepository" --oneline
```
Shows the exact commit(s) that introduced or removed that string—essential when debugging regressions.

#### T3. "Someone Moved This File—Where Did Its History Go?" (`git log --follow`)
Plain `git log <file>` stops at a rename/move. Use `--follow`:
```bash
git log --follow --oneline -- backend/src/main/java/com/reForm/backend/form/config/FormAiDataInitializer.java
```

#### T4. "Show Every Edit Ever Made to Just One Method" (`git log -L`)
```bash
git log -L :publishForm:backend/src/main/java/com/reForm/backend/form/service/FormBuilderServiceImpl.java
```
Prints the evolution of `publishForm` alone, skipping unrelated edits in the rest of the file.

#### T5. "Urgent Hotfix or PR Review While My Workspace Is Half-Broken" (`git worktree`)
Instead of stashing 15 files and losing your IDE/build cache:
```bash
git worktree add ../reform-hotfix main
cd ../reform-hotfix
# Review PR or fix bug, run tests, commit, push...
cd ../reForm-Web-App
git worktree remove ../reform-hotfix
```

#### T6. "What Will My PR Diff Actually Show?" (`origin/main...HEAD`)
`git diff origin/main` compares against the *current* tip of `main` (which includes teammates' new commits). Triple-dot compares against your branch's merge base:
```bash
git fetch origin
git diff --stat origin/main...HEAD
```

---

### Golden Git Rules (Never Do)
- **NEVER** run `git push --force` (`-f`) — use `--force-with-lease` on your own feature branches, and **never** force-push `main`.
- **NEVER** run `git add .` blindly without checking `git status` / `git diff`.
- **NEVER** commit directly to `main` or bypass PR checks.
- **NEVER** rewrite history (`rebase`, `amend`, `reset`) on commits already shared on `main` or with another developer.

---

## 8. GitHub Issues, Projects, CI & Code Review Workflow

Our codebase uses GitHub **Issues**, **GitHub Project (`reForm Delivery Plan`)**, **Pull Requests**, **GitHub Actions CI**, and **Branch Rulesets** together so planning, code, and verification stay connected from idea to merge.

### Core Terms & Concepts

| Term | What It Means in `reForm` |
| :--- | :--- |
| **Issue** | A tracked unit of work in the repo (**Issues** tab) with a permanent number (`#7`, `#8`), title, structured fields from `.github/ISSUE_TEMPLATE/`, labels (`sprint`, `roadmap-item`, `feature`, `user-story`, `task`), and assignee. |
| **GitHub Project (`reForm Delivery Plan`)** | Project #1 linked to `KiwisCodes/reForm-Web-App`. Groups planning Issues into a clean **4-level hierarchy** (`Sprint -> Roadmap Item -> User Story -> Task`) across **Table (`View 1`) / Roadmap (`View 3`) / Board (`View 4`)** with `Status` (`Todo`, `In Progress`, `Done`), `Sprint`, `Parent issue`, and `Sub-issues progress`. |
| **Label** | Category tag on an Issue (`sprint`, `roadmap-item`, `user-story`, `task`, `bug`) used for filtering and triage. |
| **Pull Request (PR)** | A merge proposal from your `<type>/TASK-XXXXXX-<slug>` branch into `main`. Runs automated CI checks and hosts line-by-line code review before merge. |
| **Draft PR** | An early PR opened while work is still in progress (`gh pr create --draft`) to share work-in-progress diffs or check CI early without being ready to merge. |
| **Closing Keyword** | Writing `Closes #12` or `Fixes #12` in a PR description tells GitHub to automatically close Issue `#12` on merge and display the PR in the Issue's **`Linked pull requests`** column — so **never** add PRs as separate rows in Project #1. |
| **Workflow & Jobs (`.github/workflows/ci.yml`)** | Automated GitHub Actions pipeline triggered on `push` to `main`, `pull_request` targeting `main`, and manual `workflow_dispatch`. Runs `Branch Name Convention`, `Backend` (`./mvnw test` + JaCoCo coverage), and `Frontend` (`typecheck`, `lint`, `format:check`, `test:coverage`, `build`), using `concurrency` to cancel stale PR runs. |
| **Check Run** | The pass/fail result reported by each CI job on a commit or PR (`Branch Name Convention`, `Backend (Spring Boot + Modulith + Liquibase)`, and `Frontend (Angular 21 Typecheck, Lint, Test, Build)`). |
| **Branch Ruleset (`Protect main branch`)** | Active server-side protection on `main`: blocks direct pushes/deletions/force-pushes, requires a PR with **1 approving review** (stale reviews dismissed on push, threads resolved), allows only **Squash / Rebase** merges (auto-deleting merged head branches), requires the branch to be up-to-date with `main`, and blocks merging unless all 3 CI checks pass. |

### Developer Day-to-Day Workflow (End-to-End)

*(For the full step-by-step guide on writing `SPRINT -> RM -> US -> TASK` docs and managing Project #1 via **GitHub Web UI** or **`gh` CLI**, see [`docs/planning/README.md`](./planning/README.md).)*

1. **Pick or create an Issue (Never Leave Orphan Tasks):**
   - Check Project #1 (**reForm Delivery Plan**) under `Todo`, or create a `TASK-XXXXXX` Issue using [`.github/ISSUE_TEMPLATE/03-task.yml`](../.github/ISSUE_TEMPLATE/03-task.yml), link its **Parent** (`US-XXXXXX`) via Sub-issues, add it to **reForm Delivery Plan**, and set `Sprint`.
   - Claim your 6-digit `TASK-XXXXXX` ID in [`docs/planning/INDEX.md`](./planning/INDEX.md) and move the Project card to **`In Progress`**.
2. **Branch cleanly from fresh `main`:**
   ```bash
   git switch main && git pull --ff-only
   git switch -c TASK-000004-add-voice-timeout   # or RM-XXXXXX-..., US-XXXXXX-..., release/x.y.z
   ```
3. **Implement & verify locally before pushing:**
   - Backend: `./scripts/start_dev_containers.sh up && cd backend && ./mvnw test`
   - If you changed REST endpoints/DTOs: run `cd backend && ./mvnw verify -DskipTests` to regenerate formatted [`docs/architecture/openapi.json`](./architecture/openapi.json).
   - Frontend: `cd frontend && npm run typecheck && npm run lint && npm test && npm run build`
4. **Push & open a Pull Request:**
   ```bash
   git push -u origin HEAD
   gh pr create --base main --title "TASK-000004: Add voice timeout" --body "Closes #<issue-number>"
   ```
   - `Closes #<issue>` links the PR automatically in the Task's **`Linked pull requests`** column — **do NOT add the PR itself as a separate Project row** (keeps the 4-level tree clean).
   - GitHub pre-fills [`.github/pull_request_template.md`](../.github/pull_request_template.md) on every new PR — complete the **Pre-Review Local Checklist** (target branch `main`, line-by-line `git diff` self-review, tests + coverage, local Swagger/Bruno/DBeaver smoke test, doc/OpenAPI updates) before requesting review.
5. **Watch CI & handle review:**
   - Run `gh pr checks --watch` (or check the bottom of the PR on GitHub).
   - If a check fails, inspect with `gh run view <run-id> --log-failed` (or click **Details** on the failed check), fix locally, and push another commit to the same branch (`concurrency` cancels the old run automatically).
6. **Squash-merge & clean up:**
   - Once CI is green and reviews pass, **Squash and merge** -> delete the remote branch -> GitHub automatically closes the linked Issue (`Done`) -> locally run `git switch main && git pull --ff-only && git branch -d <branch>`.

### Team Lead / Tech Lead Workflow

1. **Sprint -> Roadmap -> Story Decomposition:**
   - Plan each Sprint (`SPRINT-XXXXXX`), create 1-aspect `RM-XXXXXX` (holding Architecture/Data Model/Analysis links) and `US-XXXXXX` docs + Issues using `.github/ISSUE_TEMPLATE/`, claim IDs in [`docs/planning/INDEX.md`](./planning/INDEX.md), and link every child via GitHub **Sub-issues** (`Parent issue`) so Project #1 displays clean collapsible trees (`SPRINT -> RM -> US -> TASK`).
   - Run Three Amigos refinement on every User Story so its **Description**, **Functional & Non-Functional AC tables**, and **How to Test** column are filled before moving it to **`Todo`** / Ready (see [`docs/planning/README.md`](./planning/README.md)).
2. **Board Triage & Project Automation:**
   - Use **reForm Delivery Plan** Table (`View 1`), Roadmap (`View 3`), and Board (`View 4`) during planning/standups to inspect `Sub-issues progress`, monitor `Todo` / `In Progress` WIP, and remove any stray standalone PR rows.
   - Keep built-in Project **Workflows** enabled (auto-set status to `Done` when an Issue closes or PR merges).
3. **Code Review & Quality Gate Governance:**
   - Review PRs against the checklist below (`ModuleArchitectureTests`, Liquibase forward-only SQL, `@Profile("mock")` parity, `@PreAuthorize`, `workspaceId` scoping, frontend strict types/a11y).
   - Maintain **Protect main branch** in GitHub **Settings -> Rules -> Rulesets** (for teams of 2+, raise `required_approving_review_count` from `0` to `1` and enable code-owner/stale-review dismissal if desired).

### Quick `gh` CLI Cheat Sheet

| Goal | Command |
| :--- | :--- |
| Create task issue & add to Project #1 | `gh issue create --label task` -> `gh project item-add 1 --owner KiwisCodes --url <issue-url>` |
| Link child issue under parent (Sub-issue) | `cid=$(gh api repos/KiwisCodes/reForm-Web-App/issues/<child> --jq '.id') && gh api --method POST repos/KiwisCodes/reForm-Web-App/issues/<parent>/sub_issues -F sub_issue_id=$cid` |
| Update Project item `Status` / `Sprint` | `gh project item-edit --project-id PVT_kwHOCEa5Kc4BvidA --id <item-id> --field-id <field-id> --single-select-option-id <opt-id>` |
| Open PR for current branch | `gh pr create --base main --title "TASK-XXXXXX: ..." --body "Closes #<issue>"` |
| Watch PR CI checks live | `gh pr checks --watch` |
| Inspect failed CI logs | `gh run list --limit 5` -> `gh run view <run-id> --log-failed` |
| Squash-merge green PR & clean branch | `gh pr merge --squash --delete-branch` |

---

## 9. Documentation & Code Review Workflow

### Documentation & Diagrams
- Follow [`docs/README.md`](./README.md) for planning (`SPRINT -> RM -> US -> TASK`), optional detail analysis, architecture/ADRs, external interfaces, and logical/physical data models.
- Keep `docs/knowledge/<your-initials>/` strictly for your own **personal study/learning notes** — never put official specs, ADRs, API contracts, or data models only in `docs/knowledge/`.
- Create diagrams using **`/diagram-design`** ([cathrynlavery/diagram-design](https://github.com/cathrynlavery/diagram-design)), save `.html` (and optional `.png`/`.svg`) in `docs/diagrams/`, and link them from the Markdown doc.
- Never edit `docs/architecture/openapi.json` manually—run `cd backend && ./mvnw verify -DskipTests`.

### Pre-PR Self-Review Checklist
- [ ] Code respects Spring Modulith boundaries (`ModuleArchitectureTests` passes)
- [ ] Any DB schema change has a new Liquibase SQL file and passes `ddl-auto: validate`
- [ ] New external dependencies work under `SPRING_PROFILES_ACTIVE=mock`
- [ ] REST changes regenerated `docs/architecture/openapi.json`
- [ ] Auth (`@PreAuthorize`) and tenant isolation (`workspaceId`) verified
- [ ] No leftover debug logs, secrets, dead code, or `any` types
- [ ] Unit/integration tests cover both happy path and failure cases

---

## 10. Versioning & Release Strategy (SemVer + Release Stages)

We follow **Semantic Versioning (`X.Y.Z[-stage.N]`)**:
- **`X` (MAJOR):** `0` while pre-V1 (`0.x.y` allows breaking API/DB changes while iterating). Becomes **`1.0.0`** at public V1 GA launch; afterwards bump `X` (`2.0.0`) only for breaking changes.
- **`Y` (MINOR):** Backward-compatible features or promoting to the next release milestone (`0.1.0` -> `0.2.0`).
- **`Z` (PATCH):** Bug fixes, security fixes, or infrastructure chores with no new user features (`0.0.1` -> `0.0.2`).
- **`-alpha.N` / `-beta.N` / `-rc.N`:** Pre-release stage + monotonic build number (never reuse a tag).

### Release Ladder

Right now `backend/pom.xml` starts at `0.0.1-SNAPSHOT` and `frontend/package.json` at `0.0.0` (pre-Alpha baseline):

| Stage / Tag | Audience | What Must Work Before Tagging | Mapped Focus (`RM` / Scope) |
| :--- | :--- | :--- | :--- |
| **`0.0.x`** *(Baseline)* | Team only | Local Docker, Liquibase, Modulith tests, CI skeleton, and docs foundation work. | `SPRINT-000000` (`RM-000000`) |
| **`0.1.0-alpha.N`** *(Internal Alpha)* | Only teammates | Core Happy Path works end-to-end (create form -> submit/voice sync -> view submission); rough UI OK. | Sprint 1+ core `RM`s |
| **`0.2.0-beta.N`** *(Closed/Public Beta)* | Early external testers | Security/IDOR fixes closed, polished Stitch UI, Google OAuth, credit hard gate enforced, error handling solid. | Beta hardening Sprints |
| **`1.0.0-rc.N`** *(Release Candidate)* | Pre-launch QA freeze | Zero new features; bugfixes only, latency checks, full E2E/manual QA pass. | Pre-GA stabilization |
| **`1.0.0`** *(GA / V1 Launch)* | Public SaaS users | Self-serve billing (Stripe), exports/webhooks, stable OpenAPI contract (`openapi.json`), Git tag `v1.0.0`. | GA release Sprints |

### When to Bump What

| Situation | Before -> After | Rule |
| :--- | :--- | :--- |
| **Normal daily PRs (`TASK-XXXXXX`)** | **Do NOT bump** | Never bump `pom.xml` / `package.json` on daily PRs (prevents merge conflicts). Bump only when cutting a release milestone. |
| **Pre-Alpha foundation / bugfix drop** | `0.0.1` -> `0.0.2` | Bugfix, security hardening, or DevOps/docs checkpoint before Alpha (`PATCH`). |
| **First internal end-to-end MVP test cut** | `0.0.x` -> `0.1.0-alpha.1` | Core Voice-Visual Sync happy path works internally (`MINOR` + `-alpha.1`). |
| **New fix or slice inside Alpha/Beta/RC** | `-alpha.1` -> `-alpha.2` | Increment only the `.1 -> .2` counter for each test build in that stage. |
| **Promoting Alpha -> Beta -> RC -> GA** | `0.1.0-alpha.N` -> `0.2.0-beta.1` -> `1.0.0-rc.1` -> `1.0.0` | Bump only when all exit criteria for the next stage are verified. |
| **Post-V1 releases** | `1.0.0` -> `1.0.1` / `1.1.0` / `2.0.0` | Patch for fixes, Minor for backward-compatible features, Major for breaking API/contract changes. |

### Where Versions & Release Scope Live
- **Sprint & `RM` docs:** Track `> **Target Release:** ...` inside `sprint.md` and `roadmap-item.md` under `docs/planning/`.
- **Code manifests & Git:** Updated together during a release cut in `backend/pom.xml`, `frontend/package.json`, Git tag `vX.Y.Z...`, and GitHub Milestones/Releases (see [`MAINTENANCE_GUIDE.md` §3](./MAINTENANCE_GUIDE.md#cutting-a-release-tagging--version-bumps)).
