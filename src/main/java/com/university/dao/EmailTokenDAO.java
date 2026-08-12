package com.university.dao;

import com.university.model.EmailToken;
import java.util.Optional;

/**
 * Data Access Object for {@link EmailToken} entities.
 * Manages email verification and other email‑based tokens.
 */
public interface EmailTokenDAO {

    /**
     * Inserts a new email token (with its hash).
     * @param token the token to insert
     * @return the generated token ID
     */
    Long insert(EmailToken token);

    /**
     * Finds a token by its primary key.
     * @param id the token ID
     * @return an {@link Optional} containing the token
     */
    Optional<EmailToken> findById(Long id);

    /**
     * Finds the most recent, unused, non‑expired token of a specific type for a user.
     * @param userId the user ID
     * @param type the token type (VERIFICATION, PASSWORD_RESET, etc.)
     * @return an {@link Optional} containing the valid token
     */
    Optional<EmailToken> findValidToken(Long userId, EmailToken.TokenType type);

    /**
     * Marks a token as used.
     * @param tokenId the token ID
     * @return true if successful
     */
    boolean markAsUsed(Long tokenId);

    /**
     * Invalidates all outstanding tokens of a given type for a user
     * (e.g., when a new verification email is sent).
     * @param userId the user ID
     * @param type the token type
     * @return number of tokens invalidated
     */
    int invalidateTokens(Long userId, EmailToken.TokenType type);

    /**
     * Deletes all expired tokens (cleanup).
     * @return number of deleted tokens
     */
    int deleteExpiredTokens();
}