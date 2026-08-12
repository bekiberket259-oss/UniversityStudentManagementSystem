package com.university.monitoring;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.OperatingSystemMXBean;

/**
 * Provides JVM memory and CPU metrics in a simple format.
 */
public class SystemMetrics {

    private static final Logger logger = LoggerFactory.getLogger(SystemMetrics.class);

    private SystemMetrics() {}

    /**
     * Returns memory usage as a string like "250 MB used of 500 MB (50%)".
     */
    public static String getMemoryUsage() {
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        long used = memoryBean.getHeapMemoryUsage().getUsed();
        long max = memoryBean.getHeapMemoryUsage().getMax();
        if (max <= 0) {
            max = memoryBean.getHeapMemoryUsage().getCommitted();
        }
        double percent = (max > 0) ? (used * 100.0 / max) : 0;
        return String.format("%d MB used of %d MB (%.1f%%)", used / (1024*1024), max / (1024*1024), percent);
    }

    /**
     * Returns CPU load as a percentage string (e.g., "35%").
     */
    public static String getCpuLoad() {
        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
        double load = osBean.getSystemLoadAverage();
        if (load < 0) {
            // Fallback for when load average is not available
            return "N/A";
        }
        // Normalise to 0‑100 based on available processors
        int processors = Runtime.getRuntime().availableProcessors();
        double percent = Math.min(load / processors * 100, 100);
        return String.format("%.1f%%", percent);
    }
}