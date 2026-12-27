package com.blogs.engagement.newsletter.infrastructure;

import com.blogs.common.outbox.OutboxService;
import com.blogs.common.web.ApiResponse;
import com.blogs.engagement.newsletter.application.query.CampaignResult;
import com.blogs.engagement.newsletter.application.query.SubscriberResult;
import com.blogs.engagement.newsletter.application.usecase.ConfirmSubscriptionUseCase;
import com.blogs.engagement.newsletter.application.usecase.ListCampaignsUseCase;
import com.blogs.engagement.newsletter.application.usecase.ListSubscribersUseCase;
import com.blogs.engagement.newsletter.application.usecase.RetryCampaignUseCase;
import com.blogs.engagement.newsletter.application.usecase.SendNewsletterCampaignUseCase;
import com.blogs.engagement.newsletter.application.usecase.SubscribeNewsletterUseCase;
import com.blogs.engagement.newsletter.application.usecase.UnsubscribeNewsletterUseCase;
import com.blogs.engagement.newsletter.domain.model.CampaignStatus;
import com.blogs.engagement.newsletter.domain.model.NewsletterCampaign;
import com.blogs.engagement.newsletter.domain.model.NewsletterSubscriber;
import com.blogs.engagement.newsletter.domain.model.SubscriberStatus;
import com.blogs.engagement.newsletter.infrastructure.messaging.OutboxNewsletterEventPublisher;
import com.blogs.engagement.newsletter.infrastructure.persistence.adapter.NewsletterCampaignRepositoryAdapter;
import com.blogs.engagement.newsletter.infrastructure.persistence.adapter.NewsletterSubscriberRepositoryAdapter;
import com.blogs.engagement.newsletter.infrastructure.persistence.entity.NewsletterCampaignJpaEntity;
import com.blogs.engagement.newsletter.infrastructure.persistence.entity.NewsletterSubscriberJpaEntity;
import com.blogs.engagement.newsletter.infrastructure.persistence.mapper.NewsletterPersistenceMapper;
import com.blogs.engagement.newsletter.infrastructure.persistence.repository.SpringDataNewsletterCampaignRepository;
import com.blogs.engagement.newsletter.infrastructure.persistence.repository.SpringDataNewsletterSubscriberRepository;
import com.blogs.engagement.newsletter.interfaces.rest.AdminNewsletterController;
import com.blogs.engagement.newsletter.interfaces.rest.NewsletterController;
import com.blogs.engagement.newsletter.interfaces.rest.dto.CampaignResponse;
import com.blogs.engagement.newsletter.interfaces.rest.dto.SendCampaignRequest;
import com.blogs.engagement.newsletter.interfaces.rest.dto.SubscribeNewsletterRequest;
import com.blogs.engagement.newsletter.interfaces.rest.dto.SubscriberResponse;
import org.springframework.data.domain.PageRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NewsletterInfraAndControllerTest {

    @Mock private SpringDataNewsletterSubscriberRepository springDataRepo;
    @Mock private SpringDataNewsletterCampaignRepository springDataCampaignRepo;
    @Mock private OutboxService outboxService;
    @Mock private SubscribeNewsletterUseCase subscribeNewsletterUseCase;
    @Mock private ConfirmSubscriptionUseCase confirmSubscriptionUseCase;
    @Mock private UnsubscribeNewsletterUseCase unsubscribeNewsletterUseCase;
    @Mock private ListSubscribersUseCase listSubscribersUseCase;
    @Mock private ListCampaignsUseCase listCampaignsUseCase;
    @Mock private RetryCampaignUseCase retryCampaignUseCase;
    @Mock private SendNewsletterCampaignUseCase sendNewsletterCampaignUseCase;

    @Test
    void subscriberRepositoryAdapter_mapsFindAndSave() {
        NewsletterSubscriberRepositoryAdapter adapter =
                new NewsletterSubscriberRepositoryAdapter(springDataRepo, new NewsletterPersistenceMapper());
        Instant now = Instant.now();
        NewsletterSubscriber sub = NewsletterSubscriber.create("a@b.com", null, now);
        NewsletterSubscriberJpaEntity entity = new NewsletterSubscriberJpaEntity(
                sub.getId(), sub.getEmail(), null, SubscriberStatus.PENDING,
                sub.getConfirmToken(), sub.getUnsubToken(), now, null);

        when(springDataRepo.findByEmail("a@b.com")).thenReturn(Optional.of(entity));
        when(springDataRepo.findByConfirmToken(sub.getConfirmToken())).thenReturn(Optional.of(entity));
        when(springDataRepo.findByUnsubToken(sub.getUnsubToken())).thenReturn(Optional.of(entity));
        when(springDataRepo.findAllByOrderByCreatedAtDesc()).thenReturn(java.util.List.of(entity));
        when(springDataRepo.findByStatusOrderByCreatedAtDesc(SubscriberStatus.PENDING)).thenReturn(java.util.List.of(entity));
        when(springDataRepo.findByStatusOrderByCreatedAtAsc(SubscriberStatus.ACTIVE, PageRequest.of(0, 50)))
                .thenReturn(java.util.List.of(entity));
        when(springDataRepo.save(any(NewsletterSubscriberJpaEntity.class))).thenReturn(entity);

        assertThat(adapter.findByEmail("a@b.com")).isPresent();
        assertThat(adapter.findByConfirmToken(sub.getConfirmToken())).isPresent();
        assertThat(adapter.findByUnsubToken(sub.getUnsubToken())).isPresent();
        assertThat(adapter.findAllForAdmin(null)).hasSize(1);
        assertThat(adapter.findAllForAdmin(SubscriberStatus.PENDING)).hasSize(1);
        assertThat(adapter.findActiveBatch(0, 50)).hasSize(1);
        NewsletterSubscriber saved = adapter.save(sub);
        assertThat(saved.getEmail()).isEqualTo("a@b.com");
    }

    @Test
    void campaignRepositoryAdapter_mapsSaveAndFind() {
        NewsletterCampaignRepositoryAdapter adapter =
                new NewsletterCampaignRepositoryAdapter(springDataCampaignRepo, new NewsletterPersistenceMapper());
        Instant now = Instant.now();
        NewsletterCampaign campaign = NewsletterCampaign.createSending(UUID.randomUUID(), "Issue #1", now);
        NewsletterCampaignJpaEntity entity = new NewsletterCampaignJpaEntity(
                campaign.getId(), campaign.getPostId(), "Issue #1", CampaignStatus.SENDING, 0, 0, now, null);

        when(springDataCampaignRepo.save(any(NewsletterCampaignJpaEntity.class))).thenReturn(entity);
        when(springDataCampaignRepo.findById(campaign.getId())).thenReturn(Optional.of(entity));
        when(springDataCampaignRepo.findAllByOrderByCreatedAtDesc()).thenReturn(java.util.List.of(entity));

        assertThat(adapter.save(campaign).getSubject()).isEqualTo("Issue #1");
        assertThat(adapter.findById(campaign.getId())).isPresent();
        assertThat(adapter.findAllOrderByCreatedAtDesc()).hasSize(1);
    }

    @Test
    void outboxNewsletterEventPublisher_savesConfirmAndDeliveryEvents() {
        OutboxNewsletterEventPublisher publisher = new OutboxNewsletterEventPublisher(outboxService);
        NewsletterSubscriber sub = NewsletterSubscriber.create("a@b.com", null, Instant.now());
        NewsletterCampaign campaign = NewsletterCampaign.createSending(UUID.randomUUID(), "Issue #1", Instant.now());

        publisher.publishConfirmRequested(sub);
        publisher.publishDeliveryRequested(campaign, sub, "issue-1", "Summary");

        verify(outboxService).saveEvent(
                any(UUID.class),
                eq("NEWSLETTER_SUBSCRIBER"),
                eq(sub.getId()),
                eq("NEWSLETTER_CONFIRM_REQUESTED"),
                any(),
                any(Instant.class)
        );
        verify(outboxService).saveEvent(
                any(UUID.class),
                eq("NEWSLETTER_CAMPAIGN"),
                eq(campaign.getId()),
                eq("NEWSLETTER_DELIVERY_REQUESTED"),
                any(),
                any(Instant.class)
        );
    }

    @Test
    void newsletterController_subscribesConfirmsAndUnsubscribes() {
        NewsletterController controller = new NewsletterController(
                subscribeNewsletterUseCase,
                confirmSubscriptionUseCase,
                unsubscribeNewsletterUseCase
        );
        Instant now = Instant.now();
        UUID userId = UUID.randomUUID();
        SubscriberResult res = new SubscriberResult(UUID.randomUUID(), "a@b.com", SubscriberStatus.PENDING, now, null);
        SubscriberResult activeRes = new SubscriberResult(res.id(), "a@b.com", SubscriberStatus.ACTIVE, now, now);
        SubscriberResult unsubRes = new SubscriberResult(res.id(), "a@b.com", SubscriberStatus.UNSUBSCRIBED, now, now);

        when(subscribeNewsletterUseCase.execute("a@b.com", null)).thenReturn(res);
        when(subscribeNewsletterUseCase.execute("a@b.com", userId)).thenReturn(res);
        when(confirmSubscriptionUseCase.execute("tok-1")).thenReturn(activeRes);
        when(unsubscribeNewsletterUseCase.execute("u-1")).thenReturn(unsubRes);

        ResponseEntity<ApiResponse<SubscriberResponse>> anonResp =
                controller.subscribe(new SubscribeNewsletterRequest("a@b.com"), null);
        assertThat(anonResp.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(anonResp.getBody().data().email()).isEqualTo("a@b.com");

        Jwt jwt = Jwt.withTokenValue("tok").header("alg", "none").subject(userId.toString()).build();
        ResponseEntity<ApiResponse<SubscriberResponse>> authResp =
                controller.subscribe(new SubscribeNewsletterRequest("a@b.com"), jwt);
        assertThat(authResp.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);

        ResponseEntity<ApiResponse<SubscriberResponse>> confirmedResp = controller.confirm("tok-1");
        assertThat(confirmedResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(confirmedResp.getBody().data().status()).isEqualTo(SubscriberStatus.ACTIVE);

        ResponseEntity<ApiResponse<SubscriberResponse>> unsubResp = controller.unsubscribe("u-1");
        assertThat(unsubResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(unsubResp.getBody().data().status()).isEqualTo(SubscriberStatus.UNSUBSCRIBED);
    }

    @Test
    void adminNewsletterController_listsSubscribersCampaignsAndSendsCampaign() {
        AdminNewsletterController adminController = new AdminNewsletterController(
                listSubscribersUseCase, listCampaignsUseCase, retryCampaignUseCase, sendNewsletterCampaignUseCase);
        Instant now = Instant.now();
        SubscriberResult item = new SubscriberResult(UUID.randomUUID(), "a@b.com", SubscriberStatus.ACTIVE, now, now);
        when(listSubscribersUseCase.execute(SubscriberStatus.ACTIVE)).thenReturn(java.util.List.of(item));

        ResponseEntity<ApiResponse<java.util.List<SubscriberResponse>>> resp =
                adminController.listSubscribers(SubscriberStatus.ACTIVE);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(resp.getBody().data()).hasSize(1);

        UUID postId = UUID.randomUUID();
        CampaignResult campaignResult = new CampaignResult(
                UUID.randomUUID(), postId, "Issue #1", CampaignStatus.SENT, 10, 0, now, now);
        when(listCampaignsUseCase.execute()).thenReturn(java.util.List.of(campaignResult));
        ResponseEntity<ApiResponse<java.util.List<CampaignResponse>>> listCampaignsResp =
                adminController.listCampaigns();
        assertThat(listCampaignsResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listCampaignsResp.getBody().data()).hasSize(1);
        assertThat(listCampaignsResp.getBody().data().get(0).subject()).isEqualTo("Issue #1");

        when(sendNewsletterCampaignUseCase.execute(postId, "Issue #1", "issue-1", "Summary"))
                .thenReturn(campaignResult);

        ResponseEntity<ApiResponse<CampaignResponse>> campaignResp = adminController.sendCampaign(
                new SendCampaignRequest(postId, "Issue #1", "issue-1", "Summary"));
        assertThat(campaignResp.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(campaignResp.getBody().data().sentCount()).isEqualTo(10);

        when(retryCampaignUseCase.execute(campaignResult.id())).thenReturn(campaignResult);
        ResponseEntity<ApiResponse<CampaignResponse>> retryResp = adminController.retryCampaign(campaignResult.id());
        assertThat(retryResp.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(retryResp.getBody().data().id()).isEqualTo(campaignResult.id());
    }
}
