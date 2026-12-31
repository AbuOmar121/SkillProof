# HANDOFF — SkillProof Documentation & Prototype Plan

> **Read this first.** This file is the single entry point for anyone (human or AI agent)
> picking up the SkillProof project. It explains what the project is, how the work is
> split into phases, which tasks exist, where their outputs live, what has been
> decided, and what is still open.
>
> - **Project brief (source of truth for the idea):** [SkillProof_Agent_Ready_Project_Brief.md](SkillProof_Agent_Ready_Project_Brief.md)
> - **Document template (source of truth for structure):** [Systems_Analysis_and_Design_Documentation_Template.md](Systems_Analysis_and_Design_Documentation_Template.md)
> - **Working rules (commits, task workflow):** [CLAUDE.md](CLAUDE.md)
> - **Final deliverable:** `finalSkillProof.merged.docx` — built on the team's Word template. Chapters 1–3 were transferred on 26 December 2026 and Chapters 4–7 on 31 December 2026; the untouched template is kept as `finalSkillProof.template-backup.docx`. `SkillProof.docx` is the earlier draft.

---

## 1. Project Snapshot

| Item | Value |
|---|---|
| Project | SkillProof — web-based micro-credential & skill-evidence exchange platform |
| Course | Systems Analysis and Design — Fall Semester 2026/2027 |
| Roles | Issuer, Learner, Verifier (+ Platform Administrator — *assumption A-01*) |
| Stack | React.js (HTML/CSS) · Java Spring Boot · MySQL |
| Standards inspiration | W3C Verifiable Credentials Data Model 2.0 (inspiration only, no compliance claim) |
| Data | Synthetic or explicitly authorised only |
| Budget | 28,500 JOD estimated / 30,000 JOD ceiling |
| Final deadline | Monday 4 January 2027 |
| Handoff date | Wednesday 16 December 2026 (19 calendar days before the deadline) |

### Core lifecycle

```
Define competency → confirm evidence → issue credential → learner portfolio
→ learner consent → share with verifier → verify status → expire / revoke
```

Verification statuses: `VALID`, `EXPIRED`, `REVOKED`, `UNVERIFIED`.

---

## 2. Repository Layout

```
.
├── HANDOFF.md                     ← this file (plan, phases, status, decisions)
├── CLAUDE.md                      ← workflow rules (commits, task flow, plan template)
├── README.md                      ← short orientation
├── SkillProof_Agent_Ready_Project_Brief.md          ← idea / requirements source
├── Systems_Analysis_and_Design_Documentation_Template.md ← structure source
├── SkillProof.docx                ← final Word document (filled manually by the team)
├── implementation-plans/          ← HOW each phase/task is done (written BEFORE the work)
│   ├── TEMPLATE.md
│   ├── phase-1-project-initiation.md
│   ├── phase-2-project-management.md
│   ├── phase-3-srs.md
│   ├── phase-4-system-analysis.md
│   ├── phase-5-system-design.md
│   ├── phase-6-implementation.md
│   ├── phase-6-manual.md
│   └── phase-7-front-matter-and-finalization.md
└── tasks-done/                    ← WHAT was produced (one .md per task = docx-ready content)
    ├── phase-1-project-initiation/
    ├── phase-2-project-management/
    ├── phase-3-srs/
    ├── phase-4-system-analysis/
    ├── phase-5-system-design/
    ├── phase-6-implementation-and-manual/
    └── phase-7-front-matter-and-finalization/
```

Reference PDFs are kept in the folder but are ignored by git (see `.gitignore`).

---

## 3. Phases Overview

The documentation template is mapped into **7 phases**. Phases 1–5 are the assessed core.
Phase 6 is the bonus prototype + user manual. Phase 7 is written last because the
executive summary, glossary, references and lists of figures/tables depend on everything else.

