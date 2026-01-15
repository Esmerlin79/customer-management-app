package com.oriontek.customermanagement.shared.cqrs;

/**
 * Marker interface for all commands in the CQRS pattern.
 * Commands represent intentions to change the system state.
 *
 * @param <R> The type of result returned after command execution
 */
public interface Command<R> {
}
