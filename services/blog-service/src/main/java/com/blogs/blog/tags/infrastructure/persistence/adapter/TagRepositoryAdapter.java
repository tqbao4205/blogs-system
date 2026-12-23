package com.blogs.blog.tags.infrastructure.persistence.adapter;

import com.blogs.blog.tags.domain.model.Tag;
import com.blogs.blog.tags.domain.repository.TagRepository;
import com.blogs.blog.tags.infrastructure.persistence.entity.TagJpaEntity;
import com.blogs.blog.tags.infrastructure.persistence.mapper.TagPersistenceMapper;
import com.blogs.blog.tags.infrastructure.persistence.repository.SpringDataTagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adapter hiện thực interface TagRepository (Domain) bằng Spring Data JPA.
 */
@Component
@RequiredArgsConstructor
public class TagRepositoryAdapter implements TagRepository {

    private final SpringDataTagRepository springDataTagRepository;
    private final TagPersistenceMapper mapper;

    @Override
    public Tag save(Tag tag) {
        TagJpaEntity saved = springDataTagRepository.save(mapper.toEntity(tag));
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Tag> findById(UUID id) {
        return springDataTagRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Tag> findBySlug(String slug) {
        return springDataTagRepository.findBySlug(slug).map(mapper::toDomain);
    }

    @Override
    public boolean existsBySlug(String slug) {
        return springDataTagRepository.existsBySlug(slug);
    }

    @Override
    public boolean existsBySlugAndIdNot(String slug, UUID excludeId) {
        return springDataTagRepository.existsBySlugAndIdNot(slug, excludeId);
    }

    @Override
    public boolean existsByNameIgnoreCase(String name) {
        return springDataTagRepository.existsByNameIgnoreCase(name);
    }

    @Override
    public boolean existsByNameIgnoreCaseAndIdNot(String name, UUID excludeId) {
        return springDataTagRepository.existsByNameIgnoreCaseAndIdNot(name, excludeId);
    }

    @Override
    public void deleteById(UUID id) {
        springDataTagRepository.deleteById(id);
    }

    @Override
    public List<TagWithPostCount> findAllForAdmin(String query, String sort, int page, int limit) {
        String safeQuery = query == null ? "" : query;
        int offset = (page - 1) * limit;
        return springDataTagRepository.findAllForAdminRaw(safeQuery, sort, limit, offset)
                .stream()
                .map(this::mapRow)
                .toList();
    }

    @Override
    public long countForAdmin(String query) {
        return springDataTagRepository.countForAdmin(query == null ? "" : query);
    }

    @Override
    public List<TagWithPostCount> findPublicTagsWithPostCount() {
        return springDataTagRepository.findPublicTagsRaw()
                .stream()
                .map(this::mapRow)
                .toList();
    }

    private TagWithPostCount mapRow(Object[] row) {
        Tag tag = new Tag(
                (UUID) row[0],
                (String) row[1],
                (String) row[2],
                (String) row[3],
                toInstant(row[4]),
                toInstant(row[5])
        );
        long postCount = row[6] == null ? 0L : ((Number) row[6]).longValue();
        return new TagWithPostCount(tag, postCount);
    }

    private Instant toInstant(Object value) {
        if (value instanceof Instant instant) {
            return instant;
        }
        if (value instanceof Timestamp ts) {
            return ts.toInstant();
        }
        return Instant.now();
    }
}
