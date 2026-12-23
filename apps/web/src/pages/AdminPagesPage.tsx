import { useCallback, useEffect, useState } from 'react';
import { Plus, Trash2, X } from 'lucide-react';
import { AdminLayout } from '../components/AdminLayout';
import { GhostRichEditor } from '../components/GhostRichEditor';
import { Toast } from '../components/ui';
import { api, type ApiResponse } from '../lib/api';

interface StaticPageItem {
  id: string;
  title: string;
  slug: string;
  contentMarkdown: string;
  contentHtml: string;
  status: 'DRAFT' | 'PUBLISHED' | 'TRASHED';
  updatedAt: string;
}

export function AdminPagesPage() {
  const [pages, setPages] = useState<StaticPageItem[]>([]);
  const [statusFilter, setStatusFilter] = useState<'ALL' | 'DRAFT' | 'PUBLISHED' | 'TRASHED'>('ALL');
  const [loading, setLoading] = useState(true);
  const [editorOpen, setEditorOpen] = useState(false);
  const [editing, setEditing] = useState<StaticPageItem | null>(null);
  const [title, setTitle] = useState('');
  const [slug, setSlug] = useState('');
  const [contentHtml, setContentHtml] = useState('');
  const [contentMarkdown, setContentMarkdown] = useState('');
  const [saving, setSaving] = useState(false);
  const [confirmDeletePage, setConfirmDeletePage] = useState<StaticPageItem | null>(null);
  const [toast, setToast] = useState<{ tone: 'success' | 'danger'; message: string } | null>(null);

  const loadPages = useCallback(async () => {
    setLoading(true);
    try {
      const res = await api.get<ApiResponse<StaticPageItem[]>>('/admin/pages');
      setPages(res.data.data ?? []);
    } catch {
      setToast({ tone: 'danger', message: 'Could not load pages.' });
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadPages();
  }, [loadPages]);

  const openCreate = () => {
    setEditing(null);
    setTitle('');
    setSlug('');
    setContentHtml('');
    setContentMarkdown('');
    setEditorOpen(true);
  };

  const openEdit = (p: StaticPageItem) => {
    setEditing(p);
    setTitle(p.title);
    setSlug(p.slug);
    setContentHtml(p.contentHtml || '');
    setContentMarkdown(p.contentMarkdown || '');
    setEditorOpen(true);
  };

  const handleSave = async () => {
    if (!title.trim()) {
      setToast({ tone: 'danger', message: 'Page title is required.' });
      return;
    }
    setSaving(true);
    try {
      const payload = { title: title.trim(), slug: slug.trim() || undefined, contentMarkdown, contentHtml };
      if (editing) {
        await api.put(`/admin/pages/${editing.id}`, payload);
        setToast({ tone: 'success', message: 'Page updated.' });
      } else {
        await api.post('/admin/pages', payload);
        setToast({ tone: 'success', message: 'Page created.' });
      }
      setEditorOpen(false);
      await loadPages();
    } catch {
      setToast({ tone: 'danger', message: 'Failed to save page.' });
    } finally {
      setSaving(false);
    }
  };

  const handleAction = async (id: string, action: 'publish' | 'unpublish' | 'trash' | 'restore') => {
    try {
      await api.post(`/admin/pages/${id}/${action}`);
      setToast({ tone: 'success', message: `Page ${action}ed.` });
      await loadPages();
    } catch {
      setToast({ tone: 'danger', message: `Failed to ${action} page.` });
    }
  };

  const handleDelete = async (id: string) => {
    try {
      await api.delete(`/admin/pages/${id}`);
      setToast({ tone: 'success', message: 'Page permanently deleted.' });
      setEditorOpen(false);
      await loadPages();
    } catch {
      setToast({ tone: 'danger', message: 'Move page to trash first.' });
    }
  };

  const filteredPages = statusFilter === 'ALL' ? pages : pages.filter((p) => p.status === statusFilter);

  return (
    <AdminLayout>
      {toast && <Toast tone={toast.tone} message={toast.message} onClose={() => setToast(null)} />}

      <div className="mx-auto max-w-5xl">
        <div className="mb-6 flex items-center justify-between">
          <h1 className="text-[28px] font-bold tracking-tight text-[#15171A]">Pages</h1>
          <button
            type="button"
            onClick={openCreate}
            className="inline-flex h-9 items-center gap-1.5 rounded-md bg-[#15171A] px-3.5 text-sm font-semibold text-white hover:bg-[#2A2E33]"
          >
            <Plus className="h-4 w-4" />
            New page
          </button>
        </div>

        {/* Status filter tabs */}
        <div className="mb-4 flex items-center gap-1 border-b border-[#E5EFF5]">
          {(['ALL', 'DRAFT', 'PUBLISHED', 'TRASHED'] as const).map((tab) => {
            const label = tab === 'ALL' ? 'All pages' : tab === 'DRAFT' ? 'Drafts' : tab === 'PUBLISHED' ? 'Published' : 'Trash';
            const active = statusFilter === tab;
            return (
              <button
                key={tab}
                type="button"
                onClick={() => setStatusFilter(tab)}
                className={`border-b-2 px-3 py-2 text-sm font-medium transition ${
                  active ? 'border-[#15171A] text-[#15171A]' : 'border-transparent text-[#626D79] hover:text-[#15171A]'
                }`}
              >
                {label}
              </button>
            );
          })}
        </div>

        <div className="overflow-hidden rounded-lg border border-[#E5EFF5] bg-white">
          {loading ? (
            <div className="px-5 py-10 text-center text-sm text-[#7C8B9A]">Loading pages...</div>
          ) : filteredPages.length === 0 ? (
            <div className="px-5 py-12 text-center text-sm text-[#7C8B9A]">No pages found.</div>
          ) : (
            <div className="divide-y divide-[#EEF2F6]">
              {filteredPages.map((p) => (
                <div key={p.id} className="flex items-center justify-between gap-4 px-5 py-4 hover:bg-[#F9FAFB]">
                  <div className="min-w-0 flex-1 cursor-pointer" onClick={() => openEdit(p)}>
                    <div className="text-[15px] font-semibold text-[#15171A]">{p.title}</div>
                    <div className="text-xs text-[#7C8B9A]">/pages/{p.slug}</div>
                  </div>
                  <div className="flex items-center gap-2">
                    <span className="rounded-full bg-[#F2F4F7] px-2.5 py-0.5 text-xs font-semibold text-[#626D79]">
                      {p.status}
                    </span>
                    {p.status === 'DRAFT' && (
                      <button type="button" onClick={() => handleAction(p.id, 'publish')} className="rounded px-2.5 py-1 text-xs font-semibold text-[#1E8E3E] hover:bg-[#E9F9EC]">Publish</button>
                    )}
                    {p.status === 'PUBLISHED' && (
                      <button type="button" onClick={() => handleAction(p.id, 'unpublish')} className="rounded px-2.5 py-1 text-xs font-medium text-[#626D79] hover:bg-[#F2F4F7]">Unpublish</button>
                    )}
                    {p.status === 'TRASHED' ? (
                      <>
                        <button type="button" onClick={() => handleAction(p.id, 'restore')} className="rounded px-2.5 py-1 text-xs font-semibold text-[#15171A] hover:bg-[#F2F4F7]">Restore</button>
                        <button type="button" onClick={() => setConfirmDeletePage(p)} className="inline-flex items-center gap-1 rounded px-2.5 py-1 text-xs font-semibold text-[#E53935] hover:bg-[#FFF5F5]">
                          <Trash2 className="h-3.5 w-3.5" /> Delete
                        </button>
                      </>
                    ) : (
                      <button type="button" onClick={() => handleAction(p.id, 'trash')} className="rounded px-2 py-1 text-xs text-[#E53935] hover:bg-[#FFF5F5]">Trash</button>
                    )}
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      {editorOpen && (
        <div className="fixed inset-0 z-50 flex flex-col bg-white">
          <div className="flex h-14 items-center justify-between border-b border-[#E5EFF5] px-6">
            <h2 className="text-sm font-bold text-[#15171A]">{editing ? 'Edit page' : 'New page'}</h2>
            <div className="flex items-center gap-2">
              {editing?.status === 'TRASHED' && (
                <button type="button" onClick={() => handleDelete(editing.id)} className="inline-flex h-8 items-center gap-1 rounded-md bg-[#E53935] px-3 text-xs font-semibold text-white">
                  <Trash2 className="h-3.5 w-3.5" /> Delete permanently
                </button>
              )}
              <button type="button" onClick={handleSave} disabled={saving} className="h-8 rounded-md bg-[#30CF43] px-4 text-sm font-semibold text-white hover:bg-[#28B839] disabled:opacity-60">
                {saving ? 'Saving...' : 'Save'}
              </button>
              <button type="button" onClick={() => setEditorOpen(false)} className="flex h-8 w-8 items-center justify-center rounded-md text-[#7C8B9A] hover:bg-[#F2F4F7]">
                <X className="h-4 w-4" />
              </button>
            </div>
          </div>
          <div className="flex-1 overflow-y-auto px-6 py-10">
            <div className="mx-auto max-w-2xl space-y-4">
              <input
                type="text"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                placeholder="Page title"
                className="w-full border-none bg-transparent text-4xl font-bold tracking-tight text-[#15171A] placeholder-[#C5D2D9] outline-none"
              />
              <input
                type="text"
                value={slug}
                onChange={(e) => setSlug(e.target.value)}
                placeholder="page-slug (optional)"
                className="w-full rounded-md border border-[#E5EFF5] px-3 py-1.5 text-xs text-[#626D79] outline-none focus:border-[#15171A]"
              />
              <GhostRichEditor
                content={contentHtml}
                onChange={(html, text) => {
                  setContentHtml(html);
                  setContentMarkdown(text);
                }}
                onError={(msg) => setToast({ tone: 'danger', message: msg })}
                onSuccess={(msg) => setToast({ tone: 'success', message: msg })}
              />
            </div>
          </div>
        </div>
      )}
      {confirmDeletePage && (
        <div className="fixed inset-0 z-[60] flex items-center justify-center bg-black/40 p-4">
          <div className="w-full max-w-md rounded-lg bg-white p-6 shadow-xl">
            <h3 className="text-[17px] font-bold text-[#15171A]">Delete this page?</h3>
            <p className="mt-2 text-sm leading-relaxed text-[#626D79]">
              You’re about to permanently delete <strong className="font-semibold text-[#15171A]">{confirmDeletePage.title}</strong>. This action cannot be undone.
            </p>
            <div className="mt-6 flex items-center justify-end gap-2">
              <button
                type="button"
                onClick={() => setConfirmDeletePage(null)}
                className="h-9 rounded-md border border-[#DDE1E5] bg-white px-4 text-sm font-medium text-[#15171A] hover:bg-[#F2F4F7]"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={() => {
                  const id = confirmDeletePage.id;
                  setConfirmDeletePage(null);
                  void handleDelete(id);
                }}
                className="h-9 rounded-md bg-[#E53935] px-4 text-sm font-semibold text-white hover:bg-[#C62828]"
              >
                Delete
              </button>
            </div>
          </div>
        </div>
      )}
    </AdminLayout>
  );
}
