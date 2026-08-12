package com.university.cache;

import org.ehcache.Cache;
import org.ehcache.CacheManager;
import org.ehcache.config.builders.CacheManagerBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Ehcache 3 implementation of {@link CacheProvider}.
 * Uses programmatic configuration (no XML) to avoid JAXB dependency issues.
 */
public class EhcacheProvider implements CacheProvider {

    private static final Logger logger = LoggerFactory.getLogger(EhcacheProvider.class);
    private CacheManager cacheManager;

    @Override
    public void init() {
        try {
            // Build the cache manager programmatically – no XML needed
            cacheManager = CacheManagerBuilder.newCacheManagerBuilder().build(true);
            logger.info("Ehcache initialised programmatically (no XML).");
        } catch (Exception e) {
            logger.error("Failed to initialise Ehcache", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public void put(String cacheName, Object key, Object value) {
        Cache<Object, Object> cache = getCache(cacheName);
        if (cache != null) {
            cache.put(key, value);
        } else {
            logger.warn("Cache '{}' not defined – skipping put.", cacheName);
        }
    }

    @Override
    public Object get(String cacheName, Object key) {
        Cache<Object, Object> cache = getCache(cacheName);
        return (cache != null) ? cache.get(key) : null;
    }

    @Override
    public void remove(String cacheName, Object key) {
        Cache<Object, Object> cache = getCache(cacheName);
        if (cache != null) {
            cache.remove(key);
        }
    }

    @Override
    public void clear(String cacheName) {
        Cache<Object, Object> cache = getCache(cacheName);
        if (cache != null) {
            cache.clear();
        }
    }

    @Override
    public void shutdown() {
        if (cacheManager != null) {
            cacheManager.close();
            logger.info("Ehcache shut down.");
        }
    }

    /**
     * Helper to safely retrieve a named cache.
     */
    private Cache<Object, Object> getCache(String cacheName) {
        if (cacheManager == null) {
            logger.warn("CacheManager is not initialised.");
            return null;
        }
        try {
            return cacheManager.getCache(cacheName, Object.class, Object.class);
        } catch (IllegalArgumentException e) {
            logger.warn("Cache '{}' does not exist: {}", cacheName, e.getMessage());
            return null;
        }
    }
}