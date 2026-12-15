package com.incident.management.dto;

import com.incident.management.model.Role;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Authentication response containing JWT token and user profile")
public record AuthResponse(
        @Schema(description = "JWT access token", example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJyZXBvcnRlckBleGFtcGxlLmNvbSJ9...")
        String token,

        @Schema(description = "Token type", example = "Bearer")
        String tokenType,

        @Schema(description = "Authenticated user ID", example = "675d49aa2f3c4d5e6f7a8b90")
        String userId,

        @Schema(description = "User full name", example = "Alice Reporter")
        String name,

        @Schema(description = "User email address", example = "reporter@example.com")
        String email,

        @Schema(description = "Assigned user role", example = "REPORTER")
        Role role
) {
}
