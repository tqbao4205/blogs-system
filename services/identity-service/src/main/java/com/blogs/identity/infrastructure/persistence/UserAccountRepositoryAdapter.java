package com.blogs.identity.infrastructure.persistence;

import com.blogs.identity.domain.model.Email;
import com.blogs.identity.domain.model.UserAccount;
import com.blogs.identity.domain.repository.UserAccountRepository;
import com.blogs.identity.infrastructure.persistence.mapper.UserAccountPersistenceMapper;
import com.blogs.identity.infrastructure.persistence.repository.SpringDataUserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UserAccountRepositoryAdapter implements UserAccountRepository {

    private final SpringDataUserAccountRepository jpaRepository;
    private final UserAccountPersistenceMapper mapper;

    @Override
    public UserAccount save(UserAccount userAccount) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(userAccount)));
    }

    @Override
    public Optional<UserAccount> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<UserAccount> findByEmail(Email email) {
        return jpaRepository.findByEmail(email.value()).map(mapper::toDomain);
    }

    @Override
    public boolean existsByEmail(Email email) {
        return jpaRepository.existsByEmail(email.value());
    }
}
