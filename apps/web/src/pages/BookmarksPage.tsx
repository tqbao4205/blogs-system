import { useEffect, useMemo, useRef, useState } from 'react';
import { Link, Navigate } from 'react-router-dom';
import { ArrowLeft, Bookmark, RotateCcw, Search, Trash2, X } from 'lucide-react';
import { api, type ApiResponse } from '../lib/api';
import { bookmarkApi } from '../lib/bookmarkApi';
import { useAuth } from '../context/AuthContext';
import type { PostSummary } from '../lib/postApi';

interface BookmarkedPostView {
  postId: string;
  createdAt: string;
  post?: PostSummary;
}

type SortOrder = 'newest' | 'oldest';

export function BookmarksPage() {
  const { isAuthenticated } = useAuth();
  const [items, setItems] = useState<BookmarkedPostView[]>([]);
  const [loading, setLoading] = useState(true);
  const [query, setQuery] = useState('');
  const [sortOrder, setSortOrder] = useState<SortOrder>('newest');
  const [undoItem, setUndoItem] = useState<BookmarkedPostView | null>(null);
  const undoTimerRef = useRef<number | null>(null);

  useEffect(() => {
    if (!isAuthenticated) return;
    setLoading(true);
    Promise.all([
      bookmarkApi.list(),
      api
        .get<ApiResponse<PostSummary[]>>('/posts?size=100')
        .then((r) => r.data.data)
        .catch(() => [] as PostSummary[]),
    ])
      .then(([bookmarks, posts]) => {
        const postMap = new Map(posts.map((p) => [p.id, p]));
        setItems(
          bookmarks.map((b) => ({
            postId: b.postId,
            createdAt: b.createdAt,
            post: postMap.get(b.postId),
          }))
        );
      })
      .finally(() => setLoading(false));
  }, [isAuthenticated]);

  useEffect(() => {
    return () => {
      if (undoTimerRef.current) window.clearTimeout(undoTimerRef.current);
    };
  }, []);

  const filteredItems = useMemo(() => {
    const q = query.trim().toLowerCase();
    const list = q
      ? items.filter((item) => {
          const title = item.post?.title?.toLowerCase() ?? '';
          const excerpt = item.post?.excerpt?.toLowerCase() ?? '';
          return title.includes(q) || excerpt.includes(q);
        })
      : items;

    return [...list].sort((a, b) => {
      const diff = new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime();
      return sortOrder === 'newest' ? diff : -diff;
    });
  }, [items, query, sortOrder]);

  if (!isAuthenticated) {
    return <Navigate to="/auth/login" replace />;
  }

  const handleRemove = async (target: BookmarkedPostView) => {
    await bookmarkApi.remove(target.postId);
    setItems((prev) => prev.filter((item) => item.postId !== target.postId));
    setUndoItem(target);
    if (undoTimerRef.current) window.clearTimeout(undoTimerRef.current);
    undoTimerRef.current = window.setTimeout(() => setUndoItem(null), 5000);
  };

  const handleUndo = async () => {
    if (!undoItem) return;
    if (undoTimerRef.current) window.clearTimeout(undoTimerRef.current);
    const restored = await bookmarkApi.add(undoItem.postId);
    setItems((prev) => [{ ...undoItem, createdAt: restored.createdAt }, ...prev]);
    setUndoItem(null);
  };

  return (
    <div className="flex min-h-screen flex-col bg-white text-[#15171A]">
      <header className="sticky top-0 z-20 border-b border-ghost-line bg-white/90 backdrop-blur-md">
        <div className="mx-auto flex h-16 max-w-4xl items-center justify-between px-6">
          <Link to="/" className="inline-flex items-center gap-1.5 text-sm font-medium text-[#626D79] hover:text-[#15171A]">
            <ArrowLeft className="h-4 w-4" />
            Back to home
          </Link>
          <span className="text-base font-bold tracking-tight">Blogs System</span>
        </div>
      </header>

      <main className="mx-auto w-full max-w-4xl flex-1 px-6 py-12">
        <div className="mb-8 flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
          <div>
            <div className="flex items-center gap-2.5">
              <Bookmark className="h-6 w-6 text-[#15171A]" />
              <h1 className="text-3xl font-bold tracking-tight">Bookmarks</h1>
            </div>
            <p className="mt-1 text-sm text-[#7C8B9A]">
              {items.length} {items.length === 1 ? 'saved story' : 'saved stories'}
            </p>
          </div>

          {items.length > 0 && (
            <div className="flex items-center gap-2.5">
              <div className="relative">
                <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-[#9AA6B2]" />
                <input
                  type="text"
                  value={query}
                  onChange={(e) => setQuery(e.target.value)}
                  placeholder="Search saved..."
                  className="h-9 w-48 rounded-full border border-[#DCE5EB] bg-white pl-9 pr-3 text-sm text-[#15171A] placeholder:text-[#9AA6B2] focus:border-[#15171A] focus:outline-none sm:w-56"
                />
              </div>
              <button
                type="button"
                onClick={() => setSortOrder((s) => (s === 'newest' ? 'oldest' : 'newest'))}
                className="h-9 rounded-full border border-[#DCE5EB] px-3.5 text-xs font-semibold text-[#394047] transition hover:border-[#15171A] hover:text-[#15171A]"
              >
                {sortOrder === 'newest' ? 'Newest saved' : 'Oldest saved'}
              </button>
            </div>
          )}
        </div>

        {loading ? (
          <div className="divide-y divide-ghost-line rounded-2xl border border-ghost-line">
            {Array.from({ length: 4 }).map((_, i) => (
              <div key={i} className="flex items-center gap-4 p-5">
                <div className="hidden h-20 w-28 shrink-0 animate-pulse rounded-lg bg-gray-100 sm:block" />
                <div className="min-w-0 flex-1 space-y-2.5">
                  <div className="h-3 w-16 animate-pulse rounded bg-gray-100" />
                  <div className="h-5 w-3/4 animate-pulse rounded bg-gray-100" />
                  <div className="h-3.5 w-1/2 animate-pulse rounded bg-gray-100" />
                </div>
              </div>
            ))}
          </div>
        ) : items.length === 0 ? (
          <div className="rounded-2xl border border-[#E5EFF5] py-16 text-center">
            <p className="text-base font-medium text-[#394047]">No saved stories yet</p>
            <p className="mt-1 text-sm text-[#7C8B9A]">Click Save on any article to read it later.</p>
            <Link to="/" className="mt-5 inline-block rounded-full bg-[#15171A] px-5 py-2 text-sm font-semibold text-white">
              Browse stories
            </Link>
          </div>
        ) : filteredItems.length === 0 ? (
          <div className="rounded-2xl border border-[#E5EFF5] py-14 text-center">
            <p className="text-sm text-[#626D79]">No saved stories match "{query}".</p>
          </div>
        ) : (
          <div className="divide-y divide-[#E5EFF5] rounded-2xl border border-[#E5EFF5]">
            {filteredItems.map((item) => {
              const primaryTag = item.post?.tags?.[0];
              return (
                <div key={item.postId} className="flex items-center gap-4 p-5 transition hover:bg-[#FAFBFD]">
                  {item.post?.coverImageUrl ? (
                    <Link to={`/posts/${item.post.slug}`} className="hidden shrink-0 sm:block">
                      <img
                        src={item.post.coverImageUrl}
                        alt={item.post.title}
                        className="h-20 w-28 rounded-lg object-cover"
                        loading="lazy"
                      />
                    </Link>
                  ) : (
                    <div className="hidden h-20 w-28 shrink-0 items-center justify-center rounded-lg bg-[#F2F4F7] text-[#9AA6B2] sm:flex">
                      <Bookmark className="h-5 w-5" />
                    </div>
                  )}

                  <div className="min-w-0 flex-1">
                    {primaryTag && (
                      <span className="text-[11px] font-bold uppercase tracking-wider text-[#30CF43]">
                        {primaryTag.name}
                      </span>
                    )}
                    {item.post ? (
                      <>
                        <Link
                          to={`/posts/${item.post.slug}`}
                          className="block truncate text-lg font-bold text-[#15171A] hover:text-[#30CF43]"
                        >
                          {item.post.title}
                        </Link>
                        {item.post.excerpt && (
                          <p className="mt-1 line-clamp-1 text-sm text-[#54666D]">{item.post.excerpt}</p>
                        )}
                      </>
                    ) : (
                      <span className="text-sm font-medium italic text-[#7C8B9A]">
                        This story is no longer available
                      </span>
                    )}
                    <p className="mt-1.5 text-xs text-[#7C8B9A]">
                      Saved {new Date(item.createdAt).toLocaleDateString()}
                      {item.post?.readingTimeMin ? ` · ${item.post.readingTimeMin} min read` : ''}
                    </p>
                  </div>

                  <button
                    type="button"
                    onClick={() => handleRemove(item)}
                    aria-label="Remove bookmark"
                    className="inline-flex shrink-0 items-center gap-1.5 rounded-full border border-[#DCE5EB] px-3 py-1.5 text-xs font-medium text-[#626D79] transition hover:border-red-300 hover:text-red-600"
                  >
                    <Trash2 className="h-3.5 w-3.5" />
                    Remove
                  </button>
                </div>
              );
            })}
          </div>
        )}
      </main>

      <footer className="mt-12 border-t border-[#E5EFF5] py-8">
        <div className="mx-auto flex max-w-4xl items-center justify-between px-6 text-xs text-[#7C8B9A]">
          <span>© {new Date().getFullYear()} Blogs System</span>
          <Link to="/" className="hover:text-[#15171A]">All stories</Link>
        </div>
      </footer>

      {undoItem && (
        <div className="fixed bottom-6 left-1/2 z-30 flex -translate-x-1/2 items-center gap-3 rounded-full bg-[#15171A] px-5 py-2.5 text-sm text-white shadow-lg">
          <span>Removed from bookmarks</span>
          <button
            type="button"
            onClick={handleUndo}
            className="inline-flex items-center gap-1 font-semibold text-[#30CF43] hover:underline"
          >
            <RotateCcw className="h-3.5 w-3.5" />
            Undo
          </button>
          <button
            type="button"
            onClick={() => setUndoItem(null)}
            aria-label="Dismiss"
            className="ml-1 text-[#9AA6B2] hover:text-white"
          >
            <X className="h-4 w-4" />
          </button>
        </div>
      )}
    </div>
  );
}
