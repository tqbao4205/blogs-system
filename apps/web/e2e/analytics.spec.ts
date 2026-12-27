import { test, expect } from '@playwright/test';

test('Analytics E2E (UC-69 & UC-70): track post view and display Admin Analytics dashboard', async ({ page }) => {
  // 1. Reader opens first post -> triggers POST /api/v1/analytics/posts/{id}/view (204)
  await page.goto('/');
  const viewPromise = page.waitForResponse(
    (res) => res.url().includes('/api/v1/analytics/posts/') && res.url().endsWith('/view') && res.request().method() === 'POST'
  );
  await page.locator('a[href^="/posts/"]').first().click();
  const viewRes = await viewPromise;
  expect(viewRes.status()).toBe(204);

  // 2. Admin visits /admin/analytics -> verifies KPIs, chart, and range filter
  await page.goto('/admin/login');
  await page.getByPlaceholder('you@example.com').fill('admin@blogs.local');
  await page.getByPlaceholder('••••••••').fill('Admin1234');
  await page.getByRole('button', { name: /sign in/i }).click();
  await expect(page).toHaveURL(/\/admin\/posts/, { timeout: 15_000 });

  await page.goto('/admin');
  await expect(page).toHaveURL(/\/admin\/analytics/);
  await expect(page.getByRole('heading', { name: 'Analytics' })).toBeVisible();
  await expect(page.getByText('Views in range')).toBeVisible();
  await expect(page.getByText('Daily Post Views')).toBeVisible();
  await expect(page.getByText('Top 5 Posts')).toBeVisible();
  await expect(page.getByText('Recent Comments')).toBeVisible();
  await expect(page.getByRole('button', { name: 'Export CSV' })).toBeVisible();
  await expect(page.getByRole('button', { name: /Live \(30s\)/i })).toBeVisible();
  await expect(page.getByRole('heading', { name: 'Latest Newsletter Campaigns' })).toBeVisible();

  await page.getByRole('button', { name: 'Last 7 days' }).click();
  await expect(page.getByText(/\(7 days · Peak/)).toBeVisible();
  await expect(page.locator('.recharts-responsive-container')).toBeVisible();

  await page.getByRole('button', { name: 'Bar' }).click();
  await expect(page.locator('.recharts-bar-rectangles')).toBeVisible();

  await page.getByRole('button', { name: 'Line' }).click();
  await expect(page.locator('.recharts-area-curve')).toBeVisible();
});
