-- =====================================================================
-- Blog Service Initial Schema (V1)
-- Covers: Tags, Posts (+ FTS), Post Tags, Revisions, Pages, Media, Outbox
-- =====================================================================

-- 1. Tags (UC-48 -> UC-51)
CREATE TABLE tags (
    id              UUID PRIMARY KEY,
    name            VARCHAR(100) NOT NULL,
    slug            VARCHAR(120) NOT NULL UNIQUE,
    description     VARCHAR(500),
    created_at      TIMESTAMPTZ NOT NULL,
    updated_at      TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_tags_slug ON tags (slug);

-- 2. Posts (UC-30 -> UC-41, UC-01 -> UC-06)
CREATE TABLE posts (
    id                  UUID PRIMARY KEY,
    author_id           UUID NOT NULL,
    title               VARCHAR(255) NOT NULL,
    slug                VARCHAR(280) NOT NULL UNIQUE,
    excerpt             VARCHAR(500),
    content_markdown    TEXT NOT NULL,
    content_html        TEXT NOT NULL,
    cover_image_url     VARCHAR(500),
    status              VARCHAR(30) NOT NULL, -- DRAFT, SCHEDULED, PUBLISHED, TRASHED
    featured            BOOLEAN NOT NULL DEFAULT FALSE,
    reading_time_min    INT NOT NULL DEFAULT 1,
    published_at        TIMESTAMPTZ,
    scheduled_at        TIMESTAMPTZ,
    trashed_at          TIMESTAMPTZ,
    meta_title          VARCHAR(255),
    meta_description    VARCHAR(500),
    og_image_url        VARCHAR(500),
    search_vector       tsvector,
    created_at          TIMESTAMPTZ NOT NULL,
    updated_at          TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_posts_slug ON posts (slug);
CREATE INDEX idx_posts_status_published_at ON posts (status, published_at DESC);
CREATE INDEX idx_posts_author_id ON posts (author_id);
CREATE INDEX idx_posts_scheduled_at ON posts (status, scheduled_at) WHERE status = 'SCHEDULED';
CREATE INDEX idx_posts_search_vector ON posts USING GIN (search_vector);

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

-- 3. Post <-> Tag Join Table
CREATE TABLE post_tags (
    post_id UUID NOT NULL REFERENCES posts (id) ON DELETE CASCADE,
    tag_id  UUID NOT NULL REFERENCES tags (id) ON DELETE CASCADE,
    PRIMARY KEY (post_id, tag_id)
);

CREATE INDEX idx_post_tags_tag_id ON post_tags (tag_id);

-- 4. Post Revisions (UC-40, UC-41)
CREATE TABLE post_revisions (
    id                  UUID PRIMARY KEY,
    post_id             UUID NOT NULL REFERENCES posts (id) ON DELETE CASCADE,
    editor_id           UUID NOT NULL,
    revision_number     INT NOT NULL,
    title               VARCHAR(255) NOT NULL,
    excerpt             VARCHAR(500),
    content_markdown    TEXT NOT NULL,
    created_at          TIMESTAMPTZ NOT NULL,
    UNIQUE (post_id, revision_number)
);

CREATE INDEX idx_post_revisions_post_id ON post_revisions (post_id, revision_number DESC);

-- 5. Static Pages (UC-42 -> UC-47b)
CREATE TABLE pages (
    id                  UUID PRIMARY KEY,
    author_id           UUID NOT NULL,
    title               VARCHAR(255) NOT NULL,
    slug                VARCHAR(280) NOT NULL UNIQUE,
    content_markdown    TEXT NOT NULL,
    content_html        TEXT NOT NULL,
    cover_image_url     VARCHAR(500),
    status              VARCHAR(30) NOT NULL, -- DRAFT, PUBLISHED, TRASHED
    published_at        TIMESTAMPTZ,
    trashed_at          TIMESTAMPTZ,
    meta_title          VARCHAR(255),
    meta_description    VARCHAR(500),
    created_at          TIMESTAMPTZ NOT NULL,
    updated_at          TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_pages_slug ON pages (slug);
CREATE INDEX idx_pages_status ON pages (status);

-- 6. Media Assets (UC-52 -> UC-54)
CREATE TABLE media_assets (
    id              UUID PRIMARY KEY,
    uploader_id     UUID NOT NULL,
    file_name       VARCHAR(255) NOT NULL,
    object_key      VARCHAR(500) NOT NULL UNIQUE,
    url             VARCHAR(700) NOT NULL,
    content_type    VARCHAR(100) NOT NULL,
    size_bytes      BIGINT NOT NULL,
    alt_text        VARCHAR(255),
    created_at      TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_media_assets_uploader_id ON media_assets (uploader_id);
CREATE INDEX idx_media_assets_created_at ON media_assets (created_at DESC);

-- 7. Transactional Outbox Events (matches common-outbox)
CREATE TABLE outbox_events (
    id              UUID PRIMARY KEY,
    aggregate_type  VARCHAR(100) NOT NULL,
    aggregate_id    UUID NOT NULL,
    event_type      VARCHAR(100) NOT NULL,
    payload         JSONB NOT NULL,
    status          VARCHAR(20) NOT NULL,
    retry_count     INT NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ NOT NULL,
    published_at    TIMESTAMPTZ
);

CREATE INDEX idx_outbox_events_status_created ON outbox_events (status, created_at);
