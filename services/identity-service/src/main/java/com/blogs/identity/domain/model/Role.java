package com.blogs.identity.domain.model;

public enum Role {
    MEMBER,
    ADMIN;

    public String toKeycloakRole() {
        return name().toLowerCase();
    }

    public static Role fromDbValue(String value) {
        return Role.valueOf(value.toUpperCase());
    }
}
