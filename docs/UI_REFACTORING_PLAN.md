# SkillProof — UI Refactoring Plan

| Field | Value |
|---|---|
| Scope | `prototype/frontend` (presentation layer only) |
| Date | 31 December 2026 |
| Status | Approved 31 December 2026; open questions (§10) take their defaults. Phases 0–8 done, except testing on real devices (§11). |

## 1. Executive Summary

The prototype works and has a sound, very small frontend: 15 JavaScript/JSX files and one 46-line stylesheet. It looks like an unstyled administration tool. There are no design tokens, the colours are unrelated to the brand, the dashboard is empty apart from a greeting, and every list is a bordered HTML table.

The most serious problem is on phones. Tables do not adapt, so important content is pushed off-screen. At 360 px the issuer's **Status** column and **Revoke** button are not visible without horizontal scrolling, and the navigation takes 232 px of a 740 px screen before any content starts.

**Proposed direction:** a light, calm, "verified record" interface. White surfaces, a charcoal navigation frame, lime for the one primary action on each screen, soft mint for highlights, and large unambiguous status badges. It is built with plain CSS custom properties and a few small React components, with **no new dependencies**.

**Method.** All frontend source was read. Layouts were measured in headless Chromium at 320, 360, 768, 1024 and 1440 px against the running build on port 8088, with every `/api` call answered by synthetic mock data (nothing was written to the database). Existing screenshots in `diagrams/manual/` were also reviewed. Nothing was tested on a real Android or iOS device, or in Firefox or Safari.

## 2. Existing Architecture Analysis

### 2.1 Technologies

| Area | Present in the project |
|---|---|
| Framework | React 18.3.1 |
| Routing | react-router-dom 7.18.8 (`BrowserRouter`) |
| Build | Vite 6.4.6, `@vitejs/plugin-react` 4.7.0 |
| Styling | One global file, `src/styles.css`; plain CSS; one breakpoint (600 px) |
| UI, icon or font libraries | None. Status icons are text characters; font is `system-ui` |
| State | Local `useState` only; session kept in `sessionStorage` |
| Serving | nginx (Docker), `/api/` proxied to Spring Boot |
| Frontend tests | No unit tests. `prototype/e2e/demo.mjs` (Puppeteer) walks the demonstration path |

### 2.2 Structure

All files sit flat in `src/`.

| File | Role |
|---|---|
| `main.jsx` | Entry, header, side navigation (`MENUS` per role), all routes |
| `api.js`, `useApi.js` | Fetch wrapper, session storage, `useCall` (signs out on 401), `useLoad` |
| `ui.jsx` | `Badge`, `Status` (loading/error), `fieldErrors` |
| `Field.jsx` | Labelled input with error text |
| `SignIn`, `Register`, `Dashboard` | Common pages |
| `Competencies`, `Issue`, `Credentials` | Issuer Staff pages |
| `Portfolio` (list and detail), `Share`, `Shares` | Learner pages |
| `Verify` | Verifier page |
| `History` | Audit history (Issuer Staff, Learner, Administrator) |

### 2.3 Routes by role

| Role | Routes |
|---|---|
| Signed out | `/sign-in`, `/register` |
| Issuer Staff | `/`, `/competencies`, `/issue`, `/credentials`, `/history` |
| Learner | `/`, `/portfolio`, `/portfolio/:id`, `/share`, `/shares`, `/history` |
| Verifier | `/`, `/received` |
| Administrator | `/`, `/history` |

Routes are registered only for the role that owns them; other paths redirect to `/`. This must not change. The backend remains the authority for access control.

### 2.4 Reusable components and duplication

Reusable today: `Field`, `Badge`, `Status`, `useCall`, `useLoad`.

Duplicated or bypassed:

