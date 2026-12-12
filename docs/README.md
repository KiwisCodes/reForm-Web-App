# reForm Documentation Hub

This directory stores all Markdown specifications, planning breakdowns, architecture/interface docs, data models, and `/diagram-design` visuals for **reForm**. All documentation files are **Markdown (`.md`)**; visual diagrams are self-contained **`.html`** files (plus optional `.png`/`.svg` image exports) stored in `docs/diagrams/` and linked from the relevant Markdown doc.

> **Start Here:**
> - **Before Running Locally:** Follow [`MAINTENANCE_GUIDE.md`](./MAINTENANCE_GUIDE.md) (containers, Liquibase, `mock` profile, IDE setup).
> - **Developers:** Read [`PROGRAMMING_GUIDELINES.md`](./PROGRAMMING_GUIDELINES.md) for coding standards, branching strategy, modular monolith/DDD rules, Angular 21 practices, and testing.
> - **AI Coding Agents / Harnesses:** Read [`AGENTS.md`](../AGENTS.md) at the repository root.

---

## Directory Structure

```text
docs/
├── README.md                                  # This index & documentation workflow
├── MAINTENANCE_GUIDE.md                       # Pre-flight setup checklist & troubleshooting
├── PROGRAMMING_GUIDELINES.md                  # Developer handbook (clean code, branching, testing)
├── planning/
│   ├── README.md                              # Sprint -> RM -> Feature -> User Story -> Task docs & GitHub Project guide
│   ├── INDEX.md                               # Isolated 6-digit counters (SPRINT, RM, FEAT, US, TASK from 000000)
│   ├── _templates/
│   │   ├── sprint.template.md
│   │   ├── roadmap-item.template.md
│   │   ├── feature.template.md
│   │   ├── user-story.template.md
│   │   └── task-breakdown.template.md
│   └── SPRINT-000000-<slug>/                  # Nested Sprint -> RM -> Feature -> Story -> tasks/ folders
├── analysis/
│   └── TEMPLATE.md                            # Detail Analysis template
├── architecture/
│   ├── openapi.json                           # Auto-generated via `cd backend && ./mvnw verify`
│   ├── TEMPLATE-DESIGN.md                     # System / Feature Architecture Design template
│   ├── TEMPLATE-ADR.md                        # Architecture Decision Record template
│   └── TEMPLATE-EXTERNAL-INTERFACE.md         # External Interface / WebSocket / 3P API template
├── data-models/
│   ├── TEMPLATE-LOGICAL.md                    # Logical Data Model (LDM) template
│   └── TEMPLATE-PHYSICAL.md                   # Physical Data Model (PDM) template
├── diagrams/
│   └── README.md                              # /diagram-design HTML & image export conventions
└── knowledge/                                 # Personal dev study notes per developer (e.g., pth/, tdt/ — NOT official specs)
```

> **Note on `docs/knowledge/`:** Folders inside `docs/knowledge/` (like `pth/`, `tdt/`) are **personal developer notes and study journals** for each team member's own learning. Official specs, designs, ADRs, and data models must always live in `planning/`, `analysis/`, `architecture/`, `data-models/`, and `diagrams/`.

---

## End-to-End Traceability & Linking

Every change flows from broadest business intent down to code and verification:

```text
Sprint (SPRINT-XXX)
  └── Roadmap Item (RM-XXX)
        └── Feature (FEAT-XXX)
              ├── Detail Analysis (docs/analysis/<slug>.md)   [optional]
              ├── Architecture / ADR / External Interface (docs/architecture/...)
              ├── Logical & Physical Data Models (docs/data-models/...)
              └── User Story (US-XXX)
                    └── tasks/TASK-XXX -> Code & PRs
```

- **Upward & Downward Links:** Every doc includes a **Links & Traceability** section at the top pointing to its parent, children, and sibling engineering docs.
- **Target Release:** `sprint.md` and `roadmap-item.md` specify their `Target Release` (`0.1.0-alpha.1`, `0.2.0-beta.1`, `1.0.0`, etc. — see [`PROGRAMMING_GUIDELINES.md` §10](./PROGRAMMING_GUIDELINES.md#10-versioning--release-strategy-semver--release-stages)).
- **ID Counters:** Always claim and increment the next isolated 6-digit ID (`SPRINT-000000`, `RM-000000`, `FEAT-000000`, `US-000000`, `TASK-000000`) in [`docs/planning/INDEX.md`](./planning/INDEX.md).
- **OpenAPI Spec:** Never edit `docs/architecture/openapi.json` by hand — regenerate it with `cd backend && ./mvnw verify` (`springdoc-openapi-maven-plugin`).
- **Database Migrations:** Schema changes go through Liquibase (`backend/src/main/resources/db/changelog/`) with Hibernate `ddl-auto: validate` — document table/column changes in `docs/data-models/`.

---

## Diagramming Standard (`/diagram-design`)

Everyone working on this repo must install and use the **`diagram-design`** skill:
- **Skill Repository:** https://github.com/cathrynlavery/diagram-design
- **Invocation:** `/diagram-design`

### Which Diagram to Draw per Document Type
| Document Type | `/diagram-design` Visual Types |
| :--- | :--- |
| **Sprint** (`planning/`) | `timeline`, `gantt` |
| **Roadmap Item** (`planning/`) | `timeline`, `gantt`, `quadrant` |
| **Feature** (`planning/`) | `story-map`, `user-journey`, `service-blueprint` |
| **User Story** (`planning/`) | `flowchart`, `sequence` |
| **Task Breakdown** (`planning/`) | `tree` (**Traceable block decomposition**) |
| **Detail Analysis** (`analysis/`) | `state`, `flowchart`, `sequence`, `swimlane` |
| **Architecture / Design** (`architecture/`) | `architecture`, `architecture-delta`, `deployment`, `sequence` |
| **External Interfaces** (`architecture/`) | `sequence`, `dp-integration`, `architecture` |
| **Logical Data Model** (`data-models/`) | `er`, `uml-class` |
| **Physical Data Model** (`data-models/`) | `database-schema`, `er` |

### Linking Diagrams Inside Markdown Docs
Save generated diagrams in `docs/diagrams/` and link them from the corresponding `.md` doc:
```markdown
- Interactive diagram: [Form Lifecycle](../diagrams/form-lifecycle.html)
<!-- If you also exported a PNG/SVG snapshot, embed it below: -->
![Form Lifecycle](../diagrams/form-lifecycle.png)
```

---

## How to Ask for Review
Every template includes a **How to Ask for Review** section at the bottom:
1. Fill out the traceability links and attach/link the `/diagram-design` diagram(s).
2. Run `cd backend && ./mvnw verify` if REST endpoints changed so `docs/architecture/openapi.json` updates automatically.
3. Open a focused PR (`docs(planning|analysis|arch|data-model): ...`), tag the listed domain/tech/security reviewers, and paste the template's review questions in the PR description.
