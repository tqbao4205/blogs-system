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
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SendNewsletterCampaignUseCaseTest {

    @Mock
    private NewsletterCampaignRepository campaignRepository;
    @Mock
    private NewsletterSubscriberRepository subscriberRepository;
    @Mock
    private NewsletterEventPublisher newsletterEventPublisher;

    private SendNewsletterCampaignUseCase useCase;

    @BeforeEach
    void setUp() {
        NewsletterCampaignDispatcher dispatcher = new NewsletterCampaignDispatcher(
                campaignRepository, subscriberRepository, newsletterEventPublisher);
        useCase = new SendNewsletterCampaignUseCase(campaignRepository, dispatcher);
    }

    @Test
    void execute_singleBatchLessThan50_publishesAllAndMarksSent() {
        UUID postId = UUID.randomUUID();
        NewsletterSubscriber sub1 = NewsletterSubscriber.create("a@example.com", null, Instant.now());
        NewsletterSubscriber sub2 = NewsletterSubscriber.create("b@example.com", null, Instant.now());

        when(campaignRepository.save(any(NewsletterCampaign.class))).thenAnswer(inv -> inv.getArgument(0));
        when(subscriberRepository.findActiveBatch(0, 50)).thenReturn(List.of(sub1, sub2));

        CampaignResult result = useCase.execute(postId, "Weekly Digest", "weekly-digest", "Summary");

        assertThat(result.status()).isEqualTo(CampaignStatus.SENT);
        assertThat(result.sentCount()).isEqualTo(2);
        assertThat(result.failedCount()).isZero();
        assertThat(result.postId()).isEqualTo(postId);
        verify(newsletterEventPublisher).publishDeliveryRequested(any(), eq(sub1), eq("weekly-digest"), eq("Summary"));
        verify(newsletterEventPublisher).publishDeliveryRequested(any(), eq(sub2), eq("weekly-digest"), eq("Summary"));
        verify(subscriberRepository, never()).findActiveBatch(1, 50);
    }

    @Test
    void execute_multipleBatches_loopsUntilBatchSmallerThan50() {
        List<NewsletterSubscriber> batch0 = IntStream.range(0, 50)
                .mapToObj(i -> NewsletterSubscriber.create("user" + i + "@example.com", null, Instant.now()))
                .toList();
        NewsletterSubscriber lastSub = NewsletterSubscriber.create("last@example.com", null, Instant.now());

        when(campaignRepository.save(any(NewsletterCampaign.class))).thenAnswer(inv -> inv.getArgument(0));
        when(subscriberRepository.findActiveBatch(0, 50)).thenReturn(batch0);
        when(subscriberRepository.findActiveBatch(1, 50)).thenReturn(List.of(lastSub));

        CampaignResult result = useCase.execute(null, "Big Issue", null, null);

        assertThat(result.status()).isEqualTo(CampaignStatus.SENT);
        assertThat(result.sentCount()).isEqualTo(51);
        verify(newsletterEventPublisher, times(51)).publishDeliveryRequested(any(), any(), eq(null), eq(null));
        verify(subscriberRepository).findActiveBatch(0, 50);
        verify(subscriberRepository).findActiveBatch(1, 50);
    }

    @Test
    void execute_emptyActiveSubscribers_marksSentWithZeroCount() {
        when(campaignRepository.save(any(NewsletterCampaign.class))).thenAnswer(inv -> inv.getArgument(0));
        when(subscriberRepository.findActiveBatch(0, 50)).thenReturn(List.of());

        CampaignResult result = useCase.execute(null, "Empty Issue", null, "");

        assertThat(result.status()).isEqualTo(CampaignStatus.SENT);
        assertThat(result.sentCount()).isZero();
        verify(newsletterEventPublisher, never()).publishDeliveryRequested(any(), any(), any(), any());
    }
}
