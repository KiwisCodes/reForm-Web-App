# [LDM] <Domain / Module> Logical Data Model

> **Status:** `Draft` | `In Review` | `Approved`
> **Bounded Context / Module:** `form` | `submission` | `user` | `ai`
> **Linked Physical Model:** [Physical Data Model](./<module>-physical.md)
> **Linked Planning / Analysis:** [RM-000000](../planning/SPRINT-000000-<slug>/RM-000000-<slug>/roadmap-item.md) | [Analysis](../analysis/<slug>.md)

---

## 1. Diagrams (`/diagram-design`)
- **Logical ER Diagram:** [Logical ER](../diagrams/<module>-ldm.html)
<!-- Optional if exported as image: ![Logical ER](../diagrams/<module>-ldm.png) -->

---

## 2. Domain Entities, Aggregates & Value Objects
- **Aggregate Root:** e.g., `Form` (owns `AbstractBlock`s and `FormAiAgentProfile`)
- **Cross-Module References (by ID only):** e.g., `Form.workspaceId -> Workspace`, `Submission.formId -> Form`

### Entity Definitions
| Entity / Value Object | Role | Key Attributes (Logical Types) | Invariants / Business Rules |
| :--- | :--- | :--- | :--- |
| `Form` | Aggregate Root | `id`, `title`, `slug`, `status`, `blocks[]` | `slug` requires non-empty `title`; only `PUBLISHED` forms accept submissions |

## 3. Relationships & Cardinalities
| From | Relationship | To | Cardinality | Notes |
| :--- | :--- | :--- | :--- | :--- |
| `Workspace` | contains | `Form` | `1 : N` (by `workspaceId`) | Enforced via ports, not cross-module JPA FK |

## 4. Lifecycle & Ownership Rules
- Which module owns writes vs. read projections (`IFormQueryPort`, `IFormAiPort`, etc.)
- Retention, soft-delete, or archival rules

---

## 5. Which `/diagram-design` Diagrams to Draw
Use [`/diagram-design`](https://github.com/cathrynlavery/diagram-design) and save `.html` files to `docs/diagrams/`:
- **Entities, attributes, and cardinalities** -> **`er`**
- **Java domain/value-object structure** -> **`uml-class`** (when polymorphic hierarchies like `AbstractBlock` matter)

## 6. How to Ask for Review
1. Verify no cross-module object graphs violate Spring Modulith boundaries (cross-module links use IDs + ports).
2. Link the matching Physical Data Model (`TEMPLATE-PHYSICAL.md`) and `er` diagram.
3. Open a PR with title `docs(data-model): <module> logical model` and tag **Domain/Backend Owner** and **Tech Lead**:
   - *Are aggregate boundaries and invariants right?*
   - *Are cross-module references strictly ID-based?*
