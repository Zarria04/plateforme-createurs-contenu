package ma.emsi.creatorplatform.util;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import ma.emsi.creatorplatform.exception.BusinessException;

import java.util.Set;
import java.util.stream.Collectors;

/** Validation Bean Validation des entites avant persistance. */
public final class ValidationUtil {

    private static final ValidatorFactory FACTORY = Validation.buildDefaultValidatorFactory();

    private ValidationUtil() {
    }

    public static <T> void validate(T bean) {
        Validator validator = FACTORY.getValidator();
        Set<ConstraintViolation<T>> violations = validator.validate(bean);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .sorted()
                    .collect(Collectors.joining(" "));
            throw new BusinessException(message);
        }
    }
}
