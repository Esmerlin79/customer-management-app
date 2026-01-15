package com.oriontek.customermanagement.shared.cqrs;

/**
 * Command Bus interface for dispatching commands to their handlers.
 * Acts as a mediator between command issuers and handlers.
 */
public interface CommandBus {

    <R, C extends Command<R>> R dispatch(C command);
}
