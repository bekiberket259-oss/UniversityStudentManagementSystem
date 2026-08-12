package com.university.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Placeholder for a Redis-based cache provider.
 * When Redis is integrated, this class will implement {@link CacheProvider}
 * using a Redis client (e.g., Jedis, Lettuce).
 */
public class RedisProvider implements CacheProvider {

    private static final Logger logger = LoggerFactory.getLogger(RedisProvider.class);

    @Override
    public void init() {
        logger.info("Redis cache provider not yet configured. No caching will occur.");
    }

    @Override
    public void put(String cacheName, Object key, Object value) {
        logger.debug("Redis put: {} -> {}", key, value);
    }

    @Override
    public Object get(String cacheName, Object key) {
        logger.debug("Redis get: {}", key);
        return null;
    }

    @Override
    public void remove(String cacheName, Object key) {
        logger.debug("Redis remove: {}", key);
    }

    @Override
    public void clear(String cacheName) {
        logger.debug("Redis clear: {}", cacheName);
    }

    @Override
    public void shutdown() {
        logger.info("Redis cache provider shut down (no-op).");
    }
}