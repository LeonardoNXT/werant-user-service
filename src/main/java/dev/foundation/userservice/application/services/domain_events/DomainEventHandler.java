package dev.foundation.userservice.application.services.domain_events;

import dev.foundation.userservice.domain.aggregate.AggregateRoot;
import dev.foundation.userservice.domain.events.DomainEvent;

import java.util.List;
import java.util.function.Consumer;

public interface DomainEventHandler<T extends AggregateRoot> {

    Consumer<List<DomainEvent<?>>> handle(T aggregate);

}
