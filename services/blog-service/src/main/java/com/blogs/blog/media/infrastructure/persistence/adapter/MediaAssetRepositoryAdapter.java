package com.blogs.blog.media.infrastructure.persistence.adapter;

import com.blogs.blog.media.domain.model.MediaAsset;
import com.blogs.blog.media.domain.repository.MediaAssetRepository;
import com.blogs.blog.media.infrastructure.persistence.entity.MediaAssetJpaEntity;
import com.blogs.blog.media.infrastructure.persistence.repository.SpringDataMediaAssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MediaAssetRepositoryAdapter implements MediaAssetRepository {

    private final SpringDataMediaAssetRepository repository;

    @Override
    public MediaAsset save(MediaAsset asset) {
        MediaAssetJpaEntity entity = new MediaAssetJpaEntity(
                asset.getId(),
                asset.getUploaderId(),
                null,
                asset.getFileName(),
                asset.getObjectKey(),
                asset.getUrl(),
                asset.getContentType(),
                asset.getSizeBytes(),
                asset.getAltText(),
                asset.getCreatedAt()
        );
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<MediaAsset> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public List<MediaAsset> findAll(String query, int page, int limit) {
        return repository.findAllFiltered(query == null ? "" : query, PageRequest.of(page - 1, limit))
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void attachToPost(UUID mediaId, UUID postId) {
        repository.findById(mediaId).ifPresent(entity -> {
            entity.setPostId(postId);
            repository.save(entity);
        });
    }

    private MediaAsset toDomain(MediaAssetJpaEntity e) {
        return new MediaAsset(
                e.getId(),
                e.getUploaderId(),
                e.getFileName(),
                e.getObjectKey(),
                e.getUrl(),
                e.getContentType(),
                e.getSizeBytes(),
                e.getAltText(),
                e.getCreatedAt()
        );
    }
}