- Select markup is written four ways: a local `Select` in `Issue.jsx`, inline in `Credentials.jsx` and `History.jsx`, and styled separately from `input`.
- Data tables are hand-written in five places (Competencies, Credentials, Portfolio, Verify, History) and once more for evidence.
- Key/value summaries use `<table>` with `<th>/<td>` rows in three places (Issue confirm, Share review, Verify result).
- The error paragraph `<p className="error" role="alert">` is repeated in most pages.
- Status labels are defined three times: `ui.jsx`, `Shares.jsx` (`STATUS`), `Verify.jsx` (`RESULT`).
- There is no page-header, button, card, empty-state or confirmation component.

## 3. UI/UX Audit

### 3.1 Global problems

| # | Problem | Evidence | Priority |
|---|---|---|---|
| G1 | Tables overflow on phones | `table` has no narrow-screen rule; only `main { overflow-x: auto }` | High |
| G2 | Navigation is a tall stacked list on phones | 232 px for Issuer Staff and Learner at ≤600 px | High |
| G3 | Controls are smaller than 44 px | Buttons, inputs, nav links and especially the text-only "Remove", "Revoke", "Open", "Sign out" | High |
| G4 | Brand palette not used | Colours are `#24292f`, `#14508c`, greys | High |
| G5 | No design tokens | Colours, spacing and radii are literals | High |
| G6 | No visible hierarchy | Primary, secondary and destructive actions sit together; `h1`/`h2` use browser defaults | Medium |
| G7 | No custom focus style, hover state or transition | `styles.css` | Medium |
| G8 | Inconsistent widths | Forms 34rem, sign-in card 24rem, tables full width, all left-aligned on wide screens | Medium |
| G9 | Loading, empty and success states are bare sentences | `Status`, "No events.", "Credential revoked." | Medium |
| G10 | Dates appear as `2027-01-30` in some places and locale format in others | Portfolio vs. History | Low |
| G11 | No favicon, logo or `theme-color` | `index.html` | Low |
| G12 | Side navigation scrolls away on long pages | `nav` is a stretched flex child | Low |

### 3.2 Page by page

**Overflow** below is the measured horizontal overflow of the content area at 360 px (320 px in brackets).

#### Sign in (`SignIn.jsx`) — Priority: Medium
- **Now:** a bordered box under a dark header; "Register as verifier" is a bare link. No overflow.
- **Problems:** no brand presence or product explanation; button not full width; success message after registration looks like body text.
- **Improve:** centred card with wordmark and one line of purpose, full-width primary button, success alert, clearer secondary link.
- **Responsive:** card is edge-to-edge with 16 px padding on phones, 26rem maximum otherwise. Keep `autoComplete` attributes so password managers work.

#### Register as verifier (`Register.jsx`) — Priority: Medium
- **Now:** same card; password rules are inside the label. No overflow.
- **Problems:** long label; "Cancel" is a link squeezed beside the button.
- **Improve:** same auth layout as sign in; stacked full-width actions. The password rule may move to a hint under the field, linked with `aria-describedby` (needs an optional `hint` prop on `Field`).
- **Responsive:** single column.

#### Dashboard (`Dashboard.jsx`) — Priority: Medium
- **Now:** a heading and "Welcome, {name}." for all four roles.
- **Problems:** a dead end and the first screen after sign in.
- **Improve:** greeting plus shortcut cards to the routes already in the role's menu. **No counters:** `/api/dashboard` returns only role and name, so counters would need a backend change (out of scope).
- **Responsive:** one card per row on phones, two or three above.

#### Competencies (`Competencies.jsx`) — Priority: Medium
- **Now:** table followed by a long form. Overflow 78 px (118 px).
- **Problems:** overflow; the form is far below the list; descriptions of up to 2,000 characters are typed into one-line inputs.
- **Improve:** card list on phones, level names as chips, form in its own titled card.
- **Responsive:** list above form up to 1023 px; two columns from 1280 px.

#### Issue credential (`Issue.jsx`) — Priority: High
- **Now:** one long page with award fields, evidence list and evidence form, then a confirmation table and a success screen.
- **Problems:** the evidence form is visually as important as the main form; "Review and confirm" is far below and disabled with no reason given; "Remove" is a tiny text link.
- **Improve:** step indicator (Details → Confirm → Issued) reflecting the three states that already exist; two section cards (Award, Evidence); evidence items as cards with a real Remove button; short hint explaining why review is disabled; success panel.
- **Responsive:** single column; full-width actions on phones. Keep the evidence `<form id="evidence">` separate, because it must not be nested in another form.

