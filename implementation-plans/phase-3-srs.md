# Phase 3 — Software Requirements Specification: Implementation Plan

**Template chapter:** 3.0 · **Output folder:** `tasks-done/phase-3-srs/`
**Phase goal:** A clear, uniquely identified, testable and traceable SRS.
**Exit criteria:** UR-01..UR-16, UC-01..UC-14, FR-01..FR-48, NFR set; RTM covers every UR; context diagram matches DFD Level 0 (T4.1).

## Identifier scheme (fixed for all later phases)
| Prefix | Range | Defined in |
|---|---|---|
| UR | UR-01 … UR-16 | T3.3 |
| UC | UC-01 … UC-14 | T3.4 |
| FR | FR-01 … FR-48 | T3.5 |
| NFR | NFR-P*, NFR-D*, NFR-S*, NFR-U*, NFR-O*, NFR-M* | T3.7 |
| External entities | Issuer Staff, Learner, Verifier, Platform Administrator, System Clock | T3.1 |

| Task | Goal | Template § | Inputs | Key acceptance checks | Est. |
|---|---|---|---|---|---|
| **T3.1** Context diagram | System boundary, external entities, flows | 3.1 | Brief §4, §6, §8 | ☐ 5 externals ☐ every flow named ☐ explanation table | 2 h |
| **T3.2** Stakeholders & sources | Stakeholder table + honest elicitation methods | 3.2 | Brief §3, §6 | ☐ methods marked Used/Not used (G-4) | 1.5 h |
| **T3.3** User requirements | User stories UR-01..16 | 3.3 | Brief §5, §7 | ☐ "As a… I want… so that…" ☐ each UR has priority | 2 h |
| **T3.4** Use case model | Diagrams + 14 textual descriptions | 3.4 | T3.3, Brief §8 | ☐ include/extend shown ☐ every UC has main/alt/exception flows | 6 h |
| **T3.5** Functional reqs | FR-01..48 with priority + acceptance criteria | 3.5 | T3.4, A-01..A-15 | ☐ "shall" ☐ testable ☐ MoSCoW / High-Med-Low | 6 h |
| **T3.6** Data requirements | Conceptual entities & relationships | 3.6 | Brief §9 | ☐ entities ↔ DFD stores ↔ ERD | 2 h |
| **T3.7** NFRs | Measurable NFRs + role-permission matrix | 3.7 | Brief §10 | ☐ all six subsections ☐ measurable values | 3 h |
| **T3.8** RTM & validation | UR→UC→FR→verification; validation summary | 3.8, 3.9 | T3.3–T3.5 | ☐ every UR, UC, FR appears ☐ outstanding issues listed | 2 h |

**Risks:** assumptions unconfirmed (G-2); do not claim interviews (G-4).

### Result
| Task | Status | Commit |
|---|---|---|
| T3.1–T3.8 | Drafted | `docs(phase-3): draft SRS tasks T3.1–T3.8` |
