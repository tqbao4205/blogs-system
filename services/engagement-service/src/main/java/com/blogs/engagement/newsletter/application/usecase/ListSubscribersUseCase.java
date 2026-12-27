package com.blogs.engagement.newsletter.application.usecase;

import com.blogs.engagement.newsletter.application.query.SubscriberResult;
import com.blogs.engagement.newsletter.domain.model.SubscriberStatus;
import com.blogs.engagement.newsletter.domain.repository.NewsletterSubscriberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * UC-66: Admin xem danh sách người đăng ký Newsletter (có thể lọc theo trạng thái).
 */
@Service
@RequiredArgsConstructor
public class ListSubscribersUseCase {

    /** Repository truy vấn subscriber. */
    private final NewsletterSubscriberRepository subscriberRepository;

    /**
     * Lấy danh sách subscriber mới nhất trước; nếu status == null thì trả tất cả trạng thái.
     */
    @Transactional(readOnly = true)
    public List<SubscriberResult> execute(SubscriberStatus status) {
        return subscriberRepository.findAllForAdmin(status).stream()
                .map(SubscriberResult::from)
                .toList();
    }
}