#### Issued credentials and revocation (`Credentials.jsx`) — Priority: High
- **Now:** six-column table; the revoke form appears below it. Overflow 269 px (309 px), 53 px at 768 px.
- **Problems:** status and Revoke are off-screen on phones; after pressing Revoke the confirmation can open out of view with no focus move.
- **Improve:** card list on phones with status at the top; revoke confirmation presented as a clearly separated danger panel that is scrolled into view and focused.
- **Responsive:** cards below 768 px; table from 768 px with wrapping allowed.

#### My portfolio (`Portfolio.jsx`, list) — Priority: High
- **Now:** five-column table. Overflow 209 px (249 px).
- **Problems:** this is the learner's main screen and it is unreadable on a phone; status is the last column.
- **Improve:** credential cards (competency, issuer, level, validity, status badge), whole card easy to tap while keeping one real link.
- **Responsive:** one column on phones, two on tablet, three on desktop, or a table on desktop if preferred. Keeping the table markup is recommended (see risk R2).

#### Credential details (`Portfolio.jsx`, detail) — Priority: Medium
- **Now:** stacked text, evidence table, history list, JSON disclosure. Overflow 1 px (41 px).
- **Improve:** header card with title, badge and facts; evidence as cards on phones; history as a timeline; tidy JSON block that scrolls inside itself.
- **Responsive:** long identifiers must wrap or scroll only inside their block.

#### Share credentials (`Share.jsx`) — Priority: High
- **Now:** three numbered sections, a review table with consent checkbox, then the share code. No overflow.
- **Problems:** checkboxes and radios are small; Search sits against the results; the disabled Review button gives no reason; the share code is not prominent.
- **Improve:** selectable option cards (the native checkbox/radio stays inside the `<label>`); step indicator; visibly separated consent box; large, selectable share code.
- **Responsive:** single column, rows at least 48 px high, full-width actions.

#### My shares (`Shares.jsx`) — Priority: Medium
- **Now:** one panel per grant. No overflow.
- **Problems:** status is inline bold text rather than a badge; `h2` wraps heavily on phones; the access log can grow without limit.
- **Improve:** grant card with badge, definition list of facts, access log inside `<details>` **only if** the automated path and reviewers accept it being collapsed (default: keep it open, style it as a timeline).
- **Responsive:** one column; two from 1280 px.

#### Received shares and verification (`Verify.jsx`) — Priority: High
- **Now:** code field, share table, credential list, identifier field, result panel, all in one column. Overflow 11 px (51 px).
- **Problems:** the result, which is the point of the product, appears at the bottom and can be off-screen; "Open" is a text link.
- **Improve:** large result banner with icon, word and colour, scrolled into view after a check; share list as cards; the opened share as a distinct section.
- **Responsive:** phone first — a verifier may well check on a phone. Two-column list and result from 1024 px.
- **Keep:** clearing the open share after a 403, and showing no details for `UNVERIFIED`.

#### Audit history (`History.jsx`) — Priority: Medium
- **Now:** inline filters and a four-column table of up to 200 rows. Overflow 221 px (261 px).
- **Problems:** overflow; raw UUIDs dominate the Target column.
- **Improve:** filter card; compact event list on phones; monospace wrapping identifiers; sticky table header on desktop. Keep action codes as they are (they match A-13 and the report).
- **Responsive:** filters stacked on phones, one row from 768 px.

## 4. Proposed Design System

### 4.1 Contrast facts that shape the palette

| Combination | Ratio | Result |
|---|---|---|
| Black `#111111` on Lime | 10.72 | Passes |
| White on Lime | 1.76 | **Fails** — never use white text on lime |
| White on Olive | 2.33 | **Fails** |
| Light Gray `#9A9A9A` on White | 2.81 | **Fails** for text |
| Lime on White | 1.76 | **Fails** even for borders and focus rings (3:1 needed) |
| Lime on Charcoal | 6.46 | Passes |
| Charcoal on White / Mint | 11.37 / 10.19 | Passes |

