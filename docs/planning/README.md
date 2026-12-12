# Planning Hierarchy (`Sprint -> Roadmap Item -> Feature -> User Story -> Tasks`)

This folder organizes delivery from Sprint timeboxes down to focused Roadmap Items, Features, refined User Stories, and executable Task Breakdowns.

## Production Hierarchy

All IDs are **6-digit zero-padded**, starting at `000000`, with **isolated counters** per level tracked in [`INDEX.md`](./INDEX.md).

| Level | Scope | Folder / File | Purpose | Recommended `/diagram-design` Visual |
| :--- | :--- | :--- | :--- | :--- |
| **1. Sprint** | Timebox (1–2 weeks) | `SPRINT-000000-<slug>/sprint.md` | Sprint goal, target release (`0.1.0-alpha.1`), dates, exit criteria | `timeline` or `gantt` |
| **2. Roadmap Item** | 1 focused aspect inside a Sprint | `.../RM-000000-<slug>/roadmap-item.md` | Why we are investing in this 1 aspect, KPIs, scope boundaries, risks | `timeline`, `gantt`, or `quadrant` |
| **3. Feature** | Deliverable capability | `.../FEAT-000000-<slug>/feature.md` | What capability ships, architecture/data impact, acceptance overview | `story-map` or `user-journey` |
| **4. User Story** | Vertical user slice | `.../US-000000-<slug>/user-story.md` | Description (scope/preconditions), Functional & Non-Functional AC tables + test plan (`How to Test`) | `flowchart` or `sequence` |
| **5. Task Breakdown** | Engineering execution & blocks | `.../tasks/TASK-000000-<slug>.md` | Traceable task breakdown blocks: inputs/outputs, files/modules touched, tests, DoD | **Block Decomposition Tree** (`tree`) |

## Folder Layout

```text
docs/planning/
├── README.md
├── INDEX.md                       # Append-only isolated ID counters (SPRINT, RM, FEAT, US, TASK from 000000)
├── _templates/
│   ├── sprint.template.md
│   ├── roadmap-item.template.md
│   ├── feature.template.md
│   ├── user-story.template.md
│   └── task-breakdown.template.md
└── SPRINT-000000-<slug>/
    ├── sprint.md
    └── RM-000000-<slug>/
        ├── roadmap-item.md
        └── FEAT-000000-<slug>/
            ├── feature.md
            └── US-000000-<slug>/
                ├── user-story.md
                └── tasks/
                    ├── TASK-000000-<slug>.md
                    └── TASK-000001-<slug>.md
```

---

## How to Refine a User Story (`Draft -> Refining -> Ready`)

Refinement (often run as a **Three Amigos** check between Product, Engineering, and QA) turns a rough idea into an unambiguous, testable vertical slice **before** coding begins. Use [`_templates/user-story.template.md`](./_templates/user-story.template.md) and follow these 5 steps:

1. **Clarify the Description:**
   - Write the **User Story Statement** (`As a / I want / so that`), **Context & Problem**, **Preconditions**, explicit **In Scope / Out of Scope** boundaries, and **UI / API notes**.
2. **Define Functional Acceptance Criteria (Table):**
   - List each scenario in `Given / When / Then` format inside the **Functional Acceptance Criteria** table (`AC-F1`, `AC-F2`, ...).
   - Cover at minimum: **Happy Path**, **Validation & Edge Cases**, **Authorization & Workspace Isolation**, and **Failure / Timeout / Fallback**.
3. **Define Non-Functional Acceptance Criteria (Table):**
   - List measurable quality requirements in the **Non-Functional Acceptance Criteria** table (`AC-N1`, `AC-N2`, ...):
     - **Security & Multi-Tenancy** (`AuthenticatedUser`, `@PreAuthorize`, `workspaceId` scoping)
     - **Performance & Concurrency** (latency target, non-blocking WebSocket threads / `@Async`)
     - **Architecture & Data Integrity** (`ModuleArchitectureTests`, Liquibase + `ddl-auto: validate`, `SPRING_PROFILES_ACTIVE=mock`)
     - **Accessibility & Frontend Quality** (keyboard navigation, `eslint` a11y, strict TypeScript)
     - **Observability & Error Handling** (structured errors, correlation IDs / MDC logging)
