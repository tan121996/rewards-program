package com.retailer.rewards.repository;

import com.retailer.rewards.entity.Transaction;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for {@link Transaction} entities.
 *
 * <p>Supports retrieval of transactions for a specific customer within a date range,
 * which is the core query used to calculate monthly reward points.</p>
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Retrieves all transactions for the given customer that fall within the
     * specified inclusive date range.
     *
     * @param customerId the ID of the customer whose transactions are sought
     * @param startDate  the start date of the range (inclusive)
     * @param endDate    the end date of the range (inclusive)
     * @return a list of matching transactions; empty list if none found
     */
    List<Transaction> findByCustomer_IdAndTransactionDateBetween(
            Long customerId, LocalDate startDate, LocalDate endDate);
}
