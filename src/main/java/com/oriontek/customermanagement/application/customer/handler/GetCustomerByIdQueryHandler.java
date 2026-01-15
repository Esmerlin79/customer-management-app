package com.oriontek.customermanagement.application.customer.handler;

import com.oriontek.customermanagement.application.customer.dto.CustomerResponse;
import com.oriontek.customermanagement.application.customer.mapper.CustomerMapper;
import com.oriontek.customermanagement.application.customer.query.GetCustomerByIdQuery;
import com.oriontek.customermanagement.domain.model.Customer;
import com.oriontek.customermanagement.domain.repository.CustomerRepository;
import com.oriontek.customermanagement.shared.cqrs.QueryHandler;
import com.oriontek.customermanagement.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handler for GetCustomerByIdQuery.
 * Retrieves a customer by ID with all addresses.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class GetCustomerByIdQueryHandler implements QueryHandler<GetCustomerByIdQuery, CustomerResponse> {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse handle(GetCustomerByIdQuery query) {
        log.debug("Fetching customer with ID: {}", query.customerId());

        Customer customer = customerRepository.findByIdWithAddresses(query.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", query.customerId()));

        return customerMapper.toResponse(customer);
    }
}
