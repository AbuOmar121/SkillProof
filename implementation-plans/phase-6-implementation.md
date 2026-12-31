# Phase 6 — Implementation: Implementation Plan

**Template chapter:** 6.0 (6.1 – 6.5) · **Code:** `prototype/` · **Report files:** `tasks-done/phase-6-implementation-and-manual/`
**Phase goal:** A working prototype built from the Phase 5 design, and a truthful description of it.
**Exit criteria:** every High-priority FR works and is tested; the brief §18 path runs end to end from a clean start; Chapter 6 describes only what was built.

The user manual (Chapter 7) has its own plan, [phase-6-manual.md](phase-6-manual.md), and starts after this one is finished.

## Scope

| Stage | Content | Rule |
|---|---|---|
| Core | The 32 High-priority FRs (FR-01–04, 07, 08, 11–16, 18, 19, 21–27, 29–34, 36, 37, 40, 41, 44). This covers the brief §18 path | Must be done |
| Extra | Medium and Low FRs: lockout, sign-out, competency versions and archive, expiry job, issuer approval, accounts, history scopes, integrity check, JSON view, counters, filters, replacement, notifications | Added after the core passes its tests, in that order |
| Out | Real integrations, file upload, e-mail, cloud hosting, compliance claims | Not built |

Anything not finished is listed in 7.4 as a limitation.

## Environment

| Item | Plan |
|---|---|
| Backend | Spring Boot 3.x, Maven wrapper (Maven is not installed). JDK 25 is installed; compile for Java 21 (A-19) |
| Frontend | React 18, Vite, React Router; Node 22 is installed |
| Database | MySQL 8 in a container; Flyway migration taken from the T5.6 DDL, with the restricted application account |
| Tests | JUnit and Spring Boot tests against a real MySQL container |
| Run | Docker Compose: `db`, `api`, `web` (A-16) |
| Data | Synthetic seed only (`example.test`); passwords and JWT secret from environment variables, never committed |

## Build increments

Each increment is one `feat/<slug>` branch and includes at least one test for the authorisation rule it touches (CLAUDE.md §8).

| # | Increment | Content | Done when |
|---|---|---|---|
| B1 | `feat/skeleton` | Project layout, Compose, Flyway schema, grants, seed | Stack starts from a clean checkout |
| B2 | `feat/auth` | Sign-in, verifier registration, JWT, roles, audit recorder with hash chain | Wrong role gets 403; denial is audited |
| B3 | `feat/issuance` | Competency, evidence, issuance, portfolio | Another organisation and another learner are refused |
| B4 | `feat/consent-verify` | Share grants, withdrawal, verification | All rows of Tables 4-6 and 4-7 are tested |
| B5 | `feat/revoke-history` | Revocation, audit history | Later check returns `REVOKED`; audit update is refused |
| B6 | `feat/extras` | Extra stage, in the order above | Each added FR passes its acceptance criterion |
| B7 | `feat/package` | Clean-start run, end-to-end script, screenshots | Brief §18 path passes on a fresh database |

| B8 | `feat/ui-refactor` | Responsive visual redesign; no behaviour change. Phases 0–8 in [UI_REFACTORING_PLAN.md](../docs/UI_REFACTORING_PLAN.md) | No overflow at 320 px; demonstration and layout checks pass |

B1 to B5 give a demonstrable system. If time runs short, stop after B5.

## Schedule

| Date | Work |
|---|---|
| 31 December 2026 | B1, B2, B3 |
| 1 January 2027 | B4, B5, B7 for the core |
| 2 January 2027 | B6, then T6.1 – T6.4, then the manual |
| 3 January 2027 | Word file and Phase 7 |

## Report tasks

