package com.retailer.rewards;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Customer Rewards Program Spring Boot application.
 *
 * <p>This application provides a RESTful API that calculates reward points
 * earned by customers based on their purchase transactions over a configurable
 * number of months.</p>
 *
 * <p>Points are awarded as follows:</p>
 * <ul>
 *   <li>2 points for every dollar spent over $100 in a transaction</li>
 *   <li>1 point for every dollar spent between $50 and $100 in a transaction</li>
 * </ul>
 */
@SpringBootApplication
public class RewardsProgramApplication {

    /**
     * Main method to launch the Spring Boot application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(RewardsProgramApplication.class, args);
    }
}
