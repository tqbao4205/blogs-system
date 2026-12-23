import { useCallback, useEffect, useState } from 'react';
import { ChevronRight, Plus, Search, Trash2, X } from 'lucide-react';
import { AdminLayout } from '../components/AdminLayout';
import { Toast } from '../components/ui';
import {
  createTag,
  deleteTag,
  fetchAdminTags,
  updateTag,
  type TagItem,
} from '../lib/tagApi';

function toSlugPreview(input: string): string {
  return input
    .trim()
    .replace(/đ/g, 'd')
    .replace(/Đ/g, 'D')
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-+|-+$/g, '');
}

type SortOption = 'name_asc' | 'posts_count_desc';

export function AdminTagsPage() {
  const [tags, setTags] = useState<TagItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [query, setQuery] = useState('');
  const [sort, setSort] = useState<SortOption>('name_asc');
  const [toast, setToast] = useState<{ type: 'success' | 'error'; text: string } | null>(null);

  // Slide-over editor state (Ghost-style create/edit tag panel)
  const [editorOpen, setEditorOpen] = useState(false);
  const [editingTag, setEditingTag] = useState<TagItem | null>(null);
  const [name, setName] = useState('');
  const [slug, setSlug] = useState('');
  const [slugTouched, setSlugTouched] = useState(false);
  const [description, setDescription] = useState('');
  const [saving, setSaving] = useState(false);
  const [confirmDeleteOpen, setConfirmDeleteOpen] = useState(false);
  const [deleting, setDeleting] = useState(false);

  const loadTags = useCallback(async () => {
    setLoading(true);
    try {
      const data = await fetchAdminTags({ q: query.trim() || undefined, sort, limit: 100 });
      setTags(data);
    } catch {
      setToast({ type: 'error', text: 'Could not load tags.' });
    } finally {
      setLoading(false);
    }
  }, [query, sort]);

  useEffect(() => {
    const timer = setTimeout(() => {
      void loadTags();
    }, 200);
    return () => clearTimeout(timer);
  }, [loadTags]);

  const openCreate = () => {
    setEditingTag(null);
    setName('');
    setSlug('');
    setSlugTouched(false);
    setDescription('');
    setConfirmDeleteOpen(false);
    setEditorOpen(true);
  };

  const openEdit = (tag: TagItem) => {
    setEditingTag(tag);
    setName(tag.name);
    setSlug(tag.slug);
    setSlugTouched(true);
    setDescription(tag.description ?? '');
    setConfirmDeleteOpen(false);
    setEditorOpen(true);
  };

  const closeEditor = () => {
    setEditorOpen(false);
    setConfirmDeleteOpen(false);
  };

  const handleNameChange = (value: string) => {
    setName(value);
    if (!slugTouched) {
      setSlug(toSlugPreview(value));
    }
  };

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!name.trim()) {
      setToast({ type: 'error', text: 'Tag name is required.' });
      return;
    }
    setSaving(true);
    try {
      const payload = {
        name: name.trim(),
        slug: slug.trim() || undefined,
        description: description.trim() || undefined,
      };
      if (editingTag) {
        await updateTag(editingTag.id, payload);
        setToast({ type: 'success', text: 'Tag updated.' });
      } else {
        await createTag(payload);
        setToast({ type: 'success', text: 'Tag created.' });
      }
      closeEditor();
      await loadTags();
    } catch (err: unknown) {
      const message =
        (err as { response?: { data?: { message?: string } } })?.response?.data?.message ??
        'Failed to save tag.';
      setToast({ type: 'error', text: message });
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async () => {
    if (!editingTag) return;
    setDeleting(true);
    try {
      await deleteTag(editingTag.id);
      setToast({ type: 'success', text: 'Tag deleted.' });
      closeEditor();
      await loadTags();
    } catch {
      setToast({ type: 'error', text: 'Failed to delete tag.' });
    } finally {
      setDeleting(false);
    }
  };

  return (
    <AdminLayout>
      {toast && (
        <Toast
          tone={toast.type === 'error' ? 'danger' : 'success'}
          message={toast.text}
          onClose={() => setToast(null)}
        />
      )}

      {/* Ghost-style header */}
      <div className="mx-auto max-w-5xl">
        <div className="mb-6 flex flex-wrap items-center justify-between gap-4">
          <h1 className="text-[28px] font-bold tracking-tight text-[#15171A]">Tags</h1>

          <div className="flex items-center gap-3">
            {/* Search input */}
            <div className="relative">
              <Search className="pointer-events-none absolute left-2.5 top-1/2 h-3.5 w-3.5 -translate-y-1/2 text-[#7C8B9A]" />
              <input
                type="text"
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder="Search tags"
                className="h-9 w-52 rounded-md border border-[#E5EFF5] bg-white pl-8 pr-3 text-sm text-[#15171A] placeholder-[#9CA3AF] outline-none transition focus:border-[#15171A]"
              />
            </div>

            {/* Segmented sort control (Ghost style) */}
            <div className="inline-flex h-9 items-center rounded-md border border-[#E5EFF5] bg-[#F2F4F7] p-0.5 text-xs font-medium">
              <button
                type="button"
                onClick={() => setSort('name_asc')}
                className={`h-full rounded px-2.5 transition ${
                  sort === 'name_asc'
                    ? 'bg-white text-[#15171A] shadow-sm'
                    : 'text-[#626D79] hover:text-[#15171A]'
                }`}
              >
                Name
              </button>
              <button
                type="button"
                onClick={() => setSort('posts_count_desc')}
                className={`h-full rounded px-2.5 transition ${
                  sort === 'posts_count_desc'
                    ? 'bg-white text-[#15171A] shadow-sm'
                    : 'text-[#626D79] hover:text-[#15171A]'
                }`}
              >
                Posts
              </button>
            </div>

            {/* Primary New tag button */}
            <button
              type="button"
              onClick={openCreate}
              className="inline-flex h-9 items-center gap-1.5 rounded-md bg-[#15171A] px-3.5 text-sm font-semibold text-white transition hover:bg-[#2A2E33]"
            >
              <Plus className="h-4 w-4" />
              New tag
            </button>
          </div>
        </div>

        {/* Quick stats */}
        <div className="mb-6 grid grid-cols-2 gap-4 sm:grid-cols-4">
          {[
            { label: 'Total tags', value: tags.length },
            { label: 'Used in posts', value: tags.filter((t) => t.postCount > 0).length },
            { label: 'Unused tags', value: tags.filter((t) => t.postCount === 0).length },
            { label: 'Tagged posts', value: tags.reduce((sum, t) => sum + t.postCount, 0) },
          ].map((stat) => (
            <div key={stat.label} className="rounded-lg border border-[#E5EFF5] bg-white px-4 py-3.5">
              <div className="text-xs font-medium text-[#7C8B9A]">{stat.label}</div>
              <div className="mt-1 text-2xl font-bold tabular-nums text-[#15171A]">{stat.value}</div>
            </div>
          ))}
        </div>

        {/* Hairline Ghost list table */}
        <div className="overflow-hidden rounded-lg border border-[#E5EFF5] bg-white">
          <table className="w-full border-collapse text-left">
            <thead>
              <tr className="border-b border-[#E5EFF5] text-[11px] font-semibold uppercase tracking-wider text-[#7C8B9A]">
                <th className="px-5 py-3">Tag</th>
                <th className="px-5 py-3">Slug</th>
                <th className="px-5 py-3 text-right">No. of posts</th>
                <th className="w-10 px-3 py-3" />
              </tr>
            </thead>
            <tbody className="divide-y divide-[#EEF2F6]">
              {loading ? (
                <tr>
                  <td colSpan={4} className="px-5 py-10 text-center text-sm text-[#7C8B9A]">
                    Loading tags...
                  </td>
                </tr>
              ) : tags.length === 0 ? (
                <tr>
                  <td colSpan={4} className="px-5 py-12 text-center">
                    <p className="text-sm font-medium text-[#15171A]">No tags found</p>
                    <p className="mt-1 text-xs text-[#7C8B9A]">
                      {query ? 'Try a different search keyword.' : 'Create your first tag to organize posts.'}
                    </p>
                  </td>
                </tr>
              ) : (
                tags.map((tag) => (
                  <tr
                    key={tag.id}
                    onClick={() => openEdit(tag)}
                    className="group cursor-pointer transition hover:bg-[#F9FAFB]"
                  >
                    <td className="px-5 py-4">
                      <div className="text-[14px] font-semibold text-[#15171A]">{tag.name}</div>
                      {tag.description && (
                        <div className="mt-0.5 line-clamp-1 text-xs text-[#7C8B9A]">
                          {tag.description}
                        </div>
                      )}
                    </td>
                    <td className="px-5 py-4 text-sm text-[#626D79]">{tag.slug}</td>
                    <td className="px-5 py-4 text-right text-sm tabular-nums text-[#626D79]">
                      {tag.postCount} {tag.postCount === 1 ? 'post' : 'posts'}
                    </td>
                    <td className="px-3 py-4 text-right">
                      <ChevronRight className="inline-block h-4 w-4 text-[#C5D2D9] transition group-hover:translate-x-0.5 group-hover:text-[#15171A]" />
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Ghost-style slide-over Tag editor */}
      {editorOpen && (
        <div className="fixed inset-0 z-40 flex justify-end bg-black/25 backdrop-blur-[1px]">
          <div className="flex h-full w-full max-w-lg flex-col bg-white shadow-2xl">
            <form onSubmit={handleSave} className="flex h-full flex-col">
              {/* Editor top bar */}
              <div className="flex items-center justify-between border-b border-[#E5EFF5] px-6 py-4">
                <h2 className="text-base font-bold text-[#15171A]">
                  {editingTag ? editingTag.name : 'New tag'}
                </h2>
                <div className="flex items-center gap-2">
                  <button
                    type="submit"
                    disabled={saving}
                    className="h-8 rounded-md bg-[#30CF43] px-3.5 text-sm font-semibold text-white transition hover:bg-[#28B839] disabled:opacity-60"
                  >
                    {saving ? 'Saving...' : 'Save'}
                  </button>
                  <button
                    type="button"
                    onClick={closeEditor}
                    className="flex h-8 w-8 items-center justify-center rounded-md text-[#7C8B9A] transition hover:bg-[#F2F4F7] hover:text-[#15171A]"
                    aria-label="Close"
                  >
                    <X className="h-4 w-4" />
                  </button>
                </div>
              </div>

              {/* Editor fields */}
              <div className="flex-1 space-y-5 overflow-y-auto px-6 py-6">
                <div>
                  <label className="mb-1.5 block text-xs font-semibold text-[#15171A]">Name</label>
                  <input
                    type="text"
                    value={name}
                    onChange={(e) => handleNameChange(e.target.value)}
                    placeholder="e.g. Engineering"
                    maxLength={100}
                    autoFocus
                    className="w-full rounded-md border border-[#DDE1E5] bg-[#F2F4F7]/50 px-3 py-2 text-sm text-[#15171A] outline-none transition focus:border-[#30CF43] focus:bg-white"
                  />
                  <p className="mt-1 text-xs text-[#7C8B9A]">
                    Start with something broad and easy to scan.
                  </p>
                </div>

                <div>
                  <label className="mb-1.5 block text-xs font-semibold text-[#15171A]">Slug</label>
                  <input
                    type="text"
                    value={slug}
                    onChange={(e) => {
                      setSlugTouched(true);
                      setSlug(e.target.value);
                    }}
                    placeholder="engineering"
                    maxLength={120}
                    className="w-full rounded-md border border-[#DDE1E5] bg-[#F2F4F7]/50 px-3 py-2 text-sm text-[#15171A] outline-none transition focus:border-[#30CF43] focus:bg-white"
                  />
                  <p className="mt-1 text-xs text-[#7C8B9A]">
                    /tags/{toSlugPreview(slug || name) || 'your-tag-slug'}
                  </p>
                </div>

                <div>
                  <div className="mb-1.5 flex items-center justify-between">
                    <label className="text-xs font-semibold text-[#15171A]">Description</label>
                    <span className="text-xs text-[#7C8B9A]">{description.length} / 500</span>
                  </div>
                  <textarea
                    rows={4}
                    value={description}
                    onChange={(e) => setDescription(e.target.value)}
                    maxLength={500}
                    placeholder="Short summary shown on the tag archive page..."
                    className="w-full resize-none rounded-md border border-[#DDE1E5] bg-[#F2F4F7]/50 px-3 py-2 text-sm text-[#15171A] outline-none transition focus:border-[#30CF43] focus:bg-white"
                  />
                </div>
              </div>

              {/* Footer delete action (edit mode only) */}
              {editingTag && (
                <div className="border-t border-[#E5EFF5] px-6 py-4">
                  <button
                    type="button"
                    onClick={() => setConfirmDeleteOpen(true)}
                    className="inline-flex items-center gap-1.5 rounded-md border border-[#E5EFF5] bg-white px-3 py-1.5 text-sm font-medium text-[#E53935] transition hover:border-[#F5C6CB] hover:bg-[#FFF5F5]"
                  >
                    <Trash2 className="h-3.5 w-3.5" />
                    Delete tag
                  </button>
                </div>
              )}
            </form>
          </div>
        </div>
      )}

      {/* Ghost-style delete confirmation modal */}
      {confirmDeleteOpen && editingTag && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4">
          <div className="w-full max-w-md rounded-lg bg-white p-6 shadow-xl">
            <h3 className="text-[17px] font-bold text-[#15171A]">
              Delete this tag?
            </h3>
            <p className="mt-2 text-sm leading-relaxed text-[#626D79]">
              You’re about to delete <strong className="font-semibold text-[#15171A]">{editingTag.name}</strong>.
              {editingTag.postCount > 0
                ? ` This will remove it from ${editingTag.postCount} ${editingTag.postCount === 1 ? 'post' : 'posts'}. Posts won’t be deleted.`
                : ' This action cannot be undone.'}
            </p>
            <div className="mt-6 flex items-center justify-end gap-2">
              <button
                type="button"
                onClick={() => setConfirmDeleteOpen(false)}
                className="h-9 rounded-md border border-[#DDE1E5] bg-white px-4 text-sm font-medium text-[#15171A] transition hover:bg-[#F2F4F7]"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={handleDelete}
                disabled={deleting}
                className="h-9 rounded-md bg-[#E53935] px-4 text-sm font-semibold text-white transition hover:bg-[#C62828] disabled:opacity-60"
              >
                {deleting ? 'Deleting...' : 'Delete'}
              </button>
            </div>
          </div>
        </div>
      )}
    </AdminLayout>
  );
}
