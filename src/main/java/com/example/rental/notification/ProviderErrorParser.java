package com.example.rental.notification;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Pulls the provider's own error number out of a response body. Pure, no Spring. */
public final class ProviderErrorParser {

    private static final Pattern TWILIO_CODE = Pattern.compile("\"code\"\\s*:\\s*(\\d+)");

    private ProviderErrorParser() {}

    /** Twilio puts its error number in the body, e.g. 21608 for an unverified trial recipient. */
    public static String twilioErrorCode(String body) {
        if (body == null) {
            return null;
        }
        Matcher m = TWILIO_CODE.matcher(body);
        return m.find() ? "Twilio error " + m.group(1) : null;
    }
}
