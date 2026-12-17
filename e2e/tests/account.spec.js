// Registration (UC-01) and account management (UC-20) through the browser.
const { test, expect } = require('@playwright/test');
const { loginAs, logout, uniqueEmail, flash } = require('./helpers');

test.describe('Registration and account', () => {
  test('ACC-01 a new supplier registers, is pending, edits the profile and changes the password', async ({ page }) => {
    const email = uniqueEmail();

    // Register
    await page.goto('auth/register');
    await page.fill('input[name="fullName"]', 'E2E Tester');
    await page.fill('input[name="company"]', 'E2E Works Ltd');
    await page.fill('input[name="email"]', email);
    await page.fill('input[name="password"]', 'E2e@12345');
    await page.fill('input[name="categories"]', 'Construction');
    await page.click('button:has-text("Create account")');
    await expect(page).toHaveURL(/\/auth\/login/);
    await expect(flash(page)).toContainText('pending');

    // New suppliers are pending and cannot bid
    await loginAs(page, email, 'E2e@12345');
    await page.goto('supplier/empanelment');
    await expect(page.locator('.badge').first()).toHaveText('PENDING');

    // Profile: values containing HTML are shown as text, never rendered
    await page.click('.nav-link:has-text("My account")');
    await expect(page.locator('.nav-link.active')).toHaveText('My account');
    await page.fill('input[name="fullName"]', 'E2E Renamed');
    await page.fill('input[name="company"]', '<b>Bold</b> Works');
    await page.click('button:has-text("Save profile")');
    await expect(flash(page)).toHaveText('Profile updated.');
    await expect(page.locator('input[name="company"]')).toHaveValue('<b>Bold</b> Works');
    await expect(page.locator('.sidebar-foot .who')).toHaveText('E2E Renamed');

    // Password: wrong current password, mismatch, then success
    await page.fill('input[name="currentPassword"]', 'wrong-password');
    await page.fill('input[name="newPassword"]', 'E2e@67890');
    await page.fill('input[name="confirmPassword"]', 'E2e@67890');
    await page.click('button:has-text("Change password")');
    await expect(flash(page)).toHaveText('Current password is incorrect.');

    await page.fill('input[name="currentPassword"]', 'E2e@12345');
    await page.fill('input[name="newPassword"]', 'E2e@67890');
    await page.fill('input[name="confirmPassword"]', 'Different@1');
    await page.click('button:has-text("Change password")');
    await expect(flash(page)).toContainText('do not match');

    await page.fill('input[name="currentPassword"]', 'E2e@12345');
    await page.fill('input[name="newPassword"]', 'E2e@67890');
    await page.fill('input[name="confirmPassword"]', 'E2e@67890');
    await page.click('button:has-text("Change password")');
    await expect(flash(page)).toHaveText('Password changed.');

    // Old password no longer works; new one does
    await logout(page);
    await page.fill('#email', email);
    await page.fill('#password', 'E2e@12345');
    await page.click('button[type="submit"]');
    await expect(page.locator('.err')).toBeVisible();
    await loginAs(page, email, 'E2e@67890');
    await expect(page).toHaveURL(/\/supplier\/$/);
  });

  test('ACC-02 registration rejects a duplicate email', async ({ page }) => {
    await page.goto('auth/register');
    await page.fill('input[name="fullName"]', 'Dup');
    await page.fill('input[name="company"]', 'Dup Ltd');
    await page.fill('input[name="email"]', 'acme@supplier.test');
    await page.fill('input[name="password"]', 'Dup@12345');
    await page.click('button:has-text("Create account")');
    await expect(page.locator('.err')).toContainText('already exists');
  });
});
