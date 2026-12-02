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

    @KafkaListener(topics = "order.executed", groupId = "notification-service-group")
    public void consumeOrderExecutedTopic(@Payload Map<String, Object> payload){
        log.info("Executed Topic sending notification to User {}", payload.get("userId".toString()));
        try {
            String orderId = (String) payload.get("orderId");
            String userId = (String) payload.get("userId");
            String symbol = (String) payload.get("symbol");
            String type = (String) payload.get("type");
            int quantity = Integer.parseInt(payload.get("quantity").toString());
            BigDecimal totalAmount = new BigDecimal(payload.get("TotalAmount").toString());
            BigDecimal price = new BigDecimal(payload.get("price").toString());

            String message = String.format(
                    "%s %s shares of %s at %s. Total: %s",
                    type, quantity, symbol, price, totalAmount
            );

            sendNotification(userId,
                            type.equals("BUY")
                    ? "ORDER EXECUTED BUY"
                                    : "ORDER EXECUTED SELL"
            ,message);
        } catch (Exception e) {
            log.error("Error to send the notification: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }
    @KafkaListener(topics = "order.failed", groupId = "notification-service-group")
    public void consumeOrderFailedTopic(@Payload Map<String, Object> payload){
        try {
            String userId = (String) payload.get("userId");
            String symbol = (String) payload.get("symbol");
            String reason = (String) payload.get("reason");
            String message = String.format(
                    "Your order of %s failed. Reason: %s",
                    symbol, reason
            );

            sendNotification(userId, "ORDER FAILED", message);

        } catch (Exception e) {
            log.error("Error: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @KafkaListener(topics = "user.registered", groupId = "notification-service-group")
    public void consumeUserRegisterTopic(@Payload Map<String, Object> payload){
        try {
            String userId = (String) payload.get("userId");
            String firstName = (String) payload.get("firstName");
            String lastName = (String) payload.get("lastName");

            String message = String.format("Hello %s %s. Your account has been created. Click on this link to activate it.",
                    firstName, lastName);
            sendNotification(userId, "Welcome to Stock Trading Platform", message);
        }catch (Exception e){
            log.error("Error: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private void sendNotification(String userId, String title, String message){
        UserResponse userResponse = userClientRequest.getUserById(userId);
        log.info("----------------------------------------------");
        log.info("Title {}", title);
        log.info("Message {}", message);
        log.info("Notification sent Successfully");
        log.info("----------------------------------------------");

    }
}
