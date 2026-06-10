package com.retailer.rewards.exception;

/**
 * Exception thrown when a requested customer does not exist in the system.
 *
 * <p>This exception results in a 404 Not Found HTTP response when thrown
 * from any controller endpoint.</p>
 */
public class CustomerNotFoundException extends RuntimeException {

    /**
     * Constructs a new {@code CustomerNotFoundException} for the given customer ID.
     *
     * @param customerId the ID of the customer that was not found
     */
    public CustomerNotFoundException(Long customerId) {
        super("Customer with ID " + customerId + " not found.");
    }
}
