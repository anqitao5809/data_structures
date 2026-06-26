package hashmap;

import java.util.*;

/**
 *  A hash table-backed Map implementation.
 *
 *  Assumes null keys will never be inserted, and does not resize down upon remove().
 *  @author YOUR NAME HERE
 */
public class MyHashMap<K, V> implements Map61B<K, V> {

    /**
     * Protected helper class to store key/value pairs
     * The protected qualifier allows subclass access
     */
    protected class Node {
        K key;
        V value;

        Node(K k, V v) {
            key = k;
            value = v;
        }
    }

    /* Instance Variables */
    private Collection<Node>[] buckets;
    private double loadFactor;
    private int size;
    private final int defaultCapacity = 16;
    private final double defaultLoadFactor = 0.75;
    // You should probably define some more!

    /** Constructors */
    public MyHashMap() {
        size = 0;
        buckets = new Collection[defaultCapacity];
        for (int i = 0; i < defaultCapacity; i++) {
            buckets[i] = createBucket();
        }
        loadFactor = defaultLoadFactor;
    }

    public MyHashMap(int initialCapacity) {
        size = 0;
        buckets = new Collection[initialCapacity];
        for (int i = 0; i < initialCapacity; i++) {
            buckets[i] = createBucket();
        }
        loadFactor = defaultLoadFactor;
    }

    /**
     * MyHashMap constructor that creates a backing array of initialCapacity.
     * The load factor (# items / # buckets) should always be <= loadFactor
     *
     * @param initialCapacity initial size of backing array
     * @param loadFactor maximum load factor
     */
    public MyHashMap(int initialCapacity, double loadFactor) {
        size = 0;
        buckets = new Collection[initialCapacity];
        for (int i = 0; i < initialCapacity; i++) {
            buckets[i] = createBucket();
        }
        this.loadFactor = loadFactor;
    }

    /**
     * Returns a data structure to be a hash table bucket
     *
     * The only requirements of a hash table bucket are that we can:
     *  1. Insert items (`add` method)
     *  2. Remove items (`remove` method)
     *  3. Iterate through items (`iterator` method)
     *  Note that this is referring to the hash table bucket itself,
     *  not the hash map itself.
     *
     * Each of these methods is supported by java.util.Collection,
     * Most data structures in Java inherit from Collection, so we
     * can use almost any data structure as our buckets.
     *
     * Override this method to use different data structures as
     * the underlying bucket type
     *
     * BE SURE TO CALL THIS FACTORY METHOD INSTEAD OF CREATING YOUR
     * OWN BUCKET DATA STRUCTURES WITH THE NEW OPERATOR!
     */
    protected Collection<Node> createBucket() {
        return new LinkedList<>();
    }


    /**
     * Associates the specified value with the specified key in this map.
     * If the map already contains the specified key, replaces the key's mapping
     * with the value specified.
     *
     * @param key
     * @param value
     */
    @Override
    public void put(K key, V value) {
        int bucketIdx = Math.floorMod(key.hashCode(), buckets.length);
        for (Node node : buckets[bucketIdx]) {
            if (node.key.equals(key)) {
                node.value = value;
                return;
            }
        }
        buckets[bucketIdx].add(new Node(key, value));
        size += 1;

        resizeIfNecessary();
    }

    public void resizeIfNecessary() {
        if ((double) size / buckets.length > loadFactor) {
            Collection<Node>[] oldBuck = buckets;
            buckets = new Collection[buckets.length * 2];
            for (int i = 0; i < buckets.length; i++) {
                buckets[i] = createBucket();
            }
            for (Collection<Node> c : oldBuck) {
                for (Node n : c) {
                    int newIdx = Math.floorMod(n.key.hashCode(), buckets.length);
                    buckets[newIdx].add(n);
                }
            }
        }
    }

    /**
     * Returns the value to which the specified key is mapped, or null if this
     * map contains no mapping for the key.
     *
     * @param key
     */
    @Override
    public V get(K key) {
        if (containsKey(key)) {
            for (Collection<Node> c : buckets) {
                for (Node n : c) {
                    if (n.key.equals(key)) {
                        return n.value;
                    }
                }
            }
        }
        return null;
    }

    /**
     * Returns whether this map contains a mapping for the specified key.
     *
     * @param key
     */
    @Override
    public boolean containsKey(K key) {
        for (Collection<Node> c : buckets) {
            for (Node n : c) {
                if (n.key.equals(key)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Returns the number of key-value mappings in this map.
     */
    @Override
    public int size() {
        return this.size;
    }

    /**
     * Removes every mapping from this map.
     */
    @Override
    public void clear() {
        this.size = 0;
        this.buckets = new Collection[defaultCapacity];
        for (int i = 0; i < buckets.length; i++) {
            buckets[i] = createBucket();
        }
    }

    /**
     * Returns a Set view of the keys contained in this map. Not required for this lab.
     * If you don't implement this, throw an UnsupportedOperationException.
     */
    @Override
    public Set<K> keySet() {
        throw new UnsupportedOperationException();
    }

    /**
     * Removes the mapping for the specified key from this map if present,
     * or null if there is no such mapping.
     * Not required for this lab. If you don't implement this, throw an
     * UnsupportedOperationException.
     *
     * @param key
     */
    @Override
    public V remove(K key) {
        throw new UnsupportedOperationException();
    }

    /**
     * Returns an iterator over elements of type {@code T}.
     *
     * @return an Iterator.
     */
    @Override
    public Iterator<K> iterator() {
        return new HashIterator();
    }

    public class HashIterator implements Iterator<K> {

        private int totalNodesVisited;
        private int bucketIndex;
        private Iterator<Node> bucketIterator;

        public HashIterator() {
            bucketIndex = 0;
            totalNodesVisited = 0;
            if (!(buckets[0] == null) && !(buckets[0].isEmpty())) {
                bucketIterator = buckets[0].iterator();
            }
            jumpNextValidBucket();
        }
        /**
         * Returns {@code true} if the iteration has more elements.
         * (In other words, returns {@code true} if {@link #next} would
         * return an element rather than throwing an exception.)
         *
         * @return {@code true} if the iteration has more elements
         */
        @Override
        public boolean hasNext() {
            return totalNodesVisited < size();
        }

        /**
         * Returns the next element in the iteration.
         *
         * @return the next element in the iteration
         * @throws NoSuchElementException if the iteration has no more elements
         */
        @Override
        public K next() {
            if (bucketIterator.hasNext()) {
                totalNodesVisited += 1;
                return bucketIterator.next().key;
            } else if (hasNext()) {
                jumpNextValidBucket();
                totalNodesVisited += 1;
                return bucketIterator.next().key;
            } else {
                throw new NoSuchElementException();
            }
        }


        private void jumpNextValidBucket() {
            while (bucketIndex < buckets.length && (buckets[bucketIndex] == null || buckets[bucketIndex].isEmpty())) {
                bucketIndex += 1;
            }
            if (bucketIndex < buckets.length) {
                bucketIterator = buckets[bucketIndex].iterator();
            }
        }
    }

}