| Phase | Name | Template sections | Tasks | Output folder | Status |
|---|---|---|---|---|---|
| 1 | Project Initiation | 1.0 (1.1 – 1.7) | 7 | `tasks-done/phase-1-project-initiation/` | ✅ Drafted, in Word |
| 2 | Project Management Plan | 2.0 (2.1 – 2.10) | 8 | `tasks-done/phase-2-project-management/` | ✅ Drafted, in Word |
| 3 | Software Requirements Specification | 3.0 (3.1 – 3.9) | 8 | `tasks-done/phase-3-srs/` | ✅ Drafted, in Word |
| 4 | System Analysis | 4.0 (4.1 – 4.2) | 6 | `tasks-done/phase-4-system-analysis/` | ✅ Drafted, in Word |
| 5 | System Design | 5.0 (5.1 – 5.4) | 7 | `tasks-done/phase-5-system-design/` | ✅ Drafted, in Word |
| 6 | Implementation & User Manual (bonus) | 6.0, 7.0 | 5 | `tasks-done/phase-6-implementation-and-manual/` | ✅ Drafted, in Word |
| 7 | Front Matter & Finalization | Cover, History, AI, Exec Summary, Glossary, TOC, 8.0, Checklist | 5 | `tasks-done/phase-7-front-matter-and-finalization/` | ✅ Drafted, in Word; team items open (T7.5) |

**Current scope:** all seven phases are drafted and in `finalSkillProof.merged.docx`. The open items before submission are listed in [T7.5](tasks-done/phase-7-front-matter-and-finalization/T7.5-final-checklist.md) and §8.

**"Drafted"** = content written in Markdown and committed. It still needs the team's
review, real names/IDs, rendered diagrams, and transfer into `SkillProof.docx`.

### Phase dependency chain

```mermaid
flowchart LR
  P1[Phase 1<br/>Initiation] --> P2[Phase 2<br/>PM Plan]
  P1 --> P3[Phase 3<br/>SRS]
  P3 --> P4[Phase 4<br/>Analysis]
  P4 --> P5[Phase 5<br/>Design]
  P5 --> P6[Phase 6<br/>Implementation<br/>bonus]
  P2 --> P7[Phase 7<br/>Front matter]
  P5 --> P7
  P6 --> P7
```

---

## 4. Task Index

Each task produces exactly one file in `tasks-done/<phase>/`. Task IDs are stable — use
them in commit messages (`docs(T3.5): ...`).

### Phase 1 — Project Initiation
| ID | Task | Template § | File |
|---|---|---|---|
| T1.1 | Project Overview | 1.1 | [T1.1-project-overview.md](tasks-done/phase-1-project-initiation/T1.1-project-overview.md) |
| T1.2 | Vision Document | 1.2 | [T1.2-vision-document.md](tasks-done/phase-1-project-initiation/T1.2-vision-document.md) |
| T1.3 | Problem Definition (issues, objectives, requirements, constraints) | 1.3 | [T1.3-problem-definition.md](tasks-done/phase-1-project-initiation/T1.3-problem-definition.md) |
| T1.4 | Feasibility Study (technical, operational, economic, schedule, legal) | 1.4 | [T1.4-feasibility-study.md](tasks-done/phase-1-project-initiation/T1.4-feasibility-study.md) |
| T1.5 | Recommended Solution & Deliverables | 1.5 | [T1.5-recommended-solution-and-deliverables.md](tasks-done/phase-1-project-initiation/T1.5-recommended-solution-and-deliverables.md) |
| T1.6 | Project Scope | 1.6 | [T1.6-project-scope.md](tasks-done/phase-1-project-initiation/T1.6-project-scope.md) |
| T1.7 | Local & Global Impact | 1.7 | [T1.7-local-and-global-impact.md](tasks-done/phase-1-project-initiation/T1.7-local-and-global-impact.md) |

