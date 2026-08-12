package com.university.api.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Validates stateless tokens (similar to JWT, simplified for the API layer).
 * In production, use a proper library like io.jsonwebtoken.
 */
public class TokenValidator {

    private static final Logger logger = LoggerFactory.getLogger(TokenValidator.class);
    private static final String SECRET = "UnivUSMS-SuperSecret-ChangeMeInProduction!";

    // Store for revoked tokens (in-memory; in production use a DB/cache)
    private static final Map<String, Boolean> REVOKED_TOKENS = new ConcurrentHashMap<>();

    /**
     * Generates a simple signed token for the given subject (e.g., user ID).
     * Format: base64(subject:expiry:hash)
     */
    public static String generateToken(String subject, long expiryMillis) {
        long expiry = System.currentTimeMillis() + expiryMillis;
        String payload = subject + ":" + expiry;
        String hash = sha256(payload + SECRET);
        String token = payload + ":" + hash;
        return Base64.getUrlEncoder().withoutPadding().encodeToString(token.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Validates a token and returns the subject if valid.
     *
     * @param token the encoded token
     * @return the subject (user ID) if valid, otherwise null
     */
    public static String validateToken(String token) {
        if (token == null || token.isEmpty()) return null;
        try {
            String decoded = new String(Base64.getUrlDecoder().decode(token), StandardCharsets.UTF_8);
            String[] parts = decoded.split(":");
            if (parts.length != 3) return null;
            String subject = parts[0];
            long expiry = Long.parseLong(parts[1]);
            String receivedHash = parts[2];

            // Check expiry
            if (System.currentTimeMillis() > expiry) {
                logger.debug("Token expired for subject: {}", subject);
                return null;
            }

            // Check revocation
            if (REVOKED_TOKENS.containsKey(receivedHash)) {
                logger.debug("Token revoked: {}", receivedHash);
                return null;
            }

            // Verify signature
            String payload = subject + ":" + expiry;
            String expectedHash = sha256(payload + SECRET);
            if (expectedHash.equals(receivedHash)) {
                return subject;
            }
        } catch (Exception e) {
            logger.warn("Token validation failed: {}", e.getMessage());
        }
        return null;
    }

    /**
     * Revokes a token (by its hash portion) so it cannot be used again.
     */
    public static void revokeToken(String token) {
        if (token == null) return;
        try {
            String decoded = new String(Base64.getUrlDecoder().decode(token), StandardCharsets.UTF_8);
            String[] parts = decoded.split(":");
            if (parts.length == 3) {
                REVOKED_TOKENS.put(parts[2], true);
                logger.debug("Token hash revoked: {}", parts[2]);
            }
        } catch (Exception e) {
            logger.warn("Failed to revoke token", e);
        }
    }

    private static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}