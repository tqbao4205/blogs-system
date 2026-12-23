package com.blogs.blog.media.application.query;

import com.blogs.blog.media.domain.model.MediaAsset;

import java.time.Instant;
import java.util.UUID;

/**
 * Output DTO trả về thông tin file media sau khi upload hoặc liệt kê thư viện.
 */
public record MediaAssetResult(
        UUID id,
        UUID uploaderId,
        String fileName,
        String url,
        String contentType,
        long sizeBytes,
        String altText,
        Instant createdAt
) {

    public static MediaAssetResult from(MediaAsset asset) {
        return new MediaAssetResult(
                asset.getId(),
                asset.getUploaderId(),
                asset.getFileName(),
                asset.getUrl(),
                asset.getContentType(),
                asset.getSizeBytes(),
                asset.getAltText(),
                asset.getCreatedAt()
        );
    }
}