### Phase 2 — Project Management Plan
| ID | Task | Template § | File |
|---|---|---|---|
| T2.1 | Project Organization, Roles & Responsibilities | 2.1, 2.2 | [T2.1-organization-and-roles.md](tasks-done/phase-2-project-management/T2.1-organization-and-roles.md) |
| T2.2 | Software Process Model | 2.3 | [T2.2-software-process-model.md](tasks-done/phase-2-project-management/T2.2-software-process-model.md) |
| T2.3 | Project Environment | 2.4 | [T2.3-project-environment.md](tasks-done/phase-2-project-management/T2.3-project-environment.md) |
| T2.4 | Work Breakdown Structure | 2.5 | [T2.4-work-breakdown-structure.md](tasks-done/phase-2-project-management/T2.4-work-breakdown-structure.md) |
| T2.5 | Schedule (Gantt, PERT) & Task Assignment | 2.6, 2.7 | [T2.5-schedule-and-assignments.md](tasks-done/phase-2-project-management/T2.5-schedule-and-assignments.md) |
| T2.6 | Monitoring & Controlling (EVM) | 2.8 | [T2.6-monitoring-and-controlling.md](tasks-done/phase-2-project-management/T2.6-monitoring-and-controlling.md) |
| T2.7 | Risk Analysis (Fishbone) | 2.9 | [T2.7-risk-analysis.md](tasks-done/phase-2-project-management/T2.7-risk-analysis.md) |
| T2.8 | Communication Plan | 2.10 | [T2.8-communication-plan.md](tasks-done/phase-2-project-management/T2.8-communication-plan.md) |

### Phase 3 — SRS
| ID | Task | Template § | File |
|---|---|---|---|
| T3.1 | System Overview & Context Diagram | 3.1 | [T3.1-system-overview-and-context-diagram.md](tasks-done/phase-3-srs/T3.1-system-overview-and-context-diagram.md) |
| T3.2 | Stakeholders & Requirement Sources | 3.2 | [T3.2-stakeholders-and-requirement-sources.md](tasks-done/phase-3-srs/T3.2-stakeholders-and-requirement-sources.md) |
| T3.3 | User Requirements (user stories) | 3.3 | [T3.3-user-requirements.md](tasks-done/phase-3-srs/T3.3-user-requirements.md) |
| T3.4 | Use Case Model (diagrams + descriptions) | 3.4 | [T3.4-use-case-model.md](tasks-done/phase-3-srs/T3.4-use-case-model.md) |
| T3.5 | Functional Requirements | 3.5 | [T3.5-functional-requirements.md](tasks-done/phase-3-srs/T3.5-functional-requirements.md) |
| T3.6 | Data Requirements | 3.6 | [T3.6-data-requirements.md](tasks-done/phase-3-srs/T3.6-data-requirements.md) |
| T3.7 | Non-Functional Requirements | 3.7 | [T3.7-non-functional-requirements.md](tasks-done/phase-3-srs/T3.7-non-functional-requirements.md) |
| T3.8 | Traceability Matrix & Validation Summary | 3.8, 3.9 | [T3.8-rtm-and-validation.md](tasks-done/phase-3-srs/T3.8-rtm-and-validation.md) |

### Phase 4 — System Analysis
| ID | Task | Template § | File |
|---|---|---|---|
| T4.1 | DFD Level 0 & Level 1 | 4.1.1, 4.1.2 | [T4.1-data-flow-diagrams.md](tasks-done/phase-4-system-analysis/T4.1-data-flow-diagrams.md) |
| T4.2 | Data Dictionary | 4.1.3 | [T4.2-data-dictionary.md](tasks-done/phase-4-system-analysis/T4.2-data-dictionary.md) |
| T4.3 | Process Specifications | 4.1.4 | [T4.3-process-specifications.md](tasks-done/phase-4-system-analysis/T4.3-process-specifications.md) |
| T4.4 | Activity Diagrams | 4.2.1 | [T4.4-activity-diagrams.md](tasks-done/phase-4-system-analysis/T4.4-activity-diagrams.md) |
| T4.5 | System Sequence Diagrams | 4.2.2 | [T4.5-system-sequence-diagrams.md](tasks-done/phase-4-system-analysis/T4.5-system-sequence-diagrams.md) |
| T4.6 | Analysis & Problem Domain Class Diagrams | 4.2.3, 4.2.4 | [T4.6-analysis-and-domain-class-diagrams.md](tasks-done/phase-4-system-analysis/T4.6-analysis-and-domain-class-diagrams.md) |

