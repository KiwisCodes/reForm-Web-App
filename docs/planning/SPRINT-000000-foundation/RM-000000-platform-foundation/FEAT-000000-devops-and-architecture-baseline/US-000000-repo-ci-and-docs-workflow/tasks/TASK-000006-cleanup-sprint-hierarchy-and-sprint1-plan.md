# [TASK-000006] Clean Up Unplanned Modules, Add Rollbacks, & Prepare `SPRINT-000001` Plan

> **Registry:** Claimed from [`docs/planning/INDEX.md`](../../../../../INDEX.md)
> **Status:** `Done`
> **Parent User Story:** [US-000000: Reproducible Local Dev, CI Skeleton & Docs Workflow](../user-story.md)
> **Owner:** Platform / Architecture Team

---

## 1. Links & Traceability
- **Parent User Story:** [US-000000](../user-story.md)
- **Next Sprint:** [SPRINT-000001](../../../../SPRINT-000001-codebase-hardening-and-docs/sprint.md)

## 2. Task Breakdown Blocks
- **`B-1` Remove Unplanned Runtime Code:** Removed `ai/` (WS/voice/agents/tools/events) and Bucket4j rate limiting (`RateLimit*`, `WebMvcConfig`, `WebClientConfig`) while preserving `auth`, `core/exception`, `RedisCacheConfig`, and dormant `FormAi*` in `form/` ([dormant-form-ai-profile.md](../../../../../architecture/dormant-form-ai-profile.md)).
- **`B-2` Migrations & Team Handbooks:** Added `--rollback` SQL to `001-initial-schema.sql`, clarified `docs/knowledge/` vs official docs, and documented SemVer release ladder, SLF4J + Logback logging strategy, test types, and IntelliJ debugging checkpoints.
- **`B-3` Sprint Hierarchy & `SPRINT-000001`:** Added `SPRINT -> RM -> FEAT -> US -> tasks/TASK` templates + `00-sprint.yml`, archived `SPRINT-000000`, and drafted `SPRINT-000001` with `RM-000001..000003`.

## 3. Verification & Definition of Done
- [x] `cd backend && ./mvnw test` passes (`ModuleArchitectureTests`, `BackendApplicationTests`, `AsyncConfigTest`, `SubmissionProcessorTest`)
- [x] `cd frontend && npm run typecheck && npm run lint && npm test && npm run build` passes
- [x] `openapi.json` regenerated cleanly
