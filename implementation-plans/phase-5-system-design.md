# Phase 5 — System Design: Implementation Plan

**Template chapter:** 5.0 (5.1 Architecture, 5.2 Object-Oriented Design, 5.3 Database, 5.4 GUI) · **Output folder:** `tasks-done/phase-5-system-design/`
**Phase goal:** Translate the Phase 4 models into a design that can be implemented.
**Exit criteria:** class, table and state names consistent from T4.6 to T5.6; DDL runs on MySQL 8; screens cover the use cases.

**Order:** T5.1 → T5.2 → T5.5 → T5.6 → T5.4 → T5.3 → T5.7 · **Figures / tables:** 5-x · **Branch:** `docs/phase-5-system-design`

Owners are placeholders. Estimates are team hours for drafting and review.

---

## T5.1 — System Architecture Design

| Field | Value |
|---|---|
| **Goal** | Define the architectural style, components, stack and deployment. |
| **Template section** | 5.1 |
| **Inputs** | T3.7, T4.1; A-16, A-19 |
| **Output** | `tasks-done/phase-5-system-design/T5.1-system-architecture.md` |
| **Owner / support** | \<Member\> / \<Member\> |
| **Estimate** | 3 h |
| **Branch** | `docs/phase-5-system-design` |

### Steps
1. Choose and justify the style against alternatives.
2. Draw component and deployment diagrams.
3. Describe responsibilities and request flow.

### Acceptance checklist
- [x] Every item of template 5.1 is covered.
- [x] Authorisation is enforced in the backend.
- [x] No external integration is shown.
- [x] Stack matches A-19.

### Consistency checks
- Components map to P-1.0 … P-8.0.

### Risks / open points
- Assumptions A-01 … A-19 are still unconfirmed (G-2).

### Result
- Status: Drafted (31 December 2026), team review pending
- Commit: `docs(phase-5): draft system design tasks T5.1-T5.7`

---

## T5.2 — Design Class Diagram

| Field | Value |
|---|---|
| **Goal** | Turn the analysis classes into typed design classes. |
| **Template section** | 5.2.1 |
| **Inputs** | T4.6, T4.5; A-19 |
| **Output** | `tasks-done/phase-5-system-design/T5.2-design-class-diagram.md` |
| **Owner / support** | \<Member\> / \<Member\> |
| **Estimate** | 4 h |
| **Branch** | `docs/phase-5-system-design` |

### Steps
1. Draw domain entities with types and visibility.
2. Draw controllers, services, repositories and interfaces.
3. Add the analysis-to-design name table.

### Acceptance checklist
- [x] Entity names equal T4.6.
- [x] Types, visibility, methods, multiplicity and navigability shown.
- [x] Lifecycle state and verification result are separate enumerations.

### Consistency checks
- Names feed T5.3, T5.5.

### Risks / open points
- Assumptions A-01 … A-19 are still unconfirmed (G-2).

### Result
- Status: Drafted (31 December 2026), team review pending
- Commit: `docs(phase-5): draft system design tasks T5.1-T5.7`

---

## T5.3 — Design Sequence Diagrams

| Field | Value |
|---|---|
| **Goal** | Show how design objects realise the main operations. |
| **Template section** | 5.2.2 |
| **Inputs** | T4.5, T5.2 |
| **Output** | `tasks-done/phase-5-system-design/T5.3-design-sequence-diagrams.md` |
| **Owner / support** | \<Member\> / \<Member\> |
| **Estimate** | 4 h |
| **Branch** | `docs/phase-5-system-design` |

### Steps
1. Draw sign-in, issue, revoke, grant, withdraw, verify and expiry.
2. Show alternative and exception paths.
3. Map each SSD operation to a design method.

### Acceptance checklist
- [x] Every state change writes its audit event in the same transaction.
- [x] Denials are audited even though the request fails.
- [x] Method names exist in T5.2.

### Consistency checks
- Operation names match T4.5.

### Risks / open points
- Assumptions A-01 … A-19 are still unconfirmed (G-2).

### Result
- Status: Drafted (31 December 2026), team review pending
- Commit: `docs(phase-5): draft system design tasks T5.1-T5.7`

---

## T5.4 — Classes and Components Design

