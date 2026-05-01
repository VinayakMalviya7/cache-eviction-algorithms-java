package com.cache.eviction.strategy.advanced;

import com.cache.eviction.core.Cache;
import com.cache.eviction.core.DoublyLinkedList;
import com.cache.eviction.core.Node;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Most Recently Used (MRU) Cache Implementation.
 * 
 * Evicts the most recently accessed item when the cache reaches its capacity.
 * This strategy is useful in situations where the older an item is, the more
 * likely it is to be accessed again.
 *
 * It uses a HashMap and a Doubly Linked List similarly to LRU, but evicts from the front.
 *
 * @param <K> the type of keys
 * @param <V> the type of values
 */
public class MRUCache<K, V> implements Cache<K, V> {

    private final int capacity;
    private final Map<K, Node<K, V>> cacheMap;
    private final DoublyLinkedList<K, V> list;

    public MRUCache(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0");
        }
        this.capacity = capacity;
        this.cacheMap = new HashMap<>(capacity);
        this.list = new DoublyLinkedList<>();
    }

    @Override
    public void put(K key, V value) {
        if (cacheMap.containsKey(key)) {
            Node<K, V> node = cacheMap.get(key);
            node.value = value;
            list.moveToFront(node);
        } else {
            if (cacheMap.size() >= capacity) {
                evictMRU();
            }
            Node<K, V> newNode = new Node<>(key, value);
            cacheMap.put(key, newNode);
            list.addToFront(newNode);
        }
    }

    @Override
    public Optional<V> get(K key) {
        if (!cacheMap.containsKey(key)) {
            return Optional.empty();
        }
        Node<K, V> node = cacheMap.get(key);
        list.moveToFront(node);
        return Optional.of(node.value);
    }

    @Override
    public void remove(K key) {
        if (cacheMap.containsKey(key)) {
            Node<K, V> node = cacheMap.remove(key);
            list.removeNode(node);
        }
    }

    @Override
    public int size() {
        return cacheMap.size();
    }

    @Override
    public void clear() {
        cacheMap.clear();
        list.clear();
    }

    @Override
    public int capacity() {
        return capacity;
    }

    private void evictMRU() {
        // Evict the most recently used (the one at the front)
        Node<K, V> mruNode = list.getHeadNode();
        if (mruNode != null) {
            list.removeNode(mruNode);
            cacheMap.remove(mruNode.key);
        }
    }
}
