package com.blogs.identity.shared.domain.model;

public enum Permission {
    PROFILE_WRITE("profile:write"),
    BOOKMARK_WRITE("bookmark:write"),
    COMMENT_WRITE("comment:write"),
    COMMENT_REPORT("comment:report"),
    ANALYTICS_READ("analytics:read"),
    POST_WRITE("post:write"),
    PAGE_WRITE("page:write"),
    TAG_WRITE("tag:write"),
    MEDIA_WRITE("media:write"),
    COMMENT_MODERATE("comment:moderate"),
    USER_MANAGE("user:manage"),
    NEWSLETTER_MANAGE("newsletter:manage"),
    SETTINGS_WRITE("settings:write");

    private final String authority;

    Permission(String authority) {
        this.authority = authority;
    }

    public String getAuthority() {
        return authority;
    }
}
