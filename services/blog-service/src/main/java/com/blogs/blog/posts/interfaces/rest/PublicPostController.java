package com.blogs.blog.posts.interfaces.rest;

import com.blogs.blog.posts.application.query.PostDetailResult;
import com.blogs.blog.posts.application.query.PostSummaryResult;
import com.blogs.blog.posts.domain.exception.PostNotFoundException;
import com.blogs.blog.posts.domain.model.PostStatus;
import com.blogs.blog.posts.domain.repository.PostRepository;
import com.blogs.blog.tags.domain.repository.TagRepository;
import com.blogs.common.web.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller công khai cho độc giả đọc blog (UC-01, UC-02, UC-03, UC-06).
 * Chỉ trả về bài viết có trạng thái PUBLISHED.
 */
@RestController
@RequestMapping("/api/v1/posts")
@RequiredArgsConstructor
public class PublicPostController {

    private final PostRepository postRepository;
    private final TagRepository tagRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<PostSummaryResult>>> listPublishedPosts(
            @RequestParam(name = "tag", required = false) String tagSlug,
            @RequestParam(required = false) Boolean featured,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int limit
    ) {
        int safePage = Math.max(page, 1);
        int safeLimit = Math.min(Math.max(limit, 1), 50);
        UUID tagId = null;
        if (tagSlug != null && !tagSlug.isBlank()) {
            tagId = tagRepository.findBySlug(tagSlug.trim())
                    .map(t -> t.getId())
                    .orElse(UUID.fromString("00000000-0000-0000-0000-000000000000"));
        }
        List<PostSummaryResult> posts = postRepository.findPublicPosts(tagId, featured, safePage, safeLimit)
                .stream()
                .map(PostSummaryResult::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(posts));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<PostSummaryResult>>> search(
            @RequestParam(name = "q", defaultValue = "") String query,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int limit
    ) {
        if (query.trim().length() < 2) {
            return ResponseEntity.ok(ApiResponse.ok(List.of()));
        }
        int safePage = Math.max(page, 1);
        int safeLimit = Math.min(Math.max(limit, 1), 50);
        List<PostSummaryResult> results = postRepository.searchPublicPosts(query.trim(), safePage, safeLimit)
                .stream()
                .map(PostSummaryResult::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(results));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<PostDetailResult>> getPublishedPostBySlug(@PathVariable String slug) {
        return postRepository.findBySlug(slug)
                .filter(post -> post.getStatus() == PostStatus.PUBLISHED)
                .map(PostDetailResult::from)
                .map(data -> ResponseEntity.ok(ApiResponse.ok(data)))
                .orElseThrow(() -> new PostNotFoundException(slug));
    }
}
