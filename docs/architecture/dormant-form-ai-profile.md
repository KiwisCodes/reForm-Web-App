# Dormant AI Profile Baseline Inside `form` Module

> **Status:** `Dormant Baseline` (preserved intentionally while the `ai` runtime module is stripped down to be planned and rebuilt from documentation)
> **Owner:** Form Module / Architecture Team
> **Schema:** [`001-initial-schema.sql`](../../backend/src/main/resources/db/changelog/changes/001-initial-schema.sql) (`form_ai_agent_profiles`)

---

## 1. Purpose

While the `ai` runtime package (WebSocket proxy, voice adapters, agents, tool handlers) and Bucket4j rate limiting were removed from the backend to plan them properly before rebuilding, the **`form` module** intentionally retains the **form-side AI profile data model and port** so forms remain compatible with existing Liquibase schema (`form_ai_agent_profiles`) and future conversational AI features.

## 2. Preserved Classes & Contracts

| Layer | File | Role |
| :--- | :--- | :--- |
| **Entity** | `backend/src/main/java/com/reForm/backend/form/entity/FormAiAgentProfile.java` | Per-form AI configuration (`form_id`, `model_key`, `voice_name`, `temperature`, `byok_api_key_encrypted`, `system_prompt_template`). |
| **Repository** | `backend/src/main/java/com/reForm/backend/form/repository/FormAiAgentProfileRepository.java` | Spring Data JPA lookups by `formId`. |
| **Port (`@NamedInterface`)** | `backend/src/main/java/com/reForm/backend/form/port/IFormAiPort.java` | Cross-module contract (`findAgentProfile`, `findFirstConversationalBlock`, `configureFillerPersona`, `publishForm`, `appendBlocks`). Currently has no callers inside `backend/` until the new `ai` module is designed and built. |
| **Service** | `backend/src/main/java/com/reForm/backend/form/service/FormAiIntegrationService.java` | Implements `IFormAiPort` over `FormRepository` and `FormAiAgentProfileRepository`. |
| **DTOs (`@NamedInterface`)** | `FormAiProfileDto`, `FormActiveBlockDto`, `FormBlockAppendRequest`, `FormLayoutUpdateResultDto`, `FormConversationalGoalDto`, `FormRubricCriterionDto` | Immutable DTO contracts exported from `form.dto`. |
| **Dev Seeder** | `backend/src/main/java/com/reForm/backend/form/config/FormAiDataInitializer.java` | `CommandLineRunner` seeding sample filler (`11111111-1111-1111-1111-111111111111`) and builder (`22222222-2222-2222-2222-222222222222`) forms + AI profiles on startup. |

## 3. Rules Before Rebuilding `ai`

1. Write a Design Doc (`docs/architecture/TEMPLATE-DESIGN.md`) and External Interface spec (`docs/architecture/TEMPLATE-EXTERNAL-INTERFACE.md`) before implementing the new `ai` module.
2. Keep cross-module communication strictly through `IFormAiPort` and `form.dto` (verified by `ModuleArchitectureTests`).
3. Do not delete or rename `form_ai_agent_profiles` in `001-initial-schema.sql`; any future schema changes must use a new Liquibase `002-...sql` migration with `--rollback` statements.
