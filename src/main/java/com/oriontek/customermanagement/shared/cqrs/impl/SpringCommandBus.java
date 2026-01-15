package com.oriontek.customermanagement.shared.cqrs.impl;

import com.oriontek.customermanagement.shared.cqrs.Command;
import com.oriontek.customermanagement.shared.cqrs.CommandBus;
import com.oriontek.customermanagement.shared.cqrs.CommandHandler;
import org.springframework.context.ApplicationContext;
import org.springframework.core.GenericTypeResolver;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Spring-based implementation of CommandBus.
 * Automatically discovers and registers all CommandHandler beans.
 */
@Component
public class SpringCommandBus implements CommandBus {

    private final Map<Class<?>, CommandHandler<?, ?>> handlers = new HashMap<>();

    public SpringCommandBus(ApplicationContext applicationContext) {
        String[] beanNames = applicationContext.getBeanNamesForType(CommandHandler.class);

        for (String beanName : beanNames) {
            registerHandler(applicationContext, beanName);
        }
    }

    private void registerHandler(ApplicationContext applicationContext, String beanName) {
        CommandHandler<?, ?> handler = applicationContext.getBean(beanName, CommandHandler.class);
        Class<?>[] generics = GenericTypeResolver.resolveTypeArguments(
                handler.getClass(), CommandHandler.class
        );

        if (generics != null && generics.length > 0) {
            Class<?> commandType = generics[0];
            handlers.put(commandType, handler);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <R, C extends Command<R>> R dispatch(C command) {
        CommandHandler<C, R> handler = (CommandHandler<C, R>) handlers.get(command.getClass());

        if (handler == null) {
            throw new IllegalArgumentException(
                    "No handler found for command: " + command.getClass().getSimpleName()
            );
        }

        return handler.handle(command);
    }
}
