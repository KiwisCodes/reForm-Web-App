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

## Syncing Planning Docs with GitHub Issues & Project (`reForm Delivery Plan`)

Markdown files under `docs/planning/` are the **versioned specification**; GitHub Issues and Project #1 (**reForm Delivery Plan**) track **live execution state** (`Todo` / `In Progress` / `In Review` / `Done`):

| Planning Level | Repo Doc (`docs/planning/`) | GitHub Issue Template (`.github/ISSUE_TEMPLATE/`) | Project Tracking |
| :--- | :--- | :--- | :--- |
| **Sprint** | `SPRINT-XXXXXX-<slug>/sprint.md` | `00-sprint.yml` | Sprint goal/timebox card + Project `Sprint` field |
| **Roadmap Item** | `RM-XXXXXX-<slug>/roadmap-item.md` | `01-roadmap-item.yml` | 1-aspect `RM` linked under its `SPRINT` |
| **Feature** | `FEAT-XXXXXX-<slug>/feature.md` | `02-feature.yml` | Linked as child sub-issue of its `RM` |
| **User Story** | `US-XXXXXX-<slug>/user-story.md` | `03-user-story.yml` | Description + Functional/NFR AC tables; linked under `FEAT` |
| **Task Breakdown** | `tasks/TASK-XXXXXX-<slug>.md` | `04-task.yml` | Picked up by devs on `<type>/TASK-XXXXXX-<slug>` branch; closed by PR `Closes #<issue>` |

- Always claim the 6-digit ID in [`INDEX.md`](./INDEX.md) **first**, then put the same ID in the GitHub Issue title, Git branch name, commit header, and PR title.
- See [`PROGRAMMING_GUIDELINES.md` §8](../PROGRAMMING_GUIDELINES.md#8-github-issues-projects-ci--code-review-workflow) for step-by-step Developer and Team Lead workflows.

---

## How Production Teams Keep This Lightweight

1. **Nested folders = automatic hierarchy:** `SPRINT-XXXXXX` -> `RM-XXXXXX` -> `FEAT-XXXXXX` -> `US-XXXXXX` -> `tasks/TASK-XXXXXX`. Size each `RM` to 1 focused aspect so it fits cleanly inside a Sprint.
2. **Bidirectional links:** Every doc links **up** to its parent (`Sprint -> Roadmap -> Feature -> Story`), **across** to engineering docs (`docs/analysis/`, `docs/architecture/`, `docs/data-models/`), and **down** to its children/PRs.
3. **Diagrams live in `docs/diagrams/`:** Generate HTML diagrams using `/diagram-design` ([cathrynlavery/diagram-design](https://github.com/cathrynlavery/diagram-design)), save them under `docs/diagrams/`, and link the `.html` file (plus embed `.png`/`.svg` if exported) inside the relevant Markdown doc.
4. **Right-size detail:** Sprints and `RM`s stay outcome-focused; technical details live in `docs/analysis/`, `docs/architecture/`, and `docs/data-models/` and are linked from the Feature/Story/Task rather than copy-pasted.
