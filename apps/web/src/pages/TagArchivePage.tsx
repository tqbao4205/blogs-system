import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Hash } from 'lucide-react';
import { PublicLayout } from '../components/PublicLayout';
import { NewsletterSubscribeBox } from '../components/NewsletterSubscribeBox';
import { EmptyState, Skeleton } from '../components/ui';
import { api, type ApiResponse } from '../lib/api';
import type { PostSummary } from '../lib/postApi';

interface TagDetail {
  id: string;
  name: string;
  slug: string;
  description?: string | null;
  postCount: number;
}

/**
 * Trang chuyên mục Tag (/tags/:slug) theo phong cách Ghost Archive.
 */
export function TagArchivePage() {
  const { slug } = useParams<{ slug: string }>();
  const [tag, setTag] = useState<TagDetail | null>(null);
  const [posts, setPosts] = useState<PostSummary[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!slug) return;
    setLoading(true);
    Promise.all([
      api
        .get<ApiResponse<TagDetail[]>>('/tags')
        .then((res) => (res.data.data ?? []).find((t) => t.slug === slug) ?? null)
        .catch(() => null),
      api
        .get<ApiResponse<PostSummary[]>>('/posts', { params: { tag: slug, page: 1, limit: 24 } })
        .then((res) => res.data.data ?? [])
        .catch(() => [] as PostSummary[]),
    ])
      .then(([foundTag, postList]) => {
        setTag(foundTag);
        setPosts(postList);
      })
      .finally(() => setLoading(false));
  }, [slug]);

  return (
    <PublicLayout>
      <section className="border-b border-ghost-line bg-ghost-surface/50 py-14">
        <div className="mx-auto max-w-3xl px-6 text-center">
          <div className="mx-auto mb-3 flex h-10 w-10 items-center justify-center rounded-full bg-white ring-1 ring-ghost-line">
            <Hash className="text-ghost-brand h-5 w-5" />
          </div>
          <h1 className="text-3xl font-bold tracking-tight text-ghost-ink sm:text-4xl">
            {tag?.name ?? slug}
          </h1>
          {tag?.description && (
            <p className="mx-auto mt-2 max-w-lg text-sm leading-relaxed text-[#54666D]">
              {tag.description}
            </p>
          )}
          <p className="mt-3 text-xs font-medium text-ghost-muted">
            {posts.length} {posts.length === 1 ? 'post' : 'posts'}
          </p>
        </div>
      </section>

      <div className="mx-auto max-w-6xl px-6 py-12">
        {loading ? (
          <div className="grid gap-10 sm:grid-cols-2 lg:grid-cols-3">
            {Array.from({ length: 3 }).map((_, i) => (
              <div key={i} className="space-y-3">
                <Skeleton className="aspect-[16/10] w-full rounded-xl" />
                <Skeleton className="h-6 w-4/5" />
                <Skeleton className="h-4 w-full" />
              </div>
            ))}
          </div>
        ) : posts.length === 0 ? (
          <EmptyState
            icon={<Hash className="h-5 w-5" />}
            title="No posts in this topic yet"
            description="Check back soon or browse all published stories."
            action={
              <Link
                to="/"
                className="rounded-full bg-ghost-ink px-5 py-2 text-sm font-semibold text-white"
              >
                All stories
              </Link>
            }
          />
        ) : (
          <div className="grid gap-10 sm:grid-cols-2 lg:grid-cols-3">
            {posts.map((post) => (
              <Link key={post.id} to={`/posts/${post.slug}`} className="group flex flex-col">
                {post.coverImageUrl ? (
                  <div className="overflow-hidden rounded-xl bg-ghost-subtle">
                    <img
                      src={post.coverImageUrl}
                      alt={post.title}
                      loading="lazy"
                      className="aspect-[16/10] w-full object-cover transition-transform duration-500 ease-out group-hover:scale-[1.02]"
                    />
                  </div>
                ) : (
                  <div className="aspect-[16/10] w-full rounded-xl bg-ghost-subtle" />
                )}
                <h2 className="mt-3.5 text-xl font-bold leading-snug tracking-tight group-hover:underline">
                  {post.title}
                </h2>
                {post.excerpt && (
                  <p className="mt-2 line-clamp-2 text-sm leading-relaxed text-[#54666D]">
                    {post.excerpt}
                  </p>
                )}
                <p className="mt-3 text-xs text-ghost-muted">
                  {post.readingTimeMin} min read
                  {post.publishedAt && ` · ${new Date(post.publishedAt).toLocaleDateString()}`}
                </p>
              </Link>
            ))}
          </div>
        )}

        <NewsletterSubscribeBox />
      </div>
    </PublicLayout>
  );
}
