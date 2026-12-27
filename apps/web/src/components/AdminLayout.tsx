import React from 'react';
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom';
import { ExternalLink, FileText, Layout, Mail, MessageSquare, ShieldCheck, Tag, Users, LogOut } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export function AdminLayout({ children }: { children: React.ReactNode }) {
  const { pathname } = useLocation();
  const navigate = useNavigate();
  const { isAuthenticated, logout } = useAuth();

  if (!isAuthenticated) {
    return <Navigate to="/admin/login" replace />;
  }

  const nav = [
    { to: '/admin/posts', label: 'Posts', icon: FileText },
    { to: '/admin/pages', label: 'Pages', icon: Layout },
    { to: '/admin/tags', label: 'Tags', icon: Tag },
    { to: '/admin/comments', label: 'Comments', icon: MessageSquare },
    { to: '/admin/newsletter', label: 'Newsletter', icon: Mail },
    { to: '/admin/members', label: 'Members', icon: Users },
    { to: '/admin/audit-logs', label: 'Audit Logs', icon: ShieldCheck },
  ];

  const handleLogout = async () => {
    await logout(false);
    navigate('/admin/login');
  };

  return (
    <div className="flex min-h-screen bg-ghost-surface">
      <aside className="flex w-60 flex-col border-r border-ghost-border bg-white p-4">
        <div className="mb-8 px-2 text-lg font-bold tracking-tight">Blogs Admin</div>
        <nav className="flex-1 space-y-1">
          {nav.map(({ to, label, icon: Icon }) => {
            const active = pathname.startsWith(to);
            return (
              <Link
                key={to}
                to={to}
                className={`flex items-center gap-2.5 rounded-md px-3 py-2 text-sm font-medium transition ${
                  active ? 'bg-gray-100 text-ghost-ink' : 'text-ghost-muted hover:bg-gray-50 hover:text-ghost-ink'
                }`}
              >
                <Icon className="h-4 w-4" />
                {label}
              </Link>
            );
          })}
        </nav>
        <Link
          to="/"
          target="_blank"
          className="mb-1 flex items-center gap-2.5 rounded-md px-3 py-2 text-sm text-ghost-muted hover:bg-gray-50 hover:text-ghost-ink"
        >
          <ExternalLink className="h-4 w-4" />
          View site
        </Link>
        <button
          onClick={handleLogout}
          className="flex items-center gap-2.5 rounded-md px-3 py-2 text-sm text-ghost-muted hover:bg-gray-50 hover:text-ghost-ink"
        >
          <LogOut className="h-4 w-4" />
          Sign out
        </button>
      </aside>
      <main className="flex-1 p-8">{children}</main>
    </div>
  );
}
