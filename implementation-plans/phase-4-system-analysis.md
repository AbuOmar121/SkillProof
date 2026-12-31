# Phase 4 — System Analysis: Implementation Plan

**Template chapter:** 4.0 (4.1 Structured Analysis, 4.2 Object-Oriented Analysis) · **Output folder:** `tasks-done/phase-4-system-analysis/`
**Phase goal:** Model what SkillProof does (processes, data, behaviour, concepts) consistently with the SRS and without design or technology detail.
**Exit criteria:** DFDs balanced; every flow and store defined in the data dictionary; status rules identical to FR-31; every UC covered by at least one DFD process; class names identical to T3.6.

## Order of work

```
T4.1 ──► T4.2 ──► T4.3          (structured analysis, strictly in order)
T4.4, T4.5                      (from T3.4, can run in parallel)
T4.6                            (from T3.6, checked last against T4.4 and T4.5)
```

| Window | Tasks |
|---|---|
| 31 Dec 2026 | Decide D-1 to D-3, then T4.1, T4.2, T4.3 |
| 1 Jan 2027 | T4.4, T4.5, T4.6, phase consistency check, render diagrams |

Phase 4 is behind the HANDOFF §6 schedule (Phases 1–5 in Word by 23 December). Phases 5 and 7 still follow before 4 January 2027.

## Decisions needed before drafting

| # | Problem found in Phase 3 | Proposed handling | Affects | Gap |
|---|---|---|---|---|
| D-1 | Project rules allow only `VALID`, `EXPIRED`, `REVOKED`, `UNVERIFIED`, but UC-04, UC-13, FR-16, FR-35 and FR-36 store a credential as `ACTIVE`. | Treat `ACTIVE`/`EXPIRED`/`REVOKED` as the **stored lifecycle state** and the four statuses as the **verification result**. State the distinction once in T4.2. | T4.2–T4.6, T5.4, T5.6 | G-11 |
| D-2 | For an identifier outside an active grant, FR-30 requires HTTP 403, while FR-33 requires `UNVERIFIED` for unknown identifiers and forbids revealing whether a credential exists. Different answers would reveal it. | Under an active grant, return `UNVERIFIED` for every identifier not in the grant, whether or not it exists, and log `ACCESS_DENIED`. Keep 403 for a failed grant (other verifier, withdrawn, expired). Amend FR-30, A-12 and UC-09. | T4.3, T4.4, T4.5 | G-12 |
| D-3 | The context diagram omits flows that the use cases need: verifier notification (FR-48), share code to the learner (UC-07), verifier directory to the learner (UC-07), learner list to Issuer Staff (UC-04). | Add the four flows to T3.1, re-render Figure 3-1 and update the Word file, so that Level 0 and Level 1 balance. | T3.1, T4.1, T4.2 | G-13 |

**Approved 31 December 2026.** D-3 also adds a fifth flow, received shares (FR-29). Supervisor confirmation of the amended A-12 is pending.

## Identifier scheme

| Prefix | Range | Defined in |
|---|---|---|
| P | P-1.0 … P-8.0 | T4.1 |
| D (data store) | D1 … D8, as named in T3.6 (Notification is a sub-store of D1) | T3.6 |
| Figures / tables | Figure 4-x, Table 4-x | T4.1 onwards |

**Proposed Level 1 processes**

| ID | Process | Use cases | Main data stores |
|---|---|---|---|
| P-1.0 | Manage Access, Accounts and Issuers | UC-01, UC-02, UC-11, UC-12 | D1, D2, D8 |
| P-2.0 | Manage Competencies | UC-03 | D3, D8 |
| P-3.0 | Issue and Revoke Credentials | UC-04, UC-05 | D1–D5, D8 |
| P-4.0 | Present Portfolio | UC-06 | D3, D4, D5 |
| P-5.0 | Manage Consent | UC-07, UC-08 | D1, D4, D6, D8 |
| P-6.0 | Verify Credential | UC-09 | D1–D4, D6, D7, D8 |
| P-7.0 | Process Expiry | UC-13 | D1, D4, D6, D8 |
| P-8.0 | Report History and Dashboards | UC-10, UC-14 | D1–D4, D6–D8 |

Owners are placeholders until the team assigns them. Estimates are team hours for drafting and review.

---

## T4.1 — DFD Level 0 & Level 1

| Field | Value |
|---|---|
| **Goal** | Show SkillProof as one process and then decomposed into its major processes, stores and flows. |
| **Template section** | 4.1.1, 4.1.2 |
| **Inputs** | T3.1, T3.4, T3.5, T3.6; A-01, A-10, A-13, A-14 |
| **Output** | `tasks-done/phase-4-system-analysis/T4.1-data-flow-diagrams.md` |
| **Owner / support** | \<Member\> / \<Member\> |
| **Estimate** | 4 h |
| **Branch** | `docs/T4.1-data-flow-diagrams` |

