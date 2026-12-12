# [RM-000000] <Roadmap Item Title>

> **Registry:** Claim the next `RM-XXXXXX` ID from [`docs/planning/INDEX.md`](../../INDEX.md) (isolated counter starting at `000000`).
> **Status:** `Draft` | `In Review` | `Approved` | `In Progress` | `Done`
> **Parent Sprint:** [SPRINT-000000: <Sprint Goal>](../sprint.md)
> **Target Release:** `0.0.x` | `0.1.0-alpha` | `0.2.0-beta` | `1.0.0-rc` | `1.0.0`
> **Owner:** <Product / Tech Lead>
> **Target Window:** <e.g., Sprint 01 / Q1 2027>

---

## 1. Links & Traceability
- **Parent Sprint:** [SPRINT-000000](../sprint.md)
- **Child User Stories:**
  - [US-000000: <Story Title>](./US-000000-<slug>/user-story.md)
- **Supporting Analysis:** [Detail Analysis](../../../analysis/<slug>.md)
- **Architecture / ADRs / Interfaces:** [Design Doc](../../../architecture/<slug>.md) | [OpenAPI](../../../architecture/openapi.json)
- **Data Models:** [Logical](../../../data-models/<module>-logical.md) | [Physical](../../../data-models/<module>-physical.md)
- **Diagrams (`/diagram-design`):**
  - Interactive HTML: [Roadmap Timeline](../../../diagrams/rm-xxx-timeline.html)
  <!-- Optional if exported as image: ![Roadmap Timeline](../../../diagrams/rm-xxx-timeline.png) -->

---

## 2. Problem Statement & Business Goal
- **Problem:** What user or business pain point exists today?
- **Goal / Outcome:** What measurable outcome defines success?
- **Target Personas:** `FORM_BUILDER` / `FORM_FILLER` / `ADMIN`

## 3. Success Metrics (KPIs)
- Metric 1 (Baseline -> Target)
- Metric 2 (Baseline -> Target)

## 4. Scope
- **In Scope:**
  - ...
- **Out of Scope (Non-Goals):**
  - ...

## 5. Risks & Dependencies
| Risk / Dependency | Impact | Mitigation / Owner |
| :--- | :--- | :--- |
| ... | High/Med/Low | ... |

---

## 6. Diagram Guidance (`/diagram-design`)
Use [`/diagram-design`](https://github.com/cathrynlavery/diagram-design) to create:
- **`timeline`** or **`gantt`**: Milestone sequencing and cross-team dependencies.
- **`quadrant`**: Scope prioritization (impact vs. effort) when aligning stakeholders.

## 7. How to Ask for Review
1. Fill out sections 1–5 and generate the roadmap timeline diagram in `docs/diagrams/`.
2. Open a PR with title `docs(planning): RM-XXX <title>`.
3. Tag **Product Lead** and **Tech Lead** and include these prompts in the PR description:
   - *Are the KPIs measurable and realistic for the target window?*
   - *Are non-goals explicit enough to prevent scope creep?*
   - *Are cross-module or external dependencies identified?*
