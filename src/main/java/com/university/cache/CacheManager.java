package com.university.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Central manager for application caches.
 * Holds a reference to the current {@link CacheProvider} and exposes a simple get/put/remove API.
 */
public class CacheManager {

    private static final Logger logger = LoggerFactory.getLogger(CacheManager.class);
    private static CacheProvider provider;
    private static final AtomicBoolean initialized = new AtomicBoolean(false);

    private CacheManager() {}

    /**
     * Initialises the caching layer. Must be called once at application startup.
     *
     * @param cacheProvider the underlying cache implementation (e.g., {@link EhcacheProvider})
     */
    public static synchronized void init(CacheProvider cacheProvider) {
        if (initialized.get()) {
            logger.warn("CacheManager already initialised. Shutting down old provider.");
            provider.shutdown();
        }
        provider = cacheProvider;
        provider.init();
        initialized.set(true);
        logger.info("CacheManager initialised with provider: {}", provider.getClass().getSimpleName());
    }

    public static boolean isInitialized() {
        return initialized.get();
    }

    public static void put(String cacheName, Object key, Object value) {
        if (provider == null) return;
        provider.put(cacheName, key, value);
    }

    public static Object get(String cacheName, Object key) {
        if (provider == null) return null;
        return provider.get(cacheName, key);
    }

    public static void remove(String cacheName, Object key) {
        if (provider == null) return;
        provider.remove(cacheName, key);
    }

    public static void clear(String cacheName) {
        if (provider == null) return;
        provider.clear(cacheName);
    }

    public static void shutdown() {
        if (provider != null) {
            provider.shutdown();
            provider = null;
            initialized.set(false);
        }
    }
}