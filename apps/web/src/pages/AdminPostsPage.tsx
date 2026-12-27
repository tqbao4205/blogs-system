import { useCallback, useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { ExternalLink, Plus, Search, Star } from 'lucide-react';
import { AdminLayout } from '../components/AdminLayout';
import { EmptyState, Skeleton, Toast } from '../components/ui';
import { fetchAdminPosts, type PostStatus, type PostSummary } from '../lib/postApi';

const TABS: { label: string; value?: PostStatus }[] = [
  { label: 'All posts', value: undefined },
  { label: 'Drafts', value: 'DRAFT' },
  { label: 'Scheduled', value: 'SCHEDULED' },
  { label: 'Published', value: 'PUBLISHED' },
  { label: 'Trash', value: 'TRASHED' },
];

const STATUS_STYLE: Record<PostStatus, { label: string; className: string }> = {
  DRAFT: { label: 'Draft', className: 'bg-[#F2F4F7] text-[#626D79]' },
  SCHEDULED: { label: 'Scheduled', className: 'bg-[#E8F3FF] text-[#1D4ED8]' },
  PUBLISHED: { label: 'Published', className: 'bg-[#E9F9EC] text-[#1E8E3E]' },
  TRASHED: { label: 'Trash', className: 'bg-[#FEECEC] text-[#C62828]' },
};

export function AdminPostsPage() {
  const navigate = useNavigate();
  const [posts, setPosts] = useState<PostSummary[]>([]);
  const [status, setStatus] = useState<PostStatus | undefined>(undefined);
  const [query, setQuery] = useState('');
  const [loading, setLoading] = useState(true);
  const [toast, setToast] = useState<{ tone: 'success' | 'danger'; message: string } | null>(null);

  const loadPosts = useCallback(async () => {
    setLoading(true);
    try {
      const data = await fetchAdminPosts({ status, q: query.trim() || undefined, limit: 50 });
      setPosts(data);
    } catch {
      setToast({ tone: 'danger', message: 'Could not load posts.' });
    } finally {
      setLoading(false);
    }
  }, [status, query]);

  useEffect(() => {
    const timer = setTimeout(() => {
      void loadPosts();
    }, 200);
    return () => clearTimeout(timer);
  }, [loadPosts]);

  return (
    <AdminLayout>
      {toast && (
        <Toast tone={toast.tone} message={toast.message} onClose={() => setToast(null)} />
      )}

      <div className="mx-auto max-w-5xl">
        {/* Ghost-style header */}
        <div className="mb-6 flex flex-wrap items-center justify-between gap-4">
          <h1 className="text-2xl font-bold tracking-tight text-ghost-ink">Posts</h1>

          <div className="flex items-center gap-3">
            <div className="relative">
              <Search className="pointer-events-none absolute left-2.5 top-1/2 h-3.5 w-3.5 -translate-y-1/2 text-[#7C8B9A]" />
              <input
                type="text"
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder="Search posts"
                className="h-9 w-52 rounded-md border border-[#E5EFF5] bg-white pl-8 pr-3 text-sm text-[#15171A] placeholder-[#9CA3AF] outline-none transition focus:border-[#15171A]"
              />
            </div>

            <button
              type="button"
              onClick={() => navigate('/admin/posts/new')}
              className="inline-flex h-9 items-center gap-1.5 rounded-md bg-[#15171A] px-3.5 text-sm font-semibold text-white transition hover:bg-[#2A2E33]"
            >
              <Plus className="h-4 w-4" />
              New post
            </button>
          </div>
        </div>

        {/* Quick stats */}
        <div className="mb-6 grid grid-cols-2 gap-4 sm:grid-cols-4">
          {[
            { label: 'Total posts', value: posts.length },
            { label: 'Published', value: posts.filter((p) => p.status === 'PUBLISHED').length },
            { label: 'Drafts', value: posts.filter((p) => p.status === 'DRAFT').length },
            { label: 'Featured', value: posts.filter((p) => p.featured).length },
          ].map((stat) => (
            <div key={stat.label} className="rounded-lg border border-[#E5EFF5] bg-white px-4 py-3.5">
              <div className="text-xs font-medium text-[#7C8B9A]">{stat.label}</div>
              <div className="mt-1 text-2xl font-bold tabular-nums text-[#15171A]">{stat.value}</div>
            </div>
          ))}
        </div>

        {/* Status tabs */}
        <div className="mb-4 flex items-center gap-1 border-b border-[#E5EFF5]">
          {TABS.map((tab) => {
            const active = status === tab.value;
            return (
              <button
                key={tab.label}
                type="button"
                onClick={() => setStatus(tab.value)}
                className={`border-b-2 px-3 py-2 text-sm font-medium transition ${
                  active
                    ? 'border-[#15171A] text-[#15171A]'
                    : 'border-transparent text-[#626D79] hover:text-[#15171A]'
                }`}
              >
                {tab.label}
              </button>
            );
          })}
        </div>

        {/* Posts list */}
        <div className="overflow-hidden rounded-lg border border-ghost-border bg-white">
          {loading ? (
            <div className="divide-y divide-ghost-border">
              {Array.from({ length: 5 }).map((_, i) => (
                <div key={i} className="flex items-center justify-between gap-4 px-5 py-4">
                  <div className="flex flex-1 items-center gap-4">
                    <Skeleton className="hidden h-10 w-16 shrink-0 rounded sm:block" />
                    <div className="flex-1 space-y-2">
                      <Skeleton className="h-4 w-2/3" />
                      <Skeleton className="h-3 w-1/3" />
                    </div>
                  </div>
                  <Skeleton className="h-5 w-16 rounded-full" />
                </div>
              ))}
            </div>
          ) : posts.length === 0 ? (
            <EmptyState
              title="No posts found"
              description="Start writing your first post using the New post button."
            />
          ) : (
            <div className="divide-y divide-[#EEF2F6]">
              {posts.map((post) => {
                const badge = STATUS_STYLE[post.status];
                return (
                  <div
                    key={post.id}
                    onClick={() => navigate(`/admin/posts/${post.id}`)}
                    className="flex cursor-pointer items-center justify-between gap-4 px-5 py-4 transition hover:bg-[#F9FAFB]"
                  >
                    <div className="flex min-w-0 flex-1 items-center gap-4">
                      {post.coverImageUrl && (
                        <img
                          src={post.coverImageUrl}
                          alt=""
                          className="hidden h-10 w-16 shrink-0 rounded object-cover sm:block"
                        />
                      )}
                      <div className="min-w-0 flex-1">
                        <div className="flex items-center gap-2">
                          <span className="truncate text-[15px] font-semibold text-[#15171A]">
                            {post.title}
                          </span>
                          {post.featured && (
                            <Star className="h-3.5 w-3.5 shrink-0 fill-[#F59E0B] text-[#F59E0B]" />
                          )}
                        </div>
                        <div className="mt-1 flex flex-wrap items-center gap-2 text-xs text-[#7C8B9A]">
                          <span>{post.slug}</span>
                          <span>•</span>
                          <span>{post.readingTimeMin} min read</span>
                          <span>•</span>
                          <span>Updated {new Date(post.updatedAt).toLocaleDateString()}</span>
                        </div>
                      </div>
                    </div>

                    <div className="flex shrink-0 items-center gap-2">
                      {post.status === 'PUBLISHED' && (
                        <a
                          href={`/posts/${post.slug}`}
                          target="_blank"
                          rel="noreferrer"
                          onClick={(e) => e.stopPropagation()}
                          className="rounded p-1.5 text-[#7C8B9A] transition hover:bg-[#F2F4F7] hover:text-[#15171A]"
                          title="View live post"
                        >
                          <ExternalLink className="h-3.5 w-3.5" />
                        </a>
                      )}
                      <span className={`rounded-full px-2.5 py-0.5 text-xs font-semibold ${badge.className}`}>
                        {badge.label}
                      </span>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </div>
      </div>
    </AdminLayout>
  );
}
