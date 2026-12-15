package com.incident.management.dto;

import com.incident.management.model.IncidentStatus;
import com.incident.management.model.Priority;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

@Schema(description = "Request body for updating an existing incident (RESOLVER only). Priority cannot decrease.")
public record IncidentUpdateRequest(
        @Schema(description = "Optional updated title", example = "Payment gateway outage - Production")
        @Size(min = 3, max = 150, message = "Title must be between 3 and 150 characters")
        String title,

        @Schema(description = "Optional updated description", example = "Root cause identified as upstream TLS handshake timeout.")
        @Size(min = 5, max = 2000, message = "Description must be between 5 and 2000 characters")
        String description,

        @Schema(description = "Optional new priority (must be equal to or higher than current priority)", example = "HIGH")
        Priority priority,

        @Schema(description = "Optional updated lifecycle status", example = "IN_PROGRESS")
        IncidentStatus status,

        @Schema(description = "Optional resolver notes", example = "Switched traffic to secondary payment processor.")
        @Size(max = 2000, message = "Resolution notes cannot exceed 2000 characters")
        String resolutionNotes
) {
}
