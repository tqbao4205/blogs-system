package com.blogs.blog.seo.interfaces.rest;

import com.blogs.blog.seo.application.usecase.GenerateRobotsTxtUseCase;
import com.blogs.blog.seo.application.usecase.GenerateRssFeedUseCase;
import com.blogs.blog.seo.application.usecase.GenerateSitemapUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller công khai cho SEO & RSS Feeds (UC-73, UC-74, UC-75).
 */
@RestController
@RequestMapping("/api/v1/seo")
@RequiredArgsConstructor
public class SeoController {

    private final GenerateSitemapUseCase generateSitemapUseCase;
    private final GenerateRobotsTxtUseCase generateRobotsTxtUseCase;
    private final GenerateRssFeedUseCase generateRssFeedUseCase;

    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<String> sitemap() {
        return ResponseEntity.ok(generateSitemapUseCase.execute());
    }

    @GetMapping(value = "/robots.txt", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> robotsTxt() {
        return ResponseEntity.ok(generateRobotsTxtUseCase.execute());
    }

    @GetMapping(value = "/rss.xml", produces = "application/rss+xml;charset=UTF-8")
    public ResponseEntity<String> rssFeed() {
        return ResponseEntity.ok(generateRssFeedUseCase.execute());
    }
}
