package com.blogs.engagement.comments.infrastructure.persistence.entity;

import com.blogs.engagement.comments.domain.model.CommentStatus;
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
 * JPA Entity ánh xạ với bảng comments trong engagement_db.
 */
@Entity
@Table(name = "comments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CommentJpaEntity {

    /** Khóa chính định danh bình luận. */
    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    /** ID bài viết chứa bình luận. */
    @Column(name = "post_id", nullable = false)
    private UUID postId;

    /** ID người dùng viết bình luận. */
    @Column(name = "author_id", nullable = false)
    private UUID authorId;

    /** ID bình luận cha (null nếu là comment gốc cấp 1). */
    @Column(name = "parent_id")
    private UUID parentId;

    /** Nội dung bình luận. */
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    /** Trạng thái hiển thị: VISIBLE | HIDDEN | DELETED. */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private CommentStatus status;

    /** Thời điểm tạo bình luận. */
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    /** Thời điểm cập nhật gần nhất. */
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
