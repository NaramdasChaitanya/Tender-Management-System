// Responsive layout: phone, tablet and desktop. Every page must fit its viewport without sideways
// scrolling; on narrow screens the navigation collapses behind a menu button.
const { test, expect } = require('@playwright/test');
const { login, expectNoHorizontalOverflow } = require('./helpers');

const VIEWPORTS = {
  phone: { width: 390, height: 844 },
  tablet: { width: 768, height: 1024 },
  laptop: { width: 1280, height: 800 },
};

const PAGES = {
  public: ['auth/login', 'auth/register'],
  admin: ['admin/', 'admin/tenders', 'admin/tenders/new', 'admin/suppliers', 'admin/empanelment', 'admin/awards',
    'admin/notices', 'admin/audit', 'admin/jobs', 'account'],
  supplier: ['supplier/', 'supplier/tenders', 'supplier/bids', 'supplier/awards', 'supplier/empanelment',
    'supplier/notifications', 'account'],
  evaluator: ['evaluator/', 'evaluator/compare?tenderId=5', 'evaluator/empanelment'],
  scheduler: ['scheduler/'],
};

for (const [device, viewport] of Object.entries(VIEWPORTS)) {
  test.describe(`${device} ${viewport.width}x${viewport.height}`, () => {
    test.use({ viewport });

    test(`RESP-01 public pages fit the ${device} screen`, async ({ page }) => {
      for (const url of PAGES.public) {
        await page.goto(url);
        await expectNoHorizontalOverflow(page);
        await expect(page.locator('.auth-card')).toBeVisible();
      }
    });

    for (const role of ['admin', 'supplier', 'evaluator', 'scheduler']) {
      test(`RESP-02 ${role} pages fit the ${device} screen`, async ({ page }) => {
        await login(page, role);
        for (const url of PAGES[role]) {
          await page.goto(url);
          await expect(page.locator('.topbar h1'), url).toBeVisible();
          await expectNoHorizontalOverflow(page);
        }
      });
    }

    test(`RESP-03 navigation behaves correctly on ${device}`, async ({ page }) => {
      await login(page, 'admin');
      const toggle = page.locator('.nav-toggle');
      const nav = page.locator('#main-nav');
      if (viewport.width <= 900) {
        await expect(toggle).toBeVisible();
        await expect(nav).toBeHidden();
        await expect(toggle).toHaveAttribute('aria-expanded', 'false');
        await toggle.click();
        await expect(nav).toBeVisible();
        await expect(toggle).toHaveAttribute('aria-expanded', 'true');
        await expect(page.locator('.nav-link.active')).toHaveText('Dashboard');
        await page.keyboard.press('Escape');
        await expect(nav).toBeHidden();
        // A link in the opened menu navigates normally.
        await toggle.click();
        await page.click('.nav-link:has-text("Tenders")');
        await expect(page).toHaveURL(/\/admin\/tenders$/);
      } else {
        await expect(toggle).toBeHidden();
        await expect(nav).toBeVisible();
        await expect(page.locator('.sidebar')).toHaveCSS('position', 'sticky');
      }
    });

    test(`RESP-04 wide tables scroll inside their card on ${device}`, async ({ page }) => {
      await login(page, 'admin');
      await page.goto('admin/empanelment');
      await expectNoHorizontalOverflow(page);
      const card = page.locator('.card').first();
      const { cardOverflow, tableWider } = await card.evaluate((el) => ({
        cardOverflow: getComputedStyle(el).overflowX,
        tableWider: el.querySelector('table').scrollWidth > el.clientWidth,
      }));
      if (tableWider) expect(['auto', 'scroll']).toContain(cardOverflow);
    });

    test(`RESP-05 stat tiles use the expected number of columns on ${device}`, async ({ page }) => {
      await login(page, 'admin');
      const lefts = await page.locator('.grid.g4').first().locator('.stat').evaluateAll(
        (els) => [...new Set(els.map((e) => Math.round(e.getBoundingClientRect().left)))]);
      const expected = viewport.width > 1100 ? 4 : 2;
      expect(lefts.length).toBe(expected);
    });

    test(`RESP-06 screenshot of the ${device} dashboard`, async ({ page }, info) => {
      await login(page, 'supplier');
      await page.screenshot({ path: info.outputPath(`${device}-supplier-dashboard.png`), fullPage: true });
      await page.goto('auth/logout');
      await page.screenshot({ path: info.outputPath(`${device}-login.png`), fullPage: true });
    });
  });
}
