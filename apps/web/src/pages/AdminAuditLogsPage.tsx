import { useEffect, useState } from 'react';
import { api, ApiResponse } from '../lib/api';
import { AdminLayout } from '../components/AdminLayout';
import { Card } from '../components/ui';

interface AuditLog {
  id: string;
  actorId: string | null;
  action: string;
  ipAddress: string | null;
  createdAt: string;
}

export function AdminAuditLogsPage() {
  const [logs, setLogs] = useState<AuditLog[]>([]);

  useEffect(() => {
    api.get<ApiResponse<AuditLog[]>>('/admin/audit-logs')
      .then((res) => setLogs(res.data.data))
      .catch(() => setLogs([]));
  }, []);

  return (
    <AdminLayout>
      <div className="mx-auto max-w-5xl space-y-6">
        <h1 className="text-2xl font-bold tracking-tight">Audit Logs</h1>
        <Card className="overflow-x-auto p-0">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-ghost-border bg-gray-50 text-xs uppercase text-ghost-muted">
              <tr>
                <th className="px-6 py-3">Action</th>
                <th className="px-6 py-3">Actor ID</th>
                <th className="px-6 py-3">IP</th>
                <th className="px-6 py-3">Time</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-ghost-border">
              {logs.map((log) => (
                <tr key={log.id} className="hover:bg-gray-50">
                  <td className="px-6 py-3 font-mono text-xs">{log.action}</td>
                  <td className="px-6 py-3 font-mono text-xs text-ghost-muted">{log.actorId || '-'}</td>
                  <td className="px-6 py-3 text-xs text-ghost-muted">{log.ipAddress || '-'}</td>
                  <td className="px-6 py-3 text-xs text-ghost-muted">{new Date(log.createdAt).toLocaleString()}</td>
                </tr>
              ))}
              {logs.length === 0 && (
                <tr>
                  <td colSpan={4} className="px-6 py-10 text-center text-ghost-muted">No audit logs yet.</td>
                </tr>
              )}
            </tbody>
          </table>
        </Card>
      </div>
    </AdminLayout>
  );
}