### Phase 5 — System Design
| ID | Task | Template § | File |
|---|---|---|---|
| T5.1 | System Architecture Design | 5.1 | [T5.1-system-architecture.md](tasks-done/phase-5-system-design/T5.1-system-architecture.md) |
| T5.2 | Design Class Diagram | 5.2.1 | [T5.2-design-class-diagram.md](tasks-done/phase-5-system-design/T5.2-design-class-diagram.md) |
| T5.3 | Design Sequence Diagrams | 5.2.2 | [T5.3-design-sequence-diagrams.md](tasks-done/phase-5-system-design/T5.3-design-sequence-diagrams.md) |
| T5.4 | Classes & Components Design (+ state diagrams) | 5.2.3 | [T5.4-classes-and-components-design.md](tasks-done/phase-5-system-design/T5.4-classes-and-components-design.md) |
| T5.5 | ERD & Object-to-ER Mapping | 5.3.1, 5.3.2 | [T5.5-erd-and-object-mapping.md](tasks-done/phase-5-system-design/T5.5-erd-and-object-mapping.md) |
| T5.6 | Physical Database Schema (SQL DDL) | 5.3.3 | [T5.6-physical-database-schema.md](tasks-done/phase-5-system-design/T5.6-physical-database-schema.md) |
| T5.7 | GUI Design (mockups & flows) | 5.4 | [T5.7-gui-design.md](tasks-done/phase-5-system-design/T5.7-gui-design.md) |

### Phase 6 — Implementation & User Manual (bonus)
| ID | Task | Template § | File |
|---|---|---|---|
| T6.1 | Development Environment & Architecture Implementation | 6.1, 6.2 | [T6.1-development-environment-and-architecture.md](tasks-done/phase-6-implementation-and-manual/T6.1-development-environment-and-architecture.md) |
| T6.2 | Frontend Implementation | 6.3 | [T6.2-frontend-implementation.md](tasks-done/phase-6-implementation-and-manual/T6.2-frontend-implementation.md) |
| T6.3 | Backend Implementation & API | 6.4 | [T6.3-backend-implementation.md](tasks-done/phase-6-implementation-and-manual/T6.3-backend-implementation.md) |
| T6.4 | Database Implementation & Seed Data | 6.5 | [T6.4-database-implementation.md](tasks-done/phase-6-implementation-and-manual/T6.4-database-implementation.md) |
| T6.5 | User Manual | 7.1 – 7.5 | [T6.5-user-manual.md](tasks-done/phase-6-implementation-and-manual/T6.5-user-manual.md) |

Prototype code increments (B1–B8) are tracked in [phase-6-implementation.md](implementation-plans/phase-6-implementation.md). B8, the visual redesign, follows [UI_REFACTORING_PLAN.md](docs/UI_REFACTORING_PLAN.md); the screenshots in `diagrams/manual/` were retaken after it.

### Phase 7 — Front Matter & Finalization
| ID | Task | Template § | File |
|---|---|---|---|
| T7.1 | Cover Page, Revision History, AI Use Declaration | Front matter | [T7.1-cover-history-ai-declaration.md](tasks-done/phase-7-front-matter-and-finalization/T7.1-cover-history-ai-declaration.md) |
| T7.2 | Executive Summary | Front matter | [T7.2-executive-summary.md](tasks-done/phase-7-front-matter-and-finalization/T7.2-executive-summary.md) |
| T7.3 | Naming Conventions, Definitions, TOC / Figures / Tables | Front matter | [T7.3-glossary-and-lists.md](tasks-done/phase-7-front-matter-and-finalization/T7.3-glossary-and-lists.md) |
| T7.4 | References (IEEE) | 8.0 | [T7.4-references.md](tasks-done/phase-7-front-matter-and-finalization/T7.4-references.md) |
| T7.5 | Final Consistency Review & Submission Checklist | Checklist | [T7.5-final-checklist.md](tasks-done/phase-7-front-matter-and-finalization/T7.5-final-checklist.md) |

