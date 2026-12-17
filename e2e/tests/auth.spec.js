// UC-02 Authenticate request: sign-in, sign-out and role-based access.
const { test, expect } = require('@playwright/test');
const { ACCOUNTS, login, loginAs, logout } = require('./helpers');

test.describe('Authentication', () => {
  test('AUTH-01 sign-in page shows the brand, form and demo accounts', async ({ page }) => {
    await page.goto('auth/login');
    await expect(page).toHaveTitle(/Sign in · TenderNova/);
    await expect(page.locator('.hero-brand')).toContainText('TenderNova');
    await expect(page.locator('.hero-brand img')).toHaveAttribute('src', /logo-mark\.svg$/);
    await expect(page.getByRole('heading', { level: 1, name: 'Sign in' })).toBeVisible();
    await expect(page.locator('.demo')).toHaveCount(4);
    await expect(page.locator('link[rel="icon"]')).toHaveAttribute('href', /favicon\.svg$/);
  });

  test('AUTH-02 clicking a demo account fills the form', async ({ page }) => {
    await page.goto('auth/login');
    await page.locator('.demo', { hasText: 'evaluator1@tendernova.test' }).click();
    await expect(page.locator('#email')).toHaveValue('evaluator1@tendernova.test');
    await expect(page.locator('#password')).toHaveValue('Eval@123');
  });

  test('AUTH-03 a wrong password is rejected and the user stays on sign-in', async ({ page }) => {
    await page.goto('auth/login');
    await page.fill('#email', ACCOUNTS.admin.email);
    await page.fill('#password', 'not-the-password');
    await page.click('button[type="submit"]');
    await expect(page).toHaveURL(/\/auth\/login/);
    await expect(page.locator('.err')).toBeVisible();
    await expect(page.locator('.sidebar')).toHaveCount(0);
  });

  for (const role of Object.keys(ACCOUNTS)) {
    test(`AUTH-04 ${role} lands on their own workspace`, async ({ page }) => {
      await login(page, role);
      await expect(page.locator('.desk')).toHaveText(ACCOUNTS[role].desk);
      await expect(page.locator('.sidebar-foot .role')).toHaveText(role === 'admin' ? 'ADMIN' : role.toUpperCase());
    });
  }

  test('AUTH-05 signing out ends the session', async ({ page }) => {
    await login(page, 'supplier');
    await logout(page);
    await page.goto('supplier/bids');
    await expect(page).toHaveURL(/\/auth\/login/);
  });

  test('AUTH-06 anonymous visitors are sent to sign-in from every protected area', async ({ page }) => {
    for (const path of ['admin/', 'supplier/', 'evaluator/', 'scheduler/', 'account']) {
      await page.goto(path);
      await expect(page, path).toHaveURL(/\/auth\/login/);
    }
  });

  test('AUTH-07 a supplier cannot open the administration area', async ({ page }) => {
    await login(page, 'supplier');
    await page.goto('admin/tenders');
    await expect(page).toHaveURL(/\/supplier\/$/);
    await expect(page.locator('.flash.error')).toContainText('not available for your role');
  });

  test('AUTH-08 an evaluator cannot open the supplier portal', async ({ page }) => {
    await loginAs(page, ACCOUNTS.evaluator.email, ACCOUNTS.evaluator.password);
    await page.goto('supplier/tenders');
    await expect(page).toHaveURL(/\/evaluator\/$/);
  });
});
