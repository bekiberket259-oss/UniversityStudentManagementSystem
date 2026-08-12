package com.university.security.password;

/**
 * Thrown when a password fails validation.
 */
public class PasswordValidationException extends RuntimeException {
    public PasswordValidationException(String message) {
        super(message);
    }
}