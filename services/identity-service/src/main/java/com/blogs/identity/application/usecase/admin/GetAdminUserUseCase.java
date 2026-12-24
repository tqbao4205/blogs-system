package com.blogs.identity.application.usecase.admin;

import com.blogs.identity.application.query.AdminUserSummary;
import com.blogs.identity.domain.exception.UserNotFoundException;
import com.blogs.identity.domain.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** Use case Admin xem chi tiết một người dùng theo userId. */
@Service
@RequiredArgsConstructor
public class GetAdminUserUseCase {

    private final UserAccountRepository userAccountRepository;

    @Transactional(readOnly = true)
    public AdminUserSummary execute(UUID userId) {
        return userAccountRepository.findById(userId)
                .map(ListAdminUsersUseCase::toSummary)
                .orElseThrow(() -> new UserNotFoundException(userId.toString()));
    }
}
