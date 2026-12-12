# [RM-000001] Baseline Architecture, Data Model & Diagram Docs

> **Registry:** Claimed from [`docs/planning/INDEX.md`](../../INDEX.md)
> **Status:** `Draft`
> **Parent Sprint:** [SPRINT-000001: Existing Codebase Exploration, Hardening & Documentation](../sprint.md)
> **Target Release:** `0.0.2`
> **Owner:** Platform / Architecture Team
> **Target Window:** Sprint 1 (`2026-12-12` -> `2026-12-26`)

---

## 1. Links & Traceability
- **Parent Sprint:** [SPRINT-000001](../sprint.md)
- **Child Features:**
  - *(To be broken down next: `FEAT-000001` Baseline ADRs, `FEAT-000002` Logical & Physical Data Models + ER Diagrams, `FEAT-000003` Core/Auth/Form/Submission Analysis & Sequence Diagrams)*
- **Templates Used:**
  - [TEMPLATE-ADR.md](../../../architecture/TEMPLATE-ADR.md)
  - [TEMPLATE-DESIGN.md](../../../architecture/TEMPLATE-DESIGN.md)
  - [TEMPLATE-LOGICAL.md](../../../data-models/TEMPLATE-LOGICAL.md)
  - [TEMPLATE-PHYSICAL.md](../../../data-models/TEMPLATE-PHYSICAL.md)
- **Diagrams (`/diagram-design`):**
  - Interactive HTML: [System Architecture & ER Diagrams](../../../diagrams/) *(to be generated)*

---

## 2. Problem Statement & Business Goal
- **Problem:** Official engineering folders (`docs/architecture/adr/`, `docs/data-models/`, `docs/analysis/`, `docs/diagrams/`) currently hold templates only — architectural choices, table relationships, and module flows are scattered across code comments and personal `docs/knowledge/` notes.
- **Goal / Outcome:** Record the baseline architectural decisions, data models, and system diagrams in official `docs/` so every team member shares one verified source of truth before new feature sprints begin.
- **Target Personas:** Backend/Frontend Developers, Tech Leads, and AI coding agents.

## 3. Success Metrics (KPIs)
- 4 baseline ADRs (`ADR-0001` Spring Modulith, `ADR-0002` Liquibase + `--rollback`, `ADR-0003` `@Profile("mock")` parity, `ADR-0004` Angular 21 Signals) accepted in `docs/architecture/adr/`.
- 100% of current PostgreSQL tables (`users`, `workspaces`, `workspace_members`, `forms`, `form_ai_agent_profiles`, `submission`) documented in Logical + Physical Data Models under `docs/data-models/`.
- Interactive `/diagram-design` `.html` diagrams saved in `docs/diagrams/` for Module DAG, ER Schema, and Request/Auth Flows.

## 4. Scope
- **In Scope:**
  - Baseline ADRs (`ADR-0001`..`0004`)
  - Logical & Physical Data Models matching `001-initial-schema.sql` and JPA entities
  - Detail Analysis & Design docs for existing `auth`, `user`, `form`, and `submission` flows
  - `/diagram-design` `.html` diagrams linked from official docs
- **Out of Scope (Non-Goals):**
  - Writing specs for future/deleted `ai/` or Stripe billing subsystems (planned in `SPRINT-000002+`)
  - Changing Java code or SQL schemas (handled in `RM-000002` and `RM-000003`)

## 5. Risks & Dependencies
| Risk / Dependency | Impact | Mitigation / Owner |
| :--- | :--- | :--- |
| Docs drifting from actual Java entities/SQL | High | Cross-check every column against `001-initial-schema.sql` and `@Entity` classes |
| Docs referencing deleted `ai/` classes as active | Medium | Keep `dormant-form-ai-profile.md` explicitly scoped to `form/` |

---

## 6. Diagram Guidance (`/diagram-design`)
Use [`/diagram-design`](https://github.com/cathrynlavery/diagram-design) to create:
- **`architecture`**: Current Spring Modulith module dependency DAG (`auth`, `user`, `form`, `submission`, `core`).
- **`er`** / **`database-schema`**: Logical & Physical schema across all 6 PostgreSQL tables + JSONB structures.

## 7. How to Ask for Review
1. Verify zero official specs remain only inside `docs/knowledge/`.
2. Open PRs (`docs(arch|data-model): ...`) and tag **Tech Lead** + both developers to verify accuracy against the codebase.
