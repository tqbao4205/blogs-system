import React, { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { DEFAULT_SITE_SETTINGS, settingsApi, type SiteSettings } from '../lib/settingsApi';

interface SiteSettingsContextValue {
  settings: SiteSettings;
  loaded: boolean;
  refreshSettings: () => Promise<void>;
  applySettings: (next: SiteSettings) => void;
}

const SiteSettingsContext = createContext<SiteSettingsContextValue>({
  settings: DEFAULT_SITE_SETTINGS,
  loaded: false,
  refreshSettings: async () => {},
  applySettings: () => {},
});

function syncDocumentBrand(settings: SiteSettings) {
  document.documentElement.style.setProperty('--ghost-accent', settings.accentColor || '#15171A');
  if (settings.siteTitle) {
    document.title = settings.siteTitle;
  }
}

export function SiteSettingsProvider({ children }: { children: React.ReactNode }) {
  const [settings, setSettings] = useState<SiteSettings>(DEFAULT_SITE_SETTINGS);
  const [loaded, setLoaded] = useState(false);

  const applySettings = useCallback((next: SiteSettings) => {
    setSettings(next);
    syncDocumentBrand(next);
  }, []);

  const refreshSettings = useCallback(async () => {
    try {
      const next = await settingsApi.getPublicSettings();
      if (next) {
        applySettings(next);
      }
    } catch {
      syncDocumentBrand(DEFAULT_SITE_SETTINGS);
    } finally {
      setLoaded(true);
    }
  }, [applySettings]);

  useEffect(() => {
    void refreshSettings();
  }, [refreshSettings]);

  return (
    <SiteSettingsContext.Provider value={{ settings, loaded, refreshSettings, applySettings }}>
      {children}
    </SiteSettingsContext.Provider>
  );
}

export function useSiteSettings() {
  return useContext(SiteSettingsContext);
}
