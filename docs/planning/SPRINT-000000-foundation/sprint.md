# [SPRINT-000000] Platform Foundation, Architecture Guardrails & Tooling Baseline

> **Registry:** Claimed from [`docs/planning/INDEX.md`](../INDEX.md)
> **Status:** `Completed`
> **Target Release:** `0.0.1` *(Foundation Baseline)*
> **Timebox:** Initial Setup -> `2026-12-12`
> **Lead:** Platform / Architecture Team

---

## 1. Links & Traceability
- **Roadmap Items (`RM`) in This Sprint:**
  - [RM-000000: Platform Foundation & Engineering Baseline](./RM-000000-platform-foundation/roadmap-item.md)
- **GitHub Project:** [reForm Delivery Plan](https://github.com/users/KiwisCodes/projects/1)

---

## 2. Sprint Goal & Definition of Success
Establish a clean, modular, documented engineering baseline so future product Sprints (`SPRINT-000001+`) can build and ship features cleanly from design docs first.

- **Target Outcome:** Verified Spring Modulith core (`user`, `form`, `submission`, `auth`), Liquibase DB schema (`ddl-auto: validate` + `--rollback`), Angular 21 scaffold, formatted OpenAPI spec, `.githooks/pre-push`, CI skeleton, and full team handbooks.

## 3. Sprint Exit Criteria
- [x] `ModuleArchitectureTests` and `BackendApplicationTests` pass (`9/9` backend tests)
- [x] Frontend `typecheck`, `lint`, `test` (`2/2`), and `build` pass
- [x] Formatted `docs/architecture/openapi.json` regenerated via `./mvnw verify -DskipTests`
- [x] Unplanned `ai/` runtime and Bucket4j rate limiting removed cleanly to rebuild from docs later
