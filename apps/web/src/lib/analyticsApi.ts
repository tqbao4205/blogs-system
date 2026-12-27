import { api, type ApiResponse } from './api';

export type AnalyticsRange = '7d' | '30d' | '90d' | 'all';

export interface DailyPostView {
  date: string;
  views: number;
}

export interface TopPostView {
  postId: string;
  views: number;
}

export interface RecentCommentSummary {
  id: string;
  postId: string;
  authorId: string;
  authorName: string | null;
  content: string;
  status: string;
  createdAt: string;
}

export interface AnalyticsOverview {
  range: AnalyticsRange;
  totalViews: number;
  previousViews: number;
  activeSubscribers: number;
  openReports: number;
  totalComments: number;
  dailyViews: DailyPostView[];
  topPosts: TopPostView[];
  recentComments: RecentCommentSummary[];
}

export const analyticsApi = {
  /** UC-70: Ghi nhận lượt xem bài viết bất đồng bộ (fail-open). */
  trackView: async (postId: string): Promise<void> => {
    try {
      await api.post(`/analytics/posts/${postId}/view`);
    } catch {
      // Fail-open: không bao giờ làm gián đoạn trải nghiệm đọc bài
    }
  },

  /** UC-69: Lấy tổng quan Analytics Dashboard cho Admin. */
  getOverview: async (range: AnalyticsRange = '30d'): Promise<AnalyticsOverview> => {
    const res = await api.get<ApiResponse<AnalyticsOverview>>('/admin/analytics', {
      params: { range },
    });
    return res.data.data;
  },
};