---

## 5. Working Assumptions Register (decisions the brief left TBD)

The brief (§17) lists questions an agent must not silently decide. To write a complete
document we adopted the **minimum reasonable assumption** for each and labelled it.
Every task file that relies on an assumption cites its ID (e.g. *A-07*).
**The team / supervisor must confirm or change these.** If one changes, search the
repo for its ID and update every file that cites it.

| ID | Open question (brief §17) | Working assumption | Status |
|---|---|---|---|
| A-01 | Administrator role? | A **Platform Administrator** role exists with a minimal scope: approve/suspend issuer organisations, create/disable accounts, view the audit log. It cannot issue or revoke credentials. | To confirm |
| A-02 | Issuer approval / multiple staff? | An **Issuer Organisation** is approved by the Administrator. One organisation can have many **Issuer Staff** accounts. | To confirm |
| A-03 | Learner identity? | Learners are **synthetic accounts** created by seed scripts or by the Administrator; identified by internal UUID + synthetic student number. No university SSO. | To confirm |
| A-04 | Evidence form? | Evidence is recorded as **metadata** (type, title, description, date, assessor, optional reference URL / file name). File upload is simulated (filename + SHA-256 hash only). | To confirm |
| A-05 | Credential format? | Credential stored relationally **and** exported as a **VC-2.0-inspired JSON** view (`@context`, `type`, `issuer`, `validFrom`, `validUntil`, `credentialSubject`, `credentialStatus`). An integrity hash (SHA-256 over canonical JSON) is stored — not a cryptographic signature. | To confirm |
| A-06 | Attainment levels? | Configured **per competency** (ordered list). Default suggestion: Foundation / Intermediate / Advanced. | To confirm |
| A-07 | Consent granularity? | Consent (**Share Grant**) is **credential-specific**: one grant = one verifier + one purpose + one or more selected credentials. No portfolio-wide sharing in the MVP. | To confirm |
| A-08 | Verifier identity? | Verifiers **register and sign in**. A share grant produces a share code/link, but opening it still requires the named verifier to be logged in. | To confirm |
| A-09 | Consent withdrawal? | Withdrawal is **immediate**: any later access with that grant returns *access denied*. Past verification records are retained (history is not erased). | To confirm |
| A-10 | Expiry? | `EXPIRED` is computed **at verification time** from `validUntil`. A daily scheduled job also marks expired credentials and writes an `CREDENTIAL_EXPIRED` audit event. | To confirm |
| A-11 | Revocation? | Only **Issuer Staff of the issuing organisation** can revoke. A reason from a fixed list is mandatory. Revocation is **not reversible**; a correction is a new credential that references the old one (`replaces`). | To confirm |
| A-12 | Which cases are `UNVERIFIED`? | Unknown or malformed credential ID; integrity-hash mismatch; issuer organisation suspended/not approved; record inconsistency. An identifier not included in an otherwise active grant also returns `UNVERIFIED` (team decision, 31 December 2026). *No consent* (no usable grant) is **not** a status — it is an access-denied (HTTP 403) response. | To confirm |
| A-13 | Audit events? | `USER_LOGIN`, `USER_REGISTERED`, `USER_CREATED`, `USER_DISABLED`, `COMPETENCY_CREATED/UPDATED/ARCHIVED`, `CREDENTIAL_ISSUED/EXPIRED/REVOKED`, `CONSENT_GRANTED/WITHDRAWN/EXPIRED`, `SHARE_ACCESSED`, `VERIFICATION_PERFORMED`, `ACCESS_DENIED`, `ISSUER_APPROVED/SUSPENDED/REINSTATED`. Append-only, hash-chained. | To confirm |
| A-14 | Notifications? | **In-app notifications only** (no email/SMS) — *Should* priority, not in MVP core. | To confirm |
| A-15 | Reporting? | Simple **dashboard counters** only (e.g. credentials issued, active shares, verifications by status). No exports. | To confirm |
| A-16 | Deployment? | **Local deployment** with Docker Compose (MySQL + Spring Boot + React build) for the demo. Cloud hosting is described but not required. | To confirm |
| A-17 | Schedule / start date? | The documented project plan uses a nominal **12-week schedule: Mon 12 Oct 2026 → Mon 4 Jan 2027** (exactly 84 days). Real start date and progress must be confirmed. | To confirm |
| A-18 | Financial model? | Figures are **illustrative estimates** from the brief. Recomputed: NPV @7% = **11,948 JOD** (brief says ≈11,915), discounted payback **3 years 217 days** (brief: 218), simple payback 3 years 50 days, lifetime ROI 33.86%. | To confirm |
| A-19 | Framework versions & auth (brief §12 TBD) | Java 21, Spring Boot 3.x, Spring Security + JWT, BCrypt, Spring Data JPA, Flyway; React 18 + Vite + React Router; MySQL 8. | To confirm |

