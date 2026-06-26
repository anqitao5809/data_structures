import java.util.List;
import java.util.ArrayList; // import the ArrayList class

public class LinkedListDeque61B<T> implements Deque61B<T>{

    //private Node class
    private class Node {
        public Node prev;
        public T item;
        public Node next;

        public Node(){

        }
    }

    public Node sentinel;
    public int size;
    public Node last;

    //constructor
    public LinkedListDeque61B() {
        sentinel = new Node();
        sentinel.item = null;
        sentinel.prev = sentinel;
        sentinel.next = sentinel;

        last = sentinel.prev;

        size = 0;
    }

    public static void main(String[] args){
        Deque61B<Integer> lld  = new LinkedListDeque61B<>();
        lld.addLast(0);
        lld.addLast(1);
        lld.addFirst(-1);
    }

    /**
     * Add {@code x} to the front of the deque. Assumes {@code x} is never null.
     *
     * @param x item to add
     */
    @Override
    public void addFirst(T x) {
        Node first = new Node();
        first.item = x;

        first.next = sentinel.next;
        sentinel.next.prev = first;

        first.prev = sentinel;
        sentinel.next = first;

        last = sentinel.prev;

        size += 1;
    }

    /**
     * Add {@code x} to the back of the deque. Assumes {@code x} is never null.
     *
     * @param x item to add
     */
    @Override
    public void addLast(T x) {
        Node end = new Node();
        end.item = x;
        last.next = end;
        end.prev = last;

        sentinel.prev = end;
        end.next = sentinel;

        last = end;

        size += 1;
    }

    /**
     * Returns a List copy of the deque. Does not alter the deque.
     *
     * @return a new list copy of the deque.
     */
    @Override
    public List<T> toList() {
        List<T> list = new ArrayList<>();

        Node current = sentinel.next;
        while(current.item != null) {
            list.add(current.item);
            current = current.next;
        }

        return list;
    }

    /**
     * Returns if the deque is empty. Does not alter the deque.
     *
     * @return {@code true} if the deque has no elements, {@code false} otherwise.
     */
    @Override
    public boolean isEmpty() {
        if(this.size() == 0) {
            return true;
        }
        return false;
    }

    /**
     * Returns the size of the deque. Does not alter the deque.
     *
     * @return the number of items in the deque.
     */
    @Override
    public int size() {
        return size;
    }

    /**
     * Return the element at the front of the deque, if it exists.
     *
     * @return element, otherwise {@code null}.
     */
    @Override
    public T getFirst() {
        if (this.size() == 0) {
            return null;
        }
        return sentinel.next.item;
    }

    /**
     * Return the element at the back of the deque, if it exists.
     *
     * @return element, otherwise {@code null}.
     */
    @Override
    public T getLast() {
        if (this.size() == 0) {
            return null;
        }
        return sentinel.prev.item;
    }

    /**
     * Remove and return the element at the front of the deque, if it exists.
     *
     * @return removed element, otherwise {@code null}.
     */
    @Override
    public T removeFirst() {
        if (this.size() == 0) {
            return null;
        }
        T temp = sentinel.next.item;
        sentinel.next.prev = null;
        sentinel.next = sentinel.next.next;
        sentinel.next.prev.next = null;
        sentinel.next.prev = sentinel;

        size -= 1;
        return temp;
    }

    /**
     * Remove and return the element at the back of the deque, if it exists.
     *
     * @return removed element, otherwise {@code null}.
     */
    @Override
    public T removeLast() {
        if (this.size() == 0) {
            return null;
        }

        T temp = sentinel.prev.item;
        sentinel.prev.next = null;
        sentinel.prev = sentinel.prev.prev;
        sentinel.prev.next.prev = null;
        sentinel.prev.next = sentinel;

        last = sentinel.prev;

        size -= 1;

        return temp;
    }

    /**
     * The Deque61B abstract data type does not typically have a get method,
     * but we've included this extra operation to provide you with some
     * extra programming practice. Gets the element, iteratively. Returns
     * null if index is out of bounds. Does not alter the deque.
     *
     * @param index index to get
     * @return element at {@code index} in the deque
     */
    @Override
    public T get(int index) {
        if (index < 0 || index >= this.size()) {
            return null;
        }
        Node current = sentinel.next;
        while (index > 0) {
            current = current.next;
            index -= 1;
        }
        return current.item;
    }

    /**
     * This method technically shouldn't be in the interface, but it's here
     * to make testing nice. Gets an element, recursively. Returns null if
     * index is out of bounds. Does not alter the deque.
     *
     * @param index index to get
     * @return element at {@code index} in the deque
     */
    @Override

    public T getRecursive(int index) {
        if (index < 0 || index >= this.size()) {
            return null;
        }

        return helperRecursive(index, sentinel.next);
    }

    private T helperRecursive(int index, Node current) {
        if (index == 0) {
            return current.item;
        }
        return helperRecursive(index-1, current.next);
    }
}
