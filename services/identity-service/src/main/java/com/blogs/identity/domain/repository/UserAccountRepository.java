package com.blogs.identity.domain.repository;

import com.blogs.identity.domain.model.Email;
import com.blogs.identity.domain.model.UserAccount;

import java.util.Optional;
import java.util.UUID;

public interface UserAccountRepository {
    UserAccount save(UserAccount userAccount);
    Optional<UserAccount> findById(UUID id);
    Optional<UserAccount> findByEmail(Email email);
    boolean existsByEmail(Email email);
}
