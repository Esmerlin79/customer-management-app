package com.oriontek.customermanagement.application.customer.query;

import com.oriontek.customermanagement.application.customer.dto.CustomerResponse;
import com.oriontek.customermanagement.shared.cqrs.Query;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import org.springframework.data.domain.Page;

/**
 * Query to search customers by keyword.
 */
@Builder
public record SearchCustomersQuery(
        @NotBlank(message = "Search keyword is required")
        String keyword,
        int page,
        int size
) implements Query<Page<CustomerResponse>> {

    public SearchCustomersQuery {
        if (page < 0) page = 0;
        if (size <= 0) size = 10;
        if (size > 100) size = 100;
    }
}
