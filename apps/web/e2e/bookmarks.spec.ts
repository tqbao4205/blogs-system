import { test, expect } from '@playwright/test';

test('Bookmarks E2E: save, view in /bookmarks, and remove', async ({ page }) => {
  // 1. Login as admin (has bookmark:write permission or standard user permissions)
  await page.goto('/admin/login');
  await page.getByPlaceholder('you@example.com').fill('admin@blogs.local');
  await page.getByPlaceholder('••••••••').fill('Admin1234');
  await page.getByRole('button', { name: /sign in/i }).click();
  await page.waitForURL(/\/admin\/posts/);

  // 2. Navigate to home and open the first post
  await page.goto('/');
  const firstPostLink = page.locator('a[href^="/posts/"]').first();
  await expect(firstPostLink).toBeVisible();
  const postHref = await firstPostLink.getAttribute('href');
  await firstPostLink.click();
  await page.waitForURL(new RegExp(postHref!.replace(/\//g, '\\/')));

  // 3. Save bookmark
  const bookmarkBtn = page.getByRole('button', { name: /bookmark post|remove bookmark/i });
  await expect(bookmarkBtn).toBeVisible();
  if ((await bookmarkBtn.textContent())?.trim() === 'Save') {
    await bookmarkBtn.click();
    await expect(bookmarkBtn).toHaveText('Saved');
  }

  // 4. Open /bookmarks and verify the saved post appears
  await page.goto('/bookmarks');
  await expect(page.getByRole('heading', { name: 'Bookmarks' })).toBeVisible();
  await expect(page.locator(`a[href="${postHref}"]`).first()).toBeVisible();

  // 5. Remove bookmark
  await page.getByRole('button', { name: /remove bookmark/i }).first().click();
  await expect(page.locator(`a[href="${postHref}"]`)).toHaveCount(0);
});
