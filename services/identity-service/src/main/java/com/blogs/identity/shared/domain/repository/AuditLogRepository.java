package com.blogs.identity.shared.domain.repository;

import com.blogs.identity.shared.domain.model.AuditLog;

import java.util.List;

public interface AuditLogRepository {
    AuditLog save(AuditLog auditLog);
    List<AuditLog> findRecent(int limit);
}
