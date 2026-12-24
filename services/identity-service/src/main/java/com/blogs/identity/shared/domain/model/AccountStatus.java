package com.blogs.identity.shared.domain.model;

public enum AccountStatus {
    ACTIVE,
    SUSPENDED;

    public String toDbValue() {
        return name().toLowerCase();
    }

    public static AccountStatus fromDbValue(String value) {
        return AccountStatus.valueOf(value.toUpperCase());
    }
}
