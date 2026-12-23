-- =====================================================================
-- Blog Service Initial Schema (V1)
-- Bao gồm: Tags, Posts (+ FTS), Post Tags, Revisions, Pages, Media, Outbox
-- =====================================================================

-- 1. Tags (UC-48 -> UC-51): Phân loại bài viết theo chủ đề
CREATE TABLE tags (
    id              UUID PRIMARY KEY,               -- Khóa chính định danh duy nhất của tag
    name            VARCHAR(100) NOT NULL,          -- Tên hiển thị của tag (VD: "Spring Boot")
    slug            VARCHAR(120) NOT NULL UNIQUE,   -- Chuỗi thân thiện URL, duy nhất (VD: "spring-boot")
    description     VARCHAR(500),                   -- Mô tả ngắn về chủ đề của tag
    created_at      TIMESTAMPTZ NOT NULL,           -- Thời điểm tạo tag (có múi giờ UTC)
    updated_at      TIMESTAMPTZ NOT NULL            -- Thời điểm cập nhật tag gần nhất
);

CREATE INDEX idx_tags_slug ON tags (slug);          -- Tăng tốc tìm tag theo URL slug

-- 2. Posts (UC-30 -> UC-41, UC-01 -> UC-06): Bài viết blog chính
CREATE TABLE posts (
    id                  UUID PRIMARY KEY,           -- Khóa chính định danh duy nhất của bài viết
    author_id           UUID NOT NULL,              -- ID tác giả (tham chiếu logic tới user ở identity-service)
    title               VARCHAR(255) NOT NULL,      -- Tiêu đề bài viết
    slug                VARCHAR(280) NOT NULL UNIQUE,-- Đường dẫn URL duy nhất của bài viết
    excerpt             VARCHAR(500),               -- Tóm tắt ngắn hiển thị ở danh sách bài viết / preview
    content_markdown    TEXT NOT NULL,              -- Nội dung gốc dạng Markdown để chỉnh sửa
    content_html        TEXT NOT NULL,              -- Nội dung đã render ra HTML để hiển thị nhanh cho người đọc
    cover_image_url     VARCHAR(500),               -- URL ảnh bìa bài viết (lưu trên MinIO)
    status              VARCHAR(30) NOT NULL,       -- Trạng thái: DRAFT, SCHEDULED, PUBLISHED, TRASHED
    featured            BOOLEAN NOT NULL DEFAULT FALSE, -- Đánh dấu bài viết nổi bật trên trang chủ
    reading_time_min    INT NOT NULL DEFAULT 1,     -- Thời gian đọc ước tính (tính theo phút)
    published_at        TIMESTAMPTZ,                -- Thời điểm bài viết được xuất bản công khai
    scheduled_at        TIMESTAMPTZ,                -- Thời điểm hẹn giờ tự động xuất bản (khi status = SCHEDULED)
    trashed_at          TIMESTAMPTZ,                -- Thời điểm chuyển vào thùng rác (xóa mềm)
    meta_title          VARCHAR(255),               -- Tiêu đề tùy chỉnh cho SEO (thẻ <title>)
    meta_description    VARCHAR(500),               -- Mô tả tùy chỉnh cho SEO (thẻ <meta name="description">)
    og_image_url        VARCHAR(500),               -- Ảnh preview khi chia sẻ lên mạng xã hội (Open Graph)
    search_vector       tsvector,                   -- Vector tìm kiếm toàn văn (Full-Text Search) của PostgreSQL
    created_at          TIMESTAMPTZ NOT NULL,       -- Thời điểm tạo bản nháp đầu tiên
    updated_at          TIMESTAMPTZ NOT NULL        -- Thời điểm chỉnh sửa bài viết gần nhất
);

