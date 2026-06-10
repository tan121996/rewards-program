package com.retailer.rewards.service;

import com.retailer.rewards.dto.CustomerRewardDTO;
import com.retailer.rewards.dto.MonthlyRewardDTO;
import com.retailer.rewards.entity.Customer;
import com.retailer.rewards.entity.Transaction;
import com.retailer.rewards.exception.CustomerNotFoundException;
import com.retailer.rewards.exception.InvalidRequestException;
import com.retailer.rewards.repository.CustomerRepository;
import com.retailer.rewards.repository.TransactionRepository;
import com.retailer.rewards.util.RewardsCalculator;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Implementation of {@link RewardsService} that calculates reward points for customers
 * based on their transactions within a configurable rolling month window.
 *
 * <p>The number of months to look back is controlled by the property
 * {@code rewards.calculation.months} (default: 3). A value of 3 means the current
 * month plus the two preceding months.</p>
 *
 * <p>Months with no transactions are still included in the response with 0 points.</p>
 */
@Slf4j
@Service
public class RewardsServiceImpl implements RewardsService {

    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;

    /**
     * Number of months to include in the rewards calculation window.
     * Read from {@code rewards.calculation.months}; defaults to 3.
     */
    @Value("${rewards.calculation.months:3}")
    private int calculationMonths;

    /**
     * Constructs the service with its required repositories.
     *
     * @param customerRepository    repository for customer data
     * @param transactionRepository repository for transaction data
     */
    public RewardsServiceImpl(CustomerRepository customerRepository,
                               TransactionRepository transactionRepository) {
        this.customerRepository = customerRepository;
        this.transactionRepository = transactionRepository;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Validates the customer ID, looks up the customer, retrieves transactions in the
     * configured window, and returns a per-month breakdown with total points.</p>
     */
    @Override
    public CustomerRewardDTO getRewardsForCustomer(Long customerId) {
        if (customerId == null || customerId <= 0) {
            throw new InvalidRequestException("Customer ID must be a positive number.");
        }

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));

        log.info("Calculating rewards for customerId={} over {} month(s).", customerId, calculationMonths);
        return buildCustomerRewardDTO(customer);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Iterates over all customers in the database and delegates to
     * {@link #buildCustomerRewardDTO(Customer)} for each one.</p>
     */
    @Override
    public List<CustomerRewardDTO> getRewardsForAllCustomers() {
        List<Customer> customers = customerRepository.findAll();
        log.info("Calculating rewards for all {} customer(s).", customers.size());
        return customers.stream()
                .map(this::buildCustomerRewardDTO)
                .collect(Collectors.toList());
    }

    /**
     * Builds the complete reward DTO for a given customer by fetching their transactions
     * within the calculation window and computing per-month points.
     *
     * @param customer the customer entity
     * @return the fully populated {@link CustomerRewardDTO}
     */
    private CustomerRewardDTO buildCustomerRewardDTO(Customer customer) {
        int months = Math.max(1, calculationMonths);
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.withDayOfMonth(1).minusMonths(months - 1L);
        LocalDate endDate = today.with(TemporalAdjusters.lastDayOfMonth());

        List<Transaction> transactions = transactionRepository
                .findByCustomer_IdAndTransactionDateBetween(customer.getId(), startDate, endDate);

        List<MonthlyRewardDTO> monthlyRewards = buildMonthlyRewards(transactions, startDate, today);
        int totalPoints = monthlyRewards.stream().mapToInt(MonthlyRewardDTO::getPoints).sum();

        return CustomerRewardDTO.builder()
                .customerId(customer.getId())
                .customerName(customer.getName())
                .monthlyRewards(monthlyRewards)
                .totalPoints(totalPoints)
                .build();
    }

    /**
     * Groups transactions by calendar month, calculates the points for each, and
     * returns a list covering every month in the window — including months with 0 points.
     *
     * @param transactions the transactions to process
     * @param startDate    the first day of the earliest month in the window
     * @param today        today's date (used to determine the last month in the window)
     * @return ordered list of monthly reward DTOs from oldest to most recent month
     */
    private List<MonthlyRewardDTO> buildMonthlyRewards(List<Transaction> transactions,
                                                        LocalDate startDate,
                                                        LocalDate today) {
        Map<YearMonth, Integer> pointsByMonth = transactions.stream()
                .collect(Collectors.groupingBy(
                        t -> YearMonth.from(t.getTransactionDate()),
                        Collectors.summingInt(t -> RewardsCalculator.calculatePoints(t.getAmount()))
                ));

        List<MonthlyRewardDTO> result = new ArrayList<>();
        YearMonth current = YearMonth.from(startDate);
        YearMonth end = YearMonth.from(today);

        while (!current.isAfter(end)) {
            result.add(MonthlyRewardDTO.builder()
                    .month(current.getMonth().name())
                    .year(current.getYear())
                    .points(pointsByMonth.getOrDefault(current, 0))
                    .build());
            current = current.plusMonths(1);
        }

        return result;
    }
}