| Task | Template § | Output file | Content | Estimate |
|---|---|---|---|---|
| T6.1 | 6.1, 6.2 | `T6.1-development-environment-and-architecture.md` | Actual tools and versions, modules, differences from Chapter 5 | 2 h |
| T6.2 | 6.3 | `T6.2-frontend-implementation.md` | Pages, routing, validation, API calls, screenshots | 2 h |
| T6.3 | 6.4 | `T6.3-backend-implementation.md` | Services, endpoints, authorisation, audit, API examples | 2 h |
| T6.4 | 6.5 | `T6.4-database-implementation.md` | Migrations, constraints, seed data, access mechanism | 1 h |

## Acceptance checklist
- [ ] Every core FR has a passing test or a recorded manual check.
- [ ] Authorisation is enforced in the backend for every protected endpoint.
- [ ] Every state change writes its audit event in the same transaction.
- [ ] Statuses are exactly `VALID`, `EXPIRED`, `REVOKED`, `UNVERIFIED`.
- [ ] No secret or real personal data is committed.
- [ ] Differences from the design are listed in T6.1 and the Chapter 5 files corrected where needed.

## Consistency checks
- Tables equal T5.6; endpoints equal Table 5-9; screens follow T5.7; names follow T5.2.

## Risks / open points

| Risk | Handling |
|---|---|
| Four days remain and the report is not yet in Word | The report has priority over the Extra stage |
| The team must be able to explain the code | Team reads and runs it before submission; AI use is declared (G-7) |
| Assumptions A-01 … A-19 unconfirmed (G-2) | Built as documented |

## Result
- Status: In progress
- B1 `feat/skeleton`: done 31 December 2026. 5 tests pass; the Compose stack starts from an empty database. Flyway warns that MySQL 8.4 is newer than the version it was tested with; both migrations apply.
- B2 `feat/auth`: done 31 December 2026. 26 backend tests pass; sign-in for all four roles and verifier registration were checked in a headless browser.
  - Lockout after failed sign-ins (FR-06) is left to B6.
  - For T6.1, differences from Chapter 5: `AuditRecorder` has an extra `record` method that takes the actor (sign-in and registration happen before a user is signed in); audit rows are written with `JdbcTemplate`, not a JPA entity; role rules are set per URL prefix, with method-level checks to follow on the services.
- B3 `feat/issuance`: done 31 December 2026. 33 backend tests pass; creating a competency, issuing with evidence and viewing it as the learner were checked in a headless browser.
  - Core FRs covered: 07, 08, 11–16, 18, 19, 21. Not yet: notifications (FR-48), JSON view, competency edit and archive, filters.
  - Table 5-9 in T5.4 updated: added `GET /api/competencies`, `/api/credentials` and `/api/portfolio/{id}`; removed `/api/issuance/levels` (levels come with the options). `selectLearnerAndCompetency` is therefore handled in the browser.
  - For T6.1: list and detail pages read through `JdbcTemplate` queries (`CredentialViews`); the design showed only repositories.
- B4 `feat/consent-verify`: done 31 December 2026. 43 backend tests pass, including every row of Tables 4-6 and 4-7; share, verify, history and withdrawal were checked in a headless browser.
  - Core FRs covered: 22–27, 29–34; also FR-28 (history) and grant expiry at access time (FR-39).
  - For T6.1: the grant access check is in `VerificationService`, not `AccessPolicy`; the grant list gives the verifier the share code so that opening from the list is audited.
  - Open: G-14 (future *valid from*).
- B5 `feat/revoke-history`: done 31 December 2026. 49 backend tests pass; the brief §18 path ran end to end through the screens in a headless browser from an empty database.
  - Core FRs covered: 36, 37, 40, 41, 44; also FR-42 (history scopes).
  - G-14 resolved: *valid from* cannot be in the future.
  - Closed two gaps found in a check against the High-priority list: the JSON view (FR-19, FR-17) and attaching an evidence file name and hash in the screen (FR-13). **All 32 core FRs are now implemented.**
  - For T6.1: issuer history covers events on the organisation's competencies and credentials only; verifier checks are not shown to issuers.
