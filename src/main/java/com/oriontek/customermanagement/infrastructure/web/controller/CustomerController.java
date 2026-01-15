package com.oriontek.customermanagement.infrastructure.web.controller;

import com.oriontek.customermanagement.application.customer.command.CreateCustomerCommand;
import com.oriontek.customermanagement.application.customer.command.DeleteCustomerCommand;
import com.oriontek.customermanagement.application.customer.command.UpdateCustomerCommand;
import com.oriontek.customermanagement.application.customer.dto.CustomerResponse;
import com.oriontek.customermanagement.application.customer.query.GetCustomerByIdQuery;
import com.oriontek.customermanagement.application.customer.query.ListCustomersQuery;
import com.oriontek.customermanagement.application.customer.query.SearchCustomersQuery;
import com.oriontek.customermanagement.infrastructure.web.dto.request.CreateCustomerRequest;
import com.oriontek.customermanagement.infrastructure.web.dto.request.UpdateCustomerRequest;
import com.oriontek.customermanagement.infrastructure.web.dto.response.CustomerCreatedResponse;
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
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

/**
 * REST Controller for Customer operations.
 * Implements CQRS pattern with separate command and query handling.
 */
@RestController
@RequestMapping("/v1/customers")
@RequiredArgsConstructor
@Tag(name = "Customers", description = "Customer management endpoints")
public class CustomerController {

    private final CommandBus commandBus;
    private final QueryBus queryBus;

    @PostMapping
    @Operation(summary = "Create a new customer", description = "Creates a new customer with optional addresses")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Customer created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CustomerCreatedResponse> createCustomer(
            @Valid @RequestBody CreateCustomerRequest request) {

        CreateCustomerCommand command = CreateCustomerCommand.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .phone(request.phone())
                .documentType(request.documentType())
                .documentNumber(request.documentNumber())
                .companyName(request.companyName())
                .addresses(request.addresses() != null
                        ? request.addresses().stream()
                        .map(this::mapAddressData)
                        .toList()
                        : null)
                .build();

        UUID customerId = commandBus.dispatch(command);

        return ResponseEntity
                .created(URI.create("/api/v1/customers/" + customerId))
                .body(new CustomerCreatedResponse(customerId, "Customer created successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get customer by ID", description = "Retrieves a customer with all addresses")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Customer found"),
            @ApiResponse(responseCode = "404", description = "Customer not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CustomerResponse> getCustomer(
            @Parameter(description = "Customer ID") @PathVariable UUID id) {

        GetCustomerByIdQuery query = GetCustomerByIdQuery.builder()
                .customerId(id)
                .build();

        CustomerResponse customer = queryBus.dispatch(query);

        return ResponseEntity.ok(customer);
    }

    @GetMapping
    @Operation(summary = "List customers", description = "Lists customers with pagination and optional filtering")
    public ResponseEntity<Page<CustomerResponse>> listCustomers(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Filter by status") @RequestParam(required = false) String status,
            @Parameter(description = "Sort by field") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "DESC") String sortDirection) {

        ListCustomersQuery query = ListCustomersQuery.builder()
                .page(page)
                .size(size)
                .status(status)
                .sortBy(sortBy)
                .sortDirection(sortDirection)
                .build();

        Page<CustomerResponse> customers = queryBus.dispatch(query);

        return ResponseEntity.ok(customers);
    }

    @GetMapping("/search")
    @Operation(summary = "Search customers", description = "Searches customers by keyword across multiple fields")
    public ResponseEntity<Page<CustomerResponse>> searchCustomers(
            @Parameter(description = "Search keyword") @RequestParam String keyword,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size) {

        SearchCustomersQuery query = SearchCustomersQuery.builder()
                .keyword(keyword)
                .page(page)
                .size(size)
                .build();

        Page<CustomerResponse> customers = queryBus.dispatch(query);

        return ResponseEntity.ok(customers);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update customer", description = "Updates an existing customer's information")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Customer updated successfully"),
            @ApiResponse(responseCode = "404", description = "Customer not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request data")
    })
    public ResponseEntity<Void> updateCustomer(
            @Parameter(description = "Customer ID") @PathVariable UUID id,
            @Valid @RequestBody UpdateCustomerRequest request) {

        UpdateCustomerCommand command = UpdateCustomerCommand.builder()
                .customerId(id)
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .phone(request.phone())
                .documentType(request.documentType())
                .documentNumber(request.documentNumber())
                .companyName(request.companyName())
                .status(request.status())
                .build();

        commandBus.dispatch(command);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete customer", description = "Deletes a customer and all associated addresses")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Customer deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Customer not found")
    })
    public ResponseEntity<Void> deleteCustomer(
            @Parameter(description = "Customer ID") @PathVariable UUID id) {

        DeleteCustomerCommand command = DeleteCustomerCommand.builder()
                .customerId(id)
                .build();

        commandBus.dispatch(command);

        return ResponseEntity.noContent().build();
    }

    private CreateCustomerCommand.AddressData mapAddressData(CreateCustomerRequest.AddressRequest address) {
        return CreateCustomerCommand.AddressData.builder()
                .type(address.type())
                .street(address.street())
                .number(address.number())
                .apartment(address.apartment())
                .city(address.city())
                .state(address.state())
                .country(address.country())
                .postalCode(address.postalCode())
                .reference(address.reference())
                .isPrimary(address.isPrimary())
                .build();
    }
}
