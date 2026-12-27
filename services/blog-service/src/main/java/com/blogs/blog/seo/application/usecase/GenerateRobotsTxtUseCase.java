package com.blogs.blog.seo.application.usecase;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * UC-74: Xuất cấu hình robots.txt động trỏ tới sitemap.xml.
 */
@Service
public class GenerateRobotsTxtUseCase {

    @Value("${app.site.public-url:http://localhost:5173}")
    private String publicUrl;

    public String execute() {
        String base = publicUrl.endsWith("/") ? publicUrl.substring(0, publicUrl.length() - 1) : publicUrl;
        return """
                User-agent: *
                Allow: /
                Disallow: /admin/
                Sitemap: %s/api/v1/seo/sitemap.xml
                """.formatted(base);
    }
}
