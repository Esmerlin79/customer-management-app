package com.oriontek.customermanagement.shared.cqrs;

/**
 * Handler interface for processing commands.
 * Each command should have exactly one handler.
 *
 * @param <C> The command type to handle
 * @param <R> The result type after handling
 */
public interface CommandHandler<C extends Command<R>, R> {

    R handle(C command);
}
