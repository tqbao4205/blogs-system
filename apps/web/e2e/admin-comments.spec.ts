import { test, expect } from '@playwright/test';

test('Admin Comments E2E (UC-57): list, filter by status, and search', async ({ page }) => {
  await page.goto('/admin/login');
  await page.getByPlaceholder('you@example.com').fill('admin@blogs.local');
  await page.getByPlaceholder('••••••••').fill('Admin1234');
  await page.getByRole('button', { name: /sign in/i }).click();
  await page.waitForURL(/\/admin\/posts/);

  await page.getByRole('link', { name: 'Comments' }).click();
  await page.waitForURL(/\/admin\/comments/);
  await expect(page.getByRole('heading', { name: 'Comments' })).toBeVisible();

  await expect(page.getByRole('button', { name: 'Visible' })).toBeVisible();
  await expect(page.getByRole('button', { name: 'Hidden' })).toBeVisible();
  await expect(page.getByRole('button', { name: 'Deleted' })).toBeVisible();

  await page.getByRole('button', { name: 'Visible' }).click();
  await page.getByRole('button', { name: 'All', exact: true }).click();
  await page.getByPlaceholder('Search comments...').fill('tqbao');
  await page.getByRole('button', { name: /Reported/i }).click();
});
