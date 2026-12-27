package com.blogs.engagement.newsletter.infrastructure.persistence.adapter;

import com.blogs.engagement.newsletter.domain.model.NewsletterSubscriber;
import com.blogs.engagement.newsletter.domain.model.SubscriberStatus;
import com.blogs.engagement.newsletter.domain.repository.NewsletterSubscriberRepository;
import com.blogs.engagement.newsletter.infrastructure.persistence.entity.NewsletterSubscriberJpaEntity;
import com.blogs.engagement.newsletter.infrastructure.persistence.mapper.NewsletterPersistenceMapper;
import com.blogs.engagement.newsletter.infrastructure.persistence.repository.SpringDataNewsletterSubscriberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adapter cài đặt NewsletterSubscriberRepository ở tầng Infrastructure bằng Spring Data JPA.
 */
@Component
@RequiredArgsConstructor
public class NewsletterSubscriberRepositoryAdapter implements NewsletterSubscriberRepository {

    private final SpringDataNewsletterSubscriberRepository springDataRepository;
    private final NewsletterPersistenceMapper mapper;

    @Override
    public Optional<NewsletterSubscriber> findByEmail(String email) {
        return springDataRepository.findByEmail(email).map(mapper::toDomain);
    }

    @Override
    public Optional<NewsletterSubscriber> findByConfirmToken(String confirmToken) {
        return springDataRepository.findByConfirmToken(confirmToken).map(mapper::toDomain);
    }

    @Override
    public Optional<NewsletterSubscriber> findByUnsubToken(String unsubToken) {
        return springDataRepository.findByUnsubToken(unsubToken).map(mapper::toDomain);
    }

    @Override
    public List<NewsletterSubscriber> findAllForAdmin(SubscriberStatus status) {
        List<NewsletterSubscriberJpaEntity> entities = status == null
                ? springDataRepository.findAllByOrderByCreatedAtDesc()
                : springDataRepository.findByStatusOrderByCreatedAtDesc(status);
        return entities.stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<NewsletterSubscriber> findActiveBatch(int page, int size) {
        return springDataRepository
                .findByStatusOrderByCreatedAtAsc(SubscriberStatus.ACTIVE, PageRequest.of(page, size))
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public NewsletterSubscriber save(NewsletterSubscriber subscriber) {
        return mapper.toDomain(springDataRepository.save(mapper.toEntity(subscriber)));
    }
}
