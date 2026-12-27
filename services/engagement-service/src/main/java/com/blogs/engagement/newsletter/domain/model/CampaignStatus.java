package com.blogs.engagement.newsletter.domain.model;

/**
 * Trạng thái của một chiến dịch gửi email bản tin (Newsletter Campaign).
 */
public enum CampaignStatus {
    /** Bản nháp chưa gửi. */
    DRAFT,
    /** Đang chia lô và đẩy sự kiện gửi email. */
    SENDING,
    /** Đã hoàn tất đẩy email cho toàn bộ subscriber ACTIVE. */
    SENT,
    /** Gặp lỗi trong quá trình gửi (có thể retry qua UC-68). */
    FAILED
}
