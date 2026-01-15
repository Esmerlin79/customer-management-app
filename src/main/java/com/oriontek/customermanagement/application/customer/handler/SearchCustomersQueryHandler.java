package com.oriontek.customermanagement.application.customer.handler;

import com.oriontek.customermanagement.application.customer.dto.CustomerResponse;
import com.oriontek.customermanagement.application.customer.mapper.CustomerMapper;
import com.oriontek.customermanagement.application.customer.query.SearchCustomersQuery;
import com.oriontek.customermanagement.domain.model.Customer;
import com.oriontek.customermanagement.domain.repository.CustomerRepository;
import com.oriontek.customermanagement.shared.cqrs.QueryHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handler for SearchCustomersQuery.
 * Searches customers by keyword across multiple fields.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class SearchCustomersQueryHandler implements QueryHandler<SearchCustomersQuery, Page<CustomerResponse>> {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerResponse> handle(SearchCustomersQuery query) {
        log.debug("Searching customers with keyword: {}", query.keyword());

        PageRequest pageable = PageRequest.of(query.page(), query.size());

        Page<Customer> customers = customerRepository.searchByKeyword(query.keyword(), pageable);

        return customers.map(customerMapper::toResponse);
    }
}
