package com.blogs.blog.media.domain.model;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/**
 * Aggregate root đại diện cho một file ảnh/media đã upload lên MinIO (UC-52 -> UC-54).
 * Không gắn cứng post_id để 1 ảnh có thể tái sử dụng ở nhiều bài viết/trang tĩnh.
 */
public class MediaAsset {

    public static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024; // 5MB
    public static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg", "image/png", "image/webp", "image/gif", "image/avif"
    );

    private final UUID id;            // Khóa chính định danh file media
    private final UUID uploaderId;    // ID người tải file lên
    private final UUID postId;        // ID bài viết sở hữu (nullable khi upload trên bài nháp chưa Save)
    private final String fileName;    // Tên file gốc khi người dùng upload
    private final String objectKey;   // Key duy nhất trong bucket MinIO (VD: media/2026/12/uuid.png)
    private final String url;         // URL công khai để frontend hiển thị ảnh
    private final String contentType; // MIME type thực tế (VD: image/png, image/webp)
    private final long sizeBytes;     // Dung lượng file tính theo byte
    private final String altText;     // Văn bản thay thế (SEO & accessibility)
    private final Instant createdAt;  // Thời điểm upload

    public MediaAsset(
            UUID id,
            UUID uploaderId,
            UUID postId,
            String fileName,
            String objectKey,
            String url,
            String contentType,
            long sizeBytes,
            String altText,
            Instant createdAt
    ) {
        this.id = id;
        this.uploaderId = uploaderId;
        this.postId = postId;
        this.fileName = fileName;
        this.objectKey = objectKey;
        this.url = url;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
        this.altText = altText;
        this.createdAt = createdAt;
    }

    public static MediaAsset create(
            UUID uploaderId,
            String fileName,
            String objectKey,
            String url,
            String contentType,
            long sizeBytes,
            String altText,
            Instant now
    ) {
        return create(uploaderId, null, fileName, objectKey, url, contentType, sizeBytes, altText, now);
    }

    public static MediaAsset create(
            UUID uploaderId,
            UUID postId,
            String fileName,
            String objectKey,
            String url,
            String contentType,
            long sizeBytes,
            String altText,
            Instant now
    ) {
        if (sizeBytes <= 0 || sizeBytes > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("File size must be between 1 byte and 5MB");
        }
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Unsupported image format. Allowed: JPEG, PNG, WebP, GIF, AVIF");
        }
        String safeFileName = (fileName == null || fileName.isBlank()) ? "image" : fileName.trim();
        String safeAlt = (altText == null || altText.isBlank()) ? null : altText.trim();
        return new MediaAsset(UUID.randomUUID(), uploaderId, postId, safeFileName, objectKey, url, contentType, sizeBytes, safeAlt, now);
    }

    public UUID getId() { return id; }
    public UUID getUploaderId() { return uploaderId; }
    public UUID getPostId() { return postId; }
    public String getFileName() { return fileName; }
    public String getObjectKey() { return objectKey; }
    public String getUrl() { return url; }
    public String getContentType() { return contentType; }
    public long getSizeBytes() { return sizeBytes; }
    public String getAltText() { return altText; }
    public Instant getCreatedAt() { return createdAt; }
}
