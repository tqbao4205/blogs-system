package com.blogs.identity.domain.exception;

public class UserAlreadyExistsException extends DomainException {
    public UserAlreadyExistsException(String email) {
        super("User with email already exists: " + email);
    }
}
