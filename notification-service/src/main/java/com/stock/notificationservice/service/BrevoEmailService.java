
package com.stock.notificationservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class BrevoEmailService {

    private final RestClient restClient;

    @Value("${brevo.sender.email}")
    private String senderEmail;

    @Value("${brevo.sender.name}")
    private String senderName;

    public BrevoEmailService(
            RestClient.Builder builder,
            @Value("${brevo.api.url}") String apiUrl,
            @Value("${brevo.api.key}") String apiKey
    ) {
        this.restClient = builder
                .baseUrl(apiUrl)
                .defaultHeader("api-key", apiKey)
                .defaultHeader(
                        "accept",
                        MediaType.APPLICATION_JSON_VALUE
                )
                .build();
    }

    public void sendEmail(
            String recipient,
            String recipientName,
            String subject,
            String htmlContent
    ) {

        Map<String, Object> sender = Map.of(
                "name", senderName,
                "email", senderEmail
        );

        Map<String, Object> to = Map.of(
                "email", recipient,
                "name", recipientName
        );

        Map<String, Object> requestBody = Map.of(
                "sender", sender,
                "to", List.of(to),
                "subject", subject,
                "htmlContent", htmlContent
        );

        try {

            Map<?, ?> response = restClient.post()
                    .uri("/smtp/email")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(Map.class);

            log.info(
                    "Email successfully sent to {}. Brevo response: {}",
                    recipient,
                    response
            );

        } catch (Exception e) {

            log.error(
                    "Failed to send email to {}: {}",
                    recipient,
                    e.getMessage()
            );

            throw new RuntimeException(
                    "Brevo email sending failed", e
            );
        }
    }
}
