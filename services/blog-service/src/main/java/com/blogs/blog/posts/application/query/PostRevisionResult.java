package com.blogs.blog.posts.application.query;

import com.blogs.blog.posts.domain.model.PostRevision;

import java.time.Instant;
import java.util.UUID;

/**
 * Output DTO cho lịch sử phiên bản bài viết (UC-39, UC-40).
 */
public record PostRevisionResult(
        UUID id,
        UUID postId,
        UUID editorId,
        int revisionNumber,
        String title,
        String excerpt,
        String contentMarkdown,
        Instant createdAt
) {

    public static PostRevisionResult from(PostRevision revision) {
        return new PostRevisionResult(
                revision.id(),
                revision.postId(),
                revision.editorId(),
                revision.revisionNumber(),
                revision.title(),
                revision.excerpt(),
                revision.contentMarkdown(),
                revision.createdAt()
        );
    }
}
