package com.oriontek.customermanagement.infrastructure.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for updating an existing customer.
 */
@Schema(description = "Request to update an existing customer")
public record UpdateCustomerRequest(
        @Schema(description = "Customer's first name", example = "Juan")
        @Size(max = 100, message = "First name must not exceed 100 characters")
        String firstName,

        @Schema(description = "Customer's last name", example = "Pérez")
        @Size(max = 100, message = "Last name must not exceed 100 characters")
        String lastName,

        @Schema(description = "Customer's email address", example = "juan.perez@email.com")
        @Email(message = "Email must be valid")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        String email,

        @Schema(description = "Customer's phone number", example = "+1-809-555-1234")
        @Size(max = 20, message = "Phone must not exceed 20 characters")
        String phone,

        @Schema(description = "Type of identification document", example = "Cédula")
        @Size(max = 50, message = "Document type must not exceed 50 characters")
        String documentType,

        @Schema(description = "Document identification number", example = "001-1234567-8")
        @Size(max = 30, message = "Document number must not exceed 30 characters")
        String documentNumber,

        @Schema(description = "Company name if customer is a business", example = "OrionTek SRL")
        @Size(max = 100, message = "Company name must not exceed 100 characters")
        String companyName,

        @Schema(description = "Customer status", example = "ACTIVE", allowableValues = {"ACTIVE", "INACTIVE", "SUSPENDED"})
        String status
) {}