CREATE INDEX idx_posts_slug ON posts (slug);                                                -- Tăng tốc xem chi tiết bài theo slug
CREATE INDEX idx_posts_status_published_at ON posts (status, published_at DESC);            -- Tăng tốc lấy danh sách bài đã xuất bản mới nhất
CREATE INDEX idx_posts_author_id ON posts (author_id);                                      -- Tăng tốc lọc bài theo tác giả
CREATE INDEX idx_posts_scheduled_at ON posts (status, scheduled_at) WHERE status = 'SCHEDULED'; -- Partial index cho job quét bài hẹn giờ
CREATE INDEX idx_posts_search_vector ON posts USING GIN (search_vector);                    -- GIN index tăng tốc tìm kiếm Full-Text Search

-- Trigger function: tự động gộp title (trọng số A), excerpt (B), content_markdown (C) vào search_vector
CREATE OR REPLACE FUNCTION posts_search_vector_update() RETURNS trigger AS $$
BEGIN
    NEW.search_vector :=
        setweight(to_tsvector('english', coalesce(NEW.title, '')), 'A') ||
        setweight(to_tsvector('english', coalesce(NEW.excerpt, '')), 'B') ||
        setweight(to_tsvector('english', coalesce(NEW.content_markdown, '')), 'C');
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_posts_search_vector
    BEFORE INSERT OR UPDATE OF title, excerpt, content_markdown
    ON posts
    FOR EACH ROW
    EXECUTE FUNCTION posts_search_vector_update();

-- 3. Post <-> Tag Join Table: Quan hệ nhiều-nhiều giữa bài viết và tag
CREATE TABLE post_tags (
    post_id UUID NOT NULL REFERENCES posts (id) ON DELETE CASCADE, -- ID bài viết (xóa bài thì tự xóa liên kết)
    tag_id  UUID NOT NULL REFERENCES tags (id) ON DELETE CASCADE,  -- ID tag (xóa tag thì tự xóa liên kết)
    PRIMARY KEY (post_id, tag_id)                                  -- Khóa chính kép chống gắn trùng tag cho 1 bài
);

CREATE INDEX idx_post_tags_tag_id ON post_tags (tag_id);           -- Tăng tốc lấy tất cả bài viết thuộc 1 tag

-- 4. Post Revisions (UC-40, UC-41): Lưu lịch sử các phiên bản chỉnh sửa bài viết
CREATE TABLE post_revisions (
    id                  UUID PRIMARY KEY,           -- Khóa chính định danh phiên bản
    post_id             UUID NOT NULL REFERENCES posts (id) ON DELETE CASCADE, -- ID bài viết gốc
    editor_id           UUID NOT NULL,              -- ID người thực hiện chỉnh sửa phiên bản này
    revision_number     INT NOT NULL,               -- Số thứ tự phiên bản (1, 2, 3...) trong phạm vi 1 bài viết
    title               VARCHAR(255) NOT NULL,      -- Snapshot tiêu đề tại thời điểm lưu
    excerpt             VARCHAR(500),               -- Snapshot tóm tắt tại thời điểm lưu
    content_markdown    TEXT NOT NULL,              -- Snapshot nội dung Markdown tại thời điểm lưu
    created_at          TIMESTAMPTZ NOT NULL,       -- Thời điểm tạo phiên bản này
    UNIQUE (post_id, revision_number)               -- Đảm bảo số thứ tự phiên bản không bị trùng trong 1 bài
);

CREATE INDEX idx_post_revisions_post_id ON post_revisions (post_id, revision_number DESC); -- Lấy lịch sử mới nhất trước

