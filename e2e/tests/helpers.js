// Shared helpers for the TenderNova end-to-end suite.
const { expect } = require('@playwright/test');

/** Seeded demo accounts (mock data created by DataSeeder). */
const cred = (name, fallback) => process.env[name] || fallback;

const ACCOUNTS = {
  admin: { email: 'admin@tendernova.test', password: cred('E2E_ADMIN_PASSWORD', 'Admin@123'), home: /\/admin\/$/, desk: 'Administration' },
  evaluator: { email: 'evaluator1@tendernova.test', password: cred('E2E_EVALUATOR_PASSWORD', 'Eval@123'), home: /\/evaluator\/$/, desk: 'Evaluation desk' },
  supplier: { email: 'acme@supplier.test', password: cred('E2E_SUPPLIER_PASSWORD', 'Supplier@123'), home: /\/supplier\/$/, desk: 'Supplier portal' },
  scheduler: { email: 'scheduler@tendernova.test', password: cred('E2E_SCHEDULER_PASSWORD', 'Sched@123'), home: /\/scheduler\/$/, desk: 'Deadline service' },
};

async function loginAs(page, email, password) {
  await page.goto('auth/login');
  await page.fill('input[name="email"]', email);
  await page.fill('input[name="password"]', password);
  await Promise.all([page.waitForURL((u) => !u.pathname.endsWith('/auth/login')), page.click('button[type="submit"]')]);
}

async function login(page, role) {
  const a = ACCOUNTS[role];
  await loginAs(page, a.email, a.password);
  await expect(page).toHaveURL(a.home);
}

async function logout(page) {
  await page.goto('auth/logout');
  await expect(page).toHaveURL(/\/auth\/login/);
}

function uniqueEmail(prefix = 'e2e') {
  return `${prefix}.${Date.now().toString(36)}${Math.random().toString(36).slice(2, 6)}@supplier.test`;
}

/** The page must never scroll sideways: wide content has to scroll inside its own card. */
async function expectNoHorizontalOverflow(page) {
  const { scrollWidth, clientWidth } = await page.evaluate(() => ({
    scrollWidth: document.documentElement.scrollWidth,
    clientWidth: document.documentElement.clientWidth,
  }));
  expect(scrollWidth, `page is ${scrollWidth}px wide in a ${clientWidth}px viewport`).toBeLessThanOrEqual(clientWidth + 1);
}

/** Text of the flash banner shown after a redirect. */
function flash(page) {
  return page.locator('.flash');
}

module.exports = { ACCOUNTS, login, loginAs, logout, uniqueEmail, expectNoHorizontalOverflow, flash };