- B7 `feat/package`: done 31 December 2026, ahead of B6. From a fresh clone of the branch: images built without cache, the stack started on an empty database, 49 backend tests passed and `prototype/e2e/demo.mjs` passed (brief §18 path, plus verifier registration, `UNVERIFIED` and consent withdrawal). It saves 21 screenshots to `diagrams/manual/`.
  - Host ports are now configurable (`WEB_PORT`, `API_PORT`); the defaults are unchanged.
  - B6 (extras) is deferred until the report and manual are finished; anything still unbuilt goes into 7.4.
- B8 `feat/ui-refactor`: plan approved 31 December 2026; open questions take the defaults in its §10. Phase 0 done: on the unchanged screens 49 backend tests and `demo.mjs` passed on a separate stack; `layout.mjs` recorded the requests sent and found horizontal overflow in 38 of 195 checks. Screenshots are local, in `prototype/e2e/shots/baseline/`.
  - Phase 1 done: design tokens and new base styles; `styles.css` replaced by `src/styles/`; favicon and theme colour. No markup or behaviour change. `demo.mjs` passed on a fresh stack and the requests sent are unchanged. Overflow is down from 38 to 35 of 195 checks; phase 3 removes the rest.
  - Phase 2 done: `components/AppShell.jsx` holds the header and menu (sidebar from 768 px, drawer below) with a skip link and safe-area padding. Menu items and routes are unchanged. `demo.mjs` passed on a fresh stack, requests unchanged, and new phone-menu checks pass for all four roles. Table overflow remains for phase 3 (33 of 195 screen checks).
  - Phase 3 done: shared `DataTable`, `DetailList`, `SelectField`, `Alert` and `EmptyState` in `components/`. Tables turn into cards when their own space is under 40rem (a container query, so tablets get cards too, unlike §5 of the UI plan). No horizontal overflow on any screen from 320 to 1440 px; requests unchanged; `demo.mjs` passed on a fresh stack. `PageHeader` and `Steps` will be added by the page phases that first need them.
  - Phase 4 done: learner pages. Tappable portfolio cards, credential header and history timeline, step indicator, selectable option cards, consent box, a hint saying why Review is disabled, and share cards with status badges. Consent rules, button conditions, steps and requests are unchanged; `demo.mjs` passed on a fresh stack. No `PageHeader`: only one screen needed a back link.
  - Phase 5 done: verifier page. Large result banner for the four statuses, the opened share as its own section (beside the list from 1024 px), and the page scrolls to an opened share, a result or a refusal. The layout check now fails if any of these is off screen or if a share survives a refusal. Requests unchanged; `demo.mjs` passed on a fresh stack.
  - Phase 6 done: issuer pages. Level chips and a side-by-side form from 1280 px, issuance in Award and Evidence cards with a step indicator, evidence items with a Remove button and a hint saying what is missing, and a revoke confirmation that takes focus, scrolls into view and returns focus on Cancel. Field names, validation and requests unchanged; `demo.mjs` passed on a fresh stack.
  - Phase 7 done: sign in and registration (shared card, password hint), dashboard shortcut cards limited to the role's menu, and audit history (filter card, compact events on narrow screens, sticky table header). The old horizontal-scroll rule on the content area is gone. Requests unchanged; `demo.mjs` passed on a fresh stack. Phase 8 (accessibility, devices, screenshots, T5.7) remains.
  - Phase 8 done except real devices: accessibility checks added to `layout.mjs`; keyboard walk (date fields now show focus); Chrome, Firefox and WebKitGTK checked; the 21 screenshots in `diagrams/manual/` retaken; T5.7 updated. Results and untested items in §11 of the UI plan (G-15).
- T6.1 – T6.4: drafted 31 December 2026 from the code on `main` (including B8). Checked on a separate stack: 49 backend tests, `demo.mjs` and `layout.mjs` (203 checks, no overflow) passed; API examples are real responses; the table definitions equal T5.6.
