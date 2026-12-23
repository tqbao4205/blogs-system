-- V2: Gắn post_id (nullable) vào media_assets để dọn ảnh trên MinIO khi xóa vĩnh viễn bài viết (UC-37b).
ALTER TABLE media_assets
    ADD COLUMN post_id UUID NULL REFERENCES posts (id) ON DELETE SET NULL;

CREATE INDEX idx_media_assets_post_id ON media_assets (post_id);
