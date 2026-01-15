package com.oriontek.customermanagement.application.customer.command;

import com.oriontek.customermanagement.shared.cqrs.Command;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

/**
 * Command to create a new customer with optional addresses.
 */
@Builder
public record CreateCustomerCommand(
        @NotBlank(message = "First name is required")
        @Size(max = 100, message = "First name must not exceed 100 characters")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 100, message = "Last name must not exceed 100 characters")
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        String email,

        @Size(max = 20, message = "Phone must not exceed 20 characters")
        String phone,

        @Size(max = 50, message = "Document type must not exceed 50 characters")
        String documentType,

        @Size(max = 30, message = "Document number must not exceed 30 characters")
        String documentNumber,

        @Size(max = 100, message = "Company name must not exceed 100 characters")
        String companyName,

        @Valid
        List<AddressData> addresses
) implements Command<UUID> {

    @Builder
    public record AddressData(
            String type,

            @NotBlank(message = "Street is required")
            @Size(max = 200, message = "Street must not exceed 200 characters")
            String street,

            @Size(max = 20, message = "Number must not exceed 20 characters")
            String number,

            @Size(max = 100, message = "Apartment must not exceed 100 characters")
            String apartment,

            @NotBlank(message = "City is required")
            @Size(max = 100, message = "City must not exceed 100 characters")
            String city,

            @Size(max = 100, message = "State must not exceed 100 characters")
            String state,

            @NotBlank(message = "Country is required")
            @Size(max = 100, message = "Country must not exceed 100 characters")
            String country,

            @Size(max = 20, message = "Postal code must not exceed 20 characters")
            String postalCode,

            @Size(max = 500, message = "Reference must not exceed 500 characters")
            String reference,

            Boolean isPrimary
    ) {}
}
