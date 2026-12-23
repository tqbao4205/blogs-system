import { api, type ApiResponse } from './api';

export interface TagItem {
  id: string;
  name: string;
  slug: string;
  description: string | null;
  postCount: number;
  createdAt: string;
  updatedAt: string;
}

export interface TagPayload {
  name: string;
  slug?: string;
  description?: string;
}

export async function fetchAdminTags(params: {
  q?: string;
  sort?: 'name_asc' | 'posts_count_desc';
  page?: number;
  limit?: number;
}): Promise<TagItem[]> {
  const res = await api.get<ApiResponse<TagItem[]>>('/admin/tags', { params });
  return res.data.data ?? [];
}

export async function createTag(payload: TagPayload): Promise<TagItem> {
  const res = await api.post<ApiResponse<TagItem>>('/admin/tags', payload);
  return res.data.data;
}

export async function updateTag(id: string, payload: TagPayload): Promise<TagItem> {
  const res = await api.put<ApiResponse<TagItem>>(`/admin/tags/${id}`, payload);
  return res.data.data;
}

export async function deleteTag(id: string): Promise<void> {
  await api.delete(`/admin/tags/${id}`);
}
