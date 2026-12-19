package dev.foundation.userservice.infrastructure.outbox;

import dev.foundation.userservice.domain.aggregate.AggregateRoot;
import dev.foundation.userservice.domain.events.DomainEvent;
import dev.foundation.userservice.infrastructure.db.models.Outbox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public abstract class AbstractOutboxCommandRegistry<T extends AggregateRoot>
    implements OutboxCommandRegistry<T> {

    private final Map<Class<? extends DomainEvent<?>>, List<OutboxCommandBuilder<T, DomainEvent<?>>>>
        buildersByEvent;

    protected AbstractOutboxCommandRegistry(
        Map<Class<? extends DomainEvent<?>>, List<OutboxCommandBuilder<T, DomainEvent<?>>>> buildersByEvent
    ) {
        Objects.requireNonNull(buildersByEvent, "buildersByEvent");

        Map<Class<? extends DomainEvent<?>>, List<OutboxCommandBuilder<T, DomainEvent<?>>>> immutable =
            new HashMap<>();

        buildersByEvent.forEach((eventClass, builders) ->
            immutable.put(eventClass, List.copyOf(builders))
        );

        this.buildersByEvent = Map.copyOf(immutable);
    }

    @Override
    public List<Outbox> buildCommands(
        T aggregate,
        DomainEvent<?> event,
        OutboxBuildContext context
    ) {
        Objects.requireNonNull(aggregate, "aggregate");
        Objects.requireNonNull(context, "context");

        if (event == null) {
            return List.of();
        }

        List<OutboxCommandBuilder<T, DomainEvent<?>>> builders =
            this.buildersByEvent.get(event.getClass());

        if (builders == null || builders.isEmpty()) {
            return List.of();
        }

        return builders
            .stream()
            .flatMap(builder -> {
                List<Outbox> generated = builder.build(aggregate, event, context);
                return generated == null ? java.util.stream.Stream.empty() : generated.stream();
            })
            .filter(Objects::nonNull)
            .toList();
    }

    protected static <T extends AggregateRoot, E extends DomainEvent<?>> void register(
        Map<Class<? extends DomainEvent<?>>, List<OutboxCommandBuilder<T, DomainEvent<?>>>> map,
        Class<E> eventClass,
        OutboxCommandBuilder<T, E> builder
    ) {
        Objects.requireNonNull(map, "map");
        Objects.requireNonNull(eventClass, "eventClass");
        Objects.requireNonNull(builder, "builder");

        map
            .computeIfAbsent(eventClass, ignored -> new ArrayList<>())
            .add((aggregate, event, context) ->
                builder.build(aggregate, eventClass.cast(event), context)
            );
    }

    protected static <T extends AggregateRoot, E extends DomainEvent<?>> void registerSingle(
        Map<Class<? extends DomainEvent<?>>, List<OutboxCommandBuilder<T, DomainEvent<?>>>> map,
        Class<E> eventClass,
        OutboxCommandBuilder.Single<T, E> builder
    ) {
        register(map, eventClass, OutboxCommandBuilder.single(builder));
    }
}
