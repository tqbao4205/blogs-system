package com.blogs.engagement.newsletter.application.usecase;

import com.blogs.engagement.newsletter.application.port.NewsletterEventPublisher;
import com.blogs.engagement.newsletter.application.query.CampaignResult;
import com.blogs.engagement.newsletter.domain.model.CampaignStatus;
import com.blogs.engagement.newsletter.domain.model.NewsletterCampaign;
import com.blogs.engagement.newsletter.domain.model.NewsletterSubscriber;
import com.blogs.engagement.newsletter.domain.repository.NewsletterCampaignRepository;
import com.blogs.engagement.newsletter.domain.repository.NewsletterSubscriberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RetryCampaignUseCaseTest {

    @Mock
    private NewsletterCampaignRepository campaignRepository;
    @Mock
    private NewsletterSubscriberRepository subscriberRepository;
    @Mock
    private NewsletterEventPublisher newsletterEventPublisher;

    private RetryCampaignUseCase useCase;

    @BeforeEach
    void setUp() {
        NewsletterCampaignDispatcher dispatcher = new NewsletterCampaignDispatcher(
                campaignRepository, subscriberRepository, newsletterEventPublisher);
        useCase = new RetryCampaignUseCase(campaignRepository, dispatcher);
    }

    @Test
    void execute_failedCampaign_retriesAndMarksSent() {
        NewsletterCampaign failed = NewsletterCampaign.createSending(UUID.randomUUID(), "Failed Issue", Instant.now())
                .markFailed(0, 5);
        NewsletterSubscriber sub = NewsletterSubscriber.create("a@example.com", null, Instant.now());

        when(campaignRepository.findById(failed.getId())).thenReturn(Optional.of(failed));
        when(campaignRepository.save(any(NewsletterCampaign.class))).thenAnswer(inv -> inv.getArgument(0));
        when(subscriberRepository.findActiveBatch(0, 50)).thenReturn(List.of(sub));

        CampaignResult result = useCase.execute(failed.getId());

        assertThat(result.status()).isEqualTo(CampaignStatus.SENT);
        assertThat(result.sentCount()).isEqualTo(1);
        verify(newsletterEventPublisher).publishDeliveryRequested(any(), eq(sub), eq(null), eq(""));
    }

    @Test
    void execute_notFoundOrNotFailed_throwsIllegalArgumentException() {
        UUID missingId = UUID.randomUUID();
        when(campaignRepository.findById(missingId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.execute(missingId))
                .isInstanceOf(IllegalArgumentException.class);

        NewsletterCampaign sent = NewsletterCampaign.createSending(null, "Already Sent", Instant.now())
                .markSent(10, 0, Instant.now());
        when(campaignRepository.findById(sent.getId())).thenReturn(Optional.of(sent));
        assertThatThrownBy(() -> useCase.execute(sent.getId()))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
