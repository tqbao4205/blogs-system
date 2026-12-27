package com.blogs.blog.seo;

import com.blogs.blog.seo.application.usecase.GenerateRobotsTxtUseCase;
import com.blogs.blog.seo.application.usecase.GenerateRssFeedUseCase;
import com.blogs.blog.seo.application.usecase.GenerateSitemapUseCase;
import com.blogs.blog.seo.interfaces.rest.SeoController;
import com.blogs.blog.settings.application.usecase.GetSiteSettingsUseCase;
import com.blogs.blog.settings.domain.model.SiteSettings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.test.util.ReflectionTestUtils;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SeoUseCasesAndControllerTest {

    @Mock private JdbcTemplate jdbcTemplate;
    @Mock private GetSiteSettingsUseCase getSiteSettingsUseCase;

    @Test
    @SuppressWarnings("unchecked")
    void seoEndpoints_generateValidSitemapRobotsAndRss() throws Exception {
        GenerateSitemapUseCase sitemapUseCase = new GenerateSitemapUseCase(jdbcTemplate);
        ReflectionTestUtils.setField(sitemapUseCase, "publicUrl", "http://localhost:5173/");

        ResultSet rs = mock(ResultSet.class);
        when(rs.getString("slug")).thenReturn("hello-ghost");
        when(rs.getString("title")).thenReturn("Hello <Ghost> & Friends");
        when(rs.getString("excerpt")).thenReturn("Summary text");
        when(rs.getTimestamp("updated_at")).thenReturn(Timestamp.from(Instant.parse("2026-12-27T01:00:00Z")));
        when(rs.getTimestamp("published_at")).thenReturn(Timestamp.from(Instant.parse("2026-12-27T01:00:00Z")));

        when(jdbcTemplate.query(anyString(), any(RowMapper.class))).thenAnswer(inv -> {
            RowMapper<?> rm = inv.getArgument(1);
            return List.of(rm.mapRow(rs, 0));
        });

        GenerateRobotsTxtUseCase robotsUseCase = new GenerateRobotsTxtUseCase();
        ReflectionTestUtils.setField(robotsUseCase, "publicUrl", "http://localhost:5173");

        GenerateRssFeedUseCase rssUseCase = new GenerateRssFeedUseCase(jdbcTemplate, getSiteSettingsUseCase);
        ReflectionTestUtils.setField(rssUseCase, "publicUrl", "http://localhost:5173");
        when(getSiteSettingsUseCase.execute()).thenReturn(SiteSettings.defaults());

        SeoController controller = new SeoController(sitemapUseCase, robotsUseCase, rssUseCase);

        assertThat(controller.sitemap().getBody())
                .contains("<urlset")
                .contains("<loc>http://localhost:5173/</loc>")
                .contains("hello-ghost")
                .contains("<lastmod>");
        assertThat(controller.robotsTxt().getBody())
                .contains("Sitemap: http://localhost:5173/api/v1/seo/sitemap.xml");
        assertThat(controller.rssFeed().getBody())
                .contains("<rss version=\"2.0\">")
                .contains("<title>Blogs System</title>")
                .contains("Hello &lt;Ghost&gt; &amp; Friends")
                .contains("<description>Summary text</description>")
                .contains("<pubDate>");
    }
}
