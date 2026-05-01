package com.cache.eviction.core;

/**
 * A generic doubly linked list implementation specialized for cache eviction strategies.
 * It manages the addition and removal of nodes to support LRU and MRU logic.
 *
 * @param <K> the type of keys
 * @param <V> the type of values
 */
public class DoublyLinkedList<K, V> {

    private final Node<K, V> head;
    private final Node<K, V> tail;

    public DoublyLinkedList() {
        this.head = new Node<>(null, null);
        this.tail = new Node<>(null, null);
        head.next = tail;
        tail.prev = head;
    }

    /**
     * Adds a node to the front of the list (most recently used position).
     *
     * @param node the node to add
     */
    public void addToFront(Node<K, V> node) {
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
    }

    /**
     * Removes a specific node from the list.
     *
     * @param node the node to remove
     */
    public void removeNode(Node<K, V> node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    /**
     * Moves a specific node to the front of the list.
     *
     * @param node the node to move
     */
    public void moveToFront(Node<K, V> node) {
        removeNode(node);
        addToFront(node);
    }

    /**
     * Returns the node at the tail of the list (least recently used position).
     * This node is the one before the dummy tail.
     *
     * @return the least recently used node, or null if the list is empty
     */
    public Node<K, V> getTailNode() {
        if (tail.prev == head) {
            return null;
        }
        return tail.prev;
    }

    /**
     * Returns the node at the front of the list (most recently used position).
     * This node is the one after the dummy head.
     *
     * @return the most recently used node, or null if the list is empty
     */
    public Node<K, V> getHeadNode() {
        if (head.next == tail) {
            return null;
        }
        return head.next;
    }

    /**
     * Clears all nodes from the list.
     */
    public void clear() {
        head.next = tail;
        tail.prev = head;
    }
}
