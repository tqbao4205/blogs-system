package com.blogs.identity.admin.application.usecase;

import com.blogs.identity.shared.application.query.AdminUserSummary;
import com.blogs.identity.shared.domain.exception.UserNotFoundException;
import com.blogs.identity.shared.domain.repository.UserAccountRepository;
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
