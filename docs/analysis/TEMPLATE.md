# [ANALYSIS] <Topic / Feature Detail Analysis>

> **Status:** `Draft` | `In Review` | `Approved` | `Superseded`
> **Target Release:** `0.0.x` | `0.1.0-alpha` | `0.2.0-beta` | `1.0.0-rc` | `1.0.0`
> **Author:** <Name>
> **Linked Planning Items:**
> - Sprint: [SPRINT-000000](../planning/SPRINT-000000-<slug>/sprint.md)
> - Roadmap Item: [RM-000000](../planning/SPRINT-000000-<slug>/RM-000000-<slug>/roadmap-item.md)
> - Feature: [FEAT-000000](../planning/SPRINT-000000-<slug>/RM-000000-<slug>/FEAT-000000-<slug>/feature.md)
> - User Stories: [US-000000](../planning/SPRINT-000000-<slug>/RM-000000-<slug>/FEAT-000000-<slug>/US-000000-<slug>/user-story.md)

---

## 1. Related Docs & Diagrams
- **Architecture / Design:** [Design Doc](../architecture/<slug>.md)
- **External Interfaces:** [Interface Spec](../architecture/<interface-slug>.md) | [OpenAPI](../architecture/openapi.json)
- **Data Models:** [Logical](../data-models/<ldm-slug>.md) | [Physical](../data-models/<pdm-slug>.md)
- **Diagrams (`/diagram-design`):**
  - State Machine / Lifecycle: [Lifecycle Diagram](../diagrams/<slug>-state.html)
  - Flow / Sequence: [Flow Diagram](../diagrams/<slug>-sequence.html)
  <!-- Optional if exported as image: ![Flow Diagram](../diagrams/<slug>-sequence.png) -->

---

## 2. Purpose & Scope
What behavior, business rules, or problem space is being analyzed in detail? What is explicitly out of scope?

## 3. Actors, Roles & Preconditions
- **Actors:** `FORM_BUILDER`, `FORM_FILLER`, `ADMIN`, `ANONYMOUS`, external providers (`Gemini`, `Deepgram`, `Cartesia`)
- **Preconditions & Auth Rules:** JWT / `@PreAuthorize` / workspace isolation rules

## 4. Detailed Functional Flows
### 4.1 Happy Path
Step-by-step numbered flow from trigger to persistence/response.

### 4.2 Edge Cases, Validation & Error Matrix
| Scenario / Edge Case | Trigger / Condition | Expected System Behavior | Error Code / Event |
| :--- | :--- | :--- | :--- |
| ... | ... | ... | ... |

## 5. State Transitions & Business Invariants
- Allowed states and transitions (e.g., `DRAFT -> PUBLISHED`, `SessionPhase` transitions)
- Rules that must **never** be violated (invariants)

## 6. Non-Functional Requirements (NFRs)
- **Latency / Throughput:** e.g., WebSocket audio frame latency, rate-limit tier
- **Security & Privacy:** PII handling, BYOK encryption, input validation
- **Resilience / Fallback:** Reconnection, `mock` profile behavior, timeouts

## 7. Open Questions
- [ ] Question 1 (Owner: `<Name>`)
- [ ] Question 2 (Owner: `<Name>`)

---

## 8. Which `/diagram-design` Diagrams to Draw
Use [`/diagram-design`](https://github.com/cathrynlavery/diagram-design) and save `.html` files to `docs/diagrams/`:
- **Lifecycle / status progression** -> **`state`** (Lifecycle phase map)
- **Actor-to-system or multi-service interactions** -> **`sequence`**
- **Branching rules & validation logic** -> **`flowchart`**
- **Multi-team / role handoffs** -> **`swimlane`**

## 9. How to Ask for Review
1. Resolve or explicitly tag owners for every item in **Open Questions**.
2. Link this doc back from the parent Feature / User Story in `docs/planning/`.
3. Open a PR with title `docs(analysis): <topic>` and tag **Tech Lead**, **Domain Owner**, and **QA/Frontend Lead**:
   - *Are all edge cases and failure/timeout states covered?*
   - *Do the state transitions and invariants match our domain rules?*
   - *Are NFRs (rate limits, latency, security) realistic and testable?*
