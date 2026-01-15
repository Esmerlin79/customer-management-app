package com.oriontek.customermanagement.application.address.command;

import com.oriontek.customermanagement.shared.cqrs.Command;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.util.UUID;

/**
 * Command to update an existing address.
 */
@Builder
public record UpdateAddressCommand(
        @NotNull(message = "Address ID is required")
        UUID addressId,

        String type,

        @Size(max = 200, message = "Street must not exceed 200 characters")
        String street,

        @Size(max = 20, message = "Number must not exceed 20 characters")
        String number,

        @Size(max = 100, message = "Apartment must not exceed 100 characters")
        String apartment,

        @Size(max = 100, message = "City must not exceed 100 characters")
        String city,

        @Size(max = 100, message = "State must not exceed 100 characters")
        String state,

        @Size(max = 100, message = "Country must not exceed 100 characters")
        String country,

        @Size(max = 20, message = "Postal code must not exceed 20 characters")
        String postalCode,

        @Size(max = 500, message = "Reference must not exceed 500 characters")
        String reference,

        Boolean isPrimary
) implements Command<Void> {
}
