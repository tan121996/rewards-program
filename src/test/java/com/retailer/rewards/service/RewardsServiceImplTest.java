package com.retailer.rewards.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.retailer.rewards.dto.CustomerRewardDTO;
import com.retailer.rewards.entity.Customer;
import com.retailer.rewards.entity.Transaction;
import com.retailer.rewards.exception.CustomerNotFoundException;
import com.retailer.rewards.exception.InvalidRequestException;
import com.retailer.rewards.repository.CustomerRepository;
import com.retailer.rewards.repository.TransactionRepository;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Unit tests for {@link RewardsServiceImpl}.
 *
 * <p>Repositories are mocked via Mockito, so no database or Spring context is loaded.
 * The {@code calculationMonths} field is set to 3 for all tests via
 * {@link ReflectionTestUtils}.</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RewardsServiceImpl Unit Tests")
class RewardsServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private RewardsServiceImpl rewardsService;

    private Customer alice;

    @BeforeEach
    void setUp() {
        // Inject the calculation window (3 months) without loading Spring context
        ReflectionTestUtils.setField(rewardsService, "calculationMonths", 3);

        alice = Customer.builder().id(101L).name("Alice Johnson").build();
    }

    // ------------------------------------------------------------------
    // getRewardsForCustomer — positive scenarios
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Returns correct monthly and total points for a customer with transactions in all months")
    void getRewardsForCustomer_allMonthsHaveTransactions_returnsCorrectSummary() {
        LocalDate today = LocalDate.now();
        // Transactions: $120 two months ago (90 pts), $75 last month (25 pts), $200 this month (250 pts)
        List<Transaction> transactions = List.of(
                buildTransaction(alice, 120.0, today.withDayOfMonth(1).minusMonths(2).plusDays(5)),
                buildTransaction(alice, 75.0,  today.withDayOfMonth(1).minusMonths(1).plusDays(5)),
                buildTransaction(alice, 200.0, today.withDayOfMonth(1).plusDays(2))
        );

        when(customerRepository.findById(101L)).thenReturn(Optional.of(alice));
        when(transactionRepository.findByCustomer_IdAndTransactionDateBetween(
                eq(101L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(transactions);

        CustomerRewardDTO result = rewardsService.getRewardsForCustomer(101L);

        assertThat(result.getCustomerId()).isEqualTo(101L);
        assertThat(result.getCustomerName()).isEqualTo("Alice Johnson");
        assertThat(result.getMonthlyRewards()).hasSize(3);
        assertThat(result.getTotalPoints()).isEqualTo(90 + 25 + 250); // 365
    }

    @Test
    @DisplayName("Months with no transactions show 0 points")
    void getRewardsForCustomer_someMonthsEmpty_showsZeroPointsForEmptyMonths() {
        LocalDate today = LocalDate.now();
        // Only a transaction in the current month
        List<Transaction> transactions = List.of(
                buildTransaction(alice, 120.0, today.withDayOfMonth(1).plusDays(2))
        );

        when(customerRepository.findById(101L)).thenReturn(Optional.of(alice));
        when(transactionRepository.findByCustomer_IdAndTransactionDateBetween(
                eq(101L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(transactions);

        CustomerRewardDTO result = rewardsService.getRewardsForCustomer(101L);

        assertThat(result.getMonthlyRewards()).hasSize(3);
        // Two older months must have 0 points
        long zeroMonths = result.getMonthlyRewards().stream()
                .filter(m -> m.getPoints() == 0).count();
        assertThat(zeroMonths).isEqualTo(2);
        assertThat(result.getTotalPoints()).isEqualTo(90);
    }

    @Test
    @DisplayName("Customer with no transactions in window returns all-zero monthly rewards")
    void getRewardsForCustomer_noTransactions_returnsAllZeroMonths() {
        when(customerRepository.findById(101L)).thenReturn(Optional.of(alice));
        when(transactionRepository.findByCustomer_IdAndTransactionDateBetween(
                eq(101L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Collections.emptyList());

        CustomerRewardDTO result = rewardsService.getRewardsForCustomer(101L);

        assertThat(result.getMonthlyRewards()).hasSize(3);
        assertThat(result.getMonthlyRewards()).allMatch(m -> m.getPoints() == 0);
        assertThat(result.getTotalPoints()).isZero();
    }

    @Test
    @DisplayName("Multiple transactions in the same month are summed correctly")
    void getRewardsForCustomer_multipleTransactionsSameMonth_sumsPointsCorrectly() {
        LocalDate today = LocalDate.now();
        // Two transactions in the current month: $120 (90 pts) + $75 (25 pts) = 115 pts
        List<Transaction> transactions = List.of(
                buildTransaction(alice, 120.0, today.withDayOfMonth(1).plusDays(2)),
                buildTransaction(alice, 75.0,  today.withDayOfMonth(1).plusDays(4))
        );

        when(customerRepository.findById(101L)).thenReturn(Optional.of(alice));
        when(transactionRepository.findByCustomer_IdAndTransactionDateBetween(
                eq(101L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(transactions);

        CustomerRewardDTO result = rewardsService.getRewardsForCustomer(101L);

        int currentMonthPoints = result.getMonthlyRewards().get(2).getPoints();
        assertThat(currentMonthPoints).isEqualTo(90 + 25); // 115
        assertThat(result.getTotalPoints()).isEqualTo(115);
    }

    @Test
    @DisplayName("Monthly rewards list size equals the configured calculationMonths")
    void getRewardsForCustomer_monthlyRewardsListSizeEqualsConfiguredWindow() {
        when(customerRepository.findById(101L)).thenReturn(Optional.of(alice));
        when(transactionRepository.findByCustomer_IdAndTransactionDateBetween(
                eq(101L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Collections.emptyList());

        CustomerRewardDTO result = rewardsService.getRewardsForCustomer(101L);

        assertThat(result.getMonthlyRewards()).hasSize(3);
    }

    // ------------------------------------------------------------------
    // getRewardsForCustomer — negative / exception scenarios
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Throws CustomerNotFoundException when customer ID does not exist")
    void getRewardsForCustomer_unknownCustomer_throwsNotFoundException() {
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rewardsService.getRewardsForCustomer(999L))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    @DisplayName("Throws InvalidRequestException for null customer ID")
    void getRewardsForCustomer_nullId_throwsInvalidRequestException() {
        assertThatThrownBy(() -> rewardsService.getRewardsForCustomer(null))
                .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    @DisplayName("Throws InvalidRequestException for zero customer ID")
    void getRewardsForCustomer_zeroId_throwsInvalidRequestException() {
        assertThatThrownBy(() -> rewardsService.getRewardsForCustomer(0L))
                .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    @DisplayName("Throws InvalidRequestException for negative customer ID")
    void getRewardsForCustomer_negativeId_throwsInvalidRequestException() {
        assertThatThrownBy(() -> rewardsService.getRewardsForCustomer(-1L))
                .isInstanceOf(InvalidRequestException.class);
    }

    // ------------------------------------------------------------------
    // getRewardsForAllCustomers
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Returns reward summaries for every customer in the system")
    void getRewardsForAllCustomers_multipleCustomers_returnsAllSummaries() {
        Customer bob = Customer.builder().id(102L).name("Bob Smith").build();

        when(customerRepository.findAll()).thenReturn(List.of(alice, bob));
        when(transactionRepository.findByCustomer_IdAndTransactionDateBetween(
                any(Long.class), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Collections.emptyList());

        List<CustomerRewardDTO> results = rewardsService.getRewardsForAllCustomers();

        assertThat(results).hasSize(2);
        assertThat(results).extracting(CustomerRewardDTO::getCustomerId)
                .containsExactlyInAnyOrder(101L, 102L);
    }

    @Test
    @DisplayName("Returns an empty list when no customers are registered")
    void getRewardsForAllCustomers_noCustomers_returnsEmptyList() {
        when(customerRepository.findAll()).thenReturn(Collections.emptyList());

        List<CustomerRewardDTO> results = rewardsService.getRewardsForAllCustomers();

        assertThat(results).isEmpty();
    }

    // ------------------------------------------------------------------
    // Helper
    // ------------------------------------------------------------------

    /**
     * Builds a {@link Transaction} stub for the given customer, amount, and date.
     */
    private Transaction buildTransaction(Customer customer, double amount, LocalDate date) {
        return Transaction.builder()
                .id((long) (Math.random() * 10000))
                .customer(customer)
                .amount(amount)
                .transactionDate(date)
                .build();
    }
}
