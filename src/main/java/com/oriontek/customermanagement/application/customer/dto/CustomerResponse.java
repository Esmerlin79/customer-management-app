package com.oriontek.customermanagement.application.customer.dto;

import com.oriontek.customermanagement.application.address.dto.AddressResponse;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * DTO for customer response.
 */
@Builder
public record CustomerResponse(
        UUID id,
        String firstName,
        String lastName,
        String fullName,
        String email,
        String phone,
        String documentType,
        String documentNumber,
        String companyName,
        String status,
        List<AddressResponse> addresses,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
