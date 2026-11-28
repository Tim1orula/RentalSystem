package com.example.rental.tenant;

/**
 * Makes phone numbers comparable: "+254 712 345 678", "0712345678" and "254712345678"
 * all become "0712345678". Pure, no Spring.
 */
public final class PhoneNormalizer {

    private PhoneNormalizer() {}

    public static String normalize(String raw) {
        if (raw == null) {
            return null;
        }
        String digits = raw.replaceAll("\\D", "");
        if (digits.startsWith("00254")) {
            digits = digits.substring(2);
        }
        if (digits.startsWith("254") && digits.length() == 12) {
            return "0" + digits.substring(3);
        }
        if (digits.length() == 9 && (digits.startsWith("7") || digits.startsWith("1"))) {
            return "0" + digits;
        }
        return digits.isEmpty() ? null : digits;
    }
}
