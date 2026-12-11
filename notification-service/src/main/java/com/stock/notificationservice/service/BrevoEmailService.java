package com.stock.notificationservice.service;

import com.stock.notificationservice.exception.EmailSendException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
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
                .defaultHeader("accept", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    /**
     * Retry sur erreurs réseau / 5xx.
     * Pas de retry sur erreurs 4xx (payload invalide, auth) → inutile.
     */
    @Retryable(
            retryFor = EmailSendException.class,
            noRetryFor = HttpClientErrorException.class,
            maxAttempts = 4,
            backoff = @Backoff(delay = 1000, multiplier = 2.0, maxDelay = 10_000)
    )
    public void sendEmail(
            String recipient,
            String recipientName,
            String subject,
            String htmlContent
    ) {
        Map<String, Object> sender = Map.of("name", senderName, "email", senderEmail);
        Map<String, Object> to = Map.of("email", recipient, "name", recipientName);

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

            log.info("Email sent to {} | response={}", recipient, response);

        } catch (HttpClientErrorException e) {
            // 4xx : problème de config/payload → ne pas retry
            log.error("Non-retryable Brevo error for {}: {} - {}",
                    recipient, e.getStatusCode(), e.getResponseBodyAsString());
            throw e;

        } catch (Exception e) {
            // 5xx / réseau / timeout → retry
            log.warn("Transient error sending email to {} (will retry): {}",
                    recipient, e.getMessage());
            throw new EmailSendException("Brevo email sending failed", e);
        }
    }

    /**
     * Fallback après épuisement des retries.
     * Ici : log + (optionnel) persistance en DB pour traitement différé.
     */
    @Recover
    public void recoverSendEmail(EmailSendException ex,
                                 String recipient,
                                 String recipientName,
                                 String subject,
                                 String htmlContent) {
        log.error("Email to {} definitively failed after retries. subject='{}'. Cause: {}",
                recipient, subject, ex.getMessage(), ex);
        // TODO: persister dans une table "failed_emails" pour replay manuel
    }
}