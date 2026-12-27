import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { ArrowLeft, Bookmark, Check, Link2 } from 'lucide-react';
import { api, type ApiResponse } from '../lib/api';
import { bookmarkApi } from '../lib/bookmarkApi';
import { useAuth } from '../context/AuthContext';
import { useSiteSettings } from '../context/SiteSettingsContext';
import type { PostDetail, PostSummary } from '../lib/postApi';
import { CommentsSection } from '../components/CommentsSection';
import { NewsletterSubscribeBox } from '../components/NewsletterSubscribeBox';
import { Skeleton, Toast } from '../components/ui';
import { analyticsApi } from '../lib/analyticsApi';

interface TagItem {
  id: string;
  name: string;
  slug: string;
}

export function PostDetailPage() {
  const { slug } = useParams<{ slug: string }>();
  const navigate = useNavigate();
  const { isAuthenticated } = useAuth();
  const { settings } = useSiteSettings();
  const [post, setPost] = useState<PostDetail | null>(null);
  const [allTags, setAllTags] = useState<TagItem[]>([]);
  const [readNext, setReadNext] = useState<PostSummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [bookmarked, setBookmarked] = useState(false);
  const [bookmarkBusy, setBookmarkBusy] = useState(false);
  const [progress, setProgress] = useState(0);
  const [showHeaderTitle, setShowHeaderTitle] = useState(false);
  const [copied, setCopied] = useState(false);
  const [toast, setToast] = useState<string | null>(null);

  useEffect(() => {
    if (!slug) return;
    setLoading(true);
    Promise.all([
      api
        .get<ApiResponse<PostDetail>>(`/posts/${slug}`)
        .then((res) => res.data.data)
        .catch(() => null),
      api
        .get<ApiResponse<TagItem[]>>('/tags')
        .then((res) => res.data.data ?? [])
        .catch(() => [] as TagItem[]),
      api
        .get<ApiResponse<PostSummary[]>>('/posts', { params: { page: 1, limit: 4 } })
        .then((res) => res.data.data ?? [])
        .catch(() => [] as PostSummary[]),
    ])
      .then(([postData, tagList, latest]) => {
        setPost(postData);
        setAllTags(tagList);
        setReadNext(latest.filter((p) => p.slug !== slug).slice(0, 3));
      })
      .finally(() => setLoading(false));
  }, [slug]);

  useEffect(() => {
    if (post?.id) {
      analyticsApi.trackView(post.id);
    }
  }, [post?.id]);

  useEffect(() => {
    if (!isAuthenticated || !post?.id) {
      setBookmarked(false);
      return;
    }
    bookmarkApi
      .list()
      .then((items) => setBookmarked(items.some((item) => item.postId === post.id)))
      .catch(() => setBookmarked(false));
  }, [isAuthenticated, post?.id]);

  useEffect(() => {
    const onScroll = () => {
      const scrollTop = window.scrollY;
      const docHeight = document.documentElement.scrollHeight - window.innerHeight;
      const pct = docHeight > 0 ? Math.min(100, Math.max(0, (scrollTop / docHeight) * 100)) : 0;
      setProgress(pct);
      setShowHeaderTitle(scrollTop > 220);
    };
    window.addEventListener('scroll', onScroll, { passive: true });
    onScroll();
    return () => window.removeEventListener('scroll', onScroll);
  }, [post?.id]);

  const handleToggleBookmark = async () => {
    if (!post) return;
    if (!isAuthenticated) {
      navigate('/auth/login');
      return;
    }
    setBookmarkBusy(true);
    try {
      if (bookmarked) {
        await bookmarkApi.remove(post.id);
        setBookmarked(false);
      } else {
        await bookmarkApi.add(post.id);
        setBookmarked(true);
      }
    } finally {
      setBookmarkBusy(false);
    }
  };

  const handleCopyLink = async () => {
    try {
      await navigator.clipboard.writeText(window.location.href);
      setCopied(true);
      setToast('Link copied to clipboard');
      window.setTimeout(() => setCopied(false), 2000);
    } catch {
      setToast('Could not copy link');
    }
  };

  const postTags = post ? allTags.filter((t) => post.tagIds?.includes(t.id)) : [];

  return (
    <div className="min-h-screen bg-white text-ghost-ink">
      {/* Reading progress bar */}
      <div
        className="bg-ghost-brand fixed left-0 top-0 z-50 h-0.5 transition-[width] duration-100"
        style={{ width: `${progress}%` }}
      />

      {toast && <Toast message={toast} onClose={() => setToast(null)} />}

      <header className="sticky top-0 z-30 border-b border-ghost-line bg-white/90 backdrop-blur-md">
        <div className="mx-auto flex h-16 max-w-4xl items-center justify-between gap-4 px-6">
          <Link
            to="/"
            className="inline-flex shrink-0 items-center gap-1.5 text-sm font-medium text-[#626D79] transition hover:text-ghost-ink"
          >
            <ArrowLeft className="h-4 w-4" />
            All stories
          </Link>

          {post && showHeaderTitle ? (
            <span className="hidden truncate text-sm font-semibold text-ghost-ink md:block">
              {post.title}
            </span>
          ) : (
            <span className="hidden flex-1 md:block" />
          )}

          <div className="flex shrink-0 items-center gap-2.5">
            {post && (
              <>
                <button
                  type="button"
                  onClick={handleCopyLink}
                  aria-label="Copy link"
                  title="Copy link"
                  className="inline-flex items-center gap-1.5 rounded-full border border-[#DCE5EB] px-3 py-1.5 text-xs font-medium text-[#394047] transition hover:border-ghost-ink hover:text-ghost-ink"
                >
                  {copied ? <Check className="h-3.5 w-3.5 text-emerald-600" /> : <Link2 className="h-3.5 w-3.5" />}
                  <span className="hidden sm:inline">{copied ? 'Copied' : 'Share'}</span>
                </button>
                <button
                  type="button"
                  onClick={handleToggleBookmark}
                  disabled={bookmarkBusy}
                  aria-label={bookmarked ? 'Remove bookmark' : 'Bookmark post'}
                  className={`inline-flex items-center gap-1.5 rounded-full border px-3.5 py-1.5 text-xs font-semibold transition disabled:opacity-60 ${
                    bookmarked
                      ? 'border-ghost-ink bg-ghost-ink text-white'
                      : 'border-[#DCE5EB] text-[#394047] hover:border-ghost-ink hover:text-ghost-ink'
                  }`}
                >
                  <Bookmark className={`h-3.5 w-3.5 ${bookmarked ? 'fill-current' : ''}`} />
                  {bookmarked ? 'Saved' : 'Save'}
                </button>
              </>
            )}
            <Link to="/" className="hidden text-base font-bold tracking-tight sm:inline">
              {settings.siteTitle}
            </Link>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-[700px] px-6 py-12">
        {loading ? (
          <div className="space-y-6">
            <div className="space-y-3">
              <Skeleton className="h-10 w-11/12" />
              <Skeleton className="h-10 w-3/4" />
            </div>
            <Skeleton className="h-6 w-2/3" />
            <Skeleton className="h-4 w-44" />
            <Skeleton className="aspect-[16/9] w-full rounded-2xl" />
            <div className="space-y-3 pt-4">
              <Skeleton className="h-5 w-full" />
              <Skeleton className="h-5 w-full" />
              <Skeleton className="h-5 w-11/12" />
              <Skeleton className="h-5 w-4/5" />
            </div>
          </div>
        ) : !post ? (
          <div className="py-24 text-center">
            <h1 className="text-2xl font-bold">Post not found</h1>
            <p className="mt-2 text-sm text-[#7C8B9A]">This article may have been unpublished or removed.</p>
            <Link to="/" className="mt-6 inline-block rounded-full bg-ghost-ink px-5 py-2 text-sm font-semibold text-white">
              Back to home
            </Link>
          </div>
        ) : (
          <article>
            <header className="mb-8">
              {postTags.length > 0 && (
                <div className="mb-3 flex flex-wrap items-center gap-2">
                  {postTags.map((tag) => (
                    <Link
                      key={tag.id}
                      to={`/tags/${tag.slug}`}
                      className="text-ghost-brand text-xs font-bold uppercase tracking-wider hover:underline"
                    >
                      {tag.name}
                    </Link>
                  ))}
                </div>
              )}
              <h1 className="text-3xl font-bold leading-[1.18] tracking-tight text-ghost-ink sm:text-[42px]">
                {post.title}
              </h1>
              {post.excerpt && (
                <p className="mt-4 text-lg leading-relaxed text-[#54666D] sm:text-xl">
                  {post.excerpt}
                </p>
              )}
              <div className="mt-6 flex items-center gap-2 border-b border-ghost-line pb-6 text-xs font-medium text-[#7C8B9A]">
                <span>{post.readingTimeMin} min read</span>
                {post.publishedAt && (
                  <>
                    <span>·</span>
                    <time dateTime={post.publishedAt}>
                      {new Date(post.publishedAt).toLocaleDateString('en-US', {
                        month: 'short',
                        day: 'numeric',
                        year: 'numeric',
                      })}
                    </time>
                  </>
                )}
              </div>
            </header>

            {post.coverImageUrl && (
              <img
                src={post.coverImageUrl}
                alt={post.title}
                className="mb-10 w-full rounded-2xl object-cover shadow-sm"
              />
            )}

            <div
              className="ghost-content"
              dangerouslySetInnerHTML={{ __html: post.contentHtml }}
            />

            {/* End-of-article actions */}
            <div className="mt-12 flex flex-wrap items-center justify-between gap-3 border-y border-ghost-line py-5">
              <span className="text-xs font-medium text-ghost-muted">
                Enjoyed this story? Save it or share with others.
              </span>
              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={handleCopyLink}
                  className="inline-flex items-center gap-1.5 rounded-full border border-ghost-border bg-white px-3.5 py-1.5 text-xs font-medium text-ghost-ink transition hover:border-ghost-ink"
                >
                  {copied ? <Check className="h-3.5 w-3.5 text-emerald-600" /> : <Link2 className="h-3.5 w-3.5" />}
                  {copied ? 'Copied link' : 'Copy link'}
                </button>
                <button
                  type="button"
                  onClick={handleToggleBookmark}
                  disabled={bookmarkBusy}
                  className={`inline-flex items-center gap-1.5 rounded-full border px-3.5 py-1.5 text-xs font-semibold transition disabled:opacity-60 ${
                    bookmarked
                      ? 'border-ghost-ink bg-ghost-ink text-white'
                      : 'border-ghost-border bg-white text-ghost-ink hover:border-ghost-ink'
                  }`}
                >
                  <Bookmark className={`h-3.5 w-3.5 ${bookmarked ? 'fill-current' : ''}`} />
                  {bookmarked ? 'Saved' : 'Save story'}
                </button>
              </div>
            </div>

            {settings.commentsEnabled && <CommentsSection postId={post.id} />}
          </article>
        )}

        <NewsletterSubscribeBox />
      </main>

      {/* Read Next Section */}
      {readNext.length > 0 && (
        <section className="mt-14 border-t border-ghost-line bg-ghost-surface/50 py-14">
          <div className="mx-auto max-w-6xl px-6">
            <h2 className="mb-8 text-sm font-bold uppercase tracking-wider text-ghost-ink">
              Read Next
            </h2>
            <div className="grid gap-8 sm:grid-cols-2 lg:grid-cols-3">
              {readNext.map((item) => (
                <Link key={item.id} to={`/posts/${item.slug}`} className="group flex flex-col">
                  {item.coverImageUrl ? (
                    <div className="overflow-hidden rounded-xl bg-ghost-subtle">
                      <img
                        src={item.coverImageUrl}
                        alt={item.title}
                        loading="lazy"
                        className="aspect-[16/10] w-full object-cover transition-transform duration-500 group-hover:scale-[1.02]"
                      />
                    </div>
                  ) : (
                    <div className="aspect-[16/10] w-full rounded-xl bg-ghost-subtle" />
                  )}
                  <h3 className="mt-3 text-lg font-bold leading-snug text-ghost-ink group-hover:underline">
                    {item.title}
                  </h3>
                  <p className="mt-1.5 text-xs text-ghost-muted">
                    {item.readingTimeMin} min read
                  </p>
                </Link>
              ))}
            </div>
          </div>
        </section>
      )}

      <footer className="border-t border-ghost-line py-8">
        <div className="mx-auto flex max-w-4xl items-center justify-between px-6 text-xs text-[#7C8B9A]">
          <span>{settings.footerText}</span>
          <Link to="/" className="hover:text-ghost-ink">All stories</Link>
        </div>
      </footer>
    </div>
  );
}
