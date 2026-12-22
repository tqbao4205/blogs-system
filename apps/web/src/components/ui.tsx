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
