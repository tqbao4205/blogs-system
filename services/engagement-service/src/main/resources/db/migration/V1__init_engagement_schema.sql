-- Bảng lưu danh sách bài viết đã bookmark của độc giả (UC-18 -> UC-20)
CREATE TABLE IF NOT EXISTS bookmarks (
    user_id    UUID        NOT NULL,
    post_id    UUID        NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (user_id, post_id)
);

CREATE INDEX IF NOT EXISTS idx_bookmarks_user_created ON bookmarks (user_id, created_at DESC);

-- Bảng lưu bình luận 2 cấp (comment gốc + reply cấp 2) (UC-21 -> UC-24, UC-57 -> UC-60)
CREATE TABLE IF NOT EXISTS comments (
    id         UUID        PRIMARY KEY,
    post_id    UUID        NOT NULL,
    author_id  UUID        NOT NULL,
    parent_id  UUID        NULL REFERENCES comments (id) ON DELETE CASCADE,
    content    TEXT        NOT NULL,
    status     VARCHAR(20) NOT NULL DEFAULT 'VISIBLE', -- VISIBLE | HIDDEN | DELETED
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_comments_post_status_created ON comments (post_id, status, created_at ASC);
CREATE INDEX IF NOT EXISTS idx_comments_parent_id ON comments (parent_id);

-- Bảng lưu báo cáo vi phạm bình luận (UC-25, UC-61, UC-62)
CREATE TABLE IF NOT EXISTS comment_reports (
    id          UUID         PRIMARY KEY,
    comment_id  UUID         NOT NULL REFERENCES comments (id) ON DELETE CASCADE,
    reporter_id UUID         NOT NULL,
    reason      VARCHAR(500) NOT NULL,
    status      VARCHAR(20)  NOT NULL DEFAULT 'OPEN', -- OPEN | RESOLVED | DISMISSED
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_comment_reports_status_created ON comment_reports (status, created_at DESC);

-- Bảng lưu danh sách người đăng ký nhận newsletter (double opt-in) (UC-26 -> UC-29, UC-66)
CREATE TABLE IF NOT EXISTS newsletter_subscribers (
    id            UUID         PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    user_id       UUID         NULL,
    status        VARCHAR(20)  NOT NULL DEFAULT 'PENDING', -- PENDING | ACTIVE | UNSUBSCRIBED
    confirm_token VARCHAR(128) NOT NULL UNIQUE,
    unsub_token   VARCHAR(128) NOT NULL UNIQUE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    confirmed_at  TIMESTAMPTZ  NULL
);

CREATE INDEX IF NOT EXISTS idx_newsletter_subscribers_status ON newsletter_subscribers (status);

-- Bảng lưu lịch sử các chiến dịch gửi email bản tin (UC-67, UC-68, UC-72)
CREATE TABLE IF NOT EXISTS newsletter_campaigns (
    id           UUID         PRIMARY KEY,
    post_id      UUID         NULL,
    subject      VARCHAR(255) NOT NULL,
    status       VARCHAR(20)  NOT NULL DEFAULT 'DRAFT', -- DRAFT | SENDING | SENT | FAILED
    sent_count   INTEGER      NOT NULL DEFAULT 0,
    failed_count INTEGER      NOT NULL DEFAULT 0,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    sent_at      TIMESTAMPTZ  NULL
);

CREATE INDEX IF NOT EXISTS idx_newsletter_campaigns_created ON newsletter_campaigns (created_at DESC);

-- Bảng thống kê lượt xem bài viết theo ngày (chống spam F5 bằng viewer_hash) (UC-69, UC-70)
CREATE TABLE IF NOT EXISTS post_views (
    id          UUID        PRIMARY KEY,
    post_id     UUID        NOT NULL,
    viewer_hash VARCHAR(64) NOT NULL,
    viewed_date DATE        NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (post_id, viewer_hash, viewed_date)
);

CREATE INDEX IF NOT EXISTS idx_post_views_post_date ON post_views (post_id, viewed_date DESC);
CREATE INDEX IF NOT EXISTS idx_post_views_date ON post_views (viewed_date DESC);

-- Transactional Outbox Pattern cho event newsletter gửi qua Kafka
CREATE TABLE IF NOT EXISTS outbox_events (
    id            UUID         PRIMARY KEY,
    aggregate_type VARCHAR(100) NOT NULL,
    aggregate_id   VARCHAR(100) NOT NULL,
    event_type     VARCHAR(100) NOT NULL,
    payload        TEXT         NOT NULL,
    status         VARCHAR(20)  NOT NULL DEFAULT 'PENDING', -- PENDING | SENT | FAILED
    retry_count    INTEGER      NOT NULL DEFAULT 0,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    processed_at   TIMESTAMPTZ  NULL
);

CREATE INDEX IF NOT EXISTS idx_outbox_events_status_created ON outbox_events (status, created_at ASC);
