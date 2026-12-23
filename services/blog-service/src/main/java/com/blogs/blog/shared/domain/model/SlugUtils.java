package com.blogs.blog.shared.domain.model;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Tiện ích chuẩn hóa chuỗi tiếng Việt có dấu thành slug ASCII (kebab-case).
 * Dùng chung cho Tags, Posts và Pages để URL luôn sạch, thân thiện SEO.
 */
public final class SlugUtils {

    private static final Pattern DIACRITICS = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
    private static final Pattern NON_ALPHANUMERIC = Pattern.compile("[^a-z0-9]+");
    private static final Pattern EDGE_HYPHENS = Pattern.compile("^-+|-+$");

    private SlugUtils() {
    }

    /**
     * Chuyển chuỗi đầu vào thành slug. Ví dụ: "Công nghệ Web & Java!" -> "cong-nghe-web-java".
     */
    public static String toSlug(String input) {
        if (input == null || input.isBlank()) {
            return "";
        }
        // Chuyển chữ đ/Đ riêng vì Normalizer NFD không tách được ký tự này.
        String replaced = input.trim()
                .replace('đ', 'd')
                .replace('Đ', 'D');
        String normalized = Normalizer.normalize(replaced, Normalizer.Form.NFD);
        String withoutAccents = DIACRITICS.matcher(normalized).replaceAll("");
        String lower = withoutAccents.toLowerCase(Locale.ROOT);
        String hyphenated = NON_ALPHANUMERIC.matcher(lower).replaceAll("-");
        return EDGE_HYPHENS.matcher(hyphenated).replaceAll("");
    }
}
