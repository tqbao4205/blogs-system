package com.blogs.identity.domain.repository;

import com.blogs.identity.domain.model.AuditLog;

public interface AuditLogRepository {
    AuditLog save(AuditLog auditLog);
}
