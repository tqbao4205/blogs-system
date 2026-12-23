import { expect, test } from '@playwright/test';

const ADMIN_EMAIL = process.env.ADMIN_EMAIL ?? 'admin@blogs.local';
const ADMIN_PASSWORD = process.env.ADMIN_PASSWORD ?? 'Admin1234';

test.describe('Admin Posts (Ghost-style UI)', () => {
  test('admin can create, edit, publish, unpublish, trash, restore, and delete a post', async ({ page }) => {
    const suffix = Date.now().toString().slice(-5);
    const title = `Playwright Post ${suffix}`;
    const updatedTitle = `Updated Post ${suffix}`;

    // 1. Login as Admin
    await page.goto('/admin/login');
    await page.getByLabel(/email/i).fill(ADMIN_EMAIL);
    await page.getByRole('textbox', { name: /password/i }).fill(ADMIN_PASSWORD);
    await page.getByRole('button', { name: /sign in/i }).click();
    await page.waitForURL(/\/admin\//, { timeout: 10000 });

    // 2. Navigate to Posts
    await page.getByRole('link', { name: 'Posts' }).click();
    await expect(page).toHaveURL(/\/admin\/posts/);

    // 3. Create draft post
    await page.getByRole('button', { name: /new post/i }).click();
    await expect(page).toHaveURL(/\/admin\/posts\/new/);
    await page.getByPlaceholder('Post title').fill(title);
    await page.locator('.ProseMirror').click();
    await page.keyboard.type('Hello from Playwright E2E test!');
    await page.getByRole('button', { name: /^save$/i }).click();
    await page.waitForURL(/\/admin\/posts\/[0-9a-f-]+$/);

    // 4. Edit & Publish
    await page.getByPlaceholder('Post title').fill(updatedTitle);
    await page.getByRole('button', { name: /^publish$/i }).click();
    await expect(page.getByText('PUBLISHED', { exact: true })).toBeVisible();

    // 5. Unpublish -> Trash -> Restore -> Hard delete
    await page.getByRole('button', { name: /^unpublish$/i }).click();
    await expect(page.getByText('DRAFT', { exact: true })).toBeVisible();

    await page.getByRole('button', { name: /move to trash/i }).click();
    await expect(page.getByText('TRASHED', { exact: true })).toBeVisible();

    await page.getByRole('button', { name: /^restore$/i }).click();
    await expect(page.getByText('DRAFT', { exact: true })).toBeVisible();

    await page.getByRole('button', { name: /move to trash/i }).click();
    await expect(page.getByText('TRASHED', { exact: true })).toBeVisible();
    await page.getByRole('button', { name: /delete permanently/i }).click();
    await expect(page).toHaveURL(/\/admin\/posts$/);
  });
});
