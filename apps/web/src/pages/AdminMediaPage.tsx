import { useCallback, useEffect, useRef, useState } from 'react';
import { Copy, ImagePlus, Search, Trash2 } from 'lucide-react';
import { AdminLayout } from '../components/AdminLayout';
import { Toast } from '../components/ui';
import { api, type ApiResponse } from '../lib/api';
import { uploadMedia } from '../lib/postApi';

interface MediaItem {
  id: string;
  fileName: string;
  url: string;
  contentType: string;
  sizeBytes: number;
  createdAt: string;
}

function formatBytes(bytes: number): string {
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${(bytes / (1024 * 1024)).toFixed(2)} MB`;
}

export function AdminMediaPage() {
  const [items, setItems] = useState<MediaItem[]>([]);
  const [query, setQuery] = useState('');
  const [loading, setLoading] = useState(true);
  const [uploading, setUploading] = useState(false);
  const [confirmDeleteItem, setConfirmDeleteItem] = useState<MediaItem | null>(null);
  const [toast, setToast] = useState<{ tone: 'success' | 'danger'; message: string } | null>(null);
  const inputRef = useRef<HTMLInputElement>(null);

  const loadMedia = useCallback(async () => {
    setLoading(true);
    try {
      const res = await api.get<ApiResponse<MediaItem[]>>('/admin/media', {
        params: { q: query.trim() || undefined, limit: 60 },
      });
      setItems(res.data.data ?? []);
    } catch {
      setToast({ tone: 'danger', message: 'Could not load media library.' });
    } finally {
      setLoading(false);
    }
  }, [query]);

  useEffect(() => {
    const timer = setTimeout(() => void loadMedia(), 200);
    return () => clearTimeout(timer);
  }, [loadMedia]);

  const handleUpload = async (file: File) => {
    setUploading(true);
    try {
      await uploadMedia(file, file.name);
      setToast({ tone: 'success', message: 'Image uploaded.' });
      await loadMedia();
    } catch {
      setToast({ tone: 'danger', message: 'Upload failed (max 5MB, JPEG/PNG/WebP/GIF/AVIF).' });
    } finally {
      setUploading(false);
    }
  };

  const handleDelete = async (id: string) => {
    try {
      await api.delete(`/admin/media/${id}`);
      setToast({ tone: 'success', message: 'Media deleted.' });
      await loadMedia();
    } catch {
      setToast({ tone: 'danger', message: 'Failed to delete media.' });
    }
  };

  const handleCopy = async (url: string) => {
    await navigator.clipboard.writeText(url);
    setToast({ tone: 'success', message: 'URL copied to clipboard.' });
  };

  return (
    <AdminLayout>
      {toast && <Toast tone={toast.tone} message={toast.message} onClose={() => setToast(null)} />}

      <div className="mx-auto max-w-6xl">
        <div className="mb-6 flex flex-wrap items-center justify-between gap-4">
          <h1 className="text-[28px] font-bold tracking-tight text-[#15171A]">Media Library</h1>
          <div className="flex items-center gap-3">
            <div className="relative">
              <Search className="pointer-events-none absolute left-2.5 top-1/2 h-3.5 w-3.5 -translate-y-1/2 text-[#7C8B9A]" />
              <input
                type="text"
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder="Search images..."
                className="h-9 w-52 rounded-md border border-[#E5EFF5] bg-white pl-8 pr-3 text-sm outline-none focus:border-[#15171A]"
              />
            </div>
            <input
              ref={inputRef}
              type="file"
              accept="image/jpeg,image/png,image/webp,image/gif,image/avif"
              className="hidden"
              onChange={(e) => {
                const file = e.target.files?.[0];
                if (file) void handleUpload(file);
                e.target.value = '';
              }}
            />
            <button
              type="button"
              onClick={() => inputRef.current?.click()}
              disabled={uploading}
              className="inline-flex h-9 items-center gap-1.5 rounded-md bg-[#15171A] px-3.5 text-sm font-semibold text-white hover:bg-[#2A2E33] disabled:opacity-60"
            >
              <ImagePlus className="h-4 w-4" />
              {uploading ? 'Uploading...' : 'Upload'}
            </button>
          </div>
        </div>

        {loading ? (
          <div className="py-16 text-center text-sm text-[#7C8B9A]">Loading media...</div>
        ) : items.length === 0 ? (
          <div className="rounded-lg border border-dashed border-[#DDE1E5] bg-white py-20 text-center text-sm text-[#7C8B9A]">
            No images uploaded yet.
          </div>
        ) : (
          <div className="grid gap-4 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4">
            {items.map((item) => (
              <div key={item.id} className="group overflow-hidden rounded-lg border border-[#E5EFF5] bg-white">
                <div className="relative aspect-[4/3] bg-[#F2F4F7]">
                  <img src={item.url} alt={item.fileName} className="h-full w-full object-cover" />
                  <div className="absolute right-2 top-2 flex gap-1.5 opacity-0 transition group-hover:opacity-100">
                    <button
                      type="button"
                      onClick={() => handleCopy(item.url)}
                      className="rounded bg-black/70 p-1.5 text-white hover:bg-black"
                      title="Copy URL"
                    >
                      <Copy className="h-3.5 w-3.5" />
                    </button>
                    <button
                      type="button"
                      onClick={() => setConfirmDeleteItem(item)}
                      className="rounded bg-[#E53935]/90 p-1.5 text-white hover:bg-[#C62828]"
                      title="Delete"
                    >
                      <Trash2 className="h-3.5 w-3.5" />
                    </button>
                  </div>
                </div>
                <div className="px-3 py-2">
                  <div className="truncate text-xs font-semibold text-[#15171A]">{item.fileName}</div>
                  <div className="text-[11px] text-[#7C8B9A]">{formatBytes(item.sizeBytes)}</div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
      {confirmDeleteItem && (
        <div className="fixed inset-0 z-[60] flex items-center justify-center bg-black/40 p-4">
          <div className="w-full max-w-md rounded-lg bg-white p-6 shadow-xl">
            <h3 className="text-[17px] font-bold text-[#15171A]">Delete this image?</h3>
            <p className="mt-2 text-sm leading-relaxed text-[#626D79]">
              You’re about to permanently delete <strong className="font-semibold text-[#15171A]">{confirmDeleteItem.fileName}</strong> from MinIO. This action cannot be undone.
            </p>
            <div className="mt-6 flex items-center justify-end gap-2">
              <button
                type="button"
                onClick={() => setConfirmDeleteItem(null)}
                className="h-9 rounded-md border border-[#DDE1E5] bg-white px-4 text-sm font-medium text-[#15171A] hover:bg-[#F2F4F7]"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={() => {
                  const id = confirmDeleteItem.id;
                  setConfirmDeleteItem(null);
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
