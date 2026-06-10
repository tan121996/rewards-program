package com.retailer.rewards.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.retailer.rewards.dto.CustomerRewardDTO;
import com.retailer.rewards.dto.MonthlyRewardDTO;
import com.retailer.rewards.exception.CustomerNotFoundException;
import com.retailer.rewards.exception.GlobalExceptionHandler;
import com.retailer.rewards.exception.InvalidRequestException;
import com.retailer.rewards.service.RewardsService;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Unit tests for {@link RewardsController} using {@link MockMvc}.
 *
 * <p>The Spring context loads only the web layer; the service is mocked.
 * The {@link GlobalExceptionHandler} is imported to validate error response shapes.</p>
 */
@WebMvcTest(RewardsController.class)
@Import(GlobalExceptionHandler.class)
@DisplayName("RewardsController Unit Tests")
class RewardsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RewardsService rewardsService;

    // ------------------------------------------------------------------
    // GET /api/rewards/{customerId}
    // ------------------------------------------------------------------

    @Test
    @DisplayName("200 OK with correct body when customer exists")
    void getRewardsForCustomer_validId_returns200WithBody() throws Exception {
        CustomerRewardDTO dto = buildSampleRewardDTO(101L, "Alice Johnson", 365);

        when(rewardsService.getRewardsForCustomer(101L)).thenReturn(dto);

        mockMvc.perform(get("/api/rewards/101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(101))
                .andExpect(jsonPath("$.customerName").value("Alice Johnson"))
                .andExpect(jsonPath("$.totalPoints").value(365))
                .andExpect(jsonPath("$.monthlyRewards").isArray())
                .andExpect(jsonPath("$.monthlyRewards.length()").value(3));
    }

    @Test
    @DisplayName("404 Not Found when customer does not exist")
    void getRewardsForCustomer_nonExistentId_returns404() throws Exception {
        when(rewardsService.getRewardsForCustomer(999L))
                .thenThrow(new CustomerNotFoundException(999L));

        mockMvc.perform(get("/api/rewards/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Customer with ID 999 not found."));
    }

    @Test
    @DisplayName("400 Bad Request for non-numeric customer ID in path")
    void getRewardsForCustomer_nonNumericId_returns400() throws Exception {
        mockMvc.perform(get("/api/rewards/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("400 Bad Request when service throws InvalidRequestException")
    void getRewardsForCustomer_invalidId_returns400() throws Exception {
        when(rewardsService.getRewardsForCustomer(0L))
                .thenThrow(new InvalidRequestException("Customer ID must be a positive number."));

        mockMvc.perform(get("/api/rewards/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Customer ID must be a positive number."));
    }

    // ------------------------------------------------------------------
    // GET /api/rewards/allCustomers
    // ------------------------------------------------------------------

    @Test
    @DisplayName("200 OK with list of all customers")
    void getRewardsForAllCustomers_multipleCustomers_returns200WithList() throws Exception {
        List<CustomerRewardDTO> dtos = List.of(
                buildSampleRewardDTO(101L, "Alice Johnson", 365),
                buildSampleRewardDTO(102L, "Bob Smith", 310)
        );

        when(rewardsService.getRewardsForAllCustomers()).thenReturn(dtos);

        mockMvc.perform(get("/api/rewards/allCustomers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].customerId").value(101))
                .andExpect(jsonPath("$[1].customerId").value(102));
    }

    @Test
    @DisplayName("200 OK with empty list when no customers are registered")
    void getRewardsForAllCustomers_noCustomers_returns200WithEmptyList() throws Exception {
        when(rewardsService.getRewardsForAllCustomers()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/rewards/allCustomers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // ------------------------------------------------------------------
    // Helper
    // ------------------------------------------------------------------

    /**
     * Builds a sample {@link CustomerRewardDTO} with three monthly stubs.
     */
    private CustomerRewardDTO buildSampleRewardDTO(Long id, String name, int totalPoints) {
        List<MonthlyRewardDTO> monthly = List.of(
                MonthlyRewardDTO.builder().month("APRIL").year(2026).points(90).build(),
                MonthlyRewardDTO.builder().month("MAY").year(2026).points(25).build(),
                MonthlyRewardDTO.builder().month("JUNE").year(2026).points(250).build()
        );
        return CustomerRewardDTO.builder()
                .customerId(id)
                .customerName(name)
                .monthlyRewards(monthly)
                .totalPoints(totalPoints)
                .build();
    }
}
