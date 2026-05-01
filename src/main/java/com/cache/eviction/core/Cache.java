package com.cache.eviction.core;

import java.util.Optional;

/**
 * A generic Cache interface representing the core operations
 * supported by all cache eviction strategies.
 *
 * @param <K> the type of keys maintained by this cache
 * @param <V> the type of mapped values
 */
public interface Cache<K, V> {

    /**
     * Associates the specified value with the specified key in this cache.
     * If the cache previously contained a mapping for the key, the old value is replaced.
     * If adding the new entry exceeds the cache's capacity, an eviction strategy is applied.
     *
     * @param key   key with which the specified value is to be associated
     * @param value value to be associated with the specified key
     */
    void put(K key, V value);

    /**
     * Returns an Optional containing the value to which the specified key is mapped,
     * or an empty Optional if this cache contains no mapping for the key.
     *
     * @param key the key whose associated value is to be returned
     * @return an Optional containing the value, or empty if not found
     */
    Optional<V> get(K key);

    /**
     * Removes the mapping for a key from this cache if it is present.
     *
     * @param key key whose mapping is to be removed from the cache
     */
    void remove(K key);

    /**
     * Returns the number of key-value mappings in this cache.
     *
     * @return the number of key-value mappings in this cache
     */
    int size();

    /**
     * Removes all of the mappings from this cache.
     * The cache will be empty after this call returns.
     */
    void clear();

    /**
     * Returns the maximum capacity of this cache.
     *
     * @return the maximum capacity
     */
    int capacity();
}
