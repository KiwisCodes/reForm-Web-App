# Planning Hierarchy (`Roadmap Item -> Feature -> User Story -> Task Breakdown`)

This folder organizes product and engineering planning from broadest outcome down to executable implementation tasks, following standard production delivery hierarchy.

## Production Hierarchy

All IDs are **6-digit zero-padded**, starting at `000000`, with **isolated counters** per level tracked in [`INDEX.md`](./INDEX.md).

| Level | Scope | Folder / File | Purpose | Recommended `/diagram-design` Visual |
| :--- | :--- | :--- | :--- | :--- |
| **1. Roadmap Item** | Broadest (Quarter / Initiative) | `RM-000000-<slug>/roadmap-item.md` | Why we are investing, target outcomes/KPIs, scope boundaries, milestones | `timeline`, `gantt`, or `quadrant` |
| **2. Feature** | Deliverable capability | `RM-000000-<slug>/FEAT-000000-<slug>/feature.md` | What capability ships, architecture/data impact, acceptance overview | `story-map` or `user-journey` |
| **3. User Story** | Vertical user slice | `.../US-000000-<slug>/user-story.md` | Who gets value, Given/When/Then acceptance criteria, edge cases | `flowchart` or `sequence` |
| **4. Task Breakdown** | Engineering execution & blocks | `.../TASK-000000-<slug>.md` | Traceable task breakdown blocks: inputs/outputs, files/modules touched, tests, DoD | **Block Decomposition Tree** (`tree`) |

## Folder Layout

```text
docs/planning/
├── README.md
├── INDEX.md                       # Append-only isolated ID counters (RM, FEAT, US, TASK starting at 000000)
├── _templates/
│   ├── roadmap-item.template.md
│   ├── feature.template.md
│   ├── user-story.template.md
│   └── task-breakdown.template.md
└── RM-000000-voice-form-builder/
    ├── roadmap-item.md
    └── FEAT-000000-ai-layout-copilot/
        ├── feature.md
        └── US-000000-add-block-by-voice/
            ├── user-story.md
            ├── TASK-000001-form-ai-port.md
            └── TASK-000002-angular-canvas-sync.md
```

## How Production Teams Keep This Lightweight

1. **Nested folders = automatic hierarchy:** Put every Feature folder inside its parent Roadmap Item folder, every User Story folder inside its parent Feature folder, and every Task Breakdown file inside its parent User Story folder.
2. **Bidirectional links:** Every doc links **up** to its parent (`Roadmap -> Feature -> Story`), **across** to engineering docs (`docs/analysis/`, `docs/architecture/`, `docs/data-models/`), and **down** to its children/PRs.
3. **Diagrams live in `docs/diagrams/`:** Generate HTML diagrams using `/diagram-design` ([cathrynlavery/diagram-design](https://github.com/cathrynlavery/diagram-design)), save them under `docs/diagrams/`, and link the `.html` file (plus embed `.png`/`.svg` if exported) inside the relevant Markdown doc.
4. **Right-size detail:** Roadmap items stay outcome-focused; technical details live in `docs/analysis/`, `docs/architecture/`, and `docs/data-models/` and are linked from the Feature/Story/Task rather than copy-pasted.
