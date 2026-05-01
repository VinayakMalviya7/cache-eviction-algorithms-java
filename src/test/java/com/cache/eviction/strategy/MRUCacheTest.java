package com.cache.eviction.strategy;

import com.cache.eviction.core.Cache;
import com.cache.eviction.core.CacheFactory;
import com.cache.eviction.core.CacheType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MRUCacheTest {

    @Test
    void testMRUEviction() {
        Cache<Integer, String> cache = CacheFactory.createCache(CacheType.MRU, 3);
        cache.put(1, "One");
        cache.put(2, "Two");
        cache.put(3, "Three");

        // 3 is the most recently added, so it's the MRU
        cache.put(4, "Four"); // Evicts 3

        assertTrue(cache.get(1).isPresent());
        assertTrue(cache.get(2).isPresent());
        assertFalse(cache.get(3).isPresent(), "Key 3 should be evicted (MRU)");
        assertTrue(cache.get(4).isPresent());
    }
    
    @Test
    void testMRUWithAccess() {
        Cache<Integer, String> cache = CacheFactory.createCache(CacheType.MRU, 3);
        cache.put(1, "One");
        cache.put(2, "Two");
        cache.put(3, "Three");

        cache.get(1); // 1 becomes MRU
        cache.put(4, "Four"); // Evicts 1

        assertFalse(cache.get(1).isPresent(), "Key 1 should be evicted after being accessed");
        assertTrue(cache.get(2).isPresent());
        assertTrue(cache.get(3).isPresent());
    }
}
