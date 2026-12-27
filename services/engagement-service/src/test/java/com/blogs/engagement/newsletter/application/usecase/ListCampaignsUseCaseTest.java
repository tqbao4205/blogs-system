package com.blogs.engagement.newsletter.application.usecase;

import com.blogs.engagement.newsletter.application.query.CampaignResult;
import com.blogs.engagement.newsletter.domain.model.CampaignStatus;
import com.blogs.engagement.newsletter.domain.model.NewsletterCampaign;
import com.blogs.engagement.newsletter.domain.repository.NewsletterCampaignRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListCampaignsUseCaseTest {

    @Mock
    private NewsletterCampaignRepository campaignRepository;

    @InjectMocks
    private ListCampaignsUseCase useCase;

    @Test
    void execute_returnsMappedCampaignsInOrder() {
        Instant now = Instant.now();
        NewsletterCampaign c1 = NewsletterCampaign.createSending(UUID.randomUUID(), "Issue #2", now)
                .markSent(15, 0, now);
        NewsletterCampaign c2 = NewsletterCampaign.createSending(null, "Issue #1", now.minusSeconds(3600))
                .markFailed(2, 1);

        when(campaignRepository.findAllOrderByCreatedAtDesc()).thenReturn(List.of(c1, c2));

        List<CampaignResult> results = useCase.execute();

        assertThat(results).hasSize(2);
        assertThat(results.get(0).subject()).isEqualTo("Issue #2");
        assertThat(results.get(0).status()).isEqualTo(CampaignStatus.SENT);
        assertThat(results.get(0).sentCount()).isEqualTo(15);
        assertThat(results.get(1).subject()).isEqualTo("Issue #1");
        assertThat(results.get(1).status()).isEqualTo(CampaignStatus.FAILED);
    }
}