Consequently: lime and olive are **fills and accents, never text on light backgrounds**, and Light Gray is **decorative only**. This keeps NFR-U3 (WCAG 2.1 AA).

### 4.2 Colour tokens

```css
:root {
  /* brand */
  --lime: #A9D14F;  --olive: #98B45C;  --charcoal: #3A3A3A;
  --black: #111111; --white: #FFFFFF;  --mint: #EEF6D8;  --gray: #9A9A9A;

  /* roles */
  --color-text: var(--black);
  --color-text-secondary: var(--charcoal);
  --color-surface: var(--white);
  --color-surface-tint: var(--mint);
  --color-page: #FAFBF7;           /* derived off-white */
  --color-divider: #E3E6DC;        /* derived, decorative */
  --color-control-border: #767676; /* derived, 4.54:1 on white */
  --color-primary-bg: var(--lime);
  --color-primary-bg-hover: var(--olive);
  --color-primary-text: var(--black);
  --color-nav-bg: var(--charcoal);
  --color-nav-text: var(--white);
  --color-nav-active: var(--lime);
  --color-focus: var(--black);     /* white or lime on charcoal */

  /* semantic, text / background */
  --valid-fg: #1E6B30;      --valid-bg: #E3F4E6;      /* 5.73 */
  --expired-fg: #7A4F00;    --expired-bg: #FFF0C2;    /* 6.28 */
  --revoked-fg: #9B1C1C;    --revoked-bg: #FDE3E3;    /* 6.70 */
  --unverified-fg: #444444; --unverified-bg: #ECECEC; /* 8.24 */
}
```

`VALID` deliberately uses a darker green than the brand lime, so that a status is never mistaken for a button. Links are black or charcoal and underlined.

### 4.3 Typography

System font stack (`system-ui, -apple-system, "Segoe UI", Roboto, sans-serif`); no web font, so there is no added download or dependency. Monospace for codes and identifiers.

| Token | Size / line height | Weight | Use |
|---|---|---|---|
| `--text-display` | 1.75rem (2rem from 1024 px) / 1.2 | 700 | Page title |
| `--text-title` | 1.25rem / 1.3 | 600 | Section and card title |
| `--text-body` | 1rem / 1.5 | 400 | Body, inputs |
| `--text-label` | 0.875rem / 1.4 | 600 | Field labels, table headers |
| `--text-small` | 0.875rem / 1.4 | 400 | Hints, metadata |

Inputs stay at 1rem or more so that iOS Safari does not zoom on focus.

### 4.4 Spacing, radius, shadow, size

| Group | Tokens |
|---|---|
| Spacing | 4, 8, 12, 16, 24, 32, 48 px (`--space-1` … `--space-7`, in rem) |
| Radius | `--radius-s` 6 px (controls), `--radius-m` 12 px (cards), `--radius-pill` 999 px (badges) |
| Shadow | `--shadow-1` 0 1px 2px rgb(17 17 17 / 8%); `--shadow-2` 0 8px 24px rgb(17 17 17 / 14%) for drawer and danger panel |
| Control height | 44 px minimum; 48 px for option rows |
| Content width | 72rem page maximum, 36rem form maximum |

### 4.5 Components

