package com.blogs.blog.media.application.port;

/**
 * Output Port (interface) lưu trữ và xóa file thực tế trên Object Storage (MinIO).
 */
public interface MediaStoragePort {

    String upload(String objectKey, byte[] data, String contentType);

    void delete(String objectKey);
}
