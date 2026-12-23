import { expect, test } from '@playwright/test';

const ADMIN_EMAIL = process.env.ADMIN_EMAIL ?? 'admin@blogs.local';
const ADMIN_PASSWORD = process.env.ADMIN_PASSWORD ?? 'Admin1234';

test('revisions: save v1, save v2, restore v1 updates both title and editor content', async ({ page }) => {
  const suffix = Date.now().toString().slice(-5);
  const title1 = `Rev Test v1 ${suffix}`;
  const title2 = `Rev Test v2 ${suffix}`;
  const body1 = 'First version body';
  const body2 = 'Second version body';

  // 1. Login
  await page.goto('/admin/login');
  await page.getByLabel(/email/i).fill(ADMIN_EMAIL);
  await page.getByRole('textbox', { name: /password/i }).fill(ADMIN_PASSWORD);
  await page.getByRole('button', { name: /sign in/i }).click();
  await page.waitForURL(/\/admin\//, { timeout: 10000 });

  // 2. Create v1
  await page.goto('/admin/posts/new');
  await page.getByPlaceholder('Post title').fill(title1);
  await page.locator('.ProseMirror').click();
  await page.keyboard.type(body1);
  await page.getByRole('button', { name: /^save$/i }).click();
  await page.waitForURL(/\/admin\/posts\/[0-9a-f-]+$/);

  // 3. Edit to v2 and Save
  await page.getByPlaceholder('Post title').fill(title2);
  await page.locator('.ProseMirror').click();
  await page.keyboard.press('Meta+a');
  await page.keyboard.press('Backspace');
  await page.keyboard.type(body2);
  await page.getByRole('button', { name: /^save$/i }).click();
  await expect(page.getByText(/Revisions \(2\)/)).toBeVisible();

  // 4. Restore revision #1 (the second button in the descending list)
  const restoreButtons = page.getByRole('button', { name: 'Restore this revision' });
  await restoreButtons.nth(1).click();

  // Verify both title AND rich editor body restored
  await expect(page.getByPlaceholder('Post title')).toHaveValue(title1);
  await expect(page.locator('.ProseMirror')).toContainText(body1);

  // 5. Cleanup
  await page.getByRole('button', { name: /move to trash/i }).click();
  await expect(page.getByText('TRASHED', { exact: true })).toBeVisible();
  await page.getByRole('button', { name: /delete permanently/i }).click();
  await expect(page).toHaveURL(/\/admin\/posts$/);
});
