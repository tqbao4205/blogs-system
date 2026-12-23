package com.blogs.blog.pages.domain;

import com.blogs.blog.shared.domain.exception.DomainException;

public class PageNotFoundException extends DomainException {

    public PageNotFoundException(String identifier) {
        super("Page not found: " + identifier);
    }
}
