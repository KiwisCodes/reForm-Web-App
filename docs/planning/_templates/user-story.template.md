# [US-000000] <User Story Title>

> **Registry:** Claim the next `US-XXXXXX` ID from [`docs/planning/INDEX.md`](../../../INDEX.md) (isolated counter starting at `000000`).
> **Status:** `Draft` | `Refining` | `Ready` | `In Progress` | `In Review` | `Done`
> **Parent Roadmap Item:** [RM-000000: <Roadmap Item Title>](../roadmap-item.md)
> **Assignee:** <Developer>

---

## 1. Links & Traceability
- **Parent Roadmap Item:** [RM-000000](../roadmap-item.md)
- **Child Task Breakdowns:**
  - [TASK-000000: <Task Title>](./tasks/TASK-000000-<slug>.md)
- **Detail Analysis:** [Analysis](../../../../analysis/<slug>.md)
- **API / Interface Contract:** [OpenAPI](../../../../architecture/openapi.json) | [Interface Spec](../../../../architecture/<slug>.md)
- **Diagrams (`/diagram-design`):**
  - Interactive HTML: [User Flow](../../../../diagrams/us-xxx-flow.html)
  <!-- Optional if exported as image: ![User Flow](../../../../diagrams/us-xxx-flow.png) -->

---

## 2. Description

### 2.1 User Story Statement
- **As a** `<user role / persona (e.g., FORM_BUILDER, FORM_FILLER, ADMIN)>`,
- **I want** `<capability / action>`,
- **so that** `<measurable user or business outcome>`.

### 2.2 Context & Problem
Describe why this slice exists right now, what user friction or gap it solves, and what triggers this flow.

### 2.3 Scope & Preconditions
- **Preconditions:** What must already exist (authenticated user, workspace role, published form, seed data, feature flag)?
- **In Scope:**
  - ...
- **Out of Scope (Explicitly Excluded):**
  - ...

### 2.4 UI / UX & API Notes
- **Frontend Routes / Components:** `frontend/src/app/features/...`
- **Backend Endpoints / WebSocket Events:** `POST /api/v1/...` or `/ws/...`
- **Mock Profile Behavior (`SPRING_PROFILES_ACTIVE=mock`):** How this story works locally without external API keys.

---

## 3. Acceptance Criteria

