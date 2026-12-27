package com.blogs.blog.settings.interfaces.rest.dto;

import com.blogs.blog.settings.domain.model.NavigationItem;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateNavigationRequest(
        @NotNull @Size(max = 10) List<NavigationItem> primaryNavigation,
        @NotNull @Size(max = 12) List<NavigationItem> secondaryNavigation
) {
}
