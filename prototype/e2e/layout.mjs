// Layout and request check for the screens. Every /api call is answered here with synthetic data,
// so no database is read or written and the screenshots can be compared between changes.
//   [BASE_URL=http://localhost:8088] [SHOTS=shots/name] npm run layout
// Fails on page errors, a misbehaving phone menu, horizontal overflow, text contrast below 4.5:1,
// unnamed controls, broken headings, or when the requests sent differ from expected-requests.json.
import puppeteer from 'puppeteer';
import { existsSync, mkdirSync, mkdtempSync, readFileSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';

const base = process.env.BASE_URL || 'http://localhost:8088';
const shots = process.env.SHOTS;
if (shots) mkdirSync(shots, { recursive: true });
const WIDTHS = [320, 360, 768, 1024, 1440];
const SHOT_WIDTHS = [360, 768, 1440];
const NOW = Date.parse('2026-12-31T10:00:00Z');
const evidenceFile = join(mkdtempSync(join(tmpdir(), 'skillproof-')), 'evidence.txt');
writeFileSync(evidenceFile, 'Synthetic evidence file\n');

// Long values on purpose: they are what breaks a narrow screen.
const ID = '0c619714-326a-4bf4-8ef2-20aa7fa964e';
const credential = (n, state, competency) => ({
  id: ID + n, competency, learner: 'Learner Test 01', issuer: 'Computing Department (synthetic)',
  level: 'Intermediate', issuedOn: '2026-12-20', validFrom: '2026-12-20', validUntil: n === 2 ? '2026-12-30' : null, state,
});
const CREDENTIALS = [
  credential(1, 'ACTIVE', 'Database Design and Normalisation'),
  credential(2, 'EXPIRED', 'Version Control'),
  credential(3, 'REVOKED', 'Requirements Engineering'),
];
const LEVELS = [{ id: 'l1', name: 'Foundation' }, { id: 'l2', name: 'Intermediate' }, { id: 'l3', name: 'Advanced' }];
const DETAILS = {
  learner: 'Learner Test 01', competency: 'Database Design and Normalisation', level: 'Intermediate',
  issuer: 'Computing Department (synthetic)', validFrom: '2026-12-20', validUntil: null,
};
const SHARE = {
  id: 'g1', verifier: 'Verifier Test 01', verifierOrganisation: 'Example Employer 01', learner: 'Learner Test 01',
  status: 'ACTIVE', endDate: '2027-01-30', shareCode: 'ABCD2345EFGH',
  purpose: 'Application for a junior developer post', credentials: [{ competency: 'Database Design and Normalisation' }],
  accesses: [{ time: '2026-12-31T09:00:00Z', event: 'SHARE_ACCESSED' }],
};
const EVENTS = ['VERIFICATION_PERFORMED', 'CONSENT_GRANTED', 'ACCESS_DENIED'].map((action, i) => ({
  id: i + 1, time: '2026-12-31T09:00:00Z', actor: 'Verifier Test 01', action,
  target: 'VERIFICATION: b231a33b-4f23-42b4-a22e-86e4cc3f87bb',
}));

function answer(role, method, path, url, body, empty) {
  const ok = (data) => ({ status: 200, data });
  if (path === '/auth/sign-in') return { status: 401, data: { message: 'Invalid e-mail or password' } };
  if (path === '/auth/register-verifier') {
    return { status: 400, data: { message: 'Check the form', fields: { email: 'This e-mail is already registered' } } };
  }
  if (path === '/dashboard') return ok({ role, fullName: 'Learner Test 01' });
  if (method === 'GET' && empty && ['/competencies', '/credentials', '/portfolio', '/shares', '/history'].includes(path)) return ok([]);
  if (path === '/competencies') {
    return ok(method === 'GET' ? [{ id: 'c1', title: 'Database Design and Normalisation', category: 'Computing', version: 1, levels: LEVELS }] : {});
  }
  if (path === '/issuance/options') {
    return ok({
      learners: [{ id: 'u1', name: 'Learner Test 01', studentNumber: 'SYN-0001' }],
      competencies: [{ id: 'c1', title: 'Database Design and Normalisation', levels: LEVELS }],
    });
  }
  if (path === '/credentials/preview') {
    return ok({ learner: 'Learner Test 01', competency: 'Database Design and Normalisation', competencyVersion: 1, level: 'Intermediate', issuer: 'Computing Department (synthetic)' });
  }
  if (path === '/credentials') return ok(method === 'GET' ? CREDENTIALS : {});
  if (path.endsWith('/revocation')) return ok(method === 'GET' ? [{ value: 'ISSUED_IN_ERROR', label: 'Issued in error' }] : {});
  if (path === '/portfolio') return ok(CREDENTIALS);
  if (path.startsWith('/portfolio/')) {
    return ok({
      credential: CREDENTIALS[0], competencyDescription: 'Designs a normalised relational schema from requirements.',
      evidence: [{ type: 'Project', title: 'Library system schema', date: '2026-12-20', assessor: 'Staff Test 01' }],
      history: ['Issued on 2026-12-20 by Computing Department (synthetic)'],
      json: { id: 'urn:uuid:' + ID + 1, integrityHash: 'a'.repeat(64), credentialStatus: 'ACTIVE' },
    });
  }
  if (path === '/verifiers') return ok([{ id: 'v1', name: 'Verifier Test 01', organisation: 'Example Employer 01', email: 'verifier01@example.test' }]);
  if (path === '/shares/review') {
    return ok({ credentials: ['Database Design and Normalisation'], verifier: 'Verifier Test 01', purpose: SHARE.purpose, visibleFields: ['Learner name', 'Competency', 'Level', 'Issuer', 'Validity dates', 'Status'], endDate: '2027-01-30' });
  }
  if (path === '/shares') return ok(method === 'GET' ? [SHARE, { ...SHARE, id: 'g2', status: 'WITHDRAWN', accesses: [] }] : { shareCode: SHARE.shareCode });
  if (path.endsWith('/withdraw')) return ok({});
  if (path.startsWith('/verification/shares/')) {
    if (path.endsWith('REFUSED')) return { status: 403, data: { message: 'Access denied' } };
    return ok({ grantId: 'g1', credentials: [{ id: ID + 1, competency: 'Database Design and Normalisation' }] });
  }
  if (path === '/verification/checks') {
    const result = ['EXPIRED', 'REVOKED', 'UNVERIFIED'].find((r) => r === body.identifier.toUpperCase()) || 'VALID';
    return ok({ result, checkedAt: '2026-12-31T10:00:00Z', details: result === 'UNVERIFIED' ? null : DETAILS });
  }
  if (path === '/history') return ok(EVENTS);
  return { status: 404, data: { message: 'No mock for ' + path } };
}

// BROWSER=firefox uses the installed Firefox (FIREFOX_PATH if it is not /usr/bin/firefox).
const firefox = process.env.BROWSER === 'firefox';
const browser = await puppeteer.launch(firefox
  ? { browser: 'firefox', executablePath: process.env.FIREFOX_PATH || '/usr/bin/firefox' }
  : {});
// Runs in the page. Returns what breaks WCAG 2.1 AA among the things that can be measured here.
function audit() {
  const problems = [];
  const rgb = (value) => (value.match(/[\d.]+/g) || []).map(Number);
  const light = (c) => c.slice(0, 3).map((v) => v / 255)
    .map((v) => (v <= 0.04045 ? v / 12.92 : ((v + 0.055) / 1.055) ** 2.4))
    .reduce((sum, v, i) => sum + v * [0.2126, 0.7152, 0.0722][i], 0);
  const background = (node) => {
    for (let n = node; n; n = n.parentElement) {
      const c = rgb(getComputedStyle(n).backgroundColor);
      if (c.length && c[3] !== 0) return c;
    }
    return [255, 255, 255];
  };
  const shown = (n) => {
    const box = n.getBoundingClientRect();
    return box.width > 1 && box.height > 1 && box.right > 0 && box.bottom > 0 && getComputedStyle(n).visibility !== 'hidden'
      && !n.closest('[inert]') && !(n.closest('thead') && n.closest('thead').getBoundingClientRect().width <= 1);
  };
  for (const n of document.querySelectorAll('#root *, #root')) {
    const text = [...n.childNodes].filter((c) => c.nodeType === 3).map((c) => c.textContent).join('').trim();
    // Disabled controls are exempt from the contrast rule.
    if (!text || !shown(n) || n.closest(':disabled')) continue;
    const style = getComputedStyle(n);
    const [a, b] = [light(rgb(style.color)), light(background(n))].sort((x, y) => y - x);
    const ratio = (a + 0.05) / (b + 0.05);
    const size = parseFloat(style.fontSize);
    const needed = size >= 24 || (size >= 18.66 && Number(style.fontWeight) >= 700) ? 3 : 4.5;
    if (ratio < needed) problems.push(`contrast ${ratio.toFixed(2)} for "${text.slice(0, 30)}"`);
  }
  for (const n of document.querySelectorAll('input, select, button, a, summary')) {
    const name = n.getAttribute('aria-label') || n.textContent.trim() || [...(n.labels || [])].map((l) => l.textContent).join('').trim();
    if (!name) problems.push('control without a name: ' + n.outerHTML.slice(0, 60));
  }
  const ids = [...document.querySelectorAll('[id]')].map((n) => n.id);
  for (const id of new Set(ids.filter((id, i) => ids.indexOf(id) !== i))) problems.push('duplicate id ' + id);
  const levels = [...document.querySelectorAll('h1, h2, h3, h4')].map((h) => Number(h.tagName[1]));
  if (levels.filter((l) => l === 1).length !== 1) problems.push('page does not have exactly one h1');
  if (levels.some((l, i) => i && l > levels[i - 1] + 1)) problems.push('heading level skipped: ' + levels.join(' '));
  return problems;
}

const rows = [];
const errors = [];
const requests = {};

async function flow(name, role, width, run, { empty = false } = {}) {
  const context = await browser.createBrowserContext();
  const page = await context.newPage();
  // Firefox cannot imitate a touch screen; it is checked at the same widths without one.
  const touch = !firefox && width < 1024;
  await page.setViewport({ width, height: 740, isMobile: touch, hasTouch: touch });
  await page.emulateTimezone('UTC');
  await page.evaluateOnNewDocument((now, session) => {
    const RealDate = Date;
    window.Date = class extends RealDate {
      constructor(...args) { super(...(args.length ? args : [now])); }
      static now() { return now; }
    };
    // The blank page a tab starts on has no storage in Firefox.
    if (session && location.protocol.startsWith('http')) sessionStorage.setItem('skillproof.session', session);
  }, NOW, role && JSON.stringify({ role, fullName: 'Learner Test 01', token: 'mock' }));

  const sent = [];
  await page.setRequestInterception(true);
  page.on('request', async (request) => {
    const url = new URL(request.url());
    if (!url.pathname.startsWith('/api/')) return request.continue();
    const path = url.pathname.slice(4);
    const method = request.method();
    // fetchPostData, because Firefox does not give the body directly.
    const text = request.hasPostData() ? await request.fetchPostData() : undefined;
    const body = text ? JSON.parse(text) : undefined;
    if (method !== 'GET' || url.search) sent.push({ method, path: path + url.search, ...(body && { body }) });
    const { status, data } = answer(role, method, path, url, body, empty);
    if (status === 404) errors.push(`${name}: ${data.message}`);
    request.respond({ status, contentType: 'application/json', body: JSON.stringify(data) });
  });
  page.on('pageerror', (e) => errors.push(`${name} at ${width}: ${e.message}`));
  let accept = true;
  page.on('dialog', (dialog) => (accept ? dialog.accept() : dialog.dismiss()));

  const see = (text) => page.waitForFunction(
    (t) => document.querySelector('#root').innerText.includes(t), { timeout: 10000 }, text);
  const go = async (route, text) => {
    await page.goto(base + route, { waitUntil: 'networkidle0' });
    await see(text);
  };
  const click = async (text, scope = '#root') => {
    const find = `[...document.querySelectorAll('${scope} button, ${scope} a, ${scope} summary')]`
      + `.find((n) => n.textContent.trim() === ${JSON.stringify(text)} && !n.disabled)`;
    await page.waitForFunction(find, { timeout: 10000 });
    await page.evaluate(`${find}.click()`);
  };
  const state = async (label) => {
    await page.waitForNetworkIdle({ idleTime: 100 });
    const m = await page.evaluate(() => {
      const root = document.documentElement;
      const main = document.querySelector('main');
      const small = [...document.querySelectorAll('button, a, input, select, summary')].filter((n) => {
        const target = n.type === 'checkbox' || n.type === 'radio' ? n.closest('label') || n : n;
        const { height } = target.getBoundingClientRect();
        return height > 0 && height < 44;
      }).length;
      return { page: root.scrollWidth - root.clientWidth, main: main ? main.scrollWidth - main.clientWidth : 0, small };
    });
    rows.push({ state: `${name}/${label}`, width, overflow: Math.max(m.page, m.main), small: m.small });
    if (SHOT_WIDTHS.includes(width)) {
      for (const problem of await page.evaluate(audit)) errors.push(`${name}/${label} at ${width}: ${problem}`);
    }
    if (shots && SHOT_WIDTHS.includes(width)) {
      await page.screenshot({ path: join(shots, `${name}-${label}-${width}.png`), fullPage: true });
    }
  };

  const onScreen = async (selector) => {
    try {
      await page.waitForFunction((s) => {
        const box = document.querySelector(s).getBoundingClientRect();
        // Something taller than the screen only has to start in its upper half.
        return box.top >= 0 && (box.bottom <= innerHeight + 1 || (box.height > innerHeight && box.top < innerHeight / 2));
      }, { timeout: 3000 }, selector);
    } catch {
      throw new Error(selector + ' is not on screen without scrolling');
    }
  };
  try {
    await run({ page, go, see, click, state, onScreen, confirmWith: (value) => { accept = value; } });
  } catch (e) {
    errors.push(`${name} at ${width}: ${e.message}`);
  }
  if (width === WIDTHS.at(-1)) requests[name] = sent;
  await context.close();
}

const FLOWS = [
  ['signed-out', null, async ({ page, go, see, click, state }) => {
    await go('/sign-in', 'Register as verifier');
    await state('sign-in');
    await page.type('#email', 'learner01@example.test');
    await page.type('#password', 'not-a-password1');
    await click('Sign in', 'form');
    await see('Invalid e-mail or password');
    await state('sign-in-error');
    await click('Register as verifier');
    await see('Organisation');
    await state('register');
    await page.type('#fullName', 'Verifier Test 03');
    await page.type('#organisationName', 'Example Employer 03');
    await page.type('#email', 'verifier03@example.test');
    await page.type('#password', 'not-a-password1');
    await click('Create account');
    await see('already registered');
    await state('register-error');
  }],
  ['issuer', 'ISSUER_STAFF', async ({ page, go, see, click, state, onScreen }) => {
    await go('/', 'Welcome,');
    await state('dashboard');
    await go('/competencies', 'Computing');
    await state('competencies');
    await page.type('#title', 'Version Control');
    await page.type('#description', 'Uses git in a team.');
    await page.type('#evidenceCriteria', 'A repository');
    await click('Save');
    await page.waitForFunction(() => document.querySelector('#title').value === '');
    await go('/issue', 'No evidence added yet');
    await state('issue-empty');
    await page.select('#learnerId', 'u1');
    await page.select('#competencyId', 'c1');
    await page.select('#levelId', 'l2');
    await page.type('#evidence #title', 'Team repository');
    await page.type('#evidence #description', 'Synthetic evidence');
    await page.type('#evidence #assessor', 'Staff Test 01');
    await page.$eval('#evidence #date', (n) => { n.value = '2026-12-20'; });
    await page.type('#evidence #referenceUrl', 'https://example.test/repo');
    await (await page.$('#file')).uploadFile(evidenceFile);
    await click('Add evidence');
    await see('Team repository');
    await state('issue-filled');
    await click('Review and confirm');
    await see('Confirm issuance');
    await state('issue-confirm');
    await click('Back');
    await see('Team repository');
    await click('Review and confirm');
    await see('Confirm issuance');
    await click('Issue credential', 'main');
    await see('Credential issued');
    await state('issue-done');
    await go('/credentials', 'Version Control');
    await state('credentials');
    const focused = async (what, condition) => {
      try {
        await page.waitForFunction(condition, { timeout: 3000 });
      } catch {
        throw new Error('Revocation: ' + what);
      }
    };
    await click('Revoke', 'tbody');
    await focused('the confirmation did not take focus', () => document.activeElement.matches('.panel.warning'));
    await click('Cancel');
    await focused('Cancel did not return focus', () => document.activeElement.matches('tbody button'));
    await click('Revoke', 'tbody');
    await see('This cannot be undone');
    await onScreen('.panel.warning');
    await state('revoke');
    await page.select('#reason', 'ISSUED_IN_ERROR');
    await page.type('#comment', 'Synthetic comment');
    await click('Revoke', 'form');
    await see('Credential revoked.');
    await onScreen('.notice');
    await state('revoked');
    await go('/history', 'CONSENT_GRANTED');
    await state('history');
  }],
  ['learner', 'LEARNER', async ({ page, go, see, click, state, confirmWith }) => {
    await go('/', 'Welcome,');
    await state('dashboard');
    await go('/portfolio', 'Version Control');
    await state('portfolio');
    await click('Database Design and Normalisation', 'tbody');
    await see('View JSON');
    await state('credential');
    await click('View JSON');
    await see('integrityHash');
    await state('credential-json');
    await go('/share', 'Version Control');
    await state('share-empty');
    await page.click('input[type=checkbox]');
    await page.type('#search', 'Verifier');
    await click('Search');
    await page.waitForSelector('input[type=radio]');
    await page.click('input[type=radio]');
    await page.type('#purpose', 'Application for a junior developer post');
    await state('share-filled');
    await click('Review');
    await see('Review and consent');
    await state('consent');
    await page.click('input[type=checkbox]');
    await click('Confirm share');
    await see('Share code:');
    await state('share-code');
    await go('/shares', 'Application for a junior');
    await state('shares');
    confirmWith(false);
    await click('Withdraw consent');
    confirmWith(true);
    await click('Withdraw consent');
    await see('Consent withdrawn.');
    await state('withdrawn');
    await go('/history', 'CONSENT_GRANTED');
    await page.select('#action', 'CONSENT_GRANTED');
    await page.$eval('#from', (n) => { n.value = '2026-12-01'; });
    await page.$eval('#to', (n) => { n.value = '2026-12-31'; });
    await click('Filter');
    await state('history');
  }],
  ['verifier', 'VERIFIER', async ({ page, go, see, click, state, onScreen }) => {
    await go('/', 'Welcome,');
    await state('dashboard');
    await go('/received', 'Application for a junior');
    await state('received');
    await click('Open', 'tbody');
    await see('Shared credentials');
    await onScreen('.opened');
    await state('opened');
    await click('Verify');
    await see('✔ VALID');
    await onScreen('.outcome');
    await state('valid');
    for (const result of ['EXPIRED', 'REVOKED', 'UNVERIFIED']) {
      await page.$eval('#identifier', (n) => n.select());
      await page.type('#identifier', result.toLowerCase());
      await click('Check');
      await see(' ' + result);
      await onScreen('.outcome');
      await state(result.toLowerCase());
    }
    await page.type('#code', 'REFUSED');
    await click('Open', 'form');
    await see('Access denied');
    await onScreen('[role=alert]');
    if (await page.$('.opened, .badge.result')) throw new Error('A share is still shown after a refusal');
    await state('refused');
  }],
  ['admin', 'ADMIN', async ({ go, state }) => {
    await go('/', 'Welcome,');
    await state('dashboard');
    await go('/history', 'CONSENT_GRANTED');
    await state('history');
  }],
];

const EMPTY = [
  ['empty-issuer', 'ISSUER_STAFF', async ({ go, state }) => {
    await go('/credentials', 'No credentials issued yet.');
    await state('credentials');
  }],
  ['empty-learner', 'LEARNER', async ({ go, state }) => {
    await go('/portfolio', 'No credentials yet.');
    await state('portfolio');
    await go('/shares', 'You have not shared anything yet.');
    await state('shares');
    await go('/history', 'No events.');
    await state('history');
  }],
];

// The phone menu: opens, holds focus, closes, and reaches every screen of the role.
const MENUS = {
  ISSUER_STAFF: ['/', '/competencies', '/issue', '/credentials', '/history'],
  LEARNER: ['/', '/portfolio', '/share', '/shares', '/history'],
  VERIFIER: ['/', '/received'],
  ADMIN: ['/', '/history'],
};
const menuFlow = (routes) => async ({ page, go, state }) => {
  const expect = async (what, condition) => {
    try {
      await page.waitForFunction(condition, { timeout: 3000 });
    } catch {
      throw new Error('Phone menu: ' + what + ' ' + JSON.stringify(await page.evaluate(() => [location.pathname,
        document.querySelector('.menu-button')?.getAttribute('aria-expanded'), document.activeElement.className,
        Boolean(document.querySelector('main[inert]'))])));
    }
  };
  const open = async () => {
    await page.click('.menu-button');
    await expect('did not open', () => document.querySelector('.menu-button').getAttribute('aria-expanded') === 'true'
      && document.activeElement.matches('.drawer-close') && document.querySelector('main').hasAttribute('inert'));
  };
  const closed = () => expect('did not close and return focus', () => !document.querySelector('.sidebar.open')
    && document.activeElement.matches('.menu-button') && !document.querySelector('main').hasAttribute('inert')
    && document.body.style.overflow === ''
    && getComputedStyle(document.querySelector('.sidebar')).visibility === 'hidden');

  await go('/', 'Welcome,');
  // Without the slide animation, so that taps do not land on a moving drawer.
  await page.addStyleTag({ content: '* { transition: none !important; }' });
  const shortcuts = await page.$$eval('.shortcuts a', (links) => links.map((a) => a.getAttribute('href')));
  if (shortcuts.join() !== routes.slice(1).join()) throw new Error('Dashboard shortcuts lead to ' + shortcuts.join());
  const listed = await page.$$eval('nav a', (links) => links.map((a) => a.getAttribute('href')));
  if (listed.join() !== routes.join()) throw new Error('Phone menu lists ' + listed.join());
  await open();
  await state('open');
  await page.keyboard.press('Escape');
  await closed();
  await open();
  await page.click('.drawer-close');
  await closed();
  await open();
  await page.mouse.click(page.viewport().width - 5, 400);
  await closed();
  for (const route of [...routes.slice(1), '/', '/']) {
    await open();
    await page.click(`nav a[href="${route}"]`);
    await closed();
    await expect('did not reach ' + route, `location.pathname === '${route}'`);
  }
  await open();
  await page.setViewport({ width: 1024, height: 740 });
  await expect('stayed open on a wide screen', () => !document.querySelector('.sidebar.open')
    && !document.querySelector('main').hasAttribute('inert'));
};

for (const width of [320, 360]) {
  for (const [role, routes] of Object.entries(MENUS)) {
    await flow('menu-' + role.toLowerCase(), role, width, menuFlow(routes));
  }
}

for (const width of WIDTHS) {
  for (const [name, role, run] of FLOWS) await flow(name, role, width, run);
  for (const [name, role, run] of EMPTY) await flow(name, role, width, run, { empty: true });
  console.log('checked ' + width + ' px');
}
await browser.close();

console.log('\nHorizontal overflow in px by width, then controls under 44 px at 360 px');
console.log('state'.padEnd(34) + WIDTHS.map((w) => String(w).padStart(6)).join('') + '  small');
for (const name of [...new Set(rows.map((r) => r.state))]) {
  const at = (w) => rows.find((r) => r.state === name && r.width === w);
  console.log(name.padEnd(34) + WIDTHS.map((w) => String(at(w)?.overflow ?? '-').padStart(6)).join('')
    + String(at(360)?.small ?? '-').padStart(7));
}
const overflowing = rows.filter((r) => r.overflow > 0).length;
console.log(`\n${rows.length} checks, ${overflowing} with horizontal overflow`);

mkdirSync(new URL('./shots', import.meta.url), { recursive: true });
const expectedPath = new URL('./expected-requests.json', import.meta.url);
const actual = JSON.stringify(requests, null, 2) + '\n';
if (errors.length) {
  console.error('\nErrors:\n' + errors.join('\n'));
  process.exitCode = 1;
} else if (!existsSync(expectedPath)) {
  writeFileSync(expectedPath, actual);
  console.log('Recorded expected-requests.json');
} else if (readFileSync(expectedPath, 'utf8') !== actual) {
  console.error('Requests differ from expected-requests.json');
  writeFileSync(new URL('./shots/actual-requests.json', import.meta.url), actual);
  process.exitCode = 1;
} else {
  console.log('Requests match expected-requests.json');
}
if (overflowing) process.exitCode = 1;
