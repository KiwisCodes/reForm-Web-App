# [TASK-000001] GitHub Actions CI, Issue Templates & Refined User Story Format

> **Registry:** Claimed from [`docs/planning/INDEX.md`](../../../../../INDEX.md)
> **Status:** `Done`
> **Parent User Story:** [US-000000: Reproducible Local Dev, CI Skeleton & Docs Workflow](../user-story.md)
> **Owner:** Platform / Architecture Team

---

## 1. Links & Traceability
- **Parent User Story:** [US-000000](../user-story.md)
- **GitHub Issue:** [Issue #7](https://github.com/KiwisCodes/reForm-Web-App/issues/7)
- **Implementation Commit:** `4e7fe2f` (`TASK-000001`)

## 2. Task Breakdown Blocks
- **`B-1` CI Workflow:** Created `.github/workflows/ci.yml` for Backend (`./mvnw test` + Postgres 15 & Redis 7) and Frontend (`typecheck`, `lint`, `test`, `build`).
- **`B-2` Issue Templates & Project:** Created `.github/ISSUE_TEMPLATE/*.yml`, created planning labels, and linked Project #1 (**reForm Delivery Plan**).
- **`B-3` User Story Refinement Standard:** Updated `user-story.template.md`, `docs/planning/README.md`, and `03-user-story.yml` with Description + Functional/Non-Functional AC tables + `How to Test` definitions.

## 3. Verification & Definition of Done
- [x] YAML validated and `Protect main branch` Ruleset created (`#29342601`)
- [x] Frontend CI passed; Backend CI ran and surfaced `TASK-000002` failure cleanly
