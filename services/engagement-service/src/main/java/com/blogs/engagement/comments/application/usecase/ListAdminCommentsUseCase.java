package com.blogs.engagement.comments.application.usecase;

import com.blogs.engagement.comments.application.query.CommentResult;
import com.blogs.engagement.comments.domain.model.CommentStatus;
import com.blogs.engagement.comments.domain.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * UC-57: Admin xem danh sách tất cả bình luận trong hệ thống (có thể lọc theo trạng thái).
 */
@Service
@RequiredArgsConstructor
public class ListAdminCommentsUseCase {

    /** Repository truy vấn bình luận. */
    private final CommentRepository commentRepository;

    /**
     * Lấy danh sách bình luận mới nhất trước.
     * Nếu status == null thì trả về mọi trạng thái (VISIBLE / HIDDEN / DELETED).
     */
    @Transactional(readOnly = true)
    public List<CommentResult> execute(CommentStatus status) {
        return commentRepository.findAllForAdmin(status).stream()
                .map(c -> CommentResult.from(c, List.of()))
                .toList();
    }
}
