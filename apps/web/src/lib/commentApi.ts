import { api, type ApiResponse } from './api';

export interface CommentItem {
  id: string;
  postId: string;
  authorId: string;
  authorName?: string | null;
  authorAvatar?: string | null;
  parentId: string | null;
  content: string;
  status: 'VISIBLE' | 'HIDDEN' | 'DELETED';
  createdAt: string;
  updatedAt: string;
  replies: CommentItem[];
}

export interface CommentRealtimeEvent {
  type: 'CREATED' | 'UPDATED' | 'DELETED' | 'HIDDEN' | 'UNHIDDEN';
  comment: CommentItem;
}

export const commentApi = {
  /** UC-21: Lấy danh sách bình luận 2 cấp của bài viết. */
  listByPost: async (postId: string): Promise<CommentItem[]> => {
    const res = await api.get<ApiResponse<CommentItem[]>>(`/posts/${postId}/comments`);
    return res.data.data;
  },
  /** UC-22: Tạo bình luận gốc hoặc reply cấp 2. */
  create: async (postId: string, content: string, parentId?: string | null): Promise<CommentItem> => {
    const res = await api.post<ApiResponse<CommentItem>>('/comments', {
      postId,
      parentId: parentId ?? null,
      content,
    });
    return res.data.data;
  },
  /** UC-23: Chỉnh sửa bình luận chính chủ. */
  update: async (id: string, content: string): Promise<CommentItem> => {
    const res = await api.put<ApiResponse<CommentItem>>(`/comments/${id}`, { content });
    return res.data.data;
  },
  /** UC-24: Xóa mềm bình luận chính chủ. */
  remove: async (id: string): Promise<void> => {
    await api.delete(`/comments/${id}`);
  },
  /** UC-25: Báo cáo bình luận vi phạm. */
  report: async (id: string, reason: string): Promise<void> => {
    await api.post(`/comments/${id}/report`, { reason });
  },
  /** Lấy danh sách commentId người dùng hiện tại đã từng báo cáo. */
  listMyReportedIds: async (): Promise<string[]> => {
    const res = await api.get<ApiResponse<string[]>>('/comments/my-reports');
    return res.data.data;
  },
};
