package com.cache.eviction.strategy.advanced;

import com.cache.eviction.core.Cache;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;

/**
 * Adaptive Replacement Cache (ARC) Implementation.
 * 
 * ARC maintains two LRU lists:
 * T1: items seen only once recently (recency)
 * T2: items seen at least twice recently (frequency)
 * 
 * It also maintains two ghost lists to remember evicted keys:
 * B1: keys evicted from T1
 * B2: keys evicted from T2
 * 
 * The boundary between T1 and T2 is adaptive (parameter 'p').
 * This is a simplified, clear implementation for educational purposes.
 *
 * @param <K> the type of keys
 * @param <V> the type of values
 */
public class ARCCache<K, V> implements Cache<K, V> {

    private final int capacity;
    private int p = 0; // Adaptive parameter: target size for T1

    // T1: Recent items (LRU)
    private final LinkedHashMap<K, V> t1;
    // T2: Frequent items (LRU)
    private final LinkedHashMap<K, V> t2;

    // Ghost lists (only store keys, not values)
    private final LinkedHashSet<K> b1;
    private final LinkedHashSet<K> b2;

    public ARCCache(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0");
        }
        this.capacity = capacity;

        // accessOrder = true for LRU behavior
        this.t1 = new LinkedHashMap<>(capacity, 0.75f, true);
        this.t2 = new LinkedHashMap<>(capacity, 0.75f, true);
        
        this.b1 = new LinkedHashSet<>(capacity);
        this.b2 = new LinkedHashSet<>(capacity);
    }

    @Override
    public void put(K key, V value) {
        if (t1.containsKey(key)) {
            // Found in T1, move to T2
            t1.remove(key);
            t2.put(key, value);
            return;
        }
        if (t2.containsKey(key)) {
            // Found in T2, update value and access order
            t2.put(key, value);
            return;
        }

        // Cache miss
        if (b1.contains(key)) {
            // Adaptive step: increase target size of T1
            p = Math.min(capacity, p + Math.max(1, b2.size() / b1.size()));
            replace(false);
            b1.remove(key);
            t2.put(key, value);
            return;
        }

        if (b2.contains(key)) {
            // Adaptive step: decrease target size of T1
            p = Math.max(0, p - Math.max(1, b1.size() / b2.size()));
            replace(true);
            b2.remove(key);
            t2.put(key, value);
            return;
        }

        // Entirely new item
        if (t1.size() + b1.size() == capacity) {
            if (t1.size() < capacity) {
                b1.remove(b1.iterator().next());
                replace(false);
            } else {
                K eldestT1 = t1.keySet().iterator().next();
                t1.remove(eldestT1);
            }
        } else if (t1.size() + b1.size() < capacity) {
            if (t1.size() + t2.size() + b1.size() + b2.size() >= capacity) {
                if (t1.size() + t2.size() + b1.size() + b2.size() == 2 * capacity) {
                    b2.remove(b2.iterator().next());
                }
                replace(false);
            }
        }
        t1.put(key, value);
    }

    @Override
    public Optional<V> get(K key) {
        if (t1.containsKey(key)) {
            V val = t1.remove(key);
            t2.put(key, val); // Move to T2
            return Optional.of(val);
        }
        if (t2.containsKey(key)) {
            // Access updates LRU order implicitly in LinkedHashMap
            return Optional.ofNullable(t2.get(key));
        }
        return Optional.empty();
    }

    private void replace(boolean b2ContainsItem) {
        if (!t1.isEmpty() && (t1.size() > p || (b2ContainsItem && t1.size() == p))) {
            // Evict from T1 to B1
            K eldest = t1.keySet().iterator().next();
            t1.remove(eldest);
            b1.add(eldest);
        } else {
            // Evict from T2 to B2
            if (!t2.isEmpty()) {
                K eldest = t2.keySet().iterator().next();
                t2.remove(eldest);
                b2.add(eldest);
            }
        }
    }

    @Override
    public void remove(K key) {
        t1.remove(key);
        t2.remove(key);
        b1.remove(key);
        b2.remove(key);
    }

    @Override
    public int size() {
        return t1.size() + t2.size();
    }

    @Override
    public void clear() {
        t1.clear();
        t2.clear();
        b1.clear();
        b2.clear();
        p = 0;
    }

    @Override
    public int capacity() {
        return capacity;
    }
}
