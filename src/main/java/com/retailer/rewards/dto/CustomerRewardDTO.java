package com.retailer.rewards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object representing the complete reward summary for a single customer,
 * including per-month breakdowns and total accumulated points.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Complete reward summary for a customer")
public class CustomerRewardDTO {

    /**
     * Unique identifier of the customer.
     */
    @Schema(description = "Customer ID", example = "101")
    private Long customerId;

    /**
     * Full name of the customer.
     */
    @Schema(description = "Customer name", example = "Alice Johnson")
    private String customerName;

    /**
     * List of monthly reward breakdowns covering the configured calculation window.
     * Months with no transactions will still appear with 0 points.
     */
    @Schema(description = "Reward points earned per month")
    private List<MonthlyRewardDTO> monthlyRewards;

    /**
     * Sum of all points earned across every month in the calculation window.
     */
    @Schema(description = "Total reward points across all months", example = "365")
    private int totalPoints;
}
