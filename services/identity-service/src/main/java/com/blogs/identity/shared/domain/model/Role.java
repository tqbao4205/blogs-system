package com.blogs.identity.shared.domain.model;

import java.util.EnumSet;
import java.util.Set;

public enum Role {
    MEMBER(Set.of(
            Permission.PROFILE_WRITE,
            Permission.BOOKMARK_WRITE,
            Permission.COMMENT_WRITE,
            Permission.COMMENT_REPORT
    )),
    ADMIN(EnumSet.allOf(Permission.class));

    private final Set<Permission> permissions;

    Role(Set<Permission> permissions) {
        this.permissions = Set.copyOf(permissions);
    }

    public Set<Permission> getPermissions() {
        return permissions;
    }

    public boolean hasPermission(Permission permission) {
        return permissions.contains(permission);
    }

    public String toKeycloakRole() {
        return name().toLowerCase();
    }

    public static Role fromDbValue(String value) {
        return Role.valueOf(value.toUpperCase());
    }
}
