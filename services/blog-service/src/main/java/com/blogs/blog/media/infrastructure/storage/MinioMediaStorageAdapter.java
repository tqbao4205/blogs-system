package com.blogs.blog.media.infrastructure.storage;

import com.blogs.blog.media.application.port.MediaStoragePort;
import com.blogs.common.storage.ObjectStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;

/**
 * Adapter hiện thực MediaStoragePort bằng thư viện dùng chung common-storage (MinIO).
 */
@Component
@RequiredArgsConstructor
public class MinioMediaStorageAdapter implements MediaStoragePort {

    private final ObjectStorageService objectStorageService;

    @Override
    public String upload(String objectKey, byte[] data, String contentType) {
        return objectStorageService.upload(
                objectKey,
                new ByteArrayInputStream(data),
                contentType,
                data.length
        );
    }

    @Override
    public void delete(String objectKey) {
        objectStorageService.delete(objectKey);
    }
}