### Steps
1. Apply D-3 to T3.1.
2. Draw Level 0 with the same five external entities and flows as the context diagram. "Level 0" means the context-level DFD, as the template defines it.
3. Draw Level 1 with P-1.0 … P-8.0, D1 … D8 and named flows; split into several figures if unreadable.
4. Add a process table (ID, inputs, outputs, stores) and a balancing table (Level 0 flow → Level 1 process).
5. Add a Level 2 diagram for P-6.0 only if T4.3 cannot explain it.

### Acceptance checklist
- [ ] Entities are Issuer Staff, Learner, Verifier, Platform Administrator, System Clock.
- [ ] Every Level 0 flow appears at Level 1 and no new external flow is introduced.
- [ ] Every process has at least one input and one output.
- [ ] No flow runs entity-to-entity, entity-to-store or store-to-store.
- [ ] Every state-changing process writes to D8.
- [ ] Metadata block and "Notes for the team" present; assumption IDs cited.

### Consistency checks
- Flow names match T3.1; store numbers match T3.6; UC mapping matches the table above.

### Risks / open points
- Mermaid has no native DFD notation; the diagrams may need redrawing in draw.io.

### Result
- Status: Drafted (31 December 2026), team review pending
- Commit: `docs(phase-4): draft system analysis tasks T4.1-T4.6`

---

## T4.2 — Data Dictionary

| Field | Value |
|---|---|
| **Goal** | Define every flow, store, structure and element used in the DFDs. |
| **Template section** | 4.1.3 |
| **Inputs** | T4.1, T3.5, T3.6; A-04, A-05, A-06, A-11, A-13 |
| **Output** | `tasks-done/phase-4-system-analysis/T4.2-data-dictionary.md` |
| **Owner / support** | \<Member\> / \<Member\> |
| **Estimate** | 3 h |
| **Branch** | `docs/T4.2-data-dictionary` |

### Steps
1. List every flow and store name from T4.1.
2. Define each composite with `=`, `+`, `{ }`, `( )`, `[ | ]` notation.
3. Define elements with allowed values: role, lifecycle state, verification result, revocation reason, grant status, organisation status, event type.
4. Present in the template's four-column table (Name, Type, Description, Data Elements / Structure).

### Acceptance checklist
- [ ] Every T4.1 flow and store has exactly one entry, and no entry is unused.
- [ ] Attributes match T3.6 entities.
- [ ] Lifecycle state and verification result are separate elements (D-1).
- [ ] Permitted verification fields equal FR-32.
- [ ] Audit event types equal A-13.
- [ ] No database types or keys (those belong to T5.6).

### Consistency checks
- Names identical to T4.1; value lists identical to FR-31, FR-36 and A-13.

### Risks / open points
- Renaming a flow in T4.1 after drafting requires the same change here.

### Result
- Status: Drafted (31 December 2026), team review pending
- Commit: `docs(phase-4): draft system analysis tasks T4.1-T4.6`

---

## T4.3 — Process Specifications

| Field | Value |
|---|---|
| **Goal** | State the logic of the DFD processes that the diagrams cannot show. |
| **Template section** | 4.1.4 |
| **Inputs** | T4.1, T4.2, T3.4, T3.5; A-07 … A-13 |
| **Output** | `tasks-done/phase-4-system-analysis/T4.3-process-specifications.md` |
| **Owner / support** | \<Member\> / \<Member\> |
| **Estimate** | 3 h |
| **Branch** | `docs/T4.3-process-specifications` |

### Steps
1. Write structured English for issue, revoke, grant/withdraw consent, expiry and audit hash chaining.
2. Write a decision table for the access check (FR-30) and one for the verification result (FR-31).
3. Add a decision tree for verification if space allows.
4. Give a one-line description for simple processes.

### Acceptance checklist
- [ ] Every P-x.0 has a specification.
- [ ] Verification rules follow the FR-31 order: `UNVERIFIED`, `REVOKED`, `EXPIRED`, `VALID`.
- [ ] The access check precedes status determination and follows D-2.
- [ ] Every rule combination has exactly one outcome.
- [ ] Each state change and its audit event succeed or fail together (NFR-D2).

### Consistency checks
- T3.8 §3.9 already cites a decision table in 4.1.4; T5.4 state diagram must match these rules.

### Risks / open points
- D-2 changes an acceptance criterion in FR-30; supervisor confirmation needed.

### Result
- Status: Drafted (31 December 2026), team review pending
- Commit: `docs(phase-4): draft system analysis tasks T4.1-T4.6`

