package com.blogs.notification.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from:noreply@blogs.local}")
    private String fromAddress;

    @Value("${app.mail.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    public void sendWelcomeEmail(String to, String displayName) {
        sendHtml(to, "Welcome to Blogs System", EmailTemplateBuilder.welcome(displayName, frontendUrl));
    }

    public void sendVerificationEmail(String to, String displayName, String token) {
        String link = frontendUrl + "/auth/verify-email?token=" + token;
        sendHtml(to, "Verify your email address", EmailTemplateBuilder.verifyEmail(displayName, link));
    }

    public void sendPasswordResetEmail(String to, String displayName, String token, boolean isAdmin) {
        String link = frontendUrl + "/auth/reset-password?token=" + token;
        sendHtml(to, "Reset your password", EmailTemplateBuilder.resetPassword(displayName, link, isAdmin));
    }

    public void sendAccountSuspendedEmail(String to, String displayName) {
        sendHtml(to, "Your account has been suspended", EmailTemplateBuilder.accountSuspended(displayName, frontendUrl));
    }

    /**
     * Gửi email xác nhận đăng ký Newsletter (Double Opt-in).
     */
    public void sendNewsletterConfirmEmail(String to, String confirmToken) {
        String link = frontendUrl + "/newsletter/confirm?token=" + confirmToken;
        sendHtml(to, "Confirm your newsletter subscription", EmailTemplateBuilder.newsletterConfirm(link));
    }

    /**
     * Gửi email bản tin bài viết mới kèm link hủy đăng ký (Unsubscribe).
     */
    public void sendNewsletterDeliveryEmail(
            String to,
            String subject,
            String postSlug,
            String excerpt,
            String unsubToken
    ) {
        String postUrl = (postSlug != null && !postSlug.isBlank())
                ? frontendUrl + "/posts/" + postSlug
                : frontendUrl;
        String unsubscribeUrl = frontendUrl + "/newsletter/unsubscribe?token=" + unsubToken;
        String html = EmailTemplateBuilder.newsletterDelivery(subject, excerpt, postUrl, unsubscribeUrl);
        sendHtml(to, subject, html);
    }

    private void sendHtml(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
            helper.setFrom(fromAddress);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
            log.info("HTML email sent to={} subject={}", to, subject);
        } catch (MessagingException e) {
            throw new IllegalStateException("Failed to build email message for: " + to, e);
        }
    }
}
