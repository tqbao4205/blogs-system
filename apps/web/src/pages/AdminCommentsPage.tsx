import { useCallback, useEffect, useMemo, useState } from 'react';
import { CheckCircle2, ExternalLink, Eye, EyeOff, Flag, MessageSquare, Search, Trash2, XCircle } from 'lucide-react';
import { AdminLayout } from '../components/AdminLayout';
import { api, type ApiResponse } from '../lib/api';
import type { CommentItem } from '../lib/commentApi';
import type { PostSummary } from '../lib/postApi';

type StatusFilter = 'ALL' | 'VISIBLE' | 'HIDDEN' | 'DELETED';
type ReportFilter = 'OPEN' | 'RESOLVED' | 'DISMISSED' | 'ALL';
type ActiveTab = 'comments' | 'reports';

interface CommentReportItem {
  id: string;
  commentId: string;
  reporterId: string;
  reason: string;
  status: 'OPEN' | 'RESOLVED' | 'DISMISSED';
  createdAt: string;
}

function formatRelative(dateStr: string): string {
  const diffSec = Math.floor((Date.now() - new Date(dateStr).getTime()) / 1000);
  if (diffSec < 60) return 'just now';
  if (diffSec < 3600) return `${Math.floor(diffSec / 60)}m ago`;
  if (diffSec < 86400) return `${Math.floor(diffSec / 3600)}h ago`;
  return new Date(dateStr).toLocaleDateString();
}

