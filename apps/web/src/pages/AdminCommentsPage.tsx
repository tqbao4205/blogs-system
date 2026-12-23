import { useCallback, useEffect, useMemo, useState } from 'react';
import { MessageSquare, Search } from 'lucide-react';
import { AdminLayout } from '../components/AdminLayout';
import { api, type ApiResponse } from '../lib/api';
import type { CommentItem } from '../lib/commentApi';

type StatusFilter = 'ALL' | 'VISIBLE' | 'HIDDEN' | 'DELETED';

function formatRelative(dateStr: string): string {
  const diffSec = Math.floor((Date.now() - new Date(dateStr).getTime()) / 1000);
  if (diffSec < 60) return 'just now';
  if (diffSec < 3600) return `${Math.floor(diffSec / 60)}m ago`;
  if (diffSec < 86400) return `${Math.floor(diffSec / 3600)}h ago`;
  return new Date(dateStr).toLocaleDateString();
}

export function AdminCommentsPage() {
  const [comments, setComments] = useState<CommentItem[]>([]);
  const [statusFilter, setStatusFilter] = useState<StatusFilter>('ALL');
  const [query, setQuery] = useState('');
  const [loading, setLoading] = useState(true);

  const loadComments = useCallback(() => {
    setLoading(true);
    const params = statusFilter === 'ALL' ? '' : `?status=${statusFilter}`;
    api
      .get<ApiResponse<CommentItem[]>>(`/admin/comments${params}`)
      .then((res) => setComments(res.data.data ?? []))
      .catch(() => setComments([]))
      .finally(() => setLoading(false));
  }, [statusFilter]);

  useEffect(() => {
    loadComments();
  }, [loadComments]);

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return comments;
    return comments.filter(
      (c) =>
        c.content.toLowerCase().includes(q) ||
        (c.authorName ?? '').toLowerCase().includes(q)
    );
  }, [comments, query]);

  return (
    <AdminLayout>
      <div className="mx-auto max-w-4xl">
        {/* Clean Ghost-style header */}
        <header className="mb-8 flex flex-col gap-4 border-b border-[#E5EFF5] pb-5 sm:flex-row sm:items-center sm:justify-between">
          <div>
            <h1 className="text-3xl font-bold tracking-tight text-[#15171A]">Comments</h1>
          </div>

          <div className="flex flex-wrap items-center gap-3">
            <div className="relative">
              <Search className="pointer-events-none absolute left-3 top-1/2 h-3.5 w-3.5 -translate-y-1/2 text-[#9AA6B2]" />
              <input
                type="text"
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder="Search comments..."
                className="h-8 w-44 rounded-md border border-[#DCE5EB] bg-white pl-8 pr-2.5 text-xs text-[#15171A] placeholder:text-[#9AA6B2] focus:border-[#15171A] focus:outline-none sm:w-52"
              />
            </div>

            <div className="flex items-center gap-1 rounded-md border border-[#DCE5EB] bg-[#FAFBFD] p-0.5">
              {(['ALL', 'VISIBLE', 'HIDDEN', 'DELETED'] as StatusFilter[]).map((s) => (
                <button
                  key={s}
                  type="button"
                  onClick={() => setStatusFilter(s)}
                  className={`rounded px-2.5 py-1 text-xs font-medium transition ${
                    statusFilter === s
                      ? 'bg-white text-[#15171A] shadow-sm'
                      : 'text-[#626D79] hover:text-[#15171A]'
                  }`}
                >
                  {s === 'ALL' ? 'All' : s.charAt(0) + s.slice(1).toLowerCase()}
                </button>
              ))}
            </div>
          </div>
        </header>

        {/* Ghost-style minimal feed */}
        {loading ? (
          <div className="py-20 text-center text-sm text-[#7C8B9A]">Loading comments...</div>
        ) : filtered.length === 0 ? (
          <div className="py-20 text-center">
            <MessageSquare className="mx-auto h-7 w-7 text-[#C5D2DB]" />
            <p className="mt-2.5 text-sm font-medium text-[#626D79]">No comments yet</p>
          </div>
        ) : (
          <div className="divide-y divide-[#EEF2F5]">
            {filtered.map((c) => (
              <article
                key={c.id}
                className={`group flex items-start gap-4 py-5 transition ${
                  c.status === 'DELETED' ? 'opacity-60' : ''
                }`}
              >
                {c.authorAvatar ? (
                  <img
                    src={c.authorAvatar}
                    alt={c.authorName ?? 'Author'}
                    className="mt-0.5 h-8 w-8 shrink-0 rounded-full object-cover"
                  />
                ) : (
                  <span className="mt-0.5 flex h-8 w-8 shrink-0 items-center justify-center rounded-full bg-[#F2F4F7] text-xs font-semibold text-[#394047]">
                    {(c.authorName ?? 'R').charAt(0).toUpperCase()}
                  </span>
                )}

                <div className="min-w-0 flex-1">
                  <div className="flex flex-wrap items-center gap-x-2 gap-y-0.5 text-xs">
                    <span className="font-semibold text-[#15171A]">
                      {c.authorName ?? `Reader ${c.authorId.slice(0, 6)}`}
                    </span>
                    <span className="text-[#9AA6B2]">·</span>
                    <span className="text-[#7C8B9A]">{formatRelative(c.createdAt)}</span>
                    {c.parentId && (
                      <>
                        <span className="text-[#9AA6B2]">·</span>
                        <span className="text-[#7C8B9A]">Reply</span>
                      </>
                    )}
                    {c.status === 'HIDDEN' && (
                      <span className="rounded bg-amber-50 px-1.5 py-0.5 text-[10px] font-semibold uppercase tracking-wide text-amber-700">
                        Hidden
                      </span>
                    )}
                    {c.status === 'DELETED' && (
                      <span className="rounded bg-rose-50 px-1.5 py-0.5 text-[10px] font-semibold uppercase tracking-wide text-rose-700">
                        Deleted
                      </span>
                    )}
                  </div>

                  <p className="mt-1.5 whitespace-pre-wrap text-[14px] leading-relaxed text-[#394047]">
                    {c.content}
                  </p>
                </div>
              </article>
            ))}
          </div>
        )}
      </div>
    </AdminLayout>
  );
}
