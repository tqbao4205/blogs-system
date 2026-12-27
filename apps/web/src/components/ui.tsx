import React, { useState } from 'react';
import { Eye, EyeOff } from 'lucide-react';

export function Button({
  variant = 'primary',
  className = '',
  ...props
}: React.ButtonHTMLAttributes<HTMLButtonElement> & { variant?: 'primary' | 'secondary' | 'danger' }) {
  const base = 'inline-flex items-center justify-center rounded-md px-4 py-2 text-sm font-medium transition disabled:opacity-50';
  const styles = {
    primary: 'bg-ghost-ink text-white hover:bg-black',
    secondary: 'bg-white text-ghost-ink border border-ghost-border hover:bg-ghost-surface',
    danger: 'bg-ghost-danger text-white hover:opacity-90',
  };
  return <button className={`${base} ${styles[variant]} ${className}`} {...props} />;
}

export function Input({ label, className = '', ...props }: React.InputHTMLAttributes<HTMLInputElement> & { label?: string }) {
  return (
    <label className="block space-y-1.5">
      {label && <span className="text-sm font-medium text-ghost-ink">{label}</span>}
      <input
        className={`w-full rounded-md border border-ghost-border bg-white px-3 py-2 text-sm text-ghost-ink placeholder-ghost-muted focus:border-ghost-ink focus:outline-none ${className}`}
        {...props}
      />
    </label>
  );
}

export function PasswordInput({ label, className = '', ...props }: React.InputHTMLAttributes<HTMLInputElement> & { label?: string }) {
  const [visible, setVisible] = useState(false);
  return (
    <label className="block space-y-1.5">
      {label && <span className="text-sm font-medium text-ghost-ink">{label}</span>}
      <div className="relative">
        <input
          type={visible ? 'text' : 'password'}
          className={`w-full rounded-md border border-ghost-border bg-white px-3 py-2 pr-10 text-sm text-ghost-ink placeholder-ghost-muted focus:border-ghost-ink focus:outline-none ${className}`}
          {...props}
        />
        <button
          type="button"
          onClick={() => setVisible((v) => !v)}
          className="absolute inset-y-0 right-0 flex items-center px-3 text-ghost-muted hover:text-ghost-ink"
          aria-label={visible ? 'Hide password' : 'Show password'}
        >
          {visible ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
        </button>
      </div>
    </label>
  );
}

export function Card({ children, className = '' }: { children: React.ReactNode; className?: string }) {
  return <div className={`rounded-xl border border-ghost-border bg-white p-6 shadow-sm ${className}`}>{children}</div>;
}

export function Badge({ children, tone = 'neutral' }: { children: React.ReactNode; tone?: 'neutral' | 'success' | 'danger' }) {
  const styles = {
    neutral: 'bg-gray-100 text-gray-700',
    success: 'bg-emerald-50 text-emerald-700',
    danger: 'bg-red-50 text-red-700',
  };
  return <span className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium ${styles[tone]}`}>{children}</span>;
}

export function Toast({ message, tone = 'success', onClose }: { message: string; tone?: 'success' | 'danger'; onClose: () => void }) {
  React.useEffect(() => {
    const timer = setTimeout(onClose, 3500);
    return () => clearTimeout(timer);
  }, [message, onClose]);

  const styles = tone === 'success'
    ? 'border-emerald-200 bg-white text-emerald-800'
    : 'border-red-200 bg-white text-red-700';

  return (
    <div className={`fixed right-5 top-5 z-50 flex items-center gap-3 rounded-lg border px-4 py-3 text-sm font-medium shadow-lg ${styles}`}>
      <span>{message}</span>
      <button type="button" onClick={onClose} className="text-xs opacity-60 hover:opacity-100">✕</button>
    </div>
  );
}

export function Skeleton({ className = '' }: { className?: string }) {
  return <div className={`animate-pulse rounded bg-gray-100 ${className}`} />;
}

export function EmptyState({
  icon,
  title,
  description,
  action,
}: {
  icon?: React.ReactNode;
  title: string;
  description?: string;
  action?: React.ReactNode;
}) {
  return (
    <div className="flex flex-col items-center justify-center px-6 py-10 text-center">
      {icon && (
        <div className="mb-3 flex h-10 w-10 items-center justify-center rounded-full bg-ghost-subtle text-ghost-muted">
          {icon}
        </div>
      )}
      <p className="text-sm font-semibold text-ghost-ink">{title}</p>
      {description && <p className="mt-1 max-w-sm text-xs text-ghost-muted">{description}</p>}
      {action && <div className="mt-4">{action}</div>}
    </div>
  );
}

export function PageHeader({
  title,
  description,
  actions,
}: {
  title: string;
  description?: React.ReactNode;
  actions?: React.ReactNode;
}) {
  return (
    <div className="flex flex-wrap items-center justify-between gap-4">
      <div>
        <h1 className="text-2xl font-bold tracking-tight text-ghost-ink">{title}</h1>
        {description && <p className="mt-1 text-sm text-ghost-muted">{description}</p>}
      </div>
      {actions && <div className="flex flex-wrap items-center gap-2">{actions}</div>}
    </div>
  );
}
