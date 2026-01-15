package com.oriontek.customermanagement.domain.repository;

import com.oriontek.customermanagement.domain.model.Address;
import com.oriontek.customermanagement.domain.model.AddressType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Address entity operations.
 */
@Repository
public interface AddressRepository extends JpaRepository<Address, UUID> {

    List<Address> findByCustomerId(UUID customerId);

    List<Address> findByCustomerIdAndType(UUID customerId, AddressType type);

    Optional<Address> findByCustomerIdAndIsPrimaryTrue(UUID customerId);

    @Modifying
    @Query("UPDATE Address a SET a.isPrimary = false WHERE a.customer.id = :customerId AND a.id != :addressId")
    void clearPrimaryFlagExcept(@Param("customerId") UUID customerId, @Param("addressId") UUID addressId);

    long countByCustomerId(UUID customerId);

    void deleteByCustomerId(UUID customerId);
}
