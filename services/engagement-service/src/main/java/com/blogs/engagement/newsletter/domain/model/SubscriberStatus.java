package com.blogs.engagement.newsletter.domain.model;

/**
 * Trạng thái đăng ký nhận bản tin (Double Opt-in) của một độc giả.
 */
public enum SubscriberStatus {
    /** Đã đăng ký nhưng chưa bấm link xác nhận trong email. */
    PENDING,
    /** Đã xác nhận email và đang nhận các bản tin bài viết mới. */
    ACTIVE,
    /** Đã hủy đăng ký nhận bản tin. */
    UNSUBSCRIBED
}
