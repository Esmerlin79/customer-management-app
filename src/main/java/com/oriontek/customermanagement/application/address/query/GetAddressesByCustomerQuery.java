package com.oriontek.customermanagement.application.address.query;

import com.oriontek.customermanagement.application.address.dto.AddressResponse;
import com.oriontek.customermanagement.shared.cqrs.Query;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

/**
 * Query to get all addresses for a customer.
 */
@Builder
public record GetAddressesByCustomerQuery(
        @NotNull(message = "Customer ID is required")
        UUID customerId
) implements Query<List<AddressResponse>> {
}
