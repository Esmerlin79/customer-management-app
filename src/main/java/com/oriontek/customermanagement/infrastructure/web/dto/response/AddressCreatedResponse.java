package com.oriontek.customermanagement.infrastructure.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * Response DTO after adding an address.
 */
@Schema(description = "Response after adding an address")
public record AddressCreatedResponse(
        @Schema(description = "ID of the created address")
        UUID id,

        @Schema(description = "Success message")
        String message
) {}
