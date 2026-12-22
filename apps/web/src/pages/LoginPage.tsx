import React, { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { api, ApiResponse } from '../lib/api';
import { useAuth } from '../context/AuthContext';
import { Button, Card, Input, PasswordInput, Toast } from '../components/ui';

export function LoginPage({ isAdmin = false }: { isAdmin?: boolean }) {
  const navigate = useNavigate();
  const location = useLocation();
  const [notice, setNotice] = useState<string>((location.state as { notice?: string } | null)?.notice || '');
  const { setTokens } = useAuth();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const endpoint = isAdmin ? '/auth/admin/login' : '/auth/login';
      const res = await api.post<ApiResponse<{ accessToken: string; refreshToken: string }>>(endpoint, { email, password });
      setTokens(res.data.data);
      navigate(isAdmin ? '/admin/members' : '/account');
    } catch (err: any) {
      setError(err.response?.data?.message || 'Invalid email or password');
    } finally {
      setLoading(false);
    }
  };

  const handleOAuth = async (provider: 'google' | 'github') => {
    const redirectUri = `${window.location.origin}/auth/login`;
    const res = await api.get<ApiResponse<{ authorizationUrl: string }>>(`/auth/oauth/${provider}`, { params: { redirectUri } });
    window.location.href = res.data.data.authorizationUrl;
  };

  return (
    <div className="flex min-h-screen items-center justify-center px-4 py-12">
      <Card className="w-full max-w-md space-y-6">
        <div className="text-center space-y-1">
          <h1 className="text-2xl font-bold tracking-tight">{isAdmin ? 'Admin Sign In' : 'Sign in'}</h1>
          <p className="text-sm text-ghost-muted">{isAdmin ? 'Access Blogs System administration' : 'Welcome back to Blogs System'}</p>
        </div>

        {notice && <Toast message={notice} tone="success" onClose={() => setNotice('')} />}
        {error && <Toast message={error} tone="danger" onClose={() => setError('')} />}

        <form onSubmit={handleSubmit} className="space-y-4">
          <Input label="Email" type="email" value={email} onChange={(e) => setEmail(e.target.value)} placeholder="you@example.com" required />
          <PasswordInput label="Password" value={password} onChange={(e) => setPassword(e.target.value)} placeholder="••••••••" required />
          <Button type="submit" className="w-full" disabled={loading}>
            {loading ? 'Signing in...' : 'Sign in'}
          </Button>
        </form>

        {!isAdmin && (
          <>
            <div className="relative text-center text-xs text-ghost-muted">
              <span className="bg-white px-2">OR</span>
            </div>
            <div className="grid grid-cols-2 gap-3">
              <Button variant="secondary" type="button" onClick={() => handleOAuth('google')}>Google</Button>
              <Button variant="secondary" type="button" onClick={() => handleOAuth('github')}>GitHub</Button>
            </div>
            <div className="flex justify-between text-xs text-ghost-muted">
              <Link to="/auth/forgot-password" className="hover:text-ghost-ink">Forgot password?</Link>
              <Link to="/auth/register" className="hover:text-ghost-ink">Create account</Link>
            </div>
          </>
        )}
      </Card>
    </div>
  );
}
