import { useCallback, useEffect, useRef, useState } from 'react';
import { Navigate, useNavigate, useParams } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import {
  ArrowLeft,
  Eye,
  History,
  ImagePlus,
  Monitor,
  PanelRight,
  RotateCcw,
  Smartphone,
  Trash2,
  X,
} from 'lucide-react';
import { Toast } from '../components/ui';
import { GhostRichEditor } from '../components/GhostRichEditor';
import {
  createPost,
  fetchAdminPost,
  fetchPostRevisions,
  hardDeletePost,
  publishPost,
  restorePost,
  restorePostRevision,
  schedulePost,
  trashPost,
  unpublishPost,
  updatePost,
  uploadMedia,
  type PostRevisionItem,
  type PostStatus,
} from '../lib/postApi';
import { fetchAdminTags, type TagItem } from '../lib/tagApi';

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

/**
 * Lightweight client-side markdown-to-HTML renderer for preview & content_html persistence.
 */
function renderSimpleMarkdown(md: string): string {
  return md
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/!\[([^\]]*)\]\(([^)]+)\)/g, '<img src="$2" alt="$1" class="rounded-lg max-w-full my-4" />')
    .replace(/^### (.*)$/gm, '<h3>$1</h3>')
    .replace(/^## (.*)$/gm, '<h2>$1</h2>')
    .replace(/^# (.*)$/gm, '<h1>$1</h1>')
    .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
    .replace(/\*(.*?)\*/g, '<em>$1</em>')
    .replace(/\n\n+/g, '</p><p>')
    .replace(/\n/g, '<br />');
}

export function AdminPostEditorPage() {
  const { isAuthenticated } = useAuth();
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const isNew = !id;

  const [postId, setPostId] = useState<string | null>(id ?? null);
  const [status, setStatus] = useState<PostStatus>('DRAFT');
  const [title, setTitle] = useState('');
  const [slug, setSlug] = useState('');
  const [slugTouched, setSlugTouched] = useState(false);
  const [excerpt, setExcerpt] = useState('');
  const [markdown, setMarkdown] = useState('');
  const [contentHtml, setContentHtml] = useState('');
  const [coverImageUrl, setCoverImageUrl] = useState('');
  const [featured, setFeatured] = useState(false);
  const [metaTitle, setMetaTitle] = useState('');
  const [metaDescription, setMetaDescription] = useState('');
  const [selectedTagIds, setSelectedTagIds] = useState<string[]>([]);
  const [scheduledAt, setScheduledAt] = useState('');

  const [allTags, setAllTags] = useState<TagItem[]>([]);
  const [revisions, setRevisions] = useState<PostRevisionItem[]>([]);
  const [previewRevision, setPreviewRevision] = useState<PostRevisionItem | null>(null);
  const [settingsOpen, setSettingsOpen] = useState(true);
  const [settingsTab, setSettingsTab] = useState<'general' | 'seo' | 'history'>('general');
  const [loading, setLoading] = useState(!isNew);
  const [saving, setSaving] = useState(false);
  const [hasUnsavedChanges, setHasUnsavedChanges] = useState(false);
  const [localDraftAvailable, setLocalDraftAvailable] = useState<Record<string, unknown> | null>(null);
  const [previewOpen, setPreviewOpen] = useState(false);
  const [previewDevice, setPreviewDevice] = useState<'desktop' | 'mobile'>('desktop');
  const [confirmHardDeleteOpen, setConfirmHardDeleteOpen] = useState(false);
  const [uploadingCover, setUploadingCover] = useState(false);
  const [toast, setToast] = useState<{ tone: 'success' | 'danger'; message: string } | null>(null);

  const coverInputRef = useRef<HTMLInputElement>(null);
  const lastSavedSnapshotRef = useRef<string>('');
  const loadedIdRef = useRef<string | null>(null);

  const loadData = useCallback(async () => {
    try {
      const tags = await fetchAdminTags({ limit: 100 });
      setAllTags(tags);
      if (id && id !== loadedIdRef.current) {
        setLoading(true);
        const [post, revs] = await Promise.all([fetchAdminPost(id), fetchPostRevisions(id)]);
        loadedIdRef.current = post.id;
        setPostId(post.id);
        setStatus(post.status);
        setTitle(post.title);
        setSlug(post.slug);
        setSlugTouched(true);
        setExcerpt(post.excerpt ?? '');
        setMarkdown(post.contentMarkdown ?? '');
        setContentHtml(post.contentHtml || `<p>${renderSimpleMarkdown(post.contentMarkdown ?? '')}</p>`);
        setCoverImageUrl(post.coverImageUrl ?? '');
        setFeatured(post.featured);
        setMetaTitle(post.metaTitle ?? '');
        setMetaDescription(post.metaDescription ?? '');
        setSelectedTagIds(post.tagIds ?? []);
        setRevisions(revs);
        lastSavedSnapshotRef.current = JSON.stringify({
          title: post.title.trim() || 'Untitled',
          slug: post.slug.trim() || undefined,
          excerpt: (post.excerpt ?? '').trim() || undefined,
          contentMarkdown: post.contentMarkdown ?? '',
          contentHtml: post.contentHtml || `<p>${renderSimpleMarkdown(post.contentMarkdown ?? '')}</p>`,
          coverImageUrl: (post.coverImageUrl ?? '').trim() || undefined,
          featured: post.featured,
          metaTitle: (post.metaTitle ?? '').trim() || undefined,
          metaDescription: (post.metaDescription ?? '').trim() || undefined,
          tagIds: post.tagIds ?? [],
        });
      }
    } catch {
      setToast({ tone: 'danger', message: 'Failed to load post data.' });
    } finally {
      setLoading(false);
    }
  }, [id]);

  useEffect(() => {
    void loadData();
  }, [loadData]);

  const buildPayload = () => ({
    title: title.trim() || 'Untitled',
    slug: slug.trim() || undefined,
    excerpt: excerpt.trim() || undefined,
    contentMarkdown: markdown,
    contentHtml: contentHtml || `<p>${renderSimpleMarkdown(markdown)}</p>`,
    coverImageUrl: coverImageUrl.trim() || undefined,
    featured,
    metaTitle: metaTitle.trim() || undefined,
    metaDescription: metaDescription.trim() || undefined,
    tagIds: selectedTagIds,
  });

  const handleSave = async (): Promise<string | null> => {
    if (!title.trim()) {
      setToast({ tone: 'danger', message: 'Post title is required.' });
      return null;
    }
    setSaving(true);
    try {
      if (!postId) {
        const payload = buildPayload();
        const created = await createPost(payload);
        lastSavedSnapshotRef.current = JSON.stringify(payload);
        loadedIdRef.current = created.id;
        setPostId(created.id);
        setStatus(created.status);
        setSlug(created.slug);
        setRevisions(await fetchPostRevisions(created.id));
        localStorage.removeItem('blogs:draft:new');
        setHasUnsavedChanges(false);
        setLocalDraftAvailable(null);
        setToast({ tone: 'success', message: 'Draft created.' });
        navigate(`/admin/posts/${created.id}`, { replace: true });
        return created.id;
      }
      const payload = buildPayload();
      const updated = await updatePost(postId, payload);
      lastSavedSnapshotRef.current = JSON.stringify(payload);
      localStorage.removeItem(draftStorageKey);
      setHasUnsavedChanges(false);
      setLocalDraftAvailable(null);
      setStatus(updated.status);
      setSlug(updated.slug);
      setRevisions(await fetchPostRevisions(postId));
      setToast({ tone: 'success', message: 'Saved.' });
      return updated.id;
    } catch (err: unknown) {
      const msg =
        (err as { response?: { data?: { message?: string } } })?.response?.data?.message ??
        'Failed to save post.';
      setToast({ tone: 'danger', message: msg });
      return null;
    } finally {
      setSaving(false);
    }
  };

  const handlePublish = async () => {
    const activeId = await handleSave();
    if (!activeId) return;
    try {
      const published = await publishPost(activeId);
      setStatus(published.status);
      setToast({ tone: 'success', message: 'Post published!' });
    } catch {
      setToast({ tone: 'danger', message: 'Failed to publish post.' });
    }
  };

  const handleSchedule = async () => {
    if (!scheduledAt) {
      setToast({ tone: 'danger', message: 'Choose a future date and time.' });
      return;
    }
    const activeId = await handleSave();
    if (!activeId) return;
    try {
      const scheduled = await schedulePost(activeId, new Date(scheduledAt).toISOString());
      setStatus(scheduled.status);
      setToast({ tone: 'success', message: 'Post scheduled.' });
    } catch {
      setToast({ tone: 'danger', message: 'Failed to schedule post.' });
    }
  };

  const handleUnpublish = async () => {
    if (!postId) return;
    try {
      const res = await unpublishPost(postId);
      setStatus(res.status);
      setToast({ tone: 'success', message: 'Moved back to draft.' });
    } catch {
      setToast({ tone: 'danger', message: 'Failed to unpublish post.' });
    }
  };

  const handleTrash = async () => {
    if (!postId) return;
    try {
      const res = await trashPost(postId);
      setStatus(res.status);
      setToast({ tone: 'success', message: 'Moved to trash.' });
    } catch {
      setToast({ tone: 'danger', message: 'Failed to move post to trash.' });
    }
  };

  const handleRestore = async () => {
    if (!postId) return;
    try {
      const res = await restorePost(postId);
      setStatus(res.status);
      setToast({ tone: 'success', message: 'Post restored to draft.' });
    } catch {
      setToast({ tone: 'danger', message: 'Failed to restore post.' });
    }
  };

  const handleHardDelete = async () => {
    if (!postId) return;
    try {
      await hardDeletePost(postId);
      navigate('/admin/posts');
    } catch {
      setToast({ tone: 'danger', message: 'Failed to permanently delete post.' });
    }
  };

  const handleCoverUpload = async (file: File) => {
    setUploadingCover(true);
    try {
      const uploaded = await uploadMedia(file, title || file.name, postId);
      setCoverImageUrl(uploaded.url);
      setToast({ tone: 'success', message: 'Feature image uploaded.' });
    } catch {
      setToast({ tone: 'danger', message: 'Image upload failed (max 5MB, JPEG/PNG/WebP/GIF/AVIF).' });
    } finally {
      setUploadingCover(false);
    }
  };

  const wordCount = markdown.trim() ? markdown.trim().split(/\s+/).length : 0;
  const readingMinutes = Math.max(1, Math.ceil(wordCount / 200));

  const draftStorageKey = `blogs:draft:${postId ?? 'new'}`;

  // Check if an unsaved localStorage draft exists when opening a post
  useEffect(() => {
    if (loading) return;
    try {
      const raw = localStorage.getItem(draftStorageKey);
      if (!raw) return;
      const parsed = JSON.parse(raw) as Record<string, unknown>;
      if (JSON.stringify(parsed) !== lastSavedSnapshotRef.current) {
        setLocalDraftAvailable(parsed);
      }
    } catch {
      // ignore corrupted draft
    }
  }, [loading, draftStorageKey]);

  // Save draft locally to localStorage (NO server call, NO junk revisions) and flag unsaved changes
  useEffect(() => {
    if (status === 'TRASHED' || loading) return;
    const payload = buildPayload();
    const snapshot = JSON.stringify(payload);
    const dirty = snapshot !== lastSavedSnapshotRef.current;
    setHasUnsavedChanges(dirty);
    if (!dirty) return;

    const timer = setTimeout(() => {
      try {
        localStorage.setItem(draftStorageKey, snapshot);
      } catch {
        // ignore storage quota errors
      }
    }, 800);
    return () => clearTimeout(timer);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [title, slug, excerpt, contentHtml, markdown, coverImageUrl, featured, metaTitle, metaDescription, selectedTagIds]);

  // Cmd/Ctrl + S shortcut to save immediately
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if ((e.metaKey || e.ctrlKey) && e.key.toLowerCase() === 's') {
        e.preventDefault();
        if (status !== 'TRASHED') {
          void handleSave();
        }
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  });

  // Warn before closing/reloading tab if there are unsaved changes
  useEffect(() => {
    const onBeforeUnload = (e: BeforeUnloadEvent) => {
      if (!postId || status === 'TRASHED' || loading) return;
      if (JSON.stringify(buildPayload()) !== lastSavedSnapshotRef.current) {
        e.preventDefault();
      }
    };
    window.addEventListener('beforeunload', onBeforeUnload);
    return () => window.removeEventListener('beforeunload', onBeforeUnload);
  });

  const toggleTag = (tagId: string) => {
    setSelectedTagIds((prev) =>
      prev.includes(tagId) ? prev.filter((t) => t !== tagId) : [...prev, tagId]
    );
  };

  if (!isAuthenticated) {
    return <Navigate to="/admin/login" replace />;
  }

  if (loading) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-white text-sm text-[#7C8B9A]">
        Loading editor...
      </div>
    );
  }

  return (
    <div className="flex h-screen flex-col bg-white">
      {toast && (
        <Toast tone={toast.tone} message={toast.message} onClose={() => setToast(null)} />
      )}

      {/* Ghost-style top bar */}
      <header className="flex h-14 shrink-0 items-center justify-between border-b border-[#E5EFF5] px-4">
        <div className="flex items-center gap-3">
          <button
            type="button"
            onClick={() => navigate('/admin/posts')}
            className="inline-flex items-center gap-1.5 rounded-md px-2 py-1 text-sm text-[#626D79] transition hover:bg-[#F2F4F7] hover:text-[#15171A]"
          >
            <ArrowLeft className="h-4 w-4" />
            Posts
          </button>
          <span className="text-xs font-medium uppercase tracking-wide text-[#7C8B9A]">
            {status}
          </span>
          {hasUnsavedChanges && (
            <span className="rounded-full bg-[#FEF3C7] px-2.5 py-0.5 text-[11px] font-semibold text-[#92400E]">
              Unsaved changes
            </span>
          )}
        </div>

        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={() => setPreviewOpen(true)}
            className="inline-flex h-8 items-center gap-1.5 rounded-md px-2.5 text-sm font-medium text-[#626D79] transition hover:bg-[#F2F4F7] hover:text-[#15171A]"
          >
            <Eye className="h-4 w-4" />
            Preview
          </button>
          {status !== 'TRASHED' && (
            <button
              type="button"
              onClick={handleSave}
              disabled={saving}
              className={`h-8 rounded-md px-3 text-sm font-semibold transition disabled:opacity-50 ${
                hasUnsavedChanges
                  ? 'bg-[#15171A] text-white hover:bg-[#2A2E33]'
                  : 'text-[#15171A] hover:bg-[#F2F4F7]'
              }`}
            >
              {saving ? 'Saving...' : 'Save'}
            </button>
          )}
          {status === 'PUBLISHED' ? (
            <button
              type="button"
              onClick={handleUnpublish}
              className="h-8 rounded-md border border-[#DDE1E5] px-3 text-sm font-medium text-[#15171A] transition hover:bg-[#F2F4F7]"
            >
              Unpublish
            </button>
          ) : status !== 'TRASHED' ? (
            <button
              type="button"
              onClick={handlePublish}
              className="h-8 rounded-md bg-[#30CF43] px-3.5 text-sm font-semibold text-white transition hover:bg-[#28B839]"
            >
              Publish
            </button>
          ) : (
            <button
              type="button"
              onClick={handleRestore}
              className="h-8 rounded-md bg-[#15171A] px-3.5 text-sm font-semibold text-white transition hover:bg-[#2A2E33]"
            >
              Restore
            </button>
          )}
          <button
            type="button"
            onClick={() => setSettingsOpen((v) => !v)}
            className={`flex h-8 w-8 items-center justify-center rounded-md transition ${
              settingsOpen ? 'bg-[#F2F4F7] text-[#15171A]' : 'text-[#7C8B9A] hover:bg-[#F2F4F7]'
            }`}
            aria-label="Toggle post settings"
          >
            <PanelRight className="h-4 w-4" />
          </button>
        </div>
      </header>

      <div className="flex min-h-0 flex-1 flex-col">
        {localDraftAvailable && (
          <div className="flex items-center justify-between border-b border-amber-200 bg-amber-50 px-6 py-2 text-xs text-amber-900">
            <span>Found an unsaved local draft from your browser.</span>
            <div className="flex items-center gap-2">
              <button
                type="button"
                onClick={() => {
                  const d = localDraftAvailable;
                  if (typeof d.title === 'string') setTitle(d.title);
                  if (typeof d.slug === 'string') setSlug(d.slug);
                  if (typeof d.excerpt === 'string') setExcerpt(d.excerpt);
                  if (typeof d.contentHtml === 'string') setContentHtml(d.contentHtml);
                  if (typeof d.contentMarkdown === 'string') setMarkdown(d.contentMarkdown);
                  if (typeof d.coverImageUrl === 'string') setCoverImageUrl(d.coverImageUrl);
                  if (typeof d.featured === 'boolean') setFeatured(d.featured);
                  setLocalDraftAvailable(null);
                  setToast({ tone: 'success', message: 'Local draft restored. Remember to save!' });
                }}
                className="rounded bg-amber-900 px-2.5 py-1 font-semibold text-white hover:bg-amber-800"
              >
                Restore
              </button>
              <button
                type="button"
                onClick={() => {
                  localStorage.removeItem(draftStorageKey);
                  setLocalDraftAvailable(null);
                }}
                className="rounded px-2 py-1 font-medium hover:bg-amber-100"
              >
                Discard
              </button>
            </div>
          </div>
        )}
        <div className="flex min-h-0 flex-1">
        {/* Main Ghost-style writing canvas */}
        <main className="flex-1 overflow-y-auto px-6 py-10">
          <div className="mx-auto max-w-2xl">
            {/* Feature image uploader (Ghost style) */}
            <input
              ref={coverInputRef}
              type="file"
              accept="image/jpeg,image/png,image/webp,image/gif,image/avif"
              className="hidden"
              onChange={(e) => {
                const file = e.target.files?.[0];
                if (file) void handleCoverUpload(file);
                e.target.value = '';
              }}
            />
            {coverImageUrl ? (
              <div className="group relative mb-8 overflow-hidden rounded-lg">
                <img
                  src={coverImageUrl}
                  alt={title || 'Feature image'}
                  className="max-h-96 w-full object-cover"
                />
                <div className="absolute right-3 top-3 flex gap-2 opacity-0 transition group-hover:opacity-100">
                  <button
                    type="button"
                    onClick={() => coverInputRef.current?.click()}
                    className="rounded-md bg-black/70 px-2.5 py-1 text-xs font-medium text-white hover:bg-black"
                  >
                    Replace
                  </button>
                  <button
                    type="button"
                    onClick={() => setCoverImageUrl('')}
                    className="rounded-md bg-black/70 p-1 text-white hover:bg-black"
                    aria-label="Remove feature image"
                  >
                    <X className="h-3.5 w-3.5" />
                  </button>
                </div>
              </div>
            ) : (
              <button
                type="button"
                onClick={() => coverInputRef.current?.click()}
                disabled={uploadingCover}
                className="mb-6 inline-flex items-center gap-1.5 text-sm text-[#7C8B9A] transition hover:text-[#15171A]"
              >
                <ImagePlus className="h-4 w-4" />
                {uploadingCover ? 'Uploading feature image...' : 'Add feature image'}
              </button>
            )}

            {/* Borderless title */}
            <input
              type="text"
              value={title}
              onChange={(e) => {
                setTitle(e.target.value);
                if (!slugTouched) setSlug(toSlugPreview(e.target.value));
              }}
              placeholder="Post title"
              className="mb-4 w-full border-none bg-transparent text-4xl font-bold tracking-tight text-[#15171A] placeholder-[#C5D2D9] outline-none"
            />

            {/* Real TipTap WYSIWYG rich editor with inline image rendering */}
            <GhostRichEditor
              content={contentHtml}
              postId={postId}
              onChange={(html) => {
                setContentHtml(html);
                setMarkdown(html);
              }}
              onError={(msg) => setToast({ tone: 'danger', message: msg })}
              onSuccess={(msg) => setToast({ tone: 'success', message: msg })}
            />
          </div>
          {/* Subtle Ghost-style bottom-right word count inside editor canvas */}
          <div className={`pointer-events-none fixed bottom-4 z-20 rounded-full border border-[#E5EFF5] bg-white/90 px-3 py-1 text-xs text-[#7C8B9A] shadow-sm backdrop-blur-sm transition-all ${settingsOpen ? 'right-[21.5rem]' : 'right-6'}`}>
            {wordCount} {wordCount === 1 ? 'word' : 'words'} · {readingMinutes} min read
          </div>
        </main>

        {/* Right Ghost-style 3-tab Post Settings sidebar */}
        {settingsOpen && (
          <aside className="flex w-80 shrink-0 flex-col border-l border-[#E5EFF5] bg-[#FBFCFD]">
            <div className="flex border-b border-[#E5EFF5] px-2 pt-2">
              {([
                { key: 'general', label: 'General' },
                { key: 'seo', label: 'SEO & Schedule' },
                { key: 'history', label: `History${revisions.length ? ` (${revisions.length})` : ''}` },
              ] as const).map((t) => (
                <button
                  key={t.key}
                  type="button"
                  onClick={() => setSettingsTab(t.key)}
                  className={`flex-1 border-b-2 px-1 py-2.5 text-xs font-semibold transition ${
                    settingsTab === t.key
                      ? 'border-[#15171A] text-[#15171A]'
                      : 'border-transparent text-[#7C8B9A] hover:text-[#15171A]'
                  }`}
                >
                  {t.label}
                </button>
              ))}
            </div>

            <div className="flex-1 space-y-5 overflow-y-auto p-5 text-sm">
              {settingsTab === 'general' && (
                <>
                  <div>
                    <label className="mb-1 block text-xs font-semibold text-[#15171A]">Post URL</label>
                    <input
                      type="text"
                      value={slug}
                      onChange={(e) => {
                        setSlugTouched(true);
                        setSlug(e.target.value);
                      }}
                      placeholder="post-slug"
                      className="w-full rounded-md border border-[#DDE1E5] bg-white px-2.5 py-1.5 text-xs outline-none focus:border-[#15171A]"
                    />
                    <p className="mt-1 text-[11px] text-[#7C8B9A]">
                      /posts/{toSlugPreview(slug || title) || 'post-slug'}
                    </p>
                  </div>

                  <div>
                    <div className="mb-1 flex justify-between text-xs">
                      <span className="font-semibold text-[#15171A]">Excerpt</span>
                      <span className="text-[#7C8B9A]">{excerpt.length}/500</span>
                    </div>
                    <textarea
                      rows={3}
                      maxLength={500}
                      value={excerpt}
                      onChange={(e) => setExcerpt(e.target.value)}
                      placeholder="Short summary for cards & SEO..."
                      className="w-full resize-none rounded-md border border-[#DDE1E5] bg-white px-2.5 py-1.5 text-xs outline-none focus:border-[#15171A]"
                    />
                  </div>

                  <div>
                    <label className="mb-1.5 block text-xs font-semibold text-[#15171A]">Tags</label>
                    <div className="flex flex-wrap gap-1.5">
                      {allTags.length === 0 ? (
                        <span className="text-xs text-[#7C8B9A]">No tags yet.</span>
                      ) : (
                        allTags.map((tag) => {
                          const active = selectedTagIds.includes(tag.id);
                          return (
                            <button
                              key={tag.id}
                              type="button"
                              onClick={() => toggleTag(tag.id)}
                              className={`rounded-full px-2.5 py-0.5 text-xs font-medium transition ${
                                active
                                  ? 'bg-[#15171A] text-white'
                                  : 'border border-[#DDE1E5] bg-white text-[#626D79] hover:border-[#15171A]'
                              }`}
                            >
                              {tag.name}
                            </button>
                          );
                        })
                      )}
                    </div>
                  </div>

                  <label className="flex items-center justify-between rounded-md border border-[#E5EFF5] bg-white px-3 py-2.5 text-xs font-semibold text-[#15171A]">
                    Feature this post
                    <input
                      type="checkbox"
                      checked={featured}
                      onChange={(e) => setFeatured(e.target.checked)}
                      className="h-4 w-4 accent-[#15171A]"
                    />
                  </label>

                  {postId && (
                    <div className="border-t border-[#E5EFF5] pt-4">
                      {status === 'TRASHED' ? (
                        <button
                          type="button"
                          onClick={() => setConfirmHardDeleteOpen(true)}
                          className="inline-flex w-full items-center justify-center gap-1.5 rounded-md bg-[#E53935] py-2 text-xs font-semibold text-white hover:bg-[#C62828]"
                        >
                          <Trash2 className="h-3.5 w-3.5" />
                          Delete permanently
                        </button>
                      ) : (
                        <button
                          type="button"
                          onClick={handleTrash}
                          className="inline-flex w-full items-center justify-center gap-1.5 rounded-md border border-[#E5EFF5] bg-white py-2 text-xs font-medium text-[#E53935] hover:border-[#F5C6CB] hover:bg-[#FFF5F5]"
                        >
                          <Trash2 className="h-3.5 w-3.5" />
                          Move to trash
                        </button>
                      )}
                    </div>
                  )}
                </>
              )}

              {settingsTab === 'seo' && (
                <>
                  {status !== 'TRASHED' && (
                    <div>
                      <label className="mb-1 block text-xs font-semibold text-[#15171A]">
                        Schedule publish
                      </label>
                      <input
                        type="datetime-local"
                        value={scheduledAt}
                        onChange={(e) => setScheduledAt(e.target.value)}
                        className="w-full rounded-md border border-[#DDE1E5] bg-white px-2.5 py-1.5 text-xs outline-none"
                      />
                      <button
                        type="button"
                        onClick={handleSchedule}
                        className="mt-2 w-full rounded-md border border-[#DDE1E5] bg-white py-1.5 text-xs font-semibold text-[#15171A] hover:bg-[#F2F4F7]"
                      >
                        Schedule
                      </button>
                    </div>
                  )}

                  <div className="space-y-2.5 border-t border-[#E5EFF5] pt-4">
                    <span className="block text-xs font-semibold text-[#15171A]">Search Engine Optimization</span>
                    <input
                      type="text"
                      value={metaTitle}
                      onChange={(e) => setMetaTitle(e.target.value)}
                      placeholder="Meta title"
                      className="w-full rounded-md border border-[#DDE1E5] bg-white px-2.5 py-1.5 text-xs outline-none focus:border-[#15171A]"
                    />
                    <textarea
                      rows={3}
                      value={metaDescription}
                      onChange={(e) => setMetaDescription(e.target.value)}
                      placeholder="Meta description"
                      className="w-full resize-none rounded-md border border-[#DDE1E5] bg-white px-2.5 py-1.5 text-xs outline-none focus:border-[#15171A]"
                    />
                  </div>

                  {/* Google Search preview card */}
                  <div className="rounded-lg border border-[#E5EFF5] bg-white p-3.5">
                    <div className="mb-1 text-[10px] font-semibold uppercase tracking-wider text-[#7C8B9A]">
                      Google preview
                    </div>
                    <div className="truncate text-[13px] font-medium text-[#1A0DAB]">
                      {metaTitle || title || 'Post title'}
                    </div>
                    <div className="truncate text-[11px] text-[#006621]">
                      blogs.local/posts/{toSlugPreview(slug || title) || 'post-slug'}
                    </div>
                    <div className="mt-1 line-clamp-2 text-[11px] leading-snug text-[#545454]">
                      {metaDescription || excerpt || 'Add a meta description to improve search appearance.'}
                    </div>
                  </div>
                </>
              )}

              {settingsTab === 'history' && (
                <div>
                  {!postId || revisions.length === 0 ? (
                    <p className="py-6 text-center text-xs text-[#7C8B9A]">
                      Save your post to start tracking revisions.
                    </p>
                  ) : (
                    <div className="space-y-2">
                      {revisions.map((rev) => (
                        <div
                          key={rev.id}
                          onClick={() => setPreviewRevision(rev)}
                          className="flex cursor-pointer items-center justify-between rounded-md border border-[#E5EFF5] bg-white px-3 py-2.5 text-xs transition hover:border-[#15171A]"
                        >
                          <div className="min-w-0">
                            <div className="font-semibold text-[#15171A]">Revision #{rev.revisionNumber}</div>
                            <div className="truncate text-[11px] text-[#7C8B9A]">
                              {new Date(rev.createdAt).toLocaleString()}
                            </div>
                          </div>
                          <button
                            type="button"
                            onClick={async (e) => {
                              e.stopPropagation();
                              const restored = await restorePostRevision(
                                postId,
                                rev.id,
                                rev.contentMarkdown.includes('<') ? rev.contentMarkdown : `<p>${renderSimpleMarkdown(rev.contentMarkdown)}</p>`
                              );
                              setTitle(restored.title);
                              setExcerpt(restored.excerpt ?? '');
                              setMarkdown(restored.contentMarkdown);
                              setContentHtml(restored.contentHtml);
                              setRevisions(await fetchPostRevisions(postId));
                              setToast({ tone: 'success', message: `Restored revision #${rev.revisionNumber}.` });
                            }}
                            className="inline-flex items-center gap-1 rounded px-2 py-1 text-[11px] font-medium text-[#54666D] hover:bg-[#F2F4F7] hover:text-[#15171A]"
                            title="Restore this revision"
                          >
                            <RotateCcw className="h-3.5 w-3.5" />
                            Restore
                          </button>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}
            </div>
          </aside>
        )}
        </div>
      </div>

      {/* Ghost-style Preview modal (UC-33) */}
      {previewOpen && (
        <div className="fixed inset-0 z-50 flex flex-col bg-[#F2F4F7]">
          <div className="flex h-14 shrink-0 items-center justify-between border-b border-[#DDE1E5] bg-white px-5">
            <span className="text-sm font-semibold text-[#15171A]">Post Preview</span>
            <div className="flex items-center gap-1 rounded-md border border-[#E5EFF5] bg-[#F2F4F7] p-0.5">
              <button
                type="button"
                onClick={() => setPreviewDevice('desktop')}
                className={`flex h-7 w-8 items-center justify-center rounded ${
                  previewDevice === 'desktop' ? 'bg-white text-[#15171A] shadow-sm' : 'text-[#626D79]'
                }`}
                title="Desktop preview"
              >
                <Monitor className="h-4 w-4" />
              </button>
              <button
                type="button"
                onClick={() => setPreviewDevice('mobile')}
                className={`flex h-7 w-8 items-center justify-center rounded ${
                  previewDevice === 'mobile' ? 'bg-white text-[#15171A] shadow-sm' : 'text-[#626D79]'
                }`}
                title="Mobile preview"
              >
                <Smartphone className="h-4 w-4" />
              </button>
            </div>
            <button
              type="button"
              onClick={() => setPreviewOpen(false)}
              className="flex h-8 w-8 items-center justify-center rounded-md text-[#626D79] hover:bg-[#F2F4F7] hover:text-[#15171A]"
              aria-label="Close preview"
            >
              <X className="h-4 w-4" />
            </button>
          </div>
          <div className="flex-1 overflow-y-auto p-6">
            <article
              className={`mx-auto rounded-lg bg-white p-8 shadow-sm transition-all ${
                previewDevice === 'mobile' ? 'max-w-[390px]' : 'max-w-3xl'
              }`}
            >
              {coverImageUrl && (
                <img
                  src={coverImageUrl}
                  alt={title}
                  className="mb-6 max-h-96 w-full rounded-lg object-cover"
                />
              )}
              <h1 className="text-3xl font-bold tracking-tight text-[#15171A]">
                {title || 'Untitled'}
              </h1>
              <p className="mt-2 text-xs text-[#7C8B9A]">
                {wordCount} words · {readingMinutes} min read
              </p>
              {excerpt && (
                <p className="mt-4 text-lg leading-relaxed text-[#54666D]">{excerpt}</p>
              )}
              <div
                className="ghost-content mt-6"
                dangerouslySetInnerHTML={{ __html: contentHtml }}
              />
            </article>
          </div>
        </div>
      )}

      {/* Revision Preview modal */}
      {previewRevision && postId && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4">
          <div className="flex max-h-[85vh] w-full max-w-3xl flex-col overflow-hidden rounded-xl bg-white shadow-2xl">
            <div className="flex items-center justify-between border-b border-[#E5EFF5] px-6 py-4">
              <div>
                <h3 className="text-sm font-bold text-[#15171A]">
                  Revision #{previewRevision.revisionNumber}
                </h3>
                <p className="text-xs text-[#7C8B9A]">
                  Saved {new Date(previewRevision.createdAt).toLocaleString()}
                </p>
              </div>
              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={async () => {
                    const rev = previewRevision;
                    setPreviewRevision(null);
                    const restored = await restorePostRevision(
                      postId,
                      rev.id,
                      rev.contentMarkdown.includes('<')
                        ? rev.contentMarkdown
                        : `<p>${renderSimpleMarkdown(rev.contentMarkdown)}</p>`
                    );
                    setTitle(restored.title);
                    setExcerpt(restored.excerpt ?? '');
                    setMarkdown(restored.contentMarkdown);
                    setContentHtml(restored.contentHtml);
                    setRevisions(await fetchPostRevisions(postId));
                    setToast({ tone: 'success', message: `Restored revision #${rev.revisionNumber}.` });
                  }}
                  className="inline-flex h-8 items-center gap-1.5 rounded-md bg-[#15171A] px-3.5 text-xs font-semibold text-white hover:bg-[#2A2E33]"
                >
                  <RotateCcw className="h-3.5 w-3.5" />
                  Restore this revision
                </button>
                <button
                  type="button"
                  onClick={() => setPreviewRevision(null)}
                  className="flex h-8 w-8 items-center justify-center rounded-md text-[#626D79] hover:bg-[#F2F4F7]"
                  aria-label="Close"
                >
                  <X className="h-4 w-4" />
                </button>
              </div>
            </div>
            <div className="flex-1 overflow-y-auto p-6">
              <h1 className="text-2xl font-bold text-[#15171A]">{previewRevision.title}</h1>
              {previewRevision.excerpt && (
                <p className="mt-2 text-sm text-[#54666D]">{previewRevision.excerpt}</p>
              )}
              <div
                className="ghost-content mt-6"
                dangerouslySetInnerHTML={{
                  __html: previewRevision.contentMarkdown.includes('<')
                    ? previewRevision.contentMarkdown
                    : `<p>${renderSimpleMarkdown(previewRevision.contentMarkdown)}</p>`,
                }}
              />
            </div>
          </div>
        </div>
      )}

      {/* Ghost-style confirm permanent delete modal */}
      {confirmHardDeleteOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4">
          <div className="w-full max-w-md rounded-lg bg-white p-6 shadow-xl">
            <h3 className="text-[17px] font-bold text-[#15171A]">Delete this post permanently?</h3>
            <p className="mt-2 text-sm leading-relaxed text-[#626D79]">
              You’re about to permanently delete <strong className="font-semibold text-[#15171A]">{title || 'this post'}</strong> and its uploaded images from MinIO. This action cannot be undone.
            </p>
            <div className="mt-6 flex items-center justify-end gap-2">
              <button
                type="button"
                onClick={() => setConfirmHardDeleteOpen(false)}
                className="h-9 rounded-md border border-[#DDE1E5] bg-white px-4 text-sm font-medium text-[#15171A] hover:bg-[#F2F4F7]"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={() => {
                  setConfirmHardDeleteOpen(false);
                  void handleHardDelete();
                }}
                className="h-9 rounded-md bg-[#E53935] px-4 text-sm font-semibold text-white hover:bg-[#C62828]"
              >
                Delete permanently
              </button>
            </div>
          </div>
        </div>
      )}
      {/* Subtle Ghost-style floating word count & reading time */}
      {(() => {
        const plainText = (contentHtml || markdown || '').replace(/<[^>]+>/g, ' ').trim();
        const wordCount = plainText ? plainText.split(/\s+/).filter(Boolean).length : 0;
        const readMin = Math.max(1, Math.ceil(wordCount / 200));
        return (
          <div className="pointer-events-none fixed bottom-4 right-5 z-20 rounded-full border border-ghost-border bg-white/90 px-3 py-1 text-[11px] font-medium text-ghost-muted shadow-sm backdrop-blur">
            {wordCount} {wordCount === 1 ? 'word' : 'words'} · {readMin} min read
          </div>
        );
      })()}
    </div>
  );
}
