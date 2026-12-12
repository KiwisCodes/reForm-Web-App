# [FEAT-000000] Modular Monolith, DevOps & Delivery Workflow

> **Registry:** Claimed from [`docs/planning/INDEX.md`](../../../INDEX.md)
> **Status:** `Done`
> **Parent Roadmap Item:** [RM-000000: Platform Foundation & Engineering Baseline](../roadmap-item.md)
> **Feature Owner:** Platform / Architecture Team

---

## 1. Links & Traceability
- **Parent:** [RM-000000](../roadmap-item.md)
- **Child User Stories:**
  - [US-000000: Reproducible Local Dev, CI Skeleton & Docs Workflow](./US-000000-repo-ci-and-docs-workflow/user-story.md)
- **Architecture & Contracts:**
  - [OpenAPI Spec](../../../../architecture/openapi.json)
  - [Dormant FormAi Profile](../../../../architecture/dormant-form-ai-profile.md)
  - [AGENTS.md](../../../../../AGENTS.md)

---

## 2. Summary & User Value
Delivers the core architectural guardrails (Spring Modulith, Liquibase, `mock` AI adapters, Angular 21 baseline) and GitHub delivery workflow (Issue templates, Project board, CI workflow, branch-name hook, and developer handbooks) so feature development scales safely.

## 3. Functional Overview & Modules Impacted
- **Backend Modules (`com.reForm.backend`):** `core`, `user`, `form`, `submission`, `auth`, `ai`, `config`
- **Frontend Feature Areas (`frontend/src/app/`):** `core`, `shared`, `features`
- **Tooling & Governance:** `.github/workflows/ci.yml`, `.github/ISSUE_TEMPLATE/`, `.githooks/pre-push`, `scripts/start_dev_containers.sh`, `docs/`

## 4. Feature Acceptance Criteria
- [x] `ModuleArchitectureTests` and `MockProfileContextTests` pass with zero API keys
- [x] Liquibase manages Postgres schema (`ddl-auto: validate`)
- [x] `docs/architecture/openapi.json` regenerates formatted JSON via `cd backend && ./mvnw verify -DskipTests`
- [x] GitHub Issues, Project #1 (**reForm Delivery Plan**), CI workflow, and `.githooks/pre-push` are documented and ready

## 5. Rollout, Feature Flags & Fallbacks
- External AI/voice integrations default to `@Profile("mock")` when `SPRING_PROFILES_ACTIVE=mock`.
- GitHub Actions runs manually (`workflow_dispatch:`) and `Protect main branch` Ruleset starts `disabled` until the team turns automatic PR enforcement back on.
