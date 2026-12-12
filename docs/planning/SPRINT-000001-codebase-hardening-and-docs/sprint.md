# [SPRINT-000001] Existing Codebase Exploration, Hardening & Documentation

> **Registry:** Claimed from [`docs/planning/INDEX.md`](../INDEX.md)
> **Status:** `Planned`
> **Target Release:** `0.0.2` *(Pre-Alpha Hardening Checkpoint)*
> **Timebox:** `2026-12-12` -> `2026-12-26` (2 weeks)
> **Lead:** Platform / Backend Team

---

## 1. Links & Traceability
- **Roadmap Items (`RM`) in This Sprint:**
  - [RM-000001: Baseline Architecture, Data Model & Diagram Docs](./RM-000001-baseline-architecture-and-data-docs/roadmap-item.md)
  - [RM-000002: Auth, User & Workspace Security Hardening](./RM-000002-auth-and-user-hardening/roadmap-item.md)
  - [RM-000003: Form, Submission & Error Contract Cleanup](./RM-000003-form-and-submission-cleanup/roadmap-item.md)
- **GitHub Project:** [reForm Delivery Plan](https://github.com/users/KiwisCodes/projects/1)
- **Diagrams (`/diagram-design`):**
  - Interactive HTML: [Sprint 000001 Timeline](../../diagrams/sprint-000001-timeline.html) *(create during RM-000001)*

---

## 2. Sprint Goal & Definition of Success
Explore, document, and harden the existing backend core (`auth`, `user`, `form`, `submission`, `core`) so every database table, security boundary, validation rule, and REST contract is verified, structured, and documented **before** building new frontend pages or rebuilding AI/rate-limiting subsystems.

- **Target Outcome:** Zero known security/logging/validation defects in `user`, `auth`, `form`, and `submission`; full baseline ADRs, LDM/PDM data models, and `/diagram-design` visuals published in `docs/`.
- **Demo / Verification Goal:** Walkthrough of docs + diagrams, green `ModuleArchitectureTests` & `BackendApplicationTests`, unit/MockMvc test coverage for Auth/User/Form/Submission edge cases, and Bruno API smoke test against the updated `openapi.json`.

## 3. Scope & Carryover Boundaries
- **Committed `RM`s (Focused 1-Aspect Items):**
  - `RM-000001`: Baseline Architecture, Data Model & Diagram Docs
  - `RM-000002`: Auth, User & Workspace Security Hardening
  - `RM-000003`: Form, Submission & Error Contract Cleanup
- **Explicitly Deferred to Next Sprint (`SPRINT-000002+`):**
  - Angular 21 UI pages (`auth`, `workspace`, `form-builder`, `form-runner`, `submissions`)
  - Rebuilding the `ai/` voice/chat module and Bucket4j rate limiting from design docs
  - Google OAuth2 login, credit ledger / Stripe billing, and `pgvector` document RAG

## 4. Sprint Exit Criteria
- [ ] All `RM-000001`..`RM-000003` Features and User Stories pass their Functional & Non-Functional AC tables
- [ ] Backend tests pass (`cd backend && ./mvnw test`, including `ModuleArchitectureTests` & `BackendApplicationTests`)
- [ ] Frontend checks pass (`cd frontend && npm run typecheck && npm run lint && npm test && npm run build`)
- [ ] Any Liquibase migrations include `--rollback` SQL and `openapi.json` is regenerated via `./mvnw verify -DskipTests`
- [ ] All GitHub Issues for `SPRINT-000001` are closed / `Done` on **reForm Delivery Plan**

---

## 5. Diagram Guidance (`/diagram-design`)
Use [`/diagram-design`](https://github.com/cathrynlavery/diagram-design) to create:
- **`timeline`** or **`gantt`**: Sequencing `RM-000001`, `RM-000002`, and `RM-000003` across the 2-week Sprint.

## 6. How to Ask for Review
1. Confirm each `RM` breaks cleanly into `FEAT -> US -> tasks/TASK` with testable Functional + NFR AC tables.
2. Open Sprint planning review tagging teammates and check:
   - *Are all existing codebase security and validation bugs captured in `RM-000002` and `RM-000003`?*
   - *Do the deferred items cleanly stay out of `SPRINT-000001`?*
