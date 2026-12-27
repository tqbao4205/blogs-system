import { test, expect } from '@playwright/test';

const GATEWAY = 'http://localhost:8000';

test('Ghost Parity E2E: SEO feeds, Search ⌘K, Portal modal, Read Next, and Admin Settings accent color', async ({ page, request }) => {
  // 1. SEO & RSS endpoints return 200 with valid content
  const sitemapRes = await request.get(`${GATEWAY}/api/v1/seo/sitemap.xml`);
  expect(sitemapRes.status()).toBe(200);
  expect(await sitemapRes.text()).toContain('<urlset');

  const robotsRes = await request.get(`${GATEWAY}/api/v1/seo/robots.txt`);
  expect(robotsRes.status()).toBe(200);
  expect(await robotsRes.text()).toContain('Sitemap:');

  const rssRes = await request.get(`${GATEWAY}/api/v1/seo/rss.xml`);
  expect(rssRes.status()).toBe(200);
  expect(await rssRes.text()).toContain('<rss version="2.0">');

  // 2. Public home: Ghost Portal modal & ⌘K Search modal
  await page.goto('/');
  await page.getByRole('button', { name: 'Open subscribe portal' }).click();
  await expect(page.getByRole('dialog', { name: 'Subscribe portal' })).toBeVisible();
  await page.keyboard.press('Escape');
  await expect(page.getByRole('dialog', { name: 'Subscribe portal' })).toBeHidden();

  await page.getByRole('button', { name: 'Open search' }).click();
  await expect(page.getByRole('dialog', { name: 'Search posts and tags' })).toBeVisible();
  await page.keyboard.press('Escape');

  // 3. PostDetail shows Read Next section
  await page.locator('a[href^="/posts/"]').first().click();
  await expect(page.getByRole('heading', { name: 'Read Next' })).toBeVisible();

  // 4. Admin updates Site Title & Accent Color -> reflected on homepage, then restores default
  await page.goto('/admin/login');
  await page.getByPlaceholder('you@example.com').fill('admin@blogs.local');
  await page.getByPlaceholder('••••••••').fill('Admin1234');
  await page.getByRole('button', { name: /sign in/i }).click();
  await expect(page).toHaveURL(/\/admin\/posts/, { timeout: 15_000 });

  await page.getByRole('link', { name: 'Settings' }).click();
  await expect(page).toHaveURL(/\/admin\/settings/);

  // Branding tab: set Ghost Pink #FF1A75
  await page.getByRole('button', { name: 'Design & Branding' }).click();
  await page.getByRole('button', { name: 'Ghost Pink' }).click();
  await page.getByRole('button', { name: 'Save Branding' }).click();
  await expect(page.getByText('Site settings saved.')).toBeVisible();

  await page.goto('/');
  await expect
    .poll(async () =>
      page.evaluate(() =>
        getComputedStyle(document.documentElement).getPropertyValue('--ghost-accent').trim().toUpperCase()
      )
    )
    .toBe('#FF1A75');

  // Restore Obsidian default so the workspace stays clean
  await page.goto('/admin/settings');
  await page.getByRole('button', { name: 'Design & Branding' }).click();
  await page.getByRole('button', { name: 'Obsidian' }).click();
  await page.getByRole('button', { name: 'Save Branding' }).click();
  await expect(page.getByText('Site settings saved.')).toBeVisible();
});
