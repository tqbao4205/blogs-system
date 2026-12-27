import { useEffect, useMemo, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { FileText, Hash, Search, X } from 'lucide-react';
import { api, type ApiResponse } from '../lib/api';
import type { PostSummary } from '../lib/postApi';

interface TagSummary {
  id: string;
  name: string;
  slug: string;
  postCount: number;
}

/**
 * Ghost Search Modal (⌘K / Ctrl+K) tìm kiếm đồng thời bài viết và tags bằng bàn phím.
 */
export function GhostSearchModal({ open, onClose }: { open: boolean; onClose: () => void }) {
  const navigate = useNavigate();
  const inputRef = useRef<HTMLInputElement>(null);
  const [query, setQuery] = useState('');
  const [posts, setPosts] = useState<PostSummary[]>([]);
  const [tags, setTags] = useState<TagSummary[]>([]);
  const [loading, setLoading] = useState(false);
  const [activeIndex, setActiveIndex] = useState(0);

  useEffect(() => {
    if (!open) return;
    setQuery('');
    setActiveIndex(0);
    setTimeout(() => inputRef.current?.focus(), 10);
    api
      .get<ApiResponse<TagSummary[]>>('/tags')
      .then((res) => setTags(res.data.data ?? []))
      .catch(() => setTags([]));
  }, [open]);

  useEffect(() => {
    if (!open) return;
    const trimmed = query.trim();
    const timer = window.setTimeout(async () => {
      setLoading(true);
      try {
        const res =
          trimmed.length >= 2
            ? await api.get<ApiResponse<PostSummary[]>>('/posts/search', {
                params: { q: trimmed, page: 1, limit: 6 },
              })
            : await api.get<ApiResponse<PostSummary[]>>('/posts', {
                params: { page: 1, limit: 5 },
              });
        setPosts(res.data.data ?? []);
        setActiveIndex(0);
      } catch {
        setPosts([]);
      } finally {
        setLoading(false);
      }
    }, 180);
    return () => window.clearTimeout(timer);
  }, [open, query]);

  const matchedTags = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return tags.slice(0, 4);
    return tags.filter((t) => t.name.toLowerCase().includes(q) || t.slug.includes(q)).slice(0, 4);
  }, [tags, query]);

  const flatResults = useMemo(() => {
    const items: { key: string; url: string }[] = [];
    for (const p of posts) items.push({ key: `post-${p.id}`, url: `/posts/${p.slug}` });
    for (const t of matchedTags) items.push({ key: `tag-${t.id}`, url: `/tags/${t.slug}` });
    return items;
  }, [posts, matchedTags]);

  useEffect(() => {
    if (!open) return;
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        e.preventDefault();
        onClose();
      } else if (e.key === 'ArrowDown') {
        e.preventDefault();
        setActiveIndex((prev) => (flatResults.length ? (prev + 1) % flatResults.length : 0));
      } else if (e.key === 'ArrowUp') {
        e.preventDefault();
        setActiveIndex((prev) =>
          flatResults.length ? (prev - 1 + flatResults.length) % flatResults.length : 0
        );
      } else if (e.key === 'Enter' && flatResults[activeIndex]) {
        e.preventDefault();
        navigate(flatResults[activeIndex].url);
        onClose();
      }
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [open, flatResults, activeIndex, navigate, onClose]);

  if (!open) return null;

  const go = (url: string) => {
    navigate(url);
    onClose();
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-start justify-center bg-black/40 px-4 pt-20 backdrop-blur-[2px]"
      role="dialog"
      aria-modal="true"
      aria-label="Search posts and tags"
      onClick={onClose}
    >
      <div
        className="w-full max-w-xl overflow-hidden rounded-2xl border border-ghost-line bg-white shadow-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-center gap-3 border-b border-ghost-line px-4 py-3.5">
          <Search className="h-4 w-4 shrink-0 text-ghost-muted" />
          <input
            ref={inputRef}
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search posts, topics..."
            className="flex-1 bg-transparent text-sm text-ghost-ink placeholder-[#9CA3AF] outline-none"
          />
          <button
            type="button"
            onClick={onClose}
            aria-label="Close search"
            className="rounded p-1 text-ghost-muted hover:bg-gray-100 hover:text-ghost-ink"
          >
            <X className="h-4 w-4" />
          </button>
        </div>

        <div className="max-h-[420px] overflow-y-auto p-2">
          {loading ? (
            <div className="px-4 py-8 text-center text-xs text-ghost-muted">Searching...</div>
          ) : posts.length === 0 && matchedTags.length === 0 ? (
            <div className="px-4 py-8 text-center text-xs text-ghost-muted">
              No results found for "{query}".
            </div>
          ) : (
            <div className="space-y-3">
              {posts.length > 0 && (
                <div>
                  <div className="px-3 py-1.5 text-[10px] font-semibold uppercase tracking-wider text-ghost-muted">
                    {query.trim().length >= 2 ? 'Posts' : 'Latest posts'}
                  </div>
                  {posts.map((p, idx) => (
                    <button
                      key={p.id}
                      type="button"
                      onClick={() => go(`/posts/${p.slug}`)}
                      className={`flex w-full items-start gap-3 rounded-lg px-3 py-2.5 text-left transition ${
                        activeIndex === idx ? 'bg-ghost-subtle' : 'hover:bg-ghost-surface'
                      }`}
                    >
                      <FileText className="mt-0.5 h-4 w-4 shrink-0 text-ghost-muted" />
                      <div className="min-w-0 flex-1">
                        <div className="truncate text-sm font-semibold text-ghost-ink">
                          {p.title}
                        </div>
                        {p.excerpt && (
                          <div className="mt-0.5 line-clamp-1 text-xs text-ghost-muted">
                            {p.excerpt}
                          </div>
                        )}
                      </div>
                    </button>
                  ))}
                </div>
              )}

              {matchedTags.length > 0 && (
                <div>
                  <div className="px-3 py-1.5 text-[10px] font-semibold uppercase tracking-wider text-ghost-muted">
                    Tags
                  </div>
                  {matchedTags.map((t, i) => {
                    const idx = posts.length + i;
                    return (
                      <button
                        key={t.id}
                        type="button"
                        onClick={() => go(`/tags/${t.slug}`)}
                        className={`flex w-full items-center justify-between rounded-lg px-3 py-2 text-left text-sm transition ${
                          activeIndex === idx ? 'bg-ghost-subtle' : 'hover:bg-ghost-surface'
                        }`}
                      >
                        <span className="flex items-center gap-2 font-medium text-ghost-ink">
                          <Hash className="h-3.5 w-3.5 text-ghost-brand" />
                          {t.name}
                        </span>
                        <span className="text-xs text-ghost-muted">{t.postCount} posts</span>
                      </button>
                    );
                  })}
                </div>
              )}
            </div>
          )}
        </div>

        <div className="flex items-center justify-between border-t border-ghost-line bg-ghost-surface px-4 py-2 text-[11px] text-ghost-muted">
          <span>Use ↑ ↓ to navigate · Enter to open</span>
          <span>Esc to close</span>
        </div>
      </div>
    </div>
  );
}
