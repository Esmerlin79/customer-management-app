package com.oriontek.customermanagement.shared.exception;

import java.util.UUID;

/**
 * Exception thrown when a requested resource is not found.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resourceName, UUID id) {
        super(resourceName + " with ID '" + id + "' not found");
    }

    public ResourceNotFoundException(String resourceName, String identifier) {
        super(resourceName + " with identifier '" + identifier + "' not found");
    }

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
