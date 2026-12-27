import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { PublicLayout } from '../components/PublicLayout';
import { Skeleton } from '../components/ui';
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
    <PublicLayout>
      <div className="mx-auto w-full max-w-[700px] px-6 py-14">
        {loading ? (
          <div className="space-y-4">
            <Skeleton className="h-10 w-2/3" />
            <Skeleton className="h-5 w-full" />
            <Skeleton className="h-5 w-11/12" />
            <Skeleton className="h-5 w-4/5" />
          </div>
        ) : !page ? (
          <div className="py-20 text-center">
            <h1 className="text-2xl font-bold">Page not found</h1>
            <Link
              to="/"
              className="mt-6 inline-block rounded-full bg-ghost-ink px-5 py-2 text-sm font-semibold text-white"
            >
              Back to home
            </Link>
          </div>
        ) : (
          <article>
            <h1 className="text-4xl font-bold tracking-tight text-ghost-ink">{page.title}</h1>
            {page.coverImageUrl && (
              <img
                src={page.coverImageUrl}
                alt={page.title}
                className="my-8 w-full rounded-2xl object-cover shadow-sm"
              />
            )}
            <div className="ghost-content mt-8" dangerouslySetInnerHTML={{ __html: page.contentHtml }} />
          </article>
        )}
      </div>
    </PublicLayout>
  );
}
