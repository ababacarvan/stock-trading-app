package com.stock.notificationservice.exception;

public class UserNotFoundException extends NonRetryableException {
    public UserNotFoundException(String userId) {
        super("User not found or email missing for userId: " + userId);
    }
}