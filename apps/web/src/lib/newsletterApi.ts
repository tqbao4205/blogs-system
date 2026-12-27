import { api, type ApiResponse } from './api';

export type SubscriberStatus = 'PENDING' | 'ACTIVE' | 'UNSUBSCRIBED';
export type CampaignStatus = 'DRAFT' | 'SENDING' | 'SENT' | 'FAILED';

export interface SubscriberItem {
  id: string;
  email: string;
  status: SubscriberStatus;
  createdAt: string;
  confirmedAt: string | null;
}

export interface CampaignItem {
  id: string;
  postId: string | null;
  subject: string;
  status: CampaignStatus;
  sentCount: number;
  failedCount: number;
  createdAt: string;
  sentAt: string | null;
}

export interface SendCampaignPayload {
  postId?: string | null;
  subject: string;
  postSlug?: string | null;
  excerpt?: string | null;
}

export const newsletterApi = {
  /** UC-27: Đăng ký nhận bản tin (Double Opt-in). */
  subscribe: async (email: string): Promise<SubscriberItem> => {
    const res = await api.post<ApiResponse<SubscriberItem>>('/newsletter/subscribe', { email });
    return res.data.data;
  },

  /** UC-28: Xác nhận đăng ký từ token trong email. */
  confirm: async (token: string): Promise<SubscriberItem> => {
    const res = await api.get<ApiResponse<SubscriberItem>>('/newsletter/confirm', {
      params: { token },
    });
    return res.data.data;
  },

  /** UC-29: Hủy đăng ký từ token trong email. */
  unsubscribe: async (token: string): Promise<SubscriberItem> => {
    const res = await api.post<ApiResponse<SubscriberItem>>('/newsletter/unsubscribe', null, {
      params: { token },
    });
    return res.data.data;
  },

  /** UC-66: Admin xem danh sách subscriber. */
  listSubscribers: async (status?: SubscriberStatus): Promise<SubscriberItem[]> => {
    const res = await api.get<ApiResponse<SubscriberItem[]>>('/admin/newsletter/subscribers', {
      params: status ? { status } : undefined,
    });
    return res.data.data ?? [];
  },

  /** UC-67: Admin xem lịch sử các chiến dịch Newsletter. */
  listCampaigns: async (): Promise<CampaignItem[]> => {
    const res = await api.get<ApiResponse<CampaignItem[]>>('/admin/newsletter/campaigns');
    return res.data.data ?? [];
  },

  /** UC-72: Admin tạo & gửi chiến dịch Newsletter thủ công. */
  sendCampaign: async (payload: SendCampaignPayload): Promise<CampaignItem> => {
    const res = await api.post<ApiResponse<CampaignItem>>('/admin/newsletter/campaigns', payload);
    return res.data.data;
  },

  /** UC-68: Admin gửi lại chiến dịch Newsletter bị FAILED. */
  retryCampaign: async (id: string): Promise<CampaignItem> => {
    const res = await api.post<ApiResponse<CampaignItem>>(`/admin/newsletter/campaigns/${id}/retry`);
    return res.data.data;
  },
};
