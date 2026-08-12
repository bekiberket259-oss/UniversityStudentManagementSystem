package com.university.dao;

import com.university.model.User;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for the {@link User} entity.
 * Provides methods for user management, authentication, and security tracking.
 */
public interface UserDAO {

    /**
     * Inserts a new user into the database.
     * @param user the user to insert (id will be ignored / auto‑generated)
     * @return the generated user ID
     */
    Long insert(User user);

    /**
     * Finds a user by their primary key.
     * @param id the user ID
     * @return an {@link Optional} containing the user if found
     */
    Optional<User> findById(Long id);

    /**
     * Finds a user by their unique username.
     * @param username the username
     * @return an {@link Optional} containing the user if found
     */
    Optional<User> findByUsername(String username);

    /**
     * Finds a user by their email address.
     * @param email the email
     * @return an {@link Optional} containing the user if found
     */
    Optional<User> findByEmail(String email);

    /**
     * Retrieves all non‑deleted users with pagination.
     * @param page the page number (1‑based)
     * @param pageSize the number of records per page
     * @return a list of users for the requested page
     */
    List<User> findAll(int page, int pageSize);

    /**
     * Returns the total count of non‑deleted users.
     * @return total user count
     */
    int countAll();

    /**
     * Updates an existing user. The user ID must be set.
     * @param user the user with updated fields
     * @return true if the update was successful
     */
    boolean update(User user);

    /**
     * Updates the password hash for a specific user.
     * @param userId the user ID
     * @param newPasswordHash the new BCrypt hash
     * @return true if successful
     */
    boolean updatePassword(Long userId, String newPasswordHash);

    /**
     * Records a failed login attempt and locks the account if the threshold is exceeded.
     * @param userId the user ID
     * @param maxAttempts maximum allowed attempts before locking
     * @return true if the account is now locked, false otherwise
     */
    boolean recordFailedLogin(Long userId, int maxAttempts);

    /**
     * Resets the failed login counter and unlocks the account if needed.
     * @param userId the user ID
     */
    void resetFailedLogins(Long userId);

    /**
     * Updates the last login timestamp.
     * @param userId the user ID
     */
    void updateLastLogin(Long userId);

    /**
     * Soft‑deletes a user by setting the deleted flag and timestamp.
     * @param userId the user ID
     * @param deletedBy the ID of the admin/registrar performing the deletion
     * @return true if successful
     */
    boolean softDelete(Long userId, Long deletedBy);

    /**
     * Permanently removes a user (hard delete – use with caution).
     * @param userId the user ID
     * @return true if deleted
     */
    boolean hardDelete(Long userId);

    /**
     * Retrieves users by role (e.g., ADMIN, INSTRUCTOR).
     * @param role the role name
     * @return list of users with the given role
     */
    List<User> findByRole(String role);

    /**
     * Searches users by username or email (like pattern).
     * @param keyword search keyword
     * @param page page number
     * @param pageSize page size
     * @return matching users
     */
    List<User> search(String keyword, int page, int pageSize);
   // In com.university.dao.UserDAO
boolean existsById(Long id);
void disableTwoFactor(Long userId);
}