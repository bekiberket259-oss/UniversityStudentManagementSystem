package com.university.service;

import com.university.model.User;
import java.util.List;

public interface UserService {

    User authenticate(String username, String password);

    boolean isAccountLocked(String username);

    void recordFailedAttempt(String username);

    void resetFailedAttempts(Long userId);

    void lockAccount(Long userId);

    void unlockAccount(Long userId);

    /** Change password after verifying current one. Returns true on success. */
    boolean changePassword(Long userId, String currentPassword, String newPassword);

    User getUserById(Long userId);

    List<User> getAllUsers(int page, int pageSize);

    long countAll();

    Long createUser(User user);

    void updateUser(User user);

    void deleteUser(Long userId, Long deletedBy);

    List<User> searchUsers(String keyword, int page, int pageSize);

    boolean verify2FASetup(Long userId, String code);

    void enable2FA(Long userId, String secret);
User getUserByUsername(String username);
    /**
     * Disable 2FA after verifying the current password and (optionally) a TOTP code.
     * @param currentPassword the user's current password
     * @param totpCode        a valid TOTP code (can be null if the user cannot access authenticator)
     * @throws IllegalArgumentException if the password is incorrect or other rules are violated
     */
    void disable2FA(Long userId, String currentPassword, String totpCode)
            throws IllegalArgumentException;
}