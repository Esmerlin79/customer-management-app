package com.oriontek.customermanagement.shared.cqrs;

/**
 * Query Bus interface for dispatching queries to their handlers.
 * Acts as a mediator between query issuers and handlers.
 */
public interface QueryBus {

    <R, Q extends Query<R>> R dispatch(Q query);
}
