package com.lrucache;

import java.util.HashMap;

public class LRUCache<K, V> {

    // 1. The Node Class (Doubly Linked List) [cite: 449]
    private class Node {
        K key;
        V value;
        long timestamp; // To track when this item was created/updated
        Node prev, next;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
            this.timestamp = System.currentTimeMillis();
        }
    }

    private final int capacity;
    private final long expiryMillis;
    private final HashMap<K, Node> map;
    private Node head, tail;

    // Constructor [cite: 464]
    public LRUCache(int capacity, long expiryMillis) {
        this.capacity = capacity;
        this.expiryMillis = expiryMillis;
        this.map = new HashMap<>();
    }

    // 2. GET Method: Retrieve value, check expiry, move to head (mark as used) [cite: 470]
    public V get(K key) {
        if (!map.containsKey(key)) return null;

        Node node = map.get(key);

        // Check if expired
        if (System.currentTimeMillis() - node.timestamp > expiryMillis) {
            removeNode(node);
            map.remove(key);
            return null;
        }

        moveToHead(node); // Mark as recently used
        return node.value;
    }

    // 3. PUT Method: Add or Update value [cite: 482]
    public void put(K key, V value) {
        if (map.containsKey(key)) {
            // Update existing node
            Node node = map.get(key);
            node.value = value;
            node.timestamp = System.currentTimeMillis(); // Refresh time
            moveToHead(node);
        } else {
            // Add new node
            if (map.size() >= capacity) {
                // Cache is full, remove the Least Recently Used (Tail) [cite: 491]
                map.remove(tail.key);
                removeNode(tail);
            }
            
            Node newNode = new Node(key, value);
            addNodeToHead(newNode);
            map.put(key, newNode);
        }
    }

    // --- Helper Methods for Doubly Linked List ---

    // Move an existing node to the front (Head) [cite: 516]
    private void moveToHead(Node node) {
        removeNode(node);
        addNodeToHead(node);
    }

    // Add a node right at the front (Head) [cite: 499]
    private void addNodeToHead(Node node) {
        node.next = head;
        node.prev = null;

        if (head != null) {
            head.prev = node;
        }
        head = node;

        if (tail == null) {
            tail = node;
        }
    }

    // Remove a node from the list (unlink it) [cite: 506]
    private void removeNode(Node node) {
        if (node.prev != null) {
            node.prev.next = node.next;
        } else {
            head = node.next; // Removing head
        }

        if (node.next != null) {
            node.next.prev = node.prev;
        } else {
            tail = node.prev; // Removing tail
        }
    }

    // Debugging helper to print current cache state [cite: 520]
    public void displayCache() {
        Node current = head;
        while (current != null) {
            System.out.print("[" + current.key + "=" + current.value + "] ");
            current = current.next;
        }
        System.out.println();
    }
}