package ru.mipt.collections.experiment;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.function.Supplier;

public class CollectionPerformanceExperiment {
    private static final int ELEMENTS = 10_000;
    private static final int WARMUPS = 2;
    private static final int RUNS = 5;
    private static volatile long checksum;

    private interface Operation {
        long run(List<Integer> list);
    }

    public static void main(String[] args) {
        System.out.printf("%-24s %10s %16s %16s%n", "Операция", "Элементы", "ArrayList, мс", "LinkedList, мс");
        measure("Добавление в конец", ArrayList::new, list -> {
            for (int i = 0; i < ELEMENTS; i++) list.add(i);
            return list.size();
        }, LinkedList::new, list -> {
            for (int i = 0; i < ELEMENTS; i++) list.add(i);
            return list.size();
        });

        measure("Добавление в начало", ArrayList::new, list -> {
            for (int i = 0; i < ELEMENTS; i++) list.add(0, i);
            return list.size();
        }, LinkedList::new, list -> {
            for (int i = 0; i < ELEMENTS; i++) list.add(0, i);
            return list.size();
        });

        measure("Вставка в середину", () -> filled(new ArrayList<>()), list -> {
            for (int i = 0; i < ELEMENTS; i++) list.add(list.size() / 2, i);
            return list.size();
        }, () -> filled(new LinkedList<>()), list -> {
            for (int i = 0; i < ELEMENTS; i++) list.add(list.size() / 2, i);
            return list.size();
        });

        measure("Доступ по индексу", () -> filled(new ArrayList<>()), list -> {
            long sum = 0;
            for (int i = 0; i < list.size(); i++) sum += list.get(i);
            return sum;
        }, () -> filled(new LinkedList<>()), list -> {
            long sum = 0;
            for (int i = 0; i < list.size(); i++) sum += list.get(i);
            return sum;
        });

        measure("Удаление с начала", () -> filled(new ArrayList<>()), list -> {
            long sum = 0;
            while (!list.isEmpty()) sum += list.remove(0);
            return sum;
        }, () -> filled(new LinkedList<>()), list -> {
            long sum = 0;
            while (!list.isEmpty()) sum += list.remove(0);
            return sum;
        });

        measure("Удаление с конца", () -> filled(new ArrayList<>()), list -> {
            long sum = 0;
            while (!list.isEmpty()) sum += list.remove(list.size() - 1);
            return sum;
        }, () -> filled(new LinkedList<>()), list -> {
            long sum = 0;
            while (!list.isEmpty()) sum += list.remove(list.size() - 1);
            return sum;
        });
    }

    private static List<Integer> filled(List<Integer> list) {
        for (int i = 0; i < ELEMENTS; i++) list.add(i);
        return list;
    }

    private static void measure(String name, Supplier<List<Integer>> arrayFactory,
                                Operation arrayOperation, Supplier<List<Integer>> linkedFactory,
                                Operation linkedOperation) {
        long arrayTime = run(arrayFactory, arrayOperation);
        long linkedTime = run(linkedFactory, linkedOperation);
        System.out.printf("%-24s %10d %16.3f %16.3f%n", name, ELEMENTS,
                arrayTime / 1_000_000.0, linkedTime / 1_000_000.0);
    }

    private static long run(Supplier<List<Integer>> factory, Operation operation) {
        for (int i = 0; i < WARMUPS; i++) {
            List<Integer> list = factory.get();
            checksum += operation.run(list);
        }

        long[] times = new long[RUNS];
        for (int i = 0; i < RUNS; i++) {
            List<Integer> list = factory.get();
            long start = System.nanoTime();
            checksum += operation.run(list);
            times[i] = System.nanoTime() - start;
        }

        java.util.Arrays.sort(times);
        return times[RUNS / 2];
    }
}
