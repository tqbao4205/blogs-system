import React, { useState } from 'react';
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom';
import {
  BarChart3,
  ExternalLink,
  FileText,
  Image,
  Layout,
  LogOut,
  Mail,
  Menu,
  MessageSquare,
  Plus,
  Settings,
  ShieldCheck,
  Tag,
  Users,
  X,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';

interface NavItem {
  to: string;
  label: string;
  icon: React.ComponentType<{ className?: string }>;
  quickAddTo?: string;
}

const NAV_GROUPS: { title: string; items: NavItem[] }[] = [
  {
    title: 'Overview',
    items: [{ to: '/admin/analytics', label: 'Analytics', icon: BarChart3 }],
  },
  {
    title: 'Content',
    items: [
      { to: '/admin/posts', label: 'Posts', icon: FileText, quickAddTo: '/admin/posts/new' },
      { to: '/admin/pages', label: 'Pages', icon: Layout },
      { to: '/admin/tags', label: 'Tags', icon: Tag },
      { to: '/admin/media', label: 'Media', icon: Image },
    ],
  },
  {
    title: 'Audience',
    items: [
      { to: '/admin/comments', label: 'Comments', icon: MessageSquare },
      { to: '/admin/newsletter', label: 'Newsletter', icon: Mail },
      { to: '/admin/members', label: 'Members', icon: Users },
    ],
  },
  {
    title: 'System',
    items: [
      { to: '/admin/audit-logs', label: 'Audit Logs', icon: ShieldCheck },
      { to: '/admin/settings', label: 'Settings', icon: Settings },
    ],
  },
];

export function AdminLayout({ children }: { children: React.ReactNode }) {
  const { pathname } = useLocation();
  const navigate = useNavigate();
  const { isAuthenticated, logout } = useAuth();
  const [mobileOpen, setMobileOpen] = useState(false);

  if (!isAuthenticated) {
    return <Navigate to="/admin/login" replace />;
  }

  const handleLogout = async () => {
    await logout(false);
    navigate('/admin/login');
  };

  const sidebarContent = (
    <div className="flex h-full flex-col">
      <div className="mb-6 flex items-center justify-between px-2">
        <Link to="/admin/analytics" className="text-lg font-bold tracking-tight text-ghost-ink">
          Blogs Admin
        </Link>
        <button
          type="button"
          onClick={() => setMobileOpen(false)}
          aria-label="Close navigation"
          className="rounded-md p-1 text-ghost-muted hover:bg-gray-100 hover:text-ghost-ink lg:hidden"
        >
          <X className="h-4 w-4" />
        </button>
      </div>

      <nav className="flex-1 space-y-5 overflow-y-auto">
        {NAV_GROUPS.map((group) => (
          <div key={group.title}>
            <div className="mb-1.5 px-3 text-[11px] font-semibold uppercase tracking-wider text-ghost-muted/80">
              {group.title}
            </div>
            <div className="space-y-0.5">
              {group.items.map(({ to, label, icon: Icon, quickAddTo }) => {
                const active = pathname.startsWith(to);
                return (
                  <div key={to} className="group flex items-center">
                    <Link
                      to={to}
                      onClick={() => setMobileOpen(false)}
                      className={`flex flex-1 items-center gap-2.5 rounded-md px-3 py-2 text-sm font-medium transition ${
                        active
                          ? 'bg-gray-100 text-ghost-ink'
                          : 'text-ghost-muted hover:bg-gray-50 hover:text-ghost-ink'
                      }`}
                    >
                      <Icon className="h-4 w-4 shrink-0" />
                      <span className="truncate">{label}</span>
                    </Link>
                    {quickAddTo && (
                      <Link
                        to={quickAddTo}
                        onClick={() => setMobileOpen(false)}
                        title="New post"
                        aria-label="New post"
                        className="ml-1 rounded-md p-1.5 text-ghost-muted transition hover:bg-gray-100 hover:text-ghost-ink"
                      >
                        <Plus className="h-3.5 w-3.5" />
                      </Link>
                    )}
                  </div>
                );
              })}
            </div>
          </div>
        ))}
      </nav>

      <div className="mt-4 space-y-0.5 border-t border-ghost-border pt-3">
        <Link
          to="/"
          target="_blank"
          className="flex items-center gap-2.5 rounded-md px-3 py-2 text-sm text-ghost-muted transition hover:bg-gray-50 hover:text-ghost-ink"
        >
          <ExternalLink className="h-4 w-4" />
          View site
        </Link>
        <button
          type="button"
          onClick={handleLogout}
          className="flex w-full items-center gap-2.5 rounded-md px-3 py-2 text-sm text-ghost-muted transition hover:bg-gray-50 hover:text-ghost-ink"
        >
          <LogOut className="h-4 w-4" />
          Sign out
        </button>
      </div>
    </div>
  );

  return (
    <div className="flex min-h-screen flex-col bg-ghost-surface lg:flex-row">
      {/* Mobile top bar */}
      <header className="sticky top-0 z-30 flex h-14 items-center justify-between border-b border-ghost-border bg-white/95 px-4 backdrop-blur lg:hidden">
        <div className="flex items-center gap-3">
          <button
            type="button"
            onClick={() => setMobileOpen(true)}
            aria-label="Open navigation"
            className="rounded-md p-1.5 text-ghost-ink hover:bg-gray-100"
          >
            <Menu className="h-5 w-5" />
          </button>
          <Link to="/admin/analytics" className="text-base font-bold tracking-tight text-ghost-ink">
            Blogs Admin
          </Link>
        </div>
        <Link
          to="/admin/posts/new"
          className="inline-flex items-center gap-1 rounded-md bg-ghost-ink px-2.5 py-1.5 text-xs font-semibold text-white"
        >
          <Plus className="h-3.5 w-3.5" />
          New
        </Link>
      </header>

      {/* Mobile slide-over drawer */}
      {mobileOpen && (
        <div className="fixed inset-0 z-50 lg:hidden">
          <div
            className="absolute inset-0 bg-black/30 backdrop-blur-[1px]"
            onClick={() => setMobileOpen(false)}
          />
          <aside className="relative h-full w-64 border-r border-ghost-border bg-white p-4 shadow-xl">
            {sidebarContent}
          </aside>
        </div>
      )}

      {/* Desktop sticky sidebar */}
      <aside className="sticky top-0 hidden h-screen w-64 shrink-0 border-r border-ghost-border bg-white p-4 lg:block">
        {sidebarContent}
      </aside>

      <main className="min-w-0 flex-1 p-5 sm:p-8">{children}</main>
    </div>
  );
}
