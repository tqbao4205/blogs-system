package com.blogs.engagement.newsletter.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Domain model đại diện cho một người đăng ký nhận bản tin Newsletter (Double Opt-in).
 */
public final class NewsletterSubscriber {

    /** Khóa chính định danh subscriber. */
    private final UUID id;
    /** Địa chỉ email đã chuẩn hóa (lowercase, trim). */
    private final String email;
    /** ID tài khoản user nếu độc giả đã đăng nhập khi đăng ký (có thể null). */
    private final UUID userId;
    /** Trạng thái hiện tại: PENDING | ACTIVE | UNSUBSCRIBED. */
    private final SubscriberStatus status;
    /** Token dùng 1 lần để xác nhận đăng ký (Double Opt-in). */
    private final String confirmToken;
    /** Token dùng cho link hủy đăng ký 1-click ở cuối mỗi email. */
    private final String unsubToken;
    /** Thời điểm đăng ký ban đầu. */
    private final Instant createdAt;
    /** Thời điểm xác nhận email (null nếu chưa xác nhận). */
    private final Instant confirmedAt;

    private NewsletterSubscriber(
            UUID id,
            String email,
            UUID userId,
            SubscriberStatus status,
            String confirmToken,
            String unsubToken,
            Instant createdAt,
            Instant confirmedAt
    ) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.email = Objects.requireNonNull(email, "email must not be null");
        this.userId = userId;
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.confirmToken = Objects.requireNonNull(confirmToken, "confirmToken must not be null");
        this.unsubToken = Objects.requireNonNull(unsubToken, "unsubToken must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.confirmedAt = confirmedAt;
    }

    /**
     * Tạo mới một subscriber ở trạng thái PENDING kèm cặp token xác nhận & hủy đăng ký.
     */
    public static NewsletterSubscriber create(String rawEmail, UUID userId, Instant now) {
        String normalized = normalizeEmail(rawEmail);
        return new NewsletterSubscriber(
                UUID.randomUUID(),
                normalized,
                userId,
                SubscriberStatus.PENDING,
                UUID.randomUUID().toString().replace("-", ""),
                UUID.randomUUID().toString().replace("-", ""),
                now,
                null
        );
    }

    /**
     * Tái tạo domain object NewsletterSubscriber từ dữ liệu đọc lên từ database.
     */
    public static NewsletterSubscriber reconstitute(
            UUID id,
            String email,
            UUID userId,
            SubscriberStatus status,
            String confirmToken,
            String unsubToken,
            Instant createdAt,
            Instant confirmedAt
    ) {
        return new NewsletterSubscriber(id, email, userId, status, confirmToken, unsubToken, createdAt, confirmedAt);
    }

    /**
     * Tạo token xác nhận mới khi người dùng ở trạng thái PENDING hoặc UNSUBSCRIBED đăng ký lại.
     */
    public NewsletterSubscriber refreshForConfirmation(UUID maybeUserId) {
        return new NewsletterSubscriber(
                id,
                email,
                maybeUserId != null ? maybeUserId : userId,
                SubscriberStatus.PENDING,
                UUID.randomUUID().toString().replace("-", ""),
                unsubToken,
                createdAt,
                null
        );
    }

    /**
     * Xác nhận đăng ký (Double Opt-in): chuyển trạng thái sang ACTIVE và lưu thời điểm xác nhận.
     * Nếu đã ACTIVE thì giữ nguyên thời điểm xác nhận cũ (idempotent).
     */
    public NewsletterSubscriber confirm(Instant now) {
        if (this.status == SubscriberStatus.ACTIVE) {
            return this;
        }
        return new NewsletterSubscriber(
                id,
                email,
                userId,
                SubscriberStatus.ACTIVE,
                confirmToken,
                unsubToken,
                createdAt,
                now
        );
    }

    /**
     * Hủy đăng ký 1-click: chuyển trạng thái sang UNSUBSCRIBED (idempotent).
     */
    public NewsletterSubscriber unsubscribe() {
        if (this.status == SubscriberStatus.UNSUBSCRIBED) {
            return this;
        }
        return new NewsletterSubscriber(
                id,
                email,
                userId,
                SubscriberStatus.UNSUBSCRIBED,
                confirmToken,
                unsubToken,
                createdAt,
                confirmedAt
        );
    }

    private static String normalizeEmail(String rawEmail) {
        String trimmed = rawEmail == null ? "" : rawEmail.trim().toLowerCase();
        if (trimmed.isEmpty() || !trimmed.contains("@")) {
            throw new IllegalArgumentException("Invalid email address");
        }
        return trimmed;
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public UUID getUserId() {
        return userId;
    }

    public SubscriberStatus getStatus() {
        return status;
    }

    public String getConfirmToken() {
        return confirmToken;
    }

    public String getUnsubToken() {
        return unsubToken;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getConfirmedAt() {
        return confirmedAt;
    }
}
