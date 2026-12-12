# [TASK-000007] Fix GitHub Project Hierarchy & Document Planning + GitHub Project Workflows

> **Registry:** Claimed from [`docs/planning/INDEX.md`](../../../../../INDEX.md)
> **Status:** `Done`
> **Parent User Story:** [US-000000: Reproducible Local Dev, CI Skeleton & Docs Workflow](../user-story.md)
> **Owner:** Platform / Architecture Team

---

## 1. Links & Traceability
- **Parent User Story:** [US-000000](../user-story.md)
- **GitHub Issue:** [Issue #24](https://github.com/KiwisCodes/reForm-Web-App/issues/24)
- **GitHub Project:** [reForm Delivery Plan](https://github.com/users/KiwisCodes/projects/1)

## 2. Task Breakdown Blocks
- **`B-1` Repair GitHub Project Hierarchy:** Created `SPRINT-000000` (`#16`) -> `RM-000000` (`#17`) -> `FEAT-000000` (`#18`) -> `US-000000` (`#19`) plus `TASK-000000`, `TASK-000004..000007` (`#20..#24`), linked all `TASK`s (`#7`, `#8`, `#10`, `#20..#24`) under `US-000000`, removed duplicate standalone PR rows (`#9`, `#11`) from Project #1, and configured `Sprint` field iterations.
- **`B-2` Document Planning & GitHub Project Playbooks:** Updated [`docs/planning/README.md`](../../../../../README.md), [`docs/PROGRAMMING_GUIDELINES.md`](../../../../../../PROGRAMMING_GUIDELINES.md), and [`docs/README.md`](../../../../../../README.md) with step-by-step instructions for writing `SPRINT -> RM -> FEAT -> US -> TASK` docs and managing/updating them on GitHub Project #1 both manually (Web UI) and via `gh` CLI.
- **`B-3` Sync Planning Registry:** Updated [`docs/planning/INDEX.md`](../../../../../INDEX.md) with GitHub Issue links across `SPRINT-000000..SPRINT-000001` and claimed `TASK-000007`.

## 3. Verification & Definition of Done
- [x] Project #1 Table view shows two clean roots (`SPRINT-000000` & `SPRINT-000001`) with no orphan tasks or duplicate PR cards
- [x] `docs/planning/README.md` covers doc writing + Web UI + `gh` CLI workflows for all 5 levels
- [x] Committed and pushed to `main`
