# [TASK-000003] Pretty-Print `openapi.json` & Document GitHub Project/CI Workflows

> **Registry:** Claimed from [`docs/planning/INDEX.md`](../../../../../INDEX.md)
> **Status:** `Done`
> **Parent User Story:** [US-000000: Reproducible Local Dev, CI Skeleton & Docs Workflow](../user-story.md)
> **Owner:** Platform / Architecture Team

---

## 1. Links & Traceability
- **Parent User Story:** [US-000000](../user-story.md)
- **GitHub Issue / PR:** [Issue #10](https://github.com/KiwisCodes/reForm-Web-App/issues/10) | [PR #11](https://github.com/KiwisCodes/reForm-Web-App/pull/11) (`e51dcfc`)

## 2. Task Breakdown Blocks
- **`B-1` OpenAPI Pretty-Printing:** Added `springdoc.writer-with-default-pretty-printer: true` to `backend/src/main/resources/application.yml` and regenerated formatted `docs/architecture/openapi.json` (`1,183` lines).
- **`B-2` Team Workflow Docs:** Documented GitHub Issues, Project #1 (**reForm Delivery Plan**), Rulesets, and CI Developer/Team Lead workflows in `PROGRAMMING_GUIDELINES.md`, `MAINTENANCE_GUIDE.md`, and `docs/planning/README.md`.

## 3. Verification & Definition of Done
- [x] `cd backend && ./mvnw verify -DskipTests` generated multi-line `openapi.json`
- [x] Local `./mvnw test`: `28/28` passed; PR #11 CI passed (`Backend` 43s, `Frontend` 25s)
