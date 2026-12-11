package com.stock.notificationservice.listener;

import com.stock.notificationservice.client.UserClientRequest;
import com.stock.notificationservice.exception.NonRetryableException;
import com.stock.notificationservice.exception.UserNotFoundException;
import com.stock.notificationservice.model.dtos.UserResponse;
import com.stock.notificationservice.service.BrevoEmailService;
import com.stock.notificationservice.template.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class NotificationListener {

    private final UserClientRequest userClientRequest;
    private final BrevoEmailService brevoEmailService;
    private final TemplateEngine templateEngine;

    // ==========================================
    // ORDER EXECUTED
    // ==========================================
    @KafkaListener(topics = "order.executed", groupId = "notification-service-group")
    @Retryable(
            retryFor = { RuntimeException.class },
            noRetryFor = { NonRetryableException.class },
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2.0)
    )
    public void consumeOrderExecuted(@Payload Map<String, Object> payload) {
        log.info("Received order.executed: {}", payload);

        // Parsing défensif
        String userId = required(payload, "userId");
        String orderId = required(payload, "orderId");
        String symbol  = required(payload, "symbol");
        String type    = required(payload, "type");
        int quantity   = Integer.parseInt(required(payload, "quantity"));
        BigDecimal price = new BigDecimal(required(payload, "price"));
        BigDecimal totalAmount = new BigDecimal(
                requiredAny(payload, "totalAmount", "TotalAmount"));

        EmailTemplate template = OrderExecutedTemplate.builder()
                .engine(templateEngine)
                .orderId(orderId)
                .symbol(symbol)
                .type(type)
                .quantity(quantity)
                .price(price)
                .totalAmount(totalAmount)
                .build();

        send(userId, template);
    }

    // ==========================================
    // ORDER FAILED
    // ==========================================
    @KafkaListener(topics = "order.failed", groupId = "notification-service-group")
    @Retryable(
            retryFor = RuntimeException.class,
            noRetryFor = NonRetryableException.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2.0)
    )
    public void consumeOrderFailed(@Payload Map<String, Object> payload) {
        log.info("Received order.failed: {}", payload);

        String userId = required(payload, "userId");
        String symbol = required(payload, "symbol");
        String reason = required(payload, "reason");

        EmailTemplate template = OrderFailedTemplate.builder()
                .engine(templateEngine)
                .symbol(symbol)
                .reason(reason)
                .build();

        send(userId, template);
    }

    // ==========================================
    // USER REGISTERED
    // ==========================================
    @KafkaListener(topics = "user.registered", groupId = "notification-service-group")
    @Retryable(
            retryFor = RuntimeException.class,
            noRetryFor = NonRetryableException.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2.0)
    )
    public void consumeUserRegistered(@Payload Map<String, Object> payload) {
        log.info("Received user.registered: {}", payload);

        String userId    = required(payload, "userId");
        String firstName = required(payload, "firstName");
        String lastName  = required(payload, "lastName");

        EmailTemplate template = UserRegisteredTemplate.builder()
                .engine(templateEngine)
                .firstName(firstName)
                .lastName(lastName)
                .build();

        send(userId, template);
    }

    // ==========================================
    // HELPERS
    // ==========================================

    private void send(String userId, EmailTemplate template) {
        UserResponse user = userClientRequest.getUserById(userId);

        if (user == null || user.getEmail() == null || user.getEmail().isBlank()) {
            throw new UserNotFoundException(userId);
        }

        String recipientName = (user.getFirstName() + " " + user.getLastName()).trim();

        brevoEmailService.sendEmail(
                user.getEmail(),
                recipientName,
                template.getSubject(),
                template.renderHtml()
        );

        log.info("Notification '{}' sent to user {}", template.getSubject(), userId);
    }

    private String required(Map<String, Object> payload, String key) {
        Object v = payload.get(key);
        if (v == null) {
            throw new NonRetryableException("Missing required field: " + key);
        }
        return v.toString();
    }

    private String requiredAny(Map<String, Object> payload, String... keys) {
        for (String k : keys) {
            if (payload.containsKey(k) && payload.get(k) != null) {
                return payload.get(k).toString();
            }
        }
        throw new NonRetryableException("Missing required field(s): " + String.join("/", keys));
    }
}