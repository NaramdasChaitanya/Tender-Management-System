// Evaluator, administrator and scheduler use cases through the browser.
const { test, expect } = require('@playwright/test');
const { login, flash } = require('./helpers');

test.describe('Evaluator', () => {
  test.beforeEach(async ({ page }) => { await login(page, 'evaluator'); });

  test('EVAL-01 evaluation queue lists tenders and opens a bid board', async ({ page }) => {
    await expect(page.getByRole('heading', { name: 'Tenders under evaluation' })).toBeVisible();
    const board = page.locator('a[href*="evaluator/tender?id="]').first();
    await expect(board).toBeVisible();
    await board.click();
    await expect(page).toHaveURL(/evaluator\/tender\?id=\d+/);
    await expect(page.locator('table').first()).toBeVisible();
    await expect(page.locator('.nav-link.active')).toHaveText('Evaluation queue');
  });

  test('EVAL-02 comparison report ranks bids by weighted score', async ({ page }) => {
    const link = page.locator('a[href*="evaluator/compare?tenderId="]').first();
    if (await link.count()) { await link.click(); } else { await page.goto('evaluator/compare?tenderId=5'); }
    await expect(page.getByRole('heading', { name: 'Live ranking' })).toBeVisible();
    const scores = await page.locator('table').last().locator('tbody tr td:nth-child(5)').allTextContents();
    const numbers = scores.map((s) => Number(s.trim())).filter((n) => !Number.isNaN(n));
    expect(numbers).toEqual([...numbers].sort((a, b) => b - a));
  });

  test('EVAL-03 empanelment register is read-only for evaluators', async ({ page }) => {
    await page.click('.nav-link:has-text("Empanelment")');
    await expect(page.getByRole('heading', { name: 'Empanelment register' })).toBeVisible();
    await expect(page.locator('.nav-link.active')).toHaveCount(1);
    await expect(page.locator('.nav-link.active')).toHaveText('Empanelment');
    await expect(page.locator('form[action*="empanelment/review"]')).toHaveCount(0);
    await page.selectOption('select[name="status"]', 'APPROVED');
    await expect(page).toHaveURL(/status=APPROVED/);
    for (const badge of await page.locator('tbody .badge').allTextContents()) expect(badge).toBe('APPROVED');
  });
});

test.describe('Administrator', () => {
  test.beforeEach(async ({ page }) => { await login(page, 'admin'); });

  test('ADM-01 dashboard shows eight stat tiles and recent activity', async ({ page }) => {
    await expect(page.locator('.stat')).toHaveCount(8);
    await expect(page.getByRole('heading', { name: 'Recent audit trail' })).toBeVisible();
  });

  test('ADM-02 create a draft tender, then publish it', async ({ page }) => {
    const title = `E2E Survey ${Date.now()}`;
    await page.goto('admin/tenders/new');
    await page.fill('input[name="title"]', title);
    await page.fill('input[name="category"]', 'Construction');
    await page.fill('input[name="location"]', 'Test City');
    const deadline = new Date(Date.now() + 7 * 864e5);
    const pad = (n) => String(n).padStart(2, '0');
    await page.fill('input[name="deadline"]',
      `${deadline.getFullYear()}-${pad(deadline.getMonth() + 1)}-${pad(deadline.getDate())}T12:00`);
    await page.fill('input[name="estimatedValue"]', '1000000');
    await page.fill('textarea[name="description"]', 'Created by the end-to-end suite.');
    await page.click('button:has-text("Create draft")');
    // Creation returns to the tender register with a confirmation and the new draft listed.
    await expect(page).toHaveURL(/\/admin\/tenders$/);
    await expect(flash(page)).toContainText('Tender created as draft');
    const row = page.locator('tbody tr', { hasText: title });
    await expect(row).toContainText('DRAFT');

    await row.locator('a[href*="tenders/view"]').click();
    await expect(page.locator('.topbar h1, .card h2').first()).toBeVisible();
    await page.click('button:has-text("Publish tender")');
    await expect(flash(page)).toBeVisible();
    await expect(page.locator('body')).toContainText('PUBLISHED');
  });

  test('ADM-03 supplier, empanelment, awards, notices, audit and jobs pages render', async ({ page }) => {
    const pages = [
      ['admin/suppliers', 'Suppliers'], ['admin/empanelment', 'Empanelment'], ['admin/awards', 'Awards'],
      ['admin/notices', 'Notices'], ['admin/audit', 'Audit log'], ['admin/jobs', 'Deadline jobs'],
    ];
    for (const [url, nav] of pages) {
      await page.goto(url);
      await expect(page.locator('.nav-link.active'), url).toHaveText(nav);
      await expect(page.locator('.card').first(), url).toBeVisible();
    }
  });

  test('ADM-04 publish a notice', async ({ page }) => {
    const text = `E2E notice ${Date.now()}`;
    await page.goto('admin/notices');
    const form = page.locator('form[action*="notices/create"]');
    await form.locator('input[type="text"], input:not([type])').first().fill(text);
    const area = form.locator('textarea');
    if (await area.count()) await area.fill('Posted by the end-to-end suite.');
    await form.locator('button[type="submit"]').click();
    await expect(flash(page)).toBeVisible();
    await expect(page.locator('body')).toContainText(text);
  });
});

test.describe('Scheduler', () => {
  test('SCH-01 the deadline service can run due jobs on demand', async ({ page }) => {
    await login(page, 'scheduler');
    await expect(page.locator('body')).toContainText('Deadline service');
    await page.locator('form[action*="scheduler/run"] button').click();
    await expect(flash(page)).toBeVisible();
  });
});
