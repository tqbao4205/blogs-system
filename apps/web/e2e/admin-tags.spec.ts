import { expect, test } from '@playwright/test';

const ADMIN_EMAIL = process.env.ADMIN_EMAIL ?? 'admin@blogs.local';
const ADMIN_PASSWORD = process.env.ADMIN_PASSWORD ?? 'Admin1234';

test.describe('Admin Tags (Ghost-style UI)', () => {
  test('admin can create, search, edit, and delete a tag', async ({ page }) => {
    const suffix = Date.now().toString().slice(-5);
    const tagName = `Công nghệ ${suffix}`;
    const expectedSlug = `cong-nghe-${suffix}`;
    const updatedName = `Engineering ${suffix}`;

    // 1. Login as Admin
    await page.goto('/admin/login');
    await page.getByLabel(/email/i).fill(ADMIN_EMAIL);
    await page.getByRole('textbox', { name: /password/i }).fill(ADMIN_PASSWORD);
    await page.getByRole('button', { name: /sign in/i }).click();

    await page.waitForURL(/\/admin\//, { timeout: 10000 });

    // 2. Navigate to Tags via sidebar
    await page.getByRole('link', { name: 'Tags' }).click();
    await expect(page).toHaveURL(/\/admin\/tags/);
    await expect(page.getByRole('heading', { name: 'Tags' })).toBeVisible();

    // 3. Create new tag
    await page.getByRole('button', { name: /new tag/i }).click();
    await page.getByPlaceholder('e.g. Engineering').fill(tagName);
    await expect(page.getByPlaceholder('engineering', { exact: true })).toHaveValue(expectedSlug);
    await page.getByPlaceholder(/short summary/i).fill('Tag tạo tự động từ Playwright E2E');
    await page.getByRole('button', { name: /^save$/i }).click();

    await expect(page.getByText('Tag created.')).toBeVisible();
    await expect(page.getByText(tagName)).toBeVisible();
    await expect(page.getByText(expectedSlug)).toBeVisible();

    // 4. Search tag
    await page.getByPlaceholder('Search tags').fill(expectedSlug);
    await expect(page.getByText(tagName)).toBeVisible();

    // 5. Edit tag
    await page.getByText(tagName).click();
    await page.getByPlaceholder('e.g. Engineering').fill(updatedName);
    await page.getByRole('button', { name: /^save$/i }).click();

    await expect(page.getByText('Tag updated.')).toBeVisible();
    await expect(page.getByText(updatedName)).toBeVisible();

    // 6. Delete tag
    await page.getByText(updatedName).click();
    await page.getByRole('button', { name: /delete tag/i }).click();
    await page.getByRole('button', { name: /confirm delete/i }).click();

    await expect(page.getByText('Tag deleted.')).toBeVisible();
    await expect(page.getByText(updatedName)).not.toBeVisible();
  });
});
