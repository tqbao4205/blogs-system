package com.blogs.notification.service;

public final class EmailTemplateBuilder {

    private EmailTemplateBuilder() {
    }

    public static String welcome(String displayName, String homeUrl) {
        return layout(
                "Welcome to Blogs System",
                "Hi <strong>" + escape(displayName) + "</strong>,",
                "Your account has been created successfully. Start reading, bookmarking posts, and joining the discussion.",
                "Go to Blogs System",
                homeUrl,
                null
        );
    }

    public static String verifyEmail(String displayName, String verifyLink) {
        return layout(
                "Verify your email address",
                "Hi <strong>" + escape(displayName) + "</strong>,",
                "Please verify your email address to unlock commenting and newsletter preferences. This link expires in <strong>24 hours</strong>.",
                "Verify Email",
                verifyLink,
                null
        );
    }

    public static String resetPassword(String displayName, String resetLink, boolean isAdmin) {
        String alert = isAdmin
                ? "<div style=\"margin-top:16px;padding:12px;background:#fef2f2;border:1px solid #fecaca;border-radius:6px;color:#991b1b;font-size:13px;\"><strong>Security Alert:</strong> A password reset was requested for your Admin account. If this was not you, ignore this email immediately.</div>"
                : null;
        return layout(
                "Reset your password",
                "Hi <strong>" + escape(displayName) + "</strong>,",
                "We received a request to reset your password. This link is valid for <strong>30 minutes</strong>.",
                "Reset Password",
                resetLink,
                alert
        );
    }

    public static String accountSuspended(String displayName, String homeUrl) {
        return layout(
                "Your account has been suspended",
                "Hi <strong>" + escape(displayName) + "</strong>,",
                "Your Blogs System account has been suspended by an administrator. If you believe this is a mistake, please contact support.",
                "Visit Blogs System",
                homeUrl,
                null
        );
    }

    /**
     * Email xác nhận đăng ký Newsletter (Double Opt-in).
     */
    public static String newsletterConfirm(String confirmLink) {
        return layout(
                "Confirm your newsletter subscription",
                "Hi there,",
                "Thanks for subscribing to Blogs System! Please confirm your email address to start receiving new posts in your inbox.",
                "Confirm Subscription",
                confirmLink,
                null
        );
    }

    /**
     * Email bản tin gửi bài viết mới kèm link hủy đăng ký (Unsubscribe).
     */
    public static String newsletterDelivery(String subject, String excerpt, String postUrl, String unsubscribeUrl) {
        String safeExcerpt = excerpt == null || excerpt.isBlank()
                ? "A new post has just been published on Blogs System. Click below to read the full story."
                : escape(excerpt);
        String unsubHtml = """
                <p style="margin:20px 0 0;padding-top:16px;border-top:1px solid #e4e4e7;font-size:12px;color:#71717a;">
                  Don't want to receive these emails? <a href="%s" style="color:#52525b;text-decoration:underline;">Unsubscribe</a>
                </p>
                """.formatted(unsubscribeUrl);
        return layout(
                escape(subject),
                "New on Blogs System",
                safeExcerpt,
                "Read Post",
                postUrl,
                unsubHtml
        );
    }

    private static String layout(
            String title,
            String greeting,
            String message,
            String buttonText,
            String actionUrl,
            String extraHtml
    ) {
        String extra = extraHtml == null ? "" : extraHtml;
        return """
                <!DOCTYPE html>
                <html lang="en">
                <body style="margin:0;padding:24px;background:#f4f4f5;font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,sans-serif;color:#18181b;">
                  <div style="max-width:560px;margin:0 auto;background:#ffffff;border-radius:10px;padding:32px;border:1px solid #e4e4e7;">
                    <h2 style="margin:0 0 16px;font-size:20px;color:#09090b;">%s</h2>
                    <p style="margin:0 0 12px;font-size:15px;line-height:1.5;">%s</p>
                    <p style="margin:0 0 24px;font-size:15px;line-height:1.6;color:#3f3f46;">%s</p>
                    <a href="%s" style="display:inline-block;padding:12px 20px;background:#18181b;color:#ffffff;text-decoration:none;border-radius:6px;font-size:14px;font-weight:600;">%s</a>
                    %s
                    <p style="margin:24px 0 0;font-size:12px;color:#71717a;word-break:break-all;">Or open this link: <a href="%s" style="color:#2563eb;">%s</a></p>
                  </div>
                </body>
                </html>
                """.formatted(title, greeting, message, actionUrl, buttonText, extra, actionUrl, actionUrl);
    }

    private static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
