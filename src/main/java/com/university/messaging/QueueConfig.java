package com.university.messaging;

import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Defines queue names, capacities, and provides access to shared queue instances.
 * On first access, all queues are initialized with default capacities.
 */
public class QueueConfig {

    // Queue name constants – used everywhere to avoid typos
    public static final String EMAIL_QUEUE   = "email.queue";
    public static final String REPORT_QUEUE  = "report.queue";
    public static final String BACKUP_QUEUE  = "backup.queue";
    public static final String AUDIT_QUEUE   = "audit.queue";

    // Default capacities (can be overridden via system properties)
    private static final int DEFAULT_CAPACITY = 1000;

    private static final Map<String, BlockingQueue<Object>> queues = new ConcurrentHashMap<>();
    private static volatile boolean initialized = false;

    static {
        init();
    }

    private QueueConfig() {}

    private static synchronized void init() {
        if (initialized) return;
        createQueue(EMAIL_QUEUE);
        createQueue(REPORT_QUEUE);
        createQueue(BACKUP_QUEUE);
        createQueue(AUDIT_QUEUE);
        initialized = true;
    }

    private static void createQueue(String name) {
        queues.put(name, new LinkedBlockingQueue<>(DEFAULT_CAPACITY));
    }

    /**
     * Returns the blocking queue for the given name.
     * @throws IllegalArgumentException if the queue name is unknown.
     */
    public static BlockingQueue<Object> getQueue(String name) {
        BlockingQueue<Object> q = queues.get(name);
        if (q == null) {
            throw new IllegalArgumentException("Unknown queue: " + name);
        }
        return q;
    }
}