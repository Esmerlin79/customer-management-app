package com.oriontek.customermanagement.infrastructure.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for adding a new address.
 */
@Schema(description = "Request to add a new address")
public record AddAddressRequest(
        @Schema(description = "Type of address", example = "HOME", allowableValues = {"HOME", "WORK", "BILLING", "SHIPPING", "OTHER"})
        String type,

        @Schema(description = "Street name", example = "Calle Aida Cartagena Portalatín")
        @NotBlank(message = "Street is required")
        @Size(max = 200, message = "Street must not exceed 200 characters")
        String street,

        @Schema(description = "House/building number", example = "6")
        @Size(max = 20, message = "Number must not exceed 20 characters")
        String number,

        @Schema(description = "Apartment or suite", example = "Suite 201")
        @Size(max = 100, message = "Apartment must not exceed 100 characters")
        String apartment,

        @Schema(description = "City name", example = "Santo Domingo")
        @NotBlank(message = "City is required")
        @Size(max = 100, message = "City must not exceed 100 characters")
        String city,

        @Schema(description = "State or province", example = "Distrito Nacional")
        @Size(max = 100, message = "State must not exceed 100 characters")
        String state,

        @Schema(description = "Country", example = "República Dominicana")
        @NotBlank(message = "Country is required")
        @Size(max = 100, message = "Country must not exceed 100 characters")
        String country,

        @Schema(description = "Postal code", example = "10101")
        @Size(max = 20, message = "Postal code must not exceed 20 characters")
        String postalCode,

        @Schema(description = "Reference or additional directions", example = "Near Plaza Central")
        @Size(max = 500, message = "Reference must not exceed 500 characters")
        String reference,

        @Schema(description = "Whether this is the primary address", example = "true")
        Boolean isPrimary
) {}
