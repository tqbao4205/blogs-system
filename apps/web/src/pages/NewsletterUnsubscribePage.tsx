import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { MailMinus, XCircle } from 'lucide-react';
import { newsletterApi } from '../lib/newsletterApi';
import { Button, Card } from '../components/ui';

/**
 * Trang hủy đăng ký Newsletter (UC-29) khi người dùng bấm Unsubscribe trong email.
 */
export function NewsletterUnsubscribePage() {
  const [params] = useSearchParams();
  const [status, setStatus] = useState<'loading' | 'success' | 'error'>('loading');
  const [message, setMessage] = useState('Processing your unsubscribe request...');

  useEffect(() => {
    const token = params.get('token');
    if (!token) {
      setStatus('error');
      setMessage('Missing unsubscribe token.');
      return;
    }

    newsletterApi
      .unsubscribe(token)
      .then((sub) => {
        setStatus('success');
        setMessage(`${sub.email} has been unsubscribed from future newsletters.`);
      })
      .catch((err) => {
        setStatus('error');
        setMessage(err.response?.data?.message || 'Unsubscribe link is invalid or expired.');
      });
  }, [params]);

  return (
    <div className="flex min-h-screen items-center justify-center bg-[#F9FAFB] px-4 py-12">
      <Card className="w-full max-w-md space-y-4 text-center">
        <div className="flex justify-center">
          {status === 'success' && <MailMinus className="h-10 w-10 text-[#15171A]" />}
          {status === 'error' && <XCircle className="h-10 w-10 text-red-600" />}
        </div>
        <h1 className="text-xl font-bold text-[#15171A]">Unsubscribe</h1>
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
