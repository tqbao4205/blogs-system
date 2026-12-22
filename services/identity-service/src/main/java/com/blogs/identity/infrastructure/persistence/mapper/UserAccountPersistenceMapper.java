package com.blogs.identity.infrastructure.persistence.mapper;

import com.blogs.identity.domain.model.AccountStatus;
import com.blogs.identity.domain.model.AuditLog;
import com.blogs.identity.domain.model.Email;
import com.blogs.identity.domain.model.Role;
import com.blogs.identity.domain.model.UserAccount;
import com.blogs.identity.infrastructure.persistence.entity.AuditLogJpaEntity;
import com.blogs.identity.infrastructure.persistence.entity.UserAccountJpaEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserAccountPersistenceMapper {

    @Mapping(target = "email", expression = "java(user.getEmail().value())")
    @Mapping(target = "role", expression = "java(user.getRole().toKeycloakRole())")
    @Mapping(target = "status", expression = "java(user.getStatus().toDbValue())")
    UserAccountJpaEntity toEntity(UserAccount user);

    @Mapping(target = "email", expression = "java(new Email(entity.getEmail()))")
    @Mapping(target = "role", expression = "java(Role.fromDbValue(entity.getRole()))")
    @Mapping(target = "status", expression = "java(AccountStatus.fromDbValue(entity.getStatus()))")
    UserAccount toDomain(UserAccountJpaEntity entity);

    AuditLogJpaEntity toEntity(AuditLog auditLog);

    AuditLog toDomain(AuditLogJpaEntity entity);
}
