# [FEAT-000000] <Feature Title>

> **Registry:** Claim the next `FEAT-XXXXXX` ID from [`docs/planning/INDEX.md`](../../../INDEX.md) (isolated counter starting at `000000`).
> **Status:** `Draft` | `In Review` | `Approved` | `In Progress` | `Done`
> **Parent Roadmap Item:** [RM-000000: <Roadmap Title>](../roadmap-item.md)
> **Feature Owner:** <Engineer / PM>

---

## 1. Links & Traceability
- **Parent:** [RM-XXX](../roadmap-item.md)
- **Child User Stories:**
  - [US-000000: <Story Title>](./US-000000-<slug>/user-story.md)
- **Detail Analysis:** [Analysis](../../../../analysis/<slug>.md)
- **Architecture & External Interfaces:**
  - [Design / ADR](../../../../architecture/<slug>.md)
  - [External Interface](../../../../architecture/<interface-slug>.md)
- **Data Models:**
  - [Logical Model](../../../../data-models/<ldm-slug>.md)
  - [Physical Model](../../../../data-models/<pdm-slug>.md)
- **Diagrams (`/diagram-design`):**
  - Interactive HTML: [Story Map](../../../../diagrams/feat-xxx-story-map.html)
  <!-- Optional if exported as image: ![Story Map](../../../../diagrams/feat-xxx-story-map.png) -->

---

## 2. Summary & User Value
Short 2–3 sentence summary of what capability is delivered and why users care.

## 3. Functional Overview & Modules Impacted
- **Backend Modules (`com.reForm.backend`):** `ai` / `auth` / `form` / `submission` / `user` / `core`
- **Frontend Feature Areas (`frontend/src/app/features/`):** `auth` / `workspace` / `form-builder` / `form-runner` / `submissions`

## 4. Feature Acceptance Criteria
- [ ] Criterion 1
- [ ] Criterion 2
- [ ] Spring Modulith boundary check (`ModuleArchitectureTests`) passes

## 5. Rollout, Feature Flags & Fallbacks
- Feature flag / Spring profile behavior (including `mock` profile if AI/external APIs are involved)
- Backward compatibility & rollback plan

---

## 6. Diagram Guidance (`/diagram-design`)
Use [`/diagram-design`](https://github.com/cathrynlavery/diagram-design) to create:
- **`story-map`**: Backbone activities mapped to User Story slices across releases.
- **`user-journey`** or **`service-blueprint`**: End-to-end user experience across frontend, backend, and external AI services.

## 7. How to Ask for Review
1. Link all child User Stories, Detail Analysis, Architecture/Interface docs, and Data Models above.
2. Open a PR with title `docs(planning): FEAT-XXX <title>`.
3. Tag **Tech Lead**, **Backend Owner**, **Frontend Owner**, and **Product**:
   - *Do the User Stories cover the full vertical slice of this feature?*
   - *Are module boundaries (ports/events) and external interface impacts clear?*
   - *Is the rollout/fallback strategy (including `mock` mode) safe?*
