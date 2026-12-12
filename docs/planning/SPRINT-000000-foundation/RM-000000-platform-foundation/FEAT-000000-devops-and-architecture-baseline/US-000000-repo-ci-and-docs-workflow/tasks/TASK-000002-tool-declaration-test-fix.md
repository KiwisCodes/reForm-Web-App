# [TASK-000002] Unwrap `functionDeclarations` in `SessionContextServiceToolDeclarationTest`

> **Registry:** Claimed from [`docs/planning/INDEX.md`](../../../../../INDEX.md)
> **Status:** `Done`
> **Parent User Story:** [US-000000: Reproducible Local Dev, CI Skeleton & Docs Workflow](../user-story.md)
> **Owner:** Platform / Architecture Team

---

## 1. Links & Traceability
- **Parent User Story:** [US-000000](../user-story.md)
- **GitHub Issue / PR:** [Issue #8](https://github.com/KiwisCodes/reForm-Web-App/issues/8) | [PR #9](https://github.com/KiwisCodes/reForm-Web-App/pull/9) (`0a50f16`)

## 2. Task Breakdown Blocks
- **`B-1` Fix Test Assertion:** Updated `SessionContextServiceToolDeclarationTest.java` to unwrap Gemini's `{"functionDeclarations": [...]}` wrapper returned by `SessionContextService.buildToolDeclarations`.
- **`B-2` Clean Agent Docs:** Removed obsolete pre-existing failure note from `AGENTS.md`.

## 3. Verification & Definition of Done
- [x] Local `./mvnw test`: `28/28` passed (`0` failures)
- [x] PR #9 CI passed (`Backend` 1m4s, `Frontend` 28s) and merged to `main`
