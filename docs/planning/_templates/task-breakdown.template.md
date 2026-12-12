# [TASK-000000] <Task Title>

> **Registry:** Claim the next `TASK-XXXXXX` ID from [`docs/planning/INDEX.md`](../../../../../INDEX.md) (isolated counter starting at `000000`).
> **Status:** `Todo` | `In Progress` | `In Review` | `Done`
> **Parent User Story:** [US-000000: <Story Title>](../user-story.md)
> **Owner:** <Developer>
> **Estimate:** <e.g., 0.5d / 2 pts>

---

## 1. Links & Traceability
- **Parent User Story:** [US-XXX](../user-story.md)
- **Related Docs:** [Data Model](../../../../../../data-models/<slug>.md) | [Interface](../../../../../../architecture/<slug>.md)
- **Diagrams (`/diagram-design`):**
  - Interactive HTML (Block Decomposition Tree): [Task Decomposition](../../../../../../diagrams/task-xxx-decomposition.html)
  <!-- Optional if exported as image: ![Task Decomposition](../../../../../../diagrams/task-xxx-decomposition.png) -->
- **Implementation PR:** `<PR link>`

---

## 2. Task Breakdown Blocks (ID-Addressable)

Break complex tasks into discrete, verifiable blocks (maps directly to `/diagram-design`'s **Traceable block decomposition** `tree` pattern):

### Block `B-1`: <Sub-task / Component Name>
- **Layer / Module:** `<backend/module or frontend/feature>`
- **Input:** `<DTO / Event / HTTP request / Props>`
- **Output:** `<Port response / Event emitted / UI state>`
- **Constraints & Invariants:** `<Validation, @PreAuthorize, Spring Modulith port rules, idempotency>`
- **Target Files:**
  - `path/to/FileA.java`
  - `path/to/FileB.ts`

### Block `B-2`: <Sub-task / Component Name>
- **Layer / Module:** `<...>`
- **Input:** `<...>`
- **Output:** `<...>`
- **Constraints & Invariants:** `<...>`
- **Target Files:**
  - `...`

---

## 3. Verification & Definition of Done
- [ ] Unit tests added/updated (`./mvnw test` or `cd frontend && npm test`)
- [ ] `ModuleArchitectureTests` passes (no cross-module entity/repository leaks)
- [ ] Liquibase migration (with `--rollback` SQL) added under `backend/src/main/resources/db/changelog/changes/` if DB schema changed (`ddl-auto: validate` passes)
- [ ] Works under `SPRING_PROFILES_ACTIVE=mock` (no API keys required)
- [ ] OpenAPI spec regenerated if REST endpoints changed (`./mvnw verify`)
- [ ] Docs/diagrams updated if behavior or schema changed

---

## 4. Diagram Guidance (`/diagram-design`)
Use [`/diagram-design`](https://github.com/cathrynlavery/diagram-design) when a task has 3+ collaborating blocks:
- **`tree` (Traceable block decomposition)**: Shows parent task -> child blocks with per-block I/O, constraints, and target file links.

## 5. How to Ask for Review
1. Link this task in your code PR description (`Implements TASK-XXX / US-XXX`).
2. Self-check the Definition of Done above before requesting review.
3. Tag a **Module Peer Reviewer** and ask:
   - *Does every block respect module port/event boundaries?*
   - *Are edge cases and failure paths tested without mocking away the core contract?*
