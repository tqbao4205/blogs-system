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
 * UC-60: Admin xóa mềm một bình luận bất kỳ và broadcast DELETED realtime qua WebSocket.
 */
@Service
@RequiredArgsConstructor
public class AdminDeleteCommentUseCase {

    private final CommentRepository commentRepository;
    private final CommentEventPublisher commentEventPublisher;

    @Transactional
    public void execute(UUID commentId) {
        Comment existing = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found"));
        if (existing.getStatus() == CommentStatus.DELETED) {
            return;
        }
        Comment saved = commentRepository.save(existing.withStatus(CommentStatus.DELETED, Instant.now()));
        commentEventPublisher.publish(CommentEventType.DELETED, CommentResult.from(saved, List.of()));
    }
}
