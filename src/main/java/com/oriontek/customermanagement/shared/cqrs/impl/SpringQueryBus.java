package com.oriontek.customermanagement.shared.cqrs.impl;

import com.oriontek.customermanagement.shared.cqrs.Query;
import com.oriontek.customermanagement.shared.cqrs.QueryBus;
import com.oriontek.customermanagement.shared.cqrs.QueryHandler;
import org.springframework.context.ApplicationContext;
import org.springframework.core.GenericTypeResolver;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Spring-based implementation of QueryBus.
 * Automatically discovers and registers all QueryHandler beans.
 */
@Component
public class SpringQueryBus implements QueryBus {

    private final Map<Class<?>, QueryHandler<?, ?>> handlers = new HashMap<>();

    public SpringQueryBus(ApplicationContext applicationContext) {
        String[] beanNames = applicationContext.getBeanNamesForType(QueryHandler.class);

        for (String beanName : beanNames) {
            registerHandler(applicationContext, beanName);
        }
    }

    private void registerHandler(ApplicationContext applicationContext, String beanName) {
        QueryHandler<?, ?> handler = applicationContext.getBean(beanName, QueryHandler.class);
        Class<?>[] generics = GenericTypeResolver.resolveTypeArguments(
                handler.getClass(), QueryHandler.class
        );

        if (generics != null && generics.length > 0) {
            Class<?> queryType = generics[0];
            handlers.put(queryType, handler);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <R, Q extends Query<R>> R dispatch(Q query) {
        QueryHandler<Q, R> handler = (QueryHandler<Q, R>) handlers.get(query.getClass());

        if (handler == null) {
            throw new IllegalArgumentException(
                    "No handler found for query: " + query.getClass().getSimpleName()
            );
        }

        return handler.handle(query);
    }
}
