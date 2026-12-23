package com.blogs.blog.posts.infrastructure.persistence.adapter;

import com.blogs.blog.posts.domain.model.Post;
import com.blogs.blog.posts.domain.model.PostStatus;
import com.blogs.blog.posts.domain.repository.PostRepository;
import com.blogs.blog.posts.infrastructure.persistence.entity.PostJpaEntity;
import com.blogs.blog.posts.infrastructure.persistence.mapper.PostPersistenceMapper;
import com.blogs.blog.posts.infrastructure.persistence.repository.SpringDataPostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adapter hiện thực PostRepository (Domain) bằng Spring Data JPA.
 */
@Component
@RequiredArgsConstructor
public class PostRepositoryAdapter implements PostRepository {

    private final SpringDataPostRepository springDataPostRepository;
    private final PostPersistenceMapper mapper;

    @Override
    public Post save(Post post) {
        PostJpaEntity saved = springDataPostRepository.save(mapper.toEntity(post));
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Post> findById(UUID id) {
        return springDataPostRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Post> findBySlug(String slug) {
        return springDataPostRepository.findBySlug(slug).map(mapper::toDomain);
    }

    @Override
    public boolean existsBySlug(String slug) {
        return springDataPostRepository.existsBySlug(slug);
    }

    @Override
    public boolean existsBySlugAndIdNot(String slug, UUID excludeId) {
        return springDataPostRepository.existsBySlugAndIdNot(slug, excludeId);
    }

    @Override
    public void deleteById(UUID id) {
        springDataPostRepository.deleteById(id);
    }

    @Override
    public List<Post> findAllForAdmin(PostStatus status, UUID tagId, String query, int page, int limit) {
        String safeQuery = query == null ? "" : query;
        return springDataPostRepository.findAllForAdmin(status, tagId, safeQuery, PageRequest.of(page - 1, limit))
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public long countForAdmin(PostStatus status, UUID tagId, String query) {
        return springDataPostRepository.countForAdmin(status, tagId, query == null ? "" : query);
    }

    @Override
    public List<Post> findDueScheduledPosts(Instant now) {
        return springDataPostRepository.findDueScheduledPosts(now)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Post> findPublicPosts(UUID tagId, Boolean featured, int page, int limit) {
        return springDataPostRepository.findPublicPosts(tagId, featured, PageRequest.of(page - 1, limit))
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public long countPublicPosts(UUID tagId, Boolean featured) {
        return springDataPostRepository.countPublicPosts(tagId, featured);
    }

    @Override
    public List<Post> searchPublicPosts(String query, int page, int limit) {
        String safeQuery = query == null ? "" : query.trim();
        return springDataPostRepository.searchPublicPosts(safeQuery, limit, (page - 1) * limit)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}
