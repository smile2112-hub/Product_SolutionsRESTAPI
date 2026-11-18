package com.zest.zest.exception;

public class DuplicateUserException extends RuntimeException {
    public DuplicateUserException(String username) {
        super("User already exists with username: " + username);
    }
}
