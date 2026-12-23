package com.blogs.blog.media.application.usecase;

import com.blogs.blog.media.application.port.MediaStoragePort;
import com.blogs.blog.media.application.query.MediaAssetResult;
import com.blogs.blog.media.domain.model.MediaAsset;
import com.blogs.blog.media.domain.repository.MediaAssetRepository;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * UC-52: Upload hình ảnh lên MinIO theo đường dẫn media/YYYY/MM/<uuid>.<ext>
 * và lưu metadata vào bảng media_assets.
 */
@Service
@RequiredArgsConstructor
public class UploadMediaUseCase {

    private final MediaStoragePort mediaStoragePort;
    private final MediaAssetRepository mediaAssetRepository;

    @Transactional
    public MediaAssetResult execute(
            UUID uploaderId,
            String originalFileName,
            String contentType,
            byte[] data,
            String altText
    ) {
        return execute(uploaderId, null, originalFileName, contentType, data, altText);
    }

    @Transactional
    public MediaAssetResult execute(
            UUID uploaderId,
            UUID postId,
            String originalFileName,
            String contentType,
            byte[] data,
            String altText
    ) {
        long sizeBytes = data == null ? 0 : data.length;
        String safeContentType = getSafeContentType(contentType, sizeBytes);

        Instant now = Instant.now();
        ZonedDateTime utc = now.atZone(ZoneOffset.UTC);
        String ext = extensionFor(safeContentType);
        String objectKey = String.format("media/%04d/%02d/%s.%s", utc.getYear(), utc.getMonthValue(), UUID.randomUUID(), ext);

        String url = mediaStoragePort.upload(objectKey, data, safeContentType);
        MediaAsset asset = MediaAsset.create(uploaderId, postId, originalFileName, objectKey, url, safeContentType, sizeBytes, altText, now);
        MediaAsset saved = mediaAssetRepository.save(asset);
        return MediaAssetResult.from(saved);
    }

    @NotNull
    private static String getSafeContentType(String contentType, long sizeBytes) {
        String safeContentType = contentType == null ? "" : contentType.toLowerCase();

        // Validate trước khi upload để tránh tạo file rác trên MinIO.
        if (sizeBytes <= 0 || sizeBytes > MediaAsset.MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("File size must be between 1 byte and 5MB");
        }
        if (!MediaAsset.ALLOWED_CONTENT_TYPES.contains(safeContentType)) {
            throw new IllegalArgumentException("Unsupported image format. Allowed: JPEG, PNG, WebP, GIF, AVIF");
        }
        return safeContentType;
    }

    private String extensionFor(String contentType) {
        return switch (contentType) {
            case "image/jpeg" -> "jpg";
            case "image/png" -> "png";
            case "image/webp" -> "webp";
            case "image/gif" -> "gif";
            case "image/avif" -> "avif";
            default -> "bin";
        };
    }
}
