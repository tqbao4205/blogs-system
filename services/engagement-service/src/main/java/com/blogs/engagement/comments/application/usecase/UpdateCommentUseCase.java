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
 * UC-23: Chỉnh sửa nội dung bình luận do chính người dùng hiện tại viết.
 */
@Service
@RequiredArgsConstructor
public class UpdateCommentUseCase {

    /** Repository lưu trữ bình luận. */
    private final CommentRepository commentRepository;
    /** Port phát sự kiện realtime qua STOMP WebSocket. */
    private final CommentEventPublisher commentEventPublisher;

    /**
     * Thực thi cập nhật nội dung bình luận:
     * 1. Tìm bình luận theo commentId.
     * 2. Kiểm tra quyền chính chủ (authorId == userId) và trạng thái đang VISIBLE.
     * 3. Lưu nội dung mới vào DB.
     * 4. Phát sự kiện UPDATED tới /topic/posts/{postId}/comments để mọi độc giả cập nhật realtime.
     */
    @Transactional
    public CommentResult execute(UUID commentId, UUID userId, String newContent) {
        Comment existing = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found"));
        if (!existing.getAuthorId().equals(userId)) {
            throw new IllegalArgumentException("You can only edit your own comment");
        }
        if (existing.getStatus() != CommentStatus.VISIBLE) {
            throw new IllegalArgumentException("Cannot edit a hidden or deleted comment");
        }

        Comment saved = commentRepository.save(existing.withContent(newContent, Instant.now()));
        CommentResult result = CommentResult.from(saved, List.of());
        commentEventPublisher.publish(CommentEventType.UPDATED, result);
        return result;
    }
}
