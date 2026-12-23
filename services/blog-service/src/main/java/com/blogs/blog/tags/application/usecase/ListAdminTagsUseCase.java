package com.blogs.blog.tags.application.usecase;

import com.blogs.blog.tags.application.query.TagResult;
import com.blogs.blog.tags.domain.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * UC-48: Lấy danh sách Tags cho Admin (lọc theo tên/slug, sắp xếp, phân trang).
 */
@Service
@RequiredArgsConstructor
public class ListAdminTagsUseCase {

    private final TagRepository tagRepository;

    @Transactional(readOnly = true)
    public List<TagResult> execute(String query, String sort, int page, int limit) {
        int safePage = Math.max(page, 1);
        int safeLimit = Math.min(Math.max(limit, 1), 100);
        String safeQuery = query == null ? "" : query.trim();
        String safeSort = "posts_count_desc".equalsIgnoreCase(sort) ? "posts_count_desc" : "name_asc";

        return tagRepository.findAllForAdmin(safeQuery, safeSort, safePage, safeLimit)
                .stream()
                .map(item -> new TagResult(
                        item.tag().getId(),
                        item.tag().getName(),
                        item.tag().getSlug(),
                        item.tag().getDescription(),
                        item.postCount(),
                        item.tag().getCreatedAt(),
                        item.tag().getUpdatedAt()
                ))
                .toList();
    }
}
