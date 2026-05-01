package com.cache.eviction.strategy;

import com.cache.eviction.core.Cache;
import com.cache.eviction.core.CacheFactory;
import com.cache.eviction.core.CacheType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ARCCacheTest {

    @Test
    void testBasicPutAndGet() {
        Cache<Integer, String> cache = CacheFactory.createCache(CacheType.ARC, 2);
        cache.put(1, "One");
        cache.put(2, "Two");

        assertTrue(cache.get(1).isPresent());
        assertEquals("One", cache.get(1).get());
        assertTrue(cache.get(2).isPresent());
    }

    @Test
    void testARCEviction() {
        Cache<Integer, String> cache = CacheFactory.createCache(CacheType.ARC, 2);
        cache.put(1, "One");
        cache.put(2, "Two");
        
        // Access 1 again, moves it to T2 (frequent list)
        cache.get(1);
        
        cache.put(3, "Three"); // Cache full (size=2), evicts from T1

        assertTrue(cache.get(1).isPresent(), "1 should be in T2");
        assertFalse(cache.get(2).isPresent(), "2 should be evicted from T1");
        assertTrue(cache.get(3).isPresent(), "3 should be in T1");
    }
}
