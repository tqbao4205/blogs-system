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
 * UC-24: Xóa mềm bình luận do chính người dùng hiện tại viết.
 * Sử dụng soft delete (status = DELETED) để không làm gãy nhánh reply cấp 2.
 */
@Service
@RequiredArgsConstructor
public class DeleteCommentUseCase {

    /** Repository lưu trữ bình luận. */
    private final CommentRepository commentRepository;
    /** Port phát sự kiện realtime qua STOMP WebSocket. */
    private final CommentEventPublisher commentEventPublisher;

    /**
     * Thực thi xóa mềm bình luận chính chủ:
     * 1. Tìm bình luận theo commentId.
     * 2. Kiểm tra quyền chính chủ (authorId == userId).
     * 3. Nếu đã ở trạng thái DELETED thì bỏ qua (idempotent).
     * 4. Cập nhật status = DELETED và bắn sự kiện DELETED qua WebSocket.
     */
    @Transactional
    public void execute(UUID commentId, UUID userId) {
        Comment existing = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found"));
        if (!existing.getAuthorId().equals(userId)) {
            throw new IllegalArgumentException("You can only delete your own comment");
        }
        if (existing.getStatus() == CommentStatus.DELETED) {
            return;
        }

        Comment saved = commentRepository.save(existing.withStatus(CommentStatus.DELETED, Instant.now()));
        commentEventPublisher.publish(CommentEventType.DELETED, CommentResult.from(saved, List.of()));
    }
}
