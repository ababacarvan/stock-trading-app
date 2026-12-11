package com.stock.notificationservice.exception;

/**
 * Exception pour les erreurs non récupérables .
 * Ces exceptions ne doivent PAS déclencher de retry.
 */
public class NonRetryableException extends RuntimeException {
    public NonRetryableException(String message) {
        super(message);
    }
    public NonRetryableException(String message, Throwable cause) {
        super(message, cause);
    }
}