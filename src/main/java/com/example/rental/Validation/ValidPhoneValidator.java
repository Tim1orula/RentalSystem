package com.example.rental.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

// Accepts two forms, because the SMS sender needs one of them to reach the right country:
//   Kenyan:        0712345678 (0 followed by 7 or 1, then 8 digits)
//   International: +14155552671 or +254712345678 (country code, then the number), or 00 instead of +
public class ValidPhoneValidator implements ConstraintValidator<ValidPhone, String> {

    private static final Pattern KENYA_NATIONAL = Pattern.compile("^0[17]\\d{8}$");
    private static final Pattern INTERNATIONAL = Pattern.compile("^\\+[1-9]\\d{7,14}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }
        // Same cleanup the SMS sender applies, so what passes here is what gets sent.
        String compact = value.trim().replaceAll("[\\s\\-().]", "");
        if (compact.startsWith("00")) {
            compact = "+" + compact.substring(2);
        }
        if (compact.startsWith("+")) {
            return INTERNATIONAL.matcher(compact).matches();
        }
        return KENYA_NATIONAL.matcher(compact).matches();
    }
}
