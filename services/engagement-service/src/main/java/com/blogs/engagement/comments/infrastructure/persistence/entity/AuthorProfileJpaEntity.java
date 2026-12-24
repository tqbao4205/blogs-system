package com.blogs.engagement.comments.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * JPA Entity ánh xạ bảng read-model author_profiles trong engagement_db.
 * Lưu bản sao thông tin hiển thị (tên, avatar) đồng bộ từ identity-service qua Kafka.
 */
@Entity
@Table(name = "author_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthorProfileJpaEntity {

    /** ID người dùng (khóa chính, khớp với id bên identity-service). */
    @Id
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    /** Tên hiển thị mới nhất của người dùng. */
    @Column(name = "display_name", nullable = false, length = 150)
    private String displayName;

    /** URL ảnh đại diện của người dùng (có thể null). */
    @Column(name = "avatar_url", columnDefinition = "TEXT")
    private String avatarUrl;

    /** Thời điểm cập nhật gần nhất để chống event cũ ghi đè event mới khi replay/retry. */
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
