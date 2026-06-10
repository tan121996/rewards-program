package com.retailer.rewards.repository;

import com.retailer.rewards.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for {@link Customer} entities.
 *
 * <p>Provides standard CRUD operations and allows retrieval of all customers
 * stored in the database.</p>
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
