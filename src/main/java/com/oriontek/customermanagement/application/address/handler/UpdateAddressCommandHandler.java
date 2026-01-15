package com.oriontek.customermanagement.application.address.handler;

import com.oriontek.customermanagement.application.address.command.UpdateAddressCommand;
import com.oriontek.customermanagement.domain.model.Address;
import com.oriontek.customermanagement.domain.model.AddressType;
import com.oriontek.customermanagement.domain.repository.AddressRepository;
import com.oriontek.customermanagement.shared.cqrs.CommandHandler;
import com.oriontek.customermanagement.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handler for UpdateAddressCommand.
 * Updates an existing address.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class UpdateAddressCommandHandler implements CommandHandler<UpdateAddressCommand, Void> {

    private final AddressRepository addressRepository;

    @Override
    @Transactional
    public Void handle(UpdateAddressCommand command) {
        log.debug("Updating address with ID: {}", command.addressId());

        Address address = addressRepository.findById(command.addressId())
                .orElseThrow(() -> new ResourceNotFoundException("Address", command.addressId()));

        updateFields(address, command);

        if (Boolean.TRUE.equals(command.isPrimary())) {
            addressRepository.clearPrimaryFlagExcept(address.getCustomer().getId(), address.getId());
        }

        addressRepository.save(address);
        log.info("Address updated successfully with ID: {}", command.addressId());

        return null;
    }

    private void updateFields(Address address, UpdateAddressCommand command) {
        if (command.type() != null && !command.type().isBlank()) {
            try {
                address.setType(AddressType.valueOf(command.type().toUpperCase()));
            } catch (IllegalArgumentException e) {
                log.warn("Invalid address type '{}', keeping current value", command.type());
            }
        }

        if (command.street() != null && !command.street().isBlank()) {
            address.setStreet(command.street());
        }

        if (command.number() != null) {
            address.setNumber(command.number());
        }

        if (command.apartment() != null) {
            address.setApartment(command.apartment());
        }

        if (command.city() != null && !command.city().isBlank()) {
            address.setCity(command.city());
        }

        if (command.state() != null) {
            address.setState(command.state());
        }

        if (command.country() != null && !command.country().isBlank()) {
            address.setCountry(command.country());
        }

        if (command.postalCode() != null) {
            address.setPostalCode(command.postalCode());
        }

        if (command.reference() != null) {
            address.setReference(command.reference());
        }

        if (command.isPrimary() != null) {
            address.setIsPrimary(command.isPrimary());
        }
    }
}
