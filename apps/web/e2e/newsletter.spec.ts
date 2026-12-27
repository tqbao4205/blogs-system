import { test, expect } from '@playwright/test';

const MAILPIT_API = 'http://localhost:8025/api/v1';

test('Newsletter E2E: double opt-in, manual campaign, auto POST_PUBLISHED email, and unsubscribe', async ({ page, request }) => {
  const uniqueEmail = `nl-e2e-${Date.now()}@example.com`;
  const manualSubject = `Playwright Digest ${Date.now()}`;
  const autoPostTitle = `Auto Newsletter Post ${Date.now()}`;

  // 1. Subscribe from HomePage
  await page.goto('/');
  await expect(page.getByRole('heading', { name: 'Subscribe to Blogs System' })).toBeVisible();
  await page.getByPlaceholder('jamie@example.com').fill(uniqueEmail);
  await page.getByRole('button', { name: 'Subscribe', exact: true }).click();
  await expect(page.getByText('Check your inbox to confirm your subscription.')).toBeVisible();

  // 2. Poll Mailpit for the confirmation email and extract confirm link
  let confirmUrl = '';
  await expect
    .poll(
      async () => {
        const res = await request.get(`${MAILPIT_API}/messages`);
        const data = await res.json();
        const msg = (data.messages ?? []).find(
          (m: { To?: { Address: string }[]; Subject?: string }) =>
            m.To?.some((t) => t.Address === uniqueEmail) &&
            m.Subject?.includes('Confirm your newsletter subscription')
        );
        if (!msg) return '';
        const detail = await (await request.get(`${MAILPIT_API}/message/${msg.ID}`)).json();
        const match = String(detail.HTML ?? detail.Text ?? '').match(
          /https?:\/\/[^"'\s]+\/newsletter\/confirm\?token=[A-Za-z0-9_-]+/
        );
        confirmUrl = match ? match[0] : '';
        return confirmUrl;
      },
      { timeout: 20_000, intervals: [1000] }
    )
    .not.toBe('');

  // 3. Visit confirmation link
  await page.goto(confirmUrl);
  await expect(page.getByText(`Subscription confirmed for ${uniqueEmail}`)).toBeVisible();

  // 4. Admin logs in once, verifies subscriber, and sends a manual campaign
  await page.goto('/admin/login');
  await page.getByPlaceholder('you@example.com').fill('admin@blogs.local');
  await page.getByPlaceholder('••••••••').fill('Admin1234');
  await page.getByRole('button', { name: /sign in/i }).click();
  await expect(page).toHaveURL(/\/admin\/posts/, { timeout: 15_000 });

  await page.getByRole('link', { name: 'Newsletter' }).click();
  await expect(page).toHaveURL(/\/admin\/newsletter/);
  await expect(page.getByRole('heading', { name: 'Newsletter' })).toBeVisible();
  await expect(page.getByText(uniqueEmail)).toBeVisible();

  await page.getByRole('button', { name: 'New Campaign' }).click();
  await page.getByPlaceholder('Weekly Engineering Digest').fill(manualSubject);
  await page.getByRole('button', { name: 'Send to Active Subscribers' }).click();
  await expect(page.getByText(manualSubject)).toBeVisible();

  // 5. Admin creates and publishes a new post -> auto triggers POST_PUBLISHED -> Newsletter email
  await page.getByRole('link', { name: 'Posts' }).click();
  await expect(page).toHaveURL(/\/admin\/posts/);
  await page.getByRole('button', { name: /new post/i }).click();
  await expect(page).toHaveURL(/\/admin\/posts\/new/);
  await page.getByPlaceholder('Post title').fill(autoPostTitle);
  await page.locator('.ProseMirror').click();
  await page.keyboard.type('Auto-triggered newsletter body.');
  await page.getByRole('button', { name: /^save$/i }).click();
  await expect(page).toHaveURL(/\/admin\/posts\/[0-9a-f-]+$/);
  await page.getByRole('button', { name: /^publish$/i }).click();
  await expect(page.getByText('PUBLISHED', { exact: true })).toBeVisible();

  // 6. Poll Mailpit for both the manual campaign email and the auto POST_PUBLISHED email (with unsub link)
  let unsubUrl = '';
  await expect
    .poll(
      async () => {
        const res = await request.get(`${MAILPIT_API}/messages`);
        const data = await res.json();
        const messages = data.messages ?? [];
        const hasManual = messages.some(
          (m: { To?: { Address: string }[]; Subject?: string }) =>
            m.To?.some((t) => t.Address === uniqueEmail) && m.Subject === manualSubject
        );
        const autoMsg = messages.find(
          (m: { To?: { Address: string }[]; Subject?: string }) =>
            m.To?.some((t) => t.Address === uniqueEmail) && m.Subject === autoPostTitle
        );
        if (!hasManual || !autoMsg) return '';
        const detail = await (await request.get(`${MAILPIT_API}/message/${autoMsg.ID}`)).json();
        const match = String(detail.HTML ?? detail.Text ?? '').match(
          /https?:\/\/[^"'\s]+\/newsletter\/unsubscribe\?token=[A-Za-z0-9_-]+/
        );
        unsubUrl = match ? match[0] : '';
        return unsubUrl;
      },
      { timeout: 25_000, intervals: [1000] }
    )
    .not.toBe('');

  // 7. Verify auto-created campaign appears in /admin/newsletter
  await page.goto('/admin/newsletter');
  await page.getByRole('button', { name: /Campaigns/i }).click();
  await expect(page.getByText(autoPostTitle)).toBeVisible();

  // 8. Visit unsubscribe link from the auto-published email
  await page.goto(unsubUrl);
  await expect(page.getByText(`${uniqueEmail} has been unsubscribed from future newsletters.`)).toBeVisible();
});
