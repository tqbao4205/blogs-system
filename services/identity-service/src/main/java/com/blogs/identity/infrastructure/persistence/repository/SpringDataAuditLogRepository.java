package com.blogs.identity.infrastructure.persistence.repository;

import com.blogs.identity.infrastructure.persistence.entity.AuditLogJpaEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataAuditLogRepository extends JpaRepository<AuditLogJpaEntity, UUID> {
    List<AuditLogJpaEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
