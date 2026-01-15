package com.oriontek.customermanagement.infrastructure.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

/**
 * Response DTO for authentication.
 */
@Schema(description = "Authentication response with JWT token")
@Builder
public record AuthResponse(
        @Schema(description = "JWT access token")
        String accessToken,

        @Schema(description = "Token type", example = "Bearer")
        String tokenType,

        @Schema(description = "Token expiration time in milliseconds")
        long expiresIn,

        @Schema(description = "User email")
        String email,

        @Schema(description = "User full name")
        String fullName
) {}
