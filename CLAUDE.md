# CLAUDE.md — Working Rules for the SkillProof Repository

These rules apply to every contributor (team members and AI agents). They keep the
work traceable in git and consistent with the project brief and the documentation template.

## 1. Sources of Truth (in priority order)

1. **Supervisor / team decisions** recorded in [HANDOFF.md §5](HANDOFF.md) (Assumptions Register).
2. [SkillProof_Agent_Ready_Project_Brief.md](SkillProof_Agent_Ready_Project_Brief.md) — *what* the system is.
3. [Systems_Analysis_and_Design_Documentation_Template.md](Systems_Analysis_and_Design_Documentation_Template.md) — *how* the report is structured.
4. Existing task files in `tasks-done/` — earlier outputs that later tasks must stay consistent with.

If two sources conflict, do **not** silently choose: record the conflict in HANDOFF.md §8 and flag it in the task file's *Notes for the team*.

## 2. Non-Negotiable Project Rules

- Preserve the three primary roles: **Issuer, Learner, Verifier** (Administrator only per A-01).
- Learner **consent** and **backend authorisation** are central to every sharing/verification design.
- Statuses are exactly `VALID`, `EXPIRED`, `REVOKED`, `UNVERIFIED` — no others.
- Audit history is a core integrity requirement (append-only, who + when + what).
- Synthetic or explicitly authorised data only. No real university, government-identity or production-blockchain integration.
- Stack: React.js + Java Spring Boot + MySQL unless the project owner approves a change.
- W3C VC 2.0 is **inspiration only** — never claim compliance.
- Never invent a decision the brief marks TBD: use an existing assumption ID (A-xx) or add a new one to HANDOFF.md §5.
- Never claim interviews, questionnaires or observations happened unless they did.
- Keep IDs stable and consistent across files: `UR-xx`, `UC-xx`, `FR-xx`, `NFR-xx`, `P-x.x` (DFD process), `D-x` (data store), `R-x` (risk), `A-xx` (assumption), `Txx` (task).

## 3. Task Workflow (one task = one unit of work)

```
1. PICK     → choose a task from HANDOFF.md §4 (or create a new task ID)
2. PLAN     → write/update its section in implementation-plans/<phase>.md (use TEMPLATE.md)
3. DO       → write the output file tasks-done/<phase>/<TaskID>-<slug>.md
4. CHECK    → run the task's acceptance checklist + cross-file consistency check (§6)
5. RECORD   → update status in HANDOFF.md §3/§4; update §5/§8 if decisions or gaps changed
6. COMMIT   → one commit per task (or per phase for bulk drafting), following §4
```

A task is **Done** only when its acceptance checklist is satisfied and it is committed.

### Task output file format (`tasks-done/...`)

Every task file starts with this metadata block, then the docx-ready content:

```markdown
# <TaskID> — <Title>

| Field | Value |
|---|---|
| Phase | <n — name> |
| Template section(s) | <e.g. 3.5> |
| Depends on | <Task IDs> |
| Assumptions used | <A-xx list or "None"> |
| Status | Drafted / Reviewed / Final |

---

<content that goes into the Word document, using the template's headings>

---

## Notes for the team
<anything that must NOT go into the docx: open points, TODOs, rendering hints>
```

## 4. Git & Commit Rules

### Branching
- `main` always holds the latest reviewed state.
- For any non-trivial change, branch first: `docs/<task-id>-<slug>` (e.g. `docs/T3.5-functional-reqs`) or `feat/<slug>` / `fix/<slug>` for prototype code.
- Merge back into `main` after review (fast-forward or merge commit, no force-push on `main`).

### Commit message format (Conventional Commits)

```
<type>(<scope>): <imperative summary, ≤ 72 chars>

<optional body: what changed and why, wrapped at 72 chars>

Refs: <Task IDs / assumption IDs / gap IDs>
```

