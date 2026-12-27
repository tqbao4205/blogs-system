package com.blogs.blog.seo.application.usecase;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * UC-73: Xuất Sitemap động (sitemap.xml) cho trang chủ, bài viết PUBLISHED, trang tĩnh PUBLISHED và tags.
 */
@Service
@RequiredArgsConstructor
public class GenerateSitemapUseCase {

    private final JdbcTemplate jdbcTemplate;

    @Value("${app.site.public-url:http://localhost:5173}")
    private String publicUrl;

    @Transactional(readOnly = true)
    public String execute() {
        String base = stripTrailingSlash(publicUrl);
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        appendUrl(xml, base + "/", null);

        List<UrlEntry> posts = jdbcTemplate.query(
                "SELECT slug, updated_at FROM posts WHERE status = 'PUBLISHED' ORDER BY published_at DESC",
                (rs, rowNum) -> toEntry(base + "/posts/" + rs.getString("slug"), rs.getTimestamp("updated_at"))
        );
        posts.forEach(e -> appendUrl(xml, e.loc(), e.lastMod()));

        List<UrlEntry> pages = jdbcTemplate.query(
                "SELECT slug, updated_at FROM pages WHERE status = 'PUBLISHED' ORDER BY updated_at DESC",
                (rs, rowNum) -> toEntry(base + "/pages/" + rs.getString("slug"), rs.getTimestamp("updated_at"))
        );
        pages.forEach(e -> appendUrl(xml, e.loc(), e.lastMod()));

        List<UrlEntry> tags = jdbcTemplate.query(
                "SELECT slug, updated_at FROM tags ORDER BY name ASC",
                (rs, rowNum) -> toEntry(base + "/tags/" + rs.getString("slug"), rs.getTimestamp("updated_at"))
        );
        tags.forEach(e -> appendUrl(xml, e.loc(), e.lastMod()));

        xml.append("</urlset>\n");
        return xml.toString();
    }

    private static UrlEntry toEntry(String loc, Timestamp ts) {
        Instant instant = ts != null ? ts.toInstant() : null;
        return new UrlEntry(loc, instant);
    }

    private static void appendUrl(StringBuilder xml, String loc, Instant lastMod) {
        xml.append("  <url>\n");
        xml.append("    <loc>").append(escapeXml(loc)).append("</loc>\n");
        if (lastMod != null) {
            xml.append("    <lastmod>").append(DateTimeFormatter.ISO_INSTANT.format(lastMod)).append("</lastmod>\n");
        }
        xml.append("  </url>\n");
    }

    private static String stripTrailingSlash(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    static String escapeXml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    private record UrlEntry(String loc, Instant lastMod) {}
}
