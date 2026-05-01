package com.cache.eviction.core;

/**
 * A generic node class used for doubly linked list implementations
 * in cache strategies like LRU and MRU.
 *
 * @param <K> the type of keys
 * @param <V> the type of values
 */
public class Node<K, V> {
    public K key;
    public V value;
    public Node<K, V> prev;
    public Node<K, V> next;

    public Node(K key, V value) {
        this.key = key;
        this.value = value;
    }
}
