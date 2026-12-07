package ru.mipt.generics;

public class ArrayUtils {
    public static <T> int findFirst(T[] array, T element) {
        if (array == null) {
            return -1;
        }

        for (int i = 0; i < array.length; i++) {
            if (element == null ? array[i] == null : element.equals(array[i])) {
                return i;
            }
        }

        return -1;
    }

    public static void main(String[] args) {
        String[] names = {"Alice", "Bob", "Charlie"};
        System.out.println(findFirst(names, "Bob"));

        System.out.println(findFirst(names, "David"));
        System.out.println(findFirst(null, "Bob"));

        String[] values = {"first", null, "last"};
        System.out.println(findFirst(values, null));
        System.out.println(findFirst(values, "last"));
    }
}
