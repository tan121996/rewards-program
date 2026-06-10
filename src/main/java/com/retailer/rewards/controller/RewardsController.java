package com.retailer.rewards.controller;

import com.retailer.rewards.dto.CustomerRewardDTO;
import com.retailer.rewards.dto.ErrorResponseDTO;
import com.retailer.rewards.service.RewardsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller that exposes endpoints for retrieving customer reward point summaries.
 *
 * <p>Base path: {@code /api/rewards}</p>
 *
 * <p>All reward calculations cover a rolling window of months configurable via
 * {@code rewards.calculation.months} in {@code application.properties}.</p>
 */
@RestController
@RequestMapping("/api/rewards")
@Tag(name = "Rewards", description = "Endpoints for calculating customer reward points")
public class RewardsController {

    private final RewardsService rewardsService;

    /**
     * Constructs the controller with the required service dependency.
     *
     * @param rewardsService the service used to calculate reward points
     */
    public RewardsController(RewardsService rewardsService) {
        this.rewardsService = rewardsService;
    }

    /**
     * Retrieves the reward points summary for a specific customer.
     *
     * @param customerId the unique ID of the customer
     * @return 200 with reward details, or 404 if the customer does not exist
     */
    @Operation(summary = "Get rewards for a specific customer",
               description = "Returns monthly and total reward points for the given customer ID "
                             + "over the configured calculation window.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Rewards calculated successfully",
                     content = @Content(schema = @Schema(implementation = CustomerRewardDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid customer ID supplied",
                     content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Customer not found",
                     content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/{customerId}")
    public ResponseEntity<CustomerRewardDTO> getRewardsForCustomer(
            @PathVariable Long customerId) {
        CustomerRewardDTO rewardDTO = rewardsService.getRewardsForCustomer(customerId);
        return ResponseEntity.ok(rewardDTO);
    }

    /**
     * Retrieves the reward points summary for all customers in the system.
     *
     * @return 200 with a list of reward summaries; empty list if no customers exist
     */
    @Operation(summary = "Get rewards for all customers",
               description = "Returns monthly and total reward points for every registered customer "
                             + "over the configured calculation window.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Rewards calculated for all customers",
                     content = @Content(array = @ArraySchema(
                             schema = @Schema(implementation = CustomerRewardDTO.class))))
    })
    @GetMapping("/allCustomers")
    public ResponseEntity<List<CustomerRewardDTO>> getRewardsForAllCustomers() {
        List<CustomerRewardDTO> rewards = rewardsService.getRewardsForAllCustomers();
        return ResponseEntity.ok(rewards);
    }
}
