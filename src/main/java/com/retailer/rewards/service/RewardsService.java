package com.retailer.rewards.service;

import com.retailer.rewards.dto.CustomerRewardDTO;
import java.util.List;

/**
 * Service interface defining the contract for reward point calculations.
 *
 * <p>Implementations must compute monthly and total reward points for customers
 * based on their recorded transactions within a configurable time window.</p>
 */
public interface RewardsService {

    /**
     * Calculates the reward points for a single customer over the configured
     * number of recent months, broken down per month.
     *
     * @param customerId the unique identifier of the customer
     * @return a {@link CustomerRewardDTO} containing monthly and total reward details
     * @throws com.retailer.rewards.exception.CustomerNotFoundException if no customer
     *         exists with the given ID
     * @throws com.retailer.rewards.exception.InvalidRequestException if the customer
     *         ID is null or non-positive
     */
    CustomerRewardDTO getRewardsForCustomer(Long customerId);

    /**
     * Calculates the reward points for every customer currently in the system,
     * each over the configured number of recent months.
     *
     * @return a list of {@link CustomerRewardDTO} objects, one per customer;
     *         returns an empty list if no customers exist
     */
    List<CustomerRewardDTO> getRewardsForAllCustomers();
}
