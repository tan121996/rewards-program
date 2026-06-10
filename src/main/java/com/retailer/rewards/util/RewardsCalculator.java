package com.retailer.rewards.util;

/**
 * Utility class that encapsulates the reward points calculation rules.
 *
 * <p>Points are calculated per transaction using the following rules:</p>
 * <ul>
 *   <li>2 points for every whole dollar spent <strong>over $100</strong></li>
 *   <li>1 point for every whole dollar spent <strong>between $50 and $100</strong> (exclusive of $50)</li>
 *   <li>0 points for amounts at or below $50, or for negative/zero amounts</li>
 * </ul>
 *
 * <p>Example: a $120 purchase = 2 &times; $20 + 1 &times; $50 = <strong>90 points</strong>.</p>
 *
 * <p>Decimal cents are truncated — only whole dollars count toward points.</p>
 */
public final class RewardsCalculator {

    private static final int UPPER_THRESHOLD = 100;
    private static final int LOWER_THRESHOLD = 50;
    private static final int POINTS_ABOVE_UPPER = 2;
    private static final int POINTS_IN_MIDDLE = 1;

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private RewardsCalculator() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated.");
    }

    /**
     * Calculates the reward points earned for a single transaction amount.
     *
     * <p>The calculation truncates the amount to whole dollars before applying
     * the points rules (e.g. $120.99 is treated as $120).</p>
     *
     * @param amount the transaction amount in dollars; may be a decimal value
     * @return the number of reward points earned; always 0 for non-positive amounts
     */
    public static int calculatePoints(double amount) {
        if (amount <= 0) {
            return 0;
        }

        // Truncate to whole dollars — only complete dollars earn points
        int dollars = (int) amount;
        int points = 0;

        if (dollars > UPPER_THRESHOLD) {
            // 2 points for every dollar above $100
            points += POINTS_ABOVE_UPPER * (dollars - UPPER_THRESHOLD);
            // 1 point for every dollar between $50 and $100 (always 50 points when above $100)
            points += POINTS_IN_MIDDLE * (UPPER_THRESHOLD - LOWER_THRESHOLD);
        } else if (dollars > LOWER_THRESHOLD) {
            // 1 point for every dollar between $50 and $100
            points += POINTS_IN_MIDDLE * (dollars - LOWER_THRESHOLD);
        }

        return points;
    }
}
