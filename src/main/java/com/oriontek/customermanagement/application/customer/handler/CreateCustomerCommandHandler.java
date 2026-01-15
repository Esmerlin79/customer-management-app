package com.oriontek.customermanagement.application.customer.handler;

import com.oriontek.customermanagement.application.customer.command.CreateCustomerCommand;
import com.oriontek.customermanagement.domain.model.Address;
import com.oriontek.customermanagement.domain.model.AddressType;
import com.oriontek.customermanagement.domain.model.Customer;
import com.oriontek.customermanagement.domain.repository.CustomerRepository;
import com.oriontek.customermanagement.shared.cqrs.CommandHandler;
import com.oriontek.customermanagement.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Handler for CreateCustomerCommand.
 * Creates a new customer with optional addresses.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class CreateCustomerCommandHandler implements CommandHandler<CreateCustomerCommand, UUID> {

    private final CustomerRepository customerRepository;

    @Override
    @Transactional
    public UUID handle(CreateCustomerCommand command) {
        log.debug("Creating customer with email: {}", command.email());

        validateEmailNotExists(command.email());
        validateDocumentNotExists(command.documentNumber());

        Customer customer = buildCustomer(command);

        if (command.addresses() != null && !command.addresses().isEmpty()) {
            for (CreateCustomerCommand.AddressData addressData : command.addresses()) {
                Address address = buildAddress(addressData);
                customer.addAddress(address);
            }
        }

        Customer savedCustomer = customerRepository.save(customer);
        log.info("Customer created successfully with ID: {}", savedCustomer.getId());

        return savedCustomer.getId();
    }

    private void validateEmailNotExists(String email) {
        if (customerRepository.existsByEmail(email)) {
            throw new BusinessException("A customer with email '" + email + "' already exists");
        }
    }

    private void validateDocumentNotExists(String documentNumber) {
        if (documentNumber != null && !documentNumber.isBlank()
                && customerRepository.existsByDocumentNumber(documentNumber)) {
            throw new BusinessException("A customer with document number '" + documentNumber + "' already exists");
        }
    }

    private Customer buildCustomer(CreateCustomerCommand command) {
        return Customer.builder()
                .firstName(command.firstName())
                .lastName(command.lastName())
                .email(command.email())
                .phone(command.phone())
                .documentType(command.documentType())
                .documentNumber(command.documentNumber())
                .companyName(command.companyName())
                .build();
    }

    private Address buildAddress(CreateCustomerCommand.AddressData data) {
        AddressType type = AddressType.HOME;
        if (data.type() != null && !data.type().isBlank()) {
            try {
                type = AddressType.valueOf(data.type().toUpperCase());
            } catch (IllegalArgumentException e) {
                log.warn("Invalid address type '{}', defaulting to HOME", data.type());
            }
        }

        return Address.builder()
                .type(type)
                .street(data.street())
                .number(data.number())
                .apartment(data.apartment())
                .city(data.city())
                .state(data.state())
                .country(data.country())
                .postalCode(data.postalCode())
                .reference(data.reference())
                .isPrimary(data.isPrimary() != null ? data.isPrimary() : false)
                .build();
    }
}