> Every Acceptance Criterion must be verifiable and have an explicit test method in the **How to Test** column (see [Section 4](#4-test-type-definitions)).

### 3.1 Functional Acceptance Criteria

| AC ID | Category | Scenario (`Given` / `When` / `Then`) | Expected Result / Observable Proof | How to Test |
| :--- | :--- | :--- | :--- | :--- |
| `AC-F1` | Happy Path | **Given** `<initial state>` **When** `<user/system action>` **Then** `<outcome>` | `<HTTP 200/201, DB state, UI update>` | `Integration Test` (`MockMvc`) + `Unit Test` (`Vitest`) |
| `AC-F2` | Validation & Edge Case | **Given** `<invalid/empty/boundary input>` **When** `<action>` **Then** `<validation error>` | `<HTTP 400 / inline error, no DB mutation>` | `Unit Test` (JUnit 5 / Vitest) |
| `AC-F3` | Authorization & Isolation | **Given** `<unauthorized user or other workspace>` **When** `<action>` **Then** `<access denied>` | `<HTTP 403 / 401 via @PreAuthorize, no data leak>` | `Integration Test` (`@WithMockUser` / security test) |
| `AC-F4` | Failure / Fallback | **Given** `<external AI/network/timeout failure>` **When** `<action>` **Then** `<graceful recovery>` | `<Fallback response, clean UI error banner>` | `Unit Test` (mocked adapter) + `Manual Test` |

### 3.2 Non-Functional Acceptance Criteria

| AC ID | Quality Attribute | Requirement / Threshold (`Given` / `When` / `Then`) | Verification Metric / Constraint | How to Test |
| :--- | :--- | :--- | :--- | :--- |
| `AC-N1` | Security & Multi-Tenancy | **Given** any authenticated API call **When** accessing workspace/form resources **Then** identity comes only from `AuthenticatedUser` and queries scope by `workspaceId` | Zero IDOR/cross-tenant leaks; no secrets logged | `Integration Test` + Code Review |
| `AC-N2` | Performance & Concurrency | **Given** `<normal/peak load or live audio stream>` **When** `<action executes>` **Then** response completes within `<e.g., p95 < 300ms>` without blocking WS frame threads | No blocking DB/HTTP calls on WebSocket threads (`@Async` events used) | `Integration Test` / `Manual Test` (latency/thread check) |
| `AC-N3` | Architecture & Data Integrity | **Given** changes to modules or schema **When** tests and build run **Then** Modulith boundaries, Liquibase schema, and `mock` profile remain intact | `ModuleArchitectureTests`, `BackendApplicationTests`, `ddl-auto: validate` pass | `Architecture / Static Check` (`./mvnw test`) |
| `AC-N4` | Accessibility & Frontend Quality | **Given** UI changes in Angular 21 **When** interacting via keyboard or screen reader **Then** controls remain reachable and semantic | `eslint` a11y rules pass; `tsc --noEmit` & `npm run build` pass | `Architecture / Static Check` + `Manual Test` (keyboard/a11y) |
| `AC-N5` | Observability & Error Handling | **Given** a runtime exception or failed external call **When** the request fails **Then** structured error (`ProblemDetail`) and MDC session logs are emitted | Clear log entry with correlation/session ID; no stack trace leaked to client | `Unit Test` / `Manual Test` (Bruno + logs) |

---

## 4. Test Type Definitions

Use these exact labels in the **How to Test** column above so engineering and QA agree on proof before coding starts:

| Test Type | What It Verifies | Tools & Location in `reForm` |
| :--- | :--- | :--- |
| **`Unit Test`** | Isolated business logic, validation, state transitions, and Angular signals/components with mocked dependencies | Backend: JUnit 5 + Mockito (`backend/src/test`); Frontend: Vitest (`frontend/src/**/*.spec.ts`) |
| **`Integration Test`** | Real Spring context wiring, Liquibase + Postgres (`ddl-auto: validate`), Redis, `@PreAuthorize`, HTTP serialization (`MockMvc`), `mock` profile startup | Backend: `@SpringBootTest` / `BackendApplicationTests` (`backend/src/test`) |
| **`Architecture / Static Check`** | Module boundary enforcement, strict TypeScript, template accessibility lint, production bundle, OpenAPI generation | `ModuleArchitectureTests`, `npm run typecheck`, `npm run lint`, `npm run build`, `./mvnw verify` |
| **`Contract / API Test`** | Request/response payloads match `docs/architecture/openapi.json` or WebSocket frame schemas | Bruno collections (`MAINTENANCE_GUIDE.md`), Swagger UI, schema assertions |
| **`E2E Test`** | Full multi-step user journey across live Angular UI + Spring Boot API + Postgres/Redis | Full-stack browser test / automated end-to-end flow |
| **`Manual Test`** | Visual layout, voice mic/audio UX, keyboard/screen-reader navigation, or DB inspection that requires human verification | Browser DevTools + Swagger UI + Bruno + DBeaver (record test steps & result in PR) |

---

## 5. Story Refinement Checklist (Definition of Ready)

Move status from `Draft` -> `Refining` -> `Ready` only when **all** items below are checked:
- [ ] Story represents one vertical, shippable slice (small enough to finish in 1–3 days; split if larger).
- [ ] **Description** (User Story, Context, Preconditions, Scope/Out of Scope, UI & API notes) is unambiguous.
- [ ] **Functional ACs** cover Happy Path, Validation/Edge cases, Authorization/Multi-tenancy, and Failure/Fallback.
- [ ] **Non-Functional ACs** specify Security, Performance, Architecture/Liquibase/`mock` compliance, Accessibility, and Observability targets.
- [ ] Every row in both AC tables defines a concrete entry in **How to Test**.
- [ ] Dependencies (backend ports, migrations, `openapi.json`, external APIs) are resolved or mocked cleanly.
- [ ] Story is broken down into `TASK-XXXXXX` files inside `./tasks/` (`./tasks/TASK-000000-<slug>.md`).

---

## 6. Diagram Guidance (`/diagram-design`)
Use [`/diagram-design`](https://github.com/cathrynlavery/diagram-design) to create:
- **`flowchart`**: Branching validation, authorization, and error-handling paths.
- **`sequence`**: Request/WebSocket message flow between Browser, Spring Boot, Redis/DB, and AI adapters.

## 7. How to Ask for Review
1. Confirm every Functional and Non-Functional AC row has a concrete **How to Test** method and satisfies the Refinement Checklist above.
2. Break the story into Task Breakdown files under `./tasks/` (`TASK-XXXXXX-<slug>.md`).
3. Open a PR or refinement review tagging **Product Owner**, **Backend/Frontend Peer**, and **QA**:
   - *Are Functional and Non-Functional ACs unambiguous, complete, and testable?*
   - *Does every AC row map to the right test level (`Unit`, `Integration`, `Architecture/Static`, `Contract`, `E2E`, `Manual`)?*
   - *Is the story small enough to ship as an independent vertical slice?*