| type | use for |
|---|---|
| `docs` | report content (task files, HANDOFF, plans) |
| `plan` | implementation-plan files only |
| `feat` | new prototype functionality |
| `fix` | bug fix in prototype or factual correction in docs |
| `refactor` | restructuring without changing meaning/behaviour |
| `test` | prototype tests |
| `chore` | repo housekeeping (.gitignore, folder moves) |

- **scope** = task ID (`T3.5`), phase (`phase-3`), or area (`backend`, `frontend`, `db`, `repo`).
- Examples:
  - `docs(T3.5): add FR-01..FR-42 with acceptance criteria`
  - `fix(T5.6): align credential.status enum with state diagram`
  - `docs(handoff): confirm A-07 credential-specific consent`
  - `chore(repo): initialise structure and gitignore`

### Commit hygiene
- One logical change per commit; do not mix two tasks in one commit unless bulk-drafting a phase.
- Never commit secrets, `.env`, real personal data, or large binaries other than `SkillProof.docx`.
- Commit `SkillProof.docx` whenever a phase has been transferred into it: `docs(docx): transfer phase 3 into SkillProof.docx`.
- Tag milestones: `v0.1-phase1` … `v0.7-phase7`, `v1.0-submission`.

## 5. Implementation Plan Template

Every phase has one file in `implementation-plans/` with one section per task, following
[implementation-plans/TEMPLATE.md](implementation-plans/TEMPLATE.md). Summary of the required fields:

| Field | Meaning |
|---|---|
| Task ID & title | e.g. `T4.1 — DFD Level 0 & Level 1` |
| Goal | One sentence: what the task delivers |
| Template section | Where it goes in the report |
| Inputs | Brief sections, earlier tasks, assumptions |
| Steps | Ordered actions |
| Output | Exact file path |
| Acceptance checklist | Testable conditions for "Done" |
| Consistency checks | Which IDs/diagrams must match other files |
| Risks / open points | Anything that could make the output wrong |
| Estimate | Effort in hours |

## 6. Cross-File Consistency Checklist (run before every commit)

- [ ] Actors/roles named identically everywhere (Issuer Staff, Learner, Verifier, Administrator).
- [ ] Every UC in T3.4 traces to ≥1 UR (T3.3) and ≥1 FR (T3.5) — see RTM (T3.8).
- [ ] DFD Level 1 (T4.1) is balanced with Level 0 / context diagram (T3.1).
- [ ] Data stores in DFDs ↔ entities in T3.6 ↔ tables in T5.5/T5.6.
- [ ] Credential states in the state diagram (T5.4) ↔ `status` enum in DDL (T5.6) ↔ statuses in FRs.
- [ ] Class names in T4.6 → T5.2 → T5.5 follow the mapping table in T5.5.
- [ ] Screens in T5.7 cover every UC in T3.4.
- [ ] Budget figures identical in T1.4, T2.6, T7.2.
- [ ] Assumption IDs cited actually exist in HANDOFF.md §5.

## 7. Style Rules for Report Content

- Formal academic English, third person ("The system shall…", "The team…").
- Requirements use **shall**; goals use **will**; assumptions are labelled.
- Diagrams in Mermaid (rendered later); every diagram gets a caption line `*Figure X-Y: …*`.
- Tables get a caption line `*Table X-Y: …*`.
- Currency: JOD with thousands separator (28,500 JOD). Dates: `4 January 2027`.
- Keep confirmed facts, assumptions (A-xx) and open questions visibly separate.

## 8. Prototype Code Rules (Phase 6, if built)

- Code lives in `prototype/backend` (Spring Boot) and `prototype/frontend` (React).
- Authorisation enforced in the backend (`@PreAuthorize` + ownership/consent checks), never only in the UI.
- Every state-changing service method writes an audit event in the same transaction.
- Seed data must be obviously synthetic (e.g. "Learner Test 01", `learner01@example.test`).
- Each feature branch must include at least one test for the authorisation rule it touches.
