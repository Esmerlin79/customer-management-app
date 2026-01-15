package com.oriontek.customermanagement.application.address.command;

import com.oriontek.customermanagement.shared.cqrs.Command;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.UUID;

/**
 * Command to delete an address.
 */
@Builder
public record DeleteAddressCommand(
        @NotNull(message = "Address ID is required")
        UUID addressId
) implements Command<Void> {
}
