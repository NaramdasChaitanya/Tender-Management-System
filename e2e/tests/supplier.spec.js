// Supplier use cases: browse tenders, download documents, submit / revise / withdraw a sealed bid,
// bid history, award result and empanelment status.
const path = require('path');
const fs = require('fs');
const os = require('os');
const { test, expect } = require('@playwright/test');
const { login, flash } = require('./helpers');

test.describe('Supplier portal', () => {
  test.beforeEach(async ({ page }) => { await login(page, 'supplier'); });

  test('SUP-01 dashboard shows stats, empanelment and open tenders', async ({ page }) => {
    await expect(page.locator('.topbar h1')).toHaveText('Supplier dashboard');
    await expect(page.locator('.stat')).toHaveCount(4);
    await expect(page.locator('.stat .n.text')).toHaveText('APPROVED');
    await expect(page.locator('.nav-link.active')).toHaveText('Dashboard');
  });

  test('SUP-02 browse tenders lists published tenders and opens a detail page', async ({ page }) => {
    await page.click('.nav-link:has-text("Browse tenders")');
    await expect(page.locator('.nav-link.active')).toHaveText('Browse tenders');
    const rows = page.locator('table tbody tr');
    await expect(rows.first()).toBeVisible();
    await page.locator('a[href*="supplier/tender?id="]').first().click();
    await expect(page.getByRole('heading', { name: 'Tender documents' })).toBeVisible();
    await expect(page.getByRole('heading', { name: 'Eligibility criteria' })).toBeVisible();
    // The detail page belongs to the "Browse tenders" section of the navigation.
    await expect(page.locator('.nav-link.active')).toHaveText('Browse tenders');
  });

  test('SUP-03 a tender document can be downloaded', async ({ page }) => {
    await page.goto('supplier/tenders');
    const ids = await page.locator('a[href*="supplier/tender?id="]').evaluateAll((as) => as.map((a) => a.href));
    for (const href of ids) {
      await page.goto(href);
      const link = page.locator('a[href*="documents/download"]').first();
      if (await link.count()) {
        const [download] = await Promise.all([page.waitForEvent('download'), link.click()]);
        expect(download.suggestedFilename()).toMatch(/\.\w+$/);
        return;
      }
    }
    test.skip(true, 'no published tender has a document');
  });

  test('SUP-04 sealed bid lifecycle: submit, revise, withdraw', async ({ page }) => {
    // Find a published tender this supplier has not bid on yet.
    await page.goto('supplier/tenders');
    const hrefs = await page.locator('a[href*="supplier/tender?id="]').evaluateAll((as) => as.map((a) => a.href));
    let target = null;
    for (const href of hrefs) {
      await page.goto(href);
      if (await page.locator('a.btn', { hasText: 'Submit sealed bid' }).count()) { target = href; break; }
    }
    test.skip(!target, 'every open tender already has a bid from this supplier (reset the data: run.ps1 -Reset)');

    const proposal = path.join(os.tmpdir(), `tn-e2e-proposal-${Date.now()}.txt`);
    fs.writeFileSync(proposal, 'Technical and financial proposal (E2E test)');

    // Submit
    await page.click('a.btn:has-text("Submit sealed bid")');
    await expect(page.locator('.topbar h1')).toHaveText('Submit sealed bid');
    await expect(page.locator('.nav-link.active')).toHaveText('My bids');
    await page.setInputFiles('input[name="documents"]', proposal);
    await page.click('button:has-text("Submit sealed bid")');
    await expect(flash(page)).toBeVisible();
    const ownBid = page.locator('.card', { has: page.getByRole('heading', { name: 'Your bid' }) }).locator('.kv');
    await page.goto(target);
    await expect(ownBid).toContainText('SUBMITTED');
    // The owner sees their own amount (others see SEALED until the deadline).
    await expect(ownBid.locator('div').nth(5)).toHaveText(/\d/);

    // Revise
    await page.click('a:has-text("Edit bid")');
    const amount = page.locator('input[name="amount"]');
    const current = Number(await amount.inputValue());
    await amount.fill(String(current + 1000));
    await page.click('button:has-text("Save revision")');
    await expect(flash(page)).toBeVisible();
    await page.goto(target);
    await expect(ownBid.locator('div').nth(7)).toHaveText('2'); // "Revision" value

    // Withdraw from bid history
    await page.goto('supplier/bids');
    const row = page.locator('tbody tr', { has: page.locator('button:has-text("Withdraw")') }).first();
    await row.locator('button:has-text("Withdraw")').click();
    await expect(flash(page)).toBeVisible();
    await page.goto(target);
    await expect(ownBid).toContainText('WITHDRAWN');
    fs.rmSync(proposal, { force: true });
  });

  test('SUP-05 bid history, award result and empanelment pages render', async ({ page }) => {
    await page.goto('supplier/bids');
    await expect(page.getByRole('heading', { name: 'Bid history', exact: true })).toBeVisible();
    await page.goto('supplier/awards');
    await expect(page.locator('.nav-link.active')).toHaveText('Award result');
    await page.goto('supplier/empanelment');
    await expect(page.locator('.badge').first()).toHaveText('APPROVED');
    await page.goto('supplier/notifications');
    await expect(page.locator('.nav-link.active')).toHaveText('Notifications');
  });
});
