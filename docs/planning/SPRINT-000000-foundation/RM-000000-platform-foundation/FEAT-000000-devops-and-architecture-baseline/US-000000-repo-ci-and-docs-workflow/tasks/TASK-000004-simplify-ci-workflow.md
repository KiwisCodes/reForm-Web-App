# [TASK-000004] Simplify `ci.yml` With Comments & Disable Ruleset Temporarily

> **Registry:** Claimed from [`docs/planning/INDEX.md`](../../../../../INDEX.md)
> **Status:** `Done`
> **Parent User Story:** [US-000000: Reproducible Local Dev, CI Skeleton & Docs Workflow](../user-story.md)
> **Owner:** Platform / Architecture Team

---

## 1. Links & Traceability
- **Parent User Story:** [US-000000](../user-story.md)
- **Implementation Commit:** `a816a1c` (`TASK-000004`)

## 2. Task Breakdown Blocks
- **`B-1` Simplify CI:** Kept `.github/workflows/ci.yml` minimal (`workflow_dispatch:` only, commented-out `push`/`pull_request`, inline beginner comments).
- **`B-2` Disable Ruleset:** Switched `Protect main branch` (`#29342601`) enforcement to `disabled` without deleting saved rules.

## 3. Verification & Definition of Done
- [x] `ci.yml` YAML validated
- [x] Pushed directly to `main` without triggering CI