---

## 6. Schedule Reality Check (must be read by the team)

- Today is **16 Dec 2026**; the deadline is **4 Jan 2027** → **19 calendar days**.
- The brief's 12-week plan cannot start now and still finish on time. The documented
  plan (Phase 2) therefore presents the 12-week plan as the *project plan of record*
  (A-17), while the **actual remaining work** is the reduced plan below.

### Reduced execution plan for the remaining 19 days

| Dates | Focus | Exit criterion |
|---|---|---|
| 16 – 18 Dec | Review all Phase 1–3 task files, confirm assumptions A-01…A-19 with the supervisor | Assumptions marked Confirmed/Changed in §5 |
| 19 – 23 Dec | Render all Mermaid diagrams (Phase 3–5) to PNG, paste Phases 1–5 into `SkillProof.docx` | docx contains sections 1.0–5.0 with numbered figures/tables |
| 24 – 29 Dec | **Bonus prototype MVP** (brief §18 path only): auth/roles → competency → issue → portfolio → consent → verify → revoke → audit | Demo script in T6.5 runs end-to-end |
| 30 Dec – 1 Jan | Screenshots, update Phase 6 files with real details, user manual | Sections 6.0 and 7.0 in docx |
| 2 – 3 Jan | Phase 7: executive summary, glossary, TOC, lists, references, checklist, proofreading | T7.5 checklist all ticked |
| 4 Jan | Submit | — |

If time runs short: **drop the prototype first** (it is a bonus), never the analysis/design sections.

---

## 7. How to Continue the Work

1. Read [CLAUDE.md](CLAUDE.md) (rules) and this file.
2. Pick the next task whose status is not ✅ (or a review/rework task).
3. Write or update its plan in `implementation-plans/<phase>.md` using [TEMPLATE.md](implementation-plans/TEMPLATE.md).
4. Produce/update the task file in `tasks-done/<phase>/`.
5. Update the status column in §3 / §4 and, if decisions changed, §5.
6. Commit using the rules in CLAUDE.md.

### Transfer to Word (`finalSkillProof.docx`)

- Template styles: `chapter begin` (CH. n), `sub point` (n.n), `Sub for Sub` (n.n.n), `Captions` for figure/table captions. Heading numbers are automatic.
- Every table in the Word file has a caption, including those without one in the task files, so its table numbers differ from the numbers in `tasks-done/`.
- After adding content: copy an existing caption, change its text, then press Ctrl+A and F9 to refresh the contents, figure and table lists.

