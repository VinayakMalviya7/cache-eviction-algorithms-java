package com.cache.eviction.strategy.usage;

import com.cache.eviction.core.Cache;
import com.cache.eviction.core.DoublyLinkedList;
import com.cache.eviction.core.Node;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Least Recently Used (LRU) Cache Implementation.
 * 
 * Evicts the least recently accessed item when the cache reaches its capacity.
 * It uses a HashMap for O(1) access and a Doubly Linked List for O(1) eviction
 * and moving to the front (most recently used).
 *
 * @param <K> the type of keys
 * @param <V> the type of values
 */
public class LRUCache<K, V> implements Cache<K, V> {

    private final int capacity;
    private final Map<K, Node<K, V>> cacheMap;
    private final DoublyLinkedList<K, V> list;

    public LRUCache(int capacity) {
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
                evictLRU();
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

    private void evictLRU() {
        Node<K, V> lruNode = list.getTailNode();
        if (lruNode != null) {
            list.removeNode(lruNode);
            cacheMap.remove(lruNode.key);
        }
    }
}
