import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { CheckCircle2, XCircle } from 'lucide-react';
import { newsletterApi } from '../lib/newsletterApi';
import { Button, Card } from '../components/ui';

/**
 * Trang xác nhận đăng ký Newsletter (UC-28) khi người dùng bấm link trong email.
 */
export function NewsletterConfirmPage() {
  const [params] = useSearchParams();
  const [status, setStatus] = useState<'loading' | 'success' | 'error'>('loading');
  const [message, setMessage] = useState('Confirming your newsletter subscription...');

  useEffect(() => {
    const token = params.get('token');
    if (!token) {
      setStatus('error');
      setMessage('Missing confirmation token.');
      return;
    }

    newsletterApi
      .confirm(token)
      .then((sub) => {
        setStatus('success');
        setMessage(`Subscription confirmed for ${sub.email}. Welcome aboard!`);
      })
      .catch((err) => {
        setStatus('error');
        setMessage(err.response?.data?.message || 'Confirmation link is invalid or expired.');
      });
  }, [params]);

  return (
    <div className="flex min-h-screen items-center justify-center bg-[#F9FAFB] px-4 py-12">
      <Card className="w-full max-w-md space-y-4 text-center">
        <div className="flex justify-center">
          {status === 'success' && <CheckCircle2 className="h-10 w-10 text-emerald-600" />}
          {status === 'error' && <XCircle className="h-10 w-10 text-red-600" />}
        </div>
        <h1 className="text-xl font-bold text-[#15171A]">Newsletter Subscription</h1>
        <p className={`text-sm ${status === 'error' ? 'text-red-600' : 'text-[#52525B]'}`}>
          {message}
        </p>
        <Link to="/" className="block">
          <Button className="w-full">Back to Blogs</Button>
        </Link>
      </Card>
    </div>
  );
}
