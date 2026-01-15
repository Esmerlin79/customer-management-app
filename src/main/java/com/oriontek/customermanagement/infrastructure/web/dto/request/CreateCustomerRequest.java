package com.oriontek.customermanagement.infrastructure.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request DTO for creating a new customer.
 */
@Schema(description = "Request to create a new customer")
public record CreateCustomerRequest(
        @Schema(description = "Customer's first name", example = "Juan")
        @NotBlank(message = "First name is required")
        @Size(max = 100, message = "First name must not exceed 100 characters")
        String firstName,

        @Schema(description = "Customer's last name", example = "Pérez")
        @NotBlank(message = "Last name is required")
        @Size(max = 100, message = "Last name must not exceed 100 characters")
        String lastName,

        @Schema(description = "Customer's email address", example = "juan.perez@email.com")
        @NotBlank(message = "Email is required")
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

        @Schema(description = "List of addresses for the customer")
        @Valid
        List<AddressRequest> addresses
) {
    @Schema(description = "Address details")
    public record AddressRequest(
            @Schema(description = "Type of address", example = "HOME", allowableValues = {"HOME", "WORK", "BILLING", "SHIPPING", "OTHER"})
            String type,

            @Schema(description = "Street name", example = "Calle Aida Cartagena Portalatín")
            @NotBlank(message = "Street is required")
            @Size(max = 200, message = "Street must not exceed 200 characters")
            String street,

            @Schema(description = "House/building number", example = "6")
            @Size(max = 20, message = "Number must not exceed 20 characters")
            String number,

            @Schema(description = "Apartment or suite", example = "Suite 201")
            @Size(max = 100, message = "Apartment must not exceed 100 characters")
            String apartment,

            @Schema(description = "City name", example = "Santo Domingo")
            @NotBlank(message = "City is required")
            @Size(max = 100, message = "City must not exceed 100 characters")
            String city,

            @Schema(description = "State or province", example = "Distrito Nacional")
            @Size(max = 100, message = "State must not exceed 100 characters")
            String state,

            @Schema(description = "Country", example = "República Dominicana")
            @NotBlank(message = "Country is required")
            @Size(max = 100, message = "Country must not exceed 100 characters")
            String country,

            @Schema(description = "Postal code", example = "10101")
            @Size(max = 20, message = "Postal code must not exceed 20 characters")
            String postalCode,

            @Schema(description = "Reference or additional directions", example = "Near Plaza Central")
            @Size(max = 500, message = "Reference must not exceed 500 characters")
            String reference,

            @Schema(description = "Whether this is the primary address", example = "true")
            Boolean isPrimary
    ) {}
}
