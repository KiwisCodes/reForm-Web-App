# [TASK-000000] Modular Monolith Boundaries, Mock AI Profile, Liquibase & Docs Foundation

> **Registry:** Claimed from [`docs/planning/INDEX.md`](../../../../../INDEX.md)
> **Status:** `Done`
> **Parent User Story:** [US-000000: Reproducible Local Dev, CI Skeleton & Docs Workflow](../user-story.md)
> **Owner:** Platform / Architecture Team

---

## 1. Links & Traceability
- **Parent User Story:** [US-000000](../user-story.md)
- **Implementation Commit:** `c8abc02` (`TASK-000000`)

## 2. Task Breakdown Blocks
- **`B-1` Spring Modulith Boundaries:** Enforced `@NamedInterface` (`port`, `dto`, `event`), broke cross-module cycles, and verified via `ModuleArchitectureTests`.
- **`B-2` Keyless `mock` Profile:** Added `@Profile("mock")` AI & voice adapters verified via `MockProfileContextTests` & `MockAiAdaptersTest`.
- **`B-3` Liquibase & OpenAPI:** Added `001-initial-schema.sql`, set `ddl-auto: validate`, and configured `springdoc-openapi-maven-plugin`.
- **`B-4` Frontend & Docs:** Scaffolded Angular 21 (`frontend/`), `scripts/start_dev_containers.sh`, `.env.example`, hardened `.gitignore`, `AGENTS.md`, `PROGRAMMING_GUIDELINES.md`, `MAINTENANCE_GUIDE.md`, and `docs/planning/`.

## 3. Verification & Definition of Done
- [x] `ModuleArchitectureTests` and `MockProfileContextTests` pass
- [x] Frontend `typecheck`, `lint`, `test`, and `build` pass
- [x] Committed and pushed on `main` (`c8abc02`)
