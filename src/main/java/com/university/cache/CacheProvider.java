package com.university.cache;

/**
 * Abstraction for a cache backend (Ehcache, Redis, Hazelcast, etc.).
 */
public interface CacheProvider {
    void init();
    void put(String cacheName, Object key, Object value);
    Object get(String cacheName, Object key);
    void remove(String cacheName, Object key);
    void clear(String cacheName);
    void shutdown();
}