---

## T4.4 — Activity Diagrams

| Field | Value |
|---|---|
| **Goal** | Show the flow of the important workflows, with decisions and parallel actions. |
| **Template section** | 4.2.1 |
| **Inputs** | T3.4 (main, alternative, exception flows); A-07, A-09, A-10, A-11 |
| **Output** | `tasks-done/phase-4-system-analysis/T4.4-activity-diagrams.md` |
| **Owner / support** | \<Member\> / \<Member\> |
| **Estimate** | 3 h |
| **Branch** | `docs/T4.4-activity-diagrams` |

### Steps
1. Draw five diagrams: Issue Credential (UC-04), Revoke Credential (UC-05), Share and Withdraw Consent (UC-07, UC-08), Verify Credential (UC-09), Daily Expiry (UC-13).
2. Show actor and system lanes.
3. Show parallel actions (notification, audit event) with fork and join.

### Acceptance checklist
- [ ] Each diagram has one start and reaches an end on every path.
- [ ] Every decision has labelled guards.
- [ ] Exception flows of the use case appear.
- [ ] Every figure has a caption and a short explanation.

### Consistency checks
- Steps match T3.4; verification branches match T4.3.

### Risks / open points
- Mermaid flowcharts only approximate UML swimlanes and fork bars.

### Result
- Status: Drafted (31 December 2026), team review pending
- Commit: `docs(phase-4): draft system analysis tasks T4.1-T4.6`

---

## T4.5 — System Sequence Diagrams

| Field | Value |
|---|---|
| **Goal** | Show actor events and system responses with the system as a black box. |
| **Template section** | 4.2.2 |
| **Inputs** | T3.4, T3.5 |
| **Output** | `tasks-done/phase-4-system-analysis/T4.5-system-sequence-diagrams.md` |
| **Owner / support** | \<Member\> / \<Member\> |
| **Estimate** | 2 h |
| **Branch** | `docs/T4.5-system-sequence-diagrams` |

### Steps
1. Draw SSDs for Sign In (UC-01), Issue (UC-04), Revoke (UC-05), Share (UC-07), Withdraw (UC-08), Verify (UC-09).
2. Name system operations (for example `issueCredential`, `grantConsent`, `verifyCredential`).
3. Use `alt` and `loop` frames for exceptions and repeated evidence entry.
4. List each operation with its parameters and response.

### Acceptance checklist
- [ ] Only two lifelines per diagram: actor and `:SkillProof System`.
- [ ] No internal objects, database or framework calls.
- [ ] Message order matches the main success flow.
- [ ] Operation names are listed for reuse in T5.3.

### Consistency checks
- Parameters match T4.2 flows; operations are reused in T5.3.

### Risks / open points
- None beyond D-2.

### Result
- Status: Drafted (31 December 2026), team review pending
- Commit: `docs(phase-4): draft system analysis tasks T4.1-T4.6`

---

## T4.6 — Analysis & Problem Domain Class Diagrams

| Field | Value |
|---|---|
| **Goal** | Model the domain concepts and the analysis classes that realise the use cases. |
| **Template section** | 4.2.3, 4.2.4 |
| **Inputs** | T3.6, T3.4, T4.4, T4.5; A-02 … A-07, A-11 |
| **Output** | `tasks-done/phase-4-system-analysis/T4.6-analysis-and-domain-class-diagrams.md` |
| **Owner / support** | \<Member\> / \<Member\> |
| **Estimate** | 3 h |
| **Branch** | `docs/T4.6-class-diagrams` |

### Steps
1. Problem domain diagram: T3.6 concepts, attributes, associations and multiplicities, without operations.
2. Analysis diagram: boundary, control and entity classes with responsibilities.
3. Keep the template order: 4.2.3 analysis, then 4.2.4 problem domain.
4. Add a class-responsibility table.

### Acceptance checklist
- [ ] Class names equal T3.6 names without spaces (`ShareGrant`, `IssuerOrganisation`).
- [ ] Multiplicities equal the T3.6 relationship table.
- [ ] No data types, framework classes or programming-language methods.
- [ ] Every use case is served by at least one control class.

### Consistency checks
- Names feed T5.2 and the mapping table in T5.5.

### Risks / open points
- `Notification` depends on A-14.

### Result
- Status: Drafted (31 December 2026), team review pending
- Commit: `docs(phase-4): draft system analysis tasks T4.1-T4.6`

---

## Phase close-out
1. Run the CLAUDE.md §6 cross-file checklist.
2. Update HANDOFF.md §3 and §8.
3. Render the Mermaid diagrams and transfer chapter 4 into `finalSkillProof.merged.docx`.
4. Commit per CLAUDE.md §4 and tag `v0.4-phase4`.
