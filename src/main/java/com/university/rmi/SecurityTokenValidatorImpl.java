package com.university.rmi;

/**
 * Simple shared‑secret token validator.
 * Replace with JWT / OAuth2 for production.
 */
public class SecurityTokenValidatorImpl implements SecurityTokenValidator {

    private static final String VALID_TOKEN = "shared-secret-university-2026";

    @Override
    public boolean isValid(String token) {
        return VALID_TOKEN.equals(token);
    }
}