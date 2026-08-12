package com.university.service;

/**
 * Provides a simple API for the caching layer.
 * Delegates to {@link com.university.cache.CacheManager}.
 */
public interface CacheService {

    /** Puts an object into the named cache. */
    void put(String cacheName, Object key, Object value);

    /** Retrieves an object from the named cache, or null if not present. */
    Object get(String cacheName, Object key);

    /** Removes an entry from the named cache. */
    void remove(String cacheName, Object key);

    /** Clears all entries in the named cache. */
    void clear(String cacheName);

    /** Invalidates all caches (e.g., after major data changes). */
    void clearAll();
}