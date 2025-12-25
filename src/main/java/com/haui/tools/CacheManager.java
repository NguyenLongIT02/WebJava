package com.haui.tools;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple in-memory cache manager for dashboard statistics
 * Implements TTL (Time To Live) for cache entries
 * This is a performance optimization feature for the dashboard
 */
public class CacheManager {

    private static final Map<String, CacheEntry> cache = new ConcurrentHashMap<>();

    /**
     * Get cached value by key
     * 
     * @param key Cache key
     * @return Cached value or null if not found or expired
     */
    public static Object get(String key) {
        CacheEntry entry = cache.get(key);
        if (entry != null && !entry.isExpired()) {
            System.out.println("[CACHE HIT] Key: " + key);
            return entry.getValue();
        }
        if (entry != null && entry.isExpired()) {
            System.out.println("[CACHE EXPIRED] Key: " + key);
            cache.remove(key);
        } else {
            System.out.println("[CACHE MISS] Key: " + key);
        }
        return null;
    }

    /**
     * Put value into cache with TTL
     * 
     * @param key        Cache key
     * @param value      Value to cache
     * @param ttlSeconds Time to live in seconds
     */
    public static void put(String key, Object value, long ttlSeconds) {
        cache.put(key, new CacheEntry(value, ttlSeconds));
        System.out.println("[CACHE PUT] Key: " + key + ", TTL: " + ttlSeconds + "s");
    }

    /**
     * Clear all cache entries
     */
    public static void clear() {
        cache.clear();
        System.out.println("[CACHE CLEARED] All entries removed");
    }

    /**
     * Remove specific cache entry
     * 
     * @param key Cache key to remove
     */
    public static void remove(String key) {
        cache.remove(key);
        System.out.println("[CACHE REMOVED] Key: " + key);
    }

    /**
     * Get cache statistics
     * 
     * @return Map with cache stats
     */
    public static Map<String, Object> getStats() {
        Map<String, Object> stats = new ConcurrentHashMap<>();
        stats.put("totalEntries", cache.size());
        stats.put("keys", cache.keySet());
        return stats;
    }

    /**
     * Inner class to represent a cache entry with expiration
     */
    private static class CacheEntry {
        private final Object value;
        private final long expirationTime;

        public CacheEntry(Object value, long ttlSeconds) {
            this.value = value;
            this.expirationTime = System.currentTimeMillis() + (ttlSeconds * 1000);
        }

        public Object getValue() {
            return value;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() > expirationTime;
        }
    }
}