-- 5. Static Pages (UC-42 -> UC-47b): Các trang tĩnh (About, Contact, Privacy Policy...)
CREATE TABLE pages (
    id                  UUID PRIMARY KEY,           -- Khóa chính định danh trang tĩnh
    author_id           UUID NOT NULL,              -- ID người tạo trang (tham chiếu logic tới identity-service)
    title               VARCHAR(255) NOT NULL,      -- Tiêu đề trang
    slug                VARCHAR(280) NOT NULL UNIQUE,-- Đường dẫn URL duy nhất (VD: "about", "privacy-policy")
    content_markdown    TEXT NOT NULL,              -- Nội dung gốc dạng Markdown
    content_html        TEXT NOT NULL,              -- Nội dung đã render ra HTML để hiển thị
    cover_image_url     VARCHAR(500),               -- URL ảnh bìa của trang
    status              VARCHAR(30) NOT NULL,       -- Trạng thái: DRAFT, PUBLISHED, TRASHED
    published_at        TIMESTAMPTZ,                -- Thời điểm xuất bản trang
    trashed_at          TIMESTAMPTZ,                -- Thời điểm chuyển vào thùng rác (xóa mềm)
    meta_title          VARCHAR(255),               -- Tiêu đề SEO
    meta_description    VARCHAR(500),               -- Mô tả SEO
    created_at          TIMESTAMPTZ NOT NULL,       -- Thời điểm tạo trang
    updated_at          TIMESTAMPTZ NOT NULL        -- Thời điểm cập nhật trang gần nhất
);

CREATE INDEX idx_pages_slug ON pages (slug);        -- Tăng tốc truy cập trang theo slug
CREATE INDEX idx_pages_status ON pages (status);    -- Tăng tốc lọc trang theo trạng thái

-- 6. Media Assets (UC-52 -> UC-54): Quản lý file ảnh/tài nguyên đã upload lên MinIO
CREATE TABLE media_assets (
    id              UUID PRIMARY KEY,               -- Khóa chính định danh file media
    uploader_id     UUID NOT NULL,                  -- ID người tải file lên
    file_name       VARCHAR(255) NOT NULL,          -- Tên file gốc khi người dùng upload
    object_key      VARCHAR(500) NOT NULL UNIQUE,   -- Đường dẫn key duy nhất trong bucket MinIO
    url             VARCHAR(700) NOT NULL,          -- URL công khai để frontend hiển thị file
    content_type    VARCHAR(100) NOT NULL,          -- Loại MIME của file (VD: image/png, image/webp)
    size_bytes      BIGINT NOT NULL,                -- Dung lượng file tính theo byte
    alt_text        VARCHAR(255),                   -- Văn bản thay thế (hỗ trợ SEO và accessibility)
    created_at      TIMESTAMPTZ NOT NULL            -- Thời điểm upload
);

CREATE INDEX idx_media_assets_uploader_id ON media_assets (uploader_id);       -- Lọc file theo người upload
CREATE INDEX idx_media_assets_created_at ON media_assets (created_at DESC);    -- Sắp xếp thư viện media mới nhất trước

-- 7. Transactional Outbox Events (khớp với thư viện common-outbox)
CREATE TABLE outbox_events (
    id              UUID PRIMARY KEY,               -- Khóa chính định danh event
    aggregate_type  VARCHAR(100) NOT NULL,          -- Loại đối tượng phát sinh event (VD: "POST", "TAG")
    aggregate_id    UUID NOT NULL,                  -- ID của đối tượng phát sinh event
    event_type      VARCHAR(100) NOT NULL,          -- Tên event (VD: "POST_PUBLISHED", "POST_DELETED")
    payload         JSONB NOT NULL,                 -- Dữ liệu JSON chi tiết của event sẽ gửi sang Kafka
    status          VARCHAR(20) NOT NULL,           -- Trạng thái gửi: PENDING, PUBLISHED, FAILED
    retry_count     INT NOT NULL DEFAULT 0,         -- Số lần OutboxRelayJob đã thử gửi lại khi lỗi
    created_at      TIMESTAMPTZ NOT NULL,           -- Thời điểm ghi event vào DB (cùng transaction với dữ liệu chính)
    published_at    TIMESTAMPTZ                     -- Thời điểm gửi thành công lên Kafka
);

CREATE INDEX idx_outbox_events_status_created ON outbox_events (status, created_at); -- Tối ưu job quét các event PENDING cũ nhất trước
