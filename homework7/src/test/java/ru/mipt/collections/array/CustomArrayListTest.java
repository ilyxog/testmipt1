package ru.mipt.collections.array;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Iterator;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class CustomArrayListTest {
    @Test
    void startsEmpty() {
        CustomArrayList<Integer> list = new CustomArrayList<>();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    void addsElementsInOrderAndGrows() {
        CustomArrayList<Integer> list = new CustomArrayList<>();
        for (int i = 0; i < 25; i++) list.add(i);
        assertEquals(25, list.size());
        for (int i = 0; i < 25; i++) assertEquals(i, list.get(i));
    }

    @Test
    void getsElementsAtDifferentIndexes() {
        CustomArrayList<String> list = new CustomArrayList<>();
        list.add("a");
        list.add("b");
        list.add("c");
        assertEquals("a", list.get(0));
        assertEquals("b", list.get(1));
        assertEquals("c", list.get(2));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 2})
    void getChecksIndex(int index) {
        CustomArrayList<Integer> list = new CustomArrayList<>();
        list.add(1);
        list.add(2);
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(index));
    }

    @Test
    void removesFirstMiddleAndLast() {
        CustomArrayList<Integer> list = new CustomArrayList<>();
        for (int i = 0; i < 5; i++) list.add(i);
        assertEquals(0, list.remove(0));
        assertEquals(3, list.remove(2));
        assertEquals(4, list.remove(2));
        assertEquals(2, list.size());
        assertEquals(1, list.get(0));
        assertEquals(2, list.get(1));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 2})
    void removeChecksIndex(int index) {
        CustomArrayList<Integer> list = new CustomArrayList<>();
        list.add(1);
        list.add(2);
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(index));
    }

    @Test
    void rejectsNull() {
        CustomArrayList<Integer> list = new CustomArrayList<>();
        assertThrows(NullPointerException.class, () -> list.add(null));
    }

    @Test
    void iteratorReturnsElementsInOrder() {
        CustomArrayList<Integer> list = new CustomArrayList<>();
        list.add(1);
        list.add(2);
        list.add(3);
        Iterator<Integer> iterator = list.iterator();
        assertEquals(1, iterator.next());
        assertEquals(2, iterator.next());
        assertEquals(3, iterator.next());
        assertFalse(iterator.hasNext());
        assertThrows(NoSuchElementException.class, iterator::next);
    }

    @Test
    void zeroCapacityGrows() {
        CustomArrayList<Integer> list = new CustomArrayList<>(0);
        list.add(1);
        assertEquals(1, list.get(0));
    }
}
