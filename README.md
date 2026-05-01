# Cache Eviction Strategies in Java

A complete, production-grade Java repository demonstrating various cache eviction strategies. This repository is structured for learning, featuring clean code, robust unit tests, and conceptual diagrams.

## 1. Introduction

### What is an eviction strategy in caching?
A cache provides fast data access but has limited storage capacity. An eviction strategy (or policy) dictates which item should be removed when the cache reaches its maximum capacity and a new item needs to be added.

### Why are eviction strategies required?
- **Memory constraints:** In-memory storage (RAM) is expensive and limited. Caches cannot store everything indefinitely.
- **Performance:** Removing stale or infrequently accessed data ensures that the cache holds the most valuable data, improving hit rates.
- **Scalability:** Proper eviction ensures applications do not crash with OutOfMemory errors and can scale predictably.

### Real-world scenarios
- **Databases:** Buffer pools use variants of LRU (like Clock or LRU-K) to manage pages in memory.
- **CDNs (Content Delivery Networks):** Edge servers use LRU/LFU to evict less popular assets to make room for viral content.
- **In-memory caches (Redis, Memcached):** Offer multiple eviction policies (e.g., `allkeys-lru`, `volatile-ttl`, `allkeys-random`) tailored to different access patterns.

---

## 2. Categorization of Eviction Strategies

| Category | Strategy | Behavior |
| :--- | :--- | :--- |
| **Time-based** | TTL (Time-To-Live) | Evicts items after a specific duration regardless of access. |
| **Usage-based** | LRU (Least Recently Used) | Evicts the item that hasn't been accessed for the longest time. |
| | LFU (Least Frequently Used) | Evicts the item accessed the fewest number of times. |
| **Order-based** | FIFO (First In First Out) | Evicts the oldest item added to the cache. |
| **Advanced/Hybrid** | MRU (Most Recently Used) | Evicts the most recently accessed item. |
| | Random | Evicts a completely random item. |
| | ARC (Adaptive Replacement Cache) | Balances recency and frequency dynamically. |

---

## 3. Detailed Explanation of Each Strategy

### LRU (Least Recently Used)
- **Concept:** Discards the least recently used items first. The algorithm requires keeping track of what was used when.
- **When to use:** When recently accessed items are highly likely to be accessed again (Temporal Locality). It is the most common default strategy.
- **Pros:** Excellent hit rate for typical workloads.
- **Cons:** Can be polluted by a full table scan where items are read once and never again.
- **Complexity:** O(1) Time, O(N) Space.
- **Implementation Note:** Uses a `HashMap` combined with a `Doubly Linked List`.
![LRU Diagram](docs/diagrams/lru.svg)

### LFU (Least Frequently Used)
- **Concept:** Discards the item that has been used least often.
- **When to use:** When access patterns are stable and items used frequently in the past are highly likely to be used again.
- **Pros:** Resistant to cache pollution from single-use scans.
- **Cons:** "Stale" items with a historically high frequency might never be evicted, even if they are no longer relevant.
- **Complexity:** O(1) Time (with optimal implementation), O(N) Space.
- **Implementation Note:** Uses multiple HashMaps (Key->Value, Key->Frequency) and a map of Frequencies to `LinkedHashSet`s.
![LFU Diagram](docs/diagrams/lfu.svg)

### FIFO (First In First Out)
- **Concept:** Discards the oldest item added to the cache, regardless of how often or recently it was accessed.
- **When to use:** Rare, but useful when items have strict sequential relevance.
- **Pros:** Very simple to implement and low overhead.
- **Cons:** Suffers from Belady's Anomaly (increasing cache size can decrease hit rate) and ignores access patterns.
- **Complexity:** O(1) Time, O(N) Space.
- **Implementation Note:** Uses a `LinkedHashMap` with insertion order.
![FIFO Diagram](docs/diagrams/fifo.svg)

### TTL (Time-To-Live)
- **Concept:** Items are given a lifespan upon creation and expire after that time.
- **When to use:** For data that becomes stale naturally over time (e.g., session tokens, temporary configuration).
- **Pros:** Guarantees stale data is eventually purged.
- **Cons:** A highly accessed item will still be purged, causing a cache miss.
- **Implementation Note:** Can be implemented lazily on access, or via a background cleanup thread.

### MRU (Most Recently Used)
- **Concept:** Discards the most recently used items first.
- **When to use:** When the older an item is, the more likely it is to be accessed. Ideal for circular access patterns (e.g., database sweeping).

### Random Replacement
- **Concept:** Randomly selects an item and discards it.
- **When to use:** When access patterns are completely unpredictable or uniform. It requires very low overhead.

### ARC (Adaptive Replacement Cache)
- **Concept:** Outperforms LRU by dynamically balancing between recency (LRU) and frequency (LFU). It maintains ghost lists of evicted items to adjust its behavior.
- **When to use:** When workloads are unpredictable and change between recency-biased and frequency-biased.

---

## 4. How to Run and Test

The project uses Maven and Java 17+.

### Run Examples
To see all strategies in action, run the driver class:
```bash
mvn compile exec:java -Dexec.mainClass="com.cache.eviction.example.CacheExample"
```

### Run Tests
To run the JUnit 5 test suite:
```bash
mvn clean test
```

## 5. Repository Structure
```
src/
 ├── main/java/com/cache/eviction/
 │   ├── core/           # Core Cache interfaces and Nodes
 │   ├── strategy/       # Implementation packages (time, usage, order, advanced)
 │   └── example/        # Example driver class
 └── test/java/com/cache/eviction/strategy/ # JUnit 5 test cases
```
