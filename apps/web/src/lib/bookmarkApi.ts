import { api, type ApiResponse } from './api';

export interface BookmarkItem {
  postId: string;
  createdAt: string;
}

export const bookmarkApi = {
  list: async (): Promise<BookmarkItem[]> => {
    const res = await api.get<ApiResponse<BookmarkItem[]>>('/bookmarks');
    return res.data.data;
  },
  add: async (postId: string): Promise<BookmarkItem> => {
    const res = await api.post<ApiResponse<BookmarkItem>>(`/bookmarks/${postId}`);
    return res.data.data;
  },
  remove: async (postId: string): Promise<void> => {
    await api.delete(`/bookmarks/${postId}`);
  },
};
