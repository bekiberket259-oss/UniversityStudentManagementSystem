package com.university.monitoring;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Provides consolidated application metrics (memory, CPU, request counts, etc.).
 */
public class MetricsService {

    private static final Logger logger = LoggerFactory.getLogger(MetricsService.class);
    private static final MetricsService INSTANCE = new MetricsService();

    private MetricsService() {}

    public static MetricsService getInstance() {
        return INSTANCE;
    }

    /**
     * Returns a map of key metrics suitable for a monitoring dashboard.
     */
    public Map<String, Object> getMetrics() {
        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("activeRequests", PerformanceMonitor.getRequestCount());
        metrics.put("memory", SystemMetrics.getMemoryUsage());
        metrics.put("cpuLoad", SystemMetrics.getCpuLoad());
        metrics.put("database", DatabaseHealthCheck.isUp());
        metrics.put("cache", CacheHealthCheck.isUp());
        metrics.put("rmi", RMIHealthCheck.isUp());
        return metrics;
    }

    /**
     * Quick human‑readable summary for logs.
     */
    public String getSummary() {
        return String.format("DB=%s | Cache=%s | RMI=%s | Requests=%d | Mem=%s",
                DatabaseHealthCheck.isUp() ? "UP" : "DOWN",
                CacheHealthCheck.isUp() ? "UP" : "DOWN",
                RMIHealthCheck.isUp() ? "UP" : "DOWN",
                PerformanceMonitor.getRequestCount(),
                SystemMetrics.getMemoryUsage());
    }

    /**
     * Returns a simple JSON‑like string of all metrics (for quick debugging).
     */
    public String toJsonString() {
        Map<String, Object> m = getMetrics();
        StringBuilder sb = new StringBuilder("{");
        for (Map.Entry<String, Object> entry : m.entrySet()) {
            sb.append("\"").append(entry.getKey()).append("\":");
            if (entry.getValue() instanceof String) {
                sb.append("\"").append(entry.getValue()).append("\"");
            } else {
                sb.append(entry.getValue());
            }
            sb.append(",");
        }
        if (sb.charAt(sb.length() - 1) == ',') {
            sb.setLength(sb.length() - 1); // remove trailing comma
        }
        sb.append("}");
        return sb.toString();
    }
}