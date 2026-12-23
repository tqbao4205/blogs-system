package com.blogs.blog.media.domain.repository;

import com.blogs.blog.media.domain.model.MediaAsset;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port (interface) truy xuất metadata file media ở tầng Domain.
 */
public interface MediaAssetRepository {

    MediaAsset save(MediaAsset asset);

    Optional<MediaAsset> findById(UUID id);

    void deleteById(UUID id);

    List<MediaAsset> findAll(String query, int page, int limit);

    default void attachToPost(UUID mediaId, UUID postId) {
    }
}
