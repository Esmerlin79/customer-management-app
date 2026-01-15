package com.oriontek.customermanagement.application.address.mapper;

import com.oriontek.customermanagement.application.address.dto.AddressResponse;
import com.oriontek.customermanagement.domain.model.Address;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * MapStruct mapper for Address entity.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AddressMapper {

    @Mapping(target = "type", expression = "java(address.getType().name())")
    AddressResponse toResponse(Address address);

    List<AddressResponse> toResponseList(List<Address> addresses);
}