| Component | Specification |
|---|---|
| Buttons | Primary: lime with black text, hover olive. Secondary: white with charcoal border. Danger: `--revoked-fg` with white text. Text/link: underlined, still 44 px hit area. Disabled: grey fill, grey text, `not-allowed`, plus a hint where the reason is not obvious. One primary per view. |
| Form controls | Label above; 44 px; 1 px control border; 2 px focus outline with offset; error state keeps the 2 px red border and message below; hint text optional. |
| Cards | White, 1 px divider, `--radius-m`, `--shadow-1`, 16 px padding (24 px from 768 px). Variants: tinted (mint) and danger. |
| Status badges | Icon, word and colour (NFR-U2). Existing words and characters are kept. |
| Alerts | Error (`role="alert"`), success and info (`role="status"`). |
| Tables | Real `<table>` markup; horizontal dividers only; tinted header; card layout below 768 px through CSS. |
| Navigation | Charcoal top bar; charcoal or white sidebar with a lime marker on the active item; drawer on phones. |
| Dialogs and overlays | Only the navigation drawer is a new overlay. Revocation stays an inline panel. Consent withdrawal keeps `window.confirm` (see §10, Q4). |
| Motion | 150 ms transitions; disabled under `prefers-reduced-motion`. |

### 4.6 Breakpoints

CSS is written mobile first: base styles for 320–767 px, `@media (min-width: 48rem)` for tablet, `@media (min-width: 64rem)` for desktop, and `80rem` for optional two-column layouts. The current 600 px rule is removed.

## 5. Responsive Design Strategy

| Aspect | Mobile 320–767 | Tablet 768–1023 | Desktop ≥1024 |
|---|---|---|---|
| Navigation | Top bar with menu button opening a drawer (as T5.7 §5.4 describes) | Narrow sidebar, 12rem, sticky | Sidebar, 15rem, sticky |
| Data lists | Cards | Tables with wrapping | Tables |
| Forms | One column, full-width buttons | One column, 36rem | One column, 36rem; optional list and form side by side from 1280 px |
| Cards | One per row | Two | Three |
| Page padding | 16 px | 24 px | 32 px |

Touch and browser rules:

- Targets at least 44 × 44 px, with 8 px between neighbouring actions.
- No function depends on hover.
- Use `100dvh` with a `100vh` fallback; the current `calc(100vh - 3.2rem)` assumes a fixed header height.
- Add `viewport-fit=cover` and `env(safe-area-inset-*)` padding for notched phones.
- Long names, e-mail addresses, UUIDs and hashes use `overflow-wrap: anywhere`; flex and grid children get `min-width: 0`.
- Never disable pinch zoom.
- Drawer: closes on route change, Escape and backdrop tap; returns focus to the menu button; locks background scrolling.
- Set `color-scheme: light` so that dark-mode phones do not restyle native controls. A dark theme is out of scope.

NFR-O2 requires 360 px and above; this plan also supports 320 px, which satisfies both.

## 6. Component Refactoring Plan

### 6.1 Reused without changes

| Item | Reason |
|---|---|
| `api.js`, `useApi.js` | Data access and session logic; no presentation |
| Route table and role guards in `main.jsx` | Behaviour, not appearance (the surrounding markup moves to a layout component) |
| `fieldErrors`, `today`, `inDays`, request building, submit handlers | Logic |
| Backend, `nginx.conf`, `Dockerfile` | Out of scope |

### 6.2 Visually updated

| Item | Change | Reason |
|---|---|---|
| `Field.jsx` | Styling; optional `hint` prop | Already a good abstraction |
| `Badge` | New styles | Also used for share status |
| `SignIn`, `Register` | Auth layout | Structure is adequate |
| `CredentialDetail`, `History`, `Competencies` | Cards, spacing, responsive list | No structural problem |

### 6.3 Refactored for reusability (new small components in `src/components/`)

| Component | Replaces | Reason |
|---|---|---|
| `AppShell` (header, sidebar, drawer) | Markup in `main.jsx` | Isolates navigation state |
| `SelectField` | Four select variants | One accessible control; must forward controlled and uncontrolled props |
| `Button` (or CSS classes only) | Ad hoc `className` values | One variant system. CSS classes are sufficient |
| `PageHeader` | Bare `h1` | Title, description, back link |
| `Card` | `.panel`, `.card` | One surface style |
| `DataTable` | Five hand-written tables | Single place for card layout and `data-label` attributes; must still emit `table`/`tbody` |
| `DetailList` | Key/value tables | Semantic `<dl>`, wraps on phones |
| `Alert`, `EmptyState` | Repeated paragraphs | Consistency |
| `Steps` | Numbered headings | Issue and share flows |

