package com.retailer.rewards.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object used to return structured error information in API responses
 * when an exception or validation failure occurs.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Standard API error response body")
public class ErrorResponseDTO {

    /**
     * HTTP status code of the error response.
     */
    @Schema(description = "HTTP status code", example = "404")
    private int status;

    /**
     * Short description of the error type.
     */
    @Schema(description = "Error type", example = "Not Found")
    private String error;

    /**
     * Detailed human-readable message describing what went wrong.
     */
    @Schema(description = "Detailed error message", example = "Customer with ID 999 not found.")
    private String message;

    /**
     * The request URI path where the error occurred.
     */
    @Schema(description = "Request path that caused the error", example = "/api/rewards/999")
    private String path;

    /**
     * Timestamp at which the error occurred.
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Timestamp of the error", example = "2026-06-10T12:00:00")
    private LocalDateTime timestamp;
}
