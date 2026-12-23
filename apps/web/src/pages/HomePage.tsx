import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { LogOut, Search, User } from 'lucide-react';
import { api, type ApiResponse } from '../lib/api';
import { useAuth } from '../context/AuthContext';
import type { PostSummary } from '../lib/postApi';

export function HomePage() {
  const { isAuthenticated, logout } = useAuth();
  const [profile, setProfile] = useState<{ displayName: string; email: string; avatarUrl?: string | null } | null>(null);
  const [posts, setPosts] = useState<PostSummary[]>([]);
  const [navPages, setNavPages] = useState<{ slug: string; title: string }[]>([]);
  const [query, setQuery] = useState('');
  const [loading, setLoading] = useState(true);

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
  }, []);

  useEffect(() => {
    let active = true;
    const load = async () => {
      setLoading(true);
      try {
        const res = query.trim().length >= 2
          ? await api.get<ApiResponse<PostSummary[]>>('/posts/search', { params: { q: query.trim() } })
          : await api.get<ApiResponse<PostSummary[]>>('/posts', { params: { page: 1, limit: 12 } });
        if (active) setPosts(res.data.data ?? []);
      } catch {
        if (active) setPosts([]);
      } finally {
        if (active) setLoading(false);
      }
    };
    const timer = setTimeout(() => void load(), 250);
    return () => {
      active = false;
      clearTimeout(timer);
    };
  }, [query]);

  const featured = !query.trim() ? posts.find((p) => p.featured) : undefined;
  const rest = featured ? posts.filter((p) => p.id !== featured.id) : posts;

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

      <main className="mx-auto max-w-6xl px-6 py-12">
        {loading ? (
          <div className="py-20 text-center text-sm text-[#7C8B9A]">Loading stories...</div>
        ) : posts.length === 0 ? (
          <div className="py-24 text-center">
            <h2 className="text-2xl font-bold">No published posts yet</h2>
            <p className="mt-2 text-sm text-[#7C8B9A]">
              {query ? 'Try a different keyword.' : 'Publish your first story in Admin → Posts.'}
            </p>
          </div>
        ) : (
          <>
            {/* Featured hero post */}
            {featured && (
              <Link
                to={`/posts/${featured.slug}`}
                className="group mb-14 grid gap-8 overflow-hidden md:grid-cols-2 md:items-center"
              >
                {featured.coverImageUrl ? (
                  <img
                    src={featured.coverImageUrl}
                    alt={featured.title}
                    className="aspect-[16/10] w-full rounded-xl object-cover transition group-hover:opacity-95"
                  />
                ) : (
                  <div className="aspect-[16/10] w-full rounded-xl bg-[#F2F4F7]" />
                )}
                <div>
                  <span className="text-xs font-semibold uppercase tracking-wider text-[#30CF43]">
                    Featured
                  </span>
                  <h1 className="mt-2 text-3xl font-bold leading-tight tracking-tight group-hover:underline md:text-4xl">
                    {featured.title}
                  </h1>
                  {featured.excerpt && (
                    <p className="mt-4 text-base leading-relaxed text-[#54666D]">
                      {featured.excerpt}
                    </p>
                  )}
                  <p className="mt-5 text-xs text-[#7C8B9A]">
                    {featured.readingTimeMin} min read
                    {featured.publishedAt && ` · ${new Date(featured.publishedAt).toLocaleDateString()}`}
                  </p>
                </div>
              </Link>
            )}

            {/* Posts grid */}
            <div className="grid gap-10 sm:grid-cols-2 lg:grid-cols-3">
              {rest.map((post) => (
                <Link key={post.id} to={`/posts/${post.slug}`} className="group flex flex-col">
                  {post.coverImageUrl ? (
                    <img
                      src={post.coverImageUrl}
                      alt={post.title}
                      className="aspect-[16/10] w-full rounded-lg object-cover transition group-hover:opacity-95"
                    />
                  ) : (
                    <div className="aspect-[16/10] w-full rounded-lg bg-[#F2F4F7]" />
                  )}
                  <h2 className="mt-4 text-xl font-bold leading-snug tracking-tight group-hover:underline">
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
          </>
        )}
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