### 6.4 Rebuilt from a UI perspective

| Item | Reason |
|---|---|
| Navigation and header | Cannot be adapted to phones by CSS alone |
| `Dashboard` view | Currently empty; needs shortcut cards |
| `Issue` view markup | Hierarchy between award, evidence and confirmation |
| `Share` view markup | Selection and consent presentation |
| `Verify` view markup and `Result` | Result must dominate and be visible |
| `styles.css` | Replaced by `styles/tokens.css`, `base.css`, `components.css` |

## 7. Implementation Roadmap

Size: S, M, L relative to each other. Every phase ends with `vite build` passing and the demonstration script passing.

| Phase | Name | Size | Depends on |
|---|---|---|---|
| 0 | Baseline and safety net | S | Approval |
| 1 | Tokens and base styles | S | 0 |
| 2 | App shell and navigation | M | 1 |
| 3 | Shared components and responsive tables | M | 1 |
| 4 | Learner pages | M | 2, 3 |
| 5 | Verifier page | S | 2, 3 |
| 6 | Issuer pages | M | 2, 3 |
| 7 | Sign in, registration, dashboard, history | S | 2, 3 |
| 8 | Accessibility, device testing, documentation | M | 4–7 |

Phases 4–7 are independent of each other. If time is short, phases 0–3 alone fix the overflow and navigation problems on every page.

### Phase 0 — Baseline and safety net
- **Objective:** record current behaviour before any change.
- **Involved:** `prototype/e2e/`, a separate Compose project.
- **Changes:** run backend tests and the demonstration script on a **separate** stack (`docker compose -p skillproof-ui …` with other ports), so that no existing database is reset; save screenshots at 360, 768 and 1440 px; add a small overflow check for every route.
- **Acceptance:** demonstration path passes on the unchanged code; baseline screenshots saved outside the report folders; branch created (`feat/ui-refactor`).

### Phase 1 — Tokens and base styles
- **Objective:** apply the brand and type scale globally.
- **Involved:** new `src/styles/`, `main.jsx` import, `index.html` (favicon, `theme-color`).
- **Changes:** tokens, resets, typography, buttons, controls, badges, focus states.
- **Acceptance:** no literal colours outside `tokens.css`; all text pairs meet 4.5:1; no class used by the demonstration script removed (`.code`, `.badge.result`).

### Phase 2 — App shell and navigation
- **Objective:** responsive header, sidebar and drawer.
- **Involved:** `main.jsx`, new `AppShell`.
- **Changes:** menu button below 768 px; sticky sidebar above; skip-to-content link.
- **Acceptance:** same menu items and routes per role; `<nav aria-label="Main">` retained; Sign out remains a button inside `header`; drawer works by keyboard; menu button has `aria-expanded`.

### Phase 3 — Shared components and responsive tables
- **Objective:** remove duplication and fix overflow.
- **Involved:** `components/`, `ui.jsx`, `Field.jsx`.
- **Changes:** the components in §6.3.
- **Acceptance:** no horizontal overflow on any route at 320 px; tables keep `tbody` and correct screen-reader semantics in card layout; form values submitted are identical to the baseline.

### Phase 4 — Learner pages
- **Involved:** `Portfolio.jsx`, `Share.jsx`, `Shares.jsx`.
- **Changes:** §3.2.
- **Acceptance:** consent checkbox still unticked by default and required; Review and Confirm disabled under exactly the same conditions; withdrawal still asks for confirmation; share completes in the same number of steps (NFR-U1).

### Phase 5 — Verifier page
- **Involved:** `Verify.jsx`.
- **Acceptance:** all four results readable without colour; `UNVERIFIED` shows no details; a refused share leaves nothing on screen; result visible without manual scrolling at 360 × 740.

### Phase 6 — Issuer pages
- **Involved:** `Competencies.jsx`, `Issue.jsx`, `Credentials.jsx`.
- **Acceptance:** evidence file is still hashed locally and not uploaded (A-04); changing competency still clears the level; Back from confirmation keeps entered data; revoke needs a reason and an explicit confirmation (NFR-U6).

