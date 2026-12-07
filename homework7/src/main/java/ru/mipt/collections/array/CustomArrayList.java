package ru.mipt.collections.array;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/** A dynamic array implementation of {@link CustomList}. */
public class CustomArrayList<E> implements CustomList<E> {
    private static final int DEFAULT_CAPACITY = 10;
    private Object[] elements;
    private int size;

    /** Creates an empty list with the default capacity. */
    public CustomArrayList() {
        elements = new Object[DEFAULT_CAPACITY];
    }

    /** Creates an empty list with the given initial capacity. */
    public CustomArrayList(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Capacity cannot be negative");
        }
        elements = new Object[capacity];
    }

    /** Adds a non-null element to the end of the list. */
    @Override
    public void add(E element) {
        Objects.requireNonNull(element);
        if (size == elements.length) {
            grow();
        }
        elements[size++] = element;
    }

    /** Returns the element at the given index. */
    @Override
    @SuppressWarnings("unchecked")
    public E get(int index) {
        checkIndex(index);
        return (E) elements[index];
    }

    /** Removes and returns the element at the given index. */
    @Override
    @SuppressWarnings("unchecked")
    public E remove(int index) {
        checkIndex(index);
        E removed = (E) elements[index];
        int moved = size - index - 1;
        if (moved > 0) {
            System.arraycopy(elements, index + 1, elements, index, moved);
        }
        elements[--size] = null;
        return removed;
    }

    /** Returns the number of elements. */
    @Override
    public int size() {
        return size;
    }

    /** Returns whether the list is empty. */
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    /** Returns an iterator over the elements. */
    @Override
    public Iterator<E> iterator() {
        return new Iterator<>() {
            private int index;

            @Override
            public boolean hasNext() {
                return index < size;
            }

            @Override
            @SuppressWarnings("unchecked")
            public E next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                return (E) elements[index++];
            }
        };
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size);
        }
    }

    private void grow() {
        int newCapacity = elements.length == 0 ? 1 : (int) Math.ceil(elements.length * 1.5);
        Object[] newElements = new Object[newCapacity];
        System.arraycopy(elements, 0, newElements, 0, size);
        elements = newElements;
    }
}
