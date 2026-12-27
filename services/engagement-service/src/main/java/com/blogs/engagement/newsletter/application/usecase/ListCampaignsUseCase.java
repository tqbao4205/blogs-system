package com.blogs.engagement.newsletter.application.usecase;

import com.blogs.engagement.newsletter.application.query.CampaignResult;
import com.blogs.engagement.newsletter.domain.repository.NewsletterCampaignRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * UC-67: Admin xem lịch sử các chiến dịch Newsletter đã tạo (mới nhất lên đầu).
 */
@Service
@RequiredArgsConstructor
public class ListCampaignsUseCase {

    /** Repository đọc danh sách campaign. */
    private final NewsletterCampaignRepository campaignRepository;

    /**
     * Lấy toàn bộ chiến dịch Newsletter theo thứ tự mới nhất trước.
     */
    @Transactional(readOnly = true)
    public List<CampaignResult> execute() {
        return campaignRepository.findAllOrderByCreatedAtDesc().stream()
                .map(CampaignResult::from)
                .toList();
    }
}
