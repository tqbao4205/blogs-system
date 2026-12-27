import { api, type ApiResponse } from './api';

export type PostStatus = 'DRAFT' | 'SCHEDULED' | 'PUBLISHED' | 'TRASHED';

export interface PostSummary {
  id: string;
  authorId: string;
  title: string;
  slug: string;
  excerpt: string | null;
  coverImageUrl: string | null;
  status: PostStatus;
  featured: boolean;
  readingTimeMin: number;
  tagIds: string[];
  tags?: { id: string; name: string; slug: string }[];
  publishedAt: string | null;
  scheduledAt: string | null;
  trashedAt: string | null;
  updatedAt: string;
}

export interface PostDetail extends PostSummary {
  contentMarkdown: string;
  contentHtml: string;
  metaTitle: string | null;
  metaDescription: string | null;
  ogImageUrl: string | null;
  createdAt: string;
}

export interface PostRevisionItem {
  id: string;
  postId: string;
  editorId: string;
  revisionNumber: number;
  title: string;
  excerpt: string | null;
  contentMarkdown: string;
  createdAt: string;
}

export interface PostPayload {
  title: string;
  slug?: string;
  excerpt?: string;
  contentMarkdown: string;
  contentHtml: string;
  coverImageUrl?: string;
  featured: boolean;
  metaTitle?: string;
  metaDescription?: string;
  ogImageUrl?: string;
  tagIds: string[];
}

export interface MediaUploadResult {
  id: string;
  fileName: string;
  url: string;
  contentType: string;
  sizeBytes: number;
}

export async function fetchAdminPosts(params: {
  status?: PostStatus;
  tagId?: string;
  q?: string;
  page?: number;
  limit?: number;
}): Promise<PostSummary[]> {
  const res = await api.get<ApiResponse<PostSummary[]>>('/admin/posts', { params });
  return res.data.data ?? [];
}

export async function fetchAdminPost(id: string): Promise<PostDetail> {
  const res = await api.get<ApiResponse<PostDetail>>(`/admin/posts/${id}`);
  return res.data.data;
}

export async function createPost(payload: PostPayload): Promise<PostDetail> {
  const res = await api.post<ApiResponse<PostDetail>>('/admin/posts', payload);
  return res.data.data;
}

export async function updatePost(id: string, payload: PostPayload): Promise<PostDetail> {
  const res = await api.put<ApiResponse<PostDetail>>(`/admin/posts/${id}`, payload);
  return res.data.data;
}

export async function publishPost(id: string): Promise<PostDetail> {
  const res = await api.post<ApiResponse<PostDetail>>(`/admin/posts/${id}/publish`);
  return res.data.data;
}

export async function schedulePost(id: string, scheduledAt: string): Promise<PostDetail> {
  const res = await api.post<ApiResponse<PostDetail>>(`/admin/posts/${id}/schedule`, { scheduledAt });
  return res.data.data;
}

export async function unpublishPost(id: string): Promise<PostDetail> {
  const res = await api.post<ApiResponse<PostDetail>>(`/admin/posts/${id}/unpublish`);
  return res.data.data;
}

export async function trashPost(id: string): Promise<PostDetail> {
  const res = await api.post<ApiResponse<PostDetail>>(`/admin/posts/${id}/trash`);
  return res.data.data;
}

export async function restorePost(id: string): Promise<PostDetail> {
  const res = await api.post<ApiResponse<PostDetail>>(`/admin/posts/${id}/restore`);
  return res.data.data;
}

export async function hardDeletePost(id: string): Promise<void> {
  await api.delete(`/admin/posts/${id}`);
}

export async function fetchPostRevisions(id: string): Promise<PostRevisionItem[]> {
  const res = await api.get<ApiResponse<PostRevisionItem[]>>(`/admin/posts/${id}/revisions`);
  return res.data.data ?? [];
}

export async function restorePostRevision(id: string, revId: string, renderedHtml: string): Promise<PostDetail> {
  const res = await api.post<ApiResponse<PostDetail>>(
    `/admin/posts/${id}/revisions/${revId}/restore`,
    null,
    { params: { renderedHtml } }
  );
  return res.data.data;
}

export async function uploadMedia(file: File, altText?: string, postId?: string | null): Promise<MediaUploadResult> {
  const formData = new FormData();
  formData.append('file', file);
  if (altText) {
    formData.append('altText', altText);
  }
  if (postId) {
    formData.append('postId', postId);
  }
  const res = await api.post<ApiResponse<MediaUploadResult>>('/admin/media', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  });
  return res.data.data;
}
