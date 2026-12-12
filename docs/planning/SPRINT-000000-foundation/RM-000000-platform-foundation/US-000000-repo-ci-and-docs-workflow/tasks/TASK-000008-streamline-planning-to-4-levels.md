# [TASK-000008] Streamline Planning Hierarchy to 4 Levels (`Sprint -> RM -> US -> TASK`)

> **Registry:** Claimed from [`docs/planning/INDEX.md`](../../../../INDEX.md)
> **Status:** `Done`
> **Parent User Story:** [US-000000: Reproducible Local Dev, CI Skeleton & Docs Workflow](../user-story.md)
> **Owner:** Platform / Architecture Team

---

## 1. Links & Traceability
- **Parent User Story:** [US-000000](../user-story.md)
- **GitHub Issue:** [Issue #25](https://github.com/KiwisCodes/reForm-Web-App/issues/25)
- **GitHub Project:** [reForm Delivery Plan](https://github.com/users/KiwisCodes/projects/1)

## 2. Task Breakdown Blocks
- **`B-1` Remove Redundant `Feature` Layer:** Removed `feature.template.md`, `.github/ISSUE_TEMPLATE/02-feature.yml`, and `FEAT-000000` wrapper folder; renumbered issue templates (`00-sprint.yml`, `01-roadmap-item.yml`, `02-user-story.yml`, `03-task.yml`) and moved `US-000000` directly under `RM-000000`.
- **`B-2` Align Docs & Templates:** Updated [`docs/planning/README.md`](../../../../README.md), [`docs/planning/INDEX.md`](../../../../INDEX.md), [`docs/README.md`](../../../../../README.md), [`docs/PROGRAMMING_GUIDELINES.md`](../../../../../PROGRAMMING_GUIDELINES.md), [`AGENTS.md`](../../../../../../AGENTS.md), and sibling templates to the 4-level hierarchy where `RM` holds Epic/design links, `US` holds Functional/NFR AC tables, and `TASK` holds implementation blocks + PRs.
- **`B-3` Sync GitHub Project Tree:** Relinked `US-000000` (`#19`) directly under `RM-000000` (`#17`), removed `FEAT-000000` (`#18`) from Project #1, and added `TASK-000008` under `US-000000`.

## 3. Verification & Definition of Done
- [x] Zero broken links or stale `FEAT-XXXXXX` rules in docs/templates
- [x] GitHub Project #1 displays clean 4-level trees (`SPRINT -> RM -> US -> TASK`)