| Field | Value |
|---|---|
| **Goal** | Specify important classes, lifecycles, interfaces and decisions. |
| **Template section** | 5.2.3 |
| **Inputs** | T5.1 … T5.3, T4.3; A-09 … A-13 |
| **Output** | `tasks-done/phase-5-system-design/T5.4-classes-and-components-design.md` |
| **Owner / support** | \<Member\> / \<Member\> |
| **Estimate** | 4 h |
| **Branch** | `docs/phase-5-system-design` |

### Steps
1. Write class specifications.
2. Draw state diagrams.
3. List REST endpoints and required roles.
4. Record design decisions and patterns.

### Acceptance checklist
- [x] Credential states equal the T5.6 lifecycle enum.
- [x] Verification rules equal FR-31 and Table 4-7.
- [x] Every endpoint names its role and ownership check.

### Consistency checks
- State names match T4.2.

### Risks / open points
- Assumptions A-01 … A-19 are still unconfirmed (G-2).

### Result
- Status: Drafted (31 December 2026), team review pending
- Commit: `docs(phase-5): draft system design tasks T5.1-T5.7`

---

## T5.5 — ERD & Object-to-ER Mapping

| Field | Value |
|---|---|
| **Goal** | Give the logical data model and explain the mapping from classes. |
| **Template section** | 5.3.1, 5.3.2 |
| **Inputs** | T3.6, T5.2 |
| **Output** | `tasks-done/phase-5-system-design/T5.5-erd-and-object-mapping.md` |
| **Owner / support** | \<Member\> / \<Member\> |
| **Estimate** | 3 h |
| **Branch** | `docs/phase-5-system-design` |

### Steps
1. Draw the ERD with keys and cardinalities.
2. Write the class-to-table mapping.
3. Explain associations, collections and composition.

### Acceptance checklist
- [x] Every persistent class maps to one table.
- [x] Every data store D1 … D8 maps to at least one table.
- [x] Cardinalities equal T3.6.

### Consistency checks
- Table names equal T5.6.

### Risks / open points
- Assumptions A-01 … A-19 are still unconfirmed (G-2).

### Result
- Status: Drafted (31 December 2026), team review pending
- Commit: `docs(phase-5): draft system design tasks T5.1-T5.7`

---

## T5.6 — Physical Database Schema

| Field | Value |
|---|---|
| **Goal** | Provide MySQL 8 DDL with constraints, indexes and privileges. |
| **Template section** | 5.3.3 |
| **Inputs** | T5.5; A-05, A-11, A-13 |
| **Output** | `tasks-done/phase-5-system-design/T5.6-physical-database-schema.md` |
| **Owner / support** | \<Member\> / \<Member\> |
| **Estimate** | 4 h |
| **Branch** | `docs/phase-5-system-design` |

### Steps
1. Write DDL with keys and checks.
2. Add indexes and the application account privileges.
3. Run the script on MySQL 8 and test key constraints.

### Acceptance checklist
- [x] Script runs without errors on MySQL 8.
- [x] No cascading delete of credentials, grants, verifications or audit events.
- [x] Application account cannot update or delete audit rows.

### Consistency checks
- Enumerations equal T4.2.

### Risks / open points
- Assumptions A-01 … A-19 are still unconfirmed (G-2).

### Result
- Status: Drafted (31 December 2026), team review pending
- Commit: `docs(phase-5): draft system design tasks T5.1-T5.7`

---

## T5.7 — GUI Design

| Field | Value |
|---|---|
| **Goal** | Provide wireframes, navigation and usability notes. |
| **Template section** | 5.4 |
| **Inputs** | T3.4, T3.7; A-14, A-15 |
| **Output** | `tasks-done/phase-5-system-design/T5.7-gui-design.md` |
| **Owner / support** | \<Member\> / \<Member\> |
| **Estimate** | 6 h |
| **Branch** | `docs/phase-5-system-design` |

### Steps
1. Draw wireframes for all roles.
2. Describe purpose, elements, actions and states per screen.
3. Add user flow, accessibility and responsive notes.

### Acceptance checklist
- [x] Every UC with a human actor has a screen; UC-13 is shown by its effects.
- [x] Statuses use colour and text.
- [x] Only synthetic data appears.
- [x] No walkthrough or user test is claimed unless it happened.

### Consistency checks
- Screen actions match T4.5 and T5.4 endpoints.

### Risks / open points
- Assumptions A-01 … A-19 are still unconfirmed (G-2).

### Result
- Status: Drafted (31 December 2026), team review pending
- Commit: `docs(phase-5): draft system design tasks T5.1-T5.7`
