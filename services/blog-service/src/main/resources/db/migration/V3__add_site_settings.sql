-- =====================================================================
-- Site Settings Singleton (UC-55, UC-56): Thương hiệu, màu nhấn, navigation
-- =====================================================================
CREATE TABLE IF NOT EXISTS site_settings (
    id                   INT          PRIMARY KEY CHECK (id = 1),
    site_title           VARCHAR(100) NOT NULL DEFAULT 'Blogs System',
    site_description     VARCHAR(300) NOT NULL DEFAULT 'Stories, ideas, and engineering insights.',
    logo_url             VARCHAR(500),
    cover_image_url      VARCHAR(500),
    accent_color         VARCHAR(7)   NOT NULL DEFAULT '#15171A',
    timezone             VARCHAR(64)  NOT NULL DEFAULT 'Asia/Ho_Chi_Minh',
    footer_text          VARCHAR(200) NOT NULL DEFAULT '© Blogs System. Powered by Ghost-inspired architecture.',
    comments_enabled     BOOLEAN      NOT NULL DEFAULT TRUE,
    primary_navigation   JSONB        NOT NULL DEFAULT '[]'::jsonb,
    secondary_navigation JSONB        NOT NULL DEFAULT '[]'::jsonb,
    updated_at           TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

INSERT INTO site_settings (id, primary_navigation, secondary_navigation)
VALUES (
    1,
    '[{"label":"Home","url":"/","openInNewTab":false},{"label":"About","url":"/pages/about","openInNewTab":false}]'::jsonb,
    '[{"label":"About","url":"/pages/about","openInNewTab":false},{"label":"Contact","url":"/pages/contact","openInNewTab":false},{"label":"Privacy Policy","url":"/pages/privacy","openInNewTab":false}]'::jsonb
)
ON CONFLICT (id) DO NOTHING;
