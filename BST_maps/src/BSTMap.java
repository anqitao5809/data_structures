import java.util.Iterator;
import java.util.Set;

public class BSTMap<K extends Comparable<K>, V> implements Map61B<K, V> {
    private Node root;
    private int size;

    public BSTMap() {
        root = null;
        size = 0;
    }

    private class Node {
        private K key;
        private V value;
        private Node left;
        private Node right;

        public Node(K nodeKey, V nodeValue) {
            key = nodeKey;
            value = nodeValue;
            left = null;
            right = null;
        }

//        public K getKey() {
//            return key;
//        }
//
//        public V getValue() {
//            return value;
//        }
//
//        public void setKey(K key) {
//            this.key = key;
//        }
//
//        public void setValue(V value) {
//            this.value = value;
//        }
//
//        public void setLeft(Node left) {
//            this.left = left;
//        }
//
//        public void setRight(Node right) {
//            this.right = right;
//        }
//
//        public Node getLeft() {
//            return left;
//        }
//
//        public Node getRight() {
//            return right;
//        }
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
        root = putRecurse(root, key, value);
    }

    private Node putRecurse(Node r, K k, V v) {
        if (r == null) {
            size += 1;
            return new Node(k, v);
        }
        int compare = k.compareTo(r.key);
        if (compare < 0) {
            r.left = putRecurse(r.left, k, v);
        } else if (compare > 0) {
            r.right = putRecurse(r.right, k, v);
        } else {
            r.value = v;
        } return r;
    }

    /**
     * Returns the value to which the specified key is mapped, or null if this
     * map contains no mapping for the key.
     *
     * @param key
     */
    @Override
    public V get(K key) {
        return getRecurse(root, key);
    }

    private V getRecurse(Node r, K k) {
        if (r == null) {
            return null;
        }
        int compare = k.compareTo(r.key);
        if (compare == 0) {
            return r.value;
        } else if (compare > 0) {
            return getRecurse(r.right, k);
        } else {
            return getRecurse(r.left, k);
        }
    }

    /**
     * Returns whether this map contains a mapping for the specified key.
     *
     * @param key
     */
    @Override
    public boolean containsKey(K key) {
        return containRecurse(root, key);
    }

    private boolean containRecurse(Node r, K k){
        if (r == null) {
            return false;
        }
        int compare = k.compareTo(r.key);
        if (compare < 0) {
            return containRecurse(r.left, k);
        } else if (compare > 0) {
            return containRecurse(r.right, k);
        } else {
            return true;
        }
    }

    /**
     * Returns the number of key-value mappings in this map.
     */
    @Override
    public int size() {
        return size;
    }

    /**
     * Removes every mapping from this map.
     */
    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    /**
     * Returns a Set view of the keys contained in this map. Not required for Lab 7.
     * If you don't implement this, throw an UnsupportedOperationException.
     */
    @Override
    public Set<K> keySet() {
        throw new UnsupportedOperationException();
    }

    /**
     * Removes the mapping for the specified key from this map if present,
     * or null if there is no such mapping.
     * Not required for Lab 7. If you don't implement this, throw an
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
        throw new UnsupportedOperationException();
    }
}
