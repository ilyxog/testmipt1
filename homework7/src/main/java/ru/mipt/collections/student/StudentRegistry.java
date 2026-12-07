package ru.mipt.collections.student;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

public class StudentRegistry {
    /** Creates a map with student identifiers as keys. */
    public static HashMap<Integer, Student> createHashMap(Iterable<Student> students) {
        HashMap<Integer, Student> result = new HashMap<>();
        for (Student student : students) {
            result.put(student.id(), student);
        }
        return result;
    }

    /** Creates a map ordered by student identifiers in descending order. */
    public static TreeMap<Integer, Student> createDescendingTreeMap(Iterable<Student> students) {
        TreeMap<Integer, Student> result = new TreeMap<>((a, b) -> b.compareTo(a));
        for (Student student : students) {
            result.put(student.id(), student);
        }
        return result;
    }

    /** Returns students whose grades belong to the inclusive range. */
    public static ArrayList<Student> findStudentsByGradeRange(
            Map<Integer, Student> students, double minGrade, double maxGrade) {
        if (!Double.isFinite(minGrade) || !Double.isFinite(maxGrade)
                || minGrade < 0.0 || maxGrade > 10.0 || minGrade > maxGrade) {
            throw new IllegalArgumentException("Invalid grade range");
        }

        ArrayList<Student> result = new ArrayList<>();
        for (Student student : students.values()) {
            if (student.grade() >= minGrade && student.grade() <= maxGrade) {
                result.add(student);
            }
        }
        return result;
    }

    /** Returns up to {@code n} students from a map ordered by descending identifier. */
    public static ArrayList<Student> getTopNStudentsById(NavigableMap<Integer, Student> students, int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n cannot be negative");
        }

        ArrayList<Student> result = new ArrayList<>();
        for (Student student : students.values()) {
            if (result.size() == n) {
                break;
            }
            result.add(student);
        }
        return result;
    }
}
