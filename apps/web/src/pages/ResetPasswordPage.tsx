import React, { useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { api } from '../lib/api';
import { Button, Card, Input, PasswordInput } from '../components/ui';

export function ResetPasswordPage() {
  const [params] = useSearchParams();
  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    if (newPassword !== confirmPassword) {
      setError('Passwords do not match');
      return;
    }
    try {
      await api.post('/auth/reset-password', { token: params.get('token') || '', newPassword });
      setMessage('Password reset successfully. You can now sign in.');
    } catch (err: any) {
      setError(err.response?.data?.message || 'Reset token is invalid or expired.');
    }
  };

  return (
    <div className="flex min-h-screen items-center justify-center px-4 py-12">
      <Card className="w-full max-w-md space-y-6">
        <h1 className="text-center text-2xl font-bold tracking-tight">Reset password</h1>
        {message ? (
          <div className="space-y-4 text-center">
            <p className="text-sm text-emerald-700">{message}</p>
            <Link to="/auth/login"><Button className="w-full">Sign in</Button></Link>
          </div>
        ) : (
          <form onSubmit={handleSubmit} className="space-y-4">
            <PasswordInput label="New password" value={newPassword} onChange={(e) => setNewPassword(e.target.value)} minLength={8} required />
            <PasswordInput label="Confirm password" value={confirmPassword} onChange={(e) => setConfirmPassword(e.target.value)} minLength={8} required />
            {error && <p className="text-sm text-ghost-danger">{error}</p>}
            <Button type="submit" className="w-full">Reset password</Button>
          </form>
        )}
      </Card>
    </div>
  );
}
