package com.retailer.rewards.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * JPA entity representing a purchase transaction made by a customer.
 *
 * <p>Each transaction records the customer, the amount spent, and the date
 * on which the purchase occurred. Reward points are calculated based on the
 * transaction amount.</p>
 */
@Entity
@Table(name = "transactions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    /**
     * Auto-generated unique identifier for this transaction.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The customer who made this purchase.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    /**
     * The total dollar amount spent in this transaction.
     * Must be a non-negative value.
     */
    @Column(name = "amount", nullable = false)
    private double amount;

    /**
     * The date on which the transaction was recorded.
     */
    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;
}
