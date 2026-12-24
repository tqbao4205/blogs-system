package com.blogs.identity.admin.application.usecase;

import com.blogs.identity.shared.domain.model.AuditLog;
import com.blogs.identity.shared.domain.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Use case Admin xem danh sách audit log gần đây. */
@Service
@RequiredArgsConstructor
public class ListAuditLogsUseCase {

    private final AuditLogRepository auditLogRepository;

    @Transactional(readOnly = true)
    public List<AuditLog> execute(int limit) {
        return auditLogRepository.findRecent(limit);
    }
}
