-- Bảng tổng hợp lượt xem bài viết theo ngày phục vụ Redis Write-Behind & Analytics Dashboard (UC-69, UC-70)
CREATE TABLE IF NOT EXISTS post_views_daily (
    post_id     UUID        NOT NULL,
    viewed_date DATE        NOT NULL,
    view_count  BIGINT      NOT NULL DEFAULT 0,
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (post_id, viewed_date)
);

CREATE INDEX IF NOT EXISTS idx_post_views_daily_date
    ON post_views_daily (viewed_date DESC);
