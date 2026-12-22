package com.blogs.identity.infrastructure.persistence;

import com.blogs.identity.domain.model.AuditLog;
import com.blogs.identity.domain.repository.AuditLogRepository;
import com.blogs.identity.infrastructure.persistence.mapper.UserAccountPersistenceMapper;
import com.blogs.identity.infrastructure.persistence.repository.SpringDataAuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuditLogRepositoryAdapter implements AuditLogRepository {

    private final SpringDataAuditLogRepository jpaRepository;
    private final UserAccountPersistenceMapper mapper;

    @Override
    public AuditLog save(AuditLog auditLog) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(auditLog)));
    }
}
