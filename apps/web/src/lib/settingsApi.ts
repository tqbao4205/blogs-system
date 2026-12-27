import { api, type ApiResponse } from './api';

export interface NavigationItem {
  label: string;
  url: string;
  openInNewTab: boolean;
}

export interface SiteSettings {
  siteTitle: string;
  siteDescription: string;
  logoUrl: string | null;
  coverImageUrl: string | null;
  accentColor: string;
  timezone: string;
  footerText: string;
  commentsEnabled: boolean;
  primaryNavigation: NavigationItem[];
  secondaryNavigation: NavigationItem[];
  updatedAt?: string;
}

export interface UpdateGeneralSettingsPayload {
  siteTitle: string;
  siteDescription: string;
  logoUrl?: string | null;
  coverImageUrl?: string | null;
  accentColor: string;
  timezone: string;
  footerText: string;
  commentsEnabled: boolean;
}

export const DEFAULT_SITE_SETTINGS: SiteSettings = {
  siteTitle: 'Blogs System',
  siteDescription: 'Stories, ideas, and engineering insights.',
  logoUrl: null,
  coverImageUrl: null,
  accentColor: '#15171A',
  timezone: 'Asia/Ho_Chi_Minh',
  footerText: '© Blogs System. Powered by Ghost-inspired architecture.',
  commentsEnabled: true,
  primaryNavigation: [
    { label: 'Home', url: '/', openInNewTab: false },
    { label: 'About', url: '/pages/about', openInNewTab: false },
  ],
  secondaryNavigation: [
    { label: 'About', url: '/pages/about', openInNewTab: false },
    { label: 'Contact', url: '/pages/contact', openInNewTab: false },
    { label: 'Privacy Policy', url: '/pages/privacy', openInNewTab: false },
  ],
};

export const settingsApi = {
  getPublicSettings: async (): Promise<SiteSettings> => {
    const res = await api.get<ApiResponse<SiteSettings>>('/settings');
    return res.data.data;
  },

  updateGeneral: async (payload: UpdateGeneralSettingsPayload): Promise<SiteSettings> => {
    const res = await api.put<ApiResponse<SiteSettings>>('/admin/settings', payload);
    return res.data.data;
  },

  updateNavigation: async (
    primaryNavigation: NavigationItem[],
    secondaryNavigation: NavigationItem[]
  ): Promise<SiteSettings> => {
    const res = await api.put<ApiResponse<SiteSettings>>('/admin/settings/navigation', {
      primaryNavigation,
      secondaryNavigation,
    });
    return res.data.data;
  },
};
