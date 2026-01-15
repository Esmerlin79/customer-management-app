package com.oriontek.customermanagement.application.address.handler;

import com.oriontek.customermanagement.application.address.dto.AddressResponse;
import com.oriontek.customermanagement.application.address.mapper.AddressMapper;
import com.oriontek.customermanagement.application.address.query.GetAddressesByCustomerQuery;
import com.oriontek.customermanagement.domain.model.Address;
import com.oriontek.customermanagement.domain.repository.AddressRepository;
import com.oriontek.customermanagement.domain.repository.CustomerRepository;
import com.oriontek.customermanagement.shared.cqrs.QueryHandler;
import com.oriontek.customermanagement.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Handler for GetAddressesByCustomerQuery.
 * Retrieves all addresses for a customer.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class GetAddressesByCustomerQueryHandler implements QueryHandler<GetAddressesByCustomerQuery, List<AddressResponse>> {

    private final CustomerRepository customerRepository;
    private final AddressRepository addressRepository;
    private final AddressMapper addressMapper;

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> handle(GetAddressesByCustomerQuery query) {
        log.debug("Fetching addresses for customer with ID: {}", query.customerId());

        if (!customerRepository.existsById(query.customerId())) {
            throw new ResourceNotFoundException("Customer", query.customerId());
        }

        List<Address> addresses = addressRepository.findByCustomerId(query.customerId());

        return addressMapper.toResponseList(addresses);
    }
}
