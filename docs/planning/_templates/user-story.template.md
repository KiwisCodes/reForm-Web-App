# [US-000000] <User Story Title>

> **Registry:** Claim the next `US-XXXXXX` ID from [`docs/planning/INDEX.md`](../../../INDEX.md) (isolated counter starting at `000000`).
> **Status:** `Draft` | `Ready` | `In Progress` | `In Review` | `Done`
> **Parent Feature:** [FEAT-000000: <Feature Title>](../feature.md)
> **Assignee:** <Developer>

---

## 1. Links & Traceability
- **Parent Feature:** [FEAT-XXX](../feature.md)
- **Child Task Breakdowns:**
  - [TASK-001: <Task Title>](./TASK-001-<slug>.md)
- **Detail Analysis:** [Analysis](../../../../analysis/<slug>.md)
- **API / Interface Contract:** [OpenAPI](../../../../architecture/openapi.json) | [Interface Spec](../../../../architecture/<slug>.md)
- **Diagrams (`/diagram-design`):**
  - Interactive HTML: [User Flow](../../../../diagrams/us-xxx-flow.html)
  <!-- Optional if exported as image: ![User Flow](../../../../diagrams/us-xxx-flow.png) -->

---

## 2. User Story
**As a** `<user role / persona>`,
**I want** `<capability / action>`,
**so that** `<measurable value / outcome>`.

## 3. Acceptance Criteria (Given / When / Then)
1. **Happy Path**
   - **Given** ...
   - **When** ...
   - **Then** ...
2. **Validation / Authorization**
   - **Given** ...
   - **When** ...
   - **Then** ...
3. **Failure / Timeout / Fallback**
   - **Given** ...
   - **When** ...
   - **Then** ...

## 4. UI / UX & API Notes
- Routes / components affected (`frontend/src/app/features/...`)
- Endpoints or WebSocket messages affected

---

## 5. Diagram Guidance (`/diagram-design`)
Use [`/diagram-design`](https://github.com/cathrynlavery/diagram-design) to create:
- **`flowchart`**: Branching validation and error-handling paths.
- **`sequence`**: Request/WebSocket message flow between Browser, Spring Boot, Redis/DB, and Gemini.

## 6. How to Ask for Review
1. Verify every Acceptance Criterion is testable (unit/integration/E2E).
2. Break the story into Task Breakdown files in this folder (`TASK-001-...md`).
3. Open a PR or comment tagging **Product Owner** and **Peer Reviewer**:
   - *Are all happy-path, authorization, and failure cases covered in Given/When/Then?*
   - *Is the story small enough to ship independently?*
