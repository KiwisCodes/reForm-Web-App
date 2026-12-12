# [RM-000000] Platform Foundation & Engineering Baseline

> **Registry:** Claimed from [`docs/planning/INDEX.md`](../../INDEX.md)
> **Status:** `Done`
> **Parent Sprint:** [SPRINT-000000: Platform Foundation & Tooling Baseline](../sprint.md)
> **Target Release:** `0.0.1` *(Foundation Baseline)*
> **Owner:** Platform / Architecture Team
> **Target Window:** Initial Baseline (Pre-Feature Delivery)

---

## 1. Links & Traceability
- **Parent Sprint:** [SPRINT-000000](../sprint.md)
- **Child User Stories:**
  - [US-000000: Reproducible Local Dev, CI Skeleton & Docs Workflow](./US-000000-repo-ci-and-docs-workflow/user-story.md)
- **Engineering Guides:**
  - [AGENTS.md](../../../../AGENTS.md)
  - [PROGRAMMING_GUIDELINES.md](../../../PROGRAMMING_GUIDELINES.md)
  - [MAINTENANCE_GUIDE.md](../../../MAINTENANCE_GUIDE.md)
- **Architecture & Contracts:**
  - [OpenAPI Spec](../../../architecture/openapi.json)
  - [Dormant FormAi Profile](../../../architecture/dormant-form-ai-profile.md)

---

## 2. Problem Statement & Business Goal
- **Problem:** Before shipping user-facing form builder and AI voice features quickly with a team, the codebase lacked strict Spring Modulith module boundaries, database migrations, a keyless local `mock` mode, frontend scaffolding, CI workflows, and standardized planning/engineering documentation.
- **Goal / Outcome:** Establish a reliable, reproducible local dev and CI baseline so any developer can boot the app without external API keys, verify boundaries and schema safety automatically, and ship vertical slices cleanly.
- **Target Personas:** Developers (`backend`, `frontend`), Tech Leads, and AI coding agents.

## 3. Success Metrics (KPIs)
- Spring Modulith boundary verification (`ModuleArchitectureTests`) passes on every test run (`0` cross-module entity/repo leaks).
- Keyless local development (`SPRING_PROFILES_ACTIVE=mock`) boots and passes `MockProfileContextTests` with local Postgres 15 & Redis 7 containers.
- Angular 21 frontend builds and passes `typecheck`, `lint`, `test`, and `build` cleanly.

## 4. Scope
- **In Scope:**
  - Spring Modulith boundaries + Liquibase initial schema (`ddl-auto: validate`)
  - Keyless `mock` AI/voice adapters + `scripts/start_dev_containers.sh`
  - Angular 21 standalone/zoneless frontend foundation
  - GitHub Issues, Project (**reForm Delivery Plan**), CI skeleton, `.githooks/pre-push`, and `docs/` templates
- **Out of Scope (Non-Goals):**
  - End-user product UI features (tracked in `RM-000001+`)
  - Production cloud deployment / Terraform infrastructure

## 5. Risks & Dependencies
| Risk / Dependency | Impact | Mitigation / Owner |
| :--- | :--- | :--- |
| Schema drift between JPA entities and SQL | High | Liquibase migrations + `ddl-auto: validate` checked in tests |
| Missing third-party AI keys blocking devs | High | `@Profile("mock")` fake adapters for Gemini, Deepgram, Cartesia |
| Unintended `.idea/` or `.env` commits | Medium | Hardened `.gitignore` + `.env.example` |
