package com.oriontek.customermanagement.application.customer.query;

import com.oriontek.customermanagement.application.customer.dto.CustomerResponse;
import com.oriontek.customermanagement.shared.cqrs.Query;
import lombok.Builder;
import org.springframework.data.domain.Page;

/**
 * Query to list customers with pagination.
 */
@Builder
public record ListCustomersQuery(
        int page,
        int size,
        String status,
        String sortBy,
        String sortDirection
) implements Query<Page<CustomerResponse>> {

    public ListCustomersQuery {
        if (page < 0) page = 0;
        if (size <= 0) size = 10;
        if (size > 100) size = 100;
        if (sortBy == null || sortBy.isBlank()) sortBy = "createdAt";
        if (sortDirection == null || sortDirection.isBlank()) sortDirection = "DESC";
    }
}
