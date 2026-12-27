import { useCallback, useEffect, useMemo, useState } from 'react';
import { Mail, Plus, RefreshCw, Search, Send, Users, X } from 'lucide-react';
import { AdminLayout } from '../components/AdminLayout';
import { Skeleton } from '../components/ui';
import {
  newsletterApi,
  type CampaignItem,
  type SubscriberItem,
  type SubscriberStatus,
} from '../lib/newsletterApi';
import { api, type ApiResponse } from '../lib/api';
import type { PostSummary } from '../lib/postApi';

type ActiveTab = 'subscribers' | 'campaigns';
type SubFilter = 'ALL' | SubscriberStatus;

const SUB_STATUS_BADGE: Record<SubscriberStatus, string> = {
  ACTIVE: 'bg-emerald-50 text-emerald-700 ring-emerald-200',
  PENDING: 'bg-amber-50 text-amber-700 ring-amber-200',
  UNSUBSCRIBED: 'bg-gray-100 text-gray-600 ring-gray-200',
};

const CAMPAIGN_STATUS_BADGE: Record<CampaignItem['status'], string> = {
  SENT: 'bg-emerald-50 text-emerald-700 ring-emerald-200',
  SENDING: 'bg-blue-50 text-blue-700 ring-blue-200',
  DRAFT: 'bg-gray-100 text-gray-600 ring-gray-200',
  FAILED: 'bg-red-50 text-red-700 ring-red-200',
};

/**
 * Trang quản trị Newsletter (UC-66, UC-67, UC-68, UC-72) theo phong cách Ghost Admin.
 */
