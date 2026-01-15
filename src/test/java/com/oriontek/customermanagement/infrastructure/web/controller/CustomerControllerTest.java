package com.oriontek.customermanagement.infrastructure.web.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.oriontek.customermanagement.application.customer.dto.CustomerResponse;
import com.oriontek.customermanagement.infrastructure.web.dto.request.CreateCustomerRequest;
import com.oriontek.customermanagement.infrastructure.web.exception.GlobalExceptionHandler;
import com.oriontek.customermanagement.shared.cqrs.CommandBus;
import com.oriontek.customermanagement.shared.cqrs.QueryBus;
import com.oriontek.customermanagement.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for CustomerController using standalone MockMvc setup.
 * This approach avoids Spring Security context loading issues.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CustomerController Tests")
class CustomerControllerTest {

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private CommandBus commandBus;

    @Mock
    private QueryBus queryBus;

    @InjectMocks
    private CustomerController customerController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(customerController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("POST /customers - Should create customer")
    void shouldCreateCustomer() throws Exception {
        UUID customerId = UUID.randomUUID();
        when(commandBus.dispatch(any())).thenReturn(customerId);

        var request = new CreateCustomerRequest(
                "Juan",
                "Pérez",
                "juan@email.com",
                "+1-809-555-1234",
                "Cédula",
                "001-1234567-8",
                "OrionTek",
                null
        );

        mockMvc.perform(post("/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(customerId.toString()))
                .andExpect(jsonPath("$.message").value("Customer created successfully"));
    }

    @Test
    @DisplayName("POST /customers - Should return 400 for invalid request")
    void shouldReturn400ForInvalidRequest() throws Exception {
        var request = new CreateCustomerRequest(
                "", // Invalid: empty first name
                "Pérez",
                "invalid-email", // Invalid email
                null,
                null,
                null,
                null,
                null
        );

        mockMvc.perform(post("/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /customers/{id} - Should return customer")
    void shouldReturnCustomer() throws Exception {
        UUID customerId = UUID.randomUUID();
        var response = CustomerResponse.builder()
                .id(customerId)
                .firstName("Juan")
                .lastName("Pérez")
                .fullName("Juan Pérez")
                .email("juan@email.com")
                .status("ACTIVE")
                .addresses(Collections.emptyList())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(queryBus.dispatch(any())).thenReturn(response);

        mockMvc.perform(get("/v1/customers/{id}", customerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(customerId.toString()))
                .andExpect(jsonPath("$.firstName").value("Juan"))
                .andExpect(jsonPath("$.lastName").value("Pérez"));
    }

    @Test
    @DisplayName("GET /customers/{id} - Should return 404 for non-existent customer")
    void shouldReturn404ForNonExistentCustomer() throws Exception {
        UUID customerId = UUID.randomUUID();
        when(queryBus.dispatch(any())).thenThrow(new ResourceNotFoundException("Customer", customerId));

        mockMvc.perform(get("/v1/customers/{id}", customerId))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /customers/{id} - Should delete customer")
    void shouldDeleteCustomer() throws Exception {
        UUID customerId = UUID.randomUUID();
        when(commandBus.dispatch(any())).thenReturn(null);

        mockMvc.perform(delete("/v1/customers/{id}", customerId))
                .andExpect(status().isNoContent());
    }
}
