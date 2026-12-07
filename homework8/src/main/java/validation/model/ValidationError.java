package validation.model;

import java.util.Objects;

public record ValidationError(String fieldName, String annotationName, String message) {
    public ValidationError {
        Objects.requireNonNull(fieldName, "fieldName");
        Objects.requireNonNull(annotationName, "annotationName");
        Objects.requireNonNull(message, "message");
    }
}
