import { useCallback, useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Activity,
  BarChart3,
  Download,
  Eye,
  FileText,
  Flag,
  Mail,
  MessageSquare,
  Pencil,
  RefreshCw,
  Users,
} from 'lucide-react';
import {
  Area,
  AreaChart,
  Bar,
  BarChart,
  CartesianGrid,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import { AdminLayout } from '../components/AdminLayout';
import { EmptyState, Skeleton } from '../components/ui';
import {
  analyticsApi,
  type AnalyticsOverview,
  type AnalyticsRange,
  type DailyPostView,
} from '../lib/analyticsApi';
import { newsletterApi, type CampaignItem } from '../lib/newsletterApi';
import { api, type ApiResponse } from '../lib/api';
import type { PostSummary } from '../lib/postApi';

const CAMPAIGN_STATUS_BADGE: Record<CampaignItem['status'], string> = {
  SENT: 'bg-emerald-50 text-emerald-700 ring-emerald-200',
  SENDING: 'bg-blue-50 text-blue-700 ring-blue-200',
  DRAFT: 'bg-gray-100 text-gray-600 ring-gray-200',
  FAILED: 'bg-red-50 text-red-700 ring-red-200',
};

const RANGES: { value: AnalyticsRange; label: string }[] = [
  { value: '7d', label: 'Last 7 days' },
  { value: '30d', label: 'Last 30 days' },
  { value: '90d', label: 'Last 90 days' },
  { value: 'all', label: 'All time' },
];

type ChartType = 'line' | 'bar';

/**
 * Trang Analytics Dashboard dành cho Admin (UC-69) theo phong cách Ghost.
 */
export function AdminAnalyticsPage() {
  const [range, setRange] = useState<AnalyticsRange>('30d');
  const [chartType, setChartType] = useState<ChartType>('line');
  const [overview, setOverview] = useState<AnalyticsOverview | null>(null);
  const [posts, setPosts] = useState<PostSummary[]>([]);
  const [campaigns, setCampaigns] = useState<CampaignItem[]>([]);
  const [memberCount, setMemberCount] = useState<number>(0);
  const [loading, setLoading] = useState(true);
  const [liveMode, setLiveMode] = useState(false);
  const [lastUpdated, setLastUpdated] = useState<string>('');

  const loadData = useCallback(() => {
    setLoading(true);
    Promise.all([
      analyticsApi.getOverview(range).catch(() => null),
      api
        .get<ApiResponse<PostSummary[]>>('/admin/posts?size=100')
        .then((r) => r.data.data ?? [])
        .catch(() => [] as PostSummary[]),
      api
        .get<ApiResponse<unknown[]>>('/admin/users')
        .then((r) => (r.data.data ?? []).length)
        .catch(() => 0),
      newsletterApi.listCampaigns().catch(() => [] as CampaignItem[]),
    ])
      .then(([analyticsData, postList, members, campaignList]) => {
        setOverview(analyticsData);
        setPosts(postList);
        setMemberCount(members);
        setCampaigns(campaignList.slice(0, 5));
        setLastUpdated(new Date().toLocaleTimeString());
      })
      .finally(() => setLoading(false));
  }, [range]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  useEffect(() => {
    if (!liveMode) return;
    const timer = window.setInterval(loadData, 30_000);
    return () => window.clearInterval(timer);
  }, [liveMode, loadData]);

  const postsById = useMemo(() => new Map(posts.map((p) => [p.id, p])), [posts]);

  const postCounts = useMemo(() => {
    let published = 0;
    let draft = 0;
    let scheduled = 0;
    for (const p of posts) {
      if (p.status === 'PUBLISHED') published++;
      else if (p.status === 'DRAFT') draft++;
      else if (p.status === 'SCHEDULED') scheduled++;
    }
    return { total: posts.length, published, draft, scheduled };
  }, [posts]);

  const maxDailyViews = useMemo(() => {
    if (!overview?.dailyViews.length) return 1;
    return Math.max(1, ...overview.dailyViews.map((d) => d.views));
  }, [overview]);

  const maxTopPostViews = useMemo(() => {
    if (!overview?.topPosts.length) return 1;
    return Math.max(1, overview.topPosts[0].views);
  }, [overview]);

  const viewsDelta = useMemo(() => {
    if (!overview || overview.range === 'all') return null;
    const prev = overview.previousViews;
    const curr = overview.totalViews;
    if (prev === 0) {
      return curr > 0 ? { pct: 100, positive: true } : { pct: 0, positive: true };
    }
    const pct = Math.round(((curr - prev) / prev) * 100);
    return { pct, positive: pct >= 0 };
  }, [overview]);

  const handleExportCsv = () => {
    if (!overview) return;
    const escapeCsv = (val: string) => `"${val.replace(/"/g, '""')}"`;
    const lines: string[] = ['Daily Views', 'date,views'];
    for (const d of overview.dailyViews) {
      lines.push(`${d.date},${d.views}`);
    }
    lines.push('', 'Top Posts', 'rank,postId,title,views');
    overview.topPosts.forEach((tp, idx) => {
      const title = postsById.get(tp.postId)?.title ?? '';
      lines.push(`${idx + 1},${tp.postId},${escapeCsv(title)},${tp.views}`);
    });
    const blob = new Blob([lines.join('\n')], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `analytics-${range}.csv`;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(url);
  };

  return (
    <AdminLayout>
      <div className="mx-auto max-w-6xl space-y-6">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <h1 className="text-2xl font-bold tracking-tight text-ghost-ink">Analytics</h1>
            <p className="mt-1 text-sm text-ghost-muted">
              Overview of readership, content growth, and community engagement.
              {lastUpdated && <span className="ml-2 text-xs">· Updated {lastUpdated}</span>}
            </p>
          </div>
          <div className="flex flex-wrap items-center gap-2">
            <button
              onClick={() => setLiveMode((prev) => !prev)}
              aria-pressed={liveMode}
              className={`inline-flex items-center gap-1.5 rounded-lg border px-3 py-1.5 text-xs font-medium transition ${
                liveMode
                  ? 'border-emerald-200 bg-emerald-50 text-emerald-700'
                  : 'border-ghost-border bg-white text-ghost-muted hover:text-ghost-ink'
              }`}
            >
              <span
                className={`h-2 w-2 rounded-full ${
                  liveMode ? 'animate-pulse bg-emerald-500' : 'bg-gray-300'
                }`}
              />
              Live (30s)
            </button>
            <button
              onClick={handleExportCsv}
              disabled={!overview}
              className="inline-flex items-center gap-1.5 rounded-lg border border-ghost-border bg-white px-3 py-1.5 text-xs font-medium text-ghost-ink transition hover:bg-gray-50 disabled:opacity-50"
            >
              <Download className="h-3.5 w-3.5" />
              Export CSV
            </button>
            <button
              onClick={loadData}
              disabled={loading}
              className="inline-flex items-center gap-1.5 rounded-lg border border-ghost-border bg-white px-3 py-1.5 text-xs font-medium text-ghost-ink transition hover:bg-gray-50 disabled:opacity-50"
            >
              <RefreshCw className={`h-3.5 w-3.5 ${loading ? 'animate-spin' : ''}`} />
              Refresh
            </button>
            <div className="flex items-center gap-1 rounded-lg border border-ghost-border bg-white p-1">
              {RANGES.map((r) => (
                <button
                  key={r.value}
                  onClick={() => setRange(r.value)}
                  className={`rounded-md px-3 py-1.5 text-xs font-medium transition ${
                    range === r.value
                      ? 'bg-ghost-ink text-white'
                      : 'text-ghost-muted hover:text-ghost-ink'
                  }`}
                >
                  {r.label}
                </button>
              ))}
            </div>
          </div>
        </div>

        {/* KPI Cards */}
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-5">
          <KpiCard
            icon={<Eye className="h-4 w-4 text-ghost-ink" />}
            label="Views in range"
            value={loading ? '—' : String(overview?.totalViews ?? 0)}
            delta={viewsDelta}
            rangeLabel={range}
          />
          <KpiCard
            icon={<FileText className="h-4 w-4 text-ghost-ink" />}
            label="Posts"
            value={String(postCounts.total)}
            sub={`${postCounts.published} pub · ${postCounts.draft} draft · ${postCounts.scheduled} sched`}
          />
          <KpiCard
            icon={<Users className="h-4 w-4 text-ghost-ink" />}
            label="Members"
            value={String(memberCount)}
          />
          <KpiCard
            icon={<Mail className="h-4 w-4 text-ghost-ink" />}
            label="Newsletter Active"
            value={loading ? '—' : String(overview?.activeSubscribers ?? 0)}
          />
          <KpiCard
            icon={<Flag className="h-4 w-4 text-ghost-ink" />}
            label="Open Reports"
            value={loading ? '—' : String(overview?.openReports ?? 0)}
          />
        </div>

        {/* Daily Views Chart */}
        <div className="rounded-xl border border-ghost-border bg-white p-6">
          <div className="mb-4 flex flex-wrap items-center justify-between gap-2">
            <div className="flex items-center gap-2">
              <BarChart3 className="h-4 w-4 text-ghost-ink" />
              <h2 className="text-sm font-semibold text-ghost-ink">Daily Post Views</h2>
              <span className="text-xs text-ghost-muted">
                ({overview?.dailyViews.length ?? 0} days · Peak {maxDailyViews}/day)
              </span>
            </div>
            <div className="flex items-center gap-1 rounded-md border border-ghost-border bg-gray-50 p-0.5">
              <button
                onClick={() => setChartType('line')}
                className={`inline-flex items-center gap-1 rounded px-2.5 py-1 text-xs font-medium transition ${
                  chartType === 'line' ? 'bg-white text-ghost-ink shadow-sm' : 'text-ghost-muted'
                }`}
              >
                <Activity className="h-3.5 w-3.5" />
                Line
              </button>
              <button
                onClick={() => setChartType('bar')}
                className={`inline-flex items-center gap-1 rounded px-2.5 py-1 text-xs font-medium transition ${
                  chartType === 'bar' ? 'bg-white text-ghost-ink shadow-sm' : 'text-ghost-muted'
                }`}
              >
                <BarChart3 className="h-3.5 w-3.5" />
                Bar
              </button>
            </div>
          </div>

          {loading ? (
            <div className="space-y-3 pt-2">
              <div className="flex h-[212px] items-end gap-2 border-b border-ghost-line pb-3">
                {[38, 62, 48, 76, 54, 88, 68, 92, 60, 74, 50, 82].map((h, i) => (
                  <div
                    key={i}
                    style={{ height: `${h}%` }}
                    className="flex-1 animate-pulse rounded-t bg-gray-100"
                  />
                ))}
              </div>
              <div className="flex justify-between">
                <Skeleton className="h-3 w-16" />
                <Skeleton className="h-3 w-16" />
                <Skeleton className="h-3 w-16" />
              </div>
            </div>
          ) : !overview?.dailyViews.length ? (
            <EmptyState
              icon={<BarChart3 className="h-5 w-5" />}
              title="No view data yet"
              description="Views will appear here automatically as readers open published posts."
            />
          ) : chartType === 'line' ? (
            <DailyLineChart data={overview.dailyViews} />
          ) : (
            <DailyBarChart data={overview.dailyViews} />
          )}
        </div>

        {/* Top 5 Posts & Recent 5 Comments */}
        <div className="grid gap-6 lg:grid-cols-2">
          <div className="rounded-xl border border-ghost-border bg-white p-6">
            <h2 className="mb-4 text-sm font-semibold text-ghost-ink">Top 5 Posts</h2>
            {!overview?.topPosts.length ? (
              <EmptyState
                icon={<FileText className="h-5 w-5" />}
                title="No post views recorded"
                description="Top performing posts in this range will appear here."
              />
            ) : (
              <ul className="space-y-3">
                {overview.topPosts.map((tp, idx) => {
                  const post = postsById.get(tp.postId);
                  const pct = Math.max(4, Math.round((tp.views / maxTopPostViews) * 100));
                  return (
                    <li key={tp.postId} className="space-y-1.5 text-sm">
                      <div className="flex items-center justify-between gap-3">
                        <div className="flex min-w-0 flex-1 items-center gap-2">
                          <span className="text-xs font-semibold text-ghost-muted">#{idx + 1}</span>
                          {post ? (
                            <Link
                              to={`/posts/${post.slug}`}
                              target="_blank"
                              className="truncate font-medium text-ghost-ink hover:underline"
                            >
                              {post.title}
                            </Link>
                          ) : (
                            <span className="truncate font-mono text-xs text-ghost-muted">
                              {tp.postId}
                            </span>
                          )}
                        </div>
                        <div className="flex shrink-0 items-center gap-2">
                          {post && (
                            <Link
                              to={`/admin/posts/${post.id}`}
                              title="Edit post"
                              className="rounded p-1 text-ghost-muted hover:bg-gray-100 hover:text-ghost-ink"
                            >
                              <Pencil className="h-3.5 w-3.5" />
                            </Link>
                          )}
                          <span className="rounded-full bg-gray-100 px-2.5 py-0.5 text-xs font-semibold text-ghost-ink">
                            {tp.views} views
                          </span>
                        </div>
                      </div>
                      <div className="h-1.5 w-full overflow-hidden rounded-full bg-gray-100">
                        <div
                          style={{ width: `${pct}%` }}
                          className="h-full rounded-full bg-ghost-ink/80"
                        />
                      </div>
                    </li>
                  );
                })}
              </ul>
            )}
          </div>

          <div className="rounded-xl border border-ghost-border bg-white p-6">
            <div className="mb-4 flex items-center justify-between">
              <div className="flex items-center gap-2">
                <MessageSquare className="h-4 w-4 text-ghost-ink" />
                <h2 className="text-sm font-semibold text-ghost-ink">Recent Comments</h2>
              </div>
              <Link to="/admin/comments" className="text-xs font-medium text-ghost-ink hover:underline">
                Moderate →
              </Link>
            </div>
            {!overview?.recentComments.length ? (
              <EmptyState
                icon={<MessageSquare className="h-5 w-5" />}
                title="No comments yet"
                description="Reader discussions will show up here for quick moderation."
              />
            ) : (
              <ul className="divide-y divide-ghost-border">
                {overview.recentComments.map((c) => {
                  const post = postsById.get(c.postId);
                  return (
                    <li key={c.id} className="py-2.5 text-sm">
                      <div className="flex items-center justify-between gap-2 text-xs text-ghost-muted">
                        <div className="flex items-center gap-2 truncate">
                          <span className="font-medium text-ghost-ink">
                            {c.authorName || 'Reader'}
                          </span>
                          <span
                            className={`rounded-full px-2 py-0.5 text-[10px] font-medium ${
                              c.status === 'VISIBLE'
                                ? 'bg-emerald-50 text-emerald-700'
                                : 'bg-amber-50 text-amber-700'
                            }`}
                          >
                            {c.status}
                          </span>
                          {post && (
                            <span className="truncate text-[11px] text-ghost-muted">
                              on <strong className="font-medium">{post.title}</strong>
                            </span>
                          )}
                        </div>
                        <span className="shrink-0">{new Date(c.createdAt).toLocaleDateString()}</span>
                      </div>
                      <p className="mt-1 line-clamp-1 text-xs text-ghost-muted">{c.content}</p>
                    </li>
                  );
                })}
              </ul>
            )}
          </div>
        </div>

        {/* Latest Newsletter Campaigns */}
        <div className="rounded-xl border border-ghost-border bg-white p-6">
          <div className="mb-4 flex items-center justify-between">
            <div className="flex items-center gap-2">
              <Mail className="h-4 w-4 text-ghost-ink" />
              <h2 className="text-sm font-semibold text-ghost-ink">Latest Newsletter Campaigns</h2>
            </div>
            <Link to="/admin/newsletter" className="text-xs font-medium text-ghost-ink hover:underline">
              Manage →
            </Link>
          </div>
          {!campaigns.length ? (
            <EmptyState
              icon={<Mail className="h-5 w-5" />}
              title="No newsletter campaigns yet"
              description="Send a manual digest or publish a post to trigger your first campaign."
            />
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-left text-sm">
                <thead className="border-b border-ghost-border text-xs uppercase text-ghost-muted">
                  <tr>
                    <th className="pb-2.5 pr-4 font-medium">Subject</th>
                    <th className="pb-2.5 pr-4 font-medium">Status</th>
                    <th className="pb-2.5 pr-4 font-medium">Sent</th>
                    <th className="pb-2.5 text-right font-medium">Created</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-ghost-border">
                  {campaigns.map((camp) => (
                    <tr key={camp.id} className="hover:bg-gray-50">
                      <td className="py-2.5 pr-4 font-medium text-ghost-ink">{camp.subject}</td>
                      <td className="py-2.5 pr-4">
                        <span
                          className={`inline-flex rounded-full px-2.5 py-0.5 text-[11px] font-medium ring-1 ${
                            CAMPAIGN_STATUS_BADGE[camp.status]
                          }`}
                        >
                          {camp.status}
                        </span>
                      </td>
                      <td className="py-2.5 pr-4 text-xs text-ghost-muted">
                        {camp.sentCount} sent
                      </td>
                      <td className="py-2.5 text-right text-xs text-ghost-muted">
                        {new Date(camp.createdAt).toLocaleDateString()}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </AdminLayout>
  );
}

const shortDateFormatter = new Intl.DateTimeFormat('en-US', {
  month: 'short',
  day: 'numeric',
});

function formatShortDate(dateStr: string): string {
  const parts = dateStr.split('-').map(Number);
  if (parts.length !== 3 || parts.some(Number.isNaN)) return dateStr;
  return shortDateFormatter.format(new Date(parts[0], parts[1] - 1, parts[2]));
}

function ChartTooltip({
  active,
  payload,
  label,
}: {
  active?: boolean;
  payload?: Array<{ value?: number }>;
  label?: string;
}) {
  if (!active || !payload?.length || !label) return null;
  const views = payload[0]?.value ?? 0;
  return (
    <div className="rounded-lg bg-[#15171A] px-3 py-2 text-xs text-white shadow-lg">
      <div className="text-[11px] text-gray-300">{formatShortDate(label)}</div>
      <div className="mt-0.5 font-semibold">
        {views.toLocaleString()} {views === 1 ? 'view' : 'views'}
      </div>
    </div>
  );
}

function DailyLineChart({ data }: { data: DailyPostView[] }) {
  return (
    <div className="h-[240px] w-full">
      <ResponsiveContainer width="100%" height={240}>
        <AreaChart data={data} margin={{ top: 10, right: 8, left: 0, bottom: 0 }}>
          <defs>
            <linearGradient id="viewsAreaGrad" x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stopColor="#15171A" stopOpacity={0.16} />
              <stop offset="100%" stopColor="#15171A" stopOpacity={0.0} />
            </linearGradient>
          </defs>
          <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#EEF2F6" />
          <XAxis
            dataKey="date"
            tickFormatter={formatShortDate}
            axisLine={false}
            tickLine={false}
            minTickGap={28}
            tick={{ fill: '#7C8B9A', fontSize: 11 }}
          />
          <YAxis
            allowDecimals={false}
            axisLine={false}
            tickLine={false}
            width={36}
            tick={{ fill: '#7C8B9A', fontSize: 11 }}
          />
          <Tooltip
            content={<ChartTooltip />}
            cursor={{ stroke: '#CBD5E1', strokeDasharray: '3 3' }}
          />
          <Area
            type="monotone"
            dataKey="views"
            stroke="#15171A"
            strokeWidth={2.2}
            fill="url(#viewsAreaGrad)"
            activeDot={{ r: 5, fill: '#15171A', stroke: '#ffffff', strokeWidth: 2 }}
            animationDuration={450}
          />
        </AreaChart>
      </ResponsiveContainer>
    </div>
  );
}

function DailyBarChart({ data }: { data: DailyPostView[] }) {
  return (
    <div className="h-[240px] w-full">
      <ResponsiveContainer width="100%" height={240}>
        <BarChart data={data} margin={{ top: 10, right: 8, left: 0, bottom: 0 }}>
          <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#EEF2F6" />
          <XAxis
            dataKey="date"
            tickFormatter={formatShortDate}
            axisLine={false}
            tickLine={false}
            minTickGap={28}
            tick={{ fill: '#7C8B9A', fontSize: 11 }}
          />
          <YAxis
            allowDecimals={false}
            axisLine={false}
            tickLine={false}
            width={36}
            tick={{ fill: '#7C8B9A', fontSize: 11 }}
          />
          <Tooltip content={<ChartTooltip />} cursor={{ fill: '#F4F5F7' }} />
          <Bar
            dataKey="views"
            fill="#15171A"
            radius={[6, 6, 0, 0]}
            maxBarSize={28}
            animationDuration={450}
          />
        </BarChart>
      </ResponsiveContainer>
    </div>
  );
}

function KpiCard({
  icon,
  label,
  value,
  sub,
  delta,
  rangeLabel,
}: {
  icon: React.ReactNode;
  label: string;
  value: string;
  sub?: string;
  delta?: { pct: number; positive: boolean } | null;
  rangeLabel?: string;
}) {
  return (
    <div className="rounded-xl border border-ghost-border bg-white p-4">
      <div className="flex items-center justify-between text-xs font-medium text-ghost-muted">
        <span>{label}</span>
        {icon}
      </div>
      <div className="mt-2 flex flex-wrap items-baseline gap-2">
        <span className="text-2xl font-bold tracking-tight text-ghost-ink tabular-nums">{value}</span>
        {delta && (
          <span
            className={`rounded-full px-1.5 py-0.5 text-[10px] font-semibold ${
              delta.positive ? 'bg-emerald-50 text-emerald-700' : 'bg-red-50 text-red-700'
            }`}
          >
            {delta.positive ? `+${delta.pct}%` : `${delta.pct}%`} vs prev {rangeLabel}
          </span>
        )}
      </div>
      {sub && <div className="mt-1 text-[11px] text-ghost-muted">{sub}</div>}
    </div>
  );
}
