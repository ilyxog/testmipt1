package ru.mipt.collections.array;

import java.util.Iterator;

public interface CustomList<E> extends Iterable<E> {
    
    void add(E element);

    
    E get(int index);

    
    E remove(int index);

    
    int size();

    
    boolean isEmpty();

    
    @Override
    Iterator<E> iterator();
}
