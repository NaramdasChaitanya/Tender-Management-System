// Browser tests for the generated example pages (dist/). Run `npm run build` first (test:browser does).
import { defineConfig } from '@playwright/test';

export default defineConfig({
  testDir: './tests/browser',
  fullyParallel: true,
  reporter: [['list']],
  use: { channel: process.env.NV_BROWSER_CHANNEL || 'msedge', headless: true },
});
