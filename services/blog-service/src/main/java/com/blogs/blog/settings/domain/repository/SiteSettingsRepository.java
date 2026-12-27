package com.blogs.blog.settings.domain.repository;

import com.blogs.blog.settings.domain.model.SiteSettings;

/**
 * Port lưu trữ singleton SiteSettings (UC-55, UC-56).
 */
public interface SiteSettingsRepository {

    SiteSettings get();

    SiteSettings save(SiteSettings settings);
}
