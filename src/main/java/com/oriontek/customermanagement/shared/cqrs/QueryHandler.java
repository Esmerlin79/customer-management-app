package com.oriontek.customermanagement.shared.cqrs;

/**
 * Handler interface for processing queries.
 * Each query should have exactly one handler.
 *
 * @param <Q> The query type to handle
 * @param <R> The result type after handling
 */
public interface QueryHandler<Q extends Query<R>, R> {

    R handle(Q query);
}
