package com.oriontek.customermanagement.application.customer.command;

import com.oriontek.customermanagement.shared.cqrs.Command;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.util.UUID;

/**
 * Command to update an existing customer's information.
 */
@Builder
public record UpdateCustomerCommand(
        @NotNull(message = "Customer ID is required")
        UUID customerId,

        @Size(max = 100, message = "First name must not exceed 100 characters")
        String firstName,

        @Size(max = 100, message = "Last name must not exceed 100 characters")
        String lastName,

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

        String status
) implements Command<Void> {
}
