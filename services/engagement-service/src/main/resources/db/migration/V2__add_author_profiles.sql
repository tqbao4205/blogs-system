-- Bảng read-model lưu bản sao thông tin hiển thị của tác giả/người bình luận trong engagement_db.
-- Được đồng bộ bất đồng bộ từ identity-service qua Kafka topic identity.user-events.
CREATE TABLE IF NOT EXISTS author_profiles (
    user_id      UUID         PRIMARY KEY,              -- ID người dùng (khớp với users.id bên identity-service)
    display_name VARCHAR(150) NOT NULL,                 -- Tên hiển thị mới nhất của người dùng
    avatar_url   TEXT         NULL,                     -- URL ảnh đại diện (MinIO hoặc external URL)
    updated_at   TIMESTAMPTZ  NOT NULL                  -- Mốc thời gian cập nhật gần nhất (chống event cũ ghi đè event mới)
);
