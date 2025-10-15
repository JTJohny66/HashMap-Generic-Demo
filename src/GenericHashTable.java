

import java.util.*;

public class GenericHashTable<K, V> implements Iterable<K> {

    private static final int DEFAULT_CAPACITY = 16;    // must be >= 1
    private static final double DEFAULT_LOAD_FACTOR = 0.75;

    private Node<K, V>[] table;
    private int size;
    private final double loadFactor;

    @SuppressWarnings("unchecked")
    public GenericHashTable() {
        this.table = (Node<K, V>[]) new Node[DEFAULT_CAPACITY];
        this.loadFactor = DEFAULT_LOAD_FACTOR;
        this.size = 0;
    }

    @SuppressWarnings("unchecked")
    public GenericHashTable(int initialCapacity, double loadFactor) {
        if (initialCapacity < 1) throw new IllegalArgumentException("Capacity must be >= 1");
        if (!(loadFactor > 0.0)) throw new IllegalArgumentException("Load factor must be > 0");
        // round capacity up to a power of two for better spread with bitmasking (optional)
        int cap = 1;
        while (cap < initialCapacity) cap <<= 1;
        this.table = (Node<K, V>[]) new Node[cap];
        this.loadFactor = loadFactor;
        this.size = 0;
    }

    private static final class Node<K, V> {
        final K key;
        V value;
        Node<K, V> next;

        Node(K k, V v, Node<K, V> n) {
            this.key = k;
            this.value = v;
            this.next = n;
        }
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }


    public V put(K key, V value) {
        Objects.requireNonNull(key, "Null keys are not supported");
        if ((size + 1.0) / table.length > loadFactor) {
            resize(table.length << 1);
        }
        return putInternal(table, key, value);
    }

    private int indexFor(Object key, int capacity) {
        // & 0x7fffffff ensures non-negative; capacity is power of two, so (hash & (capacity-1)) is OK.
        int h = key.hashCode();
        // spread (xorshift) to reduce clumping for poor hashCodes:
        h ^= (h >>> 16);
        return (capacity - 1) & h;
    }

    private V putInternal(Node<K, V>[] tab, K key, V value) {
        int idx = indexFor(key, tab.length);
        Node<K, V> head = tab[idx];

        for (Node<K, V> n = head; n != null; n = n.next) {
            if (Objects.equals(n.key, key)) {
                V old = n.value;
                n.value = value;
                return old;
            }
        }
        tab[idx] = new Node<>(key, value, head);
        size++;
        return null;
    }


    public V get(Object key) {
        Objects.requireNonNull(key, "Null keys are not supported");
        int idx = indexFor(key, table.length);
        for (Node<K, V> n = table[idx]; n != null; n = n.next) {
            if (Objects.equals(n.key, key)) {
                return n.value;
            }
        }
        return null;
    }

    public boolean containsKey(Object key) {
        return get(key) != null || (getEntry(key) != null);
    }

    private Node<K, V> getEntry(Object key) {
        Objects.requireNonNull(key, "Null keys are not supported");
        int idx = indexFor(key, table.length);
        for (Node<K, V> n = table[idx]; n != null; n = n.next) {
            if (Objects.equals(n.key, key)) {
                return n;
            }
        }
        return null;
    }

    /** Removes entry for key if present. Returns previous value or null if missing. */
    public V remove(Object key) {
        Objects.requireNonNull(key, "Null keys are not supported");
        int idx = indexFor(key, table.length);
        Node<K, V> prev = null;
        Node<K, V> n = table[idx];

        while (n != null) {
            if (Objects.equals(n.key, key)) {
                if (prev == null) {
                    table[idx] = n.next;
                } else {
                    prev.next = n.next;
                }
                size--;
                return n.value;
            }
            prev = n;
            n = n.next;
        }
        return null;
    }


    @SuppressWarnings("unchecked")
    public void clear() {
        this.table = (Node<K, V>[]) new Node[DEFAULT_CAPACITY];
        this.size = 0;
    }

    @SuppressWarnings("unchecked")
    private void resize(int newCapacity) {
        Node<K, V>[] newTab = (Node<K, V>[]) new Node[newCapacity];
        // Rehash all nodes
        for (Node<K, V> head : table) {
            for (Node<K, V> n = head; n != null; ) {
                Node<K, V> next = n.next;
                int idx = indexFor(n.key, newCapacity);
                n.next = newTab[idx];
                newTab[idx] = n;
                n = next;
            }
        }
        table = newTab;
    }


    public Iterable<K> keys() {
        List<K> list = new ArrayList<>(size);
        for (Node<K, V> head : table) {
            for (Node<K, V> n = head; n != null; n = n.next) {
                list.add(n.key);
            }
        }
        return list;
    }


    @Override
    public Iterator<K> iterator() {
        return keys().iterator();
    }


    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Node<K, V> head : table) {
            for (Node<K, V> n = head; n != null; n = n.next) {
                if (!first) sb.append(", ");
                first = false;
                sb.append(n.key).append("=").append(n.value);
            }
        }
        sb.append("}");
        return sb.toString();
    }
}
