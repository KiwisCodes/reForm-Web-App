# [US-000000] Reproducible Local Dev, CI Skeleton & Docs Workflow

> **Registry:** Claimed from [`docs/planning/INDEX.md`](../../../INDEX.md)
> **Status:** `Done`
> **Parent Roadmap Item:** [RM-000000: Platform Foundation & Engineering Baseline](../roadmap-item.md)
> **Assignee:** Platform / Architecture Team

---

## 1. Links & Traceability
- **Parent Roadmap Item:** [RM-000000](../roadmap-item.md)
- **Child Task Breakdowns:**
  - [TASK-000000: Modular Monolith, Mock AI, Liquibase & Docs Baseline](./tasks/TASK-000000-modular-monolith-and-docs-baseline.md)
  - [TASK-000001: GitHub Actions CI, Issue Templates & Refined User Story Format](./tasks/TASK-000001-github-ci-and-issue-templates.md)
  - [TASK-000002: Unwrap functionDeclarations in SessionContextServiceToolDeclarationTest](./tasks/TASK-000002-tool-declaration-test-fix.md)
  - [TASK-000003: Format openapi.json & Document GitHub Project/CI Workflows](./tasks/TASK-000003-openapi-format-and-github-docs.md)
  - [TASK-000004: Simplify ci.yml & Disable Ruleset Temporarily](./tasks/TASK-000004-simplify-ci-workflow.md)
  - [TASK-000005: Local & CI Branch-Name Enforcement & Roadmap Label Fix](./tasks/TASK-000005-branch-name-enforcement.md)
  - [TASK-000006: Clean Up Unplanned Modules, Add Rollbacks, & Prepare SPRINT-000001 Plan](./tasks/TASK-000006-cleanup-sprint-hierarchy-and-sprint1-plan.md)
  - [TASK-000007: Fix GitHub Project Hierarchy & Document Planning + GitHub Project Workflows](./tasks/TASK-000007-fix-github-project-hierarchy-and-docs.md)
  - [TASK-000008: Streamline Planning Hierarchy to 4 Levels (Drop Feature Layer)](./tasks/TASK-000008-streamline-planning-to-4-levels.md)
  - [TASK-000009: Enable Production CI, Code Coverage Gates, Branch Ruleset & Merged Branch Cleanup](./tasks/TASK-000009-production-ruleset-ci-and-coverage.md)
  - [TASK-000010: Add Pull Request Template with Pre-Review Local Verification Checklist](./tasks/TASK-000010-add-pr-template.md)
- **API Contract:** [OpenAPI](../../../../architecture/openapi.json)

---

## 2. Description

### 2.1 User Story Statement
- **As a** developer or team lead onboarding onto `reForm`,
- **I want** a keyless local environment, strict module/DB guardrails, formatted OpenAPI docs, and clear GitHub planning/CI templates,
- **so that** I can run, test, document, and ship features without setup friction or accidental architecture regressions.

### 2.2 Context & Problem
Early codebase development lacked Liquibase migrations, keyless AI mocking, enforced module boundaries, Angular 21 scaffolding, CI pipelines, and standardized planning/Git workflows.

### 2.3 Scope & Preconditions
- **Preconditions:** Docker, JDK 21+, Node 22, Git, and `gh` CLI available locally.
- **In Scope:** Spring Modulith ports/events, Liquibase `001-initial-schema.sql`, `mock` profile adapters, Angular 21 setup, OpenAPI generation, GitHub templates/CI, `.githooks/pre-push`, and `docs/`.
- **Out of Scope (Explicitly Excluded):** Business feature stories (`RM-000001+`).

### 2.4 UI / UX & API Notes
- **Frontend:** Angular 21 standalone/zoneless app under `frontend/` (`typecheck`, `lint`, `test`, `build`).
- **Backend / REST:** OpenAPI 3.1.0 contract auto-generated into `docs/architecture/openapi.json` during `cd backend && ./mvnw verify -DskipTests`.
- **Mock Profile Behavior (`SPRING_PROFILES_ACTIVE=mock`):** Simulates Gemini REST, Gemini Live, and Cascaded Voice flows without external keys.

---

## 3. Acceptance Criteria

### 3.1 Functional Acceptance Criteria

| AC ID | Category | Scenario (`Given` / `When` / `Then`) | Expected Result / Observable Proof | How to Test |
| :--- | :--- | :--- | :--- | :--- |
| `AC-F1` | Local Mock Boot | **Given** Postgres 15 & Redis 7 containers are running **When** running backend with `mock` profile **Then** app and Liquibase migrations boot cleanly without API keys | `MockProfileContextTests` passes (`0` secrets needed) | `Integration Test` (`./mvnw test`) |
| `AC-F2` | OpenAPI Generation | **Given** Spring controllers exist **When** running `cd backend && ./mvnw verify -DskipTests` **Then** formatted OpenAPI JSON writes to `docs/architecture/openapi.json` | 1,183-line pretty-printed `openapi.json` (`13` paths) | `Architecture / Static Check` (`./mvnw verify -DskipTests`) |
| `AC-F3` | Branch Naming Guard | **Given** `.githooks/pre-push` is enabled **When** pushing a branch named `fix/...` instead of `bugfix/TASK-XXXXXX-...` **Then** push fails immediately with guidance | Non-zero exit (`1`) and hint message | `Manual Test` / Shell check |

### 3.2 Non-Functional Acceptance Criteria

| AC ID | Quality Attribute | Requirement / Threshold (`Given` / `When` / `Then`) | Verification Metric / Constraint | How to Test |
| :--- | :--- | :--- | :--- | :--- |
| `AC-N1` | Module Isolation | **Given** Spring Modulith modules **When** verifying cross-module imports **Then** zero entity/repository leaks or cycles exist | `ModuleArchitectureTests` passes | `Architecture / Static Check` (`./mvnw test`) |
| `AC-N2` | Frontend Strictness | **Given** Angular 21 workspace **When** running typecheck, lint, unit tests, and build **Then** all checks pass | `typecheck`, `lint`, `test` (`2/2`), `build` exit `0` | `Architecture / Static Check` + `Unit Test` |
| `AC-N3` | Repo Hygiene | **Given** `.gitignore` & `.env.example` **When** adding IDE/env files **Then** `.idea/` and `.env` remain untracked | `git status` excludes secrets & IDE metadata | `Manual Test` |
