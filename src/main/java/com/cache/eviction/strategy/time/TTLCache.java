package com.cache.eviction.strategy.time;

import com.cache.eviction.core.Cache;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Time-To-Live (TTL) Cache Implementation.
 * 
 * Evicts items after a specified duration has elapsed since their insertion.
 * It uses a ConcurrentHashMap for thread-safe operations.
 * Expiration is handled lazily on access, and optionally by a background cleanup thread
 * to prevent memory leaks for items that are never accessed again.
 *
 * @param <K> the type of keys
 * @param <V> the type of values
 */
public class TTLCache<K, V> implements Cache<K, V> {

    private final int capacity;
    private final long ttlMillis;
    private final Map<K, CacheEntry<V>> cacheMap;
    private final ScheduledExecutorService cleanupExecutor;

    private static class CacheEntry<V> {
        final V value;
        final long expiryTime;

        CacheEntry(V value, long expiryTime) {
            this.value = value;
            this.expiryTime = expiryTime;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expiryTime;
        }
    }

    public TTLCache(int capacity, long ttlMillis) {
        if (capacity <= 0 || ttlMillis <= 0) {
            throw new IllegalArgumentException("Capacity and TTL must be greater than 0");
        }
        this.capacity = capacity;
        this.ttlMillis = ttlMillis;
        this.cacheMap = new ConcurrentHashMap<>();
        
        // Background thread to clean up expired entries periodically
        this.cleanupExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "ttl-cleanup-thread");
            t.setDaemon(true);
            return t;
        });
        
        // Schedule cleanup every half of TTL
        this.cleanupExecutor.scheduleAtFixedRate(this::cleanup, ttlMillis / 2, ttlMillis / 2, TimeUnit.MILLISECONDS);
    }

    @Override
    public void put(K key, V value) {
        // Simple capacity check. For a strict TTL cache, capacity might be secondary,
        // but to conform to Cache interface, we respect it by clearing some space if needed.
        if (cacheMap.size() >= capacity) {
            cleanup(); // Try to clear expired first
            if (cacheMap.size() >= capacity) {
                // If still full, we just remove a random key for simplicity in this example
                K keyToRemove = cacheMap.keySet().iterator().next();
                cacheMap.remove(keyToRemove);
            }
        }
        
        long expiryTime = System.currentTimeMillis() + ttlMillis;
        cacheMap.put(key, new CacheEntry<>(value, expiryTime));
    }

    @Override
    public Optional<V> get(K key) {
        CacheEntry<V> entry = cacheMap.get(key);
        if (entry == null) {
            return Optional.empty();
        }
        
        if (entry.isExpired()) {
            cacheMap.remove(key);
            return Optional.empty();
        }
        
        return Optional.of(entry.value);
    }

    @Override
    public void remove(K key) {
        cacheMap.remove(key);
    }

    @Override
    public int size() {
        cleanup(); // Give accurate size after removing expired
        return cacheMap.size();
    }

    @Override
    public void clear() {
        cacheMap.clear();
    }

    @Override
    public int capacity() {
        return capacity;
    }
    
    /**
     * Iterates through the cache and removes expired items.
     */
    private void cleanup() {
        long now = System.currentTimeMillis();
        cacheMap.entrySet().removeIf(entry -> entry.getValue().expiryTime < now);
    }
    
    /**
     * Shut down the background cleanup thread. Useful for clean shutdowns.
     */
    public void shutdown() {
        cleanupExecutor.shutdown();
    }
}
