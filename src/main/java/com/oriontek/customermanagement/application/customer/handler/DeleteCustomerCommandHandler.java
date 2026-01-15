package com.oriontek.customermanagement.application.customer.handler;

import com.oriontek.customermanagement.application.customer.command.DeleteCustomerCommand;
import com.oriontek.customermanagement.domain.repository.CustomerRepository;
import com.oriontek.customermanagement.shared.cqrs.CommandHandler;
import com.oriontek.customermanagement.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handler for DeleteCustomerCommand.
 * Deletes a customer and all associated addresses.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DeleteCustomerCommandHandler implements CommandHandler<DeleteCustomerCommand, Void> {

    private final CustomerRepository customerRepository;

    @Override
    @Transactional
    public Void handle(DeleteCustomerCommand command) {
        log.debug("Deleting customer with ID: {}", command.customerId());

        if (!customerRepository.existsById(command.customerId())) {
            throw new ResourceNotFoundException("Customer", command.customerId());
        }

        customerRepository.deleteById(command.customerId());
        log.info("Customer deleted successfully with ID: {}", command.customerId());

        return null;
    }
}
