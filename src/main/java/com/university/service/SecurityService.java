package com.university.service;

import com.university.model.User;

/**
 * Central security service for authentication, password policies, and token management.
 */
public interface SecurityService {

    /** Authenticates a user and returns the User object, or null if failed. */
    User authenticate(String username, String password);

    /** Checks if an account is locked. */
    boolean isAccountLocked(String username);

    /** Records a failed login attempt, possibly locking the account. */
    void recordFailedAttempt(String username);

    /** Resets the failed login counter and unlocks the account. */
    void resetFailedAttempts(Long userId);

    /** Changes a user's password after verifying the current one. */
    boolean changePassword(Long userId, String currentPassword, String newPassword);

    /** Generates a secure password‑reset token for the given user. */
    String generatePasswordResetToken(User user);

    /** Validates a password‑reset token and returns the associated user. */
    User validatePasswordResetToken(String token);

    /** Generates a 2FA secret for a user. */
    String generateTwoFactorSecret(User user);

    /** Enables 2FA for the user after verifying a test code. */
    boolean enableTwoFactor(User user, String testCode);

    /** Disables 2FA for the user. */
    void disableTwoFactor(User user);

    /** Checks if a user's account is locked. */
    boolean isUserLocked(Long userId);

    /** Locks a user account. */
    void lockAccount(Long userId);

    /** Unlocks a user account. */
    void unlockAccount(Long userId);
}