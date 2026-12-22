import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { api } from '../lib/api';
import { Button, Card } from '../components/ui';

export function VerifyEmailPage() {
  const [params] = useSearchParams();
  const [status, setStatus] = useState<'loading' | 'success' | 'error'>('loading');
  const [message, setMessage] = useState('Verifying your email...');

  useEffect(() => {
    const token = params.get('token');
    if (!token) {
      setStatus('error');
      setMessage('Missing verification token.');
      return;
    }
    api.post('/auth/verify-email', null, { params: { token } })
      .then(() => {
        setStatus('success');
        setMessage('Your email has been verified successfully.');
      })
      .catch((err) => {
        setStatus('error');
        setMessage(err.response?.data?.message || 'Verification link is invalid or expired.');
      });
  }, [params]);

  return (
    <div className="flex min-h-screen items-center justify-center px-4 py-12">
      <Card className="w-full max-w-md space-y-4 text-center">
        <h1 className="text-xl font-bold">Email Verification</h1>
        <p className={`text-sm ${status === 'error' ? 'text-ghost-danger' : 'text-ghost-muted'}`}>{message}</p>
        <Link to="/auth/login"><Button className="w-full">Continue to Sign in</Button></Link>
      </Card>
    </div>
  );
}
