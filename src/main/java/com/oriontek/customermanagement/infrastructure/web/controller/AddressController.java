package com.oriontek.customermanagement.infrastructure.web.controller;

import com.oriontek.customermanagement.application.address.command.AddAddressCommand;
import com.oriontek.customermanagement.application.address.command.DeleteAddressCommand;
import com.oriontek.customermanagement.application.address.command.UpdateAddressCommand;
import com.oriontek.customermanagement.application.address.dto.AddressResponse;
import com.oriontek.customermanagement.application.address.query.GetAddressesByCustomerQuery;
import com.oriontek.customermanagement.infrastructure.web.dto.request.AddAddressRequest;
import com.oriontek.customermanagement.infrastructure.web.dto.request.UpdateAddressRequest;
import com.oriontek.customermanagement.infrastructure.web.dto.response.AddressCreatedResponse;
import com.oriontek.customermanagement.infrastructure.web.exception.ErrorResponse;
import com.oriontek.customermanagement.shared.cqrs.CommandBus;
import com.oriontek.customermanagement.shared.cqrs.QueryBus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Address operations.
 * Manages addresses for customers.
 */
@RestController
@RequestMapping("/v1/customers/{customerId}/addresses")
@RequiredArgsConstructor
@Tag(name = "Addresses", description = "Address management endpoints")
public class AddressController {

    private final CommandBus commandBus;
    private final QueryBus queryBus;

    @GetMapping
    @Operation(summary = "Get customer addresses", description = "Retrieves all addresses for a customer")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Addresses retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Customer not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<AddressResponse>> getAddresses(
            @Parameter(description = "Customer ID") @PathVariable UUID customerId) {

        GetAddressesByCustomerQuery query = GetAddressesByCustomerQuery.builder()
                .customerId(customerId)
                .build();

        List<AddressResponse> addresses = queryBus.dispatch(query);

        return ResponseEntity.ok(addresses);
    }

    @PostMapping
    @Operation(summary = "Add address", description = "Adds a new address to a customer")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Address added successfully"),
            @ApiResponse(responseCode = "404", description = "Customer not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request data")
    })
    public ResponseEntity<AddressCreatedResponse> addAddress(
            @Parameter(description = "Customer ID") @PathVariable UUID customerId,
            @Valid @RequestBody AddAddressRequest request) {

        AddAddressCommand command = AddAddressCommand.builder()
                .customerId(customerId)
                .type(request.type())
                .street(request.street())
                .number(request.number())
                .apartment(request.apartment())
                .city(request.city())
                .state(request.state())
                .country(request.country())
                .postalCode(request.postalCode())
                .reference(request.reference())
                .isPrimary(request.isPrimary())
                .build();

        UUID addressId = commandBus.dispatch(command);

        return ResponseEntity
                .created(URI.create("/api/v1/customers/" + customerId + "/addresses/" + addressId))
                .body(new AddressCreatedResponse(addressId, "Address added successfully"));
    }

    @PutMapping("/{addressId}")
    @Operation(summary = "Update address", description = "Updates an existing address")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Address updated successfully"),
            @ApiResponse(responseCode = "404", description = "Address not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request data")
    })
    public ResponseEntity<Void> updateAddress(
            @Parameter(description = "Customer ID") @PathVariable UUID customerId,
            @Parameter(description = "Address ID") @PathVariable UUID addressId,
            @Valid @RequestBody UpdateAddressRequest request) {

        UpdateAddressCommand command = UpdateAddressCommand.builder()
                .addressId(addressId)
                .type(request.type())
                .street(request.street())
                .number(request.number())
                .apartment(request.apartment())
                .city(request.city())
                .state(request.state())
                .country(request.country())
                .postalCode(request.postalCode())
                .reference(request.reference())
                .isPrimary(request.isPrimary())
                .build();

        commandBus.dispatch(command);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{addressId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete address", description = "Deletes an address")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Address deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Address not found")
    })
    public ResponseEntity<Void> deleteAddress(
            @Parameter(description = "Customer ID") @PathVariable UUID customerId,
            @Parameter(description = "Address ID") @PathVariable UUID addressId) {

        DeleteAddressCommand command = DeleteAddressCommand.builder()
                .addressId(addressId)
                .build();

        commandBus.dispatch(command);

        return ResponseEntity.noContent().build();
    }
}
