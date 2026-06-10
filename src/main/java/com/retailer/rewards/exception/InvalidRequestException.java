package com.retailer.rewards.exception;

/**
 * Exception thrown when an API request contains invalid or unacceptable input values.
 *
 * <p>This exception results in a 400 Bad Request HTTP response when thrown
 * from any controller endpoint.</p>
 */
public class InvalidRequestException extends RuntimeException {

    /**
     * Constructs a new {@code InvalidRequestException} with the specified detail message.
     *
     * @param message a human-readable description of the validation failure
     */
    public InvalidRequestException(String message) {
        super(message);
    }
}
