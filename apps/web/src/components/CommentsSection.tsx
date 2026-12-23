import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Client } from '@stomp/stompjs';
import { Flag, MessageSquare, Pencil, Reply, Send, Trash2 } from 'lucide-react';
import { commentApi, type CommentItem, type CommentRealtimeEvent } from '../lib/commentApi';
import { api, type ApiResponse } from '../lib/api';
import { useAuth } from '../context/AuthContext';

interface CommentsSectionProps {
  postId: string;
}

/**
 * Khung bình luận 2 cấp (comment gốc + reply cấp 2) có cập nhật realtime qua STOMP WebSocket.
 */
export function CommentsSection({ postId }: CommentsSectionProps) {
  const { isAuthenticated } = useAuth();
  const [comments, setComments] = useState<CommentItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [newContent, setNewContent] = useState('');
  const [submitting, setSubmitting] = useState(false);

  // State cho reply cấp 2
  const [replyingTo, setReplyingTo] = useState<string | null>(null);
  const [replyContent, setReplyContent] = useState('');

  // State cho chỉnh sửa bình luận
  const [editingId, setEditingId] = useState<string | null>(null);
  const [editContent, setEditContent] = useState('');

  // Thông tin người dùng đang đăng nhập để phân biệt chủ bình luận và hiển thị displayName + avatar
  const [currentUserId, setCurrentUserId] = useState<string | null>(null);
  const [currentDisplayName, setCurrentDisplayName] = useState<string | null>(null);
  const [currentAvatarUrl, setCurrentAvatarUrl] = useState<string | null>(null);

  // State modal báo cáo vi phạm
  const [reportedIds, setReportedIds] = useState<Set<string>>(new Set());
  const [reportTargetId, setReportTargetId] = useState<string | null>(null);
  const [reportReason, setReportReason] = useState<string>('Spam or advertising');
  const [reportCustomReason, setReportCustomReason] = useState<string>('');
  const [reportSubmitting, setReportSubmitting] = useState(false);

  const REPORT_REASONS = [
    'Spam or advertising',
    'Harassment or hate speech',
    'Misinformation',
    'Inappropriate content',
    'Other',
  ];

  useEffect(() => {
    if (!isAuthenticated) {
      setCurrentUserId(null);
      setCurrentDisplayName(null);
      setCurrentAvatarUrl(null);
      return;
    }
    api
      .get<ApiResponse<{ userId: string; displayName: string; avatarUrl?: string | null }>>('/profile/me')
      .then((res) => {
        setCurrentUserId(res.data.data?.userId ?? null);
        setCurrentDisplayName(res.data.data?.displayName ?? null);
        setCurrentAvatarUrl(res.data.data?.avatarUrl ?? null);
      })
      .catch(() => {
        setCurrentUserId(null);
        setCurrentDisplayName(null);
        setCurrentAvatarUrl(null);
      });
    commentApi
      .listMyReportedIds()
      .then((ids) => setReportedIds(new Set(ids)))
      .catch(() => setReportedIds(new Set()));
  }, [isAuthenticated]);

  // 1. Tải danh sách bình luận ban đầu (UC-21)
  useEffect(() => {
    setLoading(true);
    commentApi
      .listByPost(postId)
      .then(setComments)
      .catch(() => setComments([]))
      .finally(() => setLoading(false));
  }, [postId]);

  // 2. Kết nối STOMP WebSocket để nhận sự kiện realtime (CREATED / UPDATED / DELETED / HIDDEN / UNHIDDEN)
  useEffect(() => {
    const wsProtocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    const brokerURL = `${wsProtocol}//localhost:8000/ws/comments`;

    const client = new Client({
      brokerURL,
      reconnectDelay: 5000,
      onConnect: () => {
        client.subscribe(`/topic/posts/${postId}/comments`, (message) => {
          const event: CommentRealtimeEvent = JSON.parse(message.body);
          applyRealtimeEvent(event);
        });
      },
    });

    client.activate();
    return () => {
      void client.deactivate();
    };
  }, [postId]);

  /** Áp dụng sự kiện WebSocket vào cây bình luận hiện tại. */
  const applyRealtimeEvent = (event: CommentRealtimeEvent) => {
    const incoming = event.comment;
    setComments((prev) => {
      if (event.type === 'CREATED') {
        if (!incoming.parentId) {
          if (prev.some((c) => c.id === incoming.id)) return prev;
          return [...prev, { ...incoming, replies: [] }];
        }
        return prev.map((root) => {
          if (root.id !== incoming.parentId) return root;
          if (root.replies.some((r) => r.id === incoming.id)) return root;
          return { ...root, replies: [...root.replies, incoming] };
        });
      }

      if (event.type === 'UPDATED') {
        return prev.map((root) => {
          if (root.id === incoming.id) return { ...root, content: incoming.content, updatedAt: incoming.updatedAt };
          return {
            ...root,
            replies: root.replies.map((r) =>
              r.id === incoming.id ? { ...r, content: incoming.content, updatedAt: incoming.updatedAt } : r
            ),
          };
        });
      }

      if (event.type === 'DELETED' || event.type === 'HIDDEN') {
        return prev
          .filter((root) => root.id !== incoming.id)
          .map((root) => ({
            ...root,
            replies: root.replies.filter((r) => r.id !== incoming.id),
          }));
      }

      if (event.type === 'UNHIDDEN') {
        void commentApi.listByPost(postId).then(setComments);
      }
      return prev;
    });
  };

  const handleSubmitRoot = async (e: React.FormEvent) => {
    e.preventDefault();
    const trimmed = newContent.trim();
    if (!trimmed) return;
    setSubmitting(true);
    try {
      const created = await commentApi.create(postId, trimmed);
      setNewContent('');
      applyRealtimeEvent({
        type: 'CREATED',
        comment: {
          ...created,
          authorName: created.authorName ?? currentDisplayName,
          authorAvatar: created.authorAvatar ?? currentAvatarUrl,
        },
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleSubmitReply = async (parentId: string) => {
    const trimmed = replyContent.trim();
    if (!trimmed) return;
    const created = await commentApi.create(postId, trimmed, parentId);
    setReplyContent('');
    setReplyingTo(null);
    applyRealtimeEvent({
      type: 'CREATED',
      comment: {
        ...created,
        authorName: created.authorName ?? currentDisplayName,
        authorAvatar: created.authorAvatar ?? currentAvatarUrl,
      },
    });
  };

  const handleSaveEdit = async (id: string) => {
    const trimmed = editContent.trim();
    if (!trimmed) return;
    const updated = await commentApi.update(id, trimmed);
    setEditingId(null);
    setEditContent('');
    applyRealtimeEvent({ type: 'UPDATED', comment: updated });
  };

  const handleDelete = async (id: string) => {
    await commentApi.remove(id);
    setComments((prev) =>
      prev
        .filter((root) => root.id !== id)
        .map((root) => ({ ...root, replies: root.replies.filter((r) => r.id !== id) }))
    );
  };

  const handleOpenReport = (id: string) => {
    setReportTargetId(id);
    setReportReason('Spam or advertising');
    setReportCustomReason('');
  };

  const handleSubmitReport = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!reportTargetId) return;
    const finalReason = reportReason === 'Other' ? reportCustomReason.trim() : reportReason;
    if (!finalReason) return;
    setReportSubmitting(true);
    try {
      await commentApi.report(reportTargetId, finalReason);
      setReportedIds((prev) => new Set(prev).add(reportTargetId));
      setReportTargetId(null);
      setReportCustomReason('');
    } finally {
      setReportSubmitting(false);
    }
  };

  const renderComment = (comment: CommentItem, isReply = false) => (
    <div key={comment.id} className={`${isReply ? 'ml-10 mt-3 border-l-2 border-[#E5EFF5] pl-4' : 'py-5'}`}>
      <div className="flex items-start justify-between gap-3">
        <div className="min-w-0 flex-1">
          <div className="flex items-center gap-2 text-xs text-[#7C8B9A]">
            {(() => {
              const avatarSrc =
                comment.authorAvatar || (currentUserId === comment.authorId ? currentAvatarUrl : null);
              const displayName =
                comment.authorName || (currentUserId === comment.authorId ? currentDisplayName : null);
              return avatarSrc ? (
                <img
                  src={avatarSrc}
                  alt={displayName || 'Author'}
                  className="h-5 w-5 rounded-full object-cover"
                />
              ) : (
                <span className="flex h-5 w-5 items-center justify-center rounded-full bg-[#E5EFF5] text-[10px] font-bold text-[#394047]">
                  {(displayName || 'R').charAt(0).toUpperCase()}
                </span>
              );
            })()}
            <span className="font-semibold text-[#15171A]">
              {comment.authorName ||
                (currentUserId === comment.authorId && currentDisplayName
                  ? currentDisplayName
                  : `Reader ${comment.authorId.slice(0, 6)}`)}
            </span>
            <span>·</span>
            <span>{new Date(comment.createdAt).toLocaleString()}</span>
          </div>

          {editingId === comment.id ? (
            <div className="mt-2 flex flex-col gap-2">
              <textarea
                value={editContent}
                onChange={(e) => setEditContent(e.target.value)}
                rows={2}
                className="w-full rounded-lg border border-[#DCE5EB] p-2.5 text-sm text-[#15171A] focus:border-[#15171A] focus:outline-none"
              />
              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={() => void handleSaveEdit(comment.id)}
                  className="rounded-full bg-[#15171A] px-3.5 py-1 text-xs font-semibold text-white"
                >
                  Save
                </button>
                <button
                  type="button"
                  onClick={() => setEditingId(null)}
                  className="rounded-full border border-[#DCE5EB] px-3.5 py-1 text-xs font-medium text-[#626D79]"
                >
                  Cancel
                </button>
              </div>
            </div>
          ) : (
            <p className="mt-1.5 whitespace-pre-wrap text-sm leading-relaxed text-[#394047]">{comment.content}</p>
          )}

          {isAuthenticated && editingId !== comment.id && (
            <div className="mt-2 flex items-center gap-3 text-xs text-[#7C8B9A]">
              {!isReply && (
                <button
                  type="button"
                  onClick={() => {
                    setReplyingTo(replyingTo === comment.id ? null : comment.id);
                    setReplyContent('');
                  }}
                  className="inline-flex items-center gap-1 hover:text-[#15171A]"
                >
                  <Reply className="h-3.5 w-3.5" />
                  Reply
                </button>
              )}
              {currentUserId === comment.authorId && (
                <>
                  <button
                    type="button"
                    onClick={() => {
                      setEditingId(comment.id);
                      setEditContent(comment.content);
                    }}
                    className="inline-flex items-center gap-1 hover:text-[#15171A]"
                  >
                    <Pencil className="h-3 w-3" />
                    Edit
                  </button>
                  <button
                    type="button"
                    onClick={() => void handleDelete(comment.id)}
                    className="inline-flex items-center gap-1 hover:text-red-600"
                  >
                    <Trash2 className="h-3 w-3" />
                    Delete
                  </button>
                </>
              )}
              {currentUserId && currentUserId !== comment.authorId && (
                <button
                  type="button"
                  disabled={reportedIds.has(comment.id)}
                  onClick={() => handleOpenReport(comment.id)}
                  className="inline-flex items-center gap-1 hover:text-amber-600 disabled:opacity-50"
                >
                  <Flag className="h-3 w-3" />
                  {reportedIds.has(comment.id) ? 'Reported' : 'Report'}
                </button>
              )}
            </div>
          )}

          {!isReply && replyingTo === comment.id && (
            <div className="mt-3 flex gap-2">
              <input
                type="text"
                value={replyContent}
                onChange={(e) => setReplyContent(e.target.value)}
                placeholder="Write a reply..."
                className="flex-1 rounded-full border border-[#DCE5EB] px-4 py-1.5 text-sm focus:border-[#15171A] focus:outline-none"
              />
              <button
                type="button"
                onClick={() => void handleSubmitReply(comment.id)}
                className="rounded-full bg-[#15171A] px-4 py-1.5 text-xs font-semibold text-white"
              >
                Reply
              </button>
            </div>
          )}
        </div>
      </div>

      {!isReply && comment.replies?.map((reply) => renderComment(reply, true))}
    </div>
  );

  return (
    <section className="mt-14 border-t border-[#E5EFF5] pt-10">
      <div className="mb-6 flex items-center gap-2">
        <MessageSquare className="h-5 w-5 text-[#15171A]" />
        <h2 className="text-xl font-bold tracking-tight">
          Comments ({comments.reduce((sum, c) => sum + 1 + (c.replies?.length ?? 0), 0)})
        </h2>
      </div>

      {isAuthenticated ? (
        <form onSubmit={handleSubmitRoot} className="mb-8">
          <textarea
            value={newContent}
            onChange={(e) => setNewContent(e.target.value)}
            rows={3}
            placeholder="Share your thoughts..."
            className="w-full rounded-xl border border-[#DCE5EB] p-3.5 text-sm text-[#15171A] placeholder:text-[#9AA6B2] focus:border-[#15171A] focus:outline-none"
          />
          <div className="mt-2.5 flex justify-end">
            <button
              type="submit"
              disabled={submitting || !newContent.trim()}
              className="inline-flex items-center gap-1.5 rounded-full bg-[#15171A] px-5 py-2 text-xs font-semibold text-white transition hover:bg-[#2B3035] disabled:opacity-50"
            >
              <Send className="h-3.5 w-3.5" />
              Post comment
            </button>
          </div>
        </form>
      ) : (
        <div className="mb-8 rounded-xl border border-[#E5EFF5] bg-[#FAFBFD] p-4 text-sm text-[#626D79]">
          <Link to="/auth/login" className="font-semibold text-[#15171A] underline">
            Sign in
          </Link>{' '}
          to join the conversation.
        </div>
      )}

      {loading ? (
        <div className="py-8 text-center text-sm text-[#7C8B9A]">Loading comments...</div>
      ) : comments.length === 0 ? (
        <div className="py-8 text-center text-sm text-[#7C8B9A]">No comments yet. Be the first to share your thoughts!</div>
      ) : (
        <div className="divide-y divide-[#E5EFF5]">{comments.map((c) => renderComment(c))}</div>
      )}

      {reportTargetId && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4 backdrop-blur-[1px]">
          <form
            onSubmit={handleSubmitReport}
            className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl"
            role="dialog"
            aria-modal="true"
            aria-labelledby="report-modal-title"
          >
            <h3 id="report-modal-title" className="text-lg font-bold text-[#15171A]">
              Report comment
            </h3>
            <p className="mt-1 text-sm text-[#626D79]">
              Help us keep the conversation respectful. Why are you reporting this comment?
            </p>

            <div className="mt-4 space-y-2">
              {REPORT_REASONS.map((reason) => (
                <label
                  key={reason}
                  className={`flex cursor-pointer items-center gap-2.5 rounded-lg border px-3.5 py-2.5 text-sm transition ${
                    reportReason === reason
                      ? 'border-[#15171A] bg-[#F7F9FB] font-medium text-[#15171A]'
                      : 'border-[#E5EFF5] text-[#394047] hover:border-[#C5D2DB]'
                  }`}
                >
                  <input
                    type="radio"
                    name="reportReason"
                    value={reason}
                    checked={reportReason === reason}
                    onChange={() => setReportReason(reason)}
                    className="accent-[#15171A]"
                  />
                  <span>{reason}</span>
                </label>
              ))}
            </div>

            {reportReason === 'Other' && (
              <textarea
                value={reportCustomReason}
                onChange={(e) => setReportCustomReason(e.target.value)}
                rows={3}
                placeholder="Describe the issue..."
                required
                className="mt-3 w-full rounded-lg border border-[#DCE5EB] p-2.5 text-sm text-[#15171A] focus:border-[#15171A] focus:outline-none"
              />
            )}

            <div className="mt-5 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setReportTargetId(null)}
                className="rounded-full border border-[#DCE5EB] px-4 py-1.5 text-xs font-medium text-[#626D79] hover:text-[#15171A]"
              >
                Cancel
              </button>
              <button
                type="submit"
                disabled={reportSubmitting || (reportReason === 'Other' && !reportCustomReason.trim())}
                className="rounded-full bg-amber-600 px-4 py-1.5 text-xs font-semibold text-white transition hover:bg-amber-700 disabled:opacity-50"
              >
                {reportSubmitting ? 'Submitting...' : 'Submit report'}
              </button>
            </div>
          </form>
        </div>
      )}
    </section>
  );
}
