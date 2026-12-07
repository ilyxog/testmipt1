package ru.mipt.collections.student;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.*;

class StudentRegistryTest {
    private Student student(int id, String name, double grade) {
        return new Student(id, name, grade);
    }

    @Test
    void studentValidatesFields() {
        assertThrows(IllegalArgumentException.class, () -> student(0, "Ann", 5));
        assertThrows(IllegalArgumentException.class, () -> student(1, " ", 5));
        assertThrows(IllegalArgumentException.class, () -> student(1, "Ann", 11));
    }

    @Test
    void createsMaps() {
        ArrayList<Student> students = new ArrayList<>();
        students.add(student(2, "Bob", 8));
        students.add(student(5, "Ann", 9));
        HashMap<Integer, Student> hashMap = StudentRegistry.createHashMap(students);
        TreeMap<Integer, Student> treeMap = StudentRegistry.createDescendingTreeMap(students);
        assertEquals(2, hashMap.size());
        assertEquals(5, treeMap.firstKey());
        assertEquals(2, treeMap.lastKey());
    }

    @Test
    void findsStudentsInInclusiveRange() {
        HashMap<Integer, Student> students = new HashMap<>();
        Student low = student(1, "A", 4);
        Student middle = student(2, "B", 6);
        Student high = student(3, "C", 8);
        students.put(1, low);
        students.put(2, middle);
        students.put(3, high);

        ArrayList<Student> result = StudentRegistry.findStudentsByGradeRange(students, 4, 8);
        assertEquals(3, result.size());
        assertTrue(result.contains(low));
        assertTrue(result.contains(middle));
        assertTrue(result.contains(high));
        result.clear();
        assertEquals(3, students.size());
    }

    @Test
    void gradeRangeCanBeEmptyAndRejectsInvalidValues() {
        assertTrue(StudentRegistry.findStudentsByGradeRange(new HashMap<>(), 0, 10).isEmpty());
        assertThrows(IllegalArgumentException.class,
                () -> StudentRegistry.findStudentsByGradeRange(new HashMap<>(), 8, 3));
        assertThrows(IllegalArgumentException.class,
                () -> StudentRegistry.findStudentsByGradeRange(new HashMap<>(), -1, 3));
        assertThrows(IllegalArgumentException.class,
                () -> StudentRegistry.findStudentsByGradeRange(new HashMap<>(), 2, 11));
    }

    @Test
    void returnsTopStudentsByDescendingId() {
        TreeMap<Integer, Student> students = StudentRegistry.createDescendingTreeMap(
                java.util.List.of(student(2, "B", 7), student(5, "E", 9), student(3, "C", 8)));
        ArrayList<Student> result = StudentRegistry.getTopNStudentsById(students, 2);
        assertEquals(5, result.get(0).id());
        assertEquals(3, result.get(1).id());
        assertEquals(3, students.size());
    }

    @Test
    void topNHandlesBoundaries() {
        TreeMap<Integer, Student> students = StudentRegistry.createDescendingTreeMap(
                java.util.List.of(student(1, "A", 5)));
        assertTrue(StudentRegistry.getTopNStudentsById(students, 0).isEmpty());
        assertEquals(1, StudentRegistry.getTopNStudentsById(students, 5).size());
        assertThrows(IllegalArgumentException.class,
                () -> StudentRegistry.getTopNStudentsById(students, -1));
    }
}
