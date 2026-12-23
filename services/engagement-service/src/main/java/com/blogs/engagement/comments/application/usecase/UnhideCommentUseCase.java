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
 * UC-59: Admin hiện lại bình luận đã ẩn và broadcast UNHIDDEN realtime qua WebSocket.
 */
@Service
@RequiredArgsConstructor
public class UnhideCommentUseCase {

    private final CommentRepository commentRepository;
    private final CommentEventPublisher commentEventPublisher;

    @Transactional
    public CommentResult execute(UUID commentId) {
        Comment existing = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found"));
        if (existing.getStatus() == CommentStatus.VISIBLE) {
            return CommentResult.from(existing, List.of());
        }
        Comment saved = commentRepository.save(existing.withStatus(CommentStatus.VISIBLE, Instant.now()));
        CommentResult result = CommentResult.from(saved, List.of());
        commentEventPublisher.publish(CommentEventType.UNHIDDEN, result);
        return result;
    }
}
