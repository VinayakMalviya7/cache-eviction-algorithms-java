package com.cache.eviction.strategy;

import com.cache.eviction.strategy.time.TTLCache;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TTLCacheTest {

    @Test
    void testTTLEviction() throws InterruptedException {
        TTLCache<Integer, String> cache = new TTLCache<>(10, 100); // 100ms TTL
        cache.put(1, "One");
        
        assertTrue(cache.get(1).isPresent());
        
        Thread.sleep(150); // Wait for TTL to expire
        
        assertFalse(cache.get(1).isPresent(), "Key 1 should be expired");
        cache.shutdown();
    }
}
