package com.oriontek.customermanagement.application.customer.handler;

import com.oriontek.customermanagement.application.customer.command.UpdateCustomerCommand;
import com.oriontek.customermanagement.domain.model.Customer;
import com.oriontek.customermanagement.domain.model.CustomerStatus;
import com.oriontek.customermanagement.domain.repository.CustomerRepository;
import com.oriontek.customermanagement.shared.cqrs.CommandHandler;
import com.oriontek.customermanagement.shared.exception.BusinessException;
import com.oriontek.customermanagement.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handler for UpdateCustomerCommand.
 * Updates an existing customer's information.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class UpdateCustomerCommandHandler implements CommandHandler<UpdateCustomerCommand, Void> {

    private final CustomerRepository customerRepository;

    @Override
    @Transactional
    public Void handle(UpdateCustomerCommand command) {
        log.debug("Updating customer with ID: {}", command.customerId());

        Customer customer = customerRepository.findById(command.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", command.customerId()));

        updateFields(customer, command);

        customerRepository.save(customer);
        log.info("Customer updated successfully with ID: {}", command.customerId());

        return null;
    }

    private void updateFields(Customer customer, UpdateCustomerCommand command) {
        if (command.firstName() != null && !command.firstName().isBlank()) {
            customer.setFirstName(command.firstName());
        }

        if (command.lastName() != null && !command.lastName().isBlank()) {
            customer.setLastName(command.lastName());
        }

        if (command.email() != null && !command.email().isBlank()) {
            validateEmailChange(customer, command.email());
            customer.setEmail(command.email());
        }

        if (command.phone() != null) {
            customer.setPhone(command.phone());
        }

        if (command.documentType() != null) {
            customer.setDocumentType(command.documentType());
        }

        if (command.documentNumber() != null) {
            validateDocumentChange(customer, command.documentNumber());
            customer.setDocumentNumber(command.documentNumber());
        }

        if (command.companyName() != null) {
            customer.setCompanyName(command.companyName());
        }

        if (command.status() != null && !command.status().isBlank()) {
            try {
                CustomerStatus newStatus = CustomerStatus.valueOf(command.status().toUpperCase());
                customer.setStatus(newStatus);
            } catch (IllegalArgumentException e) {
                throw new BusinessException("Invalid customer status: " + command.status());
            }
        }
    }

    private void validateEmailChange(Customer customer, String newEmail) {
        if (!customer.getEmail().equals(newEmail) && customerRepository.existsByEmail(newEmail)) {
            throw new BusinessException("A customer with email '" + newEmail + "' already exists");
        }
    }

    private void validateDocumentChange(Customer customer, String newDocument) {
        if (newDocument != null && !newDocument.isBlank()
                && !newDocument.equals(customer.getDocumentNumber())
                && customerRepository.existsByDocumentNumber(newDocument)) {
            throw new BusinessException("A customer with document number '" + newDocument + "' already exists");
        }
    }
}
