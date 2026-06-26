import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ArrayDeque61B<T> implements Deque61B<T> {

    public T[] arr;
    public int nextFirst;
    public int nextLast;
    public int size;

    public ArrayDeque61B() {

        arr = (T[]) new Object[8];
        nextFirst = 0;
        nextLast = 1;
        size = 0;
    }

    private void moveForwardFirst(){
        if (nextFirst == 0) {
            nextFirst = arr.length - 1;
        }
        else {
            nextFirst -= 1;
        }
    }

    private void moveBackwardLast() {
        if (nextLast == arr.length -1) {
            nextLast = 0;
        }
        else {
            nextLast += 1;
        }
    }

    /**
     * Add {@code x} to the front of the deque. Assumes {@code x} is never null.
     *
     * @param x item to add
     */
    @Override
    public void addFirst(T x) {
        if (size == arr.length) {
            resize(size * 2);
        }
        arr[nextFirst] = x;
        size += 1;
        moveForwardFirst();
    }

    /**
     * Add {@code x} to the back of the deque. Assumes {@code x} is never null.
     *
     * @param x item to add
     */
    @Override
    public void addLast(T x) {
        if (size == arr.length) {
            resize(size * 2);
        }
        arr[nextLast] = x;
        size += 1;
        moveBackwardLast();
    }

    /**
     * Returns a List copy of the deque. Does not alter the deque.
     *
     * @return a new list copy of the deque.
     */
    @Override
    public List<T> toList() {
        List<T> lst = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            lst.add(get(i));
        }
        return lst;
    }

    /**
     * Returns if the deque is empty. Does not alter the deque.
     *
     * @return {@code true} if the deque has no elements, {@code false} otherwise.
     */
    @Override
    public boolean isEmpty() {
        if (size == 0) {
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

    private int nextToFirst() {
        int temp = nextFirst + 1;
        if (temp == arr.length) {
            return 0;
        }
        return temp;
    }

    private int inFrontOfLast() {
        int temp = nextLast - 1;
        if (temp == -1) {
            return arr.length -1;
        }
        return temp;
    }
    /**
     * Return the element at the front of the deque, if it exists.
     *
     * @return element, otherwise {@code null}.
     */
    @Override
    public T getFirst() {
        T item = arr[nextToFirst()];
        return item;
    }

    /**
     * Return the element at the back of the deque, if it exists.
     *
     * @return element, otherwise {@code null}.
     */
    @Override
    public T getLast() {
        T item = arr[inFrontOfLast()];
        return item;
    }

    /**
     * Remove and return the element at the front of the deque, if it exists.
     *
     * @return removed element, otherwise {@code null}.
     */
    @Override
    public T removeFirst() {
        if (isEmpty()) {
            return null;
        }
        T item = getFirst();
        arr[nextToFirst()] = null;
        nextFirst = nextToFirst();
        size -= 1;

        if (arr.length >= 16 && size <= 0.25 * arr.length) {
            resizeDown(arr.length/2);
        }
        return item;
    }

    /**
     * Remove and return the element at the back of the deque, if it exists.
     *
     * @return removed element, otherwise {@code null}.
     */
    @Override
    public T removeLast() {
        if (isEmpty()) {
            return null;
        }
        T item = getLast();
        arr[inFrontOfLast()] = null;
        nextLast = inFrontOfLast();
        size -= 1;

        if (arr.length >= 16 && size <= 0.25 * arr.length) {
            resizeDown(arr.length/2);
        }

        return item;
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
        if (index < 0 || index >= size) {
            return null;
        }
        return arr[(nextFirst + index + 1) % arr.length];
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
        throw new UnsupportedOperationException("No need to implement getRecursive for ArrayDeque61B.");
    }

    public void resize(int capacity) {
        T[] new_arr = (T[]) new Object[capacity];
        for (int i = 0; i < size; i++) {
            new_arr[i] = get(i);
        }
        nextFirst = new_arr.length - 1;
        nextLast = size;
        arr = new_arr;
    }

    public void resizeDown(int capacity) {
        T[] new_arr = (T[]) new Object[capacity];

        for (int i = 0; i < size; i++) {
            new_arr[i] = get(i);
        }

        arr = new_arr;
        nextFirst = capacity - 1;
        nextLast = size;

    }

    private class ArrayDequeIterator implements Iterator<T>{
        int pos;

        ArrayDequeIterator(){
            pos = 0;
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
            return pos < size;
        }

        /**
         * Returns the next element in the iteration.
         *
         * @return the next element in the iteration
         * @throws NoSuchElementException if the iteration has no more elements
         */
        @Override
        public T next() {
            T item = get(pos);
            pos += 1;
            return item;
        }
    }

    /**
     * Returns an iterator over elements of type {@code T}.
     *
     * @return an Iterator.
     */
    @Override
    public Iterator<T> iterator() {
        return new ArrayDequeIterator();
    }

    @Override
    public boolean equals(Object other){
        if (other instanceof ArrayDeque61B oarr) {
            if(oarr.size != this.size) {
                return false;
            }
            for (int i = 0; i < this.size; i++) {
                if (get(i) != oarr.get(i)) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    @Override
    public String toString(){
        if (size == 0){
            return "[]";
        }
        String ans = "[";
        for (int i = 0; i < size-1; i++) {
            ans += get(i);
            ans += ", ";
        }
        ans += get(size-1);
        ans += "]";

        return ans;
    }
}