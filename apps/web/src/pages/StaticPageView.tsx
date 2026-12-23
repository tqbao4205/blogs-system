import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { ArrowLeft } from 'lucide-react';
import { api, type ApiResponse } from '../lib/api';

interface StaticPageDetail {
  id: string;
  title: string;
  slug: string;
  contentHtml: string;
  coverImageUrl: string | null;
}

export function StaticPageView() {
  const { slug } = useParams<{ slug: string }>();
  const [page, setPage] = useState<StaticPageDetail | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!slug) return;
    setLoading(true);
    api
      .get<ApiResponse<StaticPageDetail>>(`/pages/${slug}`)
      .then((res) => setPage(res.data.data))
      .catch(() => setPage(null))
      .finally(() => setLoading(false));
  }, [slug]);

  return (
    <div className="flex min-h-screen flex-col bg-white text-[#15171A]">
      <header className="border-b border-[#E5EFF5]">
        <div className="mx-auto flex h-16 max-w-4xl items-center justify-between px-6">
          <Link to="/" className="inline-flex items-center gap-1.5 text-sm font-medium text-[#626D79] hover:text-[#15171A]">
            <ArrowLeft className="h-4 w-4" />
            Home
          </Link>
          <div className="flex items-center gap-5 text-sm font-medium text-[#626D79]">
            <Link to="/pages/about" className="hover:text-[#15171A]">About</Link>
            <Link to="/pages/contact" className="hover:text-[#15171A]">Contact</Link>
          </div>
        </div>
      </header>

      <main className="mx-auto w-full max-w-3xl flex-1 px-6 py-12">
        {loading ? (
          <div className="py-20 text-center text-sm text-[#7C8B9A]">Loading page...</div>
        ) : !page ? (
          <div className="py-24 text-center">
            <h1 className="text-2xl font-bold">Page not found</h1>
            <Link to="/" className="mt-6 inline-block rounded-full bg-[#15171A] px-5 py-2 text-sm font-semibold text-white">
              Back to home
            </Link>
          </div>
        ) : (
          <article>
            <h1 className="text-4xl font-bold tracking-tight">{page.title}</h1>
            {page.coverImageUrl && (
              <img src={page.coverImageUrl} alt={page.title} className="my-8 w-full rounded-xl object-cover" />
            )}
            <div className="ghost-content mt-8" dangerouslySetInnerHTML={{ __html: page.contentHtml }} />
          </article>
        )}
      </main>

      <footer className="border-t border-[#E5EFF5] py-8">
        <div className="mx-auto flex max-w-4xl flex-wrap items-center justify-between gap-4 px-6 text-xs text-[#7C8B9A]">
          <span>© {new Date().getFullYear()} Blogs System</span>
          <div className="flex items-center gap-4">
            <Link to="/pages/about" className="hover:text-[#15171A]">About</Link>
            <Link to="/pages/contact" className="hover:text-[#15171A]">Contact</Link>
            <Link to="/pages/privacy" className="hover:text-[#15171A]">Privacy Policy</Link>
          </div>
        </div>
      </footer>
    </div>
  );
}
