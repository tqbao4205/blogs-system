package com.blogs.engagement.newsletter.infrastructure.persistence.entity;

import com.blogs.engagement.newsletter.domain.model.SubscriberStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * JPA Entity ánh xạ với bảng newsletter_subscribers trong engagement_db.
 */
@Entity
@Table(name = "newsletter_subscribers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NewsletterSubscriberJpaEntity {

    /** Khóa chính định danh subscriber. */
    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    /** Địa chỉ email duy nhất. */
    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    /** ID tài khoản user nếu có (có thể null). */
    @Column(name = "user_id")
    private UUID userId;

    /** Trạng thái đăng ký: PENDING | ACTIVE | UNSUBSCRIBED. */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SubscriberStatus status;

    /** Token xác nhận đăng ký (Double Opt-in). */
    @Column(name = "confirm_token", nullable = false, unique = true, length = 128)
    private String confirmToken;

    /** Token hủy đăng ký 1-click. */
    @Column(name = "unsub_token", nullable = false, unique = true, length = 128)
    private String unsubToken;

    /** Thời điểm tạo bản ghi đăng ký. */
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    /** Thời điểm xác nhận email (null nếu chưa xác nhận). */
    @Column(name = "confirmed_at")
    private Instant confirmedAt;
}