4. **Assign `How to Test` in the Last Column of Every AC Row:**
   - Every Functional and Non-Functional AC row must specify how it will be verified using one or more defined test levels:
     - `Unit Test` (JUnit 5 + Mockito / Vitest)
     - `Integration Test` (`@SpringBootTest`, Postgres/Redis, `MockMvc`, `BackendApplicationTests`)
     - `Architecture / Static Check` (`ModuleArchitectureTests`, `npm run typecheck`, `npm run lint`, `npm run build`, `./mvnw verify`)
     - `Contract / API Test` (`docs/architecture/openapi.json`, Bruno, Swagger UI)
     - `E2E Test` (full browser -> API -> DB journey)
     - `Manual Test` (exploratory UI/voice/a11y verification with documented steps)
5. **Split if Too Big & Create Task Breakdowns:**
   - If a story takes more than ~1–3 days or bundles independent user outcomes, split it into smaller vertical `US-XXXXXX` slices.
   - Once the **Refinement Checklist (Definition of Ready)** passes, mark the story `Ready` and create `TASK-XXXXXX-<slug>.md` breakdowns inside its `./tasks/` subfolder.

---

## How to Write Docs for Each Planning Level

Follow this 5-step flow whenever adding a **Sprint**, **Roadmap Item (`RM`)**, **Feature (`FEAT`)**, **User Story (`US`)**, or **Task Breakdown (`TASK`)**:

1. **Claim & increment the ID in [`INDEX.md`](./INDEX.md):**
   - Take the `Next Available ID` for that exact level (`SPRINT-XXXXXX`, `RM-XXXXXX`, `FEAT-XXXXXX`, `US-XXXXXX`, `TASK-XXXXXX`), append a row to that level's table, and increment the counter by `1`.
2. **Create the nested folder & file from [`_templates/`](./_templates/):**

| Level | Folder / File Path | Template to Copy | Key Rules While Writing |
| :--- | :--- | :--- | :--- |
| **Sprint** | `SPRINT-XXXXXX-<slug>/sprint.md` | [`sprint.template.md`](./_templates/sprint.template.md) | Set 1–2 week timebox, **Target Release** (`0.0.2`, `0.1.0-alpha.1`, ...), sprint goal, and exit criteria. |
| **Roadmap Item** | `SPRINT-XXXXXX-.../RM-XXXXXX-<slug>/roadmap-item.md` | [`roadmap-item.template.md`](./_templates/roadmap-item.template.md) | Scope to **1 focused aspect** that fits inside the Sprint; define KPIs, In/Out of Scope, and Risks. |
| **Feature** | `.../RM-XXXXXX-.../FEAT-XXXXXX-<slug>/feature.md` | [`feature.template.md`](./_templates/feature.template.md) | Link `docs/analysis/`, `docs/architecture/` (ADRs, design, external interface), `docs/data-models/`, and `/diagram-design` visuals. |
| **User Story** | `.../FEAT-XXXXXX-.../US-XXXXXX-<slug>/user-story.md` | [`user-story.template.md`](./_templates/user-story.template.md) | Refine **Description** + **Functional & Non-Functional AC tables** + **How to Test** before moving to `Ready` (see guide above). |
| **Task Breakdown** | `.../US-XXXXXX-.../tasks/TASK-XXXXXX-<slug>.md` | [`task-breakdown.template.md`](./_templates/task-breakdown.template.md) | Break implementation into concrete blocks (`B-1`, `B-2`...), target files/modules, verification commands, and Definition of Done. |

3. **Keep links bidirectional:** Link **up** to the parent doc in `Links & Traceability`, and add the new child link inside the parent doc (`sprint.md` -> `roadmap-item.md` -> `feature.md` -> `user-story.md`).
4. **Keep technical deep-dives in their sibling folders:** Write Data Models in `docs/data-models/`, ADRs/Designs/Interfaces in `docs/architecture/`, Detail Analysis in `docs/analysis/`, and `/diagram-design` HTML/PNGs in `docs/diagrams/`, then link them from `feature.md` / `user-story.md` / `TASK-XXXXXX.md`.

---

## Managing the 5-Level Hierarchy on GitHub Project (`reForm Delivery Plan`)

Markdown files under `docs/planning/` are the **versioned specification**; GitHub Issues and Project #1 (**[reForm Delivery Plan](https://github.com/users/KiwisCodes/projects/1)**) track **live execution state** (`Todo` -> `In Progress` -> `Done`).

### Mapping & Clean Tree Rules

