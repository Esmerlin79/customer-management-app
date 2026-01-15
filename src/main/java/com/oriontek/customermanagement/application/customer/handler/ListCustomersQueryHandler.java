package com.oriontek.customermanagement.application.customer.handler;

import com.oriontek.customermanagement.application.customer.dto.CustomerResponse;
import com.oriontek.customermanagement.application.customer.mapper.CustomerMapper;
import com.oriontek.customermanagement.application.customer.query.ListCustomersQuery;
import com.oriontek.customermanagement.domain.model.Customer;
import com.oriontek.customermanagement.domain.model.CustomerStatus;
import com.oriontek.customermanagement.domain.repository.CustomerRepository;
import com.oriontek.customermanagement.shared.cqrs.QueryHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handler for ListCustomersQuery.
 * Lists customers with pagination and optional filtering.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ListCustomersQueryHandler implements QueryHandler<ListCustomersQuery, Page<CustomerResponse>> {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerResponse> handle(ListCustomersQuery query) {
        log.debug("Listing customers - page: {}, size: {}, status: {}", query.page(), query.size(), query.status());

        Sort sort = Sort.by(
                Sort.Direction.fromString(query.sortDirection()),
                query.sortBy()
        );
        Pageable pageable = PageRequest.of(query.page(), query.size(), sort);

        Page<Customer> customers;

        if (query.status() != null && !query.status().isBlank()) {
            try {
                CustomerStatus status = CustomerStatus.valueOf(query.status().toUpperCase());
                customers = customerRepository.findByStatus(status, pageable);
            } catch (IllegalArgumentException e) {
                log.warn("Invalid status filter '{}', returning all customers", query.status());
                customers = customerRepository.findAll(pageable);
            }
        } else {
            customers = customerRepository.findAll(pageable);
        }

        return customers.map(customerMapper::toResponse);
    }
}
