package com.retailer.rewards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object representing reward points earned by a customer
 * in a specific calendar month.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Reward points earned in a specific month")
public class MonthlyRewardDTO {

    /**
     * Name of the month (e.g., "JANUARY", "FEBRUARY").
     */
    @Schema(description = "Calendar month name", example = "MARCH")
    private String month;

    /**
     * Calendar year for this entry.
     */
    @Schema(description = "Calendar year", example = "2026")
    private int year;

    /**
     * Total reward points earned during this month.
     */
    @Schema(description = "Points earned in this month", example = "90")
    private int points;
}
