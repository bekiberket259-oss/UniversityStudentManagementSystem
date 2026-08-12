package com.university.service.impl;

import com.university.dao.UserDAO;
import com.university.dao.impl.UserDAOImpl;
import com.university.model.User;
import com.university.service.UserService;
import com.university.util.TOTPUtil;
import org.mindrot.jbcrypt.BCrypt;

import java.util.List;
import java.util.Optional;

public class UserServiceImpl implements UserService {

    private final UserDAO userDAO = new UserDAOImpl();

    @Override
    public User authenticate(String username, String password) {
        // Implement proper authentication if needed
        return null;
    }

    @Override
    public boolean isAccountLocked(String username) {
        return false;
    }

    @Override
    public void recordFailedAttempt(String username) {
        // Not implemented
    }

    @Override
    public void resetFailedAttempts(Long userId) {
        // Not implemented
    }

    @Override
    public void lockAccount(Long userId) {
        // Not implemented
    }

    @Override
    public void unlockAccount(Long userId) {
        // Not implemented
    }

    @Override
    public boolean changePassword(Long userId, String currentPassword, String newPassword) {
        User user = userDAO.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!BCrypt.checkpw(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }

        if (BCrypt.checkpw(newPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("New password must be different from current.");
        }

        String newHash = BCrypt.hashpw(newPassword, BCrypt.gensalt(12));
        userDAO.updatePassword(userId, newHash);

        return true;
    }

    @Override
    public User getUserById(Long userId) {
        return userDAO.findById(userId).orElse(null);
    }

    @Override
    public List<User> getAllUsers(int page, int pageSize) {
        return userDAO.findAll(page, pageSize);
    }

    @Override
    public long countAll() {
        return userDAO.countAll();
    }

    @Override
    public Long createUser(User user) {
        return userDAO.insert(user);
    }

    @Override
    public void updateUser(User user) {
        userDAO.update(user);
    }

    @Override
    public void deleteUser(Long userId, Long deletedBy) {
        userDAO.softDelete(userId, deletedBy);
    }

    @Override
    public List<User> searchUsers(String keyword, int page, int pageSize) {
        return userDAO.search(keyword, page, pageSize);
    }

    @Override
    public boolean verify2FASetup(Long userId, String code) {
        // Not fully implemented
        return false;
    }

    @Override
  
public void enable2FA(Long userId, String secret) {
    User user = userDAO.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
    user.setTotpSecret(secret);
    user.setTotpEnabled(true);
    userDAO.update(user);   // uses the existing update method, which updates all fields including totp_secret and totp_enabled

    }
    @Override
public User getUserByUsername(String username) {
    Optional<User> opt = userDAO.findByUsername(username);
    return opt.orElse(null);
}

    @Override
    public void disable2FA(Long userId, String currentPassword, String totpCode)
            throws IllegalArgumentException {

        User user = userDAO.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Verify current password
        if (!BCrypt.checkpw(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }

        // Optionally verify TOTP if provided (for extra security)
        if (totpCode != null && !totpCode.isBlank()) {
            if (user.getTotpSecret() == null) {
                throw new IllegalArgumentException("2FA is not configured.");
            }
            if (!TOTPUtil.validateCode(user.getTotpSecret(), totpCode)) {
                throw new IllegalArgumentException("Invalid authenticator code.");
            }
        }

        // Disable 2FA in the database
        userDAO.disableTwoFactor(userId);
    }
}