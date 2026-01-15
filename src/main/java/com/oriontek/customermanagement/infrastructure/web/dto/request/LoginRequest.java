package com.oriontek.customermanagement.infrastructure.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for user login.
 */
@Schema(description = "Login request")
public record LoginRequest(
        @Schema(description = "User email", example = "admin@oriontek.do")
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        String email,

        @Schema(description = "User password", example = "admin123")
        @NotBlank(message = "Password is required")
        String password
) {}
