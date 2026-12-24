package com.blogs.identity.shared.domain.exception;

public class UserAlreadyExistsException extends DomainException {
    public UserAlreadyExistsException(String email) {
        super("User with email already exists: " + email);
    }
}
