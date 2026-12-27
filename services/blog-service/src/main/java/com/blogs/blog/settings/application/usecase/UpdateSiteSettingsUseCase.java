package com.blogs.blog.settings.application.usecase;

import com.blogs.blog.settings.domain.model.SiteSettings;
import com.blogs.blog.settings.domain.repository.SiteSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * UC-55: Admin cập nhật thông tin chung, màu nhấn thương hiệu & cấu hình bình luận.
 */
@Service
@RequiredArgsConstructor
public class UpdateSiteSettingsUseCase {

    private final SiteSettingsRepository siteSettingsRepository;
    private final GetSiteSettingsUseCase getSiteSettingsUseCase;

    @Transactional
    public SiteSettings execute(
            String siteTitle,
            String siteDescription,
            String logoUrl,
            String coverImageUrl,
            String accentColor,
            String timezone,
            String footerText,
            boolean commentsEnabled
    ) {
        SiteSettings current = siteSettingsRepository.get();
        SiteSettings updated = current.updateGeneral(
                siteTitle,
                siteDescription,
                logoUrl,
                coverImageUrl,
                accentColor,
                timezone,
                footerText,
                commentsEnabled
        );
        SiteSettings saved = siteSettingsRepository.save(updated);
        getSiteSettingsUseCase.evictCache();
        return saved;
    }
}
