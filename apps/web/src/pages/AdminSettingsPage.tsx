import { useEffect, useState } from 'react';
import { ArrowDown, ArrowUp, Plus, Save, Trash2 } from 'lucide-react';
import { AdminLayout } from '../components/AdminLayout';
import { Toast } from '../components/ui';
import { useSiteSettings } from '../context/SiteSettingsContext';
import { settingsApi, type NavigationItem } from '../lib/settingsApi';

const ACCENT_PRESETS = [
  { label: 'Obsidian', hex: '#15171A' },
  { label: 'Ghost Pink', hex: '#FF1A75' },
  { label: 'Ghost Green', hex: '#30CF43' },
  { label: 'Cobalt', hex: '#2563EB' },
  { label: 'Amber', hex: '#D97706' },
];

type SettingsTab = 'general' | 'branding' | 'navigation';

/**
 * Trang quản trị Site Settings (UC-55 & UC-56) theo phong cách Ghost Settings.
 */
export function AdminSettingsPage() {
  const { settings, applySettings } = useSiteSettings();
  const [tab, setTab] = useState<SettingsTab>('general');

  const [siteTitle, setSiteTitle] = useState(settings.siteTitle);
  const [siteDescription, setSiteDescription] = useState(settings.siteDescription);
  const [logoUrl, setLogoUrl] = useState(settings.logoUrl ?? '');
  const [footerText, setFooterText] = useState(settings.footerText);
  const [timezone, setTimezone] = useState(settings.timezone);
  const [accentColor, setAccentColor] = useState(settings.accentColor);
  const [commentsEnabled, setCommentsEnabled] = useState(settings.commentsEnabled);

  const [primaryNav, setPrimaryNav] = useState<NavigationItem[]>(settings.primaryNavigation);
  const [secondaryNav, setSecondaryNav] = useState<NavigationItem[]>(settings.secondaryNavigation);

  const [saving, setSaving] = useState(false);
  const [toast, setToast] = useState<{ tone: 'success' | 'danger'; message: string } | null>(null);

  useEffect(() => {
    setSiteTitle(settings.siteTitle);
    setSiteDescription(settings.siteDescription);
    setLogoUrl(settings.logoUrl ?? '');
    setFooterText(settings.footerText);
    setTimezone(settings.timezone);
    setAccentColor(settings.accentColor);
    setCommentsEnabled(settings.commentsEnabled);
    setPrimaryNav(settings.primaryNavigation);
    setSecondaryNav(settings.secondaryNavigation);
  }, [settings]);

  const handleSaveGeneral = async (e?: React.FormEvent) => {
    e?.preventDefault();
    setSaving(true);
    try {
      const updated = await settingsApi.updateGeneral({
        siteTitle: siteTitle.trim(),
        siteDescription: siteDescription.trim(),
        logoUrl: logoUrl.trim() || null,
        coverImageUrl: settings.coverImageUrl,
        accentColor: accentColor.trim(),
        timezone: timezone.trim(),
        footerText: footerText.trim(),
        commentsEnabled,
      });
      applySettings(updated);
      setToast({ tone: 'success', message: 'Site settings saved.' });
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
      setToast({ tone: 'danger', message: msg || 'Could not save site settings.' });
    } finally {
      setSaving(false);
    }
  };

  const handleSaveNavigation = async () => {
    setSaving(true);
    try {
      const updated = await settingsApi.updateNavigation(primaryNav, secondaryNav);
      applySettings(updated);
      setToast({ tone: 'success', message: 'Navigation updated.' });
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
      setToast({ tone: 'danger', message: msg || 'Could not save navigation.' });
    } finally {
      setSaving(false);
    }
  };

  return (
    <AdminLayout>
      {toast && <Toast tone={toast.tone} message={toast.message} onClose={() => setToast(null)} />}

      <div className="mx-auto max-w-4xl space-y-6">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-ghost-ink">Settings</h1>
          <p className="mt-1 text-sm text-ghost-muted">
            Configure publication branding, accent color, comments, and site navigation.
          </p>
        </div>

        <div className="flex items-center gap-6 border-b border-ghost-border">
          {(
            [
              { id: 'general', label: 'General' },
              { id: 'branding', label: 'Design & Branding' },
              { id: 'navigation', label: 'Navigation' },
            ] as { id: SettingsTab; label: string }[]
          ).map((t) => (
            <button
              key={t.id}
              type="button"
              onClick={() => setTab(t.id)}
              className={`border-b-2 pb-3 text-sm font-medium transition ${
                tab === t.id
                  ? 'border-ghost-ink text-ghost-ink'
                  : 'border-transparent text-ghost-muted hover:text-ghost-ink'
              }`}
            >
              {t.label}
            </button>
          ))}
        </div>

        {tab === 'general' && (
          <form onSubmit={handleSaveGeneral} className="space-y-5 rounded-xl border border-ghost-border bg-white p-6">
            <div>
              <label className="mb-1 block text-xs font-semibold text-ghost-ink">Site title</label>
              <input
                required
                value={siteTitle}
                onChange={(e) => setSiteTitle(e.target.value)}
                className="w-full rounded-md border border-ghost-border px-3 py-2 text-sm outline-none focus:border-ghost-ink"
              />
            </div>
            <div>
              <label className="mb-1 block text-xs font-semibold text-ghost-ink">Site description</label>
              <textarea
                rows={2}
                value={siteDescription}
                onChange={(e) => setSiteDescription(e.target.value)}
                className="w-full rounded-md border border-ghost-border px-3 py-2 text-sm outline-none focus:border-ghost-ink"
              />
            </div>
            <div className="grid gap-4 sm:grid-cols-2">
              <div>
                <label className="mb-1 block text-xs font-semibold text-ghost-ink">Logo URL (optional)</label>
                <input
                  value={logoUrl}
                  onChange={(e) => setLogoUrl(e.target.value)}
                  placeholder="https://..."
                  className="w-full rounded-md border border-ghost-border px-3 py-2 text-sm outline-none focus:border-ghost-ink"
                />
              </div>
              <div>
                <label className="mb-1 block text-xs font-semibold text-ghost-ink">Timezone (IANA)</label>
                <input
                  required
                  value={timezone}
                  onChange={(e) => setTimezone(e.target.value)}
                  className="w-full rounded-md border border-ghost-border px-3 py-2 text-sm outline-none focus:border-ghost-ink"
                />
              </div>
            </div>
            <div>
              <label className="mb-1 block text-xs font-semibold text-ghost-ink">Footer text</label>
              <input
                value={footerText}
                onChange={(e) => setFooterText(e.target.value)}
                className="w-full rounded-md border border-ghost-border px-3 py-2 text-sm outline-none focus:border-ghost-ink"
              />
            </div>
            <label className="flex items-center justify-between rounded-lg border border-ghost-border bg-ghost-surface px-4 py-3">
              <div>
                <div className="text-sm font-semibold text-ghost-ink">Allow comments</div>
                <div className="text-xs text-ghost-muted">Show reader comments below published articles.</div>
              </div>
              <input
                type="checkbox"
                checked={commentsEnabled}
                onChange={(e) => setCommentsEnabled(e.target.checked)}
                className="h-4 w-4 accent-ghost-ink"
              />
            </label>
            <div className="flex justify-end pt-2">
              <button
                type="submit"
                disabled={saving}
                className="inline-flex items-center gap-2 rounded-md bg-ghost-ink px-4 py-2 text-sm font-semibold text-white hover:bg-black disabled:opacity-60"
              >
                <Save className="h-4 w-4" />
                {saving ? 'Saving...' : 'Save General Settings'}
              </button>
            </div>
          </form>
        )}

        {tab === 'branding' && (
          <div className="grid gap-6 lg:grid-cols-2">
            <form onSubmit={handleSaveGeneral} className="space-y-5 rounded-xl border border-ghost-border bg-white p-6">
              <div>
                <label className="mb-2 block text-xs font-semibold text-ghost-ink">Accent color</label>
                <div className="flex items-center gap-3">
                  <input
                    type="color"
                    value={/^#[0-9A-Fa-f]{6}$/.test(accentColor) ? accentColor : '#15171A'}
                    onChange={(e) => setAccentColor(e.target.value.toUpperCase())}
                    className="h-10 w-14 cursor-pointer rounded border border-ghost-border bg-white p-1"
                  />
                  <input
                    value={accentColor}
                    onChange={(e) => setAccentColor(e.target.value)}
                    aria-label="Accent color hex"
                    className="w-36 rounded-md border border-ghost-border px-3 py-2 font-mono text-sm uppercase outline-none focus:border-ghost-ink"
                  />
                </div>
              </div>
              <div>
                <div className="mb-2 text-xs font-semibold text-ghost-muted">Presets</div>
                <div className="flex flex-wrap gap-2">
                  {ACCENT_PRESETS.map((p) => (
                    <button
                      key={p.hex}
                      type="button"
                      onClick={() => setAccentColor(p.hex)}
                      className="inline-flex items-center gap-2 rounded-full border border-ghost-border bg-white px-3 py-1 text-xs font-medium text-ghost-ink hover:border-ghost-ink"
                    >
                      <span className="h-3 w-3 rounded-full" style={{ backgroundColor: p.hex }} />
                      {p.label}
                    </button>
                  ))}
                </div>
              </div>
              <div className="flex justify-end pt-2">
                <button
                  type="submit"
                  disabled={saving}
                  className="inline-flex items-center gap-2 rounded-md bg-ghost-ink px-4 py-2 text-sm font-semibold text-white hover:bg-black disabled:opacity-60"
                >
                  <Save className="h-4 w-4" />
                  {saving ? 'Saving...' : 'Save Branding'}
                </button>
              </div>
            </form>

            {/* Live Mini Preview */}
            <div className="rounded-xl border border-ghost-border bg-white p-6">
              <div className="mb-3 text-xs font-semibold uppercase tracking-wider text-ghost-muted">
                Live Preview
              </div>
              <div className="rounded-xl border border-ghost-line p-4">
                <div className="flex items-center justify-between border-b border-ghost-line pb-3">
                  <span className="font-bold text-ghost-ink">{siteTitle || 'Blogs System'}</span>
                  <span
                    className="rounded-full px-3 py-1 text-xs font-semibold text-white"
                    style={{ backgroundColor: accentColor }}
                  >
                    Subscribe
                  </span>
                </div>
                <div className="pt-4">
                  <span
                    className="text-[11px] font-bold uppercase tracking-wider"
                    style={{ color: accentColor }}
                  >
                    Engineering
                  </span>
                  <h3 className="mt-1 text-lg font-bold text-ghost-ink">
                    Building a Ghost-style publication
                  </h3>
                  <p className="mt-1 text-xs text-ghost-muted">
                    {siteDescription || 'Stories, ideas, and engineering insights.'}
                  </p>
                </div>
              </div>
            </div>
          </div>
        )}

        {tab === 'navigation' && (
          <div className="space-y-6 rounded-xl border border-ghost-border bg-white p-6">
            <NavEditorSection
              title="Primary Navigation (Header)"
              items={primaryNav}
              max={10}
              onChange={setPrimaryNav}
            />
            <div className="border-t border-ghost-border pt-6">
              <NavEditorSection
                title="Secondary Navigation (Footer)"
                items={secondaryNav}
                max={12}
                onChange={setSecondaryNav}
              />
            </div>
            <div className="flex justify-end pt-2">
              <button
                type="button"
                onClick={handleSaveNavigation}
                disabled={saving}
                className="inline-flex items-center gap-2 rounded-md bg-ghost-ink px-4 py-2 text-sm font-semibold text-white hover:bg-black disabled:opacity-60"
              >
                <Save className="h-4 w-4" />
                {saving ? 'Saving...' : 'Save Navigation'}
              </button>
            </div>
          </div>
        )}
      </div>
    </AdminLayout>
  );
}

function NavEditorSection({
  title,
  items,
  max,
  onChange,
}: {
  title: string;
  items: NavigationItem[];
  max: number;
  onChange: (next: NavigationItem[]) => void;
}) {
  const updateItem = (idx: number, patch: Partial<NavigationItem>) => {
    onChange(items.map((item, i) => (i === idx ? { ...item, ...patch } : item)));
  };

  const move = (idx: number, dir: -1 | 1) => {
    const target = idx + dir;
    if (target < 0 || target >= items.length) return;
    const copy = [...items];
    [copy[idx], copy[target]] = [copy[target], copy[idx]];
    onChange(copy);
  };

  return (
    <div className="space-y-3">
      <div className="flex items-center justify-between">
        <h2 className="text-sm font-semibold text-ghost-ink">{title}</h2>
        <button
          type="button"
          disabled={items.length >= max}
          onClick={() => onChange([...items, { label: 'New link', url: '/', openInNewTab: false }])}
          className="inline-flex items-center gap-1 rounded-md border border-ghost-border px-2.5 py-1 text-xs font-medium text-ghost-ink hover:bg-gray-50 disabled:opacity-50"
        >
          <Plus className="h-3.5 w-3.5" />
          Add item
        </button>
      </div>
      <div className="space-y-2">
        {items.map((item, idx) => (
          <div key={idx} className="flex flex-wrap items-center gap-2 rounded-lg border border-ghost-border bg-ghost-surface p-2.5">
            <input
              value={item.label}
              onChange={(e) => updateItem(idx, { label: e.target.value })}
              placeholder="Label"
              className="w-36 rounded border border-ghost-border bg-white px-2.5 py-1.5 text-xs outline-none focus:border-ghost-ink"
            />
            <input
              value={item.url}
              onChange={(e) => updateItem(idx, { url: e.target.value })}
              placeholder="/pages/about or https://..."
              className="min-w-[180px] flex-1 rounded border border-ghost-border bg-white px-2.5 py-1.5 text-xs outline-none focus:border-ghost-ink"
            />
            <label className="flex items-center gap-1 text-[11px] text-ghost-muted">
              <input
                type="checkbox"
                checked={item.openInNewTab}
                onChange={(e) => updateItem(idx, { openInNewTab: e.target.checked })}
              />
              New tab
            </label>
            <button type="button" onClick={() => move(idx, -1)} className="rounded p-1 text-ghost-muted hover:bg-white">
              <ArrowUp className="h-3.5 w-3.5" />
            </button>
            <button type="button" onClick={() => move(idx, 1)} className="rounded p-1 text-ghost-muted hover:bg-white">
              <ArrowDown className="h-3.5 w-3.5" />
            </button>
            <button
              type="button"
              onClick={() => onChange(items.filter((_, i) => i !== idx))}
              className="rounded p-1 text-red-500 hover:bg-red-50"
            >
              <Trash2 className="h-3.5 w-3.5" />
            </button>
          </div>
        ))}
      </div>
    </div>
  );
}
