package com.blogs.notification.service;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    private EmailService emailService;

    @BeforeEach
    void setUp() {
        emailService = new EmailService(mailSender);
        ReflectionTestUtils.setField(emailService, "fromAddress", "noreply@blogs.local");
        ReflectionTestUtils.setField(emailService, "frontendUrl", "http://localhost:3000");
        when(mailSender.createMimeMessage()).thenReturn(new MimeMessage(Session.getInstance(new Properties())));
    }

    @Test
    void sendsWelcomeVerifyAndResetHtmlEmails() {
        emailService.sendWelcomeEmail("a@b.com", "Alice");
        emailService.sendVerificationEmail("a@b.com", "Alice", "tok-1");
        emailService.sendPasswordResetEmail("admin@b.com", "Admin", "rst-1", true);

        verify(mailSender, org.mockito.Mockito.times(3)).send(org.mockito.ArgumentMatchers.any(MimeMessage.class));
        assertThat(EmailTemplateBuilder.welcome("<b>Alice</b>", "http://localhost:3000"))
                .contains("&lt;b&gt;Alice&lt;/b&gt;");
    }

    @Test
    void sendsNewsletterConfirmAndDeliveryEmails() {
        emailService.sendNewsletterConfirmEmail("sub@b.com", "confirm-tok");
        emailService.sendNewsletterDeliveryEmail("sub@b.com", "Issue #1", "issue-1", "Quick summary", "unsub-tok");
        emailService.sendNewsletterDeliveryEmail("sub@b.com", "Issue #2", null, null, "unsub-tok");

        verify(mailSender, org.mockito.Mockito.times(3)).send(org.mockito.ArgumentMatchers.any(MimeMessage.class));
        assertThat(EmailTemplateBuilder.newsletterConfirm("http://localhost:3000/newsletter/confirm?token=confirm-tok"))
                .contains("Confirm Subscription")
                .contains("confirm-tok");
        assertThat(EmailTemplateBuilder.newsletterDelivery(
                "Issue <1>", "Summary", "http://localhost:3000/posts/issue-1", "http://localhost:3000/newsletter/unsubscribe?token=unsub-tok"))
                .contains("Issue &lt;1&gt;")
                .contains("Unsubscribe")
                .contains("unsub-tok");
    }
}
