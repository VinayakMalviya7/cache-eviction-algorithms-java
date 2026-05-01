package com.cache.eviction.example;

import com.cache.eviction.core.Cache;
import com.cache.eviction.core.CacheFactory;
import com.cache.eviction.core.CacheType;
import com.cache.eviction.strategy.time.TTLCache;

/**
 * Driver class demonstrating the usage of various cache eviction strategies.
 */
public class CacheExample {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Cache Eviction Strategies Examples ===");

        demonstrateLRU();
        demonstrateLFU();
        demonstrateFIFO();
        demonstrateMRU();
        demonstrateRandom();
        demonstrateARC();
        demonstrateTTL();
    }

    private static void demonstrateLRU() {
        System.out.println("\n--- LRU (Least Recently Used) ---");
        Cache<Integer, String> cache = CacheFactory.createCache(CacheType.LRU, 3);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C"); // Cache is full: [1, 2, 3]

        cache.get(1); // 1 is accessed, so it becomes most recently used
        cache.put(4, "D"); // Cache full, evicts least recently used (2)

        System.out.println("Contains 2? " + cache.get(2).isPresent()); // false
        System.out.println("Contains 1? " + cache.get(1).isPresent()); // true
    }

    private static void demonstrateLFU() {
        System.out.println("\n--- LFU (Least Frequently Used) ---");
        Cache<Integer, String> cache = CacheFactory.createCache(CacheType.LFU, 3);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");

        cache.get(1); // freq(1)=2
        cache.get(1); // freq(1)=3
        cache.get(2); // freq(2)=2
        // freq(3)=1 (least frequently used)

        cache.put(4, "D"); // Evicts 3

        System.out.println("Contains 3? " + cache.get(3).isPresent()); // false
        System.out.println("Contains 2? " + cache.get(2).isPresent()); // true
    }

    private static void demonstrateFIFO() {
        System.out.println("\n--- FIFO (First In First Out) ---");
        Cache<Integer, String> cache = CacheFactory.createCache(CacheType.FIFO, 3);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");

        cache.get(1); // access doesn't change insertion order
        cache.put(4, "D"); // Evicts oldest (1)

        System.out.println("Contains 1? " + cache.get(1).isPresent()); // false
        System.out.println("Contains 2? " + cache.get(2).isPresent()); // true
    }

    private static void demonstrateMRU() {
        System.out.println("\n--- MRU (Most Recently Used) ---");
        Cache<Integer, String> cache = CacheFactory.createCache(CacheType.MRU, 3);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");

        cache.get(1); // 1 is most recently used
        cache.put(4, "D"); // Evicts most recently used (1)

        System.out.println("Contains 1? " + cache.get(1).isPresent()); // false
        System.out.println("Contains 2? " + cache.get(2).isPresent()); // true
    }

    private static void demonstrateRandom() {
        System.out.println("\n--- Random Replacement ---");
        Cache<Integer, String> cache = CacheFactory.createCache(CacheType.RANDOM, 3);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");

        cache.put(4, "D"); // Evicts a random key (1, 2, or 3)
        System.out.println("Cache size: " + cache.size()); // 3
        System.out.println("Evicted one of 1, 2, or 3 randomly.");
    }

    private static void demonstrateARC() {
        System.out.println("\n--- ARC (Adaptive Replacement Cache) ---");
        Cache<Integer, String> cache = CacheFactory.createCache(CacheType.ARC, 3);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        cache.get(1); // Moves 1 to T2 (frequent list)
        
        cache.put(4, "D"); // Evicts from T1 (2 or 3) depending on state
        System.out.println("Contains 1? " + cache.get(1).isPresent()); // true
        System.out.println("Size: " + cache.size()); // 3
    }

    private static void demonstrateTTL() throws InterruptedException {
        System.out.println("\n--- TTL (Time-To-Live) ---");
        // TTL cache takes an extra parameter (ttlMillis), so we still instantiate it directly,
        // or we could expand the factory to handle optional configurations. For simplicity,
        // we'll leave TTLCache as a direct instantiation since its signature differs.
        TTLCache<Integer, String> cache = new TTLCache<>(10, 500); // 500ms TTL
        cache.put(1, "A");
        
        System.out.println("Immediately after put, Contains 1? " + cache.get(1).isPresent()); // true
        
        System.out.println("Waiting 600ms...");
        Thread.sleep(600);
        
        System.out.println("After TTL, Contains 1? " + cache.get(1).isPresent()); // false
        cache.shutdown(); // Clean up thread
    }
}
