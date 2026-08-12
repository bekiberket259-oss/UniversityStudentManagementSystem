package com.university.security;

import at.favre.lib.crypto.bcrypt.BCrypt;

public final class PasswordHasher {

    private static final int BCRYPT_COST = 12;

    private PasswordHasher() {
        // Utility class
    }


    /**
     * Generate BCrypt password hash.
     */
    public static String hash(String plainPassword) {

        if (plainPassword == null || plainPassword.isBlank()) {
            throw new IllegalArgumentException(
                    "Password must not be blank"
            );
        }

        return BCrypt.withDefaults()
                .hashToString(
                        BCRYPT_COST,
                        plainPassword.toCharArray()
                );
    }


    /**
     * Verify password against stored BCrypt hash.
     */
    public static boolean verify(
            String plainPassword,
            String hashedPassword
    ) {

        if (plainPassword == null || hashedPassword == null) {
            return false;
        }


        return BCrypt.verifyer()
                .verify(
                        plainPassword.toCharArray(),
                        hashedPassword
                )
                .verified;
    }
}