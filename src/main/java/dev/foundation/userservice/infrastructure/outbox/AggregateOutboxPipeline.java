package dev.foundation.userservice.infrastructure.outbox;

import dev.foundation.userservice.application.ports.ClockPort;
import dev.foundation.userservice.application.ports.IdGeneratorPort;
import dev.foundation.userservice.application.ports.JsonPort;
import dev.foundation.userservice.domain.aggregate.AggregateRoot;
import dev.foundation.userservice.domain.events.DomainEvent;
import dev.foundation.userservice.domain.value_objects.Date;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.infrastructure.db.models.Outbox;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class AggregateOutboxPipeline<T extends AggregateRoot> {
    private final OutboxCommandRegistry<T> commandRegistry;
    private final IdGeneratorPort idGenerator;
    private final JsonPort json;
    private final ClockPort clock;

    private AggregateOutboxPipeline(
        OutboxCommandRegistry<T> commandRegistry,
        IdGeneratorPort idGenerator,
        JsonPort json,
        ClockPort clock
    ) {
        this.commandRegistry = Objects.requireNonNull(commandRegistry, "commandRegistry");
        this.idGenerator = Objects.requireNonNull(idGenerator, "idGenerator");
        this.json = Objects.requireNonNull(json, "json");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public static <T extends AggregateRoot> AggregateOutboxPipeline<T> create(
        OutboxCommandRegistry<T> commandRegistry,
        IdGeneratorPort idGenerator,
        JsonPort json,
        ClockPort clock
    ) {
        return new AggregateOutboxPipeline<>(commandRegistry, idGenerator, json, clock);
    }

    public List<Outbox> process(T aggregate) throws DomainException {
        Objects.requireNonNull(aggregate, "aggregate");

        List<DomainEvent<?>> domainEvents = aggregate.allDomainEvents();
        if (domainEvents == null || domainEvents.isEmpty()) {
            return List.of();
        }

        Date createdAt = this.clock.nowIso8601();
        OutboxBuildContext context = OutboxBuildContext.create(this.idGenerator, this.json, createdAt);

        List<Outbox> messages = new ArrayList<>();

        for (DomainEvent<?> event : domainEvents) {
            if (event == null) {
                continue;
            }

            messages.add(context.event(event));
            messages.addAll(this.commandRegistry.buildCommands(aggregate, event, context));
        }

        return List.copyOf(messages);
    }

    public List<Outbox> processEvents(List<DomainEvent<?>> domainEvents) throws DomainException {
        if (domainEvents == null || domainEvents.isEmpty()) {
            return List.of();
        }

        Date createdAt = this.clock.nowIso8601();
        OutboxBuildContext context = OutboxBuildContext.create(this.idGenerator, this.json, createdAt);

        return domainEvents
            .stream()
            .filter(Objects::nonNull)
            .map(context::event)
            .toList();
    }
}
