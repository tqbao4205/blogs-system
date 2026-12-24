package com.blogs.identity.admin.application.usecase;

import com.blogs.identity.shared.application.query.AdminUserSummary;
import com.blogs.identity.shared.domain.model.AccountStatus;
import com.blogs.identity.shared.domain.model.UserAccount;
import com.blogs.identity.shared.domain.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Use case Admin xem danh sách người dùng có lọc và phân trang. */
@Service
@RequiredArgsConstructor
public class ListAdminUsersUseCase {

    private final UserAccountRepository userAccountRepository;

    @Transactional(readOnly = true)
    public List<AdminUserSummary> execute(AccountStatus status, String emailContains, int page, int size) {
        return userAccountRepository.findAll(status, emailContains, Math.max(page, 0), Math.min(Math.max(size, 1), 100))
                .stream()
                .map(ListAdminUsersUseCase::toSummary)
                .toList();
    }

    static AdminUserSummary toSummary(UserAccount user) {
        return new AdminUserSummary(
                user.getId(), user.getEmail().value(), user.getDisplayName(),
                user.getRole().toKeycloakRole(), user.getStatus().toDbValue(),
                user.isEmailVerified(), user.getLastLoginAt(), user.getCreatedAt()
        );
    }
}
