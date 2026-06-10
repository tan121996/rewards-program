package com.retailer.rewards.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Unit tests for {@link RewardsCalculator}.
 *
 * <p>Covers boundary conditions, normal cases, negative/zero input,
 * and decimal truncation behaviour.</p>
 */
@DisplayName("RewardsCalculator Unit Tests")
class RewardsCalculatorTest {

    // ------------------------------------------------------------------
    // Boundary and edge cases
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Zero amount should earn 0 points")
    void calculatePoints_zeroAmount_returnsZero() {
        assertEquals(0, RewardsCalculator.calculatePoints(0));
    }

    @Test
    @DisplayName("Negative amount should earn 0 points")
    void calculatePoints_negativeAmount_returnsZero() {
        assertEquals(0, RewardsCalculator.calculatePoints(-50));
    }

    @Test
    @DisplayName("Amount below $50 should earn 0 points")
    void calculatePoints_amountBelow50_returnsZero() {
        assertEquals(0, RewardsCalculator.calculatePoints(30));
    }

    @Test
    @DisplayName("Amount exactly $50 should earn 0 points (exclusive lower bound)")
    void calculatePoints_amountExactly50_returnsZero() {
        assertEquals(0, RewardsCalculator.calculatePoints(50));
    }

    @Test
    @DisplayName("Amount of $51 should earn 1 point")
    void calculatePoints_amountJustAbove50_returnsOnePoint() {
        assertEquals(1, RewardsCalculator.calculatePoints(51));
    }

    @Test
    @DisplayName("Amount of $75 should earn 25 points (in the $50–$100 band)")
    void calculatePoints_amountInMiddleBand_returnsCorrectPoints() {
        // 1 * (75 - 50) = 25
        assertEquals(25, RewardsCalculator.calculatePoints(75));
    }

    @Test
    @DisplayName("Amount exactly $100 should earn 50 points")
    void calculatePoints_amountExactly100_returns50Points() {
        // 1 * (100 - 50) = 50
        assertEquals(50, RewardsCalculator.calculatePoints(100));
    }

    @Test
    @DisplayName("Amount of $101 should earn 52 points")
    void calculatePoints_amountJustAbove100_returnsCorrectPoints() {
        // 2 * (101 - 100) + 1 * (100 - 50) = 2 + 50 = 52
        assertEquals(52, RewardsCalculator.calculatePoints(101));
    }

    @Test
    @DisplayName("Amount of $120 should earn 90 points (example from spec)")
    void calculatePoints_amount120_returns90Points() {
        // 2 * (120 - 100) + 1 * (100 - 50) = 40 + 50 = 90
        assertEquals(90, RewardsCalculator.calculatePoints(120));
    }

    @Test
    @DisplayName("Amount of $200 should earn 250 points")
    void calculatePoints_amount200_returns250Points() {
        // 2 * (200 - 100) + 1 * (100 - 50) = 200 + 50 = 250
        assertEquals(250, RewardsCalculator.calculatePoints(200));
    }

    @Test
    @DisplayName("Decimal cents should be truncated — $120.99 treated as $120")
    void calculatePoints_decimalAmount_truncatesCorrectly() {
        assertEquals(90, RewardsCalculator.calculatePoints(120.99));
    }

    @Test
    @DisplayName("$49.99 truncates to $49, earning 0 points")
    void calculatePoints_justBelow50_truncatesToZero() {
        assertEquals(0, RewardsCalculator.calculatePoints(49.99));
    }

    // ------------------------------------------------------------------
    // Parameterized batch: amount → expected points
    // ------------------------------------------------------------------

    @ParameterizedTest(name = "${0} → {1} pts")
    @CsvSource({
        "0,     0",
        "10,    0",
        "50,    0",
        "51,    1",
        "75,    25",
        "99,    49",
        "100,   50",
        "101,   52",
        "120,   90",
        "150,   150",
        "200,   250",
        "300,   450"
    })
    @DisplayName("Parameterized: various amounts produce expected points")
    void calculatePoints_parameterized(double amount, int expectedPoints) {
        assertEquals(expectedPoints, RewardsCalculator.calculatePoints(amount));
    }
}
