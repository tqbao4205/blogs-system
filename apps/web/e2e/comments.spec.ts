import { test, expect } from '@playwright/test';

test('Comments E2E: create, reply, delete, and open report modal', async ({ page }) => {
  // 1. Login as admin
  await page.goto('/admin/login');
  await page.getByPlaceholder('you@example.com').fill('admin@blogs.local');
  await page.getByPlaceholder('••••••••').fill('Admin1234');
  await page.getByRole('button', { name: /sign in/i }).click();
  await page.waitForURL(/\/admin\/posts/);

  // 2. Open first post
  await page.goto('/');
  await page.locator('a[href^="/posts/"]').first().click();
  await expect(page.getByRole('heading', { name: /Comments/i })).toBeVisible();

  // 3. Post a root comment
  const rootText = `Root E2E ${Date.now()}`;
  await page.getByPlaceholder('Share your thoughts...').fill(rootText);
  await page.getByRole('button', { name: 'Post comment' }).click();
  await expect(page.getByText(rootText)).toBeVisible();

  // 4. Reply to that root comment
  const replyText = `Reply E2E ${Date.now()}`;
  const rootBlock = page.locator('div.py-5', { hasText: rootText });
  await rootBlock.getByRole('button', { name: 'Reply' }).click();
  const replyInput = rootBlock.getByPlaceholder('Write a reply...');
  await replyInput.fill(replyText);
  await replyInput.locator('..').getByRole('button', { name: 'Reply' }).click();
  await expect(page.getByText(replyText)).toBeVisible();

  // 5. Delete the reply and root comment to keep DB clean
  await rootBlock.getByRole('button', { name: 'Delete' }).last().click();
  await expect(page.getByText(replyText)).toHaveCount(0);
  await rootBlock.getByRole('button', { name: 'Delete' }).first().click();
  await expect(page.getByText(rootText)).toHaveCount(0);

  // 6. If another user's comment is present, verify the Report modal opens and closes cleanly
  const reportBtn = page.getByRole('button', { name: 'Report' }).first();
  if ((await reportBtn.count()) > 0) {
    await reportBtn.click();
    const dialog = page.getByRole('dialog');
    await expect(dialog).toBeVisible();
    await expect(dialog.getByText('Spam or advertising')).toBeVisible();
    await dialog.getByLabel('Other').check();
    await expect(dialog.getByPlaceholder('Describe the issue...')).toBeVisible();
    await dialog.getByRole('button', { name: 'Cancel' }).click();
    await expect(dialog).toHaveCount(0);
  }
});
