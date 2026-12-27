import { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { Bookmark, Check, ChevronDown, LogOut, Search, User } from 'lucide-react';
import { api, type ApiResponse } from '../lib/api';
import { useAuth } from '../context/AuthContext';
import { NewsletterSubscribeBox } from '../components/NewsletterSubscribeBox';
import type { PostSummary } from '../lib/postApi';

export function HomePage() {
  const { isAuthenticated, logout } = useAuth();
  const [profile, setProfile] = useState<{ displayName: string; email: string; avatarUrl?: string | null } | null>(null);
  const [posts, setPosts] = useState<PostSummary[]>([]);
  const [featuredPosts, setFeaturedPosts] = useState<PostSummary[]>([]);
  const [featuredIndex, setFeaturedIndex] = useState(0);
  const [tags, setTags] = useState<{ id: string; name: string; slug: string; postCount: number }[]>([]);
  const [selectedTag, setSelectedTag] = useState<string>('');
  const [topicMenuOpen, setTopicMenuOpen] = useState(false);
  const topicMenuRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const onClickOutside = (e: MouseEvent) => {
      if (topicMenuRef.current && !topicMenuRef.current.contains(e.target as Node)) {
        setTopicMenuOpen(false);
      }
    };
    document.addEventListener('mousedown', onClickOutside);
    return () => document.removeEventListener('mousedown', onClickOutside);
  }, []);
  const [page, setPage] = useState(1);
  const [hasMore, setHasMore] = useState(false);
  const [loadingMore, setLoadingMore] = useState(false);
  const [navPages, setNavPages] = useState<{ slug: string; title: string }[]>([]);
  const [query, setQuery] = useState('');
  const [loading, setLoading] = useState(true);
  const PAGE_SIZE = 6;

  useEffect(() => {
    if (!isAuthenticated) {
      setProfile(null);
      return;
    }
    api.get<ApiResponse<{ displayName: string; email: string; avatarUrl?: string | null }>>('/profile/me')
      .then((res) => setProfile(res.data.data))
      .catch(() => setProfile(null));
  }, [isAuthenticated]);

  useEffect(() => {
    api.get<ApiResponse<{ slug: string; title: string }[]>>('/pages')
      .then((res) => setNavPages(res.data.data ?? []))
      .catch(() => setNavPages([]));
    api.get<ApiResponse<{ id: string; name: string; slug: string; postCount: number }[]>>('/tags')
      .then((res) => setTags(res.data.data ?? []))
      .catch(() => setTags([]));
    api.get<ApiResponse<PostSummary[]>>('/posts', { params: { featured: true, page: 1, limit: 5 } })
      .then((res) => {
        setFeaturedPosts(res.data.data ?? []);
        setFeaturedIndex(0);
      })
      .catch(() => setFeaturedPosts([]));
  }, []);

  useEffect(() => {
    if (featuredPosts.length <= 1) return;
    const timer = setInterval(() => {
      setFeaturedIndex((prev) => (prev + 1) % featuredPosts.length);
    }, 6000);
    return () => clearInterval(timer);
  }, [featuredPosts.length]);

  useEffect(() => {
    let active = true;
    const load = async () => {
      setLoading(true);
      setPage(1);
      try {
        const res = query.trim().length >= 2
          ? await api.get<ApiResponse<PostSummary[]>>('/posts/search', {
              params: { q: query.trim(), page: 1, limit: PAGE_SIZE },
            })
          : await api.get<ApiResponse<PostSummary[]>>('/posts', {
              params: { page: 1, limit: PAGE_SIZE, tag: selectedTag || undefined },
            });
        const items = res.data.data ?? [];
        if (active) {
          setPosts(items);
          setHasMore(items.length === PAGE_SIZE);
        }
      } catch {
        if (active) {
          setPosts([]);
          setHasMore(false);
        }
      } finally {
        if (active) setLoading(false);
      }
    };
    const delay = query.trim() ? 250 : 0;
    const timer = setTimeout(() => void load(), delay);
    return () => {
      active = false;
      clearTimeout(timer);
    };
  }, [query, selectedTag]);

  const handleLoadMore = async () => {
    const nextPage = page + 1;
    setLoadingMore(true);
    try {
      const res = query.trim().length >= 2
        ? await api.get<ApiResponse<PostSummary[]>>('/posts/search', {
            params: { q: query.trim(), page: nextPage, limit: PAGE_SIZE },
          })
        : await api.get<ApiResponse<PostSummary[]>>('/posts', {
            params: { page: nextPage, limit: PAGE_SIZE, tag: selectedTag || undefined },
          });
      const items = res.data.data ?? [];
      setPosts((prev) => [...prev, ...items]);
      setPage(nextPage);
      setHasMore(items.length === PAGE_SIZE);
    } finally {
      setLoadingMore(false);
    }
  };

  const featured = !query.trim() && !selectedTag ? (featuredPosts[featuredIndex] ?? null) : null;
  const rest = posts;

  return (
    <div className="min-h-screen bg-white text-[#15171A]">
      {/* Ghost Source-style 2-zone header: Brand + Pages left, Search + Actions right */}
      <header className="sticky top-0 z-30 border-b border-[#E5EFF5] bg-white/95 backdrop-blur-sm">
        <div className="mx-auto flex h-16 max-w-6xl items-center justify-between gap-6 px-6">
          <div className="flex min-w-0 items-center gap-8">
            <Link to="/" className="shrink-0 text-xl font-bold tracking-tight text-[#15171A]">
              Blogs System
            </Link>
            {navPages.length > 0 && (
              <nav className="hidden items-center gap-6 md:flex">
                {navPages.map((p) => (
                  <Link
                    key={p.slug}
                    to={`/pages/${p.slug}`}
                    className="whitespace-nowrap text-[14px] font-medium text-[#54666D] transition hover:text-[#15171A]"
                  >
                    {p.title}
                  </Link>
                ))}
              </nav>
            )}
          </div>

          <div className="flex shrink-0 items-center gap-3">
            <div className="relative hidden sm:block">
              <Search className="pointer-events-none absolute left-3 top-1/2 h-3.5 w-3.5 -translate-y-1/2 text-[#7C8B9A]" />
              <input
                type="text"
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder="Search posts..."
                className="h-9 w-52 rounded-full border border-[#E5EFF5] bg-[#F9FAFB] pl-8 pr-3 text-sm outline-none transition focus:border-[#15171A] focus:bg-white"
              />
            </div>
            {isAuthenticated ? (
              <div className="group relative">
                <button
                  type="button"
                  className="flex h-9 w-9 overflow-hidden rounded-full border border-[#DDE1E5] transition hover:ring-2 hover:ring-[#15171A]/15"
                  aria-label="Account menu"
                >
                  <img
                    src={
                      profile?.avatarUrl ||
                      `https://ui-avatars.com/api/?name=${encodeURIComponent(profile?.displayName || 'U')}&background=15171a&color=fff&size=80`
                    }
                    alt={profile?.displayName || 'Account'}
                    className="h-full w-full object-cover"
                  />
                </button>
                <div className="invisible absolute right-0 top-full z-40 w-52 pt-2 opacity-0 transition-all duration-150 group-hover:visible group-hover:opacity-100">
                  <div className="overflow-hidden rounded-lg border border-[#E5EFF5] bg-white py-1.5 shadow-lg">
                    {profile && (
                      <div className="border-b border-[#EEF2F6] px-3.5 py-2">
                        <div className="truncate text-sm font-semibold text-[#15171A]">{profile.displayName}</div>
                        <div className="truncate text-xs text-[#7C8B9A]">{profile.email}</div>
                      </div>
                    )}
                    <Link
                      to="/account"
                      className="flex items-center gap-2 px-3.5 py-2 text-sm text-[#394047] transition hover:bg-[#F2F4F7] hover:text-[#15171A]"
                    >
                      <User className="h-4 w-4 text-[#7C8B9A]" />
                      Update profile
                    </Link>
                    <Link
                      to="/bookmarks"
                      className="flex items-center gap-2 px-3.5 py-2 text-sm text-[#394047] transition hover:bg-[#F2F4F7] hover:text-[#15171A]"
                    >
                      <Bookmark className="h-4 w-4 text-[#7C8B9A]" />
                      Bookmarks
                    </Link>
                    <button
                      type="button"
                      onClick={() => void logout(false)}
                      className="flex w-full items-center gap-2 px-3.5 py-2 text-left text-sm text-[#E53935] transition hover:bg-[#FFF5F5]"
                    >
                      <LogOut className="h-4 w-4" />
                      Logout
                    </button>
                  </div>
                </div>
              </div>
            ) : (
              <Link
                to="/auth/login"
                className="whitespace-nowrap rounded-full bg-[#15171A] px-4 py-1.5 text-sm font-semibold text-white transition hover:bg-[#2A2E33]"
              >
                Sign in
              </Link>
            )}
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-6xl px-6 py-10">
        {loading && posts.length === 0 ? (
          <div className="py-20 text-center text-sm text-[#7C8B9A]">Loading stories...</div>
        ) : posts.length === 0 && featuredPosts.length === 0 ? (
          <div className="py-24 text-center">
            <h2 className="text-2xl font-bold">No published posts yet</h2>
            <p className="mt-2 text-sm text-[#7C8B9A]">
              {query ? 'Try a different keyword.' : 'Publish your first story in Admin → Posts.'}
            </p>
          </div>
        ) : (
          <>
            {/* Smooth 60fps CSS crossfade Featured Carousel */}
            {featuredPosts.length > 0 && !query.trim() && !selectedTag && (
              <div className="relative mb-12">
                <div className="relative min-h-[300px] md:min-h-[340px]">
                  {featuredPosts.map((fp, idx) => {
                    const active = idx === featuredIndex;
                    return (
                      <Link
                        key={fp.id}
                        to={`/posts/${fp.slug}`}
                        aria-hidden={!active}
                        className={`group grid gap-8 overflow-hidden transition-all duration-700 ease-in-out md:grid-cols-2 md:items-center ${
                          active
                            ? 'relative z-10 opacity-100'
                            : 'pointer-events-none absolute inset-0 z-0 opacity-0'
                        }`}
                      >
                        {fp.coverImageUrl ? (
                          <img
                            src={fp.coverImageUrl}
                            alt={fp.title}
                            className="aspect-[16/10] w-full rounded-xl object-cover transition-transform duration-700 group-hover:scale-[1.01]"
                          />
                        ) : (
                          <div className="aspect-[16/10] w-full rounded-xl bg-[#F2F4F7]" />
                        )}
                        <div className="flex min-h-[240px] flex-col justify-center">
                          <span className="text-xs font-semibold uppercase tracking-wider text-[#30CF43]">
                            Featured
                          </span>
                          <h1 className="mt-2 line-clamp-2 text-3xl font-bold leading-tight tracking-tight group-hover:underline md:text-4xl">
                            {fp.title}
                          </h1>
                          {fp.excerpt && (
                            <p className="mt-4 line-clamp-3 text-base leading-relaxed text-[#54666D]">
                              {fp.excerpt}
                            </p>
                          )}
                          <p className="mt-5 text-xs text-[#7C8B9A]">
                            {fp.readingTimeMin} min read
                            {fp.publishedAt && ` · ${new Date(fp.publishedAt).toLocaleDateString()}`}
                          </p>
                        </div>
                      </Link>
                    );
                  })}
                </div>
                {featuredPosts.length > 1 && (
                  <div className="mt-4 flex items-center justify-center gap-2 md:justify-end">
                    {featuredPosts.map((fp, idx) => (
                      <button
                        key={fp.id}
                        type="button"
                        onClick={() => setFeaturedIndex(idx)}
                        aria-label={`Show featured post ${idx + 1}`}
                        className={`h-2 rounded-full transition-all duration-300 ${
                          idx === featuredIndex
                            ? 'w-6 bg-[#15171A]'
                            : 'w-2 bg-[#D0D7DE] hover:bg-[#9CA3AF]'
                        }`}
                      />
                    ))}
                  </div>
                )}
              </div>
            )}

            {/* Custom Ghost-style topic filter dropdown */}
            {tags.length > 0 && !query.trim() && (
              <div className="mb-8 flex items-center justify-between gap-4 border-b border-[#EEF2F6] pb-4">
                <span className="text-sm font-semibold text-[#15171A]">
                  {selectedTag
                    ? tags.find((t) => t.slug === selectedTag)?.name || 'Filtered posts'
                    : 'Latest stories'}
                </span>
                <div ref={topicMenuRef} className="relative">
                  <button
                    type="button"
                    onClick={() => setTopicMenuOpen((v) => !v)}
                    className="inline-flex h-9 items-center gap-2 rounded-full border border-[#DDE1E5] bg-white px-4 text-xs font-semibold text-[#15171A] shadow-sm transition hover:border-[#15171A]"
                    aria-label="Filter by tag"
                  >
                    <span>
                      {selectedTag
                        ? tags.find((t) => t.slug === selectedTag)?.name ?? 'All topics'
                        : 'All topics'}
                    </span>
                    <ChevronDown
                      className={`h-3.5 w-3.5 text-[#626D79] transition-transform duration-200 ${
                        topicMenuOpen ? 'rotate-180' : ''
                      }`}
                    />
                  </button>

                  {topicMenuOpen && (
                    <div className="absolute right-0 top-full z-30 mt-2 max-h-72 w-56 overflow-y-auto rounded-xl border border-[#E5EFF5] bg-white p-1.5 shadow-xl">
                      <button
                        type="button"
                        onClick={() => {
                          setSelectedTag('');
                          setTopicMenuOpen(false);
                        }}
                        className={`flex w-full items-center justify-between rounded-lg px-3 py-2 text-left text-xs font-medium transition ${
                          selectedTag === ''
                            ? 'bg-[#F2F4F7] font-semibold text-[#15171A]'
                            : 'text-[#54666D] hover:bg-[#F9FAFB] hover:text-[#15171A]'
                        }`}
                      >
                        <span>All topics</span>
                        {selectedTag === '' && <Check className="h-3.5 w-3.5 text-[#30CF43]" />}
                      </button>
                      <div className="my-1 h-px bg-[#EEF2F6]" />
                      {tags.map((tag) => {
                        const active = selectedTag === tag.slug;
                        return (
                          <button
                            key={tag.id}
                            type="button"
                            onClick={() => {
                              setSelectedTag(tag.slug);
                              setTopicMenuOpen(false);
                            }}
                            className={`flex w-full items-center justify-between rounded-lg px-3 py-2 text-left text-xs transition ${
                              active
                                ? 'bg-[#F2F4F7] font-semibold text-[#15171A]'
                                : 'font-medium text-[#54666D] hover:bg-[#F9FAFB] hover:text-[#15171A]'
                            }`}
                          >
                            <span className="truncate">{tag.name}</span>
                            <span className="ml-2 flex shrink-0 items-center gap-1.5 text-[11px] text-[#7C8B9A]">
                              {tag.postCount}
                              {active && <Check className="h-3.5 w-3.5 text-[#30CF43]" />}
                            </span>
                          </button>
                        );
                      })}
                    </div>
                  )}
                </div>
              </div>
            )}

            {/* Posts grid (dims softly while loading instead of unmounting/jumping) */}
            <div
              className={`grid gap-10 transition-opacity duration-200 sm:grid-cols-2 lg:grid-cols-3 ${
                loading ? 'pointer-events-none opacity-50' : 'opacity-100'
              }`}
            >
              {rest.map((post) => (
                <Link key={post.id} to={`/posts/${post.slug}`} className="group flex flex-col">
                  {post.coverImageUrl ? (
                    <img
                      src={post.coverImageUrl}
                      alt={post.title}
                      loading="lazy"
                      className="aspect-[16/10] w-full rounded-lg object-cover transition group-hover:opacity-95"
                    />
                  ) : (
                    <div className="aspect-[16/10] w-full rounded-lg bg-[#F2F4F7]" />
                  )}
                  {(() => {
                    const primaryTag = tags.find((t) => post.tagIds?.includes(t.id));
                    return primaryTag ? (
                      <span className="mt-3.5 text-[11px] font-semibold uppercase tracking-wider text-[#30CF43]">
                        {primaryTag.name}
                      </span>
                    ) : null;
                  })()}
                  <h2 className="mt-1.5 text-xl font-bold leading-snug tracking-tight group-hover:underline">
                    {post.title}
                  </h2>
                  {post.excerpt && (
                    <p className="mt-2 line-clamp-2 text-sm leading-relaxed text-[#54666D]">
                      {post.excerpt}
                    </p>
                  )}
                  <p className="mt-3 text-xs text-[#7C8B9A]">
                    {post.readingTimeMin} min read
                    {post.publishedAt && ` · ${new Date(post.publishedAt).toLocaleDateString()}`}
                  </p>
                </Link>
              ))}
            </div>

            {hasMore && (
              <div className="mt-12 text-center">
                <button
                  type="button"
                  onClick={() => void handleLoadMore()}
                  disabled={loadingMore}
                  className="rounded-full border border-[#DDE1E5] bg-white px-6 py-2.5 text-sm font-semibold text-[#15171A] transition hover:border-[#15171A] hover:bg-[#F9FAFB] disabled:opacity-50"
                >
                  {loadingMore ? 'Loading...' : 'Load more stories'}
                </button>
              </div>
            )}
          </>
        )}

        <NewsletterSubscribeBox />
      </main>

      <footer className="mt-16 border-t border-[#E5EFF5] py-8">
        <div className="mx-auto flex max-w-6xl flex-wrap items-center justify-between gap-4 px-6 text-xs text-[#7C8B9A]">
          <span>© {new Date().getFullYear()} Blogs System</span>
          <div className="flex items-center gap-4">
            {navPages.map((p) => (
              <Link key={p.slug} to={`/pages/${p.slug}`} className="hover:text-[#15171A]">
                {p.title}
              </Link>
            ))}
          </div>
        </div>
      </footer>
    </div>
  );
}
