package com.example.rental.notification;

import java.util.regex.Pattern;

/** Turns a stored phone number into E.164 (+countrycodenumber), or null. Pure. */
public final class PhoneNumbers {

    private static final Pattern E164 = Pattern.compile("\\+[1-9]\\d{7,14}");

    private PhoneNumbers() {}

    /**
     * @param raw                 number as entered, e.g. "+254 712 345678" or "0712345678"
     * @param defaultCountryCode  e.g. "+254"; used to expand national numbers, may be blank
     * @return normalized number, or null when it cannot be made valid E.164
     */
    public static String toE164(String raw, String defaultCountryCode) {
        if (raw == null) {
            return null;
        }
        String value = raw.replaceAll("[\\s\\-().]", "");
        if (value.startsWith("00")) {
            value = "+" + value.substring(2);
        }
        if (value.startsWith("0")
                && defaultCountryCode != null
                && !defaultCountryCode.isBlank()) {
            value = defaultCountryCode.trim() + value.substring(1);
        }
        return E164.matcher(value).matches() ? value : null;
    }
}
