package dev.foundation.userservice.infrastructure.outbox;

import dev.foundation.userservice.domain.aggregate.AggregateRoot;
import dev.foundation.userservice.domain.events.DomainEvent;
import dev.foundation.userservice.infrastructure.db.models.Outbox;

import java.util.List;
import java.util.Objects;

@FunctionalInterface
public interface OutboxCommandBuilder<T extends AggregateRoot, E extends DomainEvent<?>> {

    List<Outbox> build(T aggregate, E event, OutboxBuildContext context);

    @FunctionalInterface
    interface Single<T extends AggregateRoot, E extends DomainEvent<?>> {
        Outbox build(T aggregate, E event, OutboxBuildContext context);
    }

    static <T extends AggregateRoot, E extends DomainEvent<?>> OutboxCommandBuilder<T, E> single(
        Single<T, E> builder
    ) {
        Objects.requireNonNull(builder, "builder");
        return (aggregate, event, context) -> {
            Outbox outbox = builder.build(aggregate, event, context);
            return outbox == null ? List.of() : List.of(outbox);
        };
    }
}
