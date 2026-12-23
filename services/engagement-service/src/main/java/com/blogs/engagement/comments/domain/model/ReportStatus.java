package com.blogs.engagement.comments.domain.model;

/**
 * Trạng thái xử lý của một báo cáo vi phạm bình luận.
 */
public enum ReportStatus {
    /** Báo cáo mới gửi, chờ Admin xem xét. */
    OPEN,
    /** Admin đã xác nhận vi phạm và xử lý (ẩn/xóa bình luận). */
    RESOLVED,
    /** Admin bỏ qua báo cáo (không vi phạm). */
    DISMISSED
}
