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
    <section className="mx-auto mt-14 max-w-2xl rounded-2xl border border-[#E5EFF5] bg-[#F9FAFB] px-6 py-8 text-center sm:px-10">
      <div className="mx-auto mb-3 flex h-10 w-10 items-center justify-center rounded-full bg-white shadow-sm ring-1 ring-[#E5EFF5]">
        <Mail className="h-5 w-5 text-[#15171A]" />
      </div>
      <h3 className="text-xl font-bold tracking-tight text-[#15171A]">
        Subscribe to Blogs System
      </h3>
      <p className="mt-1.5 text-sm text-[#7C8B9A]">
        Get the latest posts delivered right to your inbox. No spam, unsubscribe anytime.
      </p>

      {status === 'success' ? (
        <div className="mt-5 inline-flex items-center gap-2 rounded-full bg-emerald-50 px-4 py-2 text-sm font-medium text-emerald-700 ring-1 ring-emerald-200">
          <CheckCircle2 className="h-4 w-4 shrink-0" />
          <span>{message}</span>
        </div>
      ) : (
        <form onSubmit={handleSubmit} className="mx-auto mt-5 flex max-w-md flex-col gap-2.5 sm:flex-row">
          <input
            type="email"
            required
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            placeholder="jamie@example.com"
            aria-label="Email address"
            className="flex-1 rounded-full border border-[#DDE1E5] bg-white px-4 py-2.5 text-sm text-[#15171A] placeholder-[#9CA3AF] outline-none transition focus:border-[#15171A]"
          />
          <button
            type="submit"
            disabled={submitting}
            className="rounded-full bg-[#15171A] px-6 py-2.5 text-sm font-semibold text-white transition hover:bg-black disabled:opacity-60"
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
