package com.blogs.engagement.comments.application.usecase;

import com.blogs.engagement.comments.application.port.CommentEventPublisher;
import com.blogs.engagement.comments.application.port.CommentEventType;
import com.blogs.engagement.comments.application.query.CommentResult;
import com.blogs.engagement.comments.domain.model.Comment;
import com.blogs.engagement.comments.domain.model.CommentStatus;
import com.blogs.engagement.comments.domain.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * UC-22: Tạo bình luận mới (cấp 1) hoặc reply cấp 2, sau đó broadcast realtime qua WebSocket.
 */
@Service
@RequiredArgsConstructor
public class CreateCommentUseCase {

    /** Repository lưu trữ bình luận. */
    private final CommentRepository commentRepository;
    /** Port phát sự kiện realtime qua STOMP WebSocket. */
    private final CommentEventPublisher commentEventPublisher;

    /**
     * Thực thi tạo bình luận mới:
     * 1. Nếu có parentId (reply cấp 2), kiểm tra comment cha tồn tại, cùng postId, đang VISIBLE và là comment gốc.
     * 2. Lưu bình luận vào database.
     * 3. Phát sự kiện CREATED tới /topic/posts/{postId}/comments để mọi độc giả nhận realtime.
     */
    @Transactional
    public CommentResult execute(UUID postId, UUID authorId, UUID parentId, String content) {
        if (parentId != null) {
            Comment parent = commentRepository.findById(parentId)
                    .orElseThrow(() -> new IllegalArgumentException("Parent comment not found"));
            if (!parent.getPostId().equals(postId)) {
                throw new IllegalArgumentException("Parent comment does not belong to this post");
            }
            if (!parent.isRoot()) {
                throw new IllegalArgumentException("Only 2-level comments are supported");
            }
            if (parent.getStatus() != CommentStatus.VISIBLE) {
                throw new IllegalArgumentException("Cannot reply to a hidden or deleted comment");
            }
        }

        Comment saved = commentRepository.save(Comment.create(postId, authorId, parentId, content, Instant.now()));
        CommentResult result = CommentResult.from(saved, List.of());
        commentEventPublisher.publish(CommentEventType.CREATED, result);
        return result;
    }
}
