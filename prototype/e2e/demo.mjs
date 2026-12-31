// Runs the demonstration path (project brief section 18) through the screens.
// Needs a freshly seeded database. Usage:
//   SEED_PASSWORD=... [BASE_URL=http://localhost:8088] [SHOTS=../../diagrams/manual] [PHONE=1] npm run demo
// PHONE=1 walks the same path on a phone-sized touch screen.
import puppeteer from 'puppeteer';
import { mkdirSync, mkdtempSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';

const password = process.env.SEED_PASSWORD;
if (!password) throw new Error('Set SEED_PASSWORD to the value in prototype/.env');
const base = process.env.BASE_URL || 'http://localhost:8088';
const shots = process.env.SHOTS;
if (shots) mkdirSync(shots, { recursive: true });
const evidence = join(mkdtempSync(join(tmpdir(), 'skillproof-')), 'evidence.txt');
writeFileSync(evidence, 'Synthetic evidence file\n');

// Set the size at launch: resizing later can leave the first screenshot tiled.
const phone = Boolean(process.env.PHONE);
const viewport = phone
  ? { width: 390, height: 844, deviceScaleFactor: 2, isMobile: true, hasTouch: true }
  : { width: 1000, height: 750 };
const browser = await puppeteer.launch({ defaultViewport: viewport });
const page = await browser.newPage();
const errors = [];
// No colour fades or slides, so that a screenshot never catches one halfway.
await page.emulateMediaFeatures([{ name: 'prefers-reduced-motion', value: 'reduce' }]);
page.on('pageerror', (e) => errors.push(e.message));
page.on('dialog', (d) => d.accept());

const see = (text) => page.waitForFunction(
  (t) => document.querySelector('#root').innerText.includes(t), { timeout: 15000 }, text);

async function click(text, scope = '#root') {
  const find = `[...document.querySelectorAll('${scope} button, ${scope} a')]`
    + `.find((n) => n.textContent.trim() === ${JSON.stringify(text)} && !n.disabled)`;
  await page.waitForFunction(find, { timeout: 15000 });
  await page.evaluate(`${find}.click()`);
}

async function pick(selector, label) {
  await page.waitForFunction(
    (s, l) => [...document.querySelectorAll(s + ' option')].some((o) => o.textContent.startsWith(l)),
    {}, selector, label);
  await page.select(selector, await page.$$eval(
    selector + ' option', (os, l) => os.find((o) => o.textContent.startsWith(l)).value, label));
}

let shotNumber = 0;
async function shot(name) {
  if (!shots) return;
  shotNumber += 1;
  const number = String(shotNumber).padStart(2, '0');
  // Move the pointer off the page, or the last thing clicked is pictured in its hover colour.
  await page.mouse.move(0, 0);
  // Chrome can tile its very first capture: take one, throw it away and let the page settle.
  if (shotNumber === 1) await page.screenshot({ fullPage: true });
  await new Promise((resolve) => setTimeout(resolve, 500));
  // A picture of a scrolled page would show the sticky menu halfway down.
  await page.evaluate(() => window.scrollTo(0, 0));
  const height = await page.evaluate(() => document.documentElement.scrollHeight);
  // Chrome sometimes returns only the window; the height is in the PNG header, so check and retry.
  for (let attempt = 1; ; attempt += 1) {
    const image = await page.screenshot({ path: join(shots, `m-${number}-${name}.png`), fullPage: true });
    if (Buffer.from(image).readUInt32BE(20) >= height * (viewport.deviceScaleFactor || 1)) return;
    if (attempt === 5) throw new Error(`Screenshot ${name} is shorter than the page`);
    await new Promise((resolve) => setTimeout(resolve, 300));
  }
}

async function signOut() {
  if (await page.$('header button')) {
    await click('Sign out', 'header');
    await see('Register as verifier');
  }
}

async function as(who) {
  await signOut();
  await page.goto(base + '/sign-in');
  await page.type('#email', who + '@example.test');
  await page.type('#password', password);
  await page.click('button[type=submit]');
  await see('Welcome,');
}

const step = (text) => console.log('ok ' + text);

async function run() {
  await page.goto(base + '/sign-in');
  await see('Register as verifier');
  await shot('sign-in');
  await click('Register as verifier');
  await see('Organisation');
  await page.type('#fullName', 'Verifier Test 03');
  await page.type('#organisationName', 'Example Employer 03');
  await page.type('#email', 'verifier03@example.test');
  await page.type('#password', password);
  await shot('register-verifier');
  await click('Create account');
  await see('Account created');
  step('verifier registered');

  await as('staff01');
  await shot('issuer-dashboard');
  await click('Competencies', 'nav');
  await see('Database Design');
  await page.type('#title', 'Version Control');
  await page.type('#description', 'Uses git in a team.');
  await page.type('#evidenceCriteria', 'A repository');
  await click('Save');
  await see('Version Control');
  await shot('competencies');
  step('competency created');

  await click('Issue credential', 'nav');
  await see('No evidence added yet');
  await pick('#learnerId', 'Learner Test 01');
  await pick('#competencyId', 'Version Control');
  await pick('#levelId', 'Intermediate');
  await page.type('#evidence #title', 'Team repository');
  await page.type('#evidence #description', 'Synthetic evidence');
  await page.type('#evidence #assessor', 'Staff Test 01');
  await page.$eval('#evidence #date', (n) => { n.value = '2026-12-20'; });
  await (await page.$('#file')).uploadFile(evidence);
  await click('Add evidence');
  await see('Team repository');
  await shot('issue-credential');
  await click('Review and confirm');
  await see('Confirm issuance');
  await shot('confirm-issuance');
  await click('Issue credential', 'main');
  await see('Credential issued');
  await shot('credential-issued');
  step('credential issued with evidence');

  await as('learner01');
  await click('My portfolio', 'nav');
  await see('Version Control');
  await shot('portfolio');
  await click('Version Control', 'tbody');
  await see('View JSON');
  await shot('credential-detail');
  await page.click('summary');
  await see('credentialStatus');
  step('learner sees portfolio and JSON view');

  await click('Share', 'nav');
  await page.waitForSelector('input[type=checkbox]');
  await page.click('input[type=checkbox]');
  await page.type('#search', 'Verifier Test 01');
  await click('Search');
  await page.waitForSelector('input[type=radio]');
  await page.click('input[type=radio]');
  await page.type('#purpose', 'Application for a junior developer post');
  await shot('share');
  await click('Review');
  await see('Review and consent');
  await page.click('input[type=checkbox]');
  await shot('consent');
  await click('Confirm share');
  await see('Share code:');
  await shot('share-code');
  step('shared with consent');

  await as('verifier01');
  await click('Received shares', 'nav');
  await see('Application for a junior');
  await click('Open', 'tbody');
  await click('Verify');
  await see('✔ VALID');
  await shot('verify-valid');
  step('verified VALID');
  await page.type('#identifier', 'not-a-real-identifier');
  await click('Check');
  await see('? UNVERIFIED');
  await shot('verify-unverified');
  step('unknown identifier is UNVERIFIED');

  await as('staff01');
  await click('Credentials', 'nav');
  await see('Learner Test 01');
  await shot('credentials');
  await click('Revoke', 'tbody');
  await see('This cannot be undone');
  await pick('#reason', 'Issued in error');
  await shot('revoke');
  await click('Revoke', 'form');
  await see('Credential revoked.');
  await see('✖ Revoked');
  step('revoked');

  await as('verifier01');
  await click('Received shares', 'nav');
  await see('Application for a junior');
  await click('Open', 'tbody');
  await click('Verify');
  await see('✖ REVOKED');
  await shot('verify-revoked');
  step('verified REVOKED');

  await as('learner01');
  await click('My shares', 'nav');
  await see('Application for a junior');
  const code = await page.$eval('.code', (n) => n.textContent.trim());
  await shot('my-shares');
  await click('Withdraw consent');
  await see('Consent withdrawn.');
  await shot('consent-withdrawn');
  step('consent withdrawn');

  await as('verifier01');
  await click('Received shares', 'nav');
  await see('withdrawn');
  await page.type('#code', code);
  await click('Open', 'form');
  await page.waitForSelector('[role=alert]');
  if (await page.$('.badge.result')) throw new Error('A result is still shown after withdrawal');
  await shot('access-refused');
  step('access refused after withdrawal');

  await as('admin01');
  await click('Audit history', 'nav');
  for (const event of ['CREDENTIAL_ISSUED', 'CONSENT_GRANTED', 'VERIFICATION_PERFORMED',
    'CREDENTIAL_REVOKED', 'CONSENT_WITHDRAWN', 'ACCESS_DENIED']) {
    await see(event);
  }
  await shot('audit-history');
  step('audit history is complete');

  // Screens the path above does not stop on. Added at the end so that earlier numbers stay the same.
  await click('Dashboard', 'nav');
  await see('Welcome,');
  await shot('admin-dashboard');
  await as('learner01');
  await shot('learner-dashboard');
  await click('My portfolio', 'nav');
  await see('Revoked');
  await shot('portfolio-revoked');
  await as('verifier01');
  await shot('verifier-dashboard');
  if (phone) {
    await page.click('.menu-button');
    await page.waitForSelector('.sidebar.open');
    await shot('phone-menu');
  }

  if (errors.length) throw new Error('Page errors: ' + errors.join(' | '));
  console.log('Demonstration path passed.');
}

try {
  await run();
} finally {
  await browser.close();
}
