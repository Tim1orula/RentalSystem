package com.example.rental.notification;

import com.example.rental.entity.NotificationChannel;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Email through Brevo's transactional API (free plan). Enabled with
 * rentflow.notifications.email.enabled=true. The sender address must be verified
 * in Brevo; once it is, it can send to any recipient.
 */
@Component
@ConditionalOnProperty(prefix = "rentflow.notifications.email", name = "enabled", havingValue = "true")
public class BrevoEmailSender implements NotificationSender {

    private final RestClient client;
    private final String fromAddress;
    private final String fromName;

    public BrevoEmailSender(
            @Value("${rentflow.notifications.email.brevo.api-key}") String apiKey,
            @Value("${rentflow.notifications.email.brevo.base-url:https://api.brevo.com}") String baseUrl,
            @Value("${rentflow.notifications.email.from}") String fromAddress,
            @Value("${rentflow.notifications.email.brevo.sender-name:Rentflow}") String fromName) {

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(10));

        this.client = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .defaultHeader("api-key", apiKey)
                .defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE)
                .build();
        this.fromAddress = fromAddress;
        this.fromName = fromName;
    }

    @Override
    public NotificationChannel channel() {
        return NotificationChannel.EMAIL;
    }

    @Override
    public String send(OutboundNotification message) {
        Map<String, Object> payload = Map.of(
                "sender", Map.of("email", fromAddress, "name", fromName),
                "to", List.of(Map.of("email", message.recipient())),
                "subject", message.subject(),
                "textContent", message.body());

        try {
            Map<String, Object> response = client.post()
                    .uri("/v3/smtp/email")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});

            Object id = response == null ? null : response.get("messageId");
            return id == null ? "brevo" : "brevo:" + id;

        } catch (RestClientResponseException e) {
            throw NotificationDeliveryException.fromHttpStatus(
                    e.getStatusCode().value(), "Email provider", null);
        } catch (RestClientException e) {
            throw new TransientNotificationException(
                    NotificationErrorCode.NETWORK_ERROR, null, "Email provider unreachable");
        }
    }
}
