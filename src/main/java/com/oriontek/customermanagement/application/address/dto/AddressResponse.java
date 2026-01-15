package com.oriontek.customermanagement.application.address.dto;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for address response.
 */
@Builder
public record AddressResponse(
        UUID id,
        String type,
        String street,
        String number,
        String apartment,
        String city,
        String state,
        String country,
        String postalCode,
        String reference,
        String fullAddress,
        Boolean isPrimary,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
