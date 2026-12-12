# [DESIGN] <Architecture / Feature Design Title>

> **Status:** `Draft` | `In Review` | `Accepted` | `Implemented` | `Superseded`
> **Author:** <Name>
> **Linked Planning Items:** [RM-000000](../planning/SPRINT-000000-<slug>/RM-000000-<slug>/roadmap-item.md) | [US-000000](../planning/SPRINT-000000-<slug>/RM-000000-<slug>/US-000000-<slug>/user-story.md)
> **Linked Analysis:** [Detail Analysis](../analysis/<slug>.md)

---

## 1. Related Docs & Diagrams
- **ADRs:** [ADR-XXXX](./adr/XXXX-<slug>.md)
- **External Interfaces:** [Interface Spec](./<interface-slug>.md) | [OpenAPI](./openapi.json)
- **Data Models:** [Logical](../data-models/<ldm-slug>.md) | [Physical](../data-models/<pdm-slug>.md)
- **Diagrams (`/diagram-design`):**
  - System / Topology: [Architecture Diagram](../diagrams/<slug>-arch.html)
  - Before/After Delta (if refactoring): [Architecture Delta](../diagrams/<slug>-delta.html)
  - Sequence Flow: [Sequence Diagram](../diagrams/<slug>-sequence.html)
  <!-- Optional if exported as image: ![Architecture Diagram](../diagrams/<slug>-arch.png) -->

---

## 2. Context & Problem Statement
Why are we making this design change? What constraints (Spring Modulith boundaries, latency, cost, security) apply?

## 3. Proposed Architecture
### 3.1 Modular Monolith Impact (`com.reForm.backend`)
- **Modules touched:** `ai` / `auth` / `core` / `form` / `submission` / `user`
- **New/updated Ports & DTOs:** (`*.port`, `*.dto`)
- **Domain/Spring Events:** (`*.event`)
- **Boundary rules:** Confirm zero cross-module `repository`/`entity` imports (`ModuleArchitectureTests`).

### 3.2 Component & Runtime Design
Explain key components, async boundaries (`@Async`, Redis, WebSockets), caching, and `mock` profile support.

## 4. Alternatives Considered & Trade-offs
| Option | Pros | Cons | Decision |
| :--- | :--- | :--- | :--- |
| Option A (Chosen) | ... | ... | Accepted |
| Option B | ... | ... | Rejected because ... |

## 5. Security, Observability & Rollout Plan
- Auth / RBAC (`@PreAuthorize`, workspace scoping)
- Logging / metrics (MDC `sessionId`, health checks)
- Migration / backward compatibility / rollback steps

---

## 6. Which `/diagram-design` Diagrams to Draw
Use [`/diagram-design`](https://github.com/cathrynlavery/diagram-design) and save `.html` files to `docs/diagrams/`:
- **New topology / component boundaries** -> **`architecture`**
- **Refactoring existing topology** -> **`architecture-delta`** (Before / After + Changes ledger)
- **Runtime request / WebSocket / event flow** -> **`sequence`** or **`data-flow`**
- **Infrastructure / container / cloud topology** -> **`deployment`**

## 7. How to Ask for Review
1. Ensure all referenced diagrams are linked in Section 1 and saved in `docs/diagrams/`.
2. Open a PR with title `docs(arch): <design title>`.
3. Tag **Tech Lead**, **Backend/Frontend Owners**, and **Security Reviewer** with these questions:
   - *Do module ports and events keep the dependency graph acyclic (`ModuleArchitectureTests`)?*
   - *Are the rejected alternatives and trade-offs fair?*
   - *Are failure modes, timeouts, and rollback steps covered?*
