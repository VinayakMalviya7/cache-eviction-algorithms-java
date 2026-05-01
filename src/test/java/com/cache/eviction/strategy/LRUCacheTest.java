package com.cache.eviction.strategy;

import com.cache.eviction.core.Cache;
import com.cache.eviction.core.CacheFactory;
import com.cache.eviction.core.CacheType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LRUCacheTest {

    @Test
    void testBasicPutAndGet() {
        Cache<Integer, String> cache = CacheFactory.createCache(CacheType.LRU, 2);
        cache.put(1, "One");
        cache.put(2, "Two");

        assertTrue(cache.get(1).isPresent());
        assertEquals("One", cache.get(1).get());
        assertTrue(cache.get(2).isPresent());
        assertEquals(2, cache.size());
    }

    @Test
    void testEviction() {
        Cache<Integer, String> cache = CacheFactory.createCache(CacheType.LRU, 2);
        cache.put(1, "One");
        cache.put(2, "Two");
        
        // Access 1 so 2 becomes least recently used
        cache.get(1);
        
        // This should evict 2
        cache.put(3, "Three");

        assertTrue(cache.get(1).isPresent());
        assertFalse(cache.get(2).isPresent(), "Key 2 should be evicted");
        assertTrue(cache.get(3).isPresent());
        assertEquals(2, cache.size());
    }

    @Test
    void testUpdateValue() {
        Cache<Integer, String> cache = CacheFactory.createCache(CacheType.LRU, 2);
        cache.put(1, "One");
        cache.put(1, "NewOne");
        
        assertEquals("NewOne", cache.get(1).get());
    }

    @Test
    void testRemove() {
        Cache<Integer, String> cache = CacheFactory.createCache(CacheType.LRU, 2);
        cache.put(1, "One");
        cache.remove(1);
        
        assertFalse(cache.get(1).isPresent());
        assertEquals(0, cache.size());
    }
}
