package com.cache.eviction.strategy;

import com.cache.eviction.core.Cache;
import com.cache.eviction.core.CacheFactory;
import com.cache.eviction.core.CacheType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FIFOCacheTest {

    @Test
    void testFIFOEviction() {
        Cache<Integer, String> cache = CacheFactory.createCache(CacheType.FIFO, 3);
        cache.put(1, "One");
        cache.put(2, "Two");
        cache.put(3, "Three");

        cache.get(1); // Access doesn't change order in FIFO
        
        cache.put(4, "Four"); // Evicts 1

        assertFalse(cache.get(1).isPresent(), "Key 1 should be evicted first");
        assertTrue(cache.get(2).isPresent());
        assertTrue(cache.get(3).isPresent());
        assertTrue(cache.get(4).isPresent());
    }
}
