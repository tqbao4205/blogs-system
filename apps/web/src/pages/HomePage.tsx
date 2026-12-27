import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { PublicLayout } from '../components/PublicLayout';
import { NewsletterSubscribeBox } from '../components/NewsletterSubscribeBox';
import { Skeleton } from '../components/ui';
import { api, type ApiResponse } from '../lib/api';
import { useSiteSettings } from '../context/SiteSettingsContext';
import type { PostSummary } from '../lib/postApi';

interface TagItem {
  id: string;
  name: string;
  slug: string;
  postCount: number;
}

/**
 * Trang chủ theo bố cục tạp chí Ghost Source Theme:
 * Publication Hero -> Split Magazine Top (Featured + Latest list) -> Topic pills -> 3-col Grid.
 */
export function HomePage() {
  const { settings } = useSiteSettings();
  const [posts, setPosts] = useState<PostSummary[]>([]);
  const [featuredPosts, setFeaturedPosts] = useState<PostSummary[]>([]);
  const [tags, setTags] = useState<TagItem[]>([]);
  const [page, setPage] = useState(1);
  const [hasMore, setHasMore] = useState(false);
  const [loadingMore, setLoadingMore] = useState(false);
  const [loading, setLoading] = useState(true);
  const PAGE_SIZE = 6;

  useEffect(() => {
    setLoading(true);
    Promise.all([
      api
        .get<ApiResponse<TagItem[]>>('/tags')
        .then((res) => res.data.data ?? [])
        .catch(() => [] as TagItem[]),
      api
        .get<ApiResponse<PostSummary[]>>('/posts', { params: { featured: true, page: 1, limit: 5 } })
        .then((res) => res.data.data ?? [])
        .catch(() => [] as PostSummary[]),
      api
        .get<ApiResponse<PostSummary[]>>('/posts', { params: { page: 1, limit: PAGE_SIZE } })
        .then((res) => res.data.data ?? [])
        .catch(() => [] as PostSummary[]),
    ])
      .then(([tagList, featured, latest]) => {
        setTags(tagList);
        setFeaturedPosts(featured);
        setPosts(latest);
        setHasMore(latest.length === PAGE_SIZE);
      })
      .finally(() => setLoading(false));
  }, []);

  const handleLoadMore = async () => {
    const nextPage = page + 1;
    setLoadingMore(true);
    try {
      const res = await api.get<ApiResponse<PostSummary[]>>('/posts', {
        params: { page: nextPage, limit: PAGE_SIZE },
      });
      const items = res.data.data ?? [];
      setPosts((prev) => [...prev, ...items]);
      setPage(nextPage);
      setHasMore(items.length === PAGE_SIZE);
    } finally {
      setLoadingMore(false);
    }
  };

  const leadPost = featuredPosts[0] ?? posts[0] ?? null;
  const sidePosts = [...featuredPosts.slice(1), ...posts]
    .filter((p, idx, arr) => p.id !== leadPost?.id && arr.findIndex((x) => x.id === p.id) === idx)
    .slice(0, 4);

  const primaryTagFor = (post: PostSummary) =>
    tags.find((t) => post.tagIds?.includes(t.id)) ?? null;

  return (
    <PublicLayout>
      {/* Ghost Source Publication Hero */}
      <section className="border-b border-ghost-line bg-ghost-surface/50 py-14 sm:py-16">
        <div className="mx-auto max-w-3xl px-6 text-center">
          <h1 className="text-4xl font-bold tracking-tight text-ghost-ink sm:text-5xl">
            {settings.siteTitle}
          </h1>
          <p className="mx-auto mt-3 max-w-xl text-base leading-relaxed text-[#54666D] sm:text-lg">
            {settings.siteDescription}
          </p>
        </div>
      </section>

      <div className="mx-auto max-w-6xl px-6 py-12">
        {loading ? (
          <div className="space-y-12">
            <div className="grid gap-8 lg:grid-cols-12">
              <div className="space-y-4 lg:col-span-7">
                <Skeleton className="aspect-[16/10] w-full rounded-2xl" />
                <Skeleton className="h-4 w-20" />
                <Skeleton className="h-9 w-11/12" />
                <Skeleton className="h-4 w-4/5" />
              </div>
              <div className="space-y-5 lg:col-span-5">
                {Array.from({ length: 4 }).map((_, i) => (
                  <div key={i} className="space-y-2 border-b border-ghost-line pb-4">
                    <Skeleton className="h-3 w-16" />
                    <Skeleton className="h-5 w-11/12" />
                    <Skeleton className="h-3 w-24" />
                  </div>
                ))}
              </div>
            </div>
          </div>
        ) : posts.length === 0 && featuredPosts.length === 0 ? (
          <div className="py-20 text-center">
            <h2 className="text-2xl font-bold">No published posts yet</h2>
            <p className="mt-2 text-sm text-ghost-muted">
              Publish your first story in Admin → Posts.
            </p>
          </div>
        ) : (
          <>
            {/* Split Magazine Top Section */}
            {leadPost && (
              <section className="mb-14 grid gap-10 border-b border-ghost-line pb-14 lg:grid-cols-12">
                <Link to={`/posts/${leadPost.slug}`} className="group block lg:col-span-7">
                  {leadPost.coverImageUrl ? (
                    <div className="overflow-hidden rounded-2xl bg-ghost-subtle">
                      <img
                        src={leadPost.coverImageUrl}
                        alt={leadPost.title}
                        className="aspect-[16/10] w-full object-cover transition-transform duration-500 ease-out group-hover:scale-[1.02]"
                      />
                    </div>
                  ) : (
                    <div className="aspect-[16/10] w-full rounded-2xl bg-ghost-subtle" />
                  )}
                  <div className="mt-5">
                    {(() => {
                      const tag = primaryTagFor(leadPost);
                      return (
                        <span className="text-ghost-brand text-xs font-bold uppercase tracking-wider">
                          {tag ? tag.name : 'Featured'}
                        </span>
                      );
                    })()}
                    <h2 className="mt-2 text-3xl font-bold leading-tight tracking-tight text-ghost-ink group-hover:underline sm:text-4xl">
                      {leadPost.title}
                    </h2>
                    {leadPost.excerpt && (
                      <p className="mt-3 line-clamp-3 text-base leading-relaxed text-[#54666D]">
                        {leadPost.excerpt}
                      </p>
                    )}
                    <p className="mt-4 text-xs text-ghost-muted">
                      {leadPost.readingTimeMin} min read
                      {leadPost.publishedAt &&
                        ` · ${new Date(leadPost.publishedAt).toLocaleDateString('en-US', {
                          month: 'short',
                          day: 'numeric',
                          year: 'numeric',
                        })}`}
                    </p>
                  </div>
                </Link>

                {sidePosts.length > 0 && (
                  <div className="flex flex-col lg:col-span-5">
                    <div className="mb-4 text-xs font-bold uppercase tracking-wider text-ghost-muted">
                      Latest Highlights
                    </div>
                    <div className="divide-y divide-ghost-line">
                      {sidePosts.map((sp) => {
                        const tag = primaryTagFor(sp);
                        return (
                          <Link
                            key={sp.id}
                            to={`/posts/${sp.slug}`}
                            className="group flex items-start gap-4 py-4 first:pt-0 last:pb-0"
                          >
                            <div className="min-w-0 flex-1">
                              {tag && (
                                <span className="text-ghost-brand text-[11px] font-bold uppercase tracking-wider">
                                  {tag.name}
                                </span>
                              )}
                              <h3 className="mt-1 line-clamp-2 text-base font-bold leading-snug text-ghost-ink group-hover:underline">
                                {sp.title}
                              </h3>
                              <p className="mt-1.5 text-xs text-ghost-muted">
                                {sp.readingTimeMin} min read
                                {sp.publishedAt &&
                                  ` · ${new Date(sp.publishedAt).toLocaleDateString('en-US', {
                                    month: 'short',
                                    day: 'numeric',
                                  })}`}
                              </p>
                            </div>
                            {sp.coverImageUrl && (
                              <img
                                src={sp.coverImageUrl}
                                alt=""
                                loading="lazy"
                                className="h-16 w-24 shrink-0 rounded-lg object-cover transition group-hover:opacity-90"
                              />
                            )}
                          </Link>
                        );
                      })}
                    </div>
                  </div>
                )}
              </section>
            )}

            {/* Topic Pills */}
            {tags.length > 0 && (
              <div className="mb-8 flex flex-wrap items-center justify-between gap-4">
                <h2 className="text-sm font-bold uppercase tracking-wider text-ghost-ink">
                  Latest stories
                </h2>
                <div className="flex flex-wrap items-center gap-2">
                  {tags.slice(0, 8).map((tag) => (
                    <Link
                      key={tag.id}
                      to={`/tags/${tag.slug}`}
                      className="rounded-full border border-ghost-border bg-white px-3 py-1 text-xs font-medium text-[#394047] transition hover:border-ghost-ink hover:text-ghost-ink"
                    >
                      {tag.name}
                    </Link>
                  ))}
                </div>
              </div>
            )}

            {/* 3-Column Latest Stories Grid */}
            <div className="grid gap-10 sm:grid-cols-2 lg:grid-cols-3">
              {posts.map((post) => {
                const primaryTag = primaryTagFor(post);
                return (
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
                    {primaryTag && (
                      <span className="text-ghost-brand mt-3.5 text-[11px] font-bold uppercase tracking-wider">
                        {primaryTag.name}
                      </span>
                    )}
                    <h3 className="mt-1.5 text-xl font-bold leading-snug tracking-tight group-hover:underline">
                      {post.title}
                    </h3>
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
                );
              })}
            </div>

            {hasMore && (
              <div className="mt-12 text-center">
                <button
                  type="button"
                  onClick={() => void handleLoadMore()}
                  disabled={loadingMore}
                  className="rounded-full border border-ghost-border bg-white px-6 py-2.5 text-sm font-semibold text-ghost-ink transition hover:border-ghost-ink hover:bg-ghost-surface disabled:opacity-50"
                >
                  {loadingMore ? 'Loading...' : 'Load more stories'}
                </button>
              </div>
            )}
          </>
        )}

        <NewsletterSubscribeBox />
      </div>
    </PublicLayout>
  );
}
