package com.retailer.rewards.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * JPA entity representing a customer in the rewards program.
 *
 * <p>Each customer has a unique identifier and name, and participates
 * in the rewards program by accumulating points from their transactions.</p>
 */
@Entity
@Table(name = "customers")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    /**
     * Unique identifier for the customer. Assigned explicitly (not auto-generated).
     */
    @Id
    private Long id;

    /**
     * Full name of the customer.
     */
    @Column(name = "name", nullable = false, length = 100)
    private String name;
}
