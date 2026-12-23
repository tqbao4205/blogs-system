-- Dedicated database for Keycloak IAM (users, credentials, sessions, roles)
SELECT 'CREATE DATABASE keycloak_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'keycloak_db')\gexec

-- Dedicated database for blog-service (posts, revisions, pages, tags, media, outbox)
SELECT 'CREATE DATABASE blog_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'blog_db')\gexec

-- Dedicated database for engagement-service (bookmarks, comments, newsletter, analytics, outbox)
SELECT 'CREATE DATABASE engagement_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'engagement_db')\gexec
