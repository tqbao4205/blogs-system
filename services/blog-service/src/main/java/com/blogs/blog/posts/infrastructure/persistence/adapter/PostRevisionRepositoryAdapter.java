package com.blogs.blog.posts.infrastructure.persistence.adapter;

import com.blogs.blog.posts.domain.model.PostRevision;
import com.blogs.blog.posts.domain.repository.PostRevisionRepository;
import com.blogs.blog.posts.infrastructure.persistence.entity.PostRevisionJpaEntity;
import com.blogs.blog.posts.infrastructure.persistence.mapper.PostPersistenceMapper;
import com.blogs.blog.posts.infrastructure.persistence.repository.SpringDataPostRevisionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adapter hiện thực PostRevisionRepository (Domain) bằng Spring Data JPA.
 */
@Component
@RequiredArgsConstructor
public class PostRevisionRepositoryAdapter implements PostRevisionRepository {

    private final SpringDataPostRevisionRepository springDataPostRevisionRepository;
    private final PostPersistenceMapper mapper;

    @Override
    public PostRevision save(PostRevision revision) {
        PostRevisionJpaEntity saved = springDataPostRevisionRepository.save(mapper.toRevisionEntity(revision));
        return mapper.toRevisionDomain(saved);
    }

    @Override
    public List<PostRevision> findByPostIdOrderByRevisionNumberDesc(UUID postId) {
        return springDataPostRevisionRepository.findByPostIdOrderByRevisionNumberDesc(postId)
                .stream()
                .map(mapper::toRevisionDomain)
                .toList();
    }

    @Override
    public Optional<PostRevision> findByIdAndPostId(UUID id, UUID postId) {
        return springDataPostRevisionRepository.findByIdAndPostId(id, postId)
                .map(mapper::toRevisionDomain);
    }

    @Override
    public int findMaxRevisionNumber(UUID postId) {
        return springDataPostRevisionRepository.findMaxRevisionNumber(postId);
    }

    @Override
    public void pruneOldRevisions(UUID postId, int keepLatest) {
        if (keepLatest > 0) {
            springDataPostRevisionRepository.pruneOldRevisions(postId, keepLatest);
        }
    }
}
