# Planning ID Registry (`SPRINT`, `RM`, `US`, `TASK`)

Single source of truth for all sequential planning identifiers.

## Rules
1. **Isolated counters:** `SPRINT`, `RM`, `US`, and `TASK` each have their own independent counter starting at **`000000`** (6 digits, zero-padded).
2. **Append & increment:** Whenever you create a new Sprint, Roadmap Item, User Story, or Task:
   - Take the **Next ID** for that type from the summary table below.
   - Append a new row to that type's table.
   - Increment **Next ID** by `1`.
3. **Never reuse or renumber:** Even if an item is cancelled or archived, its ID stays retired in this log.

---

## Current Counters

| Type | Format | Next Available ID |
| :--- | :--- | :--- |
| **Sprint (`SPRINT`)** | `SPRINT-000000` | `SPRINT-000002` |
| **Roadmap Item (`RM`)** | `RM-000000` | `RM-000004` |
| **User Story (`US`)** | `US-000000` | `US-000001` |
| **Task (`TASK`)** | `TASK-000000` | `TASK-000011` |

---

## Sprints (`SPRINT`)

| ID | Goal | Target Release | Status | Doc / Issue |
| :--- | :--- | :--- | :--- | :--- |
| `SPRINT-000000` | Platform Foundation, Architecture Guardrails & Tooling Baseline | `0.0.1` | `Completed` | [sprint.md](./SPRINT-000000-foundation/sprint.md) / [Issue #16](https://github.com/KiwisCodes/reForm-Web-App/issues/16) |
| `SPRINT-000001` | Existing Codebase Exploration, Hardening & Documentation | `0.0.2` | `Planned` | [sprint.md](./SPRINT-000001-codebase-hardening-and-docs/sprint.md) / [Issue #12](https://github.com/KiwisCodes/reForm-Web-App/issues/12) |

---

## Roadmap Items (`RM`)

| ID | Parent `SPRINT` | Title | Status | Doc / Issue |
| :--- | :--- | :--- | :--- | :--- |
| `RM-000000` | `SPRINT-000000` | Platform Foundation & Engineering Baseline | `Done` | [roadmap-item.md](./SPRINT-000000-foundation/RM-000000-platform-foundation/roadmap-item.md) / [Issue #17](https://github.com/KiwisCodes/reForm-Web-App/issues/17) |
| `RM-000001` | `SPRINT-000001` | Baseline Architecture, Data Model & Diagram Docs | `Draft` | [roadmap-item.md](./SPRINT-000001-codebase-hardening-and-docs/RM-000001-baseline-architecture-and-data-docs/roadmap-item.md) / [Issue #13](https://github.com/KiwisCodes/reForm-Web-App/issues/13) |
| `RM-000002` | `SPRINT-000001` | Auth, User & Workspace Security Hardening | `Draft` | [roadmap-item.md](./SPRINT-000001-codebase-hardening-and-docs/RM-000002-auth-and-user-hardening/roadmap-item.md) / [Issue #14](https://github.com/KiwisCodes/reForm-Web-App/issues/14) |
| `RM-000003` | `SPRINT-000001` | Form, Submission & Error Contract Cleanup | `Draft` | [roadmap-item.md](./SPRINT-000001-codebase-hardening-and-docs/RM-000003-form-and-submission-cleanup/roadmap-item.md) / [Issue #15](https://github.com/KiwisCodes/reForm-Web-App/issues/15) |

---

## User Stories (`US`)

| ID | Parent `RM` | Title | Status | Doc / Issue |
| :--- | :--- | :--- | :--- | :--- |
| `US-000000` | `RM-000000` | Reproducible Local Dev, CI Skeleton & Docs Workflow | `Done` | [user-story.md](./SPRINT-000000-foundation/RM-000000-platform-foundation/US-000000-repo-ci-and-docs-workflow/user-story.md) / [Issue #19](https://github.com/KiwisCodes/reForm-Web-App/issues/19) |

---

## Tasks (`TASK`)

| ID | Parent `US` | Title | Status | Doc / Issue / Commit |
| :--- | :--- | :--- | :--- | :--- |
| `TASK-000000` | `US-000000` | Modular monolith boundaries, mock AI profile, Liquibase, OpenAPI, & docs foundation | `Done` | [TASK-000000](./SPRINT-000000-foundation/RM-000000-platform-foundation/US-000000-repo-ci-and-docs-workflow/tasks/TASK-000000-modular-monolith-and-docs-baseline.md) / [Issue #20](https://github.com/KiwisCodes/reForm-Web-App/issues/20) (`c8abc02`) |
| `TASK-000001` | `US-000000` | Configure GitHub Actions CI, issue templates, & refined User Story AC tables | `Done` | [TASK-000001](./SPRINT-000000-foundation/RM-000000-platform-foundation/US-000000-repo-ci-and-docs-workflow/tasks/TASK-000001-github-ci-and-issue-templates.md) / [Issue #7](https://github.com/KiwisCodes/reForm-Web-App/issues/7) |
| `TASK-000002` | `US-000000` | Unwrap `functionDeclarations` in `SessionContextServiceToolDeclarationTest` | `Done` | [TASK-000002](./SPRINT-000000-foundation/RM-000000-platform-foundation/US-000000-repo-ci-and-docs-workflow/tasks/TASK-000002-tool-declaration-test-fix.md) / [Issue #8](https://github.com/KiwisCodes/reForm-Web-App/issues/8) |
| `TASK-000003` | `US-000000` | Pretty-print `openapi.json` & document GitHub Project/CI workflows | `Done` | [TASK-000003](./SPRINT-000000-foundation/RM-000000-platform-foundation/US-000000-repo-ci-and-docs-workflow/tasks/TASK-000003-openapi-format-and-github-docs.md) / [Issue #10](https://github.com/KiwisCodes/reForm-Web-App/issues/10) |
| `TASK-000004` | `US-000000` | Simplify `.github/workflows/ci.yml` with comments & disable ruleset temporarily | `Done` | [TASK-000004](./SPRINT-000000-foundation/RM-000000-platform-foundation/US-000000-repo-ci-and-docs-workflow/tasks/TASK-000004-simplify-ci-workflow.md) / [Issue #21](https://github.com/KiwisCodes/reForm-Web-App/issues/21) (`a816a1c`) |
| `TASK-000005` | `US-000000` | Enforce `<prefix>/TASK-XXXXXX-<slug>` branch names via `.githooks/pre-push` & CI gate, fix roadmap label | `Done` | [TASK-000005](./SPRINT-000000-foundation/RM-000000-platform-foundation/US-000000-repo-ci-and-docs-workflow/tasks/TASK-000005-branch-name-enforcement.md) / [Issue #22](https://github.com/KiwisCodes/reForm-Web-App/issues/22) (`2812a27`) |
| `TASK-000006` | `US-000000` | Remove unplanned AI/rate-limit modules, add DB rollbacks, update handbooks, & draft `SPRINT-000001` | `Done` | [TASK-000006](./SPRINT-000000-foundation/RM-000000-platform-foundation/US-000000-repo-ci-and-docs-workflow/tasks/TASK-000006-cleanup-sprint-hierarchy-and-sprint1-plan.md) / [Issue #23](https://github.com/KiwisCodes/reForm-Web-App/issues/23) (`1a9e05b`) |
| `TASK-000007` | `US-000000` | Fix GitHub Project hierarchy & document planning + GitHub Project UI/`gh` CLI workflows | `Done` | [TASK-000007](./SPRINT-000000-foundation/RM-000000-platform-foundation/US-000000-repo-ci-and-docs-workflow/tasks/TASK-000007-fix-github-project-hierarchy-and-docs.md) / [Issue #24](https://github.com/KiwisCodes/reForm-Web-App/issues/24) (`51ee7a4`) |
| `TASK-000008` | `US-000000` | Streamline planning hierarchy to 4 levels (`Sprint -> RM -> US -> TASK`) | `Done` | [TASK-000008](./SPRINT-000000-foundation/RM-000000-platform-foundation/US-000000-repo-ci-and-docs-workflow/tasks/TASK-000008-streamline-planning-to-4-levels.md) / [Issue #25](https://github.com/KiwisCodes/reForm-Web-App/issues/25) |
| `TASK-000009` | `US-000000` | Enable production CI, JaCoCo/Vitest coverage gates, `main` ruleset & merged branch cleanup | `Done` | [TASK-000009](./SPRINT-000000-foundation/RM-000000-platform-foundation/US-000000-repo-ci-and-docs-workflow/tasks/TASK-000009-production-ruleset-ci-and-coverage.md) / [Issue #26](https://github.com/KiwisCodes/reForm-Web-App/issues/26) |
| `TASK-000010` | `US-000000` | Add `.github/pull_request_template.md` & expand branch naming (`TASK`/`RM`/`US`/`SPRINT`/`release/`) | `Done` | [TASK-000010](./SPRINT-000000-foundation/RM-000000-platform-foundation/US-000000-repo-ci-and-docs-workflow/tasks/TASK-000010-add-pr-template.md) / [Issue #27](https://github.com/KiwisCodes/reForm-Web-App/issues/27) |
