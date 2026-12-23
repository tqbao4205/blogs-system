package com.blogs.blog.pages.interfaces;

import com.blogs.blog.pages.domain.PageNotFoundException;
import com.blogs.blog.pages.domain.StaticPage;
import com.blogs.blog.pages.infrastructure.SpringDataStaticPageRepository;
import com.blogs.blog.pages.infrastructure.StaticPageJpaEntity;
import com.blogs.common.web.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST Controller công khai cho độc giả đọc Trang tĩnh (UC-05).
 */
@RestController
@RequestMapping("/api/v1/pages")
@RequiredArgsConstructor
public class PublicPageController {

    private final SpringDataStaticPageRepository repository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<StaticPage>>> listPublished() {
        List<StaticPage> pages = repository.findAllByStatusOrderByTitleAsc(StaticPage.Status.PUBLISHED)
                .stream()
                .map(StaticPageJpaEntity::toDomain)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(pages));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<StaticPage>> getBySlug(@PathVariable String slug) {
        StaticPage page = repository.findBySlugAndStatus(slug, StaticPage.Status.PUBLISHED)
                .map(StaticPageJpaEntity::toDomain)
                .orElseThrow(() -> new PageNotFoundException(slug));
        return ResponseEntity.ok(ApiResponse.ok(page));
    }
}
