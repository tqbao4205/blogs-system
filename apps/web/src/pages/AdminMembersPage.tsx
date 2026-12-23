import { useEffect, useState } from 'react';
import { api, ApiResponse } from '../lib/api';
import { AdminLayout } from '../components/AdminLayout';
import { Badge, Button, Card, Input } from '../components/ui';

interface AdminUser {
  id: string;
  email: string;
  displayName: string;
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
  const [error, setError] = useState('');

  useEffect(() => {
    api.get<ApiResponse<{ email: string }>>('/profile/me')
      .then((res) => setCurrentEmail(res.data.data?.email?.toLowerCase() ?? null))
      .catch(() => setCurrentEmail(null));
  }, []);

  const load = () => {
    api.get<ApiResponse<AdminUser[]>>('/admin/users', {
      params: {
        email: emailFilter || undefined,
        status: statusFilter || undefined,
      },
    })
      .then((res) => {
        setUsers((res.data.data ?? []).filter((u) => !currentEmail || u.email.toLowerCase() !== currentEmail));
        setError('');
      })
      .catch((err) => setError(err.response?.data?.message || 'Access denied (requires user:manage)'));
  };

  useEffect(() => {
    load();
  }, [statusFilter, currentEmail]);

  const toggleStatus = async (user: AdminUser) => {
    const action = user.status === 'active' ? 'suspend' : 'activate';
    await api.post(`/admin/users/${user.id}/${action}`);
    load();
  };

  return (
    <AdminLayout>
      <div className="mx-auto max-w-5xl space-y-6">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <h1 className="text-2xl font-bold tracking-tight">Members</h1>
          <div className="flex items-center gap-2">
            <Input
              placeholder="Search by email..."
              value={emailFilter}
              onChange={(e) => setEmailFilter(e.target.value)}
              className="w-56"
            />
            <select
              value={statusFilter}
              onChange={(e) => setStatusFilter(e.target.value)}
              className="rounded-md border border-ghost-border bg-white px-3 py-2 text-sm"
            >
              <option value="">All statuses</option>
              <option value="active">Active</option>
              <option value="suspended">Suspended</option>
            </select>
            <Button variant="secondary" onClick={load}>Search</Button>
          </div>
        </div>

        {error && <p className="text-sm text-ghost-danger">{error}</p>}

        <Card className="overflow-x-auto p-0">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-ghost-border bg-gray-50 text-xs uppercase text-ghost-muted">
              <tr>
                <th className="px-6 py-3">Member</th>
                <th className="px-6 py-3">Role</th>
                <th className="px-6 py-3">Status</th>
                <th className="px-6 py-3">Verified</th>
                <th className="px-6 py-3 text-right">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-ghost-border">
              {users.map((u) => (
                <tr key={u.id} className="hover:bg-gray-50">
                  <td className="px-6 py-4">
                    <div className="font-medium">{u.displayName}</div>
                    <div className="text-xs text-ghost-muted">{u.email}</div>
                  </td>
                  <td className="px-6 py-4 capitalize">{u.role}</td>
                  <td className="px-6 py-4">
                    <Badge tone={u.status === 'active' ? 'success' : 'danger'}>{u.status}</Badge>
                  </td>
                  <td className="px-6 py-4">{u.emailVerified ? 'Yes' : 'No'}</td>
                  <td className="px-6 py-4 text-right">
                    {u.role !== 'admin' && (
                      <Button
                        variant={u.status === 'active' ? 'secondary' : 'primary'}
                        onClick={() => toggleStatus(u)}
                        className="px-3 py-1.5 text-xs"
                      >
                        {u.status === 'active' ? 'Suspend' : 'Activate'}
                      </Button>
                    )}
                  </td>
                </tr>
              ))}
              {users.length === 0 && (
                <tr>
                  <td colSpan={5} className="px-6 py-10 text-center text-ghost-muted">No members found.</td>
                </tr>
              )}
            </tbody>
          </table>
        </Card>
      </div>
    </AdminLayout>
  );
}
