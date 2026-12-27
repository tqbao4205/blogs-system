import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { CheckCircle2, Mail, X } from 'lucide-react';
import { newsletterApi } from '../lib/newsletterApi';
import { useSiteSettings } from '../context/SiteSettingsContext';

/**
 * Ghost Portal modal — cho phép độc giả đăng ký Newsletter ngay tại chỗ không rời trang.
 */
export function GhostPortalModal({ open, onClose }: { open: boolean; onClose: () => void }) {
  const { settings } = useSiteSettings();
  const [email, setEmail] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [status, setStatus] = useState<'idle' | 'success' | 'error'>('idle');
  const [message, setMessage] = useState('');

  useEffect(() => {
    if (!open) return;
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [open, onClose]);

  useEffect(() => {
    if (open) {
      setStatus('idle');
      setMessage('');
    }
  }, [open]);

  if (!open) return null;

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
      setMessage(apiMsg || 'Could not subscribe right now. Please try again.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/45 p-4 backdrop-blur-[2px]"
      role="dialog"
      aria-modal="true"
      aria-label="Subscribe portal"
      onClick={onClose}
    >
      <div
        className="relative w-full max-w-md rounded-2xl border border-ghost-line bg-white p-8 text-center shadow-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        <button
          type="button"
          onClick={onClose}
          aria-label="Close subscribe portal"
          className="absolute right-4 top-4 rounded-full p-1.5 text-ghost-muted transition hover:bg-gray-100 hover:text-ghost-ink"
        >
          <X className="h-4 w-4" />
        </button>

        <div className="mx-auto mb-4 flex h-12 w-12 items-center justify-center rounded-full bg-ghost-subtle ring-1 ring-ghost-line">
          <Mail className="h-6 w-6 text-ghost-brand" />
        </div>
        <h2 className="text-2xl font-bold tracking-tight text-ghost-ink">
          Subscribe to {settings.siteTitle}
        </h2>
        <p className="mt-2 text-sm leading-relaxed text-ghost-muted">
          {settings.siteDescription}
        </p>

        {status === 'success' ? (
          <div className="mt-6 rounded-xl bg-emerald-50 p-4 text-sm font-medium text-emerald-700 ring-1 ring-emerald-200">
            <CheckCircle2 className="mx-auto mb-1.5 h-5 w-5" />
            <p>{message}</p>
          </div>
        ) : (
          <form onSubmit={handleSubmit} className="mt-6 space-y-3 text-left">
            <input
              type="email"
              required
              autoFocus
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="you@example.com"
              aria-label="Portal email address"
              className="w-full rounded-lg border border-ghost-border bg-white px-4 py-3 text-sm text-ghost-ink placeholder-[#9CA3AF] outline-none transition focus:border-ghost-ink"
            />
            <button
              type="submit"
              disabled={submitting}
              className="bg-ghost-brand w-full rounded-lg py-3 text-sm font-semibold text-white transition hover:opacity-90 disabled:opacity-60"
            >
              {submitting ? 'Subscribing...' : 'Continue'}
            </button>
            {status === 'error' && (
              <p className="text-center text-xs font-medium text-red-600">{message}</p>
            )}
          </form>
        )}

        <p className="mt-5 text-xs text-ghost-muted">
          Already a member?{' '}
          <Link to="/auth/login" onClick={onClose} className="font-semibold text-ghost-ink hover:underline">
            Sign in
          </Link>
        </p>
      </div>
    </div>
  );
}
