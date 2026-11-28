package com.example.rental.notification;

import java.util.regex.Pattern;

/**
 * Once a notification is finished, the maintenance access token in its body
 * is removed. The raw token is only ever sent; the database keeps no usable
 * copy after delivery. Pure, no Spring.
 */
public final class MessageRedactor {

    private static final Pattern TOKEN_PARAM =
            Pattern.compile("(token=)[A-Za-z0-9_\\-]+");

    private MessageRedactor() {}

    public static String redactLinkTokens(String body) {
        if (body == null) {
            return null;
        }
        return TOKEN_PARAM.matcher(body).replaceAll("$1[redacted]");
    }
}