| Planning Level | Repo Doc (`docs/planning/`) | Issue Template (`.github/ISSUE_TEMPLATE/`) | Label | Parent on GitHub (`Sub-issues`) |
| :--- | :--- | :--- | :--- | :--- |
| **Sprint** | `SPRINT-XXXXXX-<slug>/sprint.md` | `00-sprint.yml` | `sprint` | *(Root item in Project)* |
| **Roadmap Item** | `RM-XXXXXX-<slug>/roadmap-item.md` | `01-roadmap-item.yml` | `roadmap-item` | Child of `SPRINT-XXXXXX` |
| **Feature** | `FEAT-XXXXXX-<slug>/feature.md` | `02-feature.yml` | `feature` | Child of `RM-XXXXXX` |
| **User Story** | `US-XXXXXX-<slug>/user-story.md` | `03-user-story.yml` | `user-story` | Child of `FEAT-XXXXXX` |
| **Task Breakdown** | `tasks/TASK-XXXXXX-<slug>.md` | `04-task.yml` | `task` | Child of `US-XXXXXX` |

**Golden Rules for a Clean Project Tree:**
1. **No orphan tasks:** Never leave a `TASK-XXXXXX` Issue floating at root level — always link it as a Sub-issue under its `US-XXXXXX -> FEAT-XXXXXX -> RM-XXXXXX -> SPRINT-XXXXXX`.
2. **Do NOT add Pull Requests as separate rows in Project #1:** Only planning **Issues** belong as Project rows. Put `Closes #<task-issue-number>` in your PR body so GitHub links the PR inside the Task's **`Linked pull requests`** column and moves/closes the Task automatically on merge.
3. **Sync `Status` and `Sprint`:** Keep **Status** (`Todo`, `In Progress`, `Done`) and the **Sprint** iteration field (`SPRINT-000000`, `SPRINT-000001`, ...) updated on every item.

---

### Option A: Create, Link & Update Manually in GitHub Web UI

1. **Create the Issue from a Template:**
   - Open the repo's **Issues** tab -> click **New issue** -> select the matching form (`Sprint`, `Roadmap Item`, `Feature`, `User Story`, or `Task Breakdown`).
   - Start the **Title** with the claimed ID from `INDEX.md` (e.g., `FEAT-000001: JWT Auth Hardening`), fill in the form fields + repo Markdown path, and click **Create**.
2. **Nest the Issue Under Its Parent (Sub-issues):**
   - Open the **child** Issue -> in the right sidebar (or header **Relationships** section), click **Parent** -> search and select the parent Issue (`RM` -> `SPRINT`, `FEAT` -> `RM`, `US` -> `FEAT`, `TASK` -> `US`).
   - *(Alternative)* Open the **parent** Issue -> click **Add sub-issue -> Existing issue** and select the child Issue.
3. **Add to Project #1 (`reForm Delivery Plan`) & Set Fields:**
   - Still on the Issue's right sidebar under **Projects**, choose **`reForm Delivery Plan`**.
   - Set **Status** (`Todo`, `In Progress`, or `Done`) and **Sprint** (e.g., `SPRINT-000001`) right in the sidebar, or directly inside Project #1's **Table (`View 1`)** / **Board (`View 4`)**.
4. **Track Day-to-Day Updates & PR Merge:**
   - When starting work on a `TASK`, change **Status** to **`In Progress`** (on Board drag to `In Progress`, or in Table dropdown).
   - Open your Pull Request from `<prefix>/TASK-XXXXXX-<slug>` with `Closes #<task-issue-number>` in the PR description (do **not** add the PR itself to **Projects**).
   - When the PR merges, GitHub automatically closes the Task Issue, and Project automation moves its card to **`Done`**. For parent `US`, `FEAT`, `RM`, and `SPRINT` Issues, close them once all child sub-issues and exit criteria are `Done`.

---

### Option B: Create, Link & Update via GitHub CLI (`gh`)

