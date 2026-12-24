package com.blogs.identity.shared.domain.model;

import java.util.Objects;

public record Email(String value) {
    public Email {
        Objects.requireNonNull(value, "Email must not be null");
        value = value.trim().toLowerCase();
        if (value.isBlank()) {
            throw new IllegalArgumentException("Email must not be blank");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
