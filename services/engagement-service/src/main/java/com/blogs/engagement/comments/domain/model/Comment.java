package com.blogs.engagement.comments.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Domain model đại diện cho một bình luận của bài viết (hỗ trợ tối đa 2 cấp: comment gốc và reply cấp 2).
 */
public final class Comment {

    /** Khóa chính định danh bình luận. */
    private final UUID id;
    /** ID bài viết chứa bình luận này. */
    private final UUID postId;
    /** ID người dùng viết bình luận (lấy từ Keycloak JWT subject). */
    private final UUID authorId;
    /** ID bình luận cha nếu đây là reply cấp 2; bằng null nếu là bình luận gốc cấp 1. */
    private final UUID parentId;
    /** Nội dung văn bản thuần của bình luận. */
    private final String content;
    /** Trạng thái hiển thị hiện tại (VISIBLE / HIDDEN / DELETED). */
    private final CommentStatus status;
    /** Thời điểm tạo bình luận. */
    private final Instant createdAt;
    /** Thời điểm cập nhật bình luận gần nhất. */
    private final Instant updatedAt;

    private Comment(
            UUID id,
            UUID postId,
            UUID authorId,
            UUID parentId,
            String content,
            CommentStatus status,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.postId = Objects.requireNonNull(postId, "postId must not be null");
        this.authorId = Objects.requireNonNull(authorId, "authorId must not be null");
        this.parentId = parentId;
        this.content = Objects.requireNonNull(content, "content must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    /**
     * Tạo mới một bình luận ở trạng thái VISIBLE (cấp 1 nếu parentId == null, cấp 2 nếu có parentId).
     */
    public static Comment create(UUID postId, UUID authorId, UUID parentId, String content, Instant now) {
        String trimmed = content == null ? "" : content.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Comment content must not be blank");
        }
        return new Comment(UUID.randomUUID(), postId, authorId, parentId, trimmed, CommentStatus.VISIBLE, now, now);
    }

    /**
     * Tái tạo domain object Comment từ dữ liệu đọc lên từ database.
     */
    public static Comment reconstitute(
            UUID id,
            UUID postId,
            UUID authorId,
            UUID parentId,
            String content,
            CommentStatus status,
            Instant createdAt,
            Instant updatedAt
    ) {
        return new Comment(id, postId, authorId, parentId, content, status, createdAt, updatedAt);
    }

    /**
     * Trả về bản sao Comment với nội dung mới và thời điểm cập nhật mới (immutable domain model).
     */
    public Comment withContent(String newContent, Instant now) {
        String trimmed = newContent == null ? "" : newContent.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Comment content must not be blank");
        }
        return new Comment(id, postId, authorId, parentId, trimmed, status, createdAt, now);
    }

    /**
     * Trả về bản sao Comment với trạng thái mới (dùng cho soft delete, hide, unhide).
     */
    public Comment withStatus(CommentStatus newStatus, Instant now) {
        return new Comment(id, postId, authorId, parentId, content, Objects.requireNonNull(newStatus), createdAt, now);
    }

    /**
     * Kiểm tra bình luận này có phải là bình luận gốc (cấp 1) hay không.
     */
    public boolean isRoot() {
        return parentId == null;
    }

    public UUID getId() {
        return id;
    }

    public UUID getPostId() {
        return postId;
    }

    public UUID getAuthorId() {
        return authorId;
    }

    public UUID getParentId() {
        return parentId;
    }

    public String getContent() {
        return content;
    }

    public CommentStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
