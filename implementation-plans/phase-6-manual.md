# Phase 6 — User Manual: Implementation Plan

## T6.5 — User Manual

| Field | Value |
|---|---|
| **Goal** | Let a new user install, run and operate the prototype as it was actually built. |
| **Template section** | 7.0 (7.1 – 7.5) |
| **Inputs** | The finished prototype ([phase-6-implementation.md](phase-6-implementation.md)), T6.1 – T6.4, T5.7 |
| **Output** | `tasks-done/phase-6-implementation-and-manual/T6.5-user-manual.md`, images in `diagrams/manual/` |
| **Owner / support** | \<Member\> / \<Member\> |
| **Estimate** | 3 h |
| **Branch** | `docs/T6.5-user-manual` |

**Start condition:** increment B7 is complete. Writing earlier would describe screens that may still change.

### Steps
1. 7.1: list hardware, operating system, software versions, browsers, network and accounts.
2. 7.2: write installation and configuration steps, environment variables and troubleshooting; follow them from a fresh clone and correct them.
3. 7.3: write numbered steps per role (Administrator, Issuer Staff, Learner, Verifier) with screenshots taken from the running system on synthetic data.
4. 7.3: add the demonstration script: create competency, issue, share, verify, revoke, verify again, view audit.
5. 7.4: list every known defect, unbuilt FR and limitation.
6. 7.5: list realistic enhancements.
7. Update HANDOFF, commit.

### Acceptance checklist
- [ ] Installation steps work from a fresh clone.
- [ ] Every screenshot comes from the running system, not from the wireframes.
- [ ] Each step was performed as written.
- [ ] Every unfinished FR appears in 7.4.
- [ ] Demonstration passwords are described as synthetic and local only.
- [ ] Metadata block and "Notes for the team" present.

### Consistency checks
- Role names, statuses and screen names match the application and Chapter 6.

### Risks / open points
- Someone who did not build the system should try the steps once.

### Result
- Status: Drafted 31 December 2026. Installation steps followed from a fresh clone; `demo.mjs` passed there. Screenshots are those in `diagrams/manual/`.
- Open: a person who did not build the system should follow 7.2 and 7.3 by hand; owner and support are unnamed.
- Commit: `docs(T6.5): add the user manual`
