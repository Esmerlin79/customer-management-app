package com.oriontek.customermanagement.application.customer.command;

import com.oriontek.customermanagement.shared.cqrs.Command;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.UUID;

/**
 * Command to delete a customer and all associated addresses.
 */
@Builder
public record DeleteCustomerCommand(
        @NotNull(message = "Customer ID is required")
        UUID customerId
) implements Command<Void> {
}
