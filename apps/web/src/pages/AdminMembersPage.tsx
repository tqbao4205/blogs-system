import { useCallback, useEffect, useState } from 'react';
import { Search } from 'lucide-react';
import { api, type ApiResponse } from '../lib/api';
import { AdminLayout } from '../components/AdminLayout';
import { Toast } from '../components/ui';

interface AdminUser {
  id: string;
  email: string;
  displayName: string;
  avatarUrl?: string | null;
  role: string;
  status: string;
  emailVerified: boolean;
  createdAt: string;
}

export function AdminMembersPage() {
  const [users, setUsers] = useState<AdminUser[]>([]);
  const [currentEmail, setCurrentEmail] = useState<string | null>(null);
  const [emailFilter, setEmailFilter] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [loading, setLoading] = useState(true);
  const [confirmUser, setConfirmUser] = useState<AdminUser | null>(null);
  const [toast, setToast] = useState<{ tone: 'success' | 'danger'; message: string } | null>(null);

  useEffect(() => {
    api.get<ApiResponse<{ email: string }>>('/profile/me')
      .then((res) => setCurrentEmail(res.data.data?.email?.toLowerCase() ?? null))
      .catch(() => setCurrentEmail(null));
  }, []);

  const load = useCallback(() => {
    setLoading(true);
    api.get<ApiResponse<AdminUser[]>>('/admin/users', {
      params: {
        email: emailFilter.trim() || undefined,
        status: statusFilter || undefined,
      },
    })
      .then((res) => {
        const list = (res.data.data ?? []).filter(
          (u) => !currentEmail || u.email.toLowerCase() !== currentEmail
        );
        setUsers(list);
      })
      .catch((err) => {
        setToast({
          tone: 'danger',
          message: err.response?.data?.message || 'Access denied (requires user:manage)',
        });
      })
      .finally(() => setLoading(false));
  }, [emailFilter, statusFilter, currentEmail]);

  useEffect(() => {
    const timer = setTimeout(() => load(), emailFilter.trim() ? 250 : 0);
    return () => clearTimeout(timer);
  }, [load, emailFilter]);

  const toggleStatus = async (user: AdminUser) => {
    const action = user.status.toLowerCase() === 'active' ? 'suspend' : 'activate';
    try {
      await api.post(`/admin/users/${user.id}/${action}`);
      setToast({
        tone: 'success',
        message: action === 'suspend' ? `${user.displayName} suspended.` : `${user.displayName} reactivated.`,
      });
      load();
    } catch {
      setToast({ tone: 'danger', message: `Failed to ${action} member.` });
    }
  };

  const activeCount = users.filter((u) => u.status.toLowerCase() === 'active').length;
  const suspendedCount = users.filter((u) => u.status.toLowerCase() !== 'active').length;
  const verifiedCount = users.filter((u) => u.emailVerified).length;

  return (
    <AdminLayout>
      {toast && <Toast tone={toast.tone} message={toast.message} onClose={() => setToast(null)} />}

      <div className="mx-auto max-w-5xl">
        {/* Header */}
        <div className="mb-6 flex flex-wrap items-center justify-between gap-4">
          <h1 className="text-[28px] font-bold tracking-tight text-[#15171A]">Members</h1>
          <div className="flex items-center gap-3">
            <div className="relative">
              <Search className="pointer-events-none absolute left-2.5 top-1/2 h-3.5 w-3.5 -translate-y-1/2 text-[#7C8B9A]" />
              <input
                type="text"
                value={emailFilter}
                onChange={(e) => setEmailFilter(e.target.value)}
                placeholder="Search by email..."
                className="h-9 w-56 rounded-md border border-[#E5EFF5] bg-white pl-8 pr-3 text-sm text-[#15171A] placeholder-[#9CA3AF] outline-none transition focus:border-[#15171A]"
              />
            </div>
            <div className="inline-flex h-9 items-center rounded-md border border-[#E5EFF5] bg-[#F2F4F7] p-0.5 text-xs font-medium">
              {[
                { label: 'All', value: '' },
                { label: 'Active', value: 'active' },
                { label: 'Suspended', value: 'suspended' },
              ].map((opt) => (
                <button
                  key={opt.label}
                  type="button"
                  onClick={() => setStatusFilter(opt.value)}
                  className={`h-full rounded px-2.5 transition ${
                    statusFilter === opt.value
                      ? 'bg-white text-[#15171A] shadow-sm'
                      : 'text-[#626D79] hover:text-[#15171A]'
                  }`}
                >
                  {opt.label}
                </button>
              ))}
            </div>
          </div>
        </div>

        {/* Quick stats */}
        <div className="mb-6 grid grid-cols-2 gap-4 sm:grid-cols-4">
          {[
            { label: 'Total members', value: users.length },
            { label: 'Active', value: activeCount },
            { label: 'Suspended', value: suspendedCount },
            { label: 'Verified emails', value: verifiedCount },
          ].map((stat) => (
            <div key={stat.label} className="rounded-lg border border-[#E5EFF5] bg-white px-4 py-3.5">
              <div className="text-xs font-medium text-[#7C8B9A]">{stat.label}</div>
              <div className="mt-1 text-2xl font-bold tabular-nums text-[#15171A]">{stat.value}</div>
            </div>
          ))}
        </div>

        {/* Ghost-style members table */}
        <div className="overflow-hidden rounded-lg border border-[#E5EFF5] bg-white">
          <table className="w-full border-collapse text-left">
            <thead>
              <tr className="border-b border-[#E5EFF5] text-[11px] font-semibold uppercase tracking-wider text-[#7C8B9A]">
                <th className="px-5 py-3">Member</th>
                <th className="px-4 py-3">Role</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3">Joined</th>
                <th className="px-5 py-3 text-right">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#EEF2F6]">
              {loading ? (
                <tr>
                  <td colSpan={5} className="px-5 py-10 text-center text-sm text-[#7C8B9A]">
                    Loading members...
                  </td>
                </tr>
              ) : users.length === 0 ? (
                <tr>
                  <td colSpan={5} className="px-5 py-12 text-center text-sm text-[#7C8B9A]">
                    No members found.
                  </td>
                </tr>
              ) : (
                users.map((u) => {
                  const isActive = u.status.toLowerCase() === 'active';
                  const avatar =
                    u.avatarUrl ||
                    `https://ui-avatars.com/api/?name=${encodeURIComponent(u.displayName || u.email)}&background=15171a&color=fff&size=80`;
                  return (
                    <tr key={u.id} className="transition hover:bg-[#F9FAFB]">
                      <td className="px-5 py-3.5">
                        <div className="flex items-center gap-3">
                          <img src={avatar} alt="" className="h-9 w-9 shrink-0 rounded-full object-cover" />
                          <div className="min-w-0">
                            <div className="truncate text-sm font-semibold text-[#15171A]">{u.displayName}</div>
                            <div className="truncate text-xs text-[#7C8B9A]">{u.email}</div>
                          </div>
                        </div>
                      </td>
                      <td className="px-4 py-3.5">
                        <span className="rounded bg-[#F2F4F7] px-2 py-0.5 text-[11px] font-semibold uppercase text-[#54666D]">
                          {u.role}
                        </span>
                      </td>
                      <td className="px-4 py-3.5">
                        <span
                          className={`rounded-full px-2.5 py-0.5 text-xs font-semibold ${
                            isActive ? 'bg-[#E9F9EC] text-[#1E8E3E]' : 'bg-[#FEECEC] text-[#C62828]'
                          }`}
                        >
                          {isActive ? 'Active' : 'Suspended'}
                        </span>
                      </td>
                      <td className="px-4 py-3.5 text-xs text-[#626D79]">
                        {new Date(u.createdAt).toLocaleDateString()}
                      </td>
                      <td className="px-5 py-3.5 text-right">
                        <button
                          type="button"
                          onClick={() => setConfirmUser(u)}
                          className={`rounded-md border px-3 py-1.5 text-xs font-semibold transition ${
                            isActive
                              ? 'border-[#E5EFF5] bg-white text-[#E53935] hover:border-[#F5C6CB] hover:bg-[#FFF5F5]'
                              : 'border-[#DDE1E5] bg-white text-[#15171A] hover:bg-[#F2F4F7]'
                          }`}
                        >
                          {isActive ? 'Suspend' : 'Activate'}
                        </button>
                      </td>
                    </tr>
                  );
                })
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Confirm modal for Suspend / Activate */}
      {confirmUser && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4">
          <div className="w-full max-w-md rounded-lg bg-white p-6 shadow-xl">
            <h3 className="text-[17px] font-bold text-[#15171A]">
              {confirmUser.status.toLowerCase() === 'active' ? 'Suspend this member?' : 'Reactivate this member?'}
            </h3>
            <p className="mt-2 text-sm leading-relaxed text-[#626D79]">
              {confirmUser.status.toLowerCase() === 'active' ? (
                <>
                  <strong className="font-semibold text-[#15171A]">{confirmUser.displayName}</strong> will be blocked from signing in and notified by email.
                </>
              ) : (
                <>
                  <strong className="font-semibold text-[#15171A]">{confirmUser.displayName}</strong> will be able to sign in again.
                </>
              )}
            </p>
            <div className="mt-6 flex items-center justify-end gap-2">
              <button
                type="button"
                onClick={() => setConfirmUser(null)}
                className="h-9 rounded-md border border-[#DDE1E5] bg-white px-4 text-sm font-medium text-[#15171A] hover:bg-[#F2F4F7]"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={() => {
                  const target = confirmUser;
                  setConfirmUser(null);
                  void toggleStatus(target);
                }}
                className={`h-9 rounded-md px-4 text-sm font-semibold text-white ${
                  confirmUser.status.toLowerCase() === 'active'
                    ? 'bg-[#E53935] hover:bg-[#C62828]'
                    : 'bg-[#15171A] hover:bg-[#2A2E33]'
                }`}
              >
                {confirmUser.status.toLowerCase() === 'active' ? 'Suspend' : 'Activate'}
              </button>
            </div>
          </div>
        </div>
      )}
    </AdminLayout>
  );
}
