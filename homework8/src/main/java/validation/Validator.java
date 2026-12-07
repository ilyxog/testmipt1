package validation;

import validation.annotation.Email;
import validation.annotation.NotNull;
import validation.annotation.Range;
import validation.annotation.Size;
import validation.exception.ValidationConfigurationException;
import validation.model.ValidationError;
import validation.model.ValidationResult;

import java.lang.reflect.Field;
import java.lang.reflect.InaccessibleObjectException;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Validator {
    private Validator() {
    }

    public static ValidationResult validate(Object object) {
        Objects.requireNonNull(object, "object");

        List<ValidationError> errors = new ArrayList<>();
        Class<?> currentClass = object.getClass();

        while (currentClass != null && currentClass != Object.class) {
            for (Field field : currentClass.getDeclaredFields()) {
                int modifiers = field.getModifiers();
                if (Modifier.isStatic(modifiers) || field.isSynthetic()) {
                    continue;
                }

                NotNull notNull = field.getAnnotation(NotNull.class);
                Size size = field.getAnnotation(Size.class);
                Range range = field.getAnnotation(Range.class);
                Email email = field.getAnnotation(Email.class);

                if (notNull == null && size == null && range == null && email == null) {
                    continue;
                }

                validateConfiguration(field, size, range, email);

                Object value = readValue(object, field);

                if (notNull != null && value == null && !field.getType().isPrimitive()) {
                    addError(errors, field, "NotNull", notNull.message());
                }

                if (size != null && value != null) {
                    int length = ((CharSequence) value).length();
                    if (length < size.min() || length > size.max()) {
                        addError(errors, field, "Size", size.message());
                    }
                }

                if (range != null && value != null) {
                    double number = ((Number) value).doubleValue();
                    if (Double.isNaN(number) || number < range.min() || number > range.max()) {
                        addError(errors, field, "Range", range.message());
                    }
                }

                if (email != null && value != null && !isValidEmail((CharSequence) value)) {
                    addError(errors, field, "Email", email.message());
                }
            }

            currentClass = currentClass.getSuperclass();
        }

        return new ValidationResult(errors);
    }

    private static void validateConfiguration(Field field, Size size, Range range, Email email) {
        Class<?> type = field.getType();

        if (size != null) {
            if (size.min() < 0 || size.min() > size.max()) {
                throw configurationError(field, "@Size has invalid bounds");
            }
            if (!CharSequence.class.isAssignableFrom(type)) {
                throw configurationError(field, "@Size requires a CharSequence field");
            }
        }

        if (range != null) {
            if (Double.isNaN(range.min()) || Double.isNaN(range.max())
                    || !Double.isFinite(range.min()) || !Double.isFinite(range.max())
                    || range.min() > range.max()) {
                throw configurationError(field, "@Range has invalid bounds");
            }
            if (!isNumericType(type)) {
                throw configurationError(field, "@Range requires a numeric field");
            }
        }

        if (email != null && !CharSequence.class.isAssignableFrom(type)) {
            throw configurationError(field, "@Email requires a CharSequence field");
        }
    }

    private static boolean isNumericType(Class<?> type) {
        if (type.isPrimitive()) {
            return type == byte.class || type == short.class || type == int.class
                    || type == long.class || type == float.class || type == double.class;
        }
        return Number.class.isAssignableFrom(type);
    }

    private static Object readValue(Object object, Field field) {
        try {
            if (!field.trySetAccessible()) {
                throw configurationError(field, "Field is not accessible");
            }
            return field.get(object);
        } catch (IllegalAccessException | InaccessibleObjectException exception) {
            throw new ValidationConfigurationException(
                    "Cannot access field " + field.getDeclaringClass().getName()
                            + "." + field.getName(),
                    exception
            );
        }
    }

    private static boolean isValidEmail(CharSequence value) {
        String email = value.toString();
        if (email.isBlank() || email.chars().anyMatch(Character::isWhitespace)) {
            return false;
        }

        int at = email.indexOf('@');
        return at > 0
                && at == email.lastIndexOf('@')
                && at < email.length() - 1
                && email.indexOf('.', at + 1) > at + 1
                && email.indexOf('.', at + 1) < email.length() - 1;
    }

    private static void addError(List<ValidationError> errors, Field field,
                                 String annotationName, String message) {
        errors.add(new ValidationError(field.getName(), annotationName, message));
    }

    private static ValidationConfigurationException configurationError(Field field, String reason) {
        return new ValidationConfigurationException(
                reason + ": " + field.getDeclaringClass().getName() + "." + field.getName()
        );
    }
}
