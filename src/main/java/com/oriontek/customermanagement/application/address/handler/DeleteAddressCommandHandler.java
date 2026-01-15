package com.oriontek.customermanagement.application.address.handler;

import com.oriontek.customermanagement.application.address.command.DeleteAddressCommand;
import com.oriontek.customermanagement.domain.repository.AddressRepository;
import com.oriontek.customermanagement.shared.cqrs.CommandHandler;
import com.oriontek.customermanagement.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handler for DeleteAddressCommand.
 * Deletes an address.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DeleteAddressCommandHandler implements CommandHandler<DeleteAddressCommand, Void> {

    private final AddressRepository addressRepository;

    @Override
    @Transactional
    public Void handle(DeleteAddressCommand command) {
        log.debug("Deleting address with ID: {}", command.addressId());

        if (!addressRepository.existsById(command.addressId())) {
            throw new ResourceNotFoundException("Address", command.addressId());
        }

        addressRepository.deleteById(command.addressId());
        log.info("Address deleted successfully with ID: {}", command.addressId());

        return null;
    }
}
