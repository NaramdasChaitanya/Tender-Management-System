// End-to-end tests for the TenderNova portal.
// Runs against a deployed app (default http://localhost:8080/tendernova/) using the locally installed
// Microsoft Edge, so no browser download is needed. Start the app first: scripts\run.ps1 -Reset
const { defineConfig } = require('@playwright/test');

const baseURL = process.env.TN_BASE_URL || 'http://localhost:8080/tendernova/';
const channel = process.env.TN_BROWSER_CHANNEL || 'msedge';

module.exports = defineConfig({
  testDir: './tests',
  // The suite mutates shared seeded data (bids, tenders, accounts), so it runs in one worker, in order.
  fullyParallel: false,
  workers: 1,
  timeout: 30_000,
  expect: { timeout: 5_000 },
  retries: 0,
  reporter: [['list'], ['html', { outputFolder: 'playwright-report', open: 'never' }]],
  use: {
    baseURL,
    channel,
    headless: true,
    screenshot: 'only-on-failure',
    trace: 'retain-on-failure',
  },
  projects: [
    { name: 'desktop', use: { viewport: { width: 1440, height: 900 } }, testIgnore: /responsive\.spec/ },
    { name: 'responsive', testMatch: /responsive\.spec/ },
  ],
});
