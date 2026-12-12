# [TASK-000009] Enable Production CI, Code Coverage Gates, Branch Ruleset & Auto-Delete Merged Branches

> **Registry:** Claimed from [`docs/planning/INDEX.md`](../../../../INDEX.md)
> **Status:** `Done`
> **Parent User Story:** [US-000000: Reproducible Local Dev, CI Skeleton & Docs Workflow](../user-story.md)
> **Owner:** Platform / Architecture Team

---

## 1. Links & Traceability
- **Parent User Story:** [US-000000](../user-story.md)
- **GitHub Issue:** [Issue #26](https://github.com/KiwisCodes/reForm-Web-App/issues/26)
- **GitHub Project:** [reForm Delivery Plan](https://github.com/users/KiwisCodes/projects/1)

## 2. Task Breakdown Blocks
- **`B-1` Backend & Frontend Code Coverage:** Added JaCoCo `0.8.13` (`prepare-agent`, `report`, `check` >= `15%` line baseline) in `backend/pom.xml` and `@vitest/coverage-v8` (`npm run test:coverage` + `coverageReporters`) in `frontend/angular.json` and `frontend/package.json`.
- **`B-2` Production GitHub Actions CI:** Enabled `push` + `pull_request` + `workflow_dispatch` triggers in `.github/workflows/ci.yml` across `Branch Name Convention`, `Backend`, and `Frontend` (including `format:check` & coverage summaries/artifacts).
- **`B-3` Production `main` Ruleset & Branch Cleanup:** Enabled `Protect main branch` (`#29342601`) with required PRs, 1 approving reviewer, stale review dismissal, thread resolution, strict status checks, and squash/rebase-only merges (`allow_merge_commit: false`, `delete_branch_on_merge: true`), and pruned already-merged `origin` branches.

## 3. Verification & Definition of Done
- [x] `cd backend && ./mvnw test` passes with JaCoCo `report` + `check`
- [x] `cd frontend && npm run typecheck && npm run lint && npm run format:check && npm run test:coverage && npm run build` passes
- [x] GitHub Actions CI run passes on `main` and Ruleset `#29342601` is `active`
