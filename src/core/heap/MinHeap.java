package core.heap;

import java.util.Arrays;
import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.Objects;

public class MinHeap<T> {
    private static final int DEFAULT_CAPACITY = 16;
    private Object[] elements;
    private int size;
    private final Comparator<? super T> comparator;

    public MinHeap(Comparator<? super T> comparator) {
        this(DEFAULT_CAPACITY, comparator);
    }

    public MinHeap(int initialCapacity, Comparator<? super T> comparator) {
        if (initialCapacity < 1) throw new IllegalArgumentException();
        this.comparator = Objects.requireNonNull(comparator);
        this.elements = new Object[initialCapacity];
    }

    public void push(T value) {
        Objects.requireNonNull(value);
        ensureCapacity();
        elements[size] = value;
        siftUp(size);
        size++;
    }

    public T peek() {
        if (size == 0) throw new NoSuchElementException();
        return elementAt(0);
    }

    public T pop() {
        if (size == 0) throw new NoSuchElementException();
        T result = elementAt(0);
        int last = size - 1;
        elements[0] = elements[last];
        elements[last] = null;
        size--;
        if (size > 0) siftDown(0);
        return result;
    }

    public int size() { return size; }

    public boolean isEmpty() { return size == 0; }

    private void ensureCapacity() {
        if (size == elements.length) {
            if (elements.length > Integer.MAX_VALUE / 2) throw new IllegalStateException();
            elements = Arrays.copyOf(elements, elements.length * 2);
        }
    }

    private void siftUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (comparator.compare(elementAt(index), elementAt(parent)) >= 0) break;
            swap(index, parent);
            index = parent;
        }
    }

    private void siftDown(int index) {
        while (true) {
            int left = index * 2 + 1;
            int right = left + 1;
            int smallest = index;
            if (left < size && comparator.compare(elementAt(left), elementAt(smallest)) < 0) smallest = left;
            if (right < size && comparator.compare(elementAt(right), elementAt(smallest)) < 0) smallest = right;
            if (smallest == index) return;
            swap(index, smallest);
            index = smallest;
        }
    }

    private void swap(int first, int second) {
        Object temp = elements[first];
        elements[first] = elements[second];
        elements[second] = temp;
    }

    @SuppressWarnings("unchecked")
    private T elementAt(int index) { return (T) elements[index]; }
}
