package com.university.dao;

import com.university.model.PasswordResetToken;
import java.util.Optional;

/**
 * Data Access Object for {@link PasswordResetToken} entities.
 * Manages secure password reset tokens.
 */
public interface PasswordResetTokenDAO {

    /**
     * Inserts a new password reset token (hashed).
     * @param token the token object (contains hash and expiry)
     * @return the generated token ID
     */
    Long insert(PasswordResetToken token);

    /**
     * Finds a token by its ID.
     * @param id the token ID
     * @return an {@link Optional} containing the token
     */
    Optional<PasswordResetToken> findById(Long id);

    /**
     * Finds the most recent unused, non‑expired token for a user.
     * @param userId the user ID
     * @return an {@link Optional} containing the valid token
     */
    Optional<PasswordResetToken> findValidTokenByUserId(Long userId);

    /**
     * Marks a token as used (after successful password reset).
     * @param tokenId the token ID
     * @return true if successful
     */
    boolean markAsUsed(Long tokenId);

    /**
     * Invalidates all existing tokens for a user (e.g., when password is changed manually).
     * @param userId the user ID
     * @return number of tokens invalidated
     */
    int invalidateAllForUser(Long userId);

    /**
     * Deletes expired tokens older than a certain date (cleanup job).
     * @return number of deleted tokens
     */
    int deleteExpiredTokens();
}