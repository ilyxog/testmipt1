package ru.mipt.collections.array;

import java.util.Iterator;

/** A simple list interface. */
public interface CustomList<E> extends Iterable<E> {
    /** Adds an element to the end of the list. */
    void add(E element);

    /** Returns the element at the given index. */
    E get(int index);

    /** Removes and returns the element at the given index. */
    E remove(int index);

    /** Returns the number of elements. */
    int size();

    /** Returns whether the list is empty. */
    boolean isEmpty();

    /** Returns an iterator over the elements. */
    @Override
    Iterator<E> iterator();
}
