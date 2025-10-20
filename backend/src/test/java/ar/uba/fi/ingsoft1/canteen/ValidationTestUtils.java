package ar.uba.fi.ingsoft1.canteen;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class ValidationTestUtils {

    private static final Validator validator =
            Validation.buildDefaultValidatorFactory().getValidator();

    public static <T> Set<ConstraintViolation<T>> validate(T dto) {
        return validator.validate(dto);
    }

    public static <T> boolean hasViolationForField(T dto, String fieldName) {
        return validate(dto).stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals(fieldName));
    }

    public static <T> void assertValid(T dto) {
        var violations = validate(dto);
        assertThat(violations)
                .withFailMessage("Expected no violations, but got: " + violations)
                .isEmpty();
    }

    public static <T> void assertInvalidField(T dto, String fieldName) {
        assertThat(validate(dto))
                .extracting(v -> v.getPropertyPath().toString())
                .contains(fieldName);
    }
}