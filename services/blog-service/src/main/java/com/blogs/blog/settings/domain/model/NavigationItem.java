package com.blogs.blog.settings.domain.model;

/**
 * Một mục liên kết điều hướng phẳng (Header hoặc Footer) trong cấu hình site (UC-56).
 */
public record NavigationItem(
        String label,
        String url,
        boolean openInNewTab
) {
    public NavigationItem {
        String trimmedLabel = label == null ? "" : label.trim();
        String trimmedUrl = url == null ? "" : url.trim();
        if (trimmedLabel.isEmpty() || trimmedLabel.length() > 40) {
            throw new IllegalArgumentException("Navigation label must be between 1 and 40 characters");
        }
        if (!isSafeUrl(trimmedUrl)) {
            throw new IllegalArgumentException("Navigation URL must start with '/', 'http://', or 'https://'");
        }
        label = trimmedLabel;
        url = trimmedUrl;
    }

    public static boolean isSafeUrl(String url) {
        if (url == null || url.isEmpty()) {
            return false;
        }
        String lower = url.toLowerCase();
        if (lower.startsWith("javascript:") || lower.startsWith("data:") || lower.startsWith("vbscript:")) {
            return false;
        }
        return url.startsWith("/") || lower.startsWith("http://") || lower.startsWith("https://");
    }
}
