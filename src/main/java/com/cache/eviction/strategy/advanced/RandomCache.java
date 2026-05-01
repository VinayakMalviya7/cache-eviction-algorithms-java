package com.cache.eviction.strategy.advanced;

import com.cache.eviction.core.Cache;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

/**
 * Random Replacement Cache Implementation.
 * 
 * Evicts a randomly selected item when the cache reaches its capacity.
 * While it might seem inefficient, Random Replacement performs surprisingly well
 * in scenarios where access patterns are completely unpredictable or uniform.
 *
 * It uses a HashMap for fast access and an ArrayList to quickly pick a random key.
 *
 * @param <K> the type of keys
 * @param <V> the type of values
 */
public class RandomCache<K, V> implements Cache<K, V> {

    private final int capacity;
    private final Map<K, V> cacheMap;
    private final List<K> keys;
    private final Random random;

    public RandomCache(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0");
        }
        this.capacity = capacity;
        this.cacheMap = new HashMap<>(capacity);
        this.keys = new ArrayList<>(capacity);
        this.random = new Random();
    }

    @Override
    public void put(K key, V value) {
        if (cacheMap.containsKey(key)) {
            cacheMap.put(key, value);
            return;
        }

        if (cacheMap.size() >= capacity) {
            evictRandom();
        }

        cacheMap.put(key, value);
        keys.add(key);
    }

    @Override
    public Optional<V> get(K key) {
        return Optional.ofNullable(cacheMap.get(key));
    }

    @Override
    public void remove(K key) {
        if (cacheMap.containsKey(key)) {
            cacheMap.remove(key);
            keys.remove(key); // O(N) operation, but reasonable for smaller caches
        }
    }

    @Override
    public int size() {
        return cacheMap.size();
    }

    @Override
    public void clear() {
        cacheMap.clear();
        keys.clear();
    }

    @Override
    public int capacity() {
        return capacity;
    }

    private void evictRandom() {
        if (keys.isEmpty()) return;
        
        int randomIndex = random.nextInt(keys.size());
        K keyToEvict = keys.get(randomIndex);
        
        // Remove from list efficiently by swapping with the last element
        // Since order doesn't matter for Random cache, this changes O(N) to O(1)
        int lastIndex = keys.size() - 1;
        K lastKey = keys.get(lastIndex);
        keys.set(randomIndex, lastKey);
        keys.remove(lastIndex);
        
        cacheMap.remove(keyToEvict);
    }
}
