# [TASK-000005] Enforce Branch Names via `.githooks/pre-push` & CI Gate, Fix Roadmap Label

> **Registry:** Claimed from [`docs/planning/INDEX.md`](../../../../../INDEX.md)
> **Status:** `Done`
> **Parent User Story:** [US-000000: Reproducible Local Dev, CI Skeleton & Docs Workflow](../user-story.md)
> **Owner:** Platform / Architecture Team

---

## 1. Links & Traceability
- **Parent User Story:** [US-000000](../user-story.md)
- **Implementation Commit:** `2812a27` (`TASK-000005`)

## 2. Task Breakdown Blocks
- **`B-1` Local Hook:** Added `.githooks/pre-push` enforcing `<prefix>/TASK-XXXXXX-<short-kebab-name>` (skipping `main`) and activated via `git config core.hooksPath .githooks`.
- **`B-2` Server PR Gate & Label Fix:** Added `Branch Name Convention` job to `.github/workflows/ci.yml`, pre-wired it into saved Ruleset `#29342601` (`disabled`), and fixed `roadmap -> roadmap-item` in `.github/ISSUE_TEMPLATE/01-roadmap-item.yml`.

## 3. Verification & Definition of Done
- [x] Tested `.githooks/pre-push` on `main`, valid `bugfix/...`, and invalid `fix/...`
- [x] Updated `MAINTENANCE_GUIDE.md` & `PROGRAMMING_GUIDELINES.md`