export function AdminCommentsPage() {
  const [comments, setComments] = useState<CommentItem[]>([]);
  const [reports, setReports] = useState<CommentReportItem[]>([]);
  const [activeTab, setActiveTab] = useState<ActiveTab>('comments');
  const [postsById, setPostsById] = useState<Map<string, PostSummary>>(new Map());
  const [statusFilter, setStatusFilter] = useState<StatusFilter>('ALL');
  const [reportFilter, setReportFilter] = useState<ReportFilter>('OPEN');
  const [postFilter, setPostFilter] = useState<string>('ALL');
  const [query, setQuery] = useState('');
  const [page, setPage] = useState(1);
  const PAGE_SIZE = 10;
  const [loading, setLoading] = useState(true);
  const [deleteTarget, setDeleteTarget] = useState<CommentItem | null>(null);

  const loadComments = useCallback(() => {
    setLoading(true);
    const params = statusFilter === 'ALL' ? '' : `?status=${statusFilter}`;
    Promise.all([
      api.get<ApiResponse<CommentItem[]>>(`/admin/comments${params}`).then((res) => res.data.data ?? []),
      api
        .get<ApiResponse<PostSummary[]>>('/posts?size=100')
        .then((res) => res.data.data ?? [])
        .catch(() => [] as PostSummary[]),
      api
        .get<ApiResponse<CommentReportItem[]>>('/admin/comments/reports')
        .then((res) => res.data.data ?? [])
        .catch(() => [] as CommentReportItem[]),
    ])
      .then(([list, posts, reportList]) => {
        setComments(list);
        setPostsById(new Map(posts.map((p) => [p.id, p])));
        setReports(reportList);
      })
      .catch(() => setComments([]))
      .finally(() => setLoading(false));
  }, [statusFilter]);

  useEffect(() => {
    loadComments();
  }, [loadComments]);

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    return comments.filter((c) => {
      if (postFilter !== 'ALL' && c.postId !== postFilter) return false;
      if (!q) return true;
      return (
        c.content.toLowerCase().includes(q) ||
        (c.authorName ?? '').toLowerCase().includes(q) ||
        (postsById.get(c.postId)?.title ?? '').toLowerCase().includes(q)
      );
    });
  }, [comments, query, postFilter, postsById]);

  const totalPages = Math.max(1, Math.ceil(filtered.length / PAGE_SIZE));
  const paginated = useMemo(
    () => filtered.slice((page - 1) * PAGE_SIZE, page * PAGE_SIZE),
    [filtered, page]
  );

  useEffect(() => {
    setPage(1);
  }, [statusFilter, postFilter, query]);

  const handleHide = async (id: string) => {
    await api.post(`/admin/comments/${id}/hide`);
    setComments((prev) => prev.map((c) => (c.id === id ? { ...c, status: 'HIDDEN' } : c)));
  };

  const handleUnhide = async (id: string) => {
    await api.post(`/admin/comments/${id}/unhide`);
    setComments((prev) => prev.map((c) => (c.id === id ? { ...c, status: 'VISIBLE' } : c)));
  };

  const handleConfirmDelete = async () => {
    if (!deleteTarget) return;
    await api.delete(`/admin/comments/${deleteTarget.id}`);
    setComments((prev) => prev.map((c) => (c.id === deleteTarget.id ? { ...c, status: 'DELETED' } : c)));
    setDeleteTarget(null);
  };

  const handleHideAndResolveGroup = async (commentId: string, groupReports: CommentReportItem[]) => {
    await api.post(`/admin/comments/${commentId}/hide`);
    const openIds = groupReports.filter((r) => r.status === 'OPEN').map((r) => r.id);
    await Promise.all(openIds.map((id) => api.post(`/admin/comments/reports/${id}/resolve?status=RESOLVED`)));
    setComments((prev) => prev.map((c) => (c.id === commentId ? { ...c, status: 'HIDDEN' } : c)));
    setReports((prev) => prev.map((r) => (openIds.includes(r.id) ? { ...r, status: 'RESOLVED' } : r)));
  };

  const handleDismissGroup = async (groupReports: CommentReportItem[]) => {
    const openIds = groupReports.filter((r) => r.status === 'OPEN').map((r) => r.id);
    await Promise.all(openIds.map((id) => api.post(`/admin/comments/reports/${id}/resolve?status=DISMISSED`)));
    setReports((prev) => prev.map((r) => (openIds.includes(r.id) ? { ...r, status: 'DISMISSED' } : r)));
  };

  const openReportCount = useMemo(() => reports.filter((r) => r.status === 'OPEN').length, [reports]);
  const commentsById = useMemo(() => new Map(comments.map((c) => [c.id, c])), [comments]);

  const groupedReports = useMemo(() => {
    const filteredReports = reportFilter === 'ALL' ? reports : reports.filter((r) => r.status === reportFilter);
    const groups = new Map<string, CommentReportItem[]>();
    for (const r of filteredReports) {
      const list = groups.get(r.commentId) ?? [];
      list.push(r);
      groups.set(r.commentId, list);
    }
    return Array.from(groups.entries()).map(([commentId, items]) => ({
      commentId,
      items,
      reasons: Array.from(new Set(items.map((i) => i.reason))),
      hasOpen: items.some((i) => i.status === 'OPEN'),
      latestAt: items[0].createdAt,
      status: items.some((i) => i.status === 'OPEN')
        ? 'OPEN'
        : items[0].status,
    }));
  }, [reports, reportFilter]);

  return (
    <AdminLayout>
      <div className="mx-auto max-w-4xl">
        {/* Clean 2-row Ghost-style header */}
        <header className="mb-6 flex items-end justify-between border-b border-[#E5EFF5]">
          <h1 className="pb-4 text-3xl font-bold tracking-tight text-[#15171A]">Comments</h1>
          <nav className="flex items-center gap-6" aria-label="Comments tabs">
            <button
              type="button"
              onClick={() => setActiveTab('comments')}
              className={`border-b-2 pb-4 text-sm font-semibold transition ${
                activeTab === 'comments'
                  ? 'border-[#15171A] text-[#15171A]'
                  : 'border-transparent text-[#626D79] hover:text-[#15171A]'
              }`}
            >
              All comments
            </button>
            <button
              type="button"
              onClick={() => setActiveTab('reports')}
              className={`inline-flex items-center gap-1.5 border-b-2 pb-4 text-sm font-semibold transition ${
                activeTab === 'reports'
                  ? 'border-[#15171A] text-[#15171A]'
                  : 'border-transparent text-[#626D79] hover:text-[#15171A]'
              }`}
            >
              Reported
              {openReportCount > 0 && (
                <span className="rounded-full bg-amber-100 px-1.5 py-0.5 text-[10px] font-bold text-amber-700">
                  {openReportCount}
                </span>
              )}
            </button>
          </nav>
        </header>

        {activeTab === 'comments' && (
          <div className="mb-4 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
            <div className="relative">
              <Search className="pointer-events-none absolute left-3 top-1/2 h-3.5 w-3.5 -translate-y-1/2 text-[#9AA6B2]" />
              <input
                type="text"
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder="Search comments..."
                className="h-9 w-full rounded-md border border-[#DCE5EB] bg-white pl-8 pr-3 text-xs text-[#15171A] placeholder:text-[#9AA6B2] focus:border-[#15171A] focus:outline-none sm:w-64"
              />
            </div>

            <div className="flex flex-wrap items-center gap-2.5">
              <select
                value={postFilter}
                onChange={(e) => setPostFilter(e.target.value)}
                aria-label="Filter by post"
                className="h-9 max-w-[210px] truncate rounded-md border border-[#DCE5EB] bg-white px-2.5 text-xs text-[#394047] focus:border-[#15171A] focus:outline-none"
              >
                <option value="ALL">All posts</option>
                {Array.from(postsById.values()).map((p) => (
                  <option key={p.id} value={p.id}>
                    {p.title}
                  </option>
                ))}
              </select>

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
          </div>
        )}

        {/* Ghost-style minimal feed */}
        {activeTab === 'reports' ? (
          <div>
            <div className="mb-4 flex items-center justify-end">
              <div className="flex items-center gap-1 rounded-md border border-[#DCE5EB] bg-[#FAFBFD] p-0.5">
                {(['OPEN', 'RESOLVED', 'DISMISSED', 'ALL'] as ReportFilter[]).map((rf) => (
                  <button
                    key={rf}
                    type="button"
                    onClick={() => setReportFilter(rf)}
                    className={`rounded px-2.5 py-1 text-xs font-medium transition ${
                      reportFilter === rf
                        ? 'bg-white text-[#15171A] shadow-sm'
                        : 'text-[#626D79] hover:text-[#15171A]'
                    }`}
                  >
                    {rf === 'ALL' ? 'All' : rf.charAt(0) + rf.slice(1).toLowerCase()}
                  </button>
                ))}
              </div>
            </div>

            {loading ? (
              <div className="py-20 text-center text-sm text-[#7C8B9A]">Loading reports...</div>
            ) : groupedReports.length === 0 ? (
              <div className="py-20 text-center">
                <Flag className="mx-auto h-7 w-7 text-[#C5D2DB]" />
                <p className="mt-2.5 text-sm font-medium text-[#626D79]">
                  No {reportFilter === 'ALL' ? '' : reportFilter.toLowerCase() + ' '}reports
                </p>
              </div>
            ) : (
              <div className="divide-y divide-[#EEF2F5]">
                {groupedReports.map((group) => {
                  const target = commentsById.get(group.commentId);
                  const post = target ? postsById.get(target.postId) : undefined;
                  return (
                    <div key={group.commentId} className="flex flex-col gap-3 py-5 sm:flex-row sm:items-start sm:justify-between">
                      <div className="min-w-0 flex-1">
                        <div className="flex flex-wrap items-center gap-2 text-xs">
                          <span className="inline-flex items-center gap-1 rounded bg-amber-50 px-2 py-0.5 font-semibold text-amber-700">
                            <Flag className="h-3 w-3" />
                            {group.items.length} {group.items.length === 1 ? 'report' : 'reports'}
                          </span>
                          {group.reasons.map((reason) => (
                            <span key={reason} className="rounded bg-[#F2F4F7] px-2 py-0.5 font-medium text-[#394047]">
                              {reason}
                            </span>
                          ))}
                          <span className="text-[#9AA6B2]">·</span>
                          <span className="text-[#7C8B9A]">{formatRelative(group.latestAt)}</span>
                          {post && (
                            <>
                              <span className="text-[#9AA6B2]">·</span>
                              <a
                                href={`/posts/${post.slug}`}
                                target="_blank"
                                rel="noreferrer"
                                className="inline-flex items-center gap-1 truncate font-medium text-[#626D79] hover:text-[#15171A]"
                              >
                                on “{post.title}”
                                <ExternalLink className="h-3 w-3 shrink-0" />
                              </a>
                            </>
                          )}
                          <span
                            className={`rounded px-1.5 py-0.5 text-[10px] font-semibold uppercase tracking-wide ${
                              group.status === 'OPEN'
                                ? 'bg-sky-50 text-sky-700'
                                : group.status === 'RESOLVED'
                                ? 'bg-emerald-50 text-emerald-700'
                                : 'bg-[#F2F4F7] text-[#626D79]'
                            }`}
                          >
                            {group.status}
                          </span>
                        </div>
                        <p className="mt-2 text-sm text-[#394047]">
                          {target ? target.content : `Comment ID: ${group.commentId}`}
                        </p>
                      </div>
                      {group.hasOpen && (
                        <div className="flex shrink-0 items-center gap-2">
                          <button
                            type="button"
                            onClick={() => void handleHideAndResolveGroup(group.commentId, group.items)}
                            className="inline-flex items-center gap-1 rounded-full bg-amber-600 px-3 py-1.5 text-xs font-semibold text-white hover:bg-amber-700"
                          >
                            <EyeOff className="h-3.5 w-3.5" />
                            Hide &amp; Resolve
                          </button>
                          <button
                            type="button"
                            onClick={() => void handleDismissGroup(group.items)}
                            className="inline-flex items-center gap-1 rounded-full border border-[#DCE5EB] px-3 py-1.5 text-xs font-medium text-[#626D79] hover:border-[#15171A] hover:text-[#15171A]"
                          >
                            <XCircle className="h-3.5 w-3.5" />
                            Dismiss
                          </button>
                        </div>
                      )}
                    </div>
                  );
                })}
              </div>
            )}
          </div>
        ) : loading ? (
          <div className="py-20 text-center text-sm text-[#7C8B9A]">Loading comments...</div>
        ) : filtered.length === 0 ? (
          <div className="py-20 text-center">
            <MessageSquare className="mx-auto h-7 w-7 text-[#C5D2DB]" />
            <p className="mt-2.5 text-sm font-medium text-[#626D79]">No comments yet</p>
          </div>
        ) : (
          <div className="divide-y divide-[#EEF2F5]">
            {paginated.map((c) => {
              const post = postsById.get(c.postId);
              return (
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
                      {post && (
                        <>
                          <span className="text-[#9AA6B2]">·</span>
                          <a
                            href={`/posts/${post.slug}`}
                            target="_blank"
                            rel="noreferrer"
                            className="inline-flex items-center gap-1 truncate font-medium text-[#626D79] hover:text-[#15171A]"
                          >
                            on “{post.title}”
                            <ExternalLink className="h-3 w-3 shrink-0" />
                          </a>
                        </>
                      )}
                      {c.parentId && (
                        <span className="rounded bg-[#F2F4F7] px-1.5 py-0.5 text-[10px] font-medium text-[#626D79]">
                          Reply
                        </span>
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

                  {/* Hover actions */}
                  <div className="flex shrink-0 items-center gap-1 opacity-0 transition group-hover:opacity-100">
                    {c.status === 'VISIBLE' && (
                      <button
                        type="button"
                        onClick={() => void handleHide(c.id)}
                        title="Hide comment"
                        className="rounded-md p-1.5 text-[#7C8B9A] hover:bg-amber-50 hover:text-amber-700"
                      >
                        <EyeOff className="h-4 w-4" />
                      </button>
                    )}
                    {c.status === 'HIDDEN' && (
                      <button
                        type="button"
                        onClick={() => void handleUnhide(c.id)}
                        title="Unhide comment"
                        className="rounded-md p-1.5 text-[#7C8B9A] hover:bg-emerald-50 hover:text-emerald-700"
                      >
                        <Eye className="h-4 w-4" />
                      </button>
                    )}
                    {c.status !== 'DELETED' && (
                      <button
                        type="button"
                        onClick={() => setDeleteTarget(c)}
                        title="Delete comment"
                        className="rounded-md p-1.5 text-[#7C8B9A] hover:bg-rose-50 hover:text-rose-700"
                      >
                        <Trash2 className="h-4 w-4" />
                      </button>
                    )}
                  </div>
                </article>
              );
            })}
            {totalPages > 1 && (
              <div className="flex flex-col items-center justify-between gap-3 py-5 sm:flex-row">
                <span className="text-xs text-[#7C8B9A]">
                  Showing {(page - 1) * PAGE_SIZE + 1}–{Math.min(page * PAGE_SIZE, filtered.length)} of {filtered.length}
                </span>
                <div className="flex items-center gap-1">
                  <button
                    type="button"
                    disabled={page === 1}
                    onClick={() => setPage((p) => Math.max(1, p - 1))}
                    className="rounded-md border border-[#DCE5EB] px-2.5 py-1 text-xs font-medium text-[#394047] transition hover:border-[#15171A] disabled:opacity-40"
                  >
                    Prev
                  </button>
                  {Array.from({ length: totalPages }, (_, i) => i + 1).map((n) => (
                    <button
                      key={n}
                      type="button"
                      onClick={() => setPage(n)}
                      className={`h-7 min-w-[28px] rounded-md px-2 text-xs font-semibold transition ${
                        n === page
                          ? 'bg-[#15171A] text-white'
                          : 'text-[#626D79] hover:bg-[#F2F4F7] hover:text-[#15171A]'
                      }`}
                    >
                      {n}
                    </button>
                  ))}
                  <button
                    type="button"
                    disabled={page === totalPages}
                    onClick={() => setPage((p) => Math.min(totalPages, p + 1))}
                    className="rounded-md border border-[#DCE5EB] px-2.5 py-1 text-xs font-medium text-[#394047] transition hover:border-[#15171A] disabled:opacity-40"
                  >
                    Next
                  </button>
                </div>
              </div>
            )}
          </div>
        )}
      </div>

      {/* Confirm delete modal */}
      {deleteTarget && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4 backdrop-blur-[1px]">
          <div className="w-full max-w-sm rounded-2xl bg-white p-6 shadow-xl" role="dialog" aria-modal="true">
            <h3 className="text-lg font-bold text-[#15171A]">Delete comment?</h3>
            <p className="mt-1.5 text-sm text-[#626D79]">
              This comment will be soft-deleted and hidden from readers immediately.
            </p>
            <div className="mt-5 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setDeleteTarget(null)}
                className="rounded-full border border-[#DCE5EB] px-4 py-1.5 text-xs font-medium text-[#626D79]"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={() => void handleConfirmDelete()}
                className="rounded-full bg-rose-600 px-4 py-1.5 text-xs font-semibold text-white hover:bg-rose-700"
              >
                Delete
              </button>
            </div>
          </div>
        </div>
      )}
    </AdminLayout>
  );
}
