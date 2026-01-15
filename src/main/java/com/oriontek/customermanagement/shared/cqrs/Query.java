package com.oriontek.customermanagement.shared.cqrs;

/**
 * Marker interface for all queries in the CQRS pattern.
 * Queries represent read operations that don't change system state.
 *
 * @param <R> The type of result returned by the query
 */
public interface Query<R> {
}
