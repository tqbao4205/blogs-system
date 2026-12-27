package com.blogs.engagement.newsletter.infrastructure.persistence.adapter;

import com.blogs.engagement.newsletter.domain.model.NewsletterCampaign;
import com.blogs.engagement.newsletter.domain.repository.NewsletterCampaignRepository;
import com.blogs.engagement.newsletter.infrastructure.persistence.mapper.NewsletterPersistenceMapper;
import com.blogs.engagement.newsletter.infrastructure.persistence.repository.SpringDataNewsletterCampaignRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adapter cài đặt NewsletterCampaignRepository ở tầng Infrastructure bằng Spring Data JPA.
 */
@Component
@RequiredArgsConstructor
public class NewsletterCampaignRepositoryAdapter implements NewsletterCampaignRepository {

    private final SpringDataNewsletterCampaignRepository springDataRepository;
    private final NewsletterPersistenceMapper mapper;

    @Override
    public NewsletterCampaign save(NewsletterCampaign campaign) {
        return mapper.toDomain(springDataRepository.save(mapper.toEntity(campaign)));
    }

    @Override
    public Optional<NewsletterCampaign> findById(UUID id) {
        return springDataRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<NewsletterCampaign> findAllOrderByCreatedAtDesc() {
        return springDataRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(mapper::toDomain)
                .toList();
    }
}
