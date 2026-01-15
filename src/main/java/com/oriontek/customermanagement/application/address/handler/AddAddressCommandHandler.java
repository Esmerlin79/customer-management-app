package com.oriontek.customermanagement.application.address.handler;

import com.oriontek.customermanagement.application.address.command.AddAddressCommand;
import com.oriontek.customermanagement.domain.model.Address;
import com.oriontek.customermanagement.domain.model.AddressType;
import com.oriontek.customermanagement.domain.model.Customer;
import com.oriontek.customermanagement.domain.repository.AddressRepository;
import com.oriontek.customermanagement.domain.repository.CustomerRepository;
import com.oriontek.customermanagement.shared.cqrs.CommandHandler;
import com.oriontek.customermanagement.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Handler for AddAddressCommand.
 * Adds a new address to an existing customer.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AddAddressCommandHandler implements CommandHandler<AddAddressCommand, UUID> {

    private final CustomerRepository customerRepository;
    private final AddressRepository addressRepository;

    @Override
    @Transactional
    public UUID handle(AddAddressCommand command) {
        log.debug("Adding address to customer with ID: {}", command.customerId());

        Customer customer = customerRepository.findById(command.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", command.customerId()));

        Address address = buildAddress(command, customer);

        if (Boolean.TRUE.equals(command.isPrimary())) {
            addressRepository.clearPrimaryFlagExcept(command.customerId(), null);
        }

        Address savedAddress = addressRepository.save(address);
        log.info("Address added successfully with ID: {} to customer: {}", savedAddress.getId(), command.customerId());

        return savedAddress.getId();
    }

    private Address buildAddress(AddAddressCommand command, Customer customer) {
        AddressType type = AddressType.HOME;
        if (command.type() != null && !command.type().isBlank()) {
            try {
                type = AddressType.valueOf(command.type().toUpperCase());
            } catch (IllegalArgumentException e) {
                log.warn("Invalid address type '{}', defaulting to HOME", command.type());
            }
        }

        return Address.builder()
                .customer(customer)
                .type(type)
                .street(command.street())
                .number(command.number())
                .apartment(command.apartment())
                .city(command.city())
                .state(command.state())
                .country(command.country())
                .postalCode(command.postalCode())
                .reference(command.reference())
                .isPrimary(command.isPrimary() != null ? command.isPrimary() : false)
                .build();
    }
}
