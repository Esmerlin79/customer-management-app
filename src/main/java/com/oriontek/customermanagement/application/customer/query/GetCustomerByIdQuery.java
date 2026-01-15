package com.oriontek.customermanagement.application.customer.query;

import com.oriontek.customermanagement.application.customer.dto.CustomerResponse;
import com.oriontek.customermanagement.shared.cqrs.Query;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.UUID;

/**
 * Query to get a customer by ID with all addresses.
 */
@Builder
public record GetCustomerByIdQuery(
        @NotNull(message = "Customer ID is required")
        UUID customerId
) implements Query<CustomerResponse> {
}
