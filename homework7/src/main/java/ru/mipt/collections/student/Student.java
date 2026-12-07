package ru.mipt.collections.student;

/** An immutable student record. */
public record Student(int id, String name, double grade) {
    public Student {
        if (id <= 0) {
            throw new IllegalArgumentException("Id must be positive");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        if (!Double.isFinite(grade) || grade < 0.0 || grade > 10.0) {
            throw new IllegalArgumentException("Grade must be between 0 and 10");
        }
    }
}
