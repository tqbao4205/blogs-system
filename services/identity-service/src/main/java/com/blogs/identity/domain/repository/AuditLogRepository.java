package com.blogs.identity.domain.repository;

import com.blogs.identity.domain.model.AuditLog;

import java.util.List;

public interface AuditLogRepository {
    AuditLog save(AuditLog auditLog);
    List<AuditLog> findRecent(int limit);
}
