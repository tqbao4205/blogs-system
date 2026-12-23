package com.blogs.engagement.comments.application.usecase;

import com.blogs.engagement.comments.application.query.CommentResult;
import com.blogs.engagement.comments.domain.model.Comment;
import com.blogs.engagement.comments.domain.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * UC-21: Lấy danh sách bình luận 2 cấp đang hiển thị công khai của một bài viết.
 */
@Service
@RequiredArgsConstructor
public class ListPostCommentsUseCase {

    private final CommentRepository commentRepository;

    /**
     * Truy vấn 1 lần toàn bộ comment VISIBLE của bài viết theo thời gian tăng dần,
     * sau đó gom nhóm trong memory thành cấu trúc 2 cấp: comment gốc + danh sách replies.
     */
    @Transactional(readOnly = true)
    public List<CommentResult> execute(UUID postId) {
        List<Comment> allVisible = commentRepository.findVisibleByPostId(postId);

        // Giữ danh sách comment gốc theo đúng thứ tự thời gian (LinkedHashMap).
        Map<UUID, Comment> rootComments = new LinkedHashMap<>();
        // Gom các reply cấp 2 theo parentId.
        Map<UUID, List<CommentResult>> repliesByParent = new LinkedHashMap<>();

        for (Comment comment : allVisible) {
            if (comment.isRoot()) {
                rootComments.put(comment.getId(), comment);
            } else {
                repliesByParent
                        .computeIfAbsent(comment.getParentId(), k -> new ArrayList<>())
                        .add(CommentResult.from(comment, List.of()));
            }
        }

        // Gắn replies vào từng comment gốc.
        List<CommentResult> tree = new ArrayList<>(rootComments.size());
        for (Comment root : rootComments.values()) {
            List<CommentResult> replies = repliesByParent.getOrDefault(root.getId(), List.of());
            tree.add(CommentResult.from(root, replies));
        }
        return tree;
    }
}
