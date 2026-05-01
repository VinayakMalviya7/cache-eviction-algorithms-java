package com.cache.eviction.strategy;

import com.cache.eviction.core.Cache;
import com.cache.eviction.core.CacheFactory;
import com.cache.eviction.core.CacheType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LFUCacheTest {

    @Test
    void testLFUEviction() {
        Cache<Integer, String> cache = CacheFactory.createCache(CacheType.LFU, 2);
        cache.put(1, "One");
        cache.put(2, "Two");
        
        cache.get(1); // 1 has frequency 2
        
        cache.put(3, "Three"); // 2 has frequency 1, so 2 should be evicted
        
        assertTrue(cache.get(1).isPresent());
        assertFalse(cache.get(2).isPresent(), "Key 2 should be evicted because of lower frequency");
        assertTrue(cache.get(3).isPresent());
    }
    
    @Test
    void testLFUTieBreaker() {
        // When there is a tie in frequency, the least recently used should be evicted
        Cache<Integer, String> cache = CacheFactory.createCache(CacheType.LFU, 3);
        cache.put(1, "One");
        cache.put(2, "Two");
        cache.put(3, "Three");
        
        // All have freq 1. The oldest added is 1.
        cache.put(4, "Four");
        
        assertFalse(cache.get(1).isPresent(), "Key 1 should be evicted due to tie-breaker (LRU among LFU)");
        assertTrue(cache.get(2).isPresent());
        assertTrue(cache.get(3).isPresent());
        assertTrue(cache.get(4).isPresent());
    }
}
