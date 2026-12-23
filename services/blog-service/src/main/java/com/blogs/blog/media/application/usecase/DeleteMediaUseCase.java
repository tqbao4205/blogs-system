package com.blogs.blog.media.application.usecase;

import com.blogs.blog.media.application.port.MediaStoragePort;
import com.blogs.blog.media.domain.exception.MediaNotFoundException;
import com.blogs.blog.media.domain.model.MediaAsset;
import com.blogs.blog.media.domain.repository.MediaAssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * UC-54: Xóa file media khỏi MinIO và xóa bản ghi metadata trong DB.
 */
@Service
@RequiredArgsConstructor
public class DeleteMediaUseCase {

    private final MediaAssetRepository mediaAssetRepository;
    private final MediaStoragePort mediaStoragePort;

    @Transactional
    public void execute(UUID id) {
        MediaAsset asset = mediaAssetRepository.findById(id)
                .orElseThrow(() -> new MediaNotFoundException(id.toString()));

        mediaStoragePort.delete(asset.getObjectKey());
        mediaAssetRepository.deleteById(id);
    }
}