export function AdminNewsletterPage() {
  const [activeTab, setActiveTab] = useState<ActiveTab>('subscribers');
  const [subFilter, setSubFilter] = useState<SubFilter>('ALL');
  const [query, setQuery] = useState('');
  const [subscribers, setSubscribers] = useState<SubscriberItem[]>([]);
  const [campaigns, setCampaigns] = useState<CampaignItem[]>([]);
  const [posts, setPosts] = useState<PostSummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [retryingId, setRetryingId] = useState<string | null>(null);

  // Modal tạo campaign thủ công (UC-72)
  const [showModal, setShowModal] = useState(false);
  const [selectedPostId, setSelectedPostId] = useState('');
  const [subject, setSubject] = useState('');
  const [excerpt, setExcerpt] = useState('');
  const [sending, setSending] = useState(false);
  const [modalError, setModalError] = useState('');

  const loadAll = useCallback(() => {
    setLoading(true);
    Promise.all([
      newsletterApi.listSubscribers(subFilter === 'ALL' ? undefined : subFilter).catch(() => []),
      newsletterApi.listCampaigns().catch(() => []),
      api
        .get<ApiResponse<PostSummary[]>>('/posts?size=100')
        .then((res) => res.data.data ?? [])
        .catch(() => [] as PostSummary[]),
    ])
      .then(([subs, camps, postList]) => {
        setSubscribers(subs);
        setCampaigns(camps);
        setPosts(postList);
      })
      .finally(() => setLoading(false));
  }, [subFilter]);

  useEffect(() => {
    loadAll();
  }, [loadAll]);

  const filteredSubscribers = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return subscribers;
    return subscribers.filter((s) => s.email.toLowerCase().includes(q));
  }, [subscribers, query]);

  const handleSelectPost = (postId: string) => {
    setSelectedPostId(postId);
    const post = posts.find((p) => p.id === postId);
    if (post) {
      setSubject(post.title);
      setExcerpt(post.excerpt ?? '');
    }
  };

  const handleSendCampaign = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!subject.trim()) return;
    setSending(true);
    setModalError('');
    try {
      const linkedPost = posts.find((p) => p.id === selectedPostId);
      await newsletterApi.sendCampaign({
        postId: linkedPost?.id ?? null,
        subject: subject.trim(),
        postSlug: linkedPost?.slug ?? null,
        excerpt: excerpt.trim() || null,
      });
      setShowModal(false);
      setSelectedPostId('');
      setSubject('');
      setExcerpt('');
      setActiveTab('campaigns');
      loadAll();
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
      setModalError(msg || 'Failed to queue newsletter campaign.');
    } finally {
      setSending(false);
    }
  };

  const handleRetry = async (id: string) => {
    setRetryingId(id);
    try {
      await newsletterApi.retryCampaign(id);
      loadAll();
    } finally {
      setRetryingId(null);
    }
  };

  return (
    <AdminLayout>
      <div className="mx-auto max-w-5xl space-y-6">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <h1 className="text-2xl font-bold tracking-tight text-ghost-ink">Newsletter</h1>
            <p className="mt-1 text-sm text-ghost-muted">
              Manage subscribers and send newsletter campaigns.
            </p>
          </div>
          <button
            onClick={() => setShowModal(true)}
            className="inline-flex items-center gap-2 rounded-md bg-ghost-ink px-4 py-2 text-sm font-semibold text-white transition hover:bg-black"
          >
            <Plus className="h-4 w-4" />
            New Campaign
          </button>
        </div>

        {/* Tabs */}
        <div className="flex items-center gap-6 border-b border-ghost-border">
          <button
            onClick={() => setActiveTab('subscribers')}
            className={`inline-flex items-center gap-2 border-b-2 pb-3 text-sm font-medium transition ${
              activeTab === 'subscribers'
                ? 'border-ghost-ink text-ghost-ink'
                : 'border-transparent text-ghost-muted hover:text-ghost-ink'
            }`}
          >
            <Users className="h-4 w-4" />
            Subscribers ({subscribers.length})
          </button>
          <button
            onClick={() => setActiveTab('campaigns')}
            className={`inline-flex items-center gap-2 border-b-2 pb-3 text-sm font-medium transition ${
              activeTab === 'campaigns'
                ? 'border-ghost-ink text-ghost-ink'
                : 'border-transparent text-ghost-muted hover:text-ghost-ink'
            }`}
          >
            <Mail className="h-4 w-4" />
            Campaigns ({campaigns.length})
          </button>
        </div>

        {activeTab === 'subscribers' && (
          <div className="space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <div className="flex flex-wrap items-center gap-1.5">
                {(['ALL', 'ACTIVE', 'PENDING', 'UNSUBSCRIBED'] as SubFilter[]).map((status) => (
                  <button
                    key={status}
                    onClick={() => setSubFilter(status)}
                    className={`rounded-full px-3 py-1 text-xs font-medium transition ${
                      subFilter === status
                        ? 'bg-ghost-ink text-white'
                        : 'bg-white text-ghost-muted ring-1 ring-ghost-border hover:text-ghost-ink'
                    }`}
                  >
                    {status}
                  </button>
                ))}
              </div>
              <div className="relative">
                <Search className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-ghost-muted" />
                <input
                  value={query}
                  onChange={(e) => setQuery(e.target.value)}
                  placeholder="Search email..."
                  className="rounded-md border border-ghost-border bg-white py-1.5 pl-9 pr-3 text-sm outline-none focus:border-ghost-ink"
                />
              </div>
            </div>

            <div className="overflow-hidden rounded-lg border border-ghost-border bg-white">
              <table className="w-full text-left text-sm">
                <thead className="border-b border-ghost-border bg-gray-50 text-xs uppercase text-ghost-muted">
                  <tr>
                    <th className="px-4 py-3 font-medium">Email</th>
                    <th className="px-4 py-3 font-medium">Status</th>
                    <th className="px-4 py-3 font-medium">Subscribed</th>
                    <th className="px-4 py-3 font-medium">Confirmed</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-ghost-border">
                  {loading ? (
                    Array.from({ length: 4 }).map((_, i) => (
                      <tr key={i}>
                        <td className="px-4 py-3"><Skeleton className="h-4 w-48" /></td>
                        <td className="px-4 py-3"><Skeleton className="h-5 w-20 rounded-full" /></td>
                        <td className="px-4 py-3"><Skeleton className="h-4 w-32" /></td>
                        <td className="px-4 py-3"><Skeleton className="h-4 w-32" /></td>
                      </tr>
                    ))
                  ) : filteredSubscribers.length === 0 ? (
                    <tr>
                      <td colSpan={4} className="px-4 py-8 text-center text-ghost-muted">
                        No subscribers found.
                      </td>
                    </tr>
                  ) : (
                    filteredSubscribers.map((sub) => (
                      <tr key={sub.id} className="hover:bg-gray-50">
                        <td className="px-4 py-3 font-medium text-ghost-ink">{sub.email}</td>
                        <td className="px-4 py-3">
                          <span
                            className={`inline-flex rounded-full px-2.5 py-0.5 text-xs font-medium ring-1 ${
                              SUB_STATUS_BADGE[sub.status]
                            }`}
                          >
                            {sub.status}
                          </span>
                        </td>
                        <td className="px-4 py-3 text-ghost-muted">
                          {new Date(sub.createdAt).toLocaleString()}
                        </td>
                        <td className="px-4 py-3 text-ghost-muted">
                          {sub.confirmedAt ? new Date(sub.confirmedAt).toLocaleString() : '—'}
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {activeTab === 'campaigns' && (
          <div className="overflow-hidden rounded-lg border border-ghost-border bg-white">
            <table className="w-full text-left text-sm">
              <thead className="border-b border-ghost-border bg-gray-50 text-xs uppercase text-ghost-muted">
                <tr>
                  <th className="px-4 py-3 font-medium">Subject</th>
                  <th className="px-4 py-3 font-medium">Status</th>
                  <th className="px-4 py-3 font-medium">Sent / Failed</th>
                  <th className="px-4 py-3 font-medium">Created</th>
                  <th className="px-4 py-3 text-right font-medium">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-ghost-border">
                {loading ? (
                  Array.from({ length: 4 }).map((_, i) => (
                    <tr key={i}>
                      <td className="px-4 py-3"><Skeleton className="h-4 w-52" /></td>
                      <td className="px-4 py-3"><Skeleton className="h-5 w-16 rounded-full" /></td>
                      <td className="px-4 py-3"><Skeleton className="h-4 w-24" /></td>
                      <td className="px-4 py-3"><Skeleton className="h-4 w-32" /></td>
                      <td className="px-4 py-3 text-right"><Skeleton className="ml-auto h-6 w-14" /></td>
                    </tr>
                  ))
                ) : campaigns.length === 0 ? (
                  <tr>
                    <td colSpan={5} className="px-4 py-8 text-center text-ghost-muted">
                      No campaigns sent yet.
                    </td>
                  </tr>
                ) : (
                  campaigns.map((camp) => (
                    <tr key={camp.id} className="hover:bg-gray-50">
                      <td className="px-4 py-3 font-medium text-ghost-ink">{camp.subject}</td>
                      <td className="px-4 py-3">
                        <span
                          className={`inline-flex rounded-full px-2.5 py-0.5 text-xs font-medium ring-1 ${
                            CAMPAIGN_STATUS_BADGE[camp.status]
                          }`}
                        >
                          {camp.status}
                        </span>
                      </td>
                      <td className="px-4 py-3 text-ghost-muted">
                        {camp.sentCount} sent / {camp.failedCount} failed
                      </td>
                      <td className="px-4 py-3 text-ghost-muted">
                        {new Date(camp.createdAt).toLocaleString()}
                      </td>
                      <td className="px-4 py-3 text-right">
                        {camp.status === 'FAILED' ? (
                          <button
                            onClick={() => handleRetry(camp.id)}
                            disabled={retryingId === camp.id}
                            className="inline-flex items-center gap-1.5 rounded-md border border-ghost-border bg-white px-2.5 py-1 text-xs font-medium text-ghost-ink hover:bg-gray-50 disabled:opacity-50"
                          >
                            <RefreshCw className="h-3.5 w-3.5" />
                            {retryingId === camp.id ? 'Retrying...' : 'Retry'}
                          </button>
                        ) : (
                          <span className="text-xs text-ghost-muted">—</span>
                        )}
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Modal New Campaign (UC-72) */}
      {showModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4">
          <div className="w-full max-w-lg rounded-xl bg-white p-6 shadow-xl">
            <div className="mb-4 flex items-center justify-between">
              <h2 className="text-lg font-bold text-ghost-ink">Send Newsletter Campaign</h2>
              <button
                onClick={() => setShowModal(false)}
                className="rounded p-1 text-ghost-muted hover:bg-gray-100"
              >
                <X className="h-4 w-4" />
              </button>
            </div>
            <form onSubmit={handleSendCampaign} className="space-y-4">
              <div>
                <label className="mb-1 block text-xs font-medium text-ghost-muted">
                  Link a published post (optional)
                </label>
                <select
                  value={selectedPostId}
                  onChange={(e) => handleSelectPost(e.target.value)}
                  className="w-full rounded-md border border-ghost-border px-3 py-2 text-sm outline-none focus:border-ghost-ink"
                >
                  <option value="">— Custom standalone newsletter —</option>
                  {posts.map((p) => (
                    <option key={p.id} value={p.id}>
                      {p.title}
                    </option>
                  ))}
                </select>
              </div>
              <div>
                <label className="mb-1 block text-xs font-medium text-ghost-muted">
                  Email Subject *
                </label>
                <input
                  required
                  value={subject}
                  onChange={(e) => setSubject(e.target.value)}
                  placeholder="Weekly Engineering Digest"
                  className="w-full rounded-md border border-ghost-border px-3 py-2 text-sm outline-none focus:border-ghost-ink"
                />
              </div>
              <div>
                <label className="mb-1 block text-xs font-medium text-ghost-muted">
                  Short Excerpt / Message
                </label>
                <textarea
                  rows={3}
                  value={excerpt}
                  onChange={(e) => setExcerpt(e.target.value)}
                  placeholder="Highlight what subscribers will read..."
                  className="w-full rounded-md border border-ghost-border px-3 py-2 text-sm outline-none focus:border-ghost-ink"
                />
              </div>
              {modalError && <p className="text-xs text-red-600">{modalError}</p>}
              <div className="flex justify-end gap-2 pt-2">
                <button
                  type="button"
                  onClick={() => setShowModal(false)}
                  className="rounded-md border border-ghost-border px-4 py-2 text-sm font-medium text-ghost-ink hover:bg-gray-50"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={sending}
                  className="inline-flex items-center gap-2 rounded-md bg-ghost-ink px-4 py-2 text-sm font-semibold text-white hover:bg-black disabled:opacity-60"
                >
                  <Send className="h-4 w-4" />
                  {sending ? 'Queuing...' : 'Send to Active Subscribers'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </AdminLayout>
  );
}
