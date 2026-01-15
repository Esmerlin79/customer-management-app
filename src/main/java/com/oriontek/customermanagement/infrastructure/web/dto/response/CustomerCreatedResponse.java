package com.oriontek.customermanagement.infrastructure.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * Response DTO after creating a customer.
 */
@Schema(description = "Response after creating a customer")
public record CustomerCreatedResponse(
        @Schema(description = "ID of the created customer")
        UUID id,

        @Schema(description = "Success message")
        String message
) {}
