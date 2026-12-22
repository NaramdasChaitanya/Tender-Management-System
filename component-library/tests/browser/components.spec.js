// Renders the generated pages in a real browser and checks layout, behaviour and accessibility basics.
import { test, expect } from '@playwright/test';
import { pathToFileURL, fileURLToPath } from 'node:url';
import { join, dirname } from 'node:path';

const dist = join(dirname(fileURLToPath(import.meta.url)), '..', '..', 'dist');
const url = (page) => pathToFileURL(join(dist, page)).href;
const PAGES = ['index.html', 'dashboard.html', 'list.html', 'form.html', 'login.html'];
const VIEWPORTS = { phone: { width: 390, height: 844 }, tablet: { width: 768, height: 1024 }, desktop: { width: 1440, height: 900 } };

async function noOverflow(page) {
  const { sw, cw } = await page.evaluate(() => ({ sw: document.documentElement.scrollWidth, cw: document.documentElement.clientWidth }));
  expect(sw, `page is ${sw}px wide in a ${cw}px viewport`).toBeLessThanOrEqual(cw + 1);
}

test.describe('Rendering', () => {
  for (const p of PAGES) {
    test(`UI-01 ${p} loads its CSS and has no console errors`, async ({ page }) => {
      const errors = [];
      page.on('console', (m) => m.type() === 'error' && errors.push(m.text()));
      page.on('pageerror', (e) => errors.push(e.message));
      await page.goto(url(p));
      // tokens.css applied → body uses the theme background
      await expect(page.locator('body')).toHaveCSS('background-color', 'rgb(243, 246, 245)');
      await expect(page.locator('h1')).toHaveCount(1);
      expect(errors).toEqual([]);
    });
  }

  test('UI-02 the gallery shows every component section', async ({ page }) => {
    await page.goto(url('index.html'));
    for (const id of ['Logo', 'Button', 'Badge', 'Alert', 'StatGrid', 'DataTable', 'Field', 'KeyValue', 'Avatar', 'EmptyState', 'Icon']) {
      await expect(page.locator(`section#${id}`), id).toBeVisible();
    }
  });
});

for (const [name, viewport] of Object.entries(VIEWPORTS)) {
  test.describe(`Responsive · ${name}`, () => {
    test.use({ viewport });

    test(`UI-03 no page scrolls sideways on ${name}`, async ({ page }) => {
      for (const p of PAGES) { await page.goto(url(p)); await noOverflow(page); }
    });

    test(`UI-04 stat grid column count on ${name}`, async ({ page }) => {
      await page.goto(url('dashboard.html'));
      const cols = await page.locator('.nv-grid--4 .nv-stat').evaluateAll(
        (els) => new Set(els.map((e) => Math.round(e.getBoundingClientRect().left))).size);
      expect(cols).toBe(viewport.width > 1100 ? 4 : 2);
    });

    test(`UI-05 navigation on ${name}`, async ({ page }) => {
      await page.goto(url('dashboard.html'));
      const toggle = page.locator('[data-nv-nav-toggle]');
      const nav = page.locator('.nv-nav');
      if (viewport.width <= 900) {
        await expect(nav).toBeHidden();
        await toggle.click();
        await expect(nav).toBeVisible();
        await expect(toggle).toHaveAttribute('aria-expanded', 'true');
        await page.keyboard.press('Escape');
        await expect(nav).toBeHidden();
        await expect(toggle).toBeFocused();
      } else {
        await expect(toggle).toBeHidden();
        await expect(nav).toBeVisible();
      }
    });
  });
}

test.describe('Behaviour and accessibility', () => {
  test('UI-06 dismissible alerts are removed on click', async ({ page }) => {
    await page.goto(url('index.html'));
    const alerts = page.locator('section#Alert .nv-alert');
    await expect(alerts).toHaveCount(4);
    await alerts.nth(2).locator('[data-nv-dismiss]').click();
    await expect(alerts).toHaveCount(3);
  });

  test('UI-07 the active navigation item is marked and unique', async ({ page }) => {
    await page.goto(url('list.html'));
    await expect(page.locator('.nv-nav__link.is-active')).toHaveCount(1);
    await expect(page.locator('.nv-nav__link[aria-current="page"]')).toHaveText('Tenders');
  });

  test('UI-08 every form control has a programmatic label', async ({ page }) => {
    for (const p of ['form.html', 'login.html', 'index.html']) {
      await page.goto(url(p));
      const unlabelled = await page.locator('input:not([type=hidden]), select, textarea').evaluateAll(
        (els) => els.filter((e) => !(e.labels && e.labels.length)).map((e) => e.name));
      expect(unlabelled, p).toEqual([]);
    }
  });

  test('UI-09 wide tables scroll inside a keyboard-focusable region on phones', async ({ page }) => {
    await page.setViewportSize({ width: 390, height: 844 });
    await page.goto(url('list.html'));
    const wrap = page.locator('.nv-table-wrap').first();
    await expect(wrap).toHaveAttribute('tabindex', '0');
    const scrolls = await wrap.evaluate((el) => el.scrollWidth > el.clientWidth);
    expect(scrolls).toBe(true);
    await wrap.focus();
    await page.keyboard.press('ArrowRight');
    await expect.poll(() => wrap.evaluate((el) => el.scrollLeft)).toBeGreaterThan(0);
  });

  test('UI-10 error fields expose their message to assistive technology', async ({ page }) => {
    await page.goto(url('form.html'));
    const input = page.locator('input[name="min"]');
    await expect(input).toHaveAttribute('aria-invalid', 'true');
    const described = await input.getAttribute('aria-describedby');
    await expect(page.locator(`#${described}`)).toHaveText('Must be lower than the maximum bid.');
  });

  test('UI-11 screenshots of the templates', async ({ page }, info) => {
    for (const p of ['dashboard.html', 'login.html']) {
      for (const [name, vp] of Object.entries(VIEWPORTS)) {
        await page.setViewportSize(vp);
        await page.goto(url(p));
        await expect(page.locator('h1')).toBeVisible();
        await page.screenshot({ path: info.outputPath(`${name}-${p.replace('.html', '')}.png`), fullPage: true });
      }
    }
  });
});
