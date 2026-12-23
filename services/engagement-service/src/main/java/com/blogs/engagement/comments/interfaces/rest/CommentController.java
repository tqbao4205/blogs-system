package com.blogs.engagement.comments.interfaces.rest;

import com.blogs.common.web.ApiResponse;
import com.blogs.engagement.comments.application.usecase.ListPostCommentsUseCase;
import com.blogs.engagement.comments.interfaces.rest.dto.CommentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller cung cấp các API bình luận dành cho độc giả.
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CommentController {

    private final ListPostCommentsUseCase listPostCommentsUseCase;

    /**
     * UC-21: Lấy danh sách bình luận 2 cấp đang hiển thị công khai của một bài viết.
     */
    @GetMapping("/posts/{postId}/comments")
    public ResponseEntity<ApiResponse<List<CommentResponse>>> listPostComments(@PathVariable UUID postId) {
        List<CommentResponse> items = listPostCommentsUseCase.execute(postId).stream()
                .map(CommentResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok("Comments retrieved", items));
    }
}
