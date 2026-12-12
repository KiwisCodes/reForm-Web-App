# [SPRINT-000000] <Sprint Goal Title>

> **Registry:** Claim the next `SPRINT-XXXXXX` ID from [`docs/planning/INDEX.md`](../INDEX.md) (isolated counter starting at `000000`).
> **Status:** `Planned` | `Active` | `Completed` | `Cancelled`
> **Target Release:** `0.0.x` | `0.1.0-alpha.1` | `0.2.0-beta.1` | `1.0.0-rc.1` | `1.0.0`
> **Timebox:** `YYYY-MM-DD` -> `YYYY-MM-DD` (1–2 weeks)
> **Lead:** <Team Lead / Owner>

---

## 1. Links & Traceability
- **Roadmap Items (`RM`) in This Sprint:**
  - [RM-000000: <Aspect Title>](./RM-000000-<slug>/roadmap-item.md)
- **GitHub Project:** [reForm Delivery Plan](https://github.com/users/KiwisCodes/projects/1)
- **Diagrams (`/diagram-design`):**
  - Interactive HTML: [Sprint Timeline](../../diagrams/sprint-xxx-timeline.html)
  <!-- Optional if exported as image: ![Sprint Timeline](../../diagrams/sprint-xxx-timeline.png) -->

---

## 2. Sprint Goal & Definition of Success
State the single clear outcome this Sprint delivers (1–2 sentences) and how we demo it at Sprint Review.

- **Target Outcome:** ...
- **Demo / Verification Goal:** ...

## 3. Scope & Carryover Boundaries
- **Committed `RM`s (Focused 1-Aspect Items):**
  - `RM-XXXXXX`: ...
- **Explicitly Deferred to Next Sprint:**
  - ...

## 4. Sprint Exit Criteria
- [ ] All committed User Stories satisfy their Functional & Non-Functional AC tables
- [ ] Backend tests pass (`cd backend && ./mvnw test`, including `ModuleArchitectureTests` & `BackendApplicationTests`)
- [ ] Frontend checks pass (`cd frontend && npm run typecheck && npm run lint && npm test && npm run build`)
- [ ] Liquibase migrations include `--rollback` SQL and `openapi.json` is up to date
- [ ] All GitHub Issues in this Sprint are `Closed` / `Done` on **reForm Delivery Plan**

---

## 5. Diagram Guidance (`/diagram-design`)
Use [`/diagram-design`](https://github.com/cathrynlavery/diagram-design) to create:
- **`timeline`** or **`gantt`**: Sequencing the Sprint's Roadmap Items and dependencies.

## 6. How to Ask for Review
1. Confirm each `RM` fits cleanly inside this Sprint timebox.
2. Open Sprint planning review tagging **Team Lead** and team members:
   - *Is the Sprint goal realistic for the timebox?*
   - *Are dependencies between `RM`s and modules clear?*
