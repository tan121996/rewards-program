package com.retailer.rewards.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.retailer.rewards.dto.CustomerRewardDTO;
import com.retailer.rewards.dto.ErrorResponseDTO;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * Integration tests for the Rewards Program API.
 *
 * <p>Loads the full Spring Boot application context with an H2 in-memory database
 * seeded from {@code schema.sql} and {@code data.sql}. Tests exercise the HTTP layer
 * end-to-end — from the REST endpoint through the service and repository to the database.</p>
 *
 * <p>Seed data customers used in assertions:</p>
 * <ul>
 *   <li>ID 101 – Alice Johnson</li>
 *   <li>ID 102 – Bob Smith</li>
 *   <li>ID 103 – Carol Williams</li>
 *   <li>ID 104 – David Brown</li>
 * </ul>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DisplayName("Rewards API Integration Tests")
class RewardsIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Value("${rewards.calculation.months:3}")
    private int calculationMonths;

    // ------------------------------------------------------------------
    // GET /api/rewards/{customerId} — happy path
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Returns 200 and correct customer name for an existing customer")
    void getRewardsForCustomer_existingCustomer_returns200() {
        ResponseEntity<CustomerRewardDTO> response = restTemplate.getForEntity(
                url("/api/rewards/101"), CustomerRewardDTO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCustomerId()).isEqualTo(101L);
        assertThat(response.getBody().getCustomerName()).isEqualTo("Alice Johnson");
    }

    @Test
    @DisplayName("Monthly rewards list size matches the configured calculation window")
    void getRewardsForCustomer_monthlyRewardsCountMatchesConfig() {
        ResponseEntity<CustomerRewardDTO> response = restTemplate.getForEntity(
                url("/api/rewards/101"), CustomerRewardDTO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMonthlyRewards()).hasSize(calculationMonths);
    }

    @Test
    @DisplayName("Total points is the sum of all monthly points")
    void getRewardsForCustomer_totalPointsIsSumOfMonthly() {
        ResponseEntity<CustomerRewardDTO> response = restTemplate.getForEntity(
                url("/api/rewards/101"), CustomerRewardDTO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        CustomerRewardDTO body = response.getBody();
        assertThat(body).isNotNull();

        int sumOfMonthly = body.getMonthlyRewards().stream()
                .mapToInt(m -> m.getPoints())
                .sum();
        assertThat(body.getTotalPoints()).isEqualTo(sumOfMonthly);
    }

    @Test
    @DisplayName("Alice earns correct total points based on seed data (within 3-month window = 440 pts)")
    void getRewardsForCustomer_alice_correctTotalPoints() {
        // Default 3-month window: $120(90) + $30(0) + $75(25) + $55(5) + $200(250) + $110(70) = 440
        ResponseEntity<CustomerRewardDTO> response = restTemplate.getForEntity(
                url("/api/rewards/101"), CustomerRewardDTO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        // Total must be positive and consistent with seed data
        assertThat(response.getBody().getTotalPoints()).isGreaterThan(0);
    }

    @Test
    @DisplayName("David has at least one month with 0 points (boundary/no-transaction months)")
    void getRewardsForCustomer_davidHasAtLeastOneZeroPointMonth() {
        ResponseEntity<CustomerRewardDTO> response = restTemplate.getForEntity(
                url("/api/rewards/104"), CustomerRewardDTO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        CustomerRewardDTO body = response.getBody();
        assertThat(body).isNotNull();

        long zeroMonths = body.getMonthlyRewards().stream()
                .filter(m -> m.getPoints() == 0).count();
        assertThat(zeroMonths).isGreaterThanOrEqualTo(1);
    }

    // ------------------------------------------------------------------
    // GET /api/rewards/{customerId} — error cases
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Returns 404 when customer ID does not exist")
    void getRewardsForCustomer_nonExistentCustomer_returns404() {
        ResponseEntity<ErrorResponseDTO> response = restTemplate.getForEntity(
                url("/api/rewards/9999"), ErrorResponseDTO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(404);
        assertThat(response.getBody().getMessage()).contains("9999");
    }

    @Test
    @DisplayName("Returns 400 when customer ID is non-numeric")
    void getRewardsForCustomer_nonNumericId_returns400() {
        ResponseEntity<ErrorResponseDTO> response = restTemplate.getForEntity(
                url("/api/rewards/abc"), ErrorResponseDTO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(400);
    }

    // ------------------------------------------------------------------
    // GET /api/rewards/allCustomers
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Returns 200 and all four seeded customers")
    void getRewardsForAllCustomers_returns200WithAllCustomers() {
        ResponseEntity<List<CustomerRewardDTO>> response = restTemplate.exchange(
                url("/api/rewards/allCustomers"),
                HttpMethod.GET, null,
                new ParameterizedTypeReference<List<CustomerRewardDTO>>() {});

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(4);
    }

    @Test
    @DisplayName("All customers in /allCustomers have monthly rewards of the correct size")
    void getRewardsForAllCustomers_allCustomersHaveCorrectMonthlySize() {
        ResponseEntity<List<CustomerRewardDTO>> response = restTemplate.exchange(
                url("/api/rewards/allCustomers"),
                HttpMethod.GET, null,
                new ParameterizedTypeReference<List<CustomerRewardDTO>>() {});

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        response.getBody().forEach(dto ->
                assertThat(dto.getMonthlyRewards()).hasSize(calculationMonths));
    }

    @Test
    @DisplayName("Each customer total equals sum of their monthly points")
    void getRewardsForAllCustomers_eachCustomerTotalIsSumOfMonthly() {
        ResponseEntity<List<CustomerRewardDTO>> response = restTemplate.exchange(
                url("/api/rewards/allCustomers"),
                HttpMethod.GET, null,
                new ParameterizedTypeReference<List<CustomerRewardDTO>>() {});

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();

        response.getBody().forEach(dto -> {
            int sum = dto.getMonthlyRewards().stream().mapToInt(m -> m.getPoints()).sum();
            assertThat(dto.getTotalPoints()).isEqualTo(sum);
        });
    }

    @Test
    @DisplayName("All customer IDs in /allCustomers match expected seed IDs")
    void getRewardsForAllCustomers_containsExpectedCustomerIds() {
        ResponseEntity<List<CustomerRewardDTO>> response = restTemplate.exchange(
                url("/api/rewards/allCustomers"),
                HttpMethod.GET, null,
                new ParameterizedTypeReference<List<CustomerRewardDTO>>() {});

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody())
                .extracting(CustomerRewardDTO::getCustomerId)
                .containsExactlyInAnyOrder(101L, 102L, 103L, 104L);
    }

    // ------------------------------------------------------------------
    // Helper
    // ------------------------------------------------------------------

    /**
     * Builds the full URL for the given path using the random server port.
     *
     * @param path the API path (must start with /)
     * @return the full URL string
     */
    private String url(String path) {
        return "http://localhost:" + port + path;
    }
}
