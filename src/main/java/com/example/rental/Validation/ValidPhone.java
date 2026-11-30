package com.example.rental.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// Accepts Kenyan mobile numbers (0712345678) and international numbers with a country code (+14155552671).
// Empty or missing values pass, so pair with @NotBlank where the field is required.
@Documented
@Constraint(validatedBy = ValidPhoneValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPhone {
    String message() default "Enter a Kenyan number such as 0712345678, or an international number with its country code such as +14155552671.";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
