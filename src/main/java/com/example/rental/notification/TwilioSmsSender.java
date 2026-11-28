package com.example.rental.notification;

import com.example.rental.entity.NotificationChannel;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.time.Duration;
import java.util.Map;

/**
 * SMS through Twilio. Enabled with rentflow.notifications.sms.enabled=true.
 * A trial account can only send to phone numbers verified in the Twilio console.
 */
@Component
@ConditionalOnProperty(prefix = "rentflow.notifications.sms", name = "enabled", havingValue = "true")
public class TwilioSmsSender implements NotificationSender {

    private final RestClient client;
    private final String accountSid;
    private final String fromNumber;
    private final String defaultCountryCode;

    public TwilioSmsSender(
            @Value("${rentflow.notifications.sms.twilio.account-sid}") String accountSid,
            @Value("${rentflow.notifications.sms.twilio.auth-token}") String authToken,
            @Value("${rentflow.notifications.sms.twilio.from-number}") String fromNumber,
            @Value("${rentflow.notifications.sms.twilio.base-url:https://api.twilio.com}") String baseUrl,
            @Value("${rentflow.notifications.sms.default-country-code:}") String defaultCountryCode) {

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(10));

        this.client = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .defaultHeaders(h -> h.setBasicAuth(accountSid, authToken))
                .build();
        this.accountSid = accountSid;
        this.fromNumber = fromNumber;
        this.defaultCountryCode = defaultCountryCode;
    }

    @Override
    public NotificationChannel channel() {
        return NotificationChannel.SMS;
    }

    @Override
    public String send(OutboundNotification message) {
        String to = PhoneNumbers.toE164(message.recipient(), defaultCountryCode);
        if (to == null) {
            throw new PermanentNotificationException(
                    NotificationErrorCode.INVALID_RECIPIENT, null,
                    "Phone number is not a valid E.164 number");
        }

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("To", to);
        form.add("From", fromNumber);
        form.add("Body", message.body());

        try {
            Map<String, Object> response = client.post()
                    .uri("/2010-04-01/Accounts/{sid}/Messages.json", accountSid)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});

            Object sid = response == null ? null : response.get("sid");
            return sid == null ? "twilio" : "twilio:" + sid;

        } catch (RestClientResponseException e) {
            throw NotificationDeliveryException.fromHttpStatus(
                    e.getStatusCode().value(), "SMS provider", ProviderErrorParser.twilioErrorCode(e.getResponseBodyAsString()));
        } catch (RestClientException e) {
            throw new TransientNotificationException(
                    NotificationErrorCode.NETWORK_ERROR, null, "SMS provider unreachable");
        }
    }
}
