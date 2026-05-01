package com.cache.eviction.core;

import com.cache.eviction.strategy.advanced.ARCCache;
import com.cache.eviction.strategy.advanced.MRUCache;
import com.cache.eviction.strategy.advanced.RandomCache;
import com.cache.eviction.strategy.order.FIFOCache;
import com.cache.eviction.strategy.usage.LFUCache;
import com.cache.eviction.strategy.usage.LRUCache;

/**
 * A Factory class to instantiate different types of caches.
 * Adheres to the Factory Method Pattern, decoupling the client from concrete cache implementations.
 */
public class CacheFactory {

    private CacheFactory() {
        // Prevent instantiation of utility class
    }

    /**
     * Creates a cache of the specified type and capacity.
     *
     * @param type     the eviction strategy type
     * @param capacity the maximum capacity of the cache
     * @param <K>      the type of keys
     * @param <V>      the type of values
     * @return a new Cache instance
     * @throws IllegalArgumentException if capacity is invalid or type is unknown
     */
    public static <K, V> Cache<K, V> createCache(CacheType type, int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0");
        }

        switch (type) {
            case LRU:
                return new LRUCache<>(capacity);
            case LFU:
                return new LFUCache<>(capacity);
            case FIFO:
                return new FIFOCache<>(capacity);
            case MRU:
                return new MRUCache<>(capacity);
            case RANDOM:
                return new RandomCache<>(capacity);
            case ARC:
                return new ARCCache<>(capacity);
            default:
                throw new IllegalArgumentException("Unknown Cache Type: " + type);
        }
    }
}
