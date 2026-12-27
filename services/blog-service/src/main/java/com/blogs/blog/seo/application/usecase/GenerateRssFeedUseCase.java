package com.blogs.blog.seo.application.usecase;

import com.blogs.blog.settings.application.usecase.GetSiteSettingsUseCase;
import com.blogs.blog.settings.domain.model.SiteSettings;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * UC-75: Xuất RSS 2.0 Feed động cho 20 bài viết PUBLISHED mới nhất.
 */
@Service
@RequiredArgsConstructor
public class GenerateRssFeedUseCase {

    private final JdbcTemplate jdbcTemplate;
    private final GetSiteSettingsUseCase getSiteSettingsUseCase;

    @Value("${app.site.public-url:http://localhost:5173}")
    private String publicUrl;

    @Transactional(readOnly = true)
    public String execute() {
        String base = publicUrl.endsWith("/") ? publicUrl.substring(0, publicUrl.length() - 1) : publicUrl;
        SiteSettings settings = getSiteSettingsUseCase.execute();

        List<FeedItem> items = jdbcTemplate.query(
                """
                SELECT title, slug, excerpt, published_at
                FROM posts
                WHERE status = 'PUBLISHED'
                ORDER BY published_at DESC NULLS LAST
                LIMIT 20
                """,
                (rs, rowNum) -> {
                    Timestamp ts = rs.getTimestamp("published_at");
                    return new FeedItem(
                            rs.getString("title"),
                            rs.getString("slug"),
                            rs.getString("excerpt"),
                            ts != null ? DateTimeFormatter.RFC_1123_DATE_TIME.format(ts.toInstant().atOffset(ZoneOffset.UTC)) : null
                    );
                }
        );

        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<rss version=\"2.0\">\n<channel>\n");
        xml.append("  <title>").append(GenerateSitemapUseCase.escapeXml(settings.getSiteTitle())).append("</title>\n");
        xml.append("  <link>").append(GenerateSitemapUseCase.escapeXml(base)).append("</link>\n");
        xml.append("  <description>").append(GenerateSitemapUseCase.escapeXml(settings.getSiteDescription())).append("</description>\n");

        for (FeedItem item : items) {
            String link = base + "/posts/" + item.slug();
            xml.append("  <item>\n");
            xml.append("    <title>").append(GenerateSitemapUseCase.escapeXml(item.title())).append("</title>\n");
            xml.append("    <link>").append(GenerateSitemapUseCase.escapeXml(link)).append("</link>\n");
            xml.append("    <guid>").append(GenerateSitemapUseCase.escapeXml(link)).append("</guid>\n");
            if (item.excerpt() != null && !item.excerpt().isBlank()) {
                xml.append("    <description>").append(GenerateSitemapUseCase.escapeXml(item.excerpt())).append("</description>\n");
            }
            if (item.pubDate() != null) {
                xml.append("    <pubDate>").append(item.pubDate()).append("</pubDate>\n");
            }
            xml.append("  </item>\n");
        }
        xml.append("</channel>\n</rss>\n");
        return xml.toString();
    }

    private record FeedItem(String title, String slug, String excerpt, String pubDate) {}
}
