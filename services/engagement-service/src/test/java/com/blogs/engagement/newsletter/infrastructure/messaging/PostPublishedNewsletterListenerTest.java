package com.blogs.engagement.newsletter.infrastructure.messaging;

import com.blogs.engagement.newsletter.application.usecase.SendNewsletterCampaignUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PostPublishedNewsletterListenerTest {

    @Mock
    private SendNewsletterCampaignUseCase sendNewsletterCampaignUseCase;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void onPostEvent_postPublishedEnvelope_triggersCampaign() {
        PostPublishedNewsletterListener listener =
                new PostPublishedNewsletterListener(sendNewsletterCampaignUseCase, objectMapper);
        UUID postId = UUID.randomUUID();
        String payload = """
                {
                  "eventType": "POST_PUBLISHED",
                  "payload": {
                    "postId": "%s",
                    "title": "Hello Ghost",
                    "slug": "hello-ghost",
                    "excerpt": "Short intro"
                  }
                }
                """.formatted(postId);

        listener.onPostEvent(payload);

        verify(sendNewsletterCampaignUseCase).execute(postId, "Hello Ghost", "hello-ghost", "Short intro");
    }

    @Test
    void onPostEvent_otherEventTypeOrMissingFields_ignored() {
        PostPublishedNewsletterListener listener =
                new PostPublishedNewsletterListener(sendNewsletterCampaignUseCase, objectMapper);

        listener.onPostEvent("{\"eventType\":\"POST_UPDATED\",\"payload\":{\"postId\":\"" + UUID.randomUUID() + "\",\"title\":\"X\"}}");
        listener.onPostEvent("{\"eventType\":\"POST_PUBLISHED\",\"payload\":{\"title\":\"No ID\"}}");
        listener.onPostEvent("not-valid-json");

        verify(sendNewsletterCampaignUseCase, never()).execute(any(), any(), any(), any());
    }
}
