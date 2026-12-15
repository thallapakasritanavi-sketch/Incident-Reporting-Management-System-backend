package com.incident.management.dto;

import com.incident.management.model.Priority;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Request body for reporting a new incident")
public record IncidentRequest(
        @Schema(description = "Concise title summarizing the incident", example = "Payment gateway timeout")
        @NotBlank(message = "Title is required")
        @Size(min = 3, max = 150, message = "Title must be between 3 and 150 characters")
        String title,

        @Schema(description = "Detailed description of the issue", example = "Customers see HTTP 504 errors during checkout.")
        @NotBlank(message = "Description is required")
        @Size(min = 5, max = 2000, message = "Description must be between 5 and 2000 characters")
        String description,

        @Schema(description = "Initial priority level (LOW, MEDIUM, HIGH, CRITICAL)", example = "MEDIUM")
        @NotNull(message = "Priority is required")
        Priority priority
) {
}
