// Basic accessibility checks that can be verified without extra tooling.
const { test, expect } = require('@playwright/test');
const { login } = require('./helpers');

test.describe('Accessibility basics', () => {
  test('A11Y-01 the document declares a language and a viewport', async ({ page }) => {
    await page.goto('auth/login');
    await expect(page.locator('html')).toHaveAttribute('lang', 'en');
    await expect(page.locator('meta[name="viewport"]')).toHaveCount(1);
  });

  test('A11Y-02 every page has exactly one level-1 heading and images carry alt text', async ({ page }) => {
    await login(page, 'admin');
    for (const url of ['admin/', 'admin/tenders', 'admin/empanelment', 'account']) {
      await page.goto(url);
      await expect(page.locator('h1'), url).toHaveCount(1);
      const missingAlt = await page.locator('img:not([alt])').count();
      expect(missingAlt, url).toBe(0);
    }
  });

  test('A11Y-03 the current page is announced in the navigation', async ({ page }) => {
    await login(page, 'admin');
    await page.goto('admin/audit');
    await expect(page.locator('.nav-link[aria-current="page"]')).toHaveText('Audit log');
  });

  test('A11Y-05 every form control has a programmatic label', async ({ page }) => {
    const unlabelled = () => page.locator('input:not([type=hidden]), select, textarea').evaluateAll(
      (els) => els.filter((e) => !(e.labels && e.labels.length) && !e.getAttribute('aria-label')).map((e) => e.name || e.type));
    await page.goto('auth/register');
    expect(await unlabelled(), 'auth/register').toEqual([]);
    await login(page, 'admin');
    for (const url of ['admin/tenders/new', 'admin/tenders', 'admin/notices', 'admin/empanelment', 'account']) {
      await page.goto(url);
      expect(await unlabelled(), url).toEqual([]);
    }
  });

  test('SEC-01 user-entered text is shown as text, never run as HTML', async ({ page }) => {
    const payload = '<img src=x onerror="window.__xss=1">Evil Co';
    await page.goto('auth/register');
    await page.fill('[name=fullName]', payload);
    await page.fill('[name=company]', payload);
    await page.fill('[name=email]', `xss${Date.now()}@example.test`);
    await page.fill('[name=password]', 'Passw0rd!x');
    await page.click('button[type=submit]');
    await login(page, 'admin');
    await page.goto('admin/suppliers');
    await expect(page.getByText(payload).first()).toBeVisible();
    expect(await page.evaluate(() => window.__xss)).toBeUndefined();
    await page.goto('admin/empanelment');
    expect(await page.evaluate(() => window.__xss)).toBeUndefined();
  });

  test('A11Y-04 the menu button is labelled and keyboard operable', async ({ page }) => {
    await page.setViewportSize({ width: 390, height: 844 });
    await login(page, 'supplier');
    const toggle = page.locator('.nav-toggle');
    await expect(toggle).toHaveAttribute('aria-label', 'Toggle navigation');
    await toggle.focus();
    await page.keyboard.press('Enter');
    await expect(toggle).toHaveAttribute('aria-expanded', 'true');
  });
});
