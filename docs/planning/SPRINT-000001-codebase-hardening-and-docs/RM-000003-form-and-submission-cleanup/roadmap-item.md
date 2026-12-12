# [RM-000003] Form, Submission & Error Contract Cleanup

> **Registry:** Claimed from [`docs/planning/INDEX.md`](../../INDEX.md)
> **Status:** `Draft`
> **Parent Sprint:** [SPRINT-000001: Existing Codebase Exploration, Hardening & Documentation](../sprint.md)
> **Target Release:** `0.0.2`
> **Owner:** Backend / Domain Owner
> **Target Window:** Sprint 1 (`2026-12-12` -> `2026-12-26`)

---

## 1. Links & Traceability
- **Parent Sprint:** [SPRINT-000001](../sprint.md)
- **Child Features:**
  - *(To be broken down next: `FEAT-000007` Global RFC-7807 Error Handler (`core/exception`), `FEAT-000008` BuilderController Request Validation & Path Consistency, `FEAT-000009` Submission Field Validation & Controller Tests)*
- **Target Code Areas:**
  - `backend/src/main/java/com/reForm/backend/core/exception/`
  - `backend/src/main/java/com/reForm/backend/form/controller/BuilderController.java`
  - `backend/src/main/java/com/reForm/backend/form/service/FormBuilderServiceImpl.java`
  - `backend/src/main/java/com/reForm/backend/submission/service/SubmissionProcessorImpl.java`
  - [openapi.json](../../../architecture/openapi.json)

---

## 2. Problem Statement & Business Goal
- **Problem:** Code audit uncovered contract and validation inconsistencies across `core`, `form`, and `submission`:
  1. `core/exception/` defines `ResourceNotFoundException` and `ResourceNotAccessedException` but has **no `@RestControllerAdvice` (`GlobalExceptionHandler`)** to map domain/validation errors cleanly into structured HTTP responses (`ProblemDetail`).
  2. `BuilderController#createForm` requires a redundant `?title=` query param (`@PostMapping(params = "title")`) alongside `@RequestBody FormCreateDto`, lacks `@Valid` on `FormCreateDto` & `FormUpdateDto`, and `updateBlocks` ignores `@PathVariable formId` and `@RequestHeader("X-Workspace-Id")` when calling `service.updateBlocks(request)`.
  3. `SubmissionProcessorImpl` throws `ResourceNotAccessedException` (`403` semantic) instead of a `400 Bad Request` validation error when a required answer is blank, and lacks type-specific validation (e.g. email/URL/number bounds).
- **Goal / Outcome:** Standardize HTTP error responses (`ProblemDetail`), request validation (`@Valid`), and form/submission API contracts before frontend UI integration begins.
- **Target Personas:** `FORM_BUILDER`, `FORM_FILLER`, and Frontend Developers consuming `openapi.json`.

## 3. Success Metrics (KPIs)
- Centralized `@RestControllerAdvice` handles validation (`400`), auth/access (`403`), not-found (`404`), and conflict (`409`) errors uniformly without leaking stack traces.
- `BuilderController` enforces `@Valid` and path/header-to-body `formId`/`workspaceId` consistency.
- `docs/architecture/openapi.json` regenerated cleanly with accurate request/error schemas and verified via unit + `MockMvc` tests.

## 4. Scope
- **In Scope:**
  - Add `GlobalExceptionHandler` (`@RestControllerAdvice` returning RFC-7807 `ProblemDetail`) + domain validation/conflict exceptions in `core/exception/`
  - Clean up `BuilderController` & `FormBuilderServiceImpl` (`createForm`, `updateBlocks` validation & ID consistency)
  - Add proper `400` validation errors + block-type validation in `SubmissionProcessorImpl`
  - Add controller + service unit/integration tests and regenerate `openapi.json`
- **Out of Scope (Non-Goals):**
  - Adding new block types or AI/conversational execution (`SPRINT-000002+`)
  - Frontend Angular form builder/runner UI (`SPRINT-000002+`)

## 5. Risks & Dependencies
| Risk / Dependency | Impact | Mitigation / Owner |
| :--- | :--- | :--- |
| Changing `POST /api/v1/form` signature (`?title=` removal) updates OpenAPI contract | Medium | Regenerate `openapi.json` (`./mvnw verify -DskipTests`) and update Bruno notes in same PR |
| `SubmissionProcessorTest` expects `ResourceNotAccessedException` for empty fields | Low | Update `SubmissionProcessorTest` assertions cleanly alongside switching to `400` validation exception |

---

## 6. Diagram Guidance (`/diagram-design`)
Use [`/diagram-design`](https://github.com/cathrynlavery/diagram-design) to create:
- **`flowchart`**: Request validation & exception mapping flow (`Controller -> Service -> GlobalExceptionHandler -> ProblemDetail`).

## 7. How to Ask for Review
1. Regenerate `docs/architecture/openapi.json` (`cd backend && ./mvnw verify -DskipTests`) and include the diff in the PR.
2. Verify `ModuleArchitectureTests`, `BackendApplicationTests`, and updated `SubmissionProcessorTest` pass.
