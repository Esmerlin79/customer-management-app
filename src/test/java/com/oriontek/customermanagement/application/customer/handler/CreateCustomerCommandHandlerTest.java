package com.oriontek.customermanagement.application.customer.handler;

import com.oriontek.customermanagement.application.customer.command.CreateCustomerCommand;
import com.oriontek.customermanagement.domain.model.Customer;
import com.oriontek.customermanagement.domain.repository.CustomerRepository;
import com.oriontek.customermanagement.shared.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CreateCustomerCommandHandler Tests")
class CreateCustomerCommandHandlerTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CreateCustomerCommandHandler handler;

    private CreateCustomerCommand validCommand;

    @BeforeEach
    void setUp() {
        validCommand = CreateCustomerCommand.builder()
                .firstName("Juan")
                .lastName("Pérez")
                .email("juan.perez@email.com")
                .phone("+1-809-555-1234")
                .documentType("Cédula")
                .documentNumber("001-1234567-8")
                .companyName("OrionTek SRL")
                .build();
    }

    @Test
    @DisplayName("Should create customer successfully")
    void shouldCreateCustomerSuccessfully() {
        UUID expectedId = UUID.randomUUID();
        Customer savedCustomer = Customer.builder()
                .id(expectedId)
                .firstName("Juan")
                .lastName("Pérez")
                .email("juan.perez@email.com")
                .build();

        when(customerRepository.existsByEmail(anyString())).thenReturn(false);
        when(customerRepository.existsByDocumentNumber(anyString())).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenReturn(savedCustomer);

        UUID result = handler.handle(validCommand);

        assertThat(result).isEqualTo(expectedId);
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    @DisplayName("Should throw exception when email already exists")
    void shouldThrowExceptionWhenEmailExists() {
        when(customerRepository.existsByEmail("juan.perez@email.com")).thenReturn(true);

        assertThatThrownBy(() -> handler.handle(validCommand))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("email");
    }

    @Test
    @DisplayName("Should throw exception when document number already exists")
    void shouldThrowExceptionWhenDocumentExists() {
        when(customerRepository.existsByEmail(anyString())).thenReturn(false);
        when(customerRepository.existsByDocumentNumber("001-1234567-8")).thenReturn(true);

        assertThatThrownBy(() -> handler.handle(validCommand))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("document");
    }

    @Test
    @DisplayName("Should create customer with addresses")
    void shouldCreateCustomerWithAddresses() {
        CreateCustomerCommand commandWithAddresses = CreateCustomerCommand.builder()
                .firstName("Juan")
                .lastName("Pérez")
                .email("juan.perez@email.com")
                .addresses(List.of(
                        CreateCustomerCommand.AddressData.builder()
                                .type("HOME")
                                .street("Calle Principal")
                                .city("Santo Domingo")
                                .country("República Dominicana")
                                .isPrimary(true)
                                .build()
                ))
                .build();

        UUID expectedId = UUID.randomUUID();
        when(customerRepository.existsByEmail(anyString())).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer customer = invocation.getArgument(0);
            customer.setId(expectedId);
            return customer;
        });

        UUID result = handler.handle(commandWithAddresses);

        assertThat(result).isEqualTo(expectedId);

        ArgumentCaptor<Customer> customerCaptor = ArgumentCaptor.forClass(Customer.class);
        verify(customerRepository).save(customerCaptor.capture());

        Customer savedCustomer = customerCaptor.getValue();
        assertThat(savedCustomer.getAddresses()).hasSize(1);
        assertThat(savedCustomer.getAddresses().get(0).getStreet()).isEqualTo("Calle Principal");
    }
}
