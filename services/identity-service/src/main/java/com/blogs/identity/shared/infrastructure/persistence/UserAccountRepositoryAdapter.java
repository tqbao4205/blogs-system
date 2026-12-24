package com.blogs.identity.shared.infrastructure.persistence;

import com.blogs.identity.shared.domain.model.AccountStatus;
import com.blogs.identity.shared.domain.model.Email;
import com.blogs.identity.shared.domain.model.UserAccount;
import com.blogs.identity.shared.domain.repository.UserAccountRepository;
import com.blogs.identity.shared.infrastructure.persistence.mapper.UserAccountPersistenceMapper;
import com.blogs.identity.shared.infrastructure.persistence.repository.SpringDataUserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;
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
    public Optional<UserAccount> findBySlug(String slug) {
        return jpaRepository.findBySlug(slug).map(mapper::toDomain);
    }

    @Override
    public boolean existsByEmail(Email email) {
        return jpaRepository.existsByEmail(email.value());
    }

    @Override
    public List<UserAccount> findAll(AccountStatus status, String emailContains, int page, int size) {
        String statusValue = status == null ? "" : status.toDbValue();
        String emailFilter = (emailContains == null || emailContains.isBlank()) ? "" : emailContains.trim();
        return jpaRepository.search(statusValue, emailFilter, PageRequest.of(page, size))
                .getContent()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public long count(AccountStatus status, String emailContains) {
        String statusValue = status == null ? "" : status.toDbValue();
        String emailFilter = (emailContains == null || emailContains.isBlank()) ? "" : emailContains.trim();
        return jpaRepository.search(statusValue, emailFilter, PageRequest.of(0, 1)).getTotalElements();
    }
}
