import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../lib/api';
import { Button, Card, Input, PasswordInput } from '../components/ui';

export function RegisterPage() {
  const [displayName, setDisplayName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [error, setError] = useState('');
  const [success, setSuccess] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    if (password !== confirmPassword) {
      setError('Passwords do not match');
      return;
    }
    try {
      await api.post('/auth/register', { displayName, email, password });
      setSuccess(true);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Registration failed');
    }
  };

  return (
    <div className="flex min-h-screen items-center justify-center px-4 py-12">
      <Card className="w-full max-w-md space-y-6">
        <div className="text-center space-y-1">
          <h1 className="text-2xl font-bold tracking-tight">Create account</h1>
          <p className="text-sm text-ghost-muted">Join Blogs System as a member</p>
        </div>

        {success ? (
          <div className="space-y-4 text-center">
            <p className="text-sm font-medium text-emerald-700">Account created!</p>
            <p className="text-sm text-ghost-muted">
              We sent a verification link to <strong>{email}</strong>. Please open your email and verify your account before signing in.
            </p>
            <Link to="/auth/login"><Button className="w-full">Go to Sign in</Button></Link>
          </div>
        ) : (
          <form onSubmit={handleSubmit} className="space-y-4">
            <Input label="Display name" value={displayName} onChange={(e) => setDisplayName(e.target.value)} required minLength={2} maxLength={60} />
            <Input label="Email" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
            <PasswordInput label="Password" value={password} onChange={(e) => setPassword(e.target.value)} required minLength={8} />
            <PasswordInput label="Confirm password" value={confirmPassword} onChange={(e) => setConfirmPassword(e.target.value)} required minLength={8} />
            {error && <p className="text-sm text-ghost-danger">{error}</p>}
            <Button type="submit" className="w-full">Sign up</Button>
            <p className="text-center text-xs text-ghost-muted">
              Already have an account? <Link to="/auth/login" className="text-ghost-ink hover:underline">Sign in</Link>
            </p>
          </form>
        )}
      </Card>
    </div>
  );
}