*(Requires `gh auth login -s repo,workflow,project,read:org` — see [`MAINTENANCE_GUIDE.md` §1](../MAINTENANCE_GUIDE.md#git--github-workflow-setup).)*

1. **Create an Issue and add it to Project #1 (`reForm Delivery Plan`):**
   ```bash
   # Pick label from: sprint | roadmap-item | feature | user-story | task
   ISSUE_URL=$(gh issue create \
     --title "FEAT-000001: Auth & Workspace Hardening" \
     --label "feature" \
     --body "### Parent Roadmap Item: RM-000002\n- Doc: docs/planning/.../feature.md")

   echo "Created: $ISSUE_URL"
   ITEM_ID=$(gh project item-add 1 --owner KiwisCodes --url "$ISSUE_URL" --format json --jq '.id')
   ```

2. **Link the Child Issue Under Its Parent (`Sub-issues` REST API):**
   ```bash
   PARENT_NUM=14   # e.g. RM-000002 (#14)
   CHILD_NUM=25    # e.g. newly created FEAT-000001 (#25)

   CHILD_DB_ID=$(gh api "repos/KiwisCodes/reForm-Web-App/issues/$CHILD_NUM" --jq '.id')
   gh api --method POST "repos/KiwisCodes/reForm-Web-App/issues/$PARENT_NUM/sub_issues" \
     -F sub_issue_id="$CHILD_DB_ID"
   ```

3. **Set or Update `Status` (`Todo` / `In Progress` / `Done`) and `Sprint`:**
   ```bash
   # Inspect Project ID, Field IDs, Status option IDs, and Sprint iteration IDs once:
   gh project view 1 --owner KiwisCodes --format json --jq '{id, title}'
   gh project field-list 1 --owner KiwisCodes --format json

   # Update Status on an item (replace PROJECT_ID, ITEM_ID, FIELD_ID, OPTION_ID):
   gh project item-edit \
     --project-id PVT_kwHOCEa5Kc4BvidA \
     --id "$ITEM_ID" \
     --field-id PVTSSF_lAHOCEa5Kc4BvidAzhtiVXk \
     --single-select-option-id 47fc9ee4   # Todo=f75ad846 | In Progress=47fc9ee4 | Done=98236657

   # Assign Sprint iteration (get iteration ID from `gh project field-list` under Sprint):
   gh project item-edit \
     --project-id PVT_kwHOCEa5Kc4BvidA \
     --id "$ITEM_ID" \
     --field-id PVTIF_lAHOCEa5Kc4BvidAzhtjINo \
     --iteration-id "<sprint-iteration-id>"
   ```

4. **Link a PR to a Task (Without Adding a Duplicate PR Row) & Clean Up Mistakes:**
   ```bash
   # Open a PR that links automatically in the Task's "Linked pull requests" column:
   gh pr create --base main \
     --title "TASK-000008: Enforce @PreAuthorize on UserController" \
     --body "Closes #26"

   # If a PR was accidentally added as a standalone Project item, remove ONLY the Project item (does not delete the PR):
   gh project item-list 1 --owner KiwisCodes --format json --jq '.items[] | select(.content.type=="PullRequest") | {id, number: .content.number, title}'
   gh project item-delete 1 --owner KiwisCodes --id "<pr-project-item-id>"

   # Manually close a completed Sprint / RM / Feature / Story Issue and mark Done:
   gh issue close <issue-num> --reason completed
   ```

- Always claim the 6-digit ID in [`INDEX.md`](./INDEX.md) **first**, then reuse that exact ID across the Markdown doc, GitHub Issue title, Git branch name, commit header, and PR title.
- See [`PROGRAMMING_GUIDELINES.md` §8](../PROGRAMMING_GUIDELINES.md#8-github-issues-projects-ci--code-review-workflow) for the end-to-end PR, CI, and code review workflow.

---

## How Production Teams Keep This Lightweight

1. **Nested folders = automatic hierarchy:** `SPRINT-XXXXXX` -> `RM-XXXXXX` -> `FEAT-XXXXXX` -> `US-XXXXXX` -> `tasks/TASK-XXXXXX`. Size each `RM` to 1 focused aspect so it fits cleanly inside a Sprint.
2. **Bidirectional links:** Every doc links **up** to its parent (`Sprint -> Roadmap -> Feature -> Story`), **across** to engineering docs (`docs/analysis/`, `docs/architecture/`, `docs/data-models/`), and **down** to its children/PRs.
3. **Diagrams live in `docs/diagrams/`:** Generate HTML diagrams using `/diagram-design` ([cathrynlavery/diagram-design](https://github.com/cathrynlavery/diagram-design)), save them under `docs/diagrams/`, and link the `.html` file (plus embed `.png`/`.svg` if exported) inside the relevant Markdown doc.
4. **Right-size detail:** Sprints and `RM`s stay outcome-focused; technical details live in `docs/analysis/`, `docs/architecture/`, and `docs/data-models/` and are linked from the Feature/Story/Task rather than copy-pasted.
