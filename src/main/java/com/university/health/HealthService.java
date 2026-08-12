package com.university.health;

import com.university.cache.CacheManager;
import com.university.database.DBConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Provides basic health checks for system components.
 */
public class HealthService {

    private static final Logger logger = LoggerFactory.getLogger(HealthService.class);
    private static final HealthService INSTANCE = new HealthService();

    public static HealthService getInstance() { return INSTANCE; }

    public Map<String, String> checkAll() {
        Map<String, String> status = new LinkedHashMap<>();
        status.put("application", "UP");
        status.put("database", checkDatabase() ? "UP" : "DOWN");
        status.put("cache", checkCache() ? "UP" : "DOWN");
        // Add more checks as needed
        logger.info("Health status: {}", status);
        return status;
    }

    private boolean checkDatabase() {
        try {
            DBConnection.getConnection().close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean checkCache() {
        // Simple check – if CacheManager is initialized, consider it UP.
        // More thorough: try put/get.
        return CacheManager.isInitialized();  // you can add such method to CacheManager
    }
}