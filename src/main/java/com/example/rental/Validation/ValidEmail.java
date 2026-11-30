package com.example.rental.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// Stricter than @Email: requires a dotted domain with a top-level domain of 2+ letters.
// Empty or missing values pass, so pair with @NotBlank where the field is required.
@Documented
@Constraint(validatedBy = ValidEmailValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidEmail {
    String message() default "Enter a valid email address, such as name@example.com.";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
