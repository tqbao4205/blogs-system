package com.blogs.identity.shared.infrastructure.persistence;

import com.blogs.identity.shared.domain.model.AuditLog;
import com.blogs.identity.shared.domain.repository.AuditLogRepository;
import com.blogs.identity.shared.infrastructure.persistence.mapper.UserAccountPersistenceMapper;
import com.blogs.identity.shared.infrastructure.persistence.repository.SpringDataAuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class AuditLogRepositoryAdapter implements AuditLogRepository {

    private final SpringDataAuditLogRepository jpaRepository;
    private final UserAccountPersistenceMapper mapper;

    @Override
    public AuditLog save(AuditLog auditLog) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(auditLog)));
    }

    @Override
    public List<AuditLog> findRecent(int limit) {
        return jpaRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, Math.min(Math.max(limit, 1), 100)))
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}
