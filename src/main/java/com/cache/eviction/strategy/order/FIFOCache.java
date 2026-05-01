package com.cache.eviction.strategy.order;

import com.cache.eviction.core.Cache;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * First In First Out (FIFO) Cache Implementation.
 * 
 * Evicts the oldest added item regardless of how often or how recently 
 * it was accessed. It uses a LinkedHashMap that maintains insertion order 
 * and overrides the removeEldestEntry method.
 *
 * @param <K> the type of keys
 * @param <V> the type of values
 */
public class FIFOCache<K, V> implements Cache<K, V> {

    private final int capacity;
    private final LinkedHashMap<K, V> cacheMap;

    public FIFOCache(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0");
        }
        this.capacity = capacity;
        // LinkedHashMap with accessOrder = false (default) maintains insertion order
        this.cacheMap = new LinkedHashMap<K, V>(capacity, 0.75f, false) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                return size() > FIFOCache.this.capacity;
            }
        };
    }

    @Override
    public void put(K key, V value) {
        // If it exists, we might not want to change its order in FIFO.
        // LinkedHashMap's put updates the value but doesn't change insertion order.
        cacheMap.put(key, value);
    }

    @Override
    public Optional<V> get(K key) {
        return Optional.ofNullable(cacheMap.get(key));
    }

    @Override
    public void remove(K key) {
        cacheMap.remove(key);
    }

    @Override
    public int size() {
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
}
