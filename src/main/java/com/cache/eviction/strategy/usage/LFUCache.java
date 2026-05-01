package com.cache.eviction.strategy.usage;

import com.cache.eviction.core.Cache;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;

/**
 * Least Frequently Used (LFU) Cache Implementation.
 * 
 * Evicts the least frequently used item when the cache is full.
 * In case of a tie (multiple items with the same minimum frequency),
 * the Least Recently Used item among them is evicted.
 *
 * It uses a Map for key to value mapping, another Map for key to frequency mapping,
 * and a Map of frequency to a LinkedHashSet (which maintains insertion order) to represent
 * the items with that frequency.
 *
 * @param <K> the type of keys
 * @param <V> the type of values
 */
public class LFUCache<K, V> implements Cache<K, V> {

    private final int capacity;
    private int minFrequency;
    
    private final Map<K, V> cacheMap;
    private final Map<K, Integer> frequencyMap;
    private final Map<Integer, LinkedHashSet<K>> frequencyLists;

    public LFUCache(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0");
        }
        this.capacity = capacity;
        this.minFrequency = 0;
        this.cacheMap = new HashMap<>(capacity);
        this.frequencyMap = new HashMap<>(capacity);
        this.frequencyLists = new HashMap<>();
    }

    @Override
    public void put(K key, V value) {
        if (cacheMap.containsKey(key)) {
            cacheMap.put(key, value);
            updateFrequency(key);
            return;
        }

        if (cacheMap.size() >= capacity) {
            evictLFU();
        }

        cacheMap.put(key, value);
        frequencyMap.put(key, 1);
        minFrequency = 1;
        frequencyLists.computeIfAbsent(1, k -> new LinkedHashSet<>()).add(key);
    }

    @Override
    public Optional<V> get(K key) {
        if (!cacheMap.containsKey(key)) {
            return Optional.empty();
        }
        updateFrequency(key);
        return Optional.of(cacheMap.get(key));
    }

    @Override
    public void remove(K key) {
        if (cacheMap.containsKey(key)) {
            int freq = frequencyMap.get(key);
            frequencyLists.get(freq).remove(key);
            if (frequencyLists.get(freq).isEmpty()) {
                frequencyLists.remove(freq);
            }
            cacheMap.remove(key);
            frequencyMap.remove(key);
        }
    }

    @Override
    public int size() {
        return cacheMap.size();
    }

    @Override
    public void clear() {
        cacheMap.clear();
        frequencyMap.clear();
        frequencyLists.clear();
        minFrequency = 0;
    }

    @Override
    public int capacity() {
        return capacity;
    }

    private void updateFrequency(K key) {
        int currentFreq = frequencyMap.get(key);
        frequencyMap.put(key, currentFreq + 1);

        frequencyLists.get(currentFreq).remove(key);
        
        // If the current frequency was the minimum and its list became empty, increment minFrequency
        if (currentFreq == minFrequency && frequencyLists.get(currentFreq).isEmpty()) {
            minFrequency++;
        }

        frequencyLists.computeIfAbsent(currentFreq + 1, k -> new LinkedHashSet<>()).add(key);
    }

    private void evictLFU() {
        LinkedHashSet<K> minFreqList = frequencyLists.get(minFrequency);
        K keyToEvict = minFreqList.iterator().next(); // First element is LRU among LFUs
        
        minFreqList.remove(keyToEvict);
        if (minFreqList.isEmpty()) {
            frequencyLists.remove(minFrequency);
        }
        
        cacheMap.remove(keyToEvict);
        frequencyMap.remove(keyToEvict);
    }
}
