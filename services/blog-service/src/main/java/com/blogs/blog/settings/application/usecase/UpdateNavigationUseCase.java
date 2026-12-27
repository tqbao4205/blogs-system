package com.blogs.blog.settings.application.usecase;

import com.blogs.blog.settings.domain.model.NavigationItem;
import com.blogs.blog.settings.domain.model.SiteSettings;
import com.blogs.blog.settings.domain.repository.SiteSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * UC-56: Admin cập nhật menu điều hướng Header & Footer.
 */
@Service
@RequiredArgsConstructor
public class UpdateNavigationUseCase {

    private final SiteSettingsRepository siteSettingsRepository;
    private final GetSiteSettingsUseCase getSiteSettingsUseCase;

    @Transactional
    public SiteSettings execute(
            List<NavigationItem> primaryNavigation,
            List<NavigationItem> secondaryNavigation
    ) {
        SiteSettings current = siteSettingsRepository.get();
        SiteSettings updated = current.updateNavigation(primaryNavigation, secondaryNavigation);
        SiteSettings saved = siteSettingsRepository.save(updated);
        getSiteSettingsUseCase.evictCache();
        return saved;
    }
}
