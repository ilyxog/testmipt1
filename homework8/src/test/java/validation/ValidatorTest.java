package validation;

import org.junit.jupiter.api.Test;
import validation.annotation.Email;
import validation.annotation.NotNull;
import validation.annotation.Range;
import validation.annotation.Size;
import validation.exception.ValidationConfigurationException;
import validation.model.ValidationError;
import validation.model.ValidationResult;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ValidatorTest {
    @Test
    void validObjectHasNoErrors() {
        ValidationResult result = Validator.validate(new ValidUser());
        assertTrue(result.isValid());
        assertTrue(result.getErrors().isEmpty());
    }

    @Test
    void notNullFindsNullValue() {
        ValidationResult result = Validator.validate(new NotNullModel());
        assertEquals(List.of(new ValidationError("name", "NotNull", "required")),
                result.getErrors());
    }

    @Test
    void sizeFindsShortAndLongValues() {
        assertEquals("Size", onlyError(new SizeModel("a")).annotationName());
        assertEquals("Size", onlyError(new SizeModel("abcdef")).annotationName());
    }

    @Test
    void rangeFindsValuesOutsideBoundsAndNan() {
        assertEquals("Range", onlyError(new RangeModel(-1.0)).annotationName());
        assertEquals("Range", onlyError(new RangeModel(11.0)).annotationName());
        assertEquals("Range", onlyError(new RangeModel(Double.NaN)).annotationName());
    }

    @Test
    void emailFindsInvalidValues() {
        assertEquals("Email", onlyError(new EmailModel("not-an-email")).annotationName());
        assertEquals("Email", onlyError(new EmailModel("a b@example.com")).annotationName());
        assertEquals("Email", onlyError(new EmailModel("   ")).annotationName());
    }

    @Test
    void collectsAllErrors() {
        ValidationResult result = Validator.validate(new InvalidUser());
        assertEquals(4, result.getErrors().size());
        assertFalse(result.isValid());
    }

    @Test
    void acceptsInclusiveBoundaries() {
        assertTrue(Validator.validate(new SizeModel("ab")).isValid());
        assertTrue(Validator.validate(new SizeModel("abcd")).isValid());
        assertTrue(Validator.validate(new RangeModel(0)).isValid());
        assertTrue(Validator.validate(new RangeModel(10)).isValid());
    }

    @Test
    void nullIsAllowedForOptionalConstraints() {
        assertTrue(Validator.validate(new OptionalConstraintsModel()).isValid());
    }

    @Test
    void validateRejectsNull() {
        assertThrows(NullPointerException.class, () -> Validator.validate(null));
    }

    @Test
    void invalidSizeBoundsAreConfigurationErrors() {
        assertThrows(ValidationConfigurationException.class,
                () -> Validator.validate(new InvalidSizeBounds()));
    }

    @Test
    void invalidRangeBoundsAreConfigurationErrors() {
        assertThrows(ValidationConfigurationException.class,
                () -> Validator.validate(new InvalidRangeBounds()));
    }

    @Test
    void unsupportedTypesAreConfigurationErrorsEvenWhenNull() {
        assertThrows(ValidationConfigurationException.class,
                () -> Validator.validate(new UnsupportedSize()));
        assertThrows(ValidationConfigurationException.class,
                () -> Validator.validate(new UnsupportedRange()));
        assertThrows(ValidationConfigurationException.class,
                () -> Validator.validate(new UnsupportedEmail()));
    }

    @Test
    void validatesPrivateAndInheritedFieldsAndIgnoresStaticFields() {
        ValidationResult result = Validator.validate(new ChildModel());
        assertEquals(1, result.getErrors().size());
        assertEquals("parentName", result.getErrors().get(0).fieldName());
    }

    @Test
    void errorsListIsImmutable() {
        ValidationResult result = Validator.validate(new NotNullModel());
        assertThrows(UnsupportedOperationException.class,
                () -> result.getErrors().add(new ValidationError("x", "Y", "z")));
    }

    @Test
    void resultMakesDefensiveCopy() {
        List<ValidationError> errors = new ArrayList<>();
        errors.add(new ValidationError("x", "NotNull", "required"));
        ValidationResult result = new ValidationResult(errors);
        errors.clear();
        assertEquals(1, result.getErrors().size());
    }

    @Test
    void primitiveNotNullIsAlwaysValid() {
        assertTrue(Validator.validate(new PrimitiveModel()).isValid());
    }

    private ValidationError onlyError(Object object) {
        List<ValidationError> errors = Validator.validate(object).getErrors();
        assertEquals(1, errors.size());
        return errors.get(0);
    }

    private static class ValidUser {
        @NotNull
        @Size(min = 2, max = 20)
        private String name = "Alex";

        @Email
        private String email = "alex@example.com";

        @Range(min = 0, max = 120)
        private Integer age = 20;
    }

    private static class NotNullModel {
        @NotNull(message = "required")
        private String name;
    }

    private static class SizeModel {
        @Size(min = 2, max = 4)
        private final String value;

        private SizeModel(String value) {
            this.value = value;
        }
    }

    private static class RangeModel {
        @Range(min = 0, max = 10)
        private final Double value;

        private RangeModel(double value) {
            this.value = value;
        }
    }

    private static class EmailModel {
        @Email
        private final String value;

        private EmailModel(String value) {
            this.value = value;
        }
    }

    private static class InvalidUser {
        @NotNull
        private String name;

        @Size(min = 2, max = 4)
        private String code = "x";

        @Range(min = 0, max = 10)
        private int age = 11;

        @Email
        private String email = "invalid";
    }

    private static class OptionalConstraintsModel {
        @Size(min = 1, max = 5)
        private String name;

        @Range(min = 0, max = 10)
        private Integer age;

        @Email
        private String email;
    }

    private static class InvalidSizeBounds {
        @Size(min = -1, max = 5)
        private String value;
    }

    private static class InvalidRangeBounds {
        @Range(min = Double.NEGATIVE_INFINITY, max = 5)
        private int value;
    }

    private static class UnsupportedSize {
        @Size(min = 0, max = 5)
        private Integer value;
    }

    private static class UnsupportedRange {
        @Range(min = 0, max = 5)
        private String value;
    }

    private static class UnsupportedEmail {
        @Email
        private Integer value;
    }

    private static class ParentModel {
        @NotNull
        private String parentName;
    }

    private static class ChildModel extends ParentModel {
        private static final String IGNORED = "ignored";
    }

    private static class PrimitiveModel {
        @NotNull
        private int value;
    }
}
