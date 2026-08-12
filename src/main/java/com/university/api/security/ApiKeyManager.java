package com.university.api.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages API keys for external client authentication.
 * Keys are stored in memory for simplicity; in production, persist in database.
 */
public class ApiKeyManager {

    private static final Logger logger = LoggerFactory.getLogger(ApiKeyManager.class);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    // In-memory store: apiKey -> clientName (could be expanded to ClientInfo)
    private static final Map<String, String> VALID_API_KEYS = new ConcurrentHashMap<>();

    static {
        // Add a default admin API key for testing (replace with DB-loaded keys in production)
        VALID_API_KEYS.put("univ-api-key-2026-secure", "AdminClient");
        logger.info("Loaded {} API keys.", VALID_API_KEYS.size());
    }

    /**
     * Generates a new cryptographically secure API key.
     *
     * @return a Base64-encoded random key string.
     */
    public static String generateApiKey() {
        byte[] randomBytes = new byte[32];
        SECURE_RANDOM.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    /**
     * Validates whether the provided API key is recognised and active.
     *
     * @param apiKey the key to validate
     * @return true if valid
     */
    public static boolean isValidApiKey(String apiKey) {
        return apiKey != null && VALID_API_KEYS.containsKey(apiKey);
    }

    /**
     * Retrieves the client name associated with a valid API key.
     */
    public static String getClientName(String apiKey) {
        return VALID_API_KEYS.get(apiKey);
    }

    /**
     * Adds a new API key to the trusted store (for admin use).
     *
     * @param apiKey     the key to add
     * @param clientName associated client description
     */
    public static void addApiKey(String apiKey, String clientName) {
        VALID_API_KEYS.put(apiKey, clientName);
        logger.info("Added API key for client '{}'", clientName);
    }

    /**
     * Revokes an API key.
     *
     * @param apiKey the key to remove
     */
    public static void revokeApiKey(String apiKey) {
        String client = VALID_API_KEYS.remove(apiKey);
        if (client != null) {
            logger.info("Revoked API key for client '{}'", client);
        }
    }
}