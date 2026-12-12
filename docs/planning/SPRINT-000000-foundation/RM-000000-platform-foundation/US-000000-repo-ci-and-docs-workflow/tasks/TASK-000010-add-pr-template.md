# [TASK-000010] Add Pull Request Template with Pre-Review Local Verification Checklist

> **Registry:** Claimed from [`docs/planning/INDEX.md`](../../../../INDEX.md)
> **Status:** `Done`
> **Parent User Story:** [US-000000: Reproducible Local Dev, CI Skeleton & Docs Workflow](../user-story.md)
> **Owner:** Platform / Architecture Team

---

## 1. Links & Traceability
- **Parent User Story:** [US-000000](../user-story.md)
- **GitHub Issue:** [Issue #27](https://github.com/KiwisCodes/reForm-Web-App/issues/27)
- **GitHub Project:** [reForm Delivery Plan](https://github.com/users/KiwisCodes/projects/1)

## 2. Task Breakdown Blocks
- **`B-1` PR Template:** Created [`.github/pull_request_template.md`](../../../../../../.github/pull_request_template.md) covering target branch (`main`), branch naming/rebase, line-by-line `self-review` (`git diff origin/main...HEAD`), Modulith/Liquibase/Security/Angular checks, local test & JaCoCo/Vitest coverage commands, local smoke testing (Swagger/Bruno/DBeaver/`npm start`), doc/OpenAPI updates, and Project linking (`Closes #<issue>`).
- **`B-2` Handbook Sync:** Referenced `.github/pull_request_template.md` in [`docs/PROGRAMMING_GUIDELINES.md`](../../../../../PROGRAMMING_GUIDELINES.md) §8.
- **`B-3` Flexible Branch Naming Convention:** Updated `.githooks/pre-push`, `.github/workflows/ci.yml` (`Branch Name Convention`), `.github/pull_request_template.md`, `docs/PROGRAMMING_GUIDELINES.md`, `docs/MAINTENANCE_GUIDE.md`, and `docs/planning/README.md` to accept `TASK-XXXXXX-<slug>`, `(RM|US|SPRINT)-XXXXXX-<slug>` (with optional `<prefix>/`), and `release/x.y.z[-stage.N]`.

## 3. Verification & Definition of Done
- [x] Template covers local self-review, tests/coverage, smoke testing, OpenAPI/docs, and target branch verification
- [x] Tested `.githooks/pre-push` across `TASK-`, `RM-`, `US-`, `SPRINT-`, `release/`, optional `<prefix>/`, and invalid branch names
- [x] Opened PR targeting `main` and verified all 3 required GitHub Actions CI checks pass
