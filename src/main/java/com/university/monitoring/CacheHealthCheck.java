package com.university.monitoring;

import com.university.cache.CacheManager;

/**
 * Checks whether the cache layer is initialised.
 */
public class CacheHealthCheck {

    private CacheHealthCheck() {}

    public static boolean isUp() {
        return CacheManager.isInitialized();
    }
}