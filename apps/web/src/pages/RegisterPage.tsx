import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api } from '../lib/api';
import { Button, Card, Input, PasswordInput, Toast } from '../components/ui';

export function RegisterPage() {
  const navigate = useNavigate();
  const [displayName, setDisplayName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [error, setError] = useState('');

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    if (password !== confirmPassword) {
      setError('Passwords do not match');
      return;
    }
    try {
      await api.post('/auth/register', { displayName, email, password });
      navigate('/auth/login', {
        state: { notice: `Account created! We sent a verification link to ${email}. Please verify your email before signing in.` },
      });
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

        {error && <Toast message={error} tone="danger" onClose={() => setError('')} />}

        <form onSubmit={handleSubmit} className="space-y-4">
          <Input label="Display name" value={displayName} onChange={(e) => setDisplayName(e.target.value)} required minLength={2} maxLength={60} />
          <Input label="Email" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
          <PasswordInput label="Password" value={password} onChange={(e) => setPassword(e.target.value)} required minLength={8} />
          <PasswordInput label="Confirm password" value={confirmPassword} onChange={(e) => setConfirmPassword(e.target.value)} required minLength={8} />
          <Button type="submit" className="w-full">Sign up</Button>
          <p className="text-center text-xs text-ghost-muted">
            Already have an account? <Link to="/auth/login" className="text-ghost-ink hover:underline">Sign in</Link>
          </p>
        </form>
      </Card>
    </div>
  );
}
