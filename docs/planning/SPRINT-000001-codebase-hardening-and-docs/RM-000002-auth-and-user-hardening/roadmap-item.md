# [RM-000002] Auth, User & Workspace Security Hardening

> **Registry:** Claimed from [`docs/planning/INDEX.md`](../../INDEX.md)
> **Status:** `Draft`
> **Parent Sprint:** [SPRINT-000001: Existing Codebase Exploration, Hardening & Documentation](../sprint.md)
> **Target Release:** `0.0.2`
> **Owner:** Backend / Security Owner
> **Target Window:** Sprint 1 (`2026-12-12` -> `2026-12-26`)

---

## 1. Links & Traceability
- **Parent Sprint:** [SPRINT-000001](../sprint.md)
- **Child Features:**
  - *(To be broken down next: `FEAT-000004` User Endpoint Authorization & Secret-Safe Logging, `FEAT-000005` Centralized CORS & Registration Error Semantics, `FEAT-000006` Auth & Workspace Security Test Suite)*
- **Target Code Areas:**
  - `backend/src/main/java/com/reForm/backend/user/controller/UserController.java`
  - `backend/src/main/java/com/reForm/backend/user/controller/WorkspaceController.java`
  - `backend/src/main/java/com/reForm/backend/user/service/UserServiceImpl.java`
  - `backend/src/main/java/com/reForm/backend/auth/controller/AuthController.java`
  - `backend/src/main/java/com/reForm/backend/auth/config/SecurityConfig.java`

---

## 2. Problem Statement & Business Goal
- **Problem:** Code audit identified security and hygiene gaps in existing `user` & `auth` code:
  1. `UserController` (`GET`/`PATCH`/`DELETE /api/v1/users/{id}`) has no `@PreAuthorize` self-only ownership guard (IDOR risk).
  2. `UserController#registerUser` logs the full `UserRegisterRequestDto` record, printing the plaintext `password` into server logs.
  3. Duplicate email registration in `UserServiceImpl` throws `IllegalArgumentException` instead of a clean `409 Conflict` domain exception.
  4. Controllers (`AuthController`, `UserController`, `WorkspaceController`) scatter hardcoded `@CrossOrigin(origins = "${app.cors.allowed-origins:http://localhost:3000}")` fallbacks instead of centralized CORS (`localhost:4200` Angular dev default).
- **Goal / Outcome:** Harden identity, authorization, CORS, and secret-safe logging in `auth` and `user`, backed by automated security tests.
- **Target Personas:** `FORM_BUILDER`, `FORM_FILLER`, `ADMIN`.

## 3. Success Metrics (KPIs)
- `0` cross-user IDOR access allowed on `/api/v1/users/{id}` (verified by `@WithMockUser` / `MockMvc` security tests returning `403`).
- `0` passwords or JWT secrets written to `CONSOLE` or file logs on registration/login.
- `100%` of `Auth` / `User` / `Workspace` controller access rules covered by unit + integration tests.

## 4. Scope
- **In Scope:**
  - Self-ownership authorization on `UserController` (`@PreAuthorize` + `AuthenticatedUser`)
  - Removing raw DTO password logging in `UserController`
  - Dedicated duplicate-email conflict handling (`409 Conflict`)
  - Centralizing CORS config in `SecurityConfig` / `application.yml` (`http://localhost:4200`)
  - Adding security & controller tests (`MockMvc`)
- **Out of Scope (Non-Goals):**
  - Google OAuth2 / social login (`SPRINT-000002+`)
  - Angular login/workspace UI screens (`SPRINT-000002+`)

## 5. Risks & Dependencies
| Risk / Dependency | Impact | Mitigation / Owner |
| :--- | :--- | :--- |
| Breaking existing Bruno/manual registration requests | Low | Regenerate `openapi.json` and document updated `409`/`403` behavior |
| Cross-module security imports breaking Modulith | Medium | Keep `SecurityConfig` / security beans in `auth`, expose only `core.security.AuthenticatedUser` |

---

## 6. Diagram Guidance (`/diagram-design`)
Use [`/diagram-design`](https://github.com/cathrynlavery/diagram-design) to create:
- **`sequence`**: JWT authentication + `@PreAuthorize` self/workspace ownership decision flow.

## 7. How to Ask for Review
1. Verify every security fix has a negative test (`401`/`403`/`409`) in `backend/src/test`.
2. Verify `ModuleArchitectureTests` passes and tag **Security/Auth Reviewer**.
