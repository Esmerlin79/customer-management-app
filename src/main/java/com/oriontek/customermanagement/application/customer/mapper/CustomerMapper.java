package com.oriontek.customermanagement.application.customer.mapper;

import com.oriontek.customermanagement.application.address.mapper.AddressMapper;
import com.oriontek.customermanagement.application.customer.dto.CustomerResponse;
import com.oriontek.customermanagement.domain.model.Customer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * MapStruct mapper for Customer entity.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = {AddressMapper.class})
public interface CustomerMapper {

    @Mapping(target = "status", expression = "java(customer.getStatus().name())")
    CustomerResponse toResponse(Customer customer);

    List<CustomerResponse> toResponseList(List<Customer> customers);
}