### Phase 7 — Sign in, registration, dashboard, history
- **Involved:** `SignIn.jsx`, `Register.jsx`, `Dashboard.jsx`, `History.jsx`.
- **Acceptance:** field errors still appear beside fields; dashboard links only to routes of the signed-in role; history filters send the same query string.

### Phase 8 — Verification and documentation
- **Involved:** whole application, `diagrams/`, report files.
- **Changes:** testing per §9; regenerate screenshots; update T5.7 and HANDOFF.
- **Acceptance:** checklist in §10 complete; report screenshots match the delivered interface.

## 8. Risk Assessment

| ID | Risk | Likelihood / Impact | Mitigation |
|---|---|---|---|
| R1 | The demonstration script depends on the DOM: `header button`, `nav`, `tbody`, `form`, `main`, `.code`, `.badge.result`, field IDs, and visible text | High / High | Treat these as a contract. If one must change, change the script in the same commit and say so |
| R2 | Replacing tables with `div` cards breaks tests and accessibility | Medium / High | Restyle real tables with CSS; add explicit ARIA table roles, since `display: block` can remove semantics |
| R3 | CSS `text-transform` changes what `innerText` returns, breaking text checks | Medium / Medium | Do not transform text that the script reads |
| R4 | Moving form markup drops a `name` or `id`; `FormData` then sends a different request | Medium / High | Keep every `name`, `id` and constraint attribute; compare request bodies with the baseline |
| R5 | Wrapping pages in new components remounts them and loses state in Issue or Share | Medium / High | Do not define components inside components; keep state where it is |
| R6 | Nesting the evidence form inside a new wrapper form | Low / High | Keep the current form boundaries |
| R7 | Drawer traps focus or hides navigation | Medium / Medium | Keyboard test; close on route change |
| R8 | Brand colours reduce readability | High / Medium | Follow §4.1 |
| R9 | Evidence file hashing uses `crypto.subtle`, which exists only on HTTPS or `localhost`. Testing on a phone over plain LAN HTTP would fail | High / Medium | Android: USB port forwarding (`adb reverse`). iOS: HTTPS tunnel approved by the team. Ports are bound to `127.0.0.1` today, so phones cannot reach the stack as configured |
| R10 | Native date, select and file controls differ on iOS and Android | High / Low | Keep native controls; test for width and height on both |
| R11 | Report wireframes and screenshots no longer match | High / Medium | Phase 8 updates them |

Third-party integrations: none in the frontend. Server-side validation and authorisation are untouched.

## 9. Testing Strategy

| Area | Method | Pass condition |
|---|---|---|
| Functional regression | `./mvnw test` in `backend/`; `npm run demo` in `e2e/` on a freshly seeded separate stack. Note that its 1000 px viewport exercises only the tablet layout | All steps pass, no page errors |
| Untested by the script | Manual: every validation error, evidence removal, Back from confirmations, empty states, 401 sign-out, cancel revoke, decline withdrawal | Same behaviour as baseline |
| Mobile navigation | Add a 360 px pass to the script: open drawer, visit each route | Passes |
| Responsive layout | Automated overflow check at 320, 360, 390, 768, 1024, 1440, 1920 px; landscape phone; 200 % zoom | No page or content overflow |
| Visual consistency | Screenshot review against baseline, all roles and states | Tokens used consistently |
| Android | Chrome on a physical device | Drawer, forms, date/select/file controls usable |
| iOS | Safari on a physical device or the Xcode simulator (needs macOS) | As above; no focus zoom; safe areas respected |
| Cross-browser | Latest two versions of Chrome, Edge, Firefox, Safari (NFR-O1) | No layout or function differences that matter |
| Accessibility | Keyboard-only pass; browser accessibility inspector or Lighthouse; screen reader spot check (TalkBack or VoiceOver) | WCAG 2.1 AA items in NFR-U3; four statuses distinguishable without colour |

