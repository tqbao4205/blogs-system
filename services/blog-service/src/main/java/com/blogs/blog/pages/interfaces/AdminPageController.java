package com.blogs.blog.pages.interfaces;

import com.blogs.blog.pages.domain.PageNotFoundException;
import com.blogs.blog.pages.domain.StaticPage;
import com.blogs.blog.pages.infrastructure.SpringDataStaticPageRepository;
import com.blogs.blog.pages.infrastructure.StaticPageJpaEntity;
import com.blogs.common.web.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * REST Controller quản lý Trang tĩnh (Static Pages) cho Admin (UC-42 -> UC-47b).
 * Yêu cầu permission 'page:write'.
 */
@RestController
@RequestMapping("/api/v1/admin/pages")
@PreAuthorize("hasAuthority('page:write')")
@RequiredArgsConstructor
public class AdminPageController {

    private final SpringDataStaticPageRepository repository;

    public record PageRequest(
            @NotBlank String title,
            String slug,
            String contentMarkdown,
            String contentHtml,
            String coverImageUrl,
            String metaTitle,
            String metaDescription
    ) {}

    @GetMapping
    public ResponseEntity<ApiResponse<List<StaticPage>>> list() {
        List<StaticPage> pages = repository.findAllByOrderByUpdatedAtDesc().stream()
                .map(StaticPageJpaEntity::toDomain)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(pages));
    }

    @PostMapping
    @Transactional
    public ResponseEntity<ApiResponse<StaticPage>> create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody PageRequest req
    ) {
        StaticPage page = StaticPage.createDraft(
                UUID.fromString(jwt.getSubject()), req.title(), req.slug(),
                req.contentMarkdown(), req.contentHtml(), req.coverImageUrl(),
                req.metaTitle(), req.metaDescription(), Instant.now()
        );
        StaticPage saved = repository.save(StaticPageJpaEntity.fromDomain(page)).toDomain();
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created("Page created", saved));
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<ApiResponse<StaticPage>> update(@PathVariable UUID id, @Valid @RequestBody PageRequest req) {
        StaticPage page = findOrThrow(id);
        page.update(req.title(), req.slug(), req.contentMarkdown(), req.contentHtml(),
                req.coverImageUrl(), req.metaTitle(), req.metaDescription(), Instant.now());
        return ResponseEntity.ok(ApiResponse.ok(repository.save(StaticPageJpaEntity.fromDomain(page)).toDomain()));
    }

    @PostMapping("/{id}/publish")
    @Transactional
    public ResponseEntity<ApiResponse<StaticPage>> publish(@PathVariable UUID id) {
        StaticPage page = findOrThrow(id);
        page.publish(Instant.now());
        return ResponseEntity.ok(ApiResponse.ok(repository.save(StaticPageJpaEntity.fromDomain(page)).toDomain()));
    }

    @PostMapping("/{id}/unpublish")
    @Transactional
    public ResponseEntity<ApiResponse<StaticPage>> unpublish(@PathVariable UUID id) {
        StaticPage page = findOrThrow(id);
        page.unpublish(Instant.now());
        return ResponseEntity.ok(ApiResponse.ok(repository.save(StaticPageJpaEntity.fromDomain(page)).toDomain()));
    }

    @PostMapping("/{id}/trash")
    @Transactional
    public ResponseEntity<ApiResponse<StaticPage>> trash(@PathVariable UUID id) {
        StaticPage page = findOrThrow(id);
        page.trash(Instant.now());
        return ResponseEntity.ok(ApiResponse.ok(repository.save(StaticPageJpaEntity.fromDomain(page)).toDomain()));
    }

    @PostMapping("/{id}/restore")
    @Transactional
    public ResponseEntity<ApiResponse<StaticPage>> restore(@PathVariable UUID id) {
        StaticPage page = findOrThrow(id);
        page.restore(Instant.now());
        return ResponseEntity.ok(ApiResponse.ok(repository.save(StaticPageJpaEntity.fromDomain(page)).toDomain()));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> hardDelete(@PathVariable UUID id) {
        StaticPage page = findOrThrow(id);
        if (page.getStatus() != StaticPage.Status.TRASHED) {
            throw new IllegalStateException("Only trashed pages can be permanently deleted");
        }
        repository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.okMessage("Page permanently deleted"));
    }

    private StaticPage findOrThrow(UUID id) {
        return repository.findById(id)
                .map(StaticPageJpaEntity::toDomain)
                .orElseThrow(() -> new PageNotFoundException(id.toString()));
    }
}
