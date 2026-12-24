package com.blogs.identity.shared.domain.repository;

import com.blogs.identity.shared.domain.model.AccountStatus;
import com.blogs.identity.shared.domain.model.Email;
import com.blogs.identity.shared.domain.model.UserAccount;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserAccountRepository {
    UserAccount save(UserAccount userAccount);
    Optional<UserAccount> findById(UUID id);
    Optional<UserAccount> findByEmail(Email email);
    Optional<UserAccount> findBySlug(String slug);
    boolean existsByEmail(Email email);
    List<UserAccount> findAll(AccountStatus status, String emailContains, int page, int size);
    long count(AccountStatus status, String emailContains);
}
