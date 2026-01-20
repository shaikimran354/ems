package com.lrucache;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("Starting LRU Cache Test...");

        // Create Cache: Capacity = 3, Expiry = 2000ms (2 seconds)
        LRUCache<Integer, String> cache = new LRUCache<>(3, 2000);

        // 1. Fill the cache
        System.out.println("Adding 1, 2, 3...");
        cache.put(1, "One");
        cache.put(2, "Two");
        cache.put(3, "Three");
        cache.displayCache(); 
        // Expected: [3=Three] [2=Two] [1=One] (Most recent is 3)

        // 2. Access an old item (1)
        System.out.println("Accessing key 1...");
        cache.get(1);
        cache.displayCache();
        // Expected: [1=One] [3=Three] [2=Two] (1 moves to front)

        // 3. Add a 4th item (should evict the tail, which is now 2)
        System.out.println("Adding key 4 (evicts key 2)...");
        cache.put(4, "Four");
        cache.displayCache();
        // Expected: [4=Four] [1=One] [3=Three]

        // 4. Test Expiry
        System.out.println("Sleeping for 3 seconds to test expiry...");
        Thread.sleep(3000);

        System.out.println("Trying to get key 1 (should be expired): " + cache.get(1));
        // Expected: null

        System.out.println("Adding key 5...");
        cache.put(5, "Five");
        cache.displayCache();
        
        System.out.println("=== Code Execution Successful ===");
    }
}