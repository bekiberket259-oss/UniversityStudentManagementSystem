package com.university.monitoring;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Central health-check orchestrator.
 * Queries sub‑components and returns a status map.
 */
public class HealthCheckService {

    private static final Logger logger = LoggerFactory.getLogger(HealthCheckService.class);
    private static final HealthCheckService INSTANCE = new HealthCheckService();

    private HealthCheckService() {}

    public static HealthCheckService getInstance() {
        return INSTANCE;
    }

    /**
     * Runs all health checks and returns a map of component → status.
     * Status is "UP" or "DOWN".
     */
    public Map<String, String> checkAll() {
        Map<String, String> status = new LinkedHashMap<>();
        status.put("application", "UP");
        status.put("database", DatabaseHealthCheck.isUp() ? "UP" : "DOWN");
        status.put("cache", CacheHealthCheck.isUp() ? "UP" : "DOWN");
        status.put("rmi", RMIHealthCheck.isUp() ? "UP" : "DOWN");
        status.put("memory", SystemMetrics.getMemoryUsage());
        logger.debug("Health status: {}", status);
        return status;
    }
}