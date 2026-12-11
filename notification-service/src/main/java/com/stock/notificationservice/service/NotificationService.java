
package com.stock.notificationservice.service;

import com.stock.notificationservice.client.UserClientRequest;
import com.stock.notificationservice.model.dtos.UserResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationService {

    private final UserClientRequest userClientRequest;
    private final BrevoEmailService brevoEmailService;

    /***
     * Order Executed
     *
     * @param payload
     */

    @KafkaListener(
            topics = "order.executed",
            groupId = "notification-service-group"
    )
    public void consumeOrderExecutedTopic(
            @Payload Map<String, Object> payload
    ) {

        try {

            String userId = payload.get("userId").toString();
            String orderId = payload.get("orderId").toString();
            String symbol = payload.get("symbol").toString();
            String type = payload.get("type").toString();

            int quantity = Integer.parseInt(
                    payload.get("quantity").toString()
            );

            BigDecimal price = new BigDecimal(
                    payload.get("price").toString()
            );

            Object amount = payload.containsKey("totalAmount")
                    ? payload.get("totalAmount")
                    : payload.get("TotalAmount");

            BigDecimal totalAmount = new BigDecimal(
                    amount.toString()
            );

            String subject = "BUY".equalsIgnoreCase(type)
                    ? "ORDER EXECUTED - BUY"
                    : "ORDER EXECUTED - SELL";

            String message = String.format(
                    "Your %s order for %d shares of %s " +
                            "has been successfully executed.",
                    type, quantity, symbol
            );

            String html = """
                    <h2>Order Successfully Executed!</h2>
                    <p>%s</p>
                    <hr>
                    <p><b>Order ID:</b> %s</p>
                    <p><b>Symbol:</b> %s</p>
                    <p><b>Type:</b> %s</p>
                    <p><b>Quantity:</b> %d</p>
                    <p><b>Price:</b> %s</p>
                    <p><b>Total Amount:</b> %s</p>
                    <p>Thank you for using Stock Trading Platform.</p>
                    """.formatted(
                    message,
                    orderId,
                    symbol,
                    type,
                    quantity,
                    price,
                    totalAmount
            );

            sendNotification(userId, subject, html);

        } catch (Exception e) {

            log.error(
                    "Error processing executed order notification",
                    e
            );

            throw new RuntimeException(e);
        }
    }

    // ==========================================
    // ORDER FAILED
    // ==========================================

    @KafkaListener(
            topics = "order.failed",
            groupId = "notification-service-group"
    )
    public void consumeOrderFailedTopic(
            @Payload Map<String, Object> payload
    ) {

        try {

            String userId = payload.get("userId").toString();
            String symbol = payload.get("symbol").toString();
            String reason = payload.get("reason").toString();

            String subject = "ORDER FAILED - " + symbol;

            String html = """
                    <h2>Order Failed!</h2>
                    <p>Unfortunately, your order for <b>%s</b>
                    could not be executed.</p>
                    <p><b>Reason:</b> %s</p>
                    <p>Please check your account and try again.</p>
                    """.formatted(symbol, reason);

            sendNotification(userId, subject, html);

        } catch (Exception e) {

            log.error(
                    "Error processing failed order notification",
                    e
            );

            throw new RuntimeException(e);
        }
    }

    // ==========================================
    // USER REGISTERED
    // ==========================================

    @KafkaListener(
            topics = "user.registered",
            groupId = "notification-service-group"
    )
    public void consumeUserRegisterTopic(
            @Payload Map<String, Object> payload
    ) {

        try {

            String userId = payload.get("userId").toString();
            String firstName = payload.get("firstName").toString();
            String lastName = payload.get("lastName").toString();

            String subject = "Welcome to Stock Trading Platform!";

            String html = """
                    <h1>Welcome %s %s!</h1>
                    <p>Your account has been successfully created.</p>
                    <p>You can now enjoy our Stock Trading Platform.</p>
                    <p>Thank you for joining us!</p>
                    """.formatted(firstName, lastName);

            sendNotification(userId, subject, html);

        } catch (Exception e) {

            log.error(
                    "Error processing user registration notification",
                    e
            );

            throw new RuntimeException(e);
        }
    }

    // ==========================================
    // SEND NOTIFICATION
    // ==========================================

    private void sendNotification(
            String userId,
            String subject,
            String html
    ) {

        UserResponse userResponse =
                userClientRequest.getUserById(userId);

        if (userResponse == null ||
                userResponse.getEmail() == null ||
                userResponse.getEmail().isBlank()) {

            throw new IllegalStateException(
                    "User email not found for userId: " + userId
            );
        }

        String recipientName = (
                userResponse.getFirstName() + " " +
                        userResponse.getLastName()
        ).trim();

        brevoEmailService.sendEmail(
                userResponse.getEmail(),
                recipientName,
                subject,
                html
        );

        log.info(
                "Notification successfully sent to user {}",
                userId
        );
    }
}
