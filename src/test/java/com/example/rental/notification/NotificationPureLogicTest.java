package com.example.rental.notification;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class NotificationPureLogicTest {

    @Test
    void backoffDoublesThenCapsAtMax() {
        Duration base = Duration.ofSeconds(30);
        Duration max = Duration.ofSeconds(3600);

        assertEquals(Duration.ofSeconds(30), RetryBackoff.delayAfter(1, base, max));
        assertEquals(Duration.ofSeconds(60), RetryBackoff.delayAfter(2, base, max));
        assertEquals(Duration.ofSeconds(120), RetryBackoff.delayAfter(3, base, max));
        assertEquals(max, RetryBackoff.delayAfter(20, base, max));
        assertEquals(max, RetryBackoff.delayAfter(1000, base, max));
    }

    @Test
    void backoffNeverOverflows() {
        assertEquals(Duration.ofHours(1),
                RetryBackoff.delayAfter(Integer.MAX_VALUE, Duration.ofSeconds(30), Duration.ofHours(1)));
    }

    @Test
    void redactsOnlyTheToken() {
        String body = "Use this link: https://app.example.com/maintenance?token=AbC-123_xyz to report. Thanks";
        String redacted = MessageRedactor.redactLinkTokens(body);

        assertEquals("Use this link: https://app.example.com/maintenance?token=[redacted] to report. Thanks",
                redacted);
        assertFalse(redacted.contains("AbC-123_xyz"));
    }

    @Test
    void redactionLeavesOtherTextAlone() {
        assertEquals("No link here.", MessageRedactor.redactLinkTokens("No link here."));
        assertNull(MessageRedactor.redactLinkTokens(null));
    }

    @Test
    void normalizesPhoneNumbers() {
        assertEquals("+254712345678", PhoneNumbers.toE164("+254 712 345678", ""));
        assertEquals("+254712345678", PhoneNumbers.toE164("0712345678", "+254"));
        assertEquals("+254712345678", PhoneNumbers.toE164("00254712345678", ""));
        assertEquals("+254712345678", PhoneNumbers.toE164("+254-712-345-678", null));
    }

    @Test
    void rejectsNumbersThatCannotBeE164() {
        assertNull(PhoneNumbers.toE164("0712345678", ""));   // national format, no country code set
        assertNull(PhoneNumbers.toE164("abc", "+254"));
        assertNull(PhoneNumbers.toE164("+0123", ""));
        assertNull(PhoneNumbers.toE164(null, "+254"));
    }

    @Test
    void paymentMessageIncludesReferenceOnlyWhenPresent() {
        String withRef = NotificationTemplates.paymentReceivedBody(
                "Amina", "15000.00", "A4", LocalDate.of(2026, 11, 3), "MPESA-9");
        assertTrue(withRef.contains("Reference: MPESA-9."));
        assertTrue(withRef.contains("3 Nov 2026"));

        String noRef = NotificationTemplates.paymentReceivedBody(
                "Amina", "15000.00", "A4", LocalDate.of(2026, 11, 3), null);
        assertFalse(noRef.contains("Reference"));
    }

    @Test
    void maintenanceLinkMessageCarriesTokenParamThatRedactionCanFind() {
        String body = NotificationTemplates.maintenanceLinkBody(
                "Amina", "A4", "https://app.example.com/maintenance?token=SECRET", LocalDate.of(2027, 2, 1));

        assertTrue(body.contains("token=SECRET"));
        assertFalse(MessageRedactor.redactLinkTokens(body).contains("SECRET"));
    }

    @Test
    void mapsHttpStatusesToErrorCodes() {
        assertEquals(NotificationErrorCode.PROVIDER_AUTH_FAILED, NotificationErrorCode.fromHttpStatus(401));
        assertEquals(NotificationErrorCode.PROVIDER_FORBIDDEN, NotificationErrorCode.fromHttpStatus(403));
        assertEquals(NotificationErrorCode.PROVIDER_NOT_FOUND, NotificationErrorCode.fromHttpStatus(404));
        assertEquals(NotificationErrorCode.RATE_LIMITED, NotificationErrorCode.fromHttpStatus(429));
        assertEquals(NotificationErrorCode.INVALID_REQUEST, NotificationErrorCode.fromHttpStatus(400));
        assertEquals(NotificationErrorCode.PROVIDER_UNAVAILABLE, NotificationErrorCode.fromHttpStatus(503));
        assertEquals(NotificationErrorCode.UNKNOWN, NotificationErrorCode.fromHttpStatus(418));
    }

    @Test
    void onlyRequestProblemsArePermanent() {
        assertTrue(NotificationErrorCode.PROVIDER_FORBIDDEN.isPermanent());
        assertTrue(NotificationErrorCode.INVALID_RECIPIENT.isPermanent());
        assertFalse(NotificationErrorCode.PROVIDER_AUTH_FAILED.isPermanent());
        assertFalse(NotificationErrorCode.RATE_LIMITED.isPermanent());
        assertFalse(NotificationErrorCode.CIRCUIT_OPEN.isPermanent());
    }

    @Test
    void httpStatusDecidesWhetherTheExceptionIsPermanent() {
        NotificationDeliveryException forbidden = NotificationDeliveryException.fromHttpStatus(403, "Email provider", null);
        assertTrue(forbidden instanceof PermanentNotificationException);
        assertEquals(403, forbidden.getHttpStatus());
        assertEquals(NotificationErrorCode.PROVIDER_FORBIDDEN, forbidden.getCode());

        NotificationDeliveryException unauthorized = NotificationDeliveryException.fromHttpStatus(401, "SMS provider", null);
        assertTrue(unauthorized instanceof TransientNotificationException);
        assertEquals("SMS provider responded with HTTP 401", unauthorized.getMessage());
    }

    @Test
    void extractsTwilioErrorNumberFromBody() {
        assertEquals("Twilio error 21608",
                ProviderErrorParser.twilioErrorCode("{\"code\": 21608, \"message\": \"unverified\"}"));
        assertNull(ProviderErrorParser.twilioErrorCode("{\"message\": \"no code\"}"));
        assertNull(ProviderErrorParser.twilioErrorCode(null));
    }
}