An emulated viewport is not a substitute for a device. Any device or browser that is not available must be recorded as **not tested**.

## 10. Final Implementation Checklist

### Before starting
- [ ] Plan approved and questions below answered
- [ ] Task ID added to HANDOFF.md §4 and a plan section in `implementation-plans/` (CLAUDE.md §3)
- [ ] Branch created from a clean working tree
- [ ] Baseline tests and screenshots recorded

### Each phase
- [ ] No change to `api.js`, `useApi.js`, backend, routes or role menus
- [ ] All `name`, `id`, `required`, `maxLength`, `min`, `max`, `autoComplete` attributes preserved
- [ ] No new dependency
- [ ] No overflow at 320 px; targets at least 44 px; visible focus
- [ ] `npm run build` and demonstration script pass
- [ ] One commit per phase

### Before completion
- [ ] All routes checked for all four roles
- [ ] Android, iOS, Firefox and Safari results recorded, including anything not tested
- [ ] Screenshots regenerated; T5.7 and HANDOFF.md updated

### Open questions

| # | Question | Default if unanswered |
|---|---|---|
| Q1 | What is the real deadline? The nominal plan ends on 4 January 2027 (A-17). | Do phases 0–3, then 4–5 |
| Q2 | Are the derived colours in §4.2 (darker semantic colours, control border, off-white, divider) acceptable? | Yes, for accessibility |
| Q3 | Is there a logo or wordmark? | Text wordmark "SkillProof" |
| Q4 | Keep the native `window.confirm` for consent withdrawal, or build a styled dialog (needs a script change)? | Keep native |
| Q5 | T5.7 shows features that are not built: dashboard counters, portfolio filters, administrator organisation and user screens, notifications. Should they stay out? | Stay out; this is a UI task |
| Q6 | NFR-M1 asks for frontend feature folders. Reorganise during this work? | No; add only `components/` and `styles/` |

## Appendix — Behaviour observed but deliberately not changed

These need their own decision and are not part of a visual refactoring.

1. After a credential is issued, clicking **Issue credential** in the menu keeps the success screen, because the component is not remounted. The user must visit another page first.
2. Adding evidence with a file outside HTTPS/`localhost` throws an unhandled error (see R9).
3. Credential lists show `Active`, while the project statuses are `VALID`, `EXPIRED`, `REVOKED`, `UNVERIFIED`. The team should confirm that `Active` is an accepted display label.
4. "Today" in the date limits is computed in UTC, so shortly after local midnight it can be the previous day in Jordan.
5. Competency and evidence descriptions use one-line inputs. A multi-line field would allow line breaks into stored data, so it is left for approval.
6. Server field errors on Issue, Share, Competencies and Revoke are joined into one message rather than shown beside each field (NFR-U4).

## 11. Results (31 December 2026)

| Check | Result |
|---|---|
| Demonstration path (`demo.mjs`), fresh database | Passed |
| Requests sent by the screens | Same as before the redesign |
| Horizontal overflow, 320–1440 px | None (38 of 195 checks overflowed before) |
| Text contrast, control names, headings, unique IDs | Passed on every screen and state at 360, 768 and 1440 px |
| Keyboard, all screens at 360 and 1280 px | Every control reached with visible focus, after fixing date fields |
| Phone held sideways (740 × 320) | Menu scrolls to its last line |
| Chrome (headless) | Passed |
| Firefox 162 (headless, without touch imitation) | Passed |
| WebKitGTK 2.54 at 360, 768 and 1280 px | No overflow, menu and card taps work. This is Safari's engine, **not Safari** |
| Android phone, iPhone, Safari, Edge | **Not tested** |
| Screen reader | **Not tested**; only the browser's accessibility tree was inspected |
| Screen widths 1920 px and 200 % zoom | Not tested separately |

To try a phone: on Android, connect by USB and run `adb reverse tcp:8088 tcp:8088`, then open `http://localhost:8088`. An iPhone needs an HTTPS tunnel that the team approves (risk R9).

