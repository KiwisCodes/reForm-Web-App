# Planning ID Registry (`RM`, `FEAT`, `US`, `TASK`)

Single source of truth for all sequential planning identifiers.

## Rules
1. **Isolated counters:** `RM`, `FEAT`, `US`, and `TASK` each have their own independent counter starting at **`000000`** (6 digits, zero-padded).
2. **Append & increment:** Whenever you create a new Roadmap Item, Feature, User Story, or Task:
   - Take the **Next ID** for that type from the summary table below.
   - Append a new row to that type's table.
   - Increment **Next ID** by `1`.
3. **Never reuse or renumber:** Even if an item is cancelled or archived, its ID stays retired in this log.

---

## Current Counters

| Type | Format | Next Available ID |
| :--- | :--- | :--- |
| **Roadmap Item (`RM`)** | `RM-000000` | `RM-000000` |
| **Feature (`FEAT`)** | `FEAT-000000` | `FEAT-000000` |
| **User Story (`US`)** | `US-000000` | `US-000000` |
| **Task (`TASK`)** | `TASK-000000` | `TASK-000006` |

---

## Roadmap Items (`RM`)

| ID | Title | Status | Doc |
| :--- | :--- | :--- | :--- |
| *(none yet — next is `RM-000000`)* | — | — | — |

---

## Features (`FEAT`)

| ID | Parent `RM` | Title | Status | Doc |
| :--- | :--- | :--- | :--- | :--- |
| *(none yet — next is `FEAT-000000`)* | — | — | — | — |

---

## User Stories (`US`)

| ID | Parent `FEAT` | Title | Status | Doc |
| :--- | :--- | :--- | :--- | :--- |
| *(none yet — next is `US-000000`)* | — | — | — | — |

---

## Tasks (`TASK`)

| ID | Parent `US` | Title | Status | Doc / Commit |
| :--- | :--- | :--- | :--- | :--- |
| `TASK-000000` | — *(Foundation)* | Modular monolith boundaries, mock AI profile, Liquibase, OpenAPI, & docs foundation | `Done` | Initial baseline commit |
| `TASK-000001` | — *(DevOps/Docs)* | Configure GitHub Actions CI, issue templates, & refined User Story AC tables | `Done` | [Issue #7](https://github.com/KiwisCodes/reForm-Web-App/issues/7) |
| `TASK-000002` | — *(Bugfix/Test)* | Unwrap `functionDeclarations` in `SessionContextServiceToolDeclarationTest` | `Done` | [Issue #8](https://github.com/KiwisCodes/reForm-Web-App/issues/8) |
| `TASK-000003` | — *(Chore/Docs)* | Pretty-print `openapi.json` & document GitHub Project/CI workflows | `Done` | [Issue #10](https://github.com/KiwisCodes/reForm-Web-App/issues/10) |
| `TASK-000004` | — *(Chore/CI)* | Simplify `.github/workflows/ci.yml` with comments & disable ruleset temporarily | `Done` | Direct push to `main` |
| `TASK-000005` | — *(Chore/Git)* | Enforce `<prefix>/TASK-XXXXXX-<slug>` branch names via `.githooks/pre-push` & CI gate, fix roadmap label | `Done` | Direct push to `main` |
