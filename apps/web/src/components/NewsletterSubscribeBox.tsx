import React, { useState } from 'react';
import { CheckCircle2, Mail } from 'lucide-react';
import { newsletterApi } from '../lib/newsletterApi';

/**
 * Ghost-style Newsletter subscription box đặt ở cuối bài viết / trang chủ (UC-27).
 */
export function NewsletterSubscribeBox() {
  const [email, setEmail] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [status, setStatus] = useState<'idle' | 'success' | 'error'>('idle');
  const [message, setMessage] = useState('');

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const trimmed = email.trim();
    if (!trimmed) return;

    setSubmitting(true);
    setStatus('idle');
    setMessage('');
    try {
      await newsletterApi.subscribe(trimmed);
      setStatus('success');
      setMessage('Check your inbox to confirm your subscription.');
    } catch (err: unknown) {
      const apiMsg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
      setStatus('error');
      setMessage(apiMsg || 'Could not subscribe right now. Please check your email and try again.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <section className="mx-auto mt-16 max-w-2xl rounded-2xl border border-ghost-line bg-white px-6 py-10 text-center shadow-sm sm:px-10">
      <div className="mx-auto mb-3.5 flex h-11 w-11 items-center justify-center rounded-full bg-ghost-subtle ring-1 ring-ghost-line">
        <Mail className="h-5 w-5 text-ghost-ink" />
      </div>
      <h3 className="text-2xl font-bold tracking-tight text-ghost-ink">
        Subscribe to Blogs System
      </h3>
      <p className="mx-auto mt-2 max-w-md text-sm leading-relaxed text-ghost-muted">
        Get the latest posts delivered right to your inbox. No spam, unsubscribe anytime.
      </p>

      {status === 'success' ? (
        <div className="mt-6 inline-flex items-center gap-2 rounded-full bg-emerald-50 px-4 py-2 text-sm font-medium text-emerald-700 ring-1 ring-emerald-200">
          <CheckCircle2 className="h-4 w-4 shrink-0" />
          <span>{message}</span>
        </div>
      ) : (
        <form
          onSubmit={handleSubmit}
          className="mx-auto mt-6 flex max-w-md flex-col gap-2.5 sm:flex-row sm:items-center sm:rounded-full sm:border sm:border-ghost-border sm:bg-ghost-surface sm:p-1.5 sm:focus-within:border-ghost-ink sm:focus-within:bg-white sm:transition"
        >
          <input
            type="email"
            required
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            placeholder="jamie@example.com"
            aria-label="Email address"
            className="flex-1 rounded-full border border-ghost-border bg-white px-4 py-2.5 text-sm text-ghost-ink placeholder-[#9CA3AF] outline-none transition focus:border-ghost-ink sm:border-0 sm:bg-transparent sm:py-2"
          />
          <button
            type="submit"
            disabled={submitting}
            className="shrink-0 rounded-full bg-ghost-ink px-6 py-2.5 text-sm font-semibold text-white transition hover:bg-black disabled:opacity-60 sm:py-2"
          >
            {submitting ? 'Subscribing...' : 'Subscribe'}
          </button>
        </form>
      )}

      {status === 'error' && (
        <p className="mt-3 text-xs font-medium text-red-600">{message}</p>
      )}
    </section>
  );
}