- Copy the body of each task file under the matching template heading (the "Template §" column).
- Drop each task file's top **metadata block** and **"Notes for the team"** section — they are working notes, not report content.
- Render Mermaid blocks to images (e.g. https://mermaid.live, VS Code "Markdown Preview Mermaid Support", or draw.io import), then insert as numbered figures ("Figure 4-2: Level 1 DFD").
- Number tables per chapter ("Table 3-5: Functional Requirements").
- Apply Word heading styles so the TOC, List of Figures and List of Tables generate automatically (see T7.3).

---

## 8. Open Items / Known Gaps

| # | Item | Owner | Blocking? |
|---|---|---|---|
| G-1 | Cover page: confirm the faculty (King Abdullah II School of Information Technology, taken from the Word template) and the five student names/IDs copied from `SkillProof.docx` (`221242` has only six digits). Figure 2-1 (org chart) still shows `[Supervisor name]` and `[Member 1–4]`. | Team | Yes (submission) |
| G-2 | Confirm assumptions A-01…A-19 | Team + supervisor | Yes (content accuracy) |
| G-3 | Resolved 31 December 2026: Chapters 4–7 with their diagrams and screenshots, the updated Figure 3-1 and the Chapter 3 amendments are in `finalSkillProof.merged.docx`. In Word, press Ctrl+A then F9 to refresh page numbers (they were computed with LibreOffice). Some wide diagrams (for example Figures 5-4, 5-7 and 5-11) have small text; landscape pages may be needed. | Team | Yes (check in Word) |
| G-4 | Requirement-gathering methods: only document analysis + prototyping are claimed. Do **not** claim interviews/questionnaires unless they actually happen (template §3.2 rule). | Team | Yes (honesty) |
| G-5 | The prototype is built and T6.1–T6.4 describe it with screenshots. Still open: a manual walk-through of the user manual, and each member reading and running the code before the discussion. | Team | No (bonus) |
| G-6 | NPV in brief (≈11,915) differs slightly from recomputation (11,948). Decide which figure and method to present. | Team | No |
| G-7 | AI Use Declaration must list the AI tools actually used. 31 December 2026: the declaration is in the Word file with highlighted placeholders that the team must complete. | Team | Yes (integrity) |
| G-8 | The Fursa cover, abstract, acknowledgments and author property are replaced with SkillProof content in `finalSkillProof.merged.docx` (26 December 2026). The older `finalSkillProof.docx` is kept by team decision, still contains the Fursa pages and must not be submitted. The last paragraph of the abstract now covers Chapters 4–7. | Team | Yes (submission) |
| G-9 | Team size conflict: the task files (T1.3, T1.4, T1.6, T2.1, T2.2, T2.5) state **four** members and ≈ 720 person-hours; the new cover and the cover of `SkillProof.docx` list **five** students. | Team | Yes (content accuracy) |
| G-10 | T3.2 and T3.8 state that GUI mockups (Section 5.4) were walked through with the team and supervisor, but Phase 5 has not started. Confirm it happened or reword. (Phase 5 has since been drafted.) Section 3.9 also states that the team read every UC and FR aloud against the brief; confirm or reword. | Team | Yes (honesty) |
| G-11 | Resolved 31 December 2026 (team): stored lifecycle state and verification result are separate; see T4.2. | Team | No |
| G-12 | Resolved 31 December 2026 (team): FR-30, UC-09 and A-12 amended, also in the Word file; supervisor confirmation of A-12 still pending. | Team | No |
| G-13 | Resolved 31 December 2026 (team) in T3.1, with a fifth flow (received shares, FR-29). Figure 3-1 and the Word file are updated. | Team | No |
| G-15 | The redesigned screens were checked in Chrome, Firefox 162 and WebKitGTK 2.54 on a Linux computer. They were **not** tried on an Android phone, an iPhone, Safari, Edge or with a screen reader. Do not claim these (NFR-O1) until someone does them. | Team | No (honesty) |
| G-14 | Resolved 31 December 2026 (team): *valid from* cannot be in the future. FR-14, UC-04, Section 4.1.4, the prototype and the Word file are updated. | Team | No |
