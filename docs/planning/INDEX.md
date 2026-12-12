# Planning ID Registry (`SPRINT`, `RM`, `FEAT`, `US`, `TASK`)

Single source of truth for all sequential planning identifiers.

## Rules
1. **Isolated counters:** `SPRINT`, `RM`, `FEAT`, `US`, and `TASK` each have their own independent counter starting at **`000000`** (6 digits, zero-padded).
2. **Append & increment:** Whenever you create a new Sprint, Roadmap Item, Feature, User Story, or Task:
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
| **Feature (`FEAT`)** | `FEAT-000000` | `FEAT-000001` |
| **User Story (`US`)** | `US-000000` | `US-000001` |
| **Task (`TASK`)** | `TASK-000000` | `TASK-000007` |

---

## Sprints (`SPRINT`)

| ID | Goal | Target Release | Status | Doc |
| :--- | :--- | :--- | :--- | :--- |
| `SPRINT-000000` | Platform Foundation, Architecture Guardrails & Tooling Baseline | `0.0.1` | `Completed` | [sprint.md](./SPRINT-000000-foundation/sprint.md) |
| `SPRINT-000001` | Existing Codebase Exploration, Hardening & Documentation | `0.0.2` | `Planned` | [sprint.md](./SPRINT-000001-codebase-hardening-and-docs/sprint.md) |

---

## Roadmap Items (`RM`)

| ID | Parent `SPRINT` | Title | Status | Doc |
| :--- | :--- | :--- | :--- | :--- |
| `RM-000000` | `SPRINT-000000` | Platform Foundation & Engineering Baseline | `Done` | [roadmap-item.md](./SPRINT-000000-foundation/RM-000000-platform-foundation/roadmap-item.md) |
| `RM-000001` | `SPRINT-000001` | Baseline Architecture, Data Model & Diagram Docs | `Draft` | [roadmap-item.md](./SPRINT-000001-codebase-hardening-and-docs/RM-000001-baseline-architecture-and-data-docs/roadmap-item.md) |
| `RM-000002` | `SPRINT-000001` | Auth, User & Workspace Security Hardening | `Draft` | [roadmap-item.md](./SPRINT-000001-codebase-hardening-and-docs/RM-000002-auth-and-user-hardening/roadmap-item.md) |
| `RM-000003` | `SPRINT-000001` | Form, Submission & Error Contract Cleanup | `Draft` | [roadmap-item.md](./SPRINT-000001-codebase-hardening-and-docs/RM-000003-form-and-submission-cleanup/roadmap-item.md) |

---

## Features (`FEAT`)

| ID | Parent `RM` | Title | Status | Doc |
| :--- | :--- | :--- | :--- | :--- |
| `FEAT-000000` | `RM-000000` | Modular Monolith, DevOps & Delivery Workflow | `Done` | [feature.md](./SPRINT-000000-foundation/RM-000000-platform-foundation/FEAT-000000-devops-and-architecture-baseline/feature.md) |

---

## User Stories (`US`)

| ID | Parent `FEAT` | Title | Status | Doc |
| :--- | :--- | :--- | :--- | :--- |
| `US-000000` | `FEAT-000000` | Reproducible Local Dev, CI Skeleton & Docs Workflow | `Done` | [user-story.md](./SPRINT-000000-foundation/RM-000000-platform-foundation/FEAT-000000-devops-and-architecture-baseline/US-000000-repo-ci-and-docs-workflow/user-story.md) |

---

## Tasks (`TASK`)

| ID | Parent `US` | Title | Status | Doc / Commit |
| :--- | :--- | :--- | :--- | :--- |
| `TASK-000000` | `US-000000` | Modular monolith boundaries, mock AI profile, Liquibase, OpenAPI, & docs foundation | `Done` | [TASK-000000](./SPRINT-000000-foundation/RM-000000-platform-foundation/FEAT-000000-devops-and-architecture-baseline/US-000000-repo-ci-and-docs-workflow/tasks/TASK-000000-modular-monolith-and-docs-baseline.md) (`c8abc02`) |
| `TASK-000001` | `US-000000` | Configure GitHub Actions CI, issue templates, & refined User Story AC tables | `Done` | [TASK-000001](./SPRINT-000000-foundation/RM-000000-platform-foundation/FEAT-000000-devops-and-architecture-baseline/US-000000-repo-ci-and-docs-workflow/tasks/TASK-000001-github-ci-and-issue-templates.md) / [Issue #7](https://github.com/KiwisCodes/reForm-Web-App/issues/7) |
| `TASK-000002` | `US-000000` | Unwrap `functionDeclarations` in `SessionContextServiceToolDeclarationTest` | `Done` | [TASK-000002](./SPRINT-000000-foundation/RM-000000-platform-foundation/FEAT-000000-devops-and-architecture-baseline/US-000000-repo-ci-and-docs-workflow/tasks/TASK-000002-tool-declaration-test-fix.md) / [Issue #8](https://github.com/KiwisCodes/reForm-Web-App/issues/8) |
| `TASK-000003` | `US-000000` | Pretty-print `openapi.json` & document GitHub Project/CI workflows | `Done` | [TASK-000003](./SPRINT-000000-foundation/RM-000000-platform-foundation/FEAT-000000-devops-and-architecture-baseline/US-000000-repo-ci-and-docs-workflow/tasks/TASK-000003-openapi-format-and-github-docs.md) / [Issue #10](https://github.com/KiwisCodes/reForm-Web-App/issues/10) |
| `TASK-000004` | `US-000000` | Simplify `.github/workflows/ci.yml` with comments & disable ruleset temporarily | `Done` | [TASK-000004](./SPRINT-000000-foundation/RM-000000-platform-foundation/FEAT-000000-devops-and-architecture-baseline/US-000000-repo-ci-and-docs-workflow/tasks/TASK-000004-simplify-ci-workflow.md) (`a816a1c`) |
| `TASK-000005` | `US-000000` | Enforce `<prefix>/TASK-XXXXXX-<slug>` branch names via `.githooks/pre-push` & CI gate, fix roadmap label | `Done` | [TASK-000005](./SPRINT-000000-foundation/RM-000000-platform-foundation/FEAT-000000-devops-and-architecture-baseline/US-000000-repo-ci-and-docs-workflow/tasks/TASK-000005-branch-name-enforcement.md) (`2812a27`) |
| `TASK-000006` | `US-000000` | Remove unplanned AI/rate-limit modules, add DB rollbacks, update handbooks, & draft `SPRINT-000001` | `Done` | [TASK-000006](./SPRINT-000000-foundation/RM-000000-platform-foundation/FEAT-000000-devops-and-architecture-baseline/US-000000-repo-ci-and-docs-workflow/tasks/TASK-000006-cleanup-sprint-hierarchy-and-sprint1-plan.md) |
