import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Bookmark, LogOut, Rss, Search, User } from 'lucide-react';
import { api, type ApiResponse } from '../lib/api';
import { useAuth } from '../context/AuthContext';
import { useSiteSettings } from '../context/SiteSettingsContext';
import { GhostPortalModal } from './GhostPortalModal';
import { GhostSearchModal } from './GhostSearchModal';

/**
 * Layout dùng chung cho toàn bộ Public Blog theo chuẩn Ghost Source Theme:
 * Header sticky glass (logo, dynamic nav, Search ⌘K, Account, nút Subscribe màu --ghost-accent)
 * + Footer động + RSS Feed link.
 */
export function PublicLayout({
  children,
  headerSlot,
  topSlot,
}: {
  children: React.ReactNode;
  headerSlot?: React.ReactNode;
  topSlot?: React.ReactNode;
}) {
  const { settings } = useSiteSettings();
  const { isAuthenticated, logout } = useAuth();
  const [profile, setProfile] = useState<{
    displayName: string;
    email: string;
    avatarUrl?: string | null;
  } | null>(null);
  const [portalOpen, setPortalOpen] = useState(false);
  const [searchOpen, setSearchOpen] = useState(false);

  useEffect(() => {
    if (!isAuthenticated) {
      setProfile(null);
      return;
    }
    api
      .get<ApiResponse<{ displayName: string; email: string; avatarUrl?: string | null }>>('/profile/me')
      .then((res) => setProfile(res.data.data))
      .catch(() => setProfile(null));
  }, [isAuthenticated]);

  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if ((e.metaKey || e.ctrlKey) && e.key.toLowerCase() === 'k') {
        e.preventDefault();
        setSearchOpen((prev) => !prev);
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, []);

  const renderNavLink = (item: { label: string; url: string; openInNewTab: boolean }, className: string) => {
    const isExternal = /^https?:\/\//i.test(item.url);
    if (isExternal || item.openInNewTab) {
      return (
        <a
          key={`${item.label}-${item.url}`}
          href={item.url}
          target={item.openInNewTab ? '_blank' : undefined}
          rel={item.openInNewTab ? 'noopener noreferrer' : undefined}
          className={className}
        >
          {item.label}
        </a>
      );
    }
    return (
      <Link key={`${item.label}-${item.url}`} to={item.url} className={className}>
        {item.label}
      </Link>
    );
  };

  return (
    <div className="flex min-h-screen flex-col bg-white text-ghost-ink">
      {topSlot}

      <header className="sticky top-0 z-30 border-b border-ghost-line bg-white/90 backdrop-blur-md">
        <div className="mx-auto flex h-16 max-w-6xl items-center justify-between gap-4 px-6">
          <div className="flex min-w-0 items-center gap-7">
            <Link to="/" className="flex shrink-0 items-center gap-2.5 text-xl font-bold tracking-tight text-ghost-ink">
              {settings.logoUrl && (
                <img src={settings.logoUrl} alt="" className="h-7 w-7 rounded object-cover" />
              )}
              <span>{settings.siteTitle}</span>
            </Link>
            <nav className="hidden items-center gap-5 md:flex">
              {settings.primaryNavigation.map((item) =>
                renderNavLink(
                  item,
                  'text-sm font-medium text-[#626D79] transition hover:text-ghost-ink whitespace-nowrap'
                )
              )}
            </nav>
          </div>

          {headerSlot && <div className="hidden min-w-0 flex-1 justify-center lg:flex">{headerSlot}</div>}

          <div className="flex shrink-0 items-center gap-2.5">
            <button
              type="button"
              onClick={() => setSearchOpen(true)}
              aria-label="Open search"
              className="inline-flex h-9 items-center gap-2 rounded-full border border-ghost-border bg-white px-3 text-xs font-medium text-ghost-muted transition hover:border-ghost-ink hover:text-ghost-ink"
            >
              <Search className="h-3.5 w-3.5" />
              <span className="hidden sm:inline">Search</span>
              <kbd className="hidden rounded bg-ghost-subtle px-1.5 py-0.5 font-sans text-[10px] font-semibold text-ghost-muted sm:inline">
                ⌘K
              </kbd>
            </button>

            {isAuthenticated ? (
              <div className="group relative">
                <button
                  type="button"
                  aria-label="Account menu"
                  className="flex h-9 w-9 items-center justify-center overflow-hidden rounded-full border border-ghost-border bg-ghost-subtle text-xs font-bold text-ghost-ink"
                >
                  {profile?.avatarUrl ? (
                    <img src={profile.avatarUrl} alt={profile.displayName} className="h-full w-full object-cover" />
                  ) : (
                    (profile?.displayName?.[0] ?? 'U').toUpperCase()
                  )}
                </button>
                <div className="invisible absolute right-0 top-full z-40 w-52 pt-2 opacity-0 transition group-hover:visible group-hover:opacity-100">
                  <div className="overflow-hidden rounded-xl border border-ghost-line bg-white py-1.5 shadow-lg">
                    {profile && (
                      <div className="border-b border-ghost-line px-3.5 py-2">
                        <div className="truncate text-sm font-semibold text-ghost-ink">{profile.displayName}</div>
                        <div className="truncate text-xs text-ghost-muted">{profile.email}</div>
                      </div>
                    )}
                    <Link
                      to="/account"
                      className="flex items-center gap-2 px-3.5 py-2 text-sm text-[#394047] hover:bg-ghost-surface"
                    >
                      <User className="h-4 w-4 text-ghost-muted" />
                      Update profile
                    </Link>
                    <Link
                      to="/bookmarks"
                      className="flex items-center gap-2 px-3.5 py-2 text-sm text-[#394047] hover:bg-ghost-surface"
                    >
                      <Bookmark className="h-4 w-4 text-ghost-muted" />
                      Bookmarks
                    </Link>
                    <button
                      type="button"
                      onClick={() => void logout(false)}
                      className="flex w-full items-center gap-2 px-3.5 py-2 text-left text-sm text-red-600 hover:bg-red-50"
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
                className="whitespace-nowrap px-2 text-sm font-medium text-[#394047] transition hover:text-ghost-ink"
              >
                Sign in
              </Link>
            )}

            <button
              type="button"
              onClick={() => setPortalOpen(true)}
              aria-label="Open subscribe portal"
              className="bg-ghost-brand whitespace-nowrap rounded-full px-4 py-1.5 text-sm font-semibold text-white transition hover:opacity-90"
            >
              Subscribe
            </button>
          </div>
        </div>
      </header>

      <main className="flex-1">{children}</main>

      <footer className="mt-16 border-t border-ghost-line bg-ghost-surface/60 py-10">
        <div className="mx-auto flex max-w-6xl flex-wrap items-center justify-between gap-4 px-6 text-xs text-ghost-muted">
          <span className="font-medium text-[#394047]">{settings.footerText}</span>
          <div className="flex flex-wrap items-center gap-5">
            {settings.secondaryNavigation.map((item) =>
              renderNavLink(item, 'hover:text-ghost-ink transition')
            )}
            <a
              href="/api/v1/seo/rss.xml"
              target="_blank"
              rel="noopener noreferrer"
              className="inline-flex items-center gap-1 hover:text-ghost-ink"
            >
              <Rss className="h-3.5 w-3.5" />
              RSS
            </a>
          </div>
        </div>
      </footer>

      <GhostPortalModal open={portalOpen} onClose={() => setPortalOpen(false)} />
      <GhostSearchModal open={searchOpen} onClose={() => setSearchOpen(false)} />
    </div>
  );
}